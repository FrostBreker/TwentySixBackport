package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserBaseParticleOptions;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;

/**
 * Invisible geyser emitter: base, plume and poof particles for one second (port of GeyserEruptionParticle 26.4.1).
 */
public class GeyserEruptionParticle extends NoRenderParticle {
    private final int waterBlocks;
    private final double xa;
    private final double ya;
    private final double za;
    private final GeyserParticleOptions plumeParticle;
    private final GeyserBaseParticleOptions baseParticle;
    private final GeyserBaseParticleOptions poofParticle;

    protected GeyserEruptionParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, GeyserParticleOptions options) {
        super(level, x, y, z);
        this.xa = xa;
        this.ya = ya;
        this.za = za;
        this.waterBlocks = options.waterBlocks();
        this.lifetime = 20;
        this.plumeParticle = new GeyserParticleOptions(CCParticles.GEYSER_PLUME.get(), this.waterBlocks);
        this.baseParticle = new GeyserBaseParticleOptions(CCParticles.GEYSER_BASE.get(), this.waterBlocks, 1.5F);
        this.poofParticle = new GeyserBaseParticleOptions(CCParticles.GEYSER_POOF.get(), this.waterBlocks, 2.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age % 2 == 0) {
            for (int i = 0; i < 2; ++i) {
                this.level.addParticle(this.baseParticle, this.x, this.y, this.z, this.xa, this.ya, this.za);
            }
        }
        for (int i = 0; i < this.waterBlocks + 2; ++i) {
            this.level.addParticle(this.plumeParticle, this.x, this.y, this.z, this.xa, this.ya, this.za);
        }
        if (this.age % 10 == 0) {
            for (int i = 0; i < 20; ++i) {
                this.level.addParticle(this.poofParticle, this.x, this.y, this.z, this.xa, this.ya, this.za);
            }
        }
    }

    public static class Provider implements ParticleProvider<GeyserParticleOptions> {
        @Override
        public Particle createParticle(GeyserParticleOptions options, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            return new GeyserEruptionParticle(level, x, y, z, xa, ya, za, options);
        }
    }
}
