package fr.frostbreker.twentysix.common.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/** TreeDecorator.Context of 1.19: what a tree decorator reads and writes. */
public record TreeContext(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, Random random, List<BlockPos> logs) {
    public boolean isAir(BlockPos pos) {
        return this.level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::isAir);
    }

    public void setBlock(BlockPos pos, BlockState state) {
        this.setter.accept(pos, state);
    }
}
