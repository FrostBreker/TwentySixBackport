package fr.frostbreker.twentysix.deepfreeze.init;

import net.minecraft.block.SoundType;
import net.minecraft.util.SoundEvent;

import java.util.function.Supplier;

/**
 * Block sound sets added by 26.4 (block_sound_set in vanilla, volume 1 and pitch 1 for all of them).
 */
public final class ModSoundTypes {
    public static final SoundType PACKED_ICE = of(ModSounds.BLOCK_PACKED_ICE_BREAK, ModSounds.BLOCK_PACKED_ICE_STEP,
            ModSounds.BLOCK_PACKED_ICE_PLACE, ModSounds.BLOCK_PACKED_ICE_HIT, ModSounds.BLOCK_PACKED_ICE_FALL);
    public static final SoundType ICE = of(ModSounds.BLOCK_ICE_BREAK, ModSounds.BLOCK_ICE_STEP,
            ModSounds.BLOCK_ICE_PLACE, ModSounds.BLOCK_ICE_HIT, ModSounds.BLOCK_ICE_FALL);
    public static final SoundType BLUE_ICE = of(ModSounds.BLOCK_BLUE_ICE_BREAK, ModSounds.BLOCK_BLUE_ICE_STEP,
            ModSounds.BLOCK_BLUE_ICE_PLACE, ModSounds.BLOCK_BLUE_ICE_HIT, ModSounds.BLOCK_BLUE_ICE_FALL);
    public static final SoundType FROSTED_ICE = of(ModSounds.BLOCK_FROSTED_ICE_BREAK, ModSounds.BLOCK_FROSTED_ICE_STEP,
            ModSounds.BLOCK_FROSTED_ICE_PLACE, ModSounds.BLOCK_FROSTED_ICE_HIT, ModSounds.BLOCK_FROSTED_ICE_FALL);
    public static final SoundType BRITTLE_ICE = of(ModSounds.BLOCK_BRITTLE_ICE_BREAK, ModSounds.BLOCK_BRITTLE_ICE_STEP,
            ModSounds.BLOCK_BRITTLE_ICE_PLACE, ModSounds.BLOCK_BRITTLE_ICE_HIT, ModSounds.BLOCK_BRITTLE_ICE_FALL);
    public static final SoundType ICE_CRYSTAL = of(ModSounds.BLOCK_ICE_CRYSTAL_BREAK, ModSounds.BLOCK_ICE_CRYSTAL_STEP,
            ModSounds.BLOCK_ICE_CRYSTAL_PLACE, ModSounds.BLOCK_ICE_CRYSTAL_HIT, ModSounds.BLOCK_ICE_CRYSTAL_FALL);
    public static final SoundType ICICLE = of(ModSounds.BLOCK_ICICLE_BREAK, ModSounds.BLOCK_ICICLE_STEP,
            ModSounds.BLOCK_ICICLE_PLACE, ModSounds.BLOCK_ICICLE_HIT, ModSounds.BLOCK_ICICLE_FALL);
    public static final SoundType CHISELED_SOULSHALE = of(ModSounds.BLOCK_CHISELED_SOULSHALE_BREAK, ModSounds.BLOCK_CHISELED_SOULSHALE_STEP,
            ModSounds.BLOCK_CHISELED_SOULSHALE_PLACE, ModSounds.BLOCK_CHISELED_SOULSHALE_HIT, ModSounds.BLOCK_CHISELED_SOULSHALE_FALL);

    private ModSoundTypes() {
    }

    public static SoundType of(Supplier<SoundEvent> breakSound, Supplier<SoundEvent> step,
                                        Supplier<SoundEvent> place, Supplier<SoundEvent> hit,
                                        Supplier<SoundEvent> fall) {
        return new SoundType(1.0F, 1.0F, breakSound.get(), step.get(), place.get(), hit.get(), fall.get());
    }
}
