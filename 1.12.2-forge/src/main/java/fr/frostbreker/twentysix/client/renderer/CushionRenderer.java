package fr.frostbreker.twentysix.client.renderer;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.wildernessbound.entity.Cushion;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.EnumMap;

@SideOnly(Side.CLIENT)
public class CushionRenderer extends Render<Cushion> {
    private static final EnumMap<EnumDyeColor, ResourceLocation> TEXTURES = new EnumMap<>(EnumDyeColor.class);

    static {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            TEXTURES.put(color, TwentySixMod.id("textures/entity/cushion/" + WBBlocks.name(color) + "_cushion.png"));
        }
    }

    private final ModelRenderer cushion = new ModelRenderer(new ModelBase() {
    }, 0, 0).setTextureSize(64, 64);

    public CushionRenderer(RenderManager manager) {
        super(manager);
        this.cushion.addBox(-31.0F, -4.0F, -1.0F, 16, 4, 16, -0.005F);
        this.cushion.setRotationPoint(23.0F, 4.0F, -7.0F);
    }

    @Override
    public void doRender(Cushion cushion, double x, double y, double z, float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(180.0F - EnumFacing.fromAngle(cushion.rotationYaw).getHorizontalAngle(), 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0D, -0.25D, 0.0D);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.bindEntityTexture(cushion);
        this.cushion.render(0.0625F);
        GlStateManager.popMatrix();
        super.doRender(cushion, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Cushion cushion) {
        return TEXTURES.get(cushion.getColor());
    }
}
