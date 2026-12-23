package fr.frostbreker.twentysix.deepfreeze.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import net.minecraft.client.renderer.entity.model.DrownedModel;
import net.minecraft.client.renderer.entity.model.ZombieModel;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.monster.ZombieEntity;

/**
 * Frostbite: zombie model on the drowned mesh (own left arm and leg UVs), outer clothing layer for adults.
 * The baby uses the 26.x baby zombie model and frostbite_baby.png, drawn by the Tiny Takeover baby models
 * (tinytakeover.client.baby.BabyModels), so it follows the Tiny Takeover baby model setting.
 */
public class FrostbiteRenderer extends AbstractZombieRenderer<Frostbite, ZombieModel<Frostbite>> {
    private static final ResourceLocation TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite.png");
    private static final ResourceLocation OUTER_TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite_outer_layer.png");

    public FrostbiteRenderer(EntityRendererManager context) {
        super(context, new DrownedModel<>(0.0F, 0.0F, 64, 64), new ZombieModel<>(0.5F, true), new ZombieModel<>(1.0F, true));
        this.addLayer(new OuterLayer(this, new DrownedModel<>(0.25F, 0.0F, 64, 64)));
    }

    @Override
    public ResourceLocation getTextureLocation(ZombieEntity entity) {
        return TEXTURE;
    }

    private static class OuterLayer extends LayerRenderer<Frostbite, ZombieModel<Frostbite>> {
        private final ZombieModel<Frostbite> model;

        OuterLayer(IEntityRenderer<Frostbite, ZombieModel<Frostbite>> parent, ZombieModel<Frostbite> model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(MatrixStack poseStack, IRenderTypeBuffer buffer, int light, Frostbite entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!entity.isBaby()) {
                coloredCutoutModelCopyLayerRender(this.getParentModel(), this.model, OUTER_TEXTURE, poseStack, buffer, light,
                        entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
            }
        }
    }
}
