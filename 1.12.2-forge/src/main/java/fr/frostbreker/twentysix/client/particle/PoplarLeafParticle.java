package fr.frostbreker.twentysix.client.particle;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PoplarLeafParticle extends ModParticle {
    private static final float ACCELERATION_SCALE = 0.0025F;
    private static final int LIFETIME = 300;
    private static final float WIND = 10.0F;
    private float rotSpeed;
    private final float spinAcceleration;
    private final double swirlPeriod;

    public PoplarLeafParticle(World level, double x, double y, double z, TextureAtlasSprite[] sprites) {
        super(level, x, y, z, sprites);
        this.rotSpeed = (float) Math.toRadians(this.rand.nextBoolean() ? -30.0D : 30.0D);
        this.spinAcceleration = (float) Math.toRadians(this.rand.nextBoolean() ? -5.0D : 5.0D);
        this.particleMaxAge = LIFETIME;
        this.particleGravity = 0.07F * 1.2F * ACCELERATION_SCALE;
        float size = this.rand.nextBoolean() ? 0.1F : 0.15F;
        this.setQuadSize(size);
        this.setSize(size, size);
        this.motionY = -0.021F;
        this.swirlPeriod = Math.toRadians(1000.0F + this.rand.nextFloat() * 3000.0F);
    }

    @Override
    public void onUpdate() {
        this.savePosition();
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        float relativeAge = Math.min(this.particleAge / (float) LIFETIME, 1.0F);
        this.motionX += relativeAge * Math.cos(relativeAge * this.swirlPeriod) * WIND * ACCELERATION_SCALE;
        this.motionZ += relativeAge * Math.sin(relativeAge * this.swirlPeriod) * WIND * ACCELERATION_SCALE;
        this.motionY -= this.particleGravity;
        this.rotSpeed += this.spinAcceleration / 20.0F;
        this.prevParticleAngle = this.particleAngle;
        this.particleAngle += this.rotSpeed / 20.0F;
        this.move(this.motionX, this.motionY, this.motionZ);
        if (this.onGround || this.particleAge > 1 && (this.motionX == 0.0D || this.motionZ == 0.0D)) {
            this.setExpired();
        }
    }
}
