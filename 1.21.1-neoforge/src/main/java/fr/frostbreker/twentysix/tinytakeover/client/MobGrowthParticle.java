package fr.frostbreker.twentysix.tinytakeover.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * pause_mob_growth / reset_mob_growth: 26.4.1 SimpleVerticalParticle (01 §7).
 */
public class MobGrowthParticle extends TextureSheetParticle {
    protected MobGrowthParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, boolean upwards) {
        super(level, x, y, z, xa, ya, za);
        this.xd = xa;
        this.yd = ya;
        this.zd = za;
        this.gravity = 0.0F;
        this.yd += upwards ? 0.03 : -0.03;
        this.quadSize *= this.random.nextFloat() * 0.6F + 0.5F;
        this.lifetime = 8;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record PauseProvider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            MobGrowthParticle p = new MobGrowthParticle(level, x, y, z, xa, ya, za, false);
            p.pickSprite(sprites);
            return p;
        }
    }

    public record ResetProvider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            MobGrowthParticle p = new MobGrowthParticle(level, x, y, z, xa, ya, za, true);
            p.pickSprite(sprites);
            return p;
        }
    }
}
