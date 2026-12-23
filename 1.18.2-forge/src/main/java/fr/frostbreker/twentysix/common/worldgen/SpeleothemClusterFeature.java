package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import java.util.Random;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ClampedNormalFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/**
 * 26.x speleothem_cluster: dripstone_cluster generalized to any base block and pointed block, with placement options.
 * Rewritten for 1.21.1.
 */
public class SpeleothemClusterFeature extends Feature<SpeleothemClusterFeature.Config> {
    public SpeleothemClusterFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config c = context.config();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        Random random = context.random();
        if (!SpeleothemUtils.isEmptyOrWater(level, origin)) {
            return false;
        }
        int height = c.height.sample(random);
        float wetness = c.wetness.sample(random);
        float density = c.density.sample(random);
        int xRadius = c.radius.sample(random);
        int zRadius = c.radius.sample(random);
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            for (int dz = -zRadius; dz <= zRadius; dz++) {
                double chance = c.chanceOfSpeleothem(xRadius, zRadius, dx, dz);
                placeColumn(c, level, random, origin.offset(dx, 0, dz), dx, dz, wetness, chance, height, density);
            }
        }
        return true;
    }

    private static boolean canPlaceAt(BlockState state, boolean allowWater) {
        return allowWater ? SpeleothemUtils.isEmptyOrWater(state) : state.isAir();
    }

    private static int getAvailableHeight(WorldGenLevel level, BlockPos basePos, Direction direction, int desired, Predicate<BlockState> canPlace) {
        BlockPos pos = basePos;
        int i = 0;
        while (i < desired && canPlace.test(level.getBlockState(pos))) {
            i++;
            pos = pos.relative(direction);
        }
        return i;
    }

    private static void placeColumn(Config c, WorldGenLevel level, Random random, BlockPos pos, int dx, int dz, float chanceOfWater,
                                    double chanceOfSpeleothem, int clusterHeight, float density) {
        Predicate<BlockState> canPlace = state -> canPlaceAt(state, c.placementOptions.allowWaterPlacement());
        Optional<Column> scanned = Column.scan(level, pos, c.floorToCeilingSearchRange, canPlace, SpeleothemUtils::isNeitherEmptyNorWater);
        if (scanned.isEmpty()) {
            return;
        }
        Column column = scanned.get();
        Column filtered = c.filterPlacementColumn(column);
        OptionalInt ceiling = filtered.getCeiling();
        OptionalInt floor0 = filtered.getFloor();
        if (ceiling.isEmpty() && floor0.isEmpty()) {
            return;
        }
        boolean water = random.nextFloat() < chanceOfWater;
        Column withPool;
        if (water && floor0.isPresent() && c.canPlacePool(level, pos.atY(floor0.getAsInt()))) {
            int floorY = floor0.getAsInt();
            withPool = filtered.withFloor(OptionalInt.of(floorY - 1));
            level.setBlock(pos.atY(floorY), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
        } else {
            withPool = filtered;
        }
        OptionalInt floor = withPool.getFloor();
        boolean stalactite = random.nextDouble() < chanceOfSpeleothem;
        int stalactiteHeight;
        if (ceiling.isPresent() && stalactite && !isLava(level, pos.atY(ceiling.getAsInt()))) {
            int thickness = c.speleothemBlockLayerThickness.sample(random);
            c.replaceBlocksWithBaseBlocks(level, pos.atY(ceiling.getAsInt()), thickness, Direction.UP);
            int max = c.getMaxHeightForThisColumn(column, clusterHeight);
            if (c.placementOptions.placementMode() == PlacementMode.FLOOR_AND_CEILING && floor.isPresent()) {
                max = Math.min(clusterHeight, ceiling.getAsInt() - floor.getAsInt());
            }
            stalactiteHeight = c.getSpeleothemHeight(random, dx, dz, density, max);
        } else {
            stalactiteHeight = 0;
        }
        boolean stalagmite = random.nextDouble() < chanceOfSpeleothem;
        int stalagmiteHeight;
        if (floor.isPresent() && stalagmite && !isLava(level, pos.atY(floor.getAsInt()))) {
            int thickness = c.speleothemBlockLayerThickness.sample(random);
            c.replaceBlocksWithBaseBlocks(level, pos.atY(floor.getAsInt()), thickness, Direction.DOWN);
            if (ceiling.isPresent()) {
                stalagmiteHeight = Math.max(0, stalactiteHeight + Mth.randomBetweenInclusive(random,
                        -c.maxStalagmiteStalactiteHeightDiff, c.maxStalagmiteStalactiteHeightDiff));
            } else {
                stalagmiteHeight = c.getSpeleothemHeight(random, dx, dz, density, c.getMaxHeightForThisColumn(column, clusterHeight));
            }
        } else {
            stalagmiteHeight = 0;
        }
        int down;
        int up;
        if (ceiling.isPresent() && floor.isPresent() && ceiling.getAsInt() - stalactiteHeight <= floor.getAsInt() + stalagmiteHeight) {
            int floorY = floor.getAsInt();
            int ceilingY = ceiling.getAsInt();
            int low = Math.max(ceilingY - stalactiteHeight, floorY + 1);
            int high = Math.min(floorY + stalagmiteHeight, ceilingY - 1);
            int meet = Mth.randomBetweenInclusive(random, low, high + 1);
            down = ceilingY - meet;
            up = meet - 1 - floorY;
        } else {
            down = stalactiteHeight;
            up = stalagmiteHeight;
        }
        if (ceiling.isPresent()) {
            down = getAvailableHeight(level, pos.atY(ceiling.getAsInt() - 1), Direction.DOWN, down, canPlace);
        }
        if (floor.isPresent()) {
            up = getAvailableHeight(level, pos.atY(floor.getAsInt() + 1), Direction.UP, up, canPlace);
        }
        boolean merged = random.nextBoolean() && down > 0 && up > 0 && withPool.getHeight().isPresent()
                && down + up == withPool.getHeight().getAsInt();
        Block base = c.baseBlock.getBlock();
        Block pointed = c.pointedBlock.getBlock();
        if (ceiling.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, pos.atY(ceiling.getAsInt() - 1), Direction.DOWN, down, merged, base, pointed,
                    c.replaceableBlocks, c.placementOptions.baseBlockTransformer());
        }
        if (floor.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, pos.atY(floor.getAsInt() + 1), Direction.UP, up, merged, base, pointed,
                    c.replaceableBlocks, c.placementOptions.baseBlockTransformer());
        }
    }

    private static boolean isLava(LevelReader level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.LAVA);
    }

    public enum PlacementMode implements StringRepresentable {
        FLOOR_AND_CEILING("floor_and_ceiling"),
        FLOOR_ONLY("floor_only"),
        CEILING_ONLY("ceiling_only");

        public static final Codec<PlacementMode> CODEC = StringRepresentable.fromEnum(PlacementMode::values, n -> PlacementMode.valueOf(n.toUpperCase(java.util.Locale.ROOT)));
        private final String name;

        PlacementMode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public record PlacementOptions(PlacementMode placementMode, SpeleothemUtils.BaseBlockTransformer baseBlockTransformer,
                                   boolean allowWaterPlacement) {
        public static final PlacementOptions DEFAULT = new PlacementOptions(PlacementMode.FLOOR_AND_CEILING, SpeleothemUtils.BaseBlockTransformer.NONE, true);
        public static final Codec<PlacementOptions> CODEC = RecordCodecBuilder.create(i -> i.group(
                PlacementMode.CODEC.fieldOf("placement_mode").forGetter(PlacementOptions::placementMode),
                SpeleothemUtils.BaseBlockTransformer.CODEC.fieldOf("base_block_transformer").forGetter(PlacementOptions::baseBlockTransformer),
                Codec.BOOL.fieldOf("allow_water_placement").forGetter(PlacementOptions::allowWaterPlacement)
        ).apply(i, PlacementOptions::new));
    }

    public record Config(BlockState baseBlock, BlockState pointedBlock, HolderSet<Block> replaceableBlocks, int floorToCeilingSearchRange,
                         IntProvider height, IntProvider radius, int maxStalagmiteStalactiteHeightDiff, int heightDeviation,
                         IntProvider speleothemBlockLayerThickness, FloatProvider density, FloatProvider wetness,
                         float chanceOfSpeleothemAtMaxDistanceFromCenter, int maxDistanceFromEdgeAffectingChanceOfSpeleothem,
                         int maxDistanceFromCenterAffectingHeightBias, PlacementOptions placementOptions) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.fieldOf("base_block").forGetter(Config::baseBlock),
                BlockState.CODEC.fieldOf("pointed_block").forGetter(Config::pointedBlock),
                RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("replaceable_blocks").forGetter(Config::replaceableBlocks),
                Codec.intRange(1, 512).fieldOf("floor_to_ceiling_search_range").forGetter(Config::floorToCeilingSearchRange),
                IntProvider.codec(1, 128).fieldOf("height").forGetter(Config::height),
                IntProvider.codec(1, 128).fieldOf("radius").forGetter(Config::radius),
                Codec.intRange(0, 64).fieldOf("max_stalagmite_stalactite_height_diff").forGetter(Config::maxStalagmiteStalactiteHeightDiff),
                Codec.intRange(1, 64).fieldOf("height_deviation").forGetter(Config::heightDeviation),
                IntProvider.codec(0, 128).fieldOf("speleothem_block_layer_thickness").forGetter(Config::speleothemBlockLayerThickness),
                FloatProvider.codec(0.0F, 2.0F).fieldOf("density").forGetter(Config::density),
                FloatProvider.codec(0.0F, 2.0F).fieldOf("wetness").forGetter(Config::wetness),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_speleothem_at_max_distance_from_center").forGetter(Config::chanceOfSpeleothemAtMaxDistanceFromCenter),
                Codec.intRange(1, 64).fieldOf("max_distance_from_edge_affecting_chance_of_speleothem").forGetter(Config::maxDistanceFromEdgeAffectingChanceOfSpeleothem),
                Codec.intRange(1, 64).fieldOf("max_distance_from_center_affecting_height_bias").forGetter(Config::maxDistanceFromCenterAffectingHeightBias),
                PlacementOptions.CODEC.optionalFieldOf("placement_options", PlacementOptions.DEFAULT).forGetter(Config::placementOptions)
        ).apply(i, Config::new));

        Column filterPlacementColumn(Column scanned) {
            OptionalInt floor = this.placementOptions.placementMode() != PlacementMode.CEILING_ONLY ? scanned.getFloor() : OptionalInt.empty();
            OptionalInt ceiling = this.placementOptions.placementMode() != PlacementMode.FLOOR_ONLY ? scanned.getCeiling() : OptionalInt.empty();
            return Column.create(floor, ceiling);
        }

        int getMaxHeightForThisColumn(Column scanned, int clusterHeight) {
            return this.placementOptions.placementMode() != PlacementMode.FLOOR_AND_CEILING && scanned.getHeight().isPresent()
                    ? Math.min(clusterHeight, scanned.getHeight().getAsInt()) : clusterHeight;
        }

        int getSpeleothemHeight(Random random, int dx, int dz, float density, int maxHeight) {
            if (random.nextFloat() > density) {
                return 0;
            }
            int distance = Math.abs(dx) + Math.abs(dz);
            float mean = (float) Mth.clampedMap(distance, 0.0D, this.maxDistanceFromCenterAffectingHeightBias, maxHeight / 2.0D, 0.0D);
            return (int) ClampedNormalFloat.sample(random, mean, this.heightDeviation, 0.0F, maxHeight);
        }

        boolean canPlacePool(WorldGenLevel level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.WATER) || state.is(this.baseBlock.getBlock()) || state.is(this.pointedBlock.getBlock())) {
                return false;
            }
            if (level.getBlockState(pos.above()).getFluidState().is(FluidTags.WATER)) {
                return false;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (!canBeAdjacentToWater(level, pos.relative(direction))) {
                    return false;
                }
            }
            return canBeAdjacentToWater(level, pos.below());
        }

        private static boolean canBeAdjacentToWater(LevelAccessor level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.getFluidState().is(FluidTags.WATER);
        }

        void replaceBlocksWithBaseBlocks(WorldGenLevel level, BlockPos first, int maxCount, Direction direction) {
            BlockPos.MutableBlockPos cursor = first.mutable();
            for (int i = 0; i < maxCount; i++) {
                if (!SpeleothemUtils.placeBaseBlockIfPossible(level, cursor, this.baseBlock.getBlock(), this.replaceableBlocks)) {
                    return;
                }
                cursor.move(direction);
            }
        }

        double chanceOfSpeleothem(int xRadius, int zRadius, int dx, int dz) {
            int edge = Math.min(xRadius - Math.abs(dx), zRadius - Math.abs(dz));
            return Mth.clampedMap((float) edge, 0.0F, (float) this.maxDistanceFromEdgeAffectingChanceOfSpeleothem,
                    this.chanceOfSpeleothemAtMaxDistanceFromCenter, 1.0F);
        }
    }
}
