package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.wildernessbound.block.ShelfMushroomBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.List;
import java.util.Random;

/** Shelf mushrooms on standing and fallen trees (04 §3.4, 26.4.1 ShelfMushroomDecorator). */
public final class ShelfMushrooms {
    private static final float PER_SIDE_PLACEMENT_CHANCE = 0.25F;

    private ShelfMushrooms() {
    }

    /** The logs are sorted by height. */
    public static void place(ISeedReader level, Random random, List<BlockPos> logs, float probability) {
        if (random.nextFloat() >= probability || logs.isEmpty()) {
            return;
        }
        if (logs.get(0).getY() == logs.get(logs.size() - 1).getY()) {
            placeOnFallenLog(level, logs, random);
        } else {
            placeOnStandingTree(level, logs, random);
        }
    }

    private static void placeOnStandingTree(ISeedReader level, List<BlockPos> logs, Random random) {
        Direction first = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction[] directions = {first, first.getClockWise()};
        int baseY = logs.get(0).getY();
        for (BlockPos log : logs) {
            int dy = log.getY() - baseY;
            if (dy >= 1 && dy <= 4) {
                for (Direction facing : directions) {
                    if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE && tryPlaceOnStandingTree(level, log, facing, random)) {
                        break;
                    }
                }
            }
        }
    }

    private static void placeOnFallenLog(ISeedReader level, List<BlockPos> logs, Random random) {
        BlockPos first = logs.get(0);
        BlockPos last = logs.get(logs.size() - 1);
        Direction[] directions = first.getX() != last.getX()
                ? new Direction[]{Direction.NORTH, Direction.SOUTH} : new Direction[]{Direction.EAST, Direction.WEST};
        for (BlockPos log : logs) {
            for (Direction facing : directions) {
                if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE) {
                    BlockPos pos = log.relative(facing);
                    if (isReplaceable(level, pos) && !hasAdjacentMushroom(level, pos)
                            && !hasAdjacentMushroom(level, log)) {
                        place(level, pos, facing, random);
                    }
                }
            }
        }
    }

    private static boolean tryPlaceOnStandingTree(ISeedReader level, BlockPos log, Direction facing, Random random) {
        BlockPos pos = log.relative(facing);
        if (!isReplaceable(level, pos) || isMushroom(level, pos.below())) {
            return false;
        }
        place(level, pos, facing, random);
        return true;
    }

    private static void place(ISeedReader level, BlockPos pos, Direction facing, Random random) {
        level.setBlock(pos, WBBlocks.SHELF_MUSHROOM.get().defaultBlockState().setValue(ShelfMushroomBlock.AGE, random.nextInt(2))
                .setValue(ShelfMushroomBlock.FACING, facing), 19);
    }

    private static boolean isMushroom(ISeedReader level, BlockPos pos) {
        return level.getBlockState(pos).is(WBBlocks.SHELF_MUSHROOM.get());
    }

    private static boolean hasAdjacentMushroom(ISeedReader level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (isMushroom(level, pos.relative(d))) {
                return true;
            }
        }
        return false;
    }

    /** 26.x Context.isReplaceable and isWaterOrWaterNearby (the position or one of its 6 neighbours holds water). */
    private static boolean isReplaceable(ISeedReader level, BlockPos pos) {
        if (!Gen.isTreeReplaceable(level.getBlockState(pos))) {
            return false;
        }
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (level.getFluidState(pos.relative(d)).is(FluidTags.WATER)) {
                return false;
            }
        }
        return true;
    }
}
