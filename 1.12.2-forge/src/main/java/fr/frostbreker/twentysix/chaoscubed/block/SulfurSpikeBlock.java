package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.block.SpeleothemBlock;
import fr.frostbreker.twentysix.common.compat.Props;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundEvent;

/** Pointed sulfur, with the shapes of pointed dripstone. */
public class SulfurSpikeBlock extends SpeleothemBlock {
    private static final int MAX_GROWING_LENGTH = 2;

    public SulfurSpikeBlock(IBlockState blockToGrowOn, Props props) {
        super(blockToGrowOn, props);
    }

    @Override
    protected SoundEvent getStalactiteLandingSound() {
        return CCSounds.BLOCK_SULFUR_SPIKE_LAND.get();
    }

    @Override
    protected int getMaxGrowthLength() {
        return MAX_GROWING_LENGTH;
    }
}
