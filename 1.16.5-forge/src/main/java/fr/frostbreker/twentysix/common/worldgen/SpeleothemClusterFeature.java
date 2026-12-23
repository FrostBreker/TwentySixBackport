package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.Column;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.FloatProvider;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.IntProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.MathHelper;
import java.util.Random;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.ISeedReader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/**
 * 26.x speleothem_cluster: dripstone_cluster generalized to any base block and pointed block, with placement options.
 * Rewritten for 1.21.1.
 */
public class SpeleothemClusterFeature extends GenFeature<SpeleothemClusterFeature.Config> {
    public SpeleothemClusterFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config c = context.config();
        ISeedReader level = context.level();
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

    private static int getAvailableHeight(ISeedReader level, BlockPos basePos, Direction direction, int desired, Predicate<BlockState> canPlace) {
        BlockPos pos = basePos;
        int i = 0;
        while (i < desired && canPlace.test(level.getBlockState(pos))) {
            i++;
            pos = pos.relative(direction);
        }
        return i;
    }

    private static void placeColumn(Config c, ISeedReader level, Random random, BlockPos pos, int dx, int dz, float chanceOfWater,
                                    double chanceOfSpeleothem, int clusterHeight, float density) {
        Predicate<BlockState> canPlace = state -> canPlaceAt(state, c.placementOptions.allowWaterPlacement());
        Optional<Column> scanned = Column.scan(level, pos, c.floorToCeilingSearchRange, canPlace, SpeleothemUtils::isNeitherEmptyNorWater);
        if (!scanned.isPresent()) {
            return;
        }
        Column column = scanned.get();
        Column filtered = c.filterPlacementColumn(column);
        OptionalInt ceiling = filtered.getCeiling();
        OptionalInt floor0 = filtered.getFloor();
        if (!ceiling.isPresent() && !floor0.isPresent()) {
            return;
        }
        boolean water = random.nextFloat() < chanceOfWater;
        Column withPool;
        if (water && floor0.isPresent() && c.canPlacePool(level, SpeleothemUtils.atY(pos, floor0.getAsInt()))) {
            int floorY = floor0.getAsInt();
            withPool = filtered.withFloor(OptionalInt.of(floorY - 1));
            level.setBlock(SpeleothemUtils.atY(pos, floorY), Blocks.WATER.defaultBlockState(), 2);
        } else {
            withPool = filtered;
        }
        OptionalInt floor = withPool.getFloor();
        boolean stalactite = random.nextDouble() < chanceOfSpeleothem;
        int stalactiteHeight;
        if (ceiling.isPresent() && stalactite && !isLava(level, SpeleothemUtils.atY(pos, ceiling.getAsInt()))) {
            int thickness = c.speleothemBlockLayerThickness.sample(random);
            c.replaceBlocksWithBaseBlocks(level, SpeleothemUtils.atY(pos, ceiling.getAsInt()), thickness, Direction.UP);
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
        if (floor.isPresent() && stalagmite && !isLava(level, SpeleothemUtils.atY(pos, floor.getAsInt()))) {
            int thickness = c.speleothemBlockLayerThickness.sample(random);
            c.replaceBlocksWithBaseBlocks(level, SpeleothemUtils.atY(pos, floor.getAsInt()), thickness, Direction.DOWN);
            if (ceiling.isPresent()) {
                stalagmiteHeight = Math.max(0, stalactiteHeight + IntProvider.between(random,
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
            int meet = IntProvider.between(random, low, high + 1);
            down = ceilingY - meet;
            up = meet - 1 - floorY;
        } else {
            down = stalactiteHeight;
            up = stalagmiteHeight;
        }
        if (ceiling.isPresent()) {
            down = getAvailableHeight(level, SpeleothemUtils.atY(pos, ceiling.getAsInt() - 1), Direction.DOWN, down, canPlace);
        }
        if (floor.isPresent()) {
            up = getAvailableHeight(level, SpeleothemUtils.atY(pos, floor.getAsInt() + 1), Direction.UP, up, canPlace);
        }
        boolean merged = random.nextBoolean() && down > 0 && up > 0 && withPool.getHeight().isPresent()
                && down + up == withPool.getHeight().getAsInt();
        Block base = c.baseBlock.getBlock();
        Block pointed = c.pointedBlock.getBlock();
        if (ceiling.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, SpeleothemUtils.atY(pos, ceiling.getAsInt() - 1), Direction.DOWN, down, merged, base, pointed,
                    c.replaceableBlocks, c.placementOptions.baseBlockTransformer());
        }
        if (floor.isPresent()) {
            SpeleothemUtils.growSpeleothem(level, SpeleothemUtils.atY(pos, floor.getAsInt() + 1), Direction.UP, up, merged, base, pointed,
                    c.replaceableBlocks, c.placementOptions.baseBlockTransformer());
        }
    }

    private static boolean isLava(IWorldReader level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.LAVA);
    }

    public enum PlacementMode {
        FLOOR_AND_CEILING,
        FLOOR_ONLY,
        CEILING_ONLY
    }

    @Desugar
    public record PlacementOptions(PlacementMode placementMode, SpeleothemUtils.BaseBlockTransformer baseBlockTransformer,
                                   boolean allowWaterPlacement) {
        public static final PlacementOptions DEFAULT = new PlacementOptions(PlacementMode.FLOOR_AND_CEILING, SpeleothemUtils.BaseBlockTransformer.NONE, true);
        static PlacementOptions parse(JsonObject o) {
            return new PlacementOptions(PlacementMode.valueOf(o.get("placement_mode").getAsString().toUpperCase(Locale.ROOT)),
                    SpeleothemUtils.BaseBlockTransformer.valueOf(o.get("base_block_transformer").getAsString().toUpperCase(Locale.ROOT)),
                    o.get("allow_water_placement").getAsBoolean());
        }
    }

    @Desugar
    public record Config(BlockState baseBlock, BlockState pointedBlock, BlockSet replaceableBlocks, int floorToCeilingSearchRange,
                         IntProvider height, IntProvider radius, int maxStalagmiteStalactiteHeightDiff, int heightDeviation,
                         IntProvider speleothemBlockLayerThickness, FloatProvider density, FloatProvider wetness,
                         float chanceOfSpeleothemAtMaxDistanceFromCenter, int maxDistanceFromEdgeAffectingChanceOfSpeleothem,
                         int maxDistanceFromCenterAffectingHeightBias, PlacementOptions placementOptions) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(Gen.state(o.get("base_block")),
                    Gen.state(o.get("pointed_block")),
                    BlockSet.parse(o.get("replaceable_blocks")),
                    o.get("floor_to_ceiling_search_range").getAsInt(),
                    IntProvider.parse(o.get("height")),
                    IntProvider.parse(o.get("radius")),
                    o.get("max_stalagmite_stalactite_height_diff").getAsInt(),
                    o.get("height_deviation").getAsInt(),
                    IntProvider.parse(o.get("speleothem_block_layer_thickness")),
                    FloatProvider.parse(o.get("density")),
                    FloatProvider.parse(o.get("wetness")),
                    o.get("chance_of_speleothem_at_max_distance_from_center").getAsFloat(),
                    o.get("max_distance_from_edge_affecting_chance_of_speleothem").getAsInt(),
                    o.get("max_distance_from_center_affecting_height_bias").getAsInt(),
                    o.has("placement_options") ? PlacementOptions.parse(o.getAsJsonObject("placement_options")) : PlacementOptions.DEFAULT);
        }

        Column filterPlacementColumn(Column scanned) {
            OptionalInt floor = this.placementOptions.placementMode() != PlacementMode.CEILING_ONLY ? scanned.getFloor() : OptionalInt.empty();
            OptionalInt ceiling = this.placementOptions.placementMode() != PlacementMode.FLOOR_ONLY ? scanned.getCeiling() : OptionalInt.empty();
            return new Column(floor, ceiling);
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
            float mean = (float) MathHelper.clampedLerp(maxHeight / 2.0D, 0.0D, (double) distance / this.maxDistanceFromCenterAffectingHeightBias);
            return (int) MathHelper.clamp(mean + (float) random.nextGaussian() * this.heightDeviation, 0.0F, maxHeight);
        }

        boolean canPlacePool(ISeedReader level, BlockPos pos) {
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

        private static boolean canBeAdjacentToWater(IWorld level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.getFluidState().is(FluidTags.WATER);
        }

        void replaceBlocksWithBaseBlocks(ISeedReader level, BlockPos first, int maxCount, Direction direction) {
            BlockPos.Mutable cursor = first.mutable();
            for (int i = 0; i < maxCount; i++) {
                if (!SpeleothemUtils.placeBaseBlockIfPossible(level, cursor, this.baseBlock.getBlock(), this.replaceableBlocks)) {
                    return;
                }
                cursor.move(direction);
            }
        }

        double chanceOfSpeleothem(int xRadius, int zRadius, int dx, int dz) {
            int edge = Math.min(xRadius - Math.abs(dx), zRadius - Math.abs(dz));
            return MathHelper.clampedLerp(this.chanceOfSpeleothemAtMaxDistanceFromCenter, 1.0D,
                    (double) edge / this.maxDistanceFromEdgeAffectingChanceOfSpeleothem);
        }
    }
}
