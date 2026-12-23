package fr.frostbreker.twentysix.common.compat;

import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;
import java.util.Set;

/** Damage type data of 26.x (tags and sulfur_cube_hot), written against the message ids of the versions without damage types. */
public final class Damage {
    /** 26.x damage type tag sulfur_cube_with_block_immune_to, explosions aside. */
    private static final Set<String> SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO = J8.setOf("arrow", "cactus", "dryout", "fall", "anvil", "fallingBlock",
            "fallingStalactite", "freeze", "hotFloor", "mob", "player", "stalagmite", "sting", "sulfurCubeHot", "sweetBerryBush", "thrown",
            "trident");

    private Damage() {
    }

    public static boolean isSulfurCubeWithBlockImmuneTo(DamageSource source) {
        return source.isExplosion() || SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO.contains(source.getMsgId());
    }

    public static DamageSource sulfurCubeHot(@Nullable Entity source) {
        return source == null ? new DamageSource("sulfurCubeHot") : new EntityDamageSource("sulfurCubeHot", source);
    }
}
