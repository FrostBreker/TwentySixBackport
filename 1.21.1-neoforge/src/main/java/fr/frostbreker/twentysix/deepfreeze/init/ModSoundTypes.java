package fr.frostbreker.twentysix.deepfreeze.init;

import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Block sound sets added by 26.4 (block_sound_set in vanilla, volume 1 and pitch 1 for all of them).
 */
public final class ModSoundTypes {
    public static final DeferredSoundType PACKED_ICE = of(ModSounds.BLOCK_PACKED_ICE_BREAK, ModSounds.BLOCK_PACKED_ICE_STEP,
            ModSounds.BLOCK_PACKED_ICE_PLACE, ModSounds.BLOCK_PACKED_ICE_HIT, ModSounds.BLOCK_PACKED_ICE_FALL);
    public static final DeferredSoundType ICE = of(ModSounds.BLOCK_ICE_BREAK, ModSounds.BLOCK_ICE_STEP,
            ModSounds.BLOCK_ICE_PLACE, ModSounds.BLOCK_ICE_HIT, ModSounds.BLOCK_ICE_FALL);
    public static final DeferredSoundType BLUE_ICE = of(ModSounds.BLOCK_BLUE_ICE_BREAK, ModSounds.BLOCK_BLUE_ICE_STEP,
            ModSounds.BLOCK_BLUE_ICE_PLACE, ModSounds.BLOCK_BLUE_ICE_HIT, ModSounds.BLOCK_BLUE_ICE_FALL);
    public static final DeferredSoundType FROSTED_ICE = of(ModSounds.BLOCK_FROSTED_ICE_BREAK, ModSounds.BLOCK_FROSTED_ICE_STEP,
            ModSounds.BLOCK_FROSTED_ICE_PLACE, ModSounds.BLOCK_FROSTED_ICE_HIT, ModSounds.BLOCK_FROSTED_ICE_FALL);
    public static final DeferredSoundType BRITTLE_ICE = of(ModSounds.BLOCK_BRITTLE_ICE_BREAK, ModSounds.BLOCK_BRITTLE_ICE_STEP,
            ModSounds.BLOCK_BRITTLE_ICE_PLACE, ModSounds.BLOCK_BRITTLE_ICE_HIT, ModSounds.BLOCK_BRITTLE_ICE_FALL);
    public static final DeferredSoundType ICE_CRYSTAL = of(ModSounds.BLOCK_ICE_CRYSTAL_BREAK, ModSounds.BLOCK_ICE_CRYSTAL_STEP,
            ModSounds.BLOCK_ICE_CRYSTAL_PLACE, ModSounds.BLOCK_ICE_CRYSTAL_HIT, ModSounds.BLOCK_ICE_CRYSTAL_FALL);
    public static final DeferredSoundType ICICLE = of(ModSounds.BLOCK_ICICLE_BREAK, ModSounds.BLOCK_ICICLE_STEP,
            ModSounds.BLOCK_ICICLE_PLACE, ModSounds.BLOCK_ICICLE_HIT, ModSounds.BLOCK_ICICLE_FALL);
    public static final DeferredSoundType CHISELED_SOULSHALE = of(ModSounds.BLOCK_CHISELED_SOULSHALE_BREAK, ModSounds.BLOCK_CHISELED_SOULSHALE_STEP,
            ModSounds.BLOCK_CHISELED_SOULSHALE_PLACE, ModSounds.BLOCK_CHISELED_SOULSHALE_HIT, ModSounds.BLOCK_CHISELED_SOULSHALE_FALL);

    private ModSoundTypes() {
    }

    private static DeferredSoundType of(DeferredHolder<SoundEvent, SoundEvent> breakSound, DeferredHolder<SoundEvent, SoundEvent> step,
                                        DeferredHolder<SoundEvent, SoundEvent> place, DeferredHolder<SoundEvent, SoundEvent> hit,
                                        DeferredHolder<SoundEvent, SoundEvent> fall) {
        return new DeferredSoundType(1.0F, 1.0F, breakSound, step, place, hit, fall);
    }
}
