package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.common.block.DripstoneThickness;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.BlockSet;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.function.Consumer;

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

    static boolean isCircleMostlyEmbeddedInStone(World level, BlockPos center, int xzRadius) {
        if (isEmptyOrWaterOrLava(level, center)) {
            return false;
        }
        float step = 6.0F / xzRadius;
        for (float angle = 0.0F; angle < (float) Math.PI * 2.0F; angle += step) {
            int dx = (int) (MathHelper.cos(angle) * xzRadius);
            int dz = (int) (MathHelper.sin(angle) * xzRadius);
            if (isEmptyOrWaterOrLava(level, center.add(dx, 0, dz))) {
                return false;
            }
        }
        return true;
    }

    static boolean isEmptyOrWater(World level, BlockPos pos) {
        return isEmptyOrWater(level.getBlockState(pos));
    }

    static boolean isEmptyOrWaterOrLava(World level, BlockPos pos) {
        return isEmptyOrWaterOrLava(level.getBlockState(pos));
    }

    static void buildBaseToTipColumn(EnumFacing direction, int totalLength, boolean mergedTip, Consumer<IBlockState> consumer,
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
            IBlockState state = createPointedBlock(direction, thickness, pointedBlock);
            consumer.accept(first ? transformer.transform(state) : state);
        }
    }

    static void growSpeleothem(World level, BlockPos startPos, EnumFacing tipDirection, int height, boolean mergedTip,
                               Block baseBlock, Block pointedBlock, BlockSet replaceableBlocks, BaseBlockTransformer transformer) {
        if (isBase(level.getBlockState(startPos.offset(tipDirection.getOpposite())), baseBlock, replaceableBlocks)) {
            BlockPos.MutableBlockPos cursor = C.mutable(startPos);
            buildBaseToTipColumn(tipDirection, height, mergedTip, state -> {
                level.setBlockState(cursor, state, 2 | 16);
                cursor.move(tipDirection);
            }, pointedBlock, transformer);
        }
    }

    static boolean placeBaseBlockIfPossible(World level, BlockPos pos, Block baseBlock, BlockSet replaceableBlocks) {
        if (replaceableBlocks.contains(level.getBlockState(pos))) {
            level.setBlockState(pos, baseBlock.getDefaultState(), 2 | 16);
            return true;
        }
        return false;
    }

    private static IBlockState createPointedBlock(EnumFacing direction, DripstoneThickness thickness, Block pointedBlock) {
        return pointedBlock.getDefaultState()
                .withProperty(DripstoneThickness.VERTICAL_DIRECTION, direction)
                .withProperty(DripstoneThickness.PROPERTY, thickness);
    }

    static boolean isBaseOrLava(IBlockState state, Block baseBlock, BlockSet replaceableBlocks) {
        return isBase(state, baseBlock, replaceableBlocks) || C.is(state, Blocks.LAVA);
    }

    static boolean isBase(IBlockState state, Block baseBlock, BlockSet replaceableBlocks) {
        return C.is(state, baseBlock) || replaceableBlocks.contains(state);
    }

    static boolean isEmptyOrWater(IBlockState state) {
        return C.isAir(state) || C.is(state, Blocks.WATER);
    }

    static boolean isNeitherEmptyNorWater(IBlockState state) {
        return !C.isAir(state) && !C.is(state, Blocks.WATER);
    }

    static boolean isEmptyOrWaterOrLava(IBlockState state) {
        return C.isAir(state) || C.is(state, Blocks.WATER) || C.is(state, Blocks.LAVA);
    }

    public enum BaseBlockTransformer {
        NONE,
        SET_ATTACHED;

        public IBlockState transform(IBlockState state) {
            // Icicles compute this property from the block above.
            return state;
        }
    }
}
