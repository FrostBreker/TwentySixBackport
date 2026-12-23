package fr.frostbreker.twentysix.client.renderer;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Poplar boat, with the chest of the chest boat drawn on top of the vanilla model. */
@SideOnly(Side.CLIENT)
public class PoplarBoatRenderer extends RenderBoat {
    private static final ResourceLocation BOAT = TwentySixMod.id("textures/entity/boat/poplar.png");
    private static final ResourceLocation CHEST_BOAT = TwentySixMod.id("textures/entity/chest_boat/poplar.png");

    public PoplarBoatRenderer(RenderManager manager, boolean hasChest) {
        super(manager);
        if (hasChest) {
            this.modelBoat = new ChestBoatModel();
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBoat boat) {
        return BOAT;
    }

    private static class ChestBoatModel extends ModelBoat {
        private final ModelRenderer[] chest = {
                part(0, 76, 12, 8, 12, -2.0F, -5.0F, -6.0F),
                part(0, 59, 12, 4, 12, -2.0F, -9.0F, -6.0F),
                part(0, 59, 2, 4, 1, -1.0F, -6.0F, -1.0F)
        };

        private ModelRenderer part(int u, int v, int width, int height, int depth, float x, float y, float z) {
            ModelRenderer part = new ModelRenderer(this, u, v).setTextureSize(128, 128);
            part.addBox(0.0F, 0.0F, 0.0F, width, height, depth);
            part.setRotationPoint(x, y, z);
            part.rotateAngleY = (float) -Math.PI / 2.0F;
            return part;
        }

        @Override
        public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
            super.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
            // The chest is in the lower half of the 128x128 chest boat texture. ModelBoat.render leaves its 90 degree turn on.
            Minecraft.getMinecraft().getTextureManager().bindTexture(CHEST_BOAT);
            for (ModelRenderer part : this.chest) {
                part.render(scale);
            }
        }
    }
}
