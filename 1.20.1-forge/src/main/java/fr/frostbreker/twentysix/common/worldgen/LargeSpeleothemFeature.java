package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * 26.x large_speleothem: large_dripstone generalized to any base block. Rewritten for 1.21.1.
 */
public class LargeSpeleothemFeature extends Feature<LargeSpeleothemFeature.Config> {
    public LargeSpeleothemFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config c = context.config();
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (!SpeleothemUtils.isEmptyOrWater(level, origin)) {
            return false;
        }
        Optional<Column> scanned = Column.scan(level, origin, c.floorToCeilingSearchRange, SpeleothemUtils::isEmptyOrWater,
                state -> SpeleothemUtils.isBaseOrLava(state, c.baseBlock.getBlock(), c.replaceableBlocks));
        if (scanned.isEmpty() || !(scanned.get() instanceof Column.Range range) || range.height() < 4) {
            return false;
        }
        int byHeight = (int) (range.height() * c.maxColumnRadiusToCaveHeightRatio);
        int maxRadius = Mth.clamp(byHeight, c.columnRadius.getMinValue(), c.columnRadius.getMaxValue());
        int radius = Mth.randomBetweenInclusive(random, c.columnRadius.getMinValue(), maxRadius);
        LargeSpeleothem stalactite = make(c.baseBlock, origin.atY(range.ceiling() - 1), false, random, radius, c.stalactiteBluntness, c.heightScale);
        LargeSpeleothem stalagmite = make(c.baseBlock, origin.atY(range.floor() + 1), true, random, radius, c.stalagmiteBluntness, c.heightScale);
        WindOffsetter wind;
        if (stalactite.isSuitableForWind(c.minRadiusForWind, c.minBluntnessForWind) && stalagmite.isSuitableForWind(c.minRadiusForWind, c.minBluntnessForWind)) {
            wind = new WindOffsetter(origin.getY(), random, c.windSpeed, 16 - radius);
        } else {
            wind = WindOffsetter.noWind();
        }
        boolean placeStalactite = stalactite.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(level, wind);
        boolean placeStalagmite = stalagmite.moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(level, wind);
        if (placeStalactite) {
            stalactite.placeBlocks(level, random, wind);
        }
        if (placeStalagmite) {
            stalagmite.placeBlocks(level, random, wind);
        }
        return true;
    }

    private static LargeSpeleothem make(BlockState baseBlock, BlockPos root, boolean pointingUp, RandomSource random, int radius,
                                        FloatProvider bluntness, FloatProvider heightScale) {
        return new LargeSpeleothem(baseBlock, root, pointingUp, radius, bluntness.sample(random), heightScale.sample(random));
    }

    public record Config(BlockState baseBlock, HolderSet<Block> replaceableBlocks, int floorToCeilingSearchRange, IntProvider columnRadius,
                         FloatProvider heightScale, float maxColumnRadiusToCaveHeightRatio, FloatProvider stalactiteBluntness,
                         FloatProvider stalagmiteBluntness, FloatProvider windSpeed, int minRadiusForWind,
                         float minBluntnessForWind) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockState.CODEC.fieldOf("base_block").forGetter(Config::baseBlock),
                RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replaceable_blocks").forGetter(Config::replaceableBlocks),
                Codec.intRange(1, 512).optionalFieldOf("floor_to_ceiling_search_range", 30).forGetter(Config::floorToCeilingSearchRange),
                IntProvider.codec(1, 16).fieldOf("column_radius").forGetter(Config::columnRadius),
                FloatProvider.codec(0.0F, 20.0F).fieldOf("height_scale").forGetter(Config::heightScale),
                Codec.floatRange(0.1F, 1.0F).fieldOf("max_column_radius_to_cave_height_ratio").forGetter(Config::maxColumnRadiusToCaveHeightRatio),
                FloatProvider.codec(0.1F, 10.0F).fieldOf("stalactite_bluntness").forGetter(Config::stalactiteBluntness),
                FloatProvider.codec(0.1F, 10.0F).fieldOf("stalagmite_bluntness").forGetter(Config::stalagmiteBluntness),
                FloatProvider.codec(0.0F, 2.0F).fieldOf("wind_speed").forGetter(Config::windSpeed),
                Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter(Config::minRadiusForWind),
                Codec.floatRange(0.0F, 5.0F).fieldOf("min_bluntness_for_wind").forGetter(Config::minBluntnessForWind)
        ).apply(i, Config::new));
    }

    private static final class LargeSpeleothem {
        private final BlockState baseBlock;
        private BlockPos root;
        private final boolean pointingUp;
        private int radius;
        private final double bluntness;
        private final double scale;

        LargeSpeleothem(BlockState baseBlock, BlockPos root, boolean pointingUp, int radius, double bluntness, double scale) {
            this.baseBlock = baseBlock;
            this.root = root;
            this.pointingUp = pointingUp;
            this.radius = radius;
            this.bluntness = bluntness;
            this.scale = scale;
        }

        private int getHeight() {
            return this.getHeightAtRadius(0.0F);
        }

        boolean moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(WorldGenLevel level, WindOffsetter wind) {
            while (this.radius > 1) {
                BlockPos.MutableBlockPos cursor = this.root.mutable();
                int steps = Math.min(10, this.getHeight());
                for (int i = 0; i < steps; i++) {
                    if (level.getBlockState(cursor).is(Blocks.LAVA)) {
                        return false;
                    }
                    if (SpeleothemUtils.isCircleMostlyEmbeddedInStone(level, wind.offset(cursor), this.radius)) {
                        this.root = cursor;
                        return true;
                    }
                    cursor.move(this.pointingUp ? Direction.DOWN : Direction.UP);
                }
                this.radius /= 2;
            }
            return false;
        }

        private int getHeightAtRadius(float checkRadius) {
            return (int) SpeleothemUtils.getSpeleothemHeight(checkRadius, this.radius, this.scale, this.bluntness);
        }

        void placeBlocks(WorldGenLevel level, RandomSource random, WindOffsetter wind) {
            for (int dx = -this.radius; dx <= this.radius; dx++) {
                for (int dz = -this.radius; dz <= this.radius; dz++) {
                    float distance = Mth.sqrt(dx * dx + dz * dz);
                    if (distance > this.radius) {
                        continue;
                    }
                    int height = this.getHeightAtRadius(distance);
                    if (height <= 0) {
                        continue;
                    }
                    if (random.nextFloat() < 0.2D) {
                        height = (int) (height * Mth.randomBetween(random, 0.8F, 1.0F));
                    }
                    BlockPos.MutableBlockPos cursor = this.root.offset(dx, 0, dz).mutable();
                    boolean placed = false;
                    int limit = this.pointingUp ? level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cursor.getX(), cursor.getZ()) : Integer.MAX_VALUE;
                    for (int i = 0; i < height && cursor.getY() < limit; i++) {
                        BlockPos pos = wind.offset(cursor);
                        if (SpeleothemUtils.isEmptyOrWaterOrLava(level, pos)) {
                            placed = true;
                            level.setBlock(pos, this.baseBlock.getBlock().defaultBlockState(), Block.UPDATE_CLIENTS);
                        } else if (placed && level.getBlockState(pos).is(BlockTags.BASE_STONE_OVERWORLD)) {
                            break;
                        }
                        cursor.move(this.pointingUp ? Direction.UP : Direction.DOWN);
                    }
                }
            }
        }

        boolean isSuitableForWind(int minRadius, float minBluntness) {
            return this.radius >= minRadius && this.bluntness >= minBluntness;
        }
    }

    private static final class WindOffsetter {
        private final int originY;
        @Nullable
        private final Vec3 windSpeed;
        private final int maxOffset;

        WindOffsetter(int originY, RandomSource random, FloatProvider range, int maxOffset) {
            this.originY = originY;
            this.maxOffset = maxOffset;
            float speed = range.sample(random);
            float angle = Mth.randomBetween(random, 0.0F, (float) Math.PI);
            this.windSpeed = new Vec3(Mth.cos(angle) * speed, 0.0D, Mth.sin(angle) * speed);
        }

        private WindOffsetter() {
            this.originY = 0;
            this.windSpeed = null;
            this.maxOffset = 0;
        }

        static WindOffsetter noWind() {
            return new WindOffsetter();
        }

        BlockPos offset(BlockPos pos) {
            if (this.windSpeed == null) {
                return pos;
            }
            Vec3 offset = this.windSpeed.scale(this.originY - pos.getY());
            int dx = Mth.clamp(Mth.floor(offset.x), -this.maxOffset, this.maxOffset);
            int dz = Mth.clamp(Mth.floor(offset.z), -this.maxOffset, this.maxOffset);
            return pos.offset(dx, 0, dz);
        }
    }
}
