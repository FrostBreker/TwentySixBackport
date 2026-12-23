package fr.frostbreker.twentysix.deepfreeze.client;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import fr.frostbreker.twentysix.common.client.particle.FrictionParticle;
import net.minecraft.particles.BasicParticleType;

/**
 * Snowflake of the Freezing effect (26.4): falls slowly while spinning, lies on the ground for one second.
 */
public class FreezingParticle extends FrictionParticle {
    private final float rotSpeed;
    private boolean landed;

    protected FreezingParticle(ClientWorld level, double x, double y, double z, IAnimatedSprite sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.xd = (this.random.nextFloat() * 2.0F - 1.0F) * 0.01F;
        this.yd = (this.random.nextFloat() * 2.0F - 1.0F) * 0.01F * 0.25F;
        this.zd = (this.random.nextFloat() * 2.0F - 1.0F) * 0.01F;
        this.gravity = 0.125F;
        this.friction = 1.0F;
        this.quadSize *= 0.81F;
        int base = (int) (32.0D / (this.random.nextFloat() * 0.8D + 0.2D));
        this.lifetime = (int) Math.max(base * 0.9F, 10.0F);
        this.rotSpeed = (this.random.nextFloat() - 0.5F) * 0.1F;
        this.roll = this.rotSpeed * 5.0F;
        this.pickSprite(sprites);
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
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.oRoll = this.roll;
        this.roll += (float) Math.PI * this.rotSpeed * 2.0F * (float) Math.exp(this.age / -8.0F);
        if (this.onGround && !this.landed) {
            this.lifetime = this.age + 20;
            this.landed = true;
        }
        this.move(this.xd, this.yd, this.zd);
        this.yd -= 0.003F;
        this.yd = Math.max(this.yd, -0.14F);
    }

    public static class Provider implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprites;

        public Provider(IAnimatedSprite sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new FreezingParticle(level, x, y, z, this.sprites);
        }
    }
}
