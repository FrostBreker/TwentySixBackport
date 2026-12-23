package fr.frostbreker.twentysix.wildernessbound.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.Random;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Poplar trunk (04 §3.2, 26.4.1 PoplarTrunkPlacer): a straight trunk with one to four short branches one block under
 * the foliage.
 */
public class PoplarTrunkPlacer extends TrunkPlacer {
    public static final Codec<PoplarTrunkPlacer> CODEC = RecordCodecBuilder.create(i -> trunkPlacerParts(i).and(i.group(
            IntProvider.codec(0, 8).fieldOf("trunk_height_above_branches").forGetter(t -> t.trunkHeightAboveBranches),
            IntProvider.codec(1, 4).fieldOf("branch_amount").forGetter(t -> t.branchAmount))).apply(i, PoplarTrunkPlacer::new));
    private final IntProvider trunkHeightAboveBranches;
    private final IntProvider branchAmount;

    public PoplarTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider trunkHeightAboveBranches, IntProvider branchAmount) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkHeightAboveBranches = trunkHeightAboveBranches;
        this.branchAmount = branchAmount;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return WBWorldgen.POPLAR_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            Random random, int treeHeight, BlockPos origin, TreeConfiguration config) {
        setDirtAt(level, trunkSetter, random, origin.below(), config);
        int branchesHeight = treeHeight - this.trunkHeightAboveBranches.sample(random);
        for (int y = 0; y < treeHeight; ++y) {
            this.placeLog(level, trunkSetter, random, origin.above(y), config);
            List<Direction> directions = fr.frostbreker.twentysix.common.compat.Compat.shuffled(List.of(Direction.values()), random).stream().filter(d -> !d.getAxis().isVertical()).toList();
            if (branchesHeight - 1 == y) {
                int branches = this.branchAmount.sample(random);
                for (int x = 0; x < branches; ++x) {
                    Direction direction = directions.get(x);
                    this.placeLog(level, trunkSetter, random, origin.above(y).relative(direction, 1), config, sideways(direction));
                }
            }
        }
        return List.of(new FoliagePlacer.FoliageAttachment(origin.above(branchesHeight), 0, false));
    }

    static Function<BlockState, BlockState> sideways(Direction direction) {
        return state -> state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, direction.getAxis()) : state;
    }
}
