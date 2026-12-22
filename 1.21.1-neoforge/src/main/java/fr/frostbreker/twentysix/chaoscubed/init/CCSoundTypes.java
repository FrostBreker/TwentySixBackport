package fr.frostbreker.twentysix.chaoscubed.init;

import net.neoforged.neoforge.common.util.DeferredSoundType;

/**
 * Block sound sets of Chaos Cubed (SoundType SULFUR, CINNABAR, POTENT_SULFUR, SULFUR_SPIKE: volume 1, pitch 1).
 */
public final class CCSoundTypes {
    public static final DeferredSoundType SULFUR = new DeferredSoundType(1.0F, 1.0F, CCSounds.BLOCK_SULFUR_BREAK,
            CCSounds.BLOCK_SULFUR_STEP, CCSounds.BLOCK_SULFUR_PLACE, CCSounds.BLOCK_SULFUR_HIT, CCSounds.BLOCK_SULFUR_FALL);
    public static final DeferredSoundType CINNABAR = new DeferredSoundType(1.0F, 1.0F, CCSounds.BLOCK_CINNABAR_BREAK,
            CCSounds.BLOCK_CINNABAR_STEP, CCSounds.BLOCK_CINNABAR_PLACE, CCSounds.BLOCK_CINNABAR_HIT, CCSounds.BLOCK_CINNABAR_FALL);
    public static final DeferredSoundType POTENT_SULFUR = new DeferredSoundType(1.0F, 1.0F, CCSounds.BLOCK_POTENT_SULFUR_BREAK,
            CCSounds.BLOCK_POTENT_SULFUR_STEP, CCSounds.BLOCK_POTENT_SULFUR_PLACE, CCSounds.BLOCK_POTENT_SULFUR_HIT,
            CCSounds.BLOCK_POTENT_SULFUR_FALL);
    public static final DeferredSoundType SULFUR_SPIKE = new DeferredSoundType(1.0F, 1.0F, CCSounds.BLOCK_SULFUR_SPIKE_BREAK,
            CCSounds.BLOCK_SULFUR_SPIKE_STEP, CCSounds.BLOCK_SULFUR_SPIKE_PLACE, CCSounds.BLOCK_SULFUR_SPIKE_HIT,
            CCSounds.BLOCK_SULFUR_SPIKE_FALL);

    private CCSoundTypes() {
    }
}
