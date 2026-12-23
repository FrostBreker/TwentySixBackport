package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.sound.SoundRemapper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Tiny Takeover 03 §5: sound variants and baby sounds of the sounds an entity plays.
 */
@Mixin(Entity.class)
public abstract class EntityPlaySoundMixin {
    @ModifyVariable(method = "playSound(Lnet/minecraft/sounds/SoundEvent;FF)V", at = @At("HEAD"), argsOnly = true)
    private SoundEvent twentysix$remap(SoundEvent sound) {
        return SoundRemapper.remap((Entity) (Object) this, sound);
    }
}
