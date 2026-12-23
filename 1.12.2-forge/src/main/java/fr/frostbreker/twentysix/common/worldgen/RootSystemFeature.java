package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.Heightmap;
import fr.frostbreker.twentysix.common.gen.PlacedFeature;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 26.x root_system feature: the 1.21.1 one plus level_test_distance / max_level_deviation (the "tree" spot must be
 * level ground) and a block holder set for the replaceable roots.
 */
public class RootSystemFeature extends GenFeature<RootSystemFeature.Config> {
    public RootSystemFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        World level = context.level();
        BlockPos origin = context.origin();
        if (!C.isAir(level.getBlockState(origin))) {
            return false;
        }
        BlockPos.MutableBlockPos working = C.mutable(origin);
        if (this.placeDirtAndTree(level, context.biome(), context.random(), working, origin, context.config())) {
            placeRoots(level, context.random(), origin, working, context.config());
        }
        return true;
    }

    private static boolean spaceForTree(World level, BlockPos pos, Config config) {
        BlockPos.MutableBlockPos column = C.mutable(pos);
        for (int i = 1; i <= config.requiredVerticalSpaceForTree(); ++i) {
            column.move(EnumFacing.UP);
            if (!isAllowedTreeSpace(level.getBlockState(column), i, config.allowedVerticalWaterForTree())) {
                return false;
            }
        }
        if (config.levelTestDistance() > 0) {
            BlockPos.MutableBlockPos corner = C.mutable(pos);
            for (int i = 0; i < 4; ++i) {
                corner.move(EnumFacing.byHorizontalIndex(i), config.levelTestDistance());
                IBlockState below = level.getBlockState(corner.down(config.maxLevelDeviation()));
                IBlockState above = level.getBlockState(corner.up(config.maxLevelDeviation()));
                if (C.isAir(below) || !C.isAir(above)) {
                    return false;
                }
                corner.setPos(pos);
            }
        }
        return true;
    }

    private static boolean isAllowedTreeSpace(IBlockState state, int blocksAboveOrigin, int allowedWater) {
        if (C.isAir(state)) {
            return true;
        }
        return blocksAboveOrigin + 1 <= allowedWater && C.getFluidState(state).isWater();
    }

    private boolean placeDirtAndTree(World level, BlockPredicate biome, Random random,
                                     BlockPos.MutableBlockPos working, BlockPos pos, Config config) {
        for (int y = 0; y < config.rootColumnMaxHeight(); ++y) {
            working.move(EnumFacing.UP);
            if (C.getHeight(level, Heightmap.WORLD_SURFACE, working.getX(), working.getZ()) < working.getY()) {
                return false;
            }
            if (config.allowedTreePosition().test(level, working) && spaceForTree(level, working, config)) {
                BlockPos below = working.down();
                if (C.getFluidState(level, below).isLava() || !level.getBlockState(below).getMaterial().isSolid()) {
                    return false;
                }
                if (config.treeFeature().place(level, random, working.toImmutable(), biome)) {
                    placeDirt(pos, pos.getY() + y, level, random, config);
                    return true;
                }
            }
        }
        return false;
    }

    private static void placeDirt(BlockPos origin, int targetHeight, World level, Random random, Config config) {
        BlockPos.MutableBlockPos working = C.mutable(origin);
        for (int y = origin.getY(); y < targetHeight; ++y) {
            working.setPos(origin.getX(), y, origin.getZ());
            for (int i = 0; i < config.rootPlacementAttempts(); ++i) {
                C.setWithOffset(working, working, random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()), 0,
                        random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()));
                if (config.rootReplaceable().contains(level.getBlockState(working))) {
                    level.setBlockState(working, config.rootStateProvider().getState(random, working), 2 | 16);
                }
                working.setPos(origin.getX(), y, origin.getZ());
            }
        }
    }

    private static void placeRoots(World level, Random random, BlockPos pos, BlockPos.MutableBlockPos working, Config config) {
        for (int i = 0; i < config.hangingRootPlacementAttempts(); ++i) {
            C.setWithOffset(working, pos,
                    random.nextInt(config.hangingRootRadius()) - random.nextInt(config.hangingRootRadius()),
                    random.nextInt(config.hangingRootsVerticalSpan()) - random.nextInt(config.hangingRootsVerticalSpan()),
                    random.nextInt(config.hangingRootRadius()) - random.nextInt(config.hangingRootRadius()));
            if (level.isAirBlock(working)) {
                IBlockState state = config.hangingRootStateProvider().getState(random, working);
                if (C.canSurvive(state, level, working) && C.isFaceSturdy(level.getBlockState(working.up()), level, working, EnumFacing.DOWN)) {
                    level.setBlockState(working, state, 2 | 16);
                }
            }
        }
    }

    @Desugar
    public record Config(PlacedFeature treeFeature, int requiredVerticalSpaceForTree, int levelTestDistance,
                         int maxLevelDeviation, int rootRadius, BlockSet rootReplaceable, StateProvider rootStateProvider,
                         int rootPlacementAttempts, int rootColumnMaxHeight, int hangingRootRadius, int hangingRootsVerticalSpan,
                         StateProvider hangingRootStateProvider, int hangingRootPlacementAttempts,
                         int allowedVerticalWaterForTree, BlockPredicate allowedTreePosition) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(PlacedFeature.parse(o.get("feature")),
                    o.get("required_vertical_space_for_tree").getAsInt(),
                    o.get("level_test_distance").getAsInt(),
                    o.get("max_level_deviation").getAsInt(),
                    o.get("root_radius").getAsInt(),
                    BlockSet.parse(o.get("root_replaceable")),
                    StateProvider.parse(o.get("root_state_provider")),
                    o.get("root_placement_attempts").getAsInt(),
                    o.get("root_column_max_height").getAsInt(),
                    o.get("hanging_root_radius").getAsInt(),
                    o.get("hanging_roots_vertical_span").getAsInt(),
                    StateProvider.parse(o.get("hanging_root_state_provider")),
                    o.get("hanging_root_placement_attempts").getAsInt(),
                    o.get("allowed_vertical_water_for_tree").getAsInt(),
                    BlockPredicate.parse(o.get("allowed_tree_position")));
        }
    }
}
