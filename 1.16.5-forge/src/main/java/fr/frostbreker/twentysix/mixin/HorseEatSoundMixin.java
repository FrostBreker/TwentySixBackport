package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import net.minecraft.util.SoundEvent;
import net.minecraft.entity.passive.horse.HorseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Tiny Takeover 03 §5: the horse plays its eating sound with Level.playSound, not Entity.playSound.
 */
@Mixin(HorseEntity.class)
public abstract class HorseEatSoundMixin {
    @Inject(method = "getEatingSound", at = @At("RETURN"), cancellable = true)
    private void twentysix$babyEat(CallbackInfoReturnable<SoundEvent> cir) {
        cir.setReturnValue(SoundRemapper.remap((HorseEntity) (Object) this, cir.getReturnValue()));
    }
}
