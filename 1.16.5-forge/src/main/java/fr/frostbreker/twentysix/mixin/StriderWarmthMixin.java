package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.tinytakeover.AgeLock;
import net.minecraft.entity.passive.StriderEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 05 §4.3: a strider riding a strider that is not cold is not cold either (26.1).
 */
@Mixin(StriderEntity.class)
public abstract class StriderWarmthMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void twentysix$warmOnWarmStrider(CallbackInfo ci) {
        StriderEntity self = (StriderEntity) (Object) this;
        if (!self.isNoAi() && self.getVehicle() instanceof StriderEntity vehicle && !vehicle.isSuffocating() && AgeLock.behaviourChanges()) {
            self.setSuffocating(false);
        }
    }
}
