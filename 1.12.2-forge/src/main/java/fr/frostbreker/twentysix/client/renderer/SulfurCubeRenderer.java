package fr.frostbreker.twentysix.client.renderer;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SulfurCubeRenderer extends RenderLiving<SulfurCube> {
    private static final ResourceLocation OUTER = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_outer.png");
    private static final ResourceLocation OUTER_SMALL = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    private static final ResourceLocation INNER = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_inner.png");
    private static final ResourceLocation INNER_SMALL = TwentySixMod.id("textures/entity/sulfur_cube/sulfur_cube_inner_small.png");
    private final Cube inner = new Cube(36, 16, 128);
    private final Cube smallInner = new Cube(20, 8, 64);

    public SulfurCubeRenderer(RenderManager manager) {
        super(manager, null, 0.25F);
        this.mainModel = this.inner;
        this.addLayer(new ContainedBlockLayer());
        this.addLayer(new OuterLayer());
    }

    /** One cube around the middle of the mob. */
    private static class Cube extends ModelBase {
        final ModelRenderer cube;

        Cube(int v, int size, int texture) {
            this.cube = new ModelRenderer(this, 0, v).setTextureSize(texture, texture);
            this.cube.addBox(-size / 2.0F, -size / 2.0F, -size / 2.0F, size, size, size);
        }

        @Override
        public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
            this.cube.render(scale);
        }
    }

    @Override
    public void doRender(SulfurCube entity, double x, double y, double z, float yaw, float partialTicks) {
        Cube model = entity.isChild() ? this.smallInner : this.inner;
        this.mainModel = model;
        model.cube.showModel = !hasBlock(entity);
        this.shadowSize = 0.25F * entity.getSize();
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    private static boolean hasBlock(SulfurCube entity) {
        return !entity.getItemStackFromSlot(SulfurCube.BODY_SLOT).isEmpty();
    }

    private static float fuseRemaining(SulfurCube entity, float partialTicks) {
        return entity.isPrimed() ? entity.getFuse() - partialTicks + 1.0F : 0.0F;
    }

    /** White flash every 5 ticks, as TNT. */
    @Override
    protected int getColorMultiplier(SulfurCube entity, float brightness, float partialTicks) {
        float fuse = fuseRemaining(entity, partialTicks);
        return fuse > 0.0F && (int) fuse / 5 % 2 == 0 ? 0xB0FFFFFF : 0;
    }

    @Override
    protected void preRenderCallback(SulfurCube entity, float partialTicks) {
        GlStateManager.scale(0.999F, 0.999F, 0.999F);
        GlStateManager.translate(0.0F, 0.001F, 0.0F);
        float size = entity.getSize();
        float squish = hasBlock(entity) ? 0.0F : (entity.oSquish + (entity.squish - entity.oSquish) * partialTicks) / (size * 0.5F + 1.0F);
        float w = 1.0F / (squish + 1.0F);
        GlStateManager.scale(w * size, 1.0F / w * size, w * size);
        float fuse = fuseRemaining(entity, partialTicks);
        if (fuse < 10.0F && fuse > 0.0F) {
            float swell = MathHelper.clamp(1.0F - fuse / 10.0F, 0.0F, 1.0F);
            swell *= swell;
            swell *= swell;
            float s = 1.0F + swell * 0.3F;
            GlStateManager.scale(s, s, s);
        }
        boolean baby = entity.isChild();
        float extra = baby ? 1.0F : 0.5F;
        GlStateManager.scale(extra, extra, extra);
        GlStateManager.translate(0.0F, (baby ? 1.24F : 0.98F) - (entity.isInvisible() ? 0.0F : 0.0625F), 0.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(SulfurCube entity) {
        return entity.isChild() ? INNER_SMALL : INNER;
    }

    private class ContainedBlockLayer implements LayerRenderer<SulfurCube> {
        @Override
        public void doRenderLayer(SulfurCube entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float yaw, float pitch,
                                  float scale) {
            ItemStack stack = entity.getItemStackFromSlot(SulfurCube.BODY_SLOT);
            if (!(stack.getItem() instanceof ItemBlock blockItem)) {
                return;
            }
            IBlockState state = blockItem.getBlock().getStateFromMeta(blockItem.getMetadata(stack.getMetadata()));
            GlStateManager.enableRescaleNormal();
            GlStateManager.pushMatrix();
            // The model is around y = 0 here, with y down.
            GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            if (entity.isChild()) {
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
            }
            GlStateManager.translate(-0.5F, -0.518F, 0.5F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            SulfurCubeRenderer.this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            Minecraft.getMinecraft().getBlockRendererDispatcher().renderBlockBrightness(state, 1.0F);
            GlStateManager.popMatrix();
            GlStateManager.disableRescaleNormal();
        }

        @Override
        public boolean shouldCombineTextures() {
            return true;
        }
    }

    private class OuterLayer implements LayerRenderer<SulfurCube> {
        private final Cube model = new Cube(0, 18, 128);
        private final Cube smallModel = new Cube(0, 10, 64);

        @Override
        public void doRenderLayer(SulfurCube entity, float limbSwing, float limbSwingAmount, float partialTicks, float age, float yaw, float pitch,
                                  float scale) {
            if (entity.isInvisible()) {
                return;
            }
            SulfurCubeRenderer.this.bindTexture(entity.isChild() ? OUTER_SMALL : OUTER);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableNormalize();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            (entity.isChild() ? this.smallModel : this.model).cube.render(scale);
            GlStateManager.disableBlend();
            GlStateManager.disableNormalize();
        }

        @Override
        public boolean shouldCombineTextures() {
            return true;
        }
    }
}
