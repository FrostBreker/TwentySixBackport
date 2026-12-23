package fr.frostbreker.twentysix.wildernessbound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import java.util.EnumMap;

/**
 * Cushion renderer (03 §4, 26.4.1 CushionRenderer).
 */
public class CushionRenderer extends EntityRenderer<Cushion> {
    private static final EnumMap<DyeColor, ResourceLocation> TEXTURES = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            TEXTURES.put(color, TwentySixMod.id("textures/entity/cushion/" + color.getName() + "_cushion.png"));
        }
    }

    private final CushionModel model;

    public CushionRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CushionModel(context.bakeLayer(CushionModel.LAYER));
    }

    @Override
    public void render(Cushion cushion, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - Direction.fromYRot(cushion.getYRot()).toYRot()));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0D, -0.25D, 0.0D);
        ResourceLocation texture = this.getTextureLocation(cushion);
        this.model.renderToBuffer(poseStack, buffers.getBuffer(this.model.renderType(texture)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(cushion, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Cushion cushion) {
        return TEXTURES.get(cushion.getColor());
    }
}
