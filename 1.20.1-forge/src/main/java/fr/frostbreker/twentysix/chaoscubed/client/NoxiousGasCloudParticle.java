package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Invisible emitter of noxious gas puffs around the gas source (port of NoxiousGasCloudParticle 26.4.1).
 */
public class NoxiousGasCloudParticle extends NoRenderParticle {
    private static final int PARTICLE_TICKS = 2;

    protected NoxiousGasCloudParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.lifetime = 20;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age % PARTICLE_TICKS == 0) {
            BlockPos source = BlockPos.containing(this.x, this.y, this.z);
            RandomSource random = this.level.getRandom();
            Vec3 direction = new Vec3(random.nextFloat() - 0.5F, 0.0, random.nextFloat() - 0.5F).normalize();
            float distance = random.nextFloat() * 3.0F;
            Vec3 pos = Vec3.atCenterOf(source).add(direction.scale(distance)).subtract(0.0, 0.25, 0.0);
            if (PotentSulfurBlockEntity.canBeReachedByNoxiousGas(this.level, source, pos)) {
                this.level.addAlwaysVisibleParticle(CCParticles.NOXIOUS_GAS.get(), pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xa, double ya, double za) {
            return new NoxiousGasCloudParticle(level, x, y, z);
        }
    }
}
