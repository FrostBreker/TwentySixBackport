package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.tinytakeover.AgeLock;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.AgeableEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 02 §3.2: a golden-dandelion-locked baby (and the baby of an undead horse, 05 §4.1) does not grow.
 */
@Mixin(AgeableEntity.class)
public abstract class AgeableMobAgeLockMixin implements AgeLock.Holder {
    @Unique
    private byte twentysix$ageLocked = -1;

    @Shadow
    public abstract int getAge();

    @Shadow
    public abstract boolean isBaby();

    @Override
    public boolean twentysix$isAgeLocked() {
        if (twentysix$ageLocked < 0) {
            twentysix$ageLocked = (byte) (AgeLock.readFlag((AgeableEntity) (Object) this) ? 1 : 0);
        }
        return twentysix$ageLocked == 1;
    }

    @Override
    public void twentysix$setAgeLocked(boolean locked) {
        twentysix$ageLocked = (byte) (locked ? 1 : 0);
    }

    @Unique
    private boolean twentysix$blocksGrowth() {
        return twentysix$isAgeLocked() && AgeLock.enabled() || AgeLock.neverGrows((AgeableEntity) (Object) this);
    }

    @Inject(method = "setAge", at = @At("HEAD"), cancellable = true)
    private void twentysix$lockSetAge(int age, CallbackInfo ci) {
        int current = getAge();
        if (current < 0 && age > current && twentysix$blocksGrowth()) {
            ci.cancel();
        }
    }

    @Inject(method = "ageUp(IZ)V", at = @At("HEAD"), cancellable = true)
    private void twentysix$lockAgeUp(int seconds, boolean forced, CallbackInfo ci) {
        if (isBaby() && twentysix$blocksGrowth()) {
            ci.cancel();
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void twentysix$resetCache(CompoundNBT tag, CallbackInfo ci) {
        twentysix$ageLocked = -1;
    }
}
