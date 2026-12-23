package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.wildernessbound.block.StrawBedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Straw bed sleep height (02 §5.4): 26.4.1 lays the sleeper on the foot shape (4 px) instead of the 9 px bed, so the
 * 1.21.1 offset 0.6875 becomes 0.375.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityStrawBedMixin extends Entity {
    private LivingEntityStrawBedMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "setPosToBed", at = @At("TAIL"))
    private void twentysix$strawBedHeight(BlockPos pos, CallbackInfo ci) {
        if (this.level().getBlockState(pos).getBlock() instanceof StrawBedBlock) {
            this.setPos(pos.getX() + 0.5D, pos.getY() + 0.375D, pos.getZ() + 0.5D);
        }
    }
}
