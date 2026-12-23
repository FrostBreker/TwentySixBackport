package fr.frostbreker.twentysix.wildernessbound.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Falling poplar leaf particles (01 §7).
 */
public final class WBParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES, TwentySixMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, BasicParticleType> RED_POPLAR_LEAVES = PARTICLES.register("red_poplar_leaves",
            () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, BasicParticleType> ORANGE_POPLAR_LEAVES = PARTICLES.register("orange_poplar_leaves",
            () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, BasicParticleType> YELLOW_POPLAR_LEAVES = PARTICLES.register("yellow_poplar_leaves",
            () -> new BasicParticleType(false));

    private WBParticles() {
    }

    public static void register(IEventBus modEventBus) {
        PARTICLES.register(modEventBus);
    }
}
