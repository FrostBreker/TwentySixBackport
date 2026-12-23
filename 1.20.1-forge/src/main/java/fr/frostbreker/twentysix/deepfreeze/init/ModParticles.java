package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, TwentySixMod.MOD_ID);

    /**
     * Created eagerly: the Freezing effect (mob_effect registry, registered before particle_type) keeps a reference to it.
     */
    public static final SimpleParticleType FREEZING_TYPE = new SimpleParticleType(false);
    public static final java.util.function.Supplier<SimpleParticleType> FREEZING = PARTICLE_TYPES.register("freezing", () -> FREEZING_TYPE);

    private ModParticles() {
    }

    public static void register(IEventBus modEventBus) {
        PARTICLE_TYPES.register(modEventBus);
    }
}
