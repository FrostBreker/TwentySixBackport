package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import fr.frostbreker.twentysix.common.gen.Column;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.FloatProvider;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.Heightmap;
import fr.frostbreker.twentysix.common.gen.IntProvider;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;

/**
 * 26.x large_speleothem: large_dripstone generalized to any base block. Rewritten for 1.21.1.
 */
public class LargeSpeleothemFeature extends GenFeature<LargeSpeleothemFeature.Config> {
    public LargeSpeleothemFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config c = context.config();
        World level = context.level();
        BlockPos origin = context.origin();
        Random random = context.random();
        if (!SpeleothemUtils.isEmptyOrWater(level, origin)) {
            return false;
        }
        Optional<Column> scanned = Column.scan(level, origin, c.floorToCeilingSearchRange, SpeleothemUtils::isEmptyOrWater,
                state -> SpeleothemUtils.isBaseOrLava(state, c.baseBlock.getBlock(), c.replaceableBlocks));
        if (!scanned.isPresent() || !scanned.get().getHeight().isPresent() || scanned.get().getHeight().getAsInt() < 4) {
            return false;
        }
        int height = scanned.get().getHeight().getAsInt();
        int ceiling = scanned.get().getCeiling().getAsInt();
        int floor = scanned.get().getFloor().getAsInt();
        int byHeight = (int) (height * c.maxColumnRadiusToCaveHeightRatio);
        int maxRadius = MathHelper.clamp(byHeight, c.minColumnRadius, c.maxColumnRadius);
        int radius = IntProvider.between(random, c.minColumnRadius, maxRadius);
        LargeSpeleothem stalactite = make(c.baseBlock, SpeleothemUtils.atY(origin, ceiling - 1), false, random, radius, c.stalactiteBluntness, c.heightScale);
        LargeSpeleothem stalagmite = make(c.baseBlock, SpeleothemUtils.atY(origin, floor + 1), true, random, radius, c.stalagmiteBluntness, c.heightScale);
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

    private static LargeSpeleothem make(IBlockState baseBlock, BlockPos root, boolean pointingUp, Random random, int radius,
                                        FloatProvider bluntness, FloatProvider heightScale) {
        return new LargeSpeleothem(baseBlock, root, pointingUp, radius, bluntness.sample(random), heightScale.sample(random));
    }

    @Desugar
    public record Config(IBlockState baseBlock, BlockSet replaceableBlocks, int floorToCeilingSearchRange, int minColumnRadius, int maxColumnRadius,
                         FloatProvider heightScale, float maxColumnRadiusToCaveHeightRatio, FloatProvider stalactiteBluntness,
                         FloatProvider stalagmiteBluntness, FloatProvider windSpeed, int minRadiusForWind,
                         float minBluntnessForWind) {
        /** Reads the config of the later versions' feature file. */
        static Config parse(JsonObject o) {
            return new Config(Gen.state(o.get("base_block")),
                    BlockSet.parse(o.get("replaceable_blocks")),
                    Gen.getInt(o, "floor_to_ceiling_search_range", 30),
                    o.getAsJsonObject("column_radius").getAsJsonObject("value").get("min_inclusive").getAsInt(),
                    o.getAsJsonObject("column_radius").getAsJsonObject("value").get("max_inclusive").getAsInt(),
                    FloatProvider.parse(o.get("height_scale")),
                    o.get("max_column_radius_to_cave_height_ratio").getAsFloat(),
                    FloatProvider.parse(o.get("stalactite_bluntness")),
                    FloatProvider.parse(o.get("stalagmite_bluntness")),
                    FloatProvider.parse(o.get("wind_speed")),
                    o.get("min_radius_for_wind").getAsInt(),
                    o.get("min_bluntness_for_wind").getAsFloat());
        }
    }

    private static final class LargeSpeleothem {
        private final IBlockState baseBlock;
        private BlockPos root;
        private final boolean pointingUp;
        private int radius;
        private final double bluntness;
        private final double scale;

        LargeSpeleothem(IBlockState baseBlock, BlockPos root, boolean pointingUp, int radius, double bluntness, double scale) {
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

        boolean moveBackUntilBaseIsInsideStoneAndShrinkRadiusIfNecessary(World level, WindOffsetter wind) {
            while (this.radius > 1) {
                BlockPos.MutableBlockPos cursor = C.mutable(this.root);
                int steps = Math.min(10, this.getHeight());
                for (int i = 0; i < steps; i++) {
                    if (C.is(level.getBlockState(cursor), Blocks.LAVA)) {
                        return false;
                    }
                    if (SpeleothemUtils.isCircleMostlyEmbeddedInStone(level, wind.offset(cursor), this.radius)) {
                        this.root = cursor;
                        return true;
                    }
                    cursor.move(this.pointingUp ? EnumFacing.DOWN : EnumFacing.UP);
                }
                this.radius /= 2;
            }
            return false;
        }

        private int getHeightAtRadius(float checkRadius) {
            return (int) SpeleothemUtils.getSpeleothemHeight(checkRadius, this.radius, this.scale, this.bluntness);
        }

        void placeBlocks(World level, Random random, WindOffsetter wind) {
            for (int dx = -this.radius; dx <= this.radius; dx++) {
                for (int dz = -this.radius; dz <= this.radius; dz++) {
                    float distance = MathHelper.sqrt(dx * dx + dz * dz);
                    if (distance > this.radius) {
                        continue;
                    }
                    int height = this.getHeightAtRadius(distance);
                    if (height <= 0) {
                        continue;
                    }
                    if (random.nextFloat() < 0.2D) {
                        height = (int) (height * (0.8F + random.nextFloat() * 0.2F));
                    }
                    BlockPos.MutableBlockPos cursor = C.mutable(this.root.add(dx, 0, dz));
                    boolean placed = false;
                    int limit = this.pointingUp ? C.getHeight(level, Heightmap.WORLD_SURFACE_WG, cursor.getX(), cursor.getZ()) : Integer.MAX_VALUE;
                    for (int i = 0; i < height && cursor.getY() < limit; i++) {
                        BlockPos pos = wind.offset(cursor);
                        if (SpeleothemUtils.isEmptyOrWaterOrLava(level, pos)) {
                            placed = true;
                            level.setBlockState(pos, this.baseBlock.getBlock().getDefaultState(), 2 | 16);
                        } else if (placed && Gen.tag("minecraft:base_stone_overworld").contains(level.getBlockState(pos).getBlock())) {
                            break;
                        }
                        cursor.move(this.pointingUp ? EnumFacing.UP : EnumFacing.DOWN);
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
        private final Vec3d windSpeed;
        private final int maxOffset;

        WindOffsetter(int originY, Random random, FloatProvider range, int maxOffset) {
            this.originY = originY;
            this.maxOffset = maxOffset;
            float speed = range.sample(random);
            float angle = random.nextFloat() * (float) Math.PI;
            this.windSpeed = new Vec3d(MathHelper.cos(angle) * speed, 0.0D, MathHelper.sin(angle) * speed);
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
            Vec3d offset = this.windSpeed.scale(this.originY - pos.getY());
            int dx = MathHelper.clamp(MathHelper.floor(offset.x), -this.maxOffset, this.maxOffset);
            int dz = MathHelper.clamp(MathHelper.floor(offset.z), -this.maxOffset, this.maxOffset);
            return pos.add(dx, 0, dz);
        }
    }
}
