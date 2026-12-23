package fr.frostbreker.twentysix.common.client.particle;

import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

/** Smoke-like particle with its own friction (the vanilla one of this version has a fixed friction). */
public abstract class RisingParticle extends FrictionParticle {
    private final IAnimatedSprite sprites;

    protected RisingParticle(ClientWorld level, double x, double y, double z, float spreadX, float spreadY, float spreadZ,
                             double xa, double ya, double za, float scale, IAnimatedSprite sprites, float colorRange, int baseLifetime,
                             float gravity, boolean physics) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.friction = 0.96F;
        this.gravity = gravity;
        this.speedUpWhenYMotionIsBlocked = true;
        this.sprites = sprites;
        this.xd = this.xd * spreadX + xa;
        this.yd = this.yd * spreadY + ya;
        this.zd = this.zd * spreadZ + za;
        float shade = level.random.nextFloat() * colorRange;
        this.setColor(shade, shade, shade);
        this.quadSize *= 0.75F * scale;
        this.lifetime = Math.max((int) (baseLifetime / (level.random.nextFloat() * 0.8D + 0.2D) * scale), 1);
        this.setSpriteFromAge(sprites);
        this.hasPhysics = physics;
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.quadSize * MathHelper.clamp((this.age + partialTick) / this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);
        }
    }
}
