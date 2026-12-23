package fr.frostbreker.twentysix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.twentysix.tinytakeover.client.baby.BabyModels;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tiny Takeover 04: layers that copy the body model (sheep wool, drowned outer layer, cat collar) draw the 26.x baby
 * copy model on a 26.x baby; other copy layers are hidden on it, as their adult model would not fit.
 */
@Mixin(RenderLayer.class)
public abstract class RenderLayerBabyMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "coloredCutoutModelCopyLayerRender", at = @At("HEAD"), cancellable = true)
    private static void twentysix$babyCopyLayer(EntityModel parent, EntityModel model, ResourceLocation texture, PoseStack poseStack,
                                                MultiBufferSource buffer, int light, LivingEntity entity, float limbSwing,
                                                float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch,
                                                float partialTicks, float red, float green, float blue, CallbackInfo ci) {
        if (!BabyModels.rendering() || BabyModels.isLayerModel(model)) {
            return;
        }
        ci.cancel();
        EntityModel baby = BabyModels.layerModel(texture);
        if (baby == null || entity.isInvisible()) {
            return;
        }
        parent.copyPropertiesTo(baby);
        baby.young = false;
        baby.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
        baby.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        baby.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), red, green, blue, 1.0F);
    }
}
