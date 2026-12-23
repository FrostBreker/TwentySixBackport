package fr.frostbreker.twentysix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tiny Takeover 04: a 26.x baby holds its items at half size, at the hand of its baby model. */
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerBabyMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V",
            shift = At.Shift.AFTER))
    private void twentysix$babyItemScale(LivingEntity entity, ItemStack stack, ItemTransforms.TransformType context, HumanoidArm arm,
                                         PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (BabyModels.rendering()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
    }
}
