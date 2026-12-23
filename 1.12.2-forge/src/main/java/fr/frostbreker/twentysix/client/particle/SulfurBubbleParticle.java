package fr.frostbreker.twentysix.client.particle;

import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SulfurBubbleParticle extends ModParticle {
    private static final float SIZE_END = 0.15F;
    private final double yStart;
    private final double yEnd;
    private final float sizeStart;
    private double yPrev;

    public SulfurBubbleParticle(World level, double x, double y, double z, double xa, double za, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, sprites);
        this.particleGravity = -0.04F;
        this.friction = 0.85F;
        this.setSize(0.02F, 0.02F);
        this.motionX = xa * 0.2F + (this.rand.nextFloat() * 2.0F - 1.0F) * 0.02F;
        this.motionZ = za * 0.2F + (this.rand.nextFloat() * 2.0F - 1.0F) * 0.02F;
        this.sizeStart = 0.02F + 0.02F * this.rand.nextFloat();
        this.setQuadSize(this.sizeStart);
        this.particleMaxAge = Integer.MAX_VALUE;
        this.yStart = y;
        this.yEnd = y + 3.0;
        this.yPrev = y;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!C.isWaterSource(this.world, new BlockPos(this.posX, this.posY, this.posZ)) || this.posY >= this.yEnd || this.posY <= this.yPrev) {
            this.setExpired();
        }
        this.motionX += this.wiggle();
        this.motionZ += this.wiggle();
        this.move(this.motionX, 0.0, this.motionZ);
        float progress = (float) ((this.posY - this.yStart) / (this.yEnd - this.yStart));
        this.setQuadSize(this.sizeStart + progress * (SIZE_END - this.sizeStart));
        this.yPrev = this.posY;
    }

    private double wiggle() {
        return this.rand.nextFloat() * 0.003F * (this.rand.nextBoolean() ? 1 : -1) * 0.5;
    }
}
