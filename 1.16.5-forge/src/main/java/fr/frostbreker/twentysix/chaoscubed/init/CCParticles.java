package fr.frostbreker.twentysix.chaoscubed.init;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserBaseParticleOptions;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Particle types of Chaos Cubed (01 §9; flags read from ParticleTypes of 26.4.1).
 */
public final class CCParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.PARTICLE_TYPES, TwentySixMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, BasicParticleType> SULFUR_BUBBLES = PARTICLES.register("sulfur_bubbles", () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, BasicParticleType> SULFUR_CUBE_GOO = PARTICLES.register("sulfur_cube_goo", () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, BasicParticleType> NOXIOUS_GAS = PARTICLES.register("noxious_gas", () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, BasicParticleType> NOXIOUS_GAS_CLOUD = PARTICLES.register("noxious_gas_cloud", () -> new BasicParticleType(false));
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserParticleOptions>> GEYSER = PARTICLES.register("geyser", CCParticles::geyserType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserParticleOptions>> GEYSER_PLUME = PARTICLES.register("geyser_plume", CCParticles::geyserType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserBaseParticleOptions>> GEYSER_BASE = PARTICLES.register("geyser_base", CCParticles::geyserBaseType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserBaseParticleOptions>> GEYSER_POOF = PARTICLES.register("geyser_poof", CCParticles::geyserBaseType);

    private CCParticles() {
    }

    private static ParticleType<GeyserParticleOptions> geyserType() {
        return new ParticleType<>(true, GeyserParticleOptions.DESERIALIZER) {
            @Override
            public Codec<GeyserParticleOptions> codec() {
                return GeyserParticleOptions.codec(this);
            }
        };
    }

    private static ParticleType<GeyserBaseParticleOptions> geyserBaseType() {
        return new ParticleType<>(true, GeyserBaseParticleOptions.DESERIALIZER) {
            @Override
            public Codec<GeyserBaseParticleOptions> codec() {
                return GeyserBaseParticleOptions.codec(this);
            }
        };
    }

    public static void register(IEventBus modEventBus) {
        PARTICLES.register(modEventBus);
    }
}
