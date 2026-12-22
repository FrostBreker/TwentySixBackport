package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;
import java.util.function.Supplier;

/**
 * 1.21.5 attached_to_logs tree decorator (Wilderness Bound 04 §4): a block next to some logs, on a random side.
 */
public class AttachedToLogsDecorator extends TreeDecorator {
    public static final MapCodec<AttachedToLogsDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(p -> p.probability),
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(p -> p.blockProvider),
            ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter(p -> p.directions))
            .apply(i, AttachedToLogsDecorator::new));
    public static Supplier<TreeDecoratorType<AttachedToLogsDecorator>> type;
    private final float probability;
    private final BlockStateProvider blockProvider;
    private final List<Direction> directions;

    public AttachedToLogsDecorator(float probability, BlockStateProvider blockProvider, List<Direction> directions) {
        this.probability = probability;
        this.blockProvider = blockProvider;
        this.directions = directions;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return type.get();
    }

    @Override
    public void place(Context context) {
        RandomSource random = context.random();
        for (BlockPos log : Util.shuffledCopy(context.logs(), random)) {
            Direction direction = Util.getRandom(this.directions, random);
            BlockPos pos = log.relative(direction);
            if (random.nextFloat() <= this.probability && context.isAir(pos)) {
                context.setBlock(pos, this.blockProvider.getState(random, pos));
            }
        }
    }
}
