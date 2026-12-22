package fr.frostbreker.twentysix.chaoscubed.init;

import com.mojang.serialization.MapCodec;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserBaseParticleOptions;
import fr.frostbreker.twentysix.chaoscubed.particle.GeyserParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Particle types of Chaos Cubed (01 §9; flags read from ParticleTypes of 26.4.1).
 */
public final class CCParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TwentySixMod.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SULFUR_BUBBLES = PARTICLES.register("sulfur_bubbles", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SULFUR_CUBE_GOO = PARTICLES.register("sulfur_cube_goo", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NOXIOUS_GAS = PARTICLES.register("noxious_gas", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NOXIOUS_GAS_CLOUD = PARTICLES.register("noxious_gas_cloud", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserParticleOptions>> GEYSER = PARTICLES.register("geyser", CCParticles::geyserType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserParticleOptions>> GEYSER_PLUME = PARTICLES.register("geyser_plume", CCParticles::geyserType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserBaseParticleOptions>> GEYSER_BASE = PARTICLES.register("geyser_base", CCParticles::geyserBaseType);
    public static final DeferredHolder<ParticleType<?>, ParticleType<GeyserBaseParticleOptions>> GEYSER_POOF = PARTICLES.register("geyser_poof", CCParticles::geyserBaseType);

    private CCParticles() {
    }

    private static ParticleType<GeyserParticleOptions> geyserType() {
        return new ParticleType<>(true) {
            @Override
            public MapCodec<GeyserParticleOptions> codec() {
                return GeyserParticleOptions.codec(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, GeyserParticleOptions> streamCodec() {
                return GeyserParticleOptions.streamCodec(this);
            }
        };
    }

    private static ParticleType<GeyserBaseParticleOptions> geyserBaseType() {
        return new ParticleType<>(true) {
            @Override
            public MapCodec<GeyserBaseParticleOptions> codec() {
                return GeyserBaseParticleOptions.codec(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, GeyserBaseParticleOptions> streamCodec() {
                return GeyserBaseParticleOptions.streamCodec(this);
            }
        };
    }

    public static void register(IEventBus modEventBus) {
        PARTICLES.register(modEventBus);
    }
}
