package fr.frostbreker.twentysix.mixin;

import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.layers.VillagerLevelPendantLayer;
import net.minecraft.client.renderer.entity.model.IHeadToggle;
import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyGenericLayers;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyGenericModel;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.layers.LlamaDecorLayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 04: draws babies with their 26.x model (26.x AdultAndBabyModelPair). The baby model replaces the
 * renderer's model while the baby is drawn; it is already baby-sized, so the 1.21.1 baby scaling is turned off.
 */
@Mixin(LivingRenderer.class)
public abstract class LivingEntityRendererBabyMixin {
    @Shadow
    protected EntityModel<?> model;

    @Unique
    private EntityModel<?> twentysix$adultModel;

    @SuppressWarnings("unchecked")
    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V", at = @At("HEAD"))
    private void twentysix$swapToBaby(LivingEntity entity, float yaw, float partialTicks, MatrixStack poseStack, IRenderTypeBuffer buffer, int light, CallbackInfo ci) {
        twentysix$adultModel = null;
        if (!BabyModels.active(entity)) {
            return;
        }
        EntityModel<?> baby = BabyModels.model(entity.getType());
        if (baby == null || BabyModels.babyTexture(((EntityRenderer<LivingEntity>) (Object) this).getTextureLocation(entity)) == null) {
            return;
        }
        twentysix$adultModel = model;
        model = baby;
        BabyModels.beginRendering();
    }

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V", at = @At("RETURN"))
    private void twentysix$restoreAdult(LivingEntity entity, float yaw, float partialTicks, MatrixStack poseStack, IRenderTypeBuffer buffer, int light, CallbackInfo ci) {
        if (twentysix$adultModel != null) {
            model = twentysix$adultModel;
            twentysix$adultModel = null;
            BabyModels.endRendering();
        }
    }

    @Redirect(method = "render(Lnet/minecraft/entity/LivingEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingRenderer;scale(Lnet/minecraft/entity/LivingEntity;Lcom/mojang/blaze3d/matrix/MatrixStack;F)V"))
    private void twentysix$babyScale(LivingRenderer<LivingEntity, ?> renderer, LivingEntity entity, MatrixStack poseStack, float partialTicks) {
        if (twentysix$adultModel != null) {
            model.young = false;
            return;
        }
        ((LivingEntityRendererInvoker) renderer).twentysix$scale(entity, poseStack, partialTicks);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(method = "render(Lnet/minecraft/entity/LivingEntity;FFLcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/LayerRenderer;render(Lcom/mojang/blaze3d/matrix/MatrixStack;Lnet/minecraft/client/renderer/IRenderTypeBuffer;ILnet/minecraft/entity/Entity;FFFFFF)V"))
    private void twentysix$babyLayer(LayerRenderer layer, MatrixStack poseStack, IRenderTypeBuffer buffer, int light, Entity entity,
                                     float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (twentysix$adultModel == null) {
            layer.render(poseStack, buffer, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            return;
        }
        if (layer instanceof BipedArmorLayer || layer instanceof LlamaDecorLayer) {
            return;
        }
        if (layer instanceof SheepWoolLayer || layer instanceof VillagerLevelPendantLayer && model instanceof IHeadToggle) {
            layer.render(poseStack, buffer, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            return;
        }
        if (model instanceof BabyGenericModel<?>) {
            BabyGenericLayers.render(layer, model, poseStack, buffer, light, (LivingEntity) entity, limbSwing, limbSwingAmount,
                    partialTicks, ageInTicks, netHeadYaw, headPitch);
            return;
        }
        layer.render(poseStack, buffer, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
    }
}
