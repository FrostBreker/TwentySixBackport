package fr.frostbreker.twentysix.client.renderer;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FrostbiteRenderer extends RenderBiped<Frostbite> {
    private static final ResourceLocation TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite.png");
    private static final ResourceLocation OUTER_TEXTURE = TwentySixMod.id("textures/entity/zombie/frostbite_outer_layer.png");

    public FrostbiteRenderer(RenderManager manager) {
        super(manager, new Model(0.0F), 0.5F);
        this.addLayer(new LayerBipedArmor(this) {
            @Override
            protected void initArmor() {
                this.modelLeggings = new ModelZombie(0.5F, true);
                this.modelArmor = new ModelZombie(1.0F, true);
            }
        });
        this.addLayer(new OuterLayer(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(Frostbite entity) {
        return TEXTURE;
    }

    /** Zombie with a 64x64 texture: the left limbs have their own place in it. */
    private static class Model extends ModelZombie {
        Model(float inflate) {
            super(inflate, false);
            this.bipedLeftArm = new ModelRenderer(this, 32, 48);
            this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, inflate);
            this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
            this.bipedLeftLeg = new ModelRenderer(this, 16, 48);
            this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, inflate);
            this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
        }
    }

    private static class OuterLayer implements LayerRenderer<Frostbite> {
        private final FrostbiteRenderer renderer;
        private final Model model = new Model(0.25F);

        OuterLayer(FrostbiteRenderer renderer) {
            this.renderer = renderer;
        }

        @Override
        public void doRenderLayer(Frostbite entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float yaw, float pitch,
                                  float scale) {
            if (entity.isInvisible()) {
                return;
            }
            this.model.setModelAttributes(this.renderer.getMainModel());
            this.model.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.renderer.bindTexture(OUTER_TEXTURE);
            this.model.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
        }

        @Override
        public boolean shouldCombineTextures() {
            return true;
        }
    }
}
