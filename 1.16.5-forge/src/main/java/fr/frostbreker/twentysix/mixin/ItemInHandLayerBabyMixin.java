package fr.frostbreker.twentysix.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.util.HandSide;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tiny Takeover 04: a 26.x baby holds its items at half size, at the hand of its baby model. */
@Mixin(HeldItemLayer.class)
public abstract class ItemInHandLayerBabyMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/model/IHasArm;translateToHand(Lnet/minecraft/util/HandSide;Lcom/mojang/blaze3d/matrix/MatrixStack;)V",
            shift = At.Shift.AFTER))
    private void twentysix$babyItemScale(LivingEntity entity, ItemStack stack, ItemCameraTransforms.TransformType context, HandSide arm,
                                         MatrixStack poseStack, IRenderTypeBuffer buffer, int light, CallbackInfo ci) {
        if (BabyModels.rendering()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
    }
}
