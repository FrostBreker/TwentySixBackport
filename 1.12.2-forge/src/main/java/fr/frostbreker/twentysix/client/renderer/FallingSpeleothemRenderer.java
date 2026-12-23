package fr.frostbreker.twentysix.client.renderer;

import fr.frostbreker.twentysix.common.block.FallingSpeleothemEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FallingSpeleothemRenderer extends Render<FallingSpeleothemEntity> {
    public FallingSpeleothemRenderer(RenderManager manager) {
        super(manager);
        this.shadowSize = 0.5F;
    }

    @Override
    public void doRender(FallingSpeleothemEntity entity, double x, double y, double z, float yaw, float partialTicks) {
        IBlockState state = entity.getState();
        BlockPos pos = new BlockPos(entity.posX, entity.getEntityBoundingBox().maxY, entity.posZ);
        if (state.getRenderType() == EnumBlockRenderType.MODEL && state != entity.world.getBlockState(pos)) {
            this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.disableLighting();
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(7, DefaultVertexFormats.BLOCK);
            GlStateManager.translate((float) (x - pos.getX() - 0.5D), (float) (y - pos.getY()), (float) (z - pos.getZ() - 0.5D));
            BlockRendererDispatcher blocks = Minecraft.getMinecraft().getBlockRendererDispatcher();
            blocks.getBlockModelRenderer().renderModel(entity.world, blocks.getModelForState(state), state, pos, buffer, false, 0L);
            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.popMatrix();
        }
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(FallingSpeleothemEntity entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
