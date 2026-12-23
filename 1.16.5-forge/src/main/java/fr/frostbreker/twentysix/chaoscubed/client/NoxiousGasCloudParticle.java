package fr.frostbreker.twentysix.chaoscubed.client;

import fr.frostbreker.twentysix.chaoscubed.block.PotentSulfurBlockEntity;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.MetaParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.BasicParticleType;
import java.util.Random;
import net.minecraft.util.math.vector.Vector3d;

/**
 * Invisible emitter of noxious gas puffs around the gas source (port of NoxiousGasCloudParticle 26.4.1).
 */
public class NoxiousGasCloudParticle extends MetaParticle {
    private static final int PARTICLE_TICKS = 2;

    protected NoxiousGasCloudParticle(ClientWorld level, double x, double y, double z) {
        super(level, x, y, z);
        this.lifetime = 20;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.age % PARTICLE_TICKS == 0) {
            BlockPos source = new BlockPos(this.x, this.y, this.z);
            Random random = this.level.getRandom();
            Vector3d direction = new Vector3d(random.nextFloat() - 0.5F, 0.0, random.nextFloat() - 0.5F).normalize();
            float distance = random.nextFloat() * 3.0F;
            Vector3d pos = Vector3d.atCenterOf(source).add(direction.scale(distance)).subtract(0.0, 0.25, 0.0);
            if (PotentSulfurBlockEntity.canBeReachedByNoxiousGas(this.level, source, pos)) {
                this.level.addAlwaysVisibleParticle(CCParticles.NOXIOUS_GAS.get(), pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
            }
        }
    }

    public static class Provider implements IParticleFactory<BasicParticleType> {
        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xa, double ya, double za) {
            return new NoxiousGasCloudParticle(level, x, y, z);
        }
    }
}
