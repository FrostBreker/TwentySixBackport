package fr.frostbreker.twentysix.deepfreeze.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import net.minecraft.client.model.DrownedModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/**
 * Frostbite: zombie model on the drowned mesh (own left arm and leg UVs), outer clothing layer for adults.
 * The baby uses the 26.x baby zombie model and frostbite_baby.png, drawn by the Tiny Takeover baby models
 * (tinytakeover.client.baby.BabyModels), so it follows the Tiny Takeover baby model setting.
 */
public class FrostbiteRenderer extends AbstractZombieRenderer<Frostbite, ZombieModel<Frostbite>> {
    public static final ModelLayerLocation FROSTBITE = new ModelLayerLocation(TwentySixMod.id("frostbite"), "main");
    public static final ModelLayerLocation FROSTBITE_OUTER_LAYER = new ModelLayerLocation(TwentySixMod.id("frostbite"), "outer");
    private static final ResourceLocation TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite.png");
    private static final ResourceLocation OUTER_TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite_outer_layer.png");

    public FrostbiteRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(FROSTBITE)),
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
        this.addLayer(new OuterLayer(this, new ZombieModel<>(context.bakeLayer(FROSTBITE_OUTER_LAYER))));
    }

    public static LayerDefinition createBodyLayer() {
        return DrownedModel.createBodyLayer(CubeDeformation.NONE);
    }

    public static LayerDefinition createOuterLayer() {
        return DrownedModel.createBodyLayer(new CubeDeformation(0.25F));
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie entity) {
        return TEXTURE;
    }

    private static class OuterLayer extends RenderLayer<Frostbite, ZombieModel<Frostbite>> {
        private final ZombieModel<Frostbite> model;

        OuterLayer(RenderLayerParent<Frostbite, ZombieModel<Frostbite>> parent, ZombieModel<Frostbite> model) {
            super(parent);
            this.model = model;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int light, Frostbite entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!entity.isBaby()) {
                coloredCutoutModelCopyLayerRender(this.getParentModel(), this.model, OUTER_TEXTURE, poseStack, buffer, light,
                        entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
            }
        }
    }
}
