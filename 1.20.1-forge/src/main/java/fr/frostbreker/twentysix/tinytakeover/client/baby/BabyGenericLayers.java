package fr.frostbreker.twentysix.tinytakeover.client.baby;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.layers.HorseMarkingLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;

/**
 * Layers of a baby drawn with {@link BabyGenericModel}: the vanilla layers expect the adult model class, so the ones
 * that matter on a baby (horse markings, wolf and cat collars) are drawn here and the others are left out.
 */
public final class BabyGenericLayers {
    private BabyGenericLayers() {
    }

    /** Draws the baby version of the layer; returns false when the layer is left out. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean render(RenderLayer<?, ?> layer, EntityModel model, PoseStack poseStack, MultiBufferSource buffer, int light,
                                 LivingEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                                 float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) {
            return false;
        }
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        if (layer instanceof HorseMarkingLayer && entity instanceof Horse horse) {
            String name = switch (horse.getMarkings()) {
                case NONE -> null;
                case WHITE -> "white";
                case WHITE_FIELD -> "whitefield";
                case WHITE_DOTS -> "whitedots";
                case BLACK_DOTS -> "blackdots";
            };
            if (name != null) {
                ResourceLocation texture = new ResourceLocation("textures/entity/horse/horse_markings_" + name + ".png");
                model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(texture)), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            }
            return true;
        } else if (layer instanceof WolfCollarLayer && entity instanceof Wolf wolf) {
            if (wolf.isTame()) {
                ResourceLocation texture = new ResourceLocation("textures/entity/wolf/wolf_collar.png");
                model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay,
                        wolf.getCollarColor().getTextureDiffuseColors()[0], wolf.getCollarColor().getTextureDiffuseColors()[1],
                        wolf.getCollarColor().getTextureDiffuseColors()[2], 1.0F);
            }
            return true;
        } else if (layer instanceof CatCollarLayer && entity instanceof Cat cat) {
            EntityModel collar = BabyModels.catCollar();
            if (cat.isTame() && collar != null) {
                model.copyPropertiesTo(collar);
                collar.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
                collar.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                ResourceLocation texture = new ResourceLocation("textures/entity/cat/cat_collar.png");
                poseStack.pushPose();
                poseStack.scale(1.01F, 1.01F, 1.01F);
                collar.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay,
                        cat.getCollarColor().getTextureDiffuseColors()[0], cat.getCollarColor().getTextureDiffuseColors()[1],
                        cat.getCollarColor().getTextureDiffuseColors()[2], 1.0F);
                poseStack.popPose();
            }
            return true;
        }
        return false;
    }
}
