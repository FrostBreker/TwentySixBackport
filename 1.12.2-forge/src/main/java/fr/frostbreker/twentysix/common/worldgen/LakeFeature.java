package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 26.x "lake" feature: the 1.21.1 LakeFeature with three block predicates instead of fixed tags
 * (can_place_feature on the shell, can_replace_with_air_or_fluid inside, can_replace_with_barrier on the barrier).
 */
public class LakeFeature extends GenFeature<LakeFeature.Config> {
    private static final IBlockState AIR = Blocks.AIR.getDefaultState();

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
        World level = context.level();
        Random random = context.random();
        Config config = context.config();
        if (origin.getY() <= 0 + 4) {
            return false;
        }
        origin = origin.down(4);
        // The lake stays in the chunks that exist: another one would be generated now, in cascade.
        if (!level.isBlockLoaded(origin.east(15)) || !level.isBlockLoaded(origin.add(15, 0, 15))) {
            origin = origin.west(8);
        }
        if (!level.isBlockLoaded(origin.south(15)) || !level.isBlockLoaded(origin.add(15, 0, 15))) {
            origin = origin.north(8);
        }
        if (!level.isBlockLoaded(origin.add(15, 0, 15)) || !level.isBlockLoaded(origin)) {
            return false;
        }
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
        IBlockState fluid = config.fluid().getState(random, origin);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (shell(grid, x, z, y)) {
                        BlockPos pos = origin.add(x, y, z);
                        IBlockState state = level.getBlockState(pos);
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
                        BlockPos pos = origin.add(x, y, z);
                        if (config.canReplaceWithAirOrFluid().test(level, pos)) {
                            boolean air = y >= 4;
                            level.setBlockState(pos, air ? AIR : fluid, 2 | 16);
                            
                        }
                    }
                }
            }
        }
        IBlockState barrier = config.barrier().getState(random, origin);
        if (!C.isAir(barrier)) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    for (int y = 0; y < 8; y++) {
                        if (shell(grid, x, z, y) && (y < 4 || random.nextInt(2) != 0)) {
                            BlockPos pos = origin.add(x, y, z);
                            if (level.getBlockState(pos).getMaterial().isSolid() && config.canReplaceWithBarrier().test(level, pos)) {
                                level.setBlockState(pos, barrier, 2 | 16);
                            }
                        }
                    }
                }
            }
        }
        if (C.getFluidState(fluid).isWater()) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    BlockPos pos = origin.add(x, 4, z);
                    if (level.canBlockFreezeNoWater(pos) && config.canReplaceWithAirOrFluid().test(level, pos)) {
                        level.setBlockState(pos, Blocks.ICE.getDefaultState(), 2 | 16);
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
