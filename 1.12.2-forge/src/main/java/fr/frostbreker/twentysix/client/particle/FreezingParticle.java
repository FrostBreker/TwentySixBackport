package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class FreezingParticle extends ModParticle {
    private final float rotSpeed;
    private boolean landed;

    public FreezingParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprites);
        this.motionX = (this.rand.nextFloat() * 2.0F - 1.0F) * 0.01F;
        this.motionY = (this.rand.nextFloat() * 2.0F - 1.0F) * 0.01F * 0.25F;
        this.motionZ = (this.rand.nextFloat() * 2.0F - 1.0F) * 0.01F;
        this.particleScale *= 0.81F;
        int base = (int) (32.0D / (this.rand.nextFloat() * 0.8D + 0.2D));
        this.particleMaxAge = (int) Math.max(base * 0.9F, 10.0F);
        this.rotSpeed = (this.rand.nextFloat() - 0.5F) * 0.1F;
        this.particleAngle = this.rotSpeed * 5.0F;
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        this.prevParticleAngle = this.particleAngle;
        this.particleAngle += (float) Math.PI * this.rotSpeed * 2.0F * (float) Math.exp(this.particleAge / -8.0F);
        if (this.onGround && !this.landed) {
            this.particleMaxAge = this.particleAge + 20;
            this.landed = true;
        }
        this.move(this.motionX, this.motionY, this.motionZ);
        this.motionY = Math.max(this.motionY - 0.003F, -0.14F);
    }
}
