package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.particle.GeyserBaseParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.RandomSource;

/**
 * Steam burst at the base of a geyser, also used for the poof (port of GeyserBaseParticle 26.4.1).
 */
public class GeyserBaseParticle extends BaseAshSmokeParticle {
    private GeyserBaseParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, int waterBlocks,
                               float burstImpulse, float size, SpriteSet sprites) {
        super(level, x, y, z, burstImpulse, burstImpulse, burstImpulse, xa, ya, za, size, sprites, 0.0F, 0, 0.0F, true);
        this.friction = 0.725F;
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;
        this.yd = Math.abs(this.yd);
        float lifetimeFactor = 0.8F + 0.2F * level.getRandom().nextFloat();
        this.lifetime = (int) (25.0F * lifetimeFactor);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<GeyserBaseParticleOptions> {
        @Override
        public Particle createParticle(GeyserBaseParticleOptions options, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            RandomSource random = level.getRandom();
            double rx = x + (random.nextFloat() - 0.5F) * 0.5F;
            double ry = y + (random.nextFloat() - 0.5F) * 0.5F + 0.2F;
            double rz = z + (random.nextFloat() - 0.5F) * 0.5F;
            int water = options.waterBlocks();
            return new GeyserBaseParticle(level, rx, ry, rz, xa, ya, za, water, options.burstImpulseBase() + 0.25F * water,
                    3.0F + 0.125F * water, this.sprites);
        }
    }
}
