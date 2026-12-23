package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.deepfreeze.init.ModSoundTypes;
import net.minecraft.block.SoundType;
import net.minecraft.init.SoundEvents;

/**
 * Block sound sets of Wilderness Bound (volume 1, pitch 1, 01 §8).
 */
public final class WBSoundTypes {
    public static final SoundType POPLAR_LEAVES = ModSoundTypes.of(WBSounds.BLOCK_POPLAR_LEAVES_BREAK,
            WBSounds.BLOCK_POPLAR_LEAVES_STEP, WBSounds.BLOCK_POPLAR_LEAVES_PLACE, WBSounds.BLOCK_POPLAR_LEAVES_HIT,
            WBSounds.BLOCK_POPLAR_LEAVES_FALL);
    /** Step, hit and fall: the grass sounds (26.4.1 sound set). */
    public static final SoundType RED_SHRUB = ModSoundTypes.of(WBSounds.BLOCK_RED_SHRUB_BREAK,
            () -> SoundEvents.BLOCK_GRASS_STEP, WBSounds.BLOCK_RED_SHRUB_PLACE, () -> SoundEvents.BLOCK_GRASS_HIT, () -> SoundEvents.BLOCK_GRASS_FALL);
    /** 26.4.1 has no shelf mushroom hit event: the step sound is used. */
    public static final SoundType SHELF_MUSHROOM = ModSoundTypes.of(WBSounds.BLOCK_SHELF_MUSHROOM_BREAK,
            WBSounds.BLOCK_SHELF_MUSHROOM_STEP, WBSounds.BLOCK_SHELF_MUSHROOM_PLACE, WBSounds.BLOCK_SHELF_MUSHROOM_STEP,
            WBSounds.BLOCK_SHELF_MUSHROOM_FALL);
    public static final SoundType STRAW_BED = ModSoundTypes.of(WBSounds.BLOCK_STRAW_BED_BREAK,
            WBSounds.BLOCK_STRAW_BED_STEP, WBSounds.BLOCK_STRAW_BED_PLACE, WBSounds.BLOCK_STRAW_BED_HIT, WBSounds.BLOCK_STRAW_BED_FALL);

    private WBSoundTypes() {
    }
}
