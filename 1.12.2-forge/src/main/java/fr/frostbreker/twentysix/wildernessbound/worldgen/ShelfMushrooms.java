package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.wildernessbound.block.ShelfMushroomBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/** Shelf mushrooms on standing and fallen trees (04 §3.4, 26.4.1 ShelfMushroomDecorator). */
public final class ShelfMushrooms {
    private static final float PER_SIDE_PLACEMENT_CHANCE = 0.25F;

    private ShelfMushrooms() {
    }

    /** The logs are sorted by height. */
    public static void place(World level, Random random, List<BlockPos> logs, float probability) {
        if (random.nextFloat() >= probability || logs.isEmpty()) {
            return;
        }
        if (logs.get(0).getY() == logs.get(logs.size() - 1).getY()) {
            placeOnFallenLog(level, logs, random);
        } else {
            placeOnStandingTree(level, logs, random);
        }
    }

    private static void placeOnStandingTree(World level, List<BlockPos> logs, Random random) {
        EnumFacing first = EnumFacing.Plane.HORIZONTAL.random(random);
        EnumFacing[] directions = {first, first.rotateY()};
        int baseY = logs.get(0).getY();
        for (BlockPos log : logs) {
            int dy = log.getY() - baseY;
            if (dy >= 1 && dy <= 4) {
                for (EnumFacing facing : directions) {
                    if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE && tryPlaceOnStandingTree(level, log, facing, random)) {
                        break;
                    }
                }
            }
        }
    }

    private static void placeOnFallenLog(World level, List<BlockPos> logs, Random random) {
        BlockPos first = logs.get(0);
        BlockPos last = logs.get(logs.size() - 1);
        EnumFacing[] directions = first.getX() != last.getX()
                ? new EnumFacing[]{EnumFacing.NORTH, EnumFacing.SOUTH} : new EnumFacing[]{EnumFacing.EAST, EnumFacing.WEST};
        for (BlockPos log : logs) {
            for (EnumFacing facing : directions) {
                if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE) {
                    BlockPos pos = log.offset(facing);
                    if (isReplaceable(level, pos) && !hasAdjacentMushroom(level, pos)
                            && !hasAdjacentMushroom(level, log)) {
                        place(level, pos, facing, random);
                    }
                }
            }
        }
    }

    private static boolean tryPlaceOnStandingTree(World level, BlockPos log, EnumFacing facing, Random random) {
        BlockPos pos = log.offset(facing);
        if (!isReplaceable(level, pos) || isMushroom(level, pos.down())) {
            return false;
        }
        place(level, pos, facing, random);
        return true;
    }

    private static void place(World level, BlockPos pos, EnumFacing facing, Random random) {
        level.setBlockState(pos, WBBlocks.SHELF_MUSHROOM.get().getDefaultState().withProperty(ShelfMushroomBlock.AGE, random.nextInt(2))
                .withProperty(ShelfMushroomBlock.FACING, facing), 19);
    }

    private static boolean isMushroom(World level, BlockPos pos) {
        return C.is(level.getBlockState(pos), WBBlocks.SHELF_MUSHROOM.get());
    }

    private static boolean hasAdjacentMushroom(World level, BlockPos pos) {
        for (EnumFacing d : EnumFacing.Plane.HORIZONTAL) {
            if (isMushroom(level, pos.offset(d))) {
                return true;
            }
        }
        return false;
    }

    /** 26.x Context.isReplaceable and isWaterOrWaterNearby (the position or one of its 6 neighbours holds water). */
    private static boolean isReplaceable(World level, BlockPos pos) {
        if (!Gen.isTreeReplaceable(level.getBlockState(pos))) {
            return false;
        }
        if (C.getFluidState(level, pos).isWater()) {
            return false;
        }
        for (EnumFacing d : EnumFacing.values()) {
            if (C.getFluidState(level, pos.offset(d)).isWater()) {
                return false;
            }
        }
        return true;
    }
}
