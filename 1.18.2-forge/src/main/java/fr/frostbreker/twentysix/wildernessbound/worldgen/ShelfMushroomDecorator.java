package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.common.compat.TreeContext;
import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.wildernessbound.block.ShelfMushroomBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import java.util.Random;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;

/**
 * Shelf mushrooms on standing and fallen trees (04 §3.4, 26.4.1 ShelfMushroomDecorator).
 */
public class ShelfMushroomDecorator extends TreeDecorator {
    public static final Codec<ShelfMushroomDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability")
            .xmap(ShelfMushroomDecorator::new, (ShelfMushroomDecorator d) -> d.probability).codec();
    private static final float PER_SIDE_PLACEMENT_CHANCE = 0.25F;
    private final float probability;

    public ShelfMushroomDecorator(float probability) {
        this.probability = probability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return WBWorldgen.SHELF_MUSHROOM_DECORATOR.get();
    }

    @Override
    public void place(net.minecraft.world.level.LevelSimulatedReader level, java.util.function.BiConsumer<BlockPos, net.minecraft.world.level.block.state.BlockState> setter,
                      Random decoratorRandom, List<BlockPos> logPositions, List<BlockPos> leaves) {
        TreeContext context = new TreeContext(level, setter, decoratorRandom, logPositions);
        Random random = context.random();
        if (random.nextFloat() >= this.probability) {
            return;
        }
        List<BlockPos> logs = context.logs();
        if (logs.isEmpty()) {
            return;
        }
        if (logs.get(0).getY() == logs.get(logs.size() - 1).getY()) {
            placeOnFallenLog(context, logs, random);
        } else {
            placeOnStandingTree(context, logs, random);
        }
    }

    private static void placeOnStandingTree(TreeContext context, List<BlockPos> logs, Random random) {
        Direction first = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction[] directions = {first, first.getClockWise()};
        int baseY = logs.get(0).getY();
        for (BlockPos log : logs) {
            int dy = log.getY() - baseY;
            if (dy >= 1 && dy <= 4) {
                for (Direction facing : directions) {
                    if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE && tryPlaceOnStandingTree(context, log, facing, random)) {
                        break;
                    }
                }
            }
        }
    }

    private static void placeOnFallenLog(TreeContext context, List<BlockPos> logs, Random random) {
        BlockPos first = logs.get(0);
        BlockPos last = logs.get(logs.size() - 1);
        Direction[] directions = first.getX() != last.getX()
                ? new Direction[]{Direction.NORTH, Direction.SOUTH} : new Direction[]{Direction.EAST, Direction.WEST};
        for (BlockPos log : logs) {
            for (Direction facing : directions) {
                if (random.nextFloat() <= PER_SIDE_PLACEMENT_CHANCE) {
                    BlockPos pos = log.relative(facing);
                    if (isReplaceable(context.level(), pos) && !hasAdjacentMushroom(context.level(), pos)
                            && !hasAdjacentMushroom(context.level(), log)) {
                        place(context, pos, facing, random);
                    }
                }
            }
        }
    }

    private static boolean tryPlaceOnStandingTree(TreeContext context, BlockPos log, Direction facing, Random random) {
        BlockPos pos = log.relative(facing);
        if (!isReplaceable(context.level(), pos) || isMushroom(context.level(), pos.below())) {
            return false;
        }
        place(context, pos, facing, random);
        return true;
    }

    private static void place(TreeContext context, BlockPos pos, Direction facing, Random random) {
        context.setBlock(pos, WBBlocks.SHELF_MUSHROOM.get().defaultBlockState().setValue(ShelfMushroomBlock.AGE, random.nextInt(2))
                .setValue(ShelfMushroomBlock.FACING, facing));
    }

    private static boolean isMushroom(LevelSimulatedReader level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.is(WBBlocks.SHELF_MUSHROOM.get()));
    }

    private static boolean hasAdjacentMushroom(LevelSimulatedReader level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (isMushroom(level, pos.relative(d))) {
                return true;
            }
        }
        return false;
    }

    /** 26.x Context.isReplaceable and isWaterOrWaterNearby (the position or one of its 6 neighbours holds water). */
    private static boolean isReplaceable(LevelSimulatedReader level, BlockPos pos) {
        if (!TreeFeature.validTreePos(level, pos)) {
            return false;
        }
        if (level.isFluidAtPosition(pos, f -> f.is(FluidTags.WATER))) {
            return false;
        }
        for (Direction d : Direction.values()) {
            if (level.isFluidAtPosition(pos.relative(d), f -> f.is(FluidTags.WATER))) {
                return false;
            }
        }
        return true;
    }
}
