package fr.frostbreker.twentysix.chaoscubed.client;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.client.world.ClientWorld;
import fr.frostbreker.twentysix.common.client.particle.RisingParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.particles.BasicParticleType;

/**
 * Noxious gas puff above a potent sulfur pool (port of NoxiousGasParticle 26.4.1).
 */
public class NoxiousGasParticle extends RisingParticle {
    private final float fadeOutStartingPoint;

    protected NoxiousGasParticle(ClientWorld level, double x, double y, double z, double xa, double ya, double za, float scale, IAnimatedSprite sprites) {
        super(level, x, y, z, 0.1F, 0.1F, 0.1F, xa, ya, za, scale, sprites, 0.3F, 5, -0.02F, true);
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;
        this.lifetime = (int) (6.0 / (this.random.nextFloat() * 0.5 + 0.5) * scale);
        this.fadeOutStartingPoint = this.lifetime / 2.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age > this.fadeOutStartingPoint) {
            float sinceFade = this.age - this.fadeOutStartingPoint;
            this.setAlpha((this.lifetime - sinceFade) / this.lifetime);
        }
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Desugar
    public record Provider(IAnimatedSprite sprites) implements IParticleFactory<BasicParticleType> {
        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            return new NoxiousGasParticle(level, x, y, z, xa, ya, za, 3.0F, this.sprites);
        }
    }
}
