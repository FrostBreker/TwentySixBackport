package fr.frostbreker.twentysix.wildernessbound.init;

import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.util.ForgeSoundType;

/**
 * Block sound sets of Wilderness Bound (volume 1, pitch 1, 01 §8).
 */
public final class WBSoundTypes {
    public static final ForgeSoundType POPLAR_LEAVES = new ForgeSoundType(1.0F, 1.0F, WBSounds.BLOCK_POPLAR_LEAVES_BREAK,
            WBSounds.BLOCK_POPLAR_LEAVES_STEP, WBSounds.BLOCK_POPLAR_LEAVES_PLACE, WBSounds.BLOCK_POPLAR_LEAVES_HIT,
            WBSounds.BLOCK_POPLAR_LEAVES_FALL);
    /** Step, hit and fall: the grass sounds (26.4.1 sound set). */
    public static final ForgeSoundType RED_SHRUB = new ForgeSoundType(1.0F, 1.0F, WBSounds.BLOCK_RED_SHRUB_BREAK,
            () -> SoundEvents.GRASS_STEP, WBSounds.BLOCK_RED_SHRUB_PLACE, () -> SoundEvents.GRASS_HIT, () -> SoundEvents.GRASS_FALL);
    /** 26.4.1 has no shelf mushroom hit event: the step sound is used. */
    public static final ForgeSoundType SHELF_MUSHROOM = new ForgeSoundType(1.0F, 1.0F, WBSounds.BLOCK_SHELF_MUSHROOM_BREAK,
            WBSounds.BLOCK_SHELF_MUSHROOM_STEP, WBSounds.BLOCK_SHELF_MUSHROOM_PLACE, WBSounds.BLOCK_SHELF_MUSHROOM_STEP,
            WBSounds.BLOCK_SHELF_MUSHROOM_FALL);
    public static final ForgeSoundType STRAW_BED = new ForgeSoundType(1.0F, 1.0F, WBSounds.BLOCK_STRAW_BED_BREAK,
            WBSounds.BLOCK_STRAW_BED_STEP, WBSounds.BLOCK_STRAW_BED_PLACE, WBSounds.BLOCK_STRAW_BED_HIT, WBSounds.BLOCK_STRAW_BED_FALL);

    private WBSoundTypes() {
    }
}
