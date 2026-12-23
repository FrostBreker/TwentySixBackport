package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.PlacedFeature;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.FluidTags;
import java.util.Random;
import net.minecraft.world.ISeedReader;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.Heightmap;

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
        ISeedReader level = context.level();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin).isAir()) {
            return false;
        }
        BlockPos.Mutable working = origin.mutable();
        if (this.placeDirtAndTree(level, context.biome(), context.random(), working, origin, context.config())) {
            placeRoots(level, context.random(), origin, working, context.config());
        }
        return true;
    }

    private static boolean spaceForTree(ISeedReader level, BlockPos pos, Config config) {
        BlockPos.Mutable column = pos.mutable();
        for (int i = 1; i <= config.requiredVerticalSpaceForTree(); ++i) {
            column.move(Direction.UP);
            if (!isAllowedTreeSpace(level.getBlockState(column), i, config.allowedVerticalWaterForTree())) {
                return false;
            }
        }
        if (config.levelTestDistance() > 0) {
            BlockPos.Mutable corner = pos.mutable();
            for (int i = 0; i < 4; ++i) {
                corner.move(Direction.from2DDataValue(i), config.levelTestDistance());
                BlockState below = level.getBlockState(corner.below(config.maxLevelDeviation()));
                BlockState above = level.getBlockState(corner.above(config.maxLevelDeviation()));
                if (below.isAir() || !above.isAir()) {
                    return false;
                }
                corner.set(pos);
            }
        }
        return true;
    }

    private static boolean isAllowedTreeSpace(BlockState state, int blocksAboveOrigin, int allowedWater) {
        if (state.isAir()) {
            return true;
        }
        return blocksAboveOrigin + 1 <= allowedWater && state.getFluidState().is(FluidTags.WATER);
    }

    private boolean placeDirtAndTree(ISeedReader level, BlockPredicate biome, Random random,
                                     BlockPos.Mutable working, BlockPos pos, Config config) {
        for (int y = 0; y < config.rootColumnMaxHeight(); ++y) {
            working.move(Direction.UP);
            if (level.getHeight(Heightmap.Type.WORLD_SURFACE, working.getX(), working.getZ()) < working.getY()) {
                return false;
            }
            if (config.allowedTreePosition().test(level, working) && spaceForTree(level, working, config)) {
                BlockPos below = working.below();
                if (level.getFluidState(below).is(FluidTags.LAVA) || !level.getBlockState(below).getMaterial().isSolid()) {
                    return false;
                }
                if (config.treeFeature().place(level, random, working.immutable(), biome)) {
                    placeDirt(pos, pos.getY() + y, level, random, config);
                    return true;
                }
            }
        }
        return false;
    }

    private static void placeDirt(BlockPos origin, int targetHeight, ISeedReader level, Random random, Config config) {
        BlockPos.Mutable working = origin.mutable();
        for (int y = origin.getY(); y < targetHeight; ++y) {
            working.set(origin.getX(), y, origin.getZ());
            for (int i = 0; i < config.rootPlacementAttempts(); ++i) {
                working.setWithOffset(working, random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()), 0,
                        random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()));
                if (config.rootReplaceable().contains(level.getBlockState(working))) {
                    level.setBlock(working, config.rootStateProvider().getState(random, working), 2);
                }
                working.setX(origin.getX());
                working.setZ(origin.getZ());
            }
        }
    }

    private static void placeRoots(ISeedReader level, Random random, BlockPos pos, BlockPos.Mutable working, Config config) {
        for (int i = 0; i < config.hangingRootPlacementAttempts(); ++i) {
            working.setWithOffset(pos,
                    random.nextInt(config.hangingRootRadius()) - random.nextInt(config.hangingRootRadius()),
                    random.nextInt(config.hangingRootsVerticalSpan()) - random.nextInt(config.hangingRootsVerticalSpan()),
                    random.nextInt(config.hangingRootRadius()) - random.nextInt(config.hangingRootRadius()));
            if (level.isEmptyBlock(working)) {
                BlockState state = config.hangingRootStateProvider().getState(random, working);
                if (state.canSurvive(level, working) && level.getBlockState(working.above()).isFaceSturdy(level, working, Direction.DOWN)) {
                    level.setBlock(working, state, 2);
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
