package fr.frostbreker.twentysix.chaoscubed.client;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserBaseParticleOptions;
import net.minecraft.client.world.ClientWorld;
import fr.frostbreker.twentysix.common.client.particle.RisingParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IAnimatedSprite;
import java.util.Random;

/**
 * Steam burst at the base of a geyser, also used for the poof (port of GeyserBaseParticle 26.4.1).
 */
public class GeyserBaseParticle extends RisingParticle {
    private GeyserBaseParticle(ClientWorld level, double x, double y, double z, double xa, double ya, double za, int waterBlocks,
                               float burstImpulse, float size, IAnimatedSprite sprites) {
        super(level, x, y, z, burstImpulse, burstImpulse, burstImpulse, xa, ya, za, size, sprites, 0.0F, 0, 0.0F, true);
        this.friction = 0.725F;
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;
        this.yd = Math.abs(this.yd);
        float lifetimeFactor = 0.8F + 0.2F * level.getRandom().nextFloat();
        this.lifetime = (int) (25.0F * lifetimeFactor);
    }

    @Desugar
    public record Provider(IAnimatedSprite sprites) implements IParticleFactory<GeyserBaseParticleOptions> {
        @Override
        public Particle createParticle(GeyserBaseParticleOptions options, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            Random random = level.getRandom();
            double rx = x + (random.nextFloat() - 0.5F) * 0.5F;
            double ry = y + (random.nextFloat() - 0.5F) * 0.5F + 0.2F;
            double rz = z + (random.nextFloat() - 0.5F) * 0.5F;
            int water = options.waterBlocks();
            return new GeyserBaseParticle(level, rx, ry, rz, xa, ya, za, water, options.burstImpulseBase() + 0.25F * water,
                    3.0F + 0.125F * water, this.sprites);
        }
    }
}
