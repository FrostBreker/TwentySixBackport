package fr.frostbreker.twentysix.chaoscubed.init;

import fr.frostbreker.twentysix.common.compat.ParticleType;

/** Particles of Chaos Cubed. */
public final class CCParticles {
    public static final ParticleType SULFUR_BUBBLES = ParticleType.create("sulfur_bubbles");
    public static final ParticleType SULFUR_CUBE_GOO = ParticleType.create("sulfur_cube_goo");
    public static final ParticleType NOXIOUS_GAS = ParticleType.create("noxious_gas");
    public static final ParticleType NOXIOUS_GAS_CLOUD = ParticleType.create("noxious_gas_cloud");
    public static final ParticleType GEYSER = ParticleType.create("geyser");
    public static final ParticleType GEYSER_PLUME = ParticleType.create("geyser_plume");
    public static final ParticleType GEYSER_BASE = ParticleType.create("geyser_base");
    public static final ParticleType GEYSER_POOF = ParticleType.create("geyser_poof");

    private CCParticles() {
    }

    public static void register() {
    }
}
