package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.Random;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 1.21.5 fallen_tree feature (Wilderness Bound 04 §4, 26.4.1 FallenTreeFeature): a one-block stump and, a little
 * further, a log lying on the ground.
 */
public class FallenTreeFeature extends Feature<FallenTreeFeature.Config> {
    private static final int MAX_GROUND_GAP = 2;

    public record Config(BlockStateProvider trunkProvider, IntProvider logLength, List<TreeDecorator> stumpDecorators,
                         List<TreeDecorator> logDecorators) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockStateProvider.CODEC.fieldOf("trunk_provider").forGetter(Config::trunkProvider),
                IntProvider.codec(0, 16).fieldOf("log_length").forGetter(Config::logLength),
                TreeDecorator.CODEC.listOf().fieldOf("stump_decorators").forGetter(Config::stumpDecorators),
                TreeDecorator.CODEC.listOf().fieldOf("log_decorators").forGetter(Config::logDecorators)).apply(i, Config::new));
    }

    public FallenTreeFeature() {
        super(Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        WorldGenLevel level = context.level();
        Random random = context.random();
        BlockPos origin = context.origin();
        BlockPos stump = this.placeLogBlock(level, random, config, origin.mutable(), Function.identity());
        decorateLogs(level, random, Set.of(stump), config.stumpDecorators());
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int logLength = config.logLength().sample(random) - 2;
        BlockPos.MutableBlockPos start = origin.relative(direction, 2 + random.nextInt(2)).mutable();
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

    private boolean canPlaceEntireLog(WorldGenLevel level, int logLength, BlockPos.MutableBlockPos start, Direction direction) {
        int gap = 0;
        for (int i = 0; i < logLength; ++i) {
            if (!TreeFeature.validTreePos(level, start)) {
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

    private boolean mayPlaceOn(LevelAccessor level, BlockPos pos) {
        return TreeFeature.validTreePos(level, pos) && this.isOverSolidGround(level, pos);
    }

    private boolean isOverSolidGround(LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos, Direction.UP);
    }

    private BlockPos placeLogBlock(WorldGenLevel level, Random random, Config config, BlockPos.MutableBlockPos pos,
                                   Function<BlockState, BlockState> modifier) {
        level.setBlock(pos, modifier.apply(config.trunkProvider().getState(random, pos)), 3);
        this.markAboveForPostProcessing(level, pos);
        return pos.immutable();
    }

    private static void decorateLogs(WorldGenLevel level, Random random, Set<BlockPos> logs, List<TreeDecorator> decorators) {
        if (decorators.isEmpty()) {
            return;
        }
        BiConsumer<BlockPos, BlockState> setter = (pos, state) -> level.setBlock(pos, state, 19);
        List<BlockPos> sorted = new java.util.ArrayList<>(logs);
        sorted.sort(java.util.Comparator.comparingInt(BlockPos::getY));
        decorators.forEach(d -> d.place(level, setter, random, sorted, List.of()));
    }

    private static Function<BlockState, BlockState> sideways(Direction direction) {
        return state -> state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : state;
    }
}
