package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.tinytakeover.AgeLock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.frog.Tadpole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 02 §3.2: a locked tadpole does not grow into a frog.
 */
@Mixin(Tadpole.class)
public abstract class TadpoleAgeLockMixin implements AgeLock.Holder {
    @Unique
    private byte twentysix$ageLocked = -1;

    @Shadow
    private int age;

    @Override
    public boolean twentysix$isAgeLocked() {
        if (twentysix$ageLocked < 0) {
            twentysix$ageLocked = (byte) (AgeLock.readFlag((Tadpole) (Object) this) ? 1 : 0);
        }
        return twentysix$ageLocked == 1;
    }

    @Override
    public void twentysix$setAgeLocked(boolean locked) {
        twentysix$ageLocked = (byte) (locked ? 1 : 0);
    }

    @Inject(method = "setAge(I)V", at = @At("HEAD"), cancellable = true)
    private void twentysix$lockSetAge(int newAge, CallbackInfo ci) {
        if (newAge > age && twentysix$isAgeLocked() && AgeLock.enabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void twentysix$resetCache(CompoundTag tag, CallbackInfo ci) {
        twentysix$ageLocked = -1;
    }
}
