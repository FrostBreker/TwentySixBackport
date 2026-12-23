package fr.frostbreker.twentysix.common.compat;

import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;

import java.util.Set;
import javax.annotation.Nullable;

/** Damage type tags of the later versions, by the name of the damage source. */
public final class Damage {
    private static final Set<String> SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO = J8.setOf("arrow", "cactus", "fall", "anvil", "fallingBlock",
            "fallingStalactite", "freeze", "hotFloor", "mob", "player", "sulfurCubeHot", "thrown");

    private Damage() {
    }

    public static boolean isSulfurCubeWithBlockImmuneTo(DamageSource source) {
        return source.isExplosion() || SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO.contains(source.getDamageType());
    }

    public static DamageSource sulfurCubeHot(@Nullable Entity source) {
        return source == null ? new DamageSource("sulfurCubeHot") : new EntityDamageSource("sulfurCubeHot", source);
    }
}
