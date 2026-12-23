package fr.frostbreker.twentysix.common.worldgen;

import com.github.bsideup.jabel.Desugar;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.frostbreker.twentysix.common.gen.FeaturePlaceContext;
import fr.frostbreker.twentysix.common.gen.Gen;
import fr.frostbreker.twentysix.common.gen.GenFeature;
import fr.frostbreker.twentysix.common.gen.IntProvider;
import fr.frostbreker.twentysix.common.gen.StateProvider;
import fr.frostbreker.twentysix.common.gen.TreeDecorators;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/**
 * 1.21.5 fallen_tree feature (Wilderness Bound 04 §4, 26.4.1 FallenTreeFeature): a one-block stump and, a little
 * further, a log lying on the ground.
 */
public class FallenTreeFeature extends GenFeature<FallenTreeFeature.Config> {
    private static final int MAX_GROUND_GAP = 2;

    @Desugar
    public record Config(StateProvider trunkProvider, IntProvider logLength, JsonArray stumpDecorators, JsonArray logDecorators) {
        static Config parse(JsonObject o) {
            return new Config(StateProvider.parse(o.get("trunk_provider")), IntProvider.parse(o.get("log_length")),
                    o.getAsJsonArray("stump_decorators"), o.getAsJsonArray("log_decorators"));
        }
    }

    public FallenTreeFeature() {
        super(Config::parse);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        ISeedReader level = context.level();
        Random random = context.random();
        BlockPos origin = context.origin();
        BlockPos stump = this.placeLogBlock(level, random, config, origin.mutable(), Function.identity());
        decorateLogs(level, random, Collections.singleton(stump), config.stumpDecorators());
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int logLength = config.logLength().sample(random) - 2;
        BlockPos.Mutable start = origin.relative(direction, 2 + random.nextInt(2)).mutable();
        start.move(Direction.UP, 1);
        for (int i = 0; i < 6 && !this.mayPlaceOn(level, start); ++i) {
            start.move(Direction.DOWN);
        }
        if (this.canPlaceEntireLog(level, logLength, start, direction)) {
            Set<BlockPos> logs = new HashSet<>();
            for (int i = 0; i < logLength; ++i) {
                logs.add(this.placeLogBlock(level, random, config, start, sideways(direction)));
                start.move(direction);
            }
            decorateLogs(level, random, logs, config.logDecorators());
        }
        return true;
    }

    private boolean canPlaceEntireLog(ISeedReader level, int logLength, BlockPos.Mutable start, Direction direction) {
        int gap = 0;
        for (int i = 0; i < logLength; ++i) {
            if (!Gen.isTreeReplaceable(level.getBlockState(start))) {
                return false;
            }
            if (!this.isOverSolidGround(level, start)) {
                if (++gap > MAX_GROUND_GAP) {
                    return false;
                }
            } else {
                gap = 0;
            }
            start.move(direction);
        }
        start.move(direction.getOpposite(), logLength);
        return true;
    }

    private boolean mayPlaceOn(ISeedReader level, BlockPos pos) {
        return Gen.isTreeReplaceable(level.getBlockState(pos)) && this.isOverSolidGround(level, pos);
    }

    private boolean isOverSolidGround(ISeedReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos, Direction.UP);
    }

    private BlockPos placeLogBlock(ISeedReader level, Random random, Config config, BlockPos.Mutable pos,
                                   Function<BlockState, BlockState> modifier) {
        level.setBlock(pos, modifier.apply(config.trunkProvider().getState(random, pos)), 3);
        return pos.immutable();
    }

    private static void decorateLogs(ISeedReader level, Random random, Set<BlockPos> logs, JsonArray decorators) {
        List<BlockPos> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(Comparator.naturalOrder()));
        TreeDecorators.place(decorators, level, random, sorted);
    }

    private static Function<BlockState, BlockState> sideways(Direction direction) {
        return state -> state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : state;
    }
}
