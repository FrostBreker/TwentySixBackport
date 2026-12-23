package fr.frostbreker.twentysix.wildernessbound.client;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import fr.frostbreker.twentysix.common.client.particle.FrictionParticle;
import net.minecraft.particles.BasicParticleType;

/**
 * Falling poplar leaf (02 §2.4): 26.4.1 FallingParticle with the PoplarProvider values (fall acceleration 0.07, side
 * acceleration 10, swirl, no flow away, scale 2, start velocity 0.021).
 */
public class PoplarLeafParticle extends FrictionParticle {
    private static final float ACCELERATION_SCALE = 0.0025F;
    private static final int INITIAL_LIFETIME = 300;
    private float rotSpeed = (float) Math.toRadians(this.random.nextBoolean() ? -30.0D : 30.0D);
    private final float spinAcceleration = (float) Math.toRadians(this.random.nextBoolean() ? -5.0D : 5.0D);
    private final float windBig;
    private final double swirlPeriod;

    protected PoplarLeafParticle(ClientWorld level, double x, double y, double z, IAnimatedSprite sprites,
                                 float fallAcceleration, float sideAcceleration, float scale, float startVelocity) {
        super(level, x, y, z);
        this.pickSprite(sprites);
        this.windBig = sideAcceleration;
        this.lifetime = INITIAL_LIFETIME;
        this.gravity = fallAcceleration * 1.2F * ACCELERATION_SCALE;
        float size = scale * (this.random.nextBoolean() ? 0.05F : 0.075F);
        this.quadSize = size;
        this.setSize(size, size);
        this.friction = 1.0F;
        this.yd = -startVelocity;
        float particleRandom = this.random.nextFloat();
        this.swirlPeriod = Math.toRadians(1000.0F + particleRandom * 3000.0F);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        }
        if (this.removed) {
            return;
        }
        float relativeAge = Math.min((INITIAL_LIFETIME - this.lifetime) / (float) INITIAL_LIFETIME, 1.0F);
        double xa = relativeAge * Math.cos(relativeAge * this.swirlPeriod) * this.windBig;
        double za = relativeAge * Math.sin(relativeAge * this.swirlPeriod) * this.windBig;
        this.xd += xa * ACCELERATION_SCALE;
        this.zd += za * ACCELERATION_SCALE;
        this.yd -= this.gravity;
        this.rotSpeed += this.spinAcceleration / 20.0F;
        this.oRoll = this.roll;
        this.roll += this.rotSpeed / 20.0F;
        this.move(this.xd, this.yd, this.zd);
        if (this.onGround || this.lifetime < INITIAL_LIFETIME - 1 && (this.xd == 0.0D || this.zd == 0.0D)) {
            this.remove();
        }
        if (!this.removed) {
            this.xd *= this.friction;
            this.yd *= this.friction;
            this.zd *= this.friction;
        }
    }

    public static class Provider implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprites;

        public Provider(IAnimatedSprite sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new PoplarLeafParticle(level, x, y, z, this.sprites, 0.07F, 10.0F, 2.0F, 0.021F);
        }
    }
}
