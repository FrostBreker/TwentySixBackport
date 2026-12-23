package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.tags.FluidTags;
import java.util.Random;
import net.minecraft.world.ISeedReader;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

/**
 * 26.x "lake" feature: the 1.21.1 LakeFeature with three block predicates instead of fixed tags
 * (can_place_feature on the shell, can_replace_with_air_or_fluid inside, can_replace_with_barrier on the barrier).
 */
public class LakeFeature extends GenFeature<LakeFeature.Config> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

    public LakeFeature() {
        super(Config::parse);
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
        ISeedReader level = context.level();
        Random random = context.random();
        Config config = context.config();
        if (origin.getY() <= 0 + 4) {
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
                    Biome biome = level.getNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2);
                    if (biome.shouldFreeze(level, pos, false) && config.canReplaceWithAirOrFluid().test(level, pos)) {
                        level.setBlock(pos, Blocks.ICE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }

    @Desugar
    public record Config(StateProvider fluid, StateProvider barrier, BlockPredicate canPlaceFeature,
                         BlockPredicate canReplaceWithAirOrFluid, BlockPredicate canReplaceWithBarrier) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(StateProvider.parse(o.get("fluid")),
                    StateProvider.parse(o.get("barrier")),
                    BlockPredicate.parse(o.get("can_place_feature")),
                    BlockPredicate.parse(o.get("can_replace_with_air_or_fluid")),
                    BlockPredicate.parse(o.get("can_replace_with_barrier")));
        }
    }
}
