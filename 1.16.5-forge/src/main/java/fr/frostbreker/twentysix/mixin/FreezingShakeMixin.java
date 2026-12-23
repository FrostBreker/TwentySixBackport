package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.compat.Frost;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A fully frozen mob shakes, as since 1.17. */
@Mixin(LivingRenderer.class)
public abstract class FreezingShakeMixin {
    @Shadow
    protected abstract boolean isShaking(LivingEntity entity);

    @Redirect(method = "setupRotations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/LivingRenderer;isShaking(Lnet/minecraft/entity/LivingEntity;)Z"))
    private boolean twentysix$shakeWhenFrozen(LivingRenderer<?, ?> renderer, LivingEntity entity) {
        return this.isShaking(entity) || Frost.isFullyFrozen(entity);
    }
}
