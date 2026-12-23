package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.common.gen.BlockSet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IWorld;
import net.minecraft.world.ISeedReader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.state.properties.BlockStateProperties;
import fr.frostbreker.twentysix.common.block.DripstoneThickness;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * 26.x SpeleothemUtils (generalized DripstoneUtils), rewritten for 1.21.1. Works with any pointed block
 * using the dripstone properties (vertical_direction, thickness, waterlogged).
 */
public final class SpeleothemUtils {
    private SpeleothemUtils() {
    }

    static BlockPos atY(BlockPos pos, int y) {
        return new BlockPos(pos.getX(), y, pos.getZ());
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

    static boolean isCircleMostlyEmbeddedInStone(ISeedReader level, BlockPos center, int xzRadius) {
        if (isEmptyOrWaterOrLava(level, center)) {
            return false;
        }
        float step = 6.0F / xzRadius;
        for (float angle = 0.0F; angle < (float) Math.PI * 2.0F; angle += step) {
            int dx = (int) (MathHelper.cos(angle) * xzRadius);
            int dz = (int) (MathHelper.sin(angle) * xzRadius);
            if (isEmptyOrWaterOrLava(level, center.offset(dx, 0, dz))) {
                return false;
            }
        }
        return true;
    }

    static boolean isEmptyOrWater(IWorld level, BlockPos pos) {
        return level.isStateAtPosition(pos, SpeleothemUtils::isEmptyOrWater);
    }

    static boolean isEmptyOrWaterOrLava(IWorld level, BlockPos pos) {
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

    static void growSpeleothem(IWorld level, BlockPos startPos, Direction tipDirection, int height, boolean mergedTip,
                               Block baseBlock, Block pointedBlock, BlockSet replaceableBlocks, BaseBlockTransformer transformer) {
        if (isBase(level.getBlockState(startPos.relative(tipDirection.getOpposite())), baseBlock, replaceableBlocks)) {
            BlockPos.Mutable cursor = startPos.mutable();
            buildBaseToTipColumn(tipDirection, height, mergedTip, state -> {
                if (state.is(pointedBlock)) {
                    state = state.setValue(BlockStateProperties.WATERLOGGED, level.getFluidState(cursor).is(net.minecraft.tags.FluidTags.WATER));
                }
                level.setBlock(cursor, state, 2);
                cursor.move(tipDirection);
            }, pointedBlock, transformer);
        }
    }

    static boolean placeBaseBlockIfPossible(IWorld level, BlockPos pos, Block baseBlock, BlockSet replaceableBlocks) {
        if (replaceableBlocks.contains(level.getBlockState(pos))) {
            level.setBlock(pos, baseBlock.defaultBlockState(), 2);
            return true;
        }
        return false;
    }

    private static BlockState createPointedBlock(Direction direction, DripstoneThickness thickness, Block pointedBlock) {
        return pointedBlock.defaultBlockState()
                .setValue(DripstoneThickness.VERTICAL_DIRECTION, direction)
                .setValue(DripstoneThickness.PROPERTY, thickness);
    }

    static boolean isBaseOrLava(BlockState state, Block baseBlock, BlockSet replaceableBlocks) {
        return isBase(state, baseBlock, replaceableBlocks) || state.is(Blocks.LAVA);
    }

    static boolean isBase(BlockState state, Block baseBlock, BlockSet replaceableBlocks) {
        return state.is(baseBlock) || replaceableBlocks.contains(state);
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

    public enum BaseBlockTransformer {
        NONE,
        SET_ATTACHED;

        public BlockState transform(BlockState state) {
            return this == SET_ATTACHED && state.hasProperty(BlockStateProperties.ATTACHED)
                    ? state.setValue(BlockStateProperties.ATTACHED, true) : state;
        }
    }
}
