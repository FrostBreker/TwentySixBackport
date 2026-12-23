package fr.frostbreker.twentysix.chaoscubed.entity;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.compat.Tag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;

/**
 * Sulfur cube archetypes (SulfurCubeArchetypes.bootstrap of 26.4.1, 03 §4.2), hard-coded: 1.21.1 has no
 * bounciness, friction_modifier and air_drag_modifier attributes, so the cube keeps these values itself.
 *
 * @param speed        26.x adds -speed to knockback_resistance and explosion_knockback_resistance
 * @param bounce       added to bounciness
 * @param friction     friction_modifier multiplier
 * @param drag         air_drag_modifier multiplier
 * @param fuse         explosion fuse in ticks (0: does not explode)
 * @param contactDamage damage of the sulfur_cube_hot contact (0: none)
 */
@Desugar
public record SulfurCubeArchetype(String name, Tag<Item> items, float speed, float bounce, float friction, float drag,
                                  boolean buoyant, int explosionPower, int fuse, float contactDamage,
                                  float horizontalPower, float verticalPower, String soundSet,
                                  float pushSoundThreshold, float pushSoundCooldown, boolean frostWalker) {
    public static final float DEFAULT_HORIZONTAL_POWER = 0.33F;
    public static final float DEFAULT_VERTICAL_POWER = 0.06F;
    public static final String DEFAULT_SOUND_SET = "regular";
    public static final float DEFAULT_PUSH_THRESHOLD = 0.2F;
    public static final float DEFAULT_PUSH_COOLDOWN = 0.5F;

    public static final List<SulfurCubeArchetype> ALL = J8.listOf(
            of("regular", 1.0F, 0.5F, 0.3F, 0.1F, true, 0, 0, 0.4125F, 0.09F, "regular", 0.2F, 0.5F, false),
            of("bouncy", 2.0F, 0.9F, 0.3F, 0.01F, true, 0, 0, 0.4125F, 0.105F, "bouncy", 0.3F, 0.7F, false),
            of("slow_bouncy", -0.4F, 0.6F, 0.3F, 0.05F, false, 0, 0, 0.4125F, 0.24F, "slow_bouncy", 0.05F, 0.5F, false),
            of("slow_flat", -0.5F, 0.4F, 0.4F, 0.1F, false, 0, 0, 0.4125F, 0.105F, "slow_flat", 0.03F, 0.9F, false),
            of("fast_flat", 1.0F, 0.5F, 0.2F, 0.01F, false, 0, 0, 0.9125F, 0.09F, "fast_flat", 0.03F, 0.9F, false),
            of("light", 1.0F, 1.0F, 0.3F, 1.8F, true, 0, 0, 0.4125F, 0.18F, "light", 0.2F, 0.7F, false),
            of("fast_sliding", -0.5F, 0.1F, 0.05F, 0.01F, false, 0, 0, 0.6625F, 0.09F, "fast_sliding", 0.05F, 1.0F, false),
            of("slow_sliding", -0.8F, 0.1F, 0.05F, 0.01F, false, 0, 0, 0.4125F, 0.09F, "slow_sliding", 0.02F, 1.0F, false),
            of("sticky", 2.0F, 0.0F, 2.0F, 0.01F, false, 0, 0, 0.4125F, 0.09F, "sticky", 0.05F, 0.5F, false),
            of("high_resistance", -0.7F, 0.2F, 1.0F, 0.01F, false, 0, 0, 0.4125F, 0.09F, "high_resistance", 0.03F, 0.7F, false),
            new SulfurCubeArchetype("explosive", CCTags.item("sulfur_cube_archetype/explosive"), 1.0F, 0.5F, 0.3F, 0.3F, true,
                    3, 120, 0.0F, 0.4125F, 0.09F, "explosive", 0.1F, 0.7F, false),
            new SulfurCubeArchetype("hot", CCTags.item("sulfur_cube_archetype/hot"), 1.0F, 0.5F, 0.3F, 0.1F, true,
                    0, 0, 1.0F, 0.4125F, 0.09F, "hot", 0.2F, 0.7F, false),
            // 26.4: blue ice freezes water under the cube like Frost Walker 1; sounds of fast_sliding.
            of("cold", -0.5F, 0.1F, 0.05F, 0.01F, false, 0, 0, 0.6625F, 0.09F, "fast_sliding", 0.05F, 1.0F, true)
    );

    private static SulfurCubeArchetype of(String name, float speed, float bounce, float friction, float drag, boolean buoyant,
                                          int power, int fuse, float h, float v, String sounds, float threshold, float cooldown,
                                          boolean frostWalker) {
        return new SulfurCubeArchetype(name, CCTags.item("sulfur_cube_archetype/" + name), speed, bounce, friction, drag, buoyant,
                power, fuse, 0.0F, h, v, sounds, threshold, cooldown, frostWalker);
    }

    /** The archetype of a swallowed item (26.x applies every matching archetype; the vanilla tags do not overlap). */
    public static @Nullable SulfurCubeArchetype of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (SulfurCubeArchetype archetype : ALL) {
            if (C.is(stack, archetype.items())) {
                return archetype;
            }
        }
        return null;
    }

    /** Whether the item primes the cube. */
    public static boolean explodes(ItemStack stack) {
        SulfurCubeArchetype archetype = of(stack);
        return archetype != null && archetype.explodes();
    }

    public boolean explodes() {
        return this.fuse > 0;
    }

    public static Supplier<SoundEvent> hitSound(String soundSet) {
        return () -> CCSounds.ARCHETYPE_SOUNDS.get(soundSet + ".hit").get();
    }

    public static Supplier<SoundEvent> pushSound(String soundSet) {
        return () -> CCSounds.ARCHETYPE_SOUNDS.get(soundSet + ".push").get();
    }
}
