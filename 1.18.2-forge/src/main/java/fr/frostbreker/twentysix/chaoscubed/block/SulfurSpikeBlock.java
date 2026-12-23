package fr.frostbreker.twentysix.chaoscubed.block;

import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.common.block.SpeleothemBlock;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sulfur spike (26.2): a speleothem growing from sulfur, at most 2 blocks long, without fluid drips.
 * Vanilla plays its landing sound through level event 1052; the port plays block.sulfur_spike.land directly.
 */
public class SulfurSpikeBlock extends SpeleothemBlock {
    private static final int MAX_GROWING_LENGTH = 2;

    public SulfurSpikeBlock(BlockState blockToGrowOn, BlockBehaviour.Properties properties) {
        super(blockToGrowOn, properties);
    }

    @Override
    protected SoundEvent getStalactiteLandingSound() {
        return CCSounds.BLOCK_SULFUR_SPIKE_LAND.get();
    }

    @Override
    protected int getMaxGrowthLength() {
        return MAX_GROWING_LENGTH;
    }

    @Override
    public OffsetType getOffsetType() {
        return OffsetType.XZ;
    }
}
