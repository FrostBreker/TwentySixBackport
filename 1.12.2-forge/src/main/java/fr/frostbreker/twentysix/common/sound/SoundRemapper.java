package fr.frostbreker.twentysix.common.sound;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

/**
 * Sounds of the baby mobs and sound variants. The game gives no place to change the sound of a mob on the server in this version,
 * so the client replaces it when it plays it.
 */
public final class SoundRemapper {
    public static final String VARIANT_KEY = "twentysix:sound_variant";
    private static final Set<String> PIG = J8.setOf("ambient", "hurt", "death");
    private static final Set<String> COW = J8.setOf("ambient", "hurt", "death", "step");
    private static final Set<String> CHICKEN = J8.setOf("ambient", "hurt", "death", "step");
    private static final Set<String> CAT = J8.setOf("ambient", "stray_ambient", "hiss", "hurt", "death", "eat", "beg_for_food", "purr", "purreow");
    private static final Set<String> WOLF = J8.setOf("ambient", "death", "growl", "hurt", "pant", "step", "whine");
    private static final Set<String> HORSE = J8.setOf("ambient", "angry", "breathe", "death", "eat", "hurt", "step", "land");
    private static final Set<String> HORSE_ALL = J8.setOf("step", "land");

    private SoundRemapper() {
    }

    /** The sound variants of the mob; null when it has none. */
    public static @Nullable List<String> variants(Entity entity) {
        if (entity instanceof EntityPig) {
            return J8.listOf("classic", "mini", "big");
        } else if (entity.getClass() == EntityCow.class) {
            return J8.listOf("classic", "moody");
        } else if (entity instanceof EntityChicken) {
            return J8.listOf("classic", "picky");
        } else if (entity instanceof EntityOcelot) {
            return J8.listOf("classic", "royal");
        }
        return null;
    }

    public static boolean concerns(Entity entity) {
        return variants(entity) != null || entity instanceof EntityWolf || entity instanceof AbstractHorse && !(entity instanceof EntityLlama);
    }

    /** The sound that replaces the vanilla one for this mob; null to keep it. */
    public static @Nullable SoundEvent remap(EntityLivingBase entity, ResourceLocation id) {
        if (!TinyTakeoverModule.enabled() || !id.getNamespace().equals("minecraft") || !concerns(entity)) {
            return null;
        }
        String path = id.getPath();
        boolean baby = entity.isChild() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_SOUNDS, true);
        boolean variants = TwentySixConfig.get(TwentySixConfig.TT_ENABLE_SOUND_VARIANTS, true);
        String variant = variants ? EntityDataUtil.getString(entity, VARIANT_KEY, "classic") : "classic";
        String s = path.substring(path.lastIndexOf('.') + 1);
        String name = null;
        if (entity instanceof EntityPig && path.startsWith("entity.pig.")) {
            if (baby && (PIG.contains(s) || s.equals("step") || s.equals("eat"))) {
                name = "entity.baby_pig." + s;
            } else if (!baby && !variant.equals("classic") && (PIG.contains(s) || s.equals("eat"))) {
                name = "entity.pig_" + variant + "." + s;
            }
        } else if (entity instanceof EntityCow && path.startsWith("entity.cow.")) {
            if (variant.equals("moody") && COW.contains(s)) {
                name = "entity.cow_moody." + s;
            }
        } else if (entity instanceof EntityChicken && path.startsWith("entity.chicken.")) {
            if (CHICKEN.contains(s)) {
                name = baby ? "entity.baby_chicken." + s : variant.equals("picky") ? "entity.chicken_picky." + s : null;
            }
        } else if (entity instanceof EntityOcelot && path.startsWith("entity.cat.")) {
            if (CAT.contains(s)) {
                name = baby ? "entity.baby_cat." + s : variant.equals("royal") ? "entity.cat_royal." + s : null;
            }
        } else if (entity instanceof EntityWolf && path.startsWith("entity.wolf.")) {
            if (baby && WOLF.contains(s)) {
                name = "entity.baby_wolf." + s;
            }
        } else if (entity instanceof AbstractHorse && baby && path.startsWith("entity.horse.")) {
            if (entity instanceof EntityHorse ? HORSE.contains(s) : HORSE_ALL.contains(s)) {
                name = "entity.baby_horse." + s;
            }
        }
        return name == null ? null : TTSounds.get(name);
    }

    /** The "eat" sound of the pig's set. */
    public static SoundEvent pigEatSound(EntityLivingBase pig) {
        boolean baby = pig.isChild() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_SOUNDS, true);
        String variant = TwentySixConfig.get(TwentySixConfig.TT_ENABLE_SOUND_VARIANTS, true)
                ? EntityDataUtil.getString(pig, VARIANT_KEY, "classic") : "classic";
        return TTSounds.get(baby ? "entity.baby_pig.eat" : variant.equals("classic") ? "entity.pig.eat" : "entity.pig_" + variant + ".eat");
    }
}
