package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public abstract class RisingParticle extends ModParticle {
    protected RisingParticle(World level, double x, double y, double z, float spread, double xa, double ya, double za, float scale,
                             TextureAtlasSprite[] sprites, float colorRange, int baseLifetime, float gravity) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprites);
        this.friction = 0.96F;
        this.particleGravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.motionX = this.motionX * spread + xa;
        this.motionY = this.motionY * spread + ya;
        this.motionZ = this.motionZ * spread + za;
        float shade = this.rand.nextFloat() * colorRange;
        this.setRBGColorF(shade, shade, shade);
        this.particleScale *= 0.75F * scale;
        this.particleMaxAge = Math.max((int) (baseLifetime / (this.rand.nextFloat() * 0.8D + 0.2D) * scale), 1);
        this.setSpriteFromAge();
    }

    /** Grows in its first moments. */
    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTicks, float rotationX, float rotationZ, float rotationYZ,
                               float rotationXY, float rotationXZ) {
        float scale = this.particleScale;
        this.particleScale = scale * MathHelper.clamp((this.particleAge + partialTicks) / this.particleMaxAge * 32.0F, 0.0F, 1.0F);
        super.renderParticle(buffer, camera, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
        this.particleScale = scale;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.isAlive()) {
            this.setSpriteFromAge();
        }
    }
}
