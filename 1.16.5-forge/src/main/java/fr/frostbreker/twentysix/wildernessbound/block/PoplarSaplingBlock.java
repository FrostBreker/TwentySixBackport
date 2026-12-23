package fr.frostbreker.twentysix.wildernessbound.block;

import fr.frostbreker.twentysix.common.gen.GenFeatures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.trees.OakTree;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/**
 * Poplar sapling (02 §2.2): 26.4.1 TreeGrower.POPLAR is a weighted list red / orange / yellow poplar, 1 each (no 2x2 tree, no bees).
 */
public class PoplarSaplingBlock extends SaplingBlock {
    private static final String[] TREES = {"red_poplar", "orange_poplar", "yellow_poplar"};

    public PoplarSaplingBlock(Properties properties) {
        super(new OakTree(), properties);
    }

    @Override
    public void advanceTree(ServerWorld level, BlockPos pos, BlockState state, Random random) {
        if (state.getValue(STAGE) == 0) {
            level.setBlock(pos, state.cycle(STAGE), 4);
            return;
        }
        if (!net.minecraftforge.event.ForgeEventFactory.saplingGrowTree(level, random, pos)) {
            return;
        }
        level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), 4);
        if (!GenFeatures.growTree("twentysix:" + TREES[random.nextInt(TREES.length)], level, random, pos)) {
            level.setBlock(pos, state, 4);
        }
    }
}
