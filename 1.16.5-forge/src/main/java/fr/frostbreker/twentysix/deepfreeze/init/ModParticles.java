package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES, TwentySixMod.MOD_ID);

    /**
     * Created eagerly: the Freezing effect (mob_effect registry, registered before particle_type) keeps a reference to it.
     */
    public static final BasicParticleType FREEZING_TYPE = new BasicParticleType(false);
    public static final java.util.function.Supplier<BasicParticleType> FREEZING = PARTICLE_TYPES.register("freezing", () -> FREEZING_TYPE);

    private ModParticles() {
    }

    public static void register(IEventBus modEventBus) {
        PARTICLE_TYPES.register(modEventBus);
    }
}
