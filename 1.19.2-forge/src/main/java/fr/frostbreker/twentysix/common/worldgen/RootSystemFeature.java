package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * 26.x root_system feature: the 1.21.1 one plus level_test_distance / max_level_deviation (the "tree" spot must be
 * level ground) and a block holder set for the replaceable roots.
 */
public class RootSystemFeature extends Feature<RootSystemFeature.Config> {
    public RootSystemFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin).isAir()) {
            return false;
        }
        BlockPos.MutableBlockPos working = origin.mutable();
        if (this.placeDirtAndTree(level, context.chunkGenerator(), context.random(), working, origin, context.config())) {
            placeRoots(level, context.random(), origin, working, context.config());
        }
        return true;
    }

    private static boolean spaceForTree(WorldGenLevel level, BlockPos pos, Config config) {
        BlockPos.MutableBlockPos column = pos.mutable();
        for (int i = 1; i <= config.requiredVerticalSpaceForTree(); ++i) {
            column.move(Direction.UP);
            if (!isAllowedTreeSpace(level.getBlockState(column), i, config.allowedVerticalWaterForTree())) {
                return false;
            }
        }
        if (config.levelTestDistance() > 0) {
            BlockPos.MutableBlockPos corner = pos.mutable();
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

    private boolean placeDirtAndTree(WorldGenLevel level, ChunkGenerator generator, RandomSource random,
                                     BlockPos.MutableBlockPos working, BlockPos pos, Config config) {
        for (int y = 0; y < config.rootColumnMaxHeight(); ++y) {
            working.move(Direction.UP);
            if (level.getHeight(Heightmap.Types.WORLD_SURFACE, working.getX(), working.getZ()) < working.getY()) {
                return false;
            }
            if (config.allowedTreePosition().test(level, working) && spaceForTree(level, working, config)) {
                BlockPos below = working.below();
                if (level.getFluidState(below).is(FluidTags.LAVA) || !level.getBlockState(below).getMaterial().isSolid()) {
                    return false;
                }
                if (config.treeFeature().value().place(level, generator, random, working)) {
                    placeDirt(pos, pos.getY() + y, level, random, config);
                    return true;
                }
            }
        }
        return false;
    }

    private static void placeDirt(BlockPos origin, int targetHeight, WorldGenLevel level, RandomSource random, Config config) {
        BlockPos.MutableBlockPos working = origin.mutable();
        for (int y = origin.getY(); y < targetHeight; ++y) {
            working.set(origin.getX(), y, origin.getZ());
            for (int i = 0; i < config.rootPlacementAttempts(); ++i) {
                working.setWithOffset(working, random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()), 0,
                        random.nextInt(config.rootRadius()) - random.nextInt(config.rootRadius()));
                if (level.getBlockState(working).is(config.rootReplaceable())) {
                    level.setBlock(working, config.rootStateProvider().getState(random, working), 2);
                }
                working.setX(origin.getX());
                working.setZ(origin.getZ());
            }
        }
    }

    private static void placeRoots(WorldGenLevel level, RandomSource random, BlockPos pos, BlockPos.MutableBlockPos working, Config config) {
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

    public record Config(Holder<PlacedFeature> treeFeature, int requiredVerticalSpaceForTree, int levelTestDistance,
                         int maxLevelDeviation, int rootRadius, HolderSet<Block> rootReplaceable, BlockStateProvider rootStateProvider,
                         int rootPlacementAttempts, int rootColumnMaxHeight, int hangingRootRadius, int hangingRootsVerticalSpan,
                         BlockStateProvider hangingRootStateProvider, int hangingRootPlacementAttempts,
                         int allowedVerticalWaterForTree, BlockPredicate allowedTreePosition) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                PlacedFeature.CODEC.fieldOf("feature").forGetter(Config::treeFeature),
                Codec.intRange(1, 64).fieldOf("required_vertical_space_for_tree").forGetter(Config::requiredVerticalSpaceForTree),
                Codec.intRange(0, 16).fieldOf("level_test_distance").forGetter(Config::levelTestDistance),
                Codec.intRange(0, 64).fieldOf("max_level_deviation").forGetter(Config::maxLevelDeviation),
                Codec.intRange(1, 64).fieldOf("root_radius").forGetter(Config::rootRadius),
                RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("root_replaceable").forGetter(Config::rootReplaceable),
                BlockStateProvider.CODEC.fieldOf("root_state_provider").forGetter(Config::rootStateProvider),
                Codec.intRange(1, 256).fieldOf("root_placement_attempts").forGetter(Config::rootPlacementAttempts),
                Codec.intRange(1, 4096).fieldOf("root_column_max_height").forGetter(Config::rootColumnMaxHeight),
                Codec.intRange(1, 64).fieldOf("hanging_root_radius").forGetter(Config::hangingRootRadius),
                Codec.intRange(1, 16).fieldOf("hanging_roots_vertical_span").forGetter(Config::hangingRootsVerticalSpan),
                BlockStateProvider.CODEC.fieldOf("hanging_root_state_provider").forGetter(Config::hangingRootStateProvider),
                Codec.intRange(1, 256).fieldOf("hanging_root_placement_attempts").forGetter(Config::hangingRootPlacementAttempts),
                Codec.intRange(1, 64).fieldOf("allowed_vertical_water_for_tree").forGetter(Config::allowedVerticalWaterForTree),
                BlockPredicate.CODEC.fieldOf("allowed_tree_position").forGetter(Config::allowedTreePosition)
        ).apply(i, Config::new));
    }
}
