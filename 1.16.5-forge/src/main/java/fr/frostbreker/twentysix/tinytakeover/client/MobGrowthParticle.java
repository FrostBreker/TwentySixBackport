package fr.frostbreker.twentysix.tinytakeover.client;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.particles.BasicParticleType;

/**
 * pause_mob_growth / reset_mob_growth: 26.4.1 SimpleVerticalParticle (01 §7).
 */
public class MobGrowthParticle extends SpriteTexturedParticle {
    protected MobGrowthParticle(ClientWorld level, double x, double y, double z, double xa, double ya, double za, boolean upwards) {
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
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Desugar
    public record PauseProvider(IAnimatedSprite sprites) implements IParticleFactory<BasicParticleType> {
        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            MobGrowthParticle p = new MobGrowthParticle(level, x, y, z, xa, ya, za, false);
            p.pickSprite(sprites);
            return p;
        }
    }

    @Desugar
    public record ResetProvider(IAnimatedSprite sprites) implements IParticleFactory<BasicParticleType> {
        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            MobGrowthParticle p = new MobGrowthParticle(level, x, y, z, xa, ya, za, true);
            p.pickSprite(sprites);
            return p;
        }
    }
}
