package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * 26.x SpeleothemUtils (generalized DripstoneUtils), rewritten for 1.21.1. Works with any pointed block
 * using the dripstone properties (vertical_direction, thickness, waterlogged).
 */
public final class SpeleothemUtils {
    private SpeleothemUtils() {
    }

    static double getSpeleothemHeight(double xzDistanceFromCenter, double radius, double scale, double bluntness) {
        if (xzDistanceFromCenter < bluntness) {
            xzDistanceFromCenter = bluntness;
        }
        double d1 = xzDistanceFromCenter / radius * 0.384D;
        double d2 = 0.75D * Math.pow(d1, 4.0D / 3.0D);
        double d3 = Math.pow(d1, 2.0D / 3.0D);
        double d4 = (1.0D / 3.0D) * Math.log(d1);
        double height = Math.max(scale * (d2 - d3 - d4), 0.0D);
        return height / 0.384D * radius;
    }

    static boolean isCircleMostlyEmbeddedInStone(WorldGenLevel level, BlockPos center, int xzRadius) {
        if (isEmptyOrWaterOrLava(level, center)) {
            return false;
        }
        float step = 6.0F / xzRadius;
        for (float angle = 0.0F; angle < (float) Math.PI * 2.0F; angle += step) {
            int dx = (int) (Mth.cos(angle) * xzRadius);
            int dz = (int) (Mth.sin(angle) * xzRadius);
            if (isEmptyOrWaterOrLava(level, center.offset(dx, 0, dz))) {
                return false;
            }
        }
        return true;
    }

    static boolean isEmptyOrWater(LevelAccessor level, BlockPos pos) {
        return level.isStateAtPosition(pos, SpeleothemUtils::isEmptyOrWater);
    }

    static boolean isEmptyOrWaterOrLava(LevelAccessor level, BlockPos pos) {
        return level.isStateAtPosition(pos, SpeleothemUtils::isEmptyOrWaterOrLava);
    }

    static void buildBaseToTipColumn(Direction direction, int totalLength, boolean mergedTip, Consumer<BlockState> consumer,
                                     Block pointedBlock, BaseBlockTransformer transformer) {
        for (int i = totalLength; i > 0; i--) {
            boolean first = i == totalLength;
            DripstoneThickness thickness;
            if (i == 2) {
                thickness = DripstoneThickness.FRUSTUM;
            } else if (i == 1) {
                thickness = mergedTip ? DripstoneThickness.TIP_MERGE : DripstoneThickness.TIP;
            } else if (first) {
                thickness = DripstoneThickness.BASE;
            } else {
                thickness = DripstoneThickness.MIDDLE;
            }
            BlockState state = createPointedBlock(direction, thickness, pointedBlock);
            consumer.accept(first ? transformer.transform(state) : state);
        }
    }

    static void growSpeleothem(LevelAccessor level, BlockPos startPos, Direction tipDirection, int height, boolean mergedTip,
                               Block baseBlock, Block pointedBlock, HolderSet<Block> replaceableBlocks, BaseBlockTransformer transformer) {
        if (isBase(level.getBlockState(startPos.relative(tipDirection.getOpposite())), baseBlock, replaceableBlocks)) {
            BlockPos.MutableBlockPos cursor = startPos.mutable();
            buildBaseToTipColumn(tipDirection, height, mergedTip, state -> {
                if (state.is(pointedBlock)) {
                    state = state.setValue(BlockStateProperties.WATERLOGGED, level.isWaterAt(cursor));
                }
                level.setBlock(cursor, state, Block.UPDATE_CLIENTS);
                cursor.move(tipDirection);
            }, pointedBlock, transformer);
        }
    }

    static boolean placeBaseBlockIfPossible(LevelAccessor level, BlockPos pos, Block baseBlock, HolderSet<Block> replaceableBlocks) {
        if (level.getBlockState(pos).is(replaceableBlocks)) {
            level.setBlock(pos, baseBlock.defaultBlockState(), Block.UPDATE_CLIENTS);
            return true;
        }
        return false;
    }

    private static BlockState createPointedBlock(Direction direction, DripstoneThickness thickness, Block pointedBlock) {
        return pointedBlock.defaultBlockState()
                .setValue(BlockStateProperties.VERTICAL_DIRECTION, direction)
                .setValue(BlockStateProperties.DRIPSTONE_THICKNESS, thickness);
    }

    static boolean isBaseOrLava(BlockState state, Block baseBlock, HolderSet<Block> replaceableBlocks) {
        return isBase(state, baseBlock, replaceableBlocks) || state.is(Blocks.LAVA);
    }

    static boolean isBase(BlockState state, Block baseBlock, HolderSet<Block> replaceableBlocks) {
        return state.is(baseBlock) || state.is(replaceableBlocks);
    }

    static boolean isEmptyOrWater(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    static boolean isNeitherEmptyNorWater(BlockState state) {
        return !state.isAir() && !state.is(Blocks.WATER);
    }

    static boolean isEmptyOrWaterOrLava(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.LAVA);
    }

    public enum BaseBlockTransformer implements StringRepresentable {
        NONE("none", UnaryOperator.identity()),
        SET_ATTACHED("set_attached", state -> state.hasProperty(BlockStateProperties.ATTACHED) ? state.setValue(BlockStateProperties.ATTACHED, true) : state);

        public static final Codec<BaseBlockTransformer> CODEC = StringRepresentable.fromEnum(BaseBlockTransformer::values, n -> BaseBlockTransformer.valueOf(n.toUpperCase(java.util.Locale.ROOT)));
        private final String name;
        private final UnaryOperator<BlockState> transformer;

        BaseBlockTransformer(String name, UnaryOperator<BlockState> transformer) {
            this.name = name;
            this.transformer = transformer;
        }

        public BlockState transform(BlockState state) {
            return this.transformer.apply(state);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}
