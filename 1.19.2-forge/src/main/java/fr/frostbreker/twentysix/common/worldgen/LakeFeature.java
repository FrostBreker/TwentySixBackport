package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * 26.x "lake" feature: the 1.21.1 LakeFeature with three block predicates instead of fixed tags
 * (can_place_feature on the shell, can_replace_with_air_or_fluid inside, can_replace_with_barrier on the barrier).
 */
public class LakeFeature extends Feature<LakeFeature.Config> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public LakeFeature() {
        super(Config.CODEC);
    }

    private static boolean shell(boolean[] grid, int x, int z, int y) {
        return !grid[(x * 16 + z) * 8 + y]
                && (x < 15 && grid[((x + 1) * 16 + z) * 8 + y]
                || x > 0 && grid[((x - 1) * 16 + z) * 8 + y]
                || z < 15 && grid[(x * 16 + z + 1) * 8 + y]
                || z > 0 && grid[(x * 16 + (z - 1)) * 8 + y]
                || y < 7 && grid[(x * 16 + z) * 8 + y + 1]
                || y > 0 && grid[(x * 16 + z) * 8 + (y - 1)]);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        BlockPos origin = context.origin();
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Config config = context.config();
        if (origin.getY() <= level.getMinBuildHeight() + 4) {
            return false;
        }
        origin = origin.below(4);
        boolean[] grid = new boolean[2048];
        int blobs = random.nextInt(4) + 4;
        for (int j = 0; j < blobs; j++) {
            double sx = random.nextDouble() * 6.0 + 3.0;
            double sy = random.nextDouble() * 4.0 + 2.0;
            double sz = random.nextDouble() * 6.0 + 3.0;
            double cx = random.nextDouble() * (16.0 - sx - 2.0) + 1.0 + sx / 2.0;
            double cy = random.nextDouble() * (8.0 - sy - 4.0) + 2.0 + sy / 2.0;
            double cz = random.nextDouble() * (16.0 - sz - 2.0) + 1.0 + sz / 2.0;
            for (int x = 1; x < 15; x++) {
                for (int z = 1; z < 15; z++) {
                    for (int y = 1; y < 7; y++) {
                        double dx = (x - cx) / (sx / 2.0);
                        double dy = (y - cy) / (sy / 2.0);
                        double dz = (z - cz) / (sz / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0) {
                            grid[(x * 16 + z) * 8 + y] = true;
                        }
                    }
                }
            }
        }
        BlockState fluid = config.fluid().getState(random, origin);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (shell(grid, x, z, y)) {
                        BlockPos pos = origin.offset(x, y, z);
                        BlockState state = level.getBlockState(pos);
                        if (y >= 4 && state.getMaterial().isLiquid()) {
                            return false;
                        }
                        if (y < 4 && !state.getMaterial().isSolid() && state != fluid) {
                            return false;
                        }
                        if (!config.canPlaceFeature().test(level, pos)) {
                            return false;
                        }
                    }
                }
            }
        }
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (grid[(x * 16 + z) * 8 + y]) {
                        BlockPos pos = origin.offset(x, y, z);
                        if (config.canReplaceWithAirOrFluid().test(level, pos)) {
                            boolean air = y >= 4;
                            level.setBlock(pos, air ? AIR : fluid, 2);
                            if (air) {
                                level.scheduleTick(pos, AIR.getBlock(), 0);
                                this.markAboveForPostProcessing(level, pos);
                            }
                        }
                    }
                }
            }
        }
        BlockState barrier = config.barrier().getState(random, origin);
        if (!barrier.isAir()) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = 0; y < 8; y++) {
                        if (shell(grid, x, z, y) && (y < 4 || random.nextInt(2) != 0)) {
                            BlockPos pos = origin.offset(x, y, z);
                            if (level.getBlockState(pos).getMaterial().isSolid() && config.canReplaceWithBarrier().test(level, pos)) {
                                level.setBlock(pos, barrier, 2);
                                this.markAboveForPostProcessing(level, pos);
                            }
                        }
                    }
                }
            }
        }
        if (fluid.getFluidState().is(FluidTags.WATER)) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    BlockPos pos = origin.offset(x, 4, z);
                    // Exact noise biome: the fuzzed getBiome can read a chunk outside the 3x3 generation region.
                    Biome biome = level.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()),
                            QuartPos.fromBlock(pos.getZ())).value();
                    if (biome.shouldFreeze(level, pos, false) && config.canReplaceWithAirOrFluid().test(level, pos)) {
                        level.setBlock(pos, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }

    public record Config(BlockStateProvider fluid, BlockStateProvider barrier, BlockPredicate canPlaceFeature,
                         BlockPredicate canReplaceWithAirOrFluid, BlockPredicate canReplaceWithBarrier) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockStateProvider.CODEC.fieldOf("fluid").forGetter(Config::fluid),
                BlockStateProvider.CODEC.fieldOf("barrier").forGetter(Config::barrier),
                BlockPredicate.CODEC.fieldOf("can_place_feature").forGetter(Config::canPlaceFeature),
                BlockPredicate.CODEC.fieldOf("can_replace_with_air_or_fluid").forGetter(Config::canReplaceWithAirOrFluid),
                BlockPredicate.CODEC.fieldOf("can_replace_with_barrier").forGetter(Config::canReplaceWithBarrier)
        ).apply(i, Config::new));
    }
}
