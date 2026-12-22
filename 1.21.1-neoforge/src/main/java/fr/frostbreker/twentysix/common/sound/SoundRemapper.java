package fr.frostbreker.twentysix.common.sound;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;

import java.util.Set;

/**
 * Tiny Takeover sound table (03 §1.2): replaces a vanilla sound played by an entity with the sound of its sound
 * variant or of its baby set. Only pigs, cows, chickens, cats, wolves and horses are looked at.
 */
public final class SoundRemapper {
    public static final String VARIANT_KEY = "twentysix:sound_variant";
    private static final Set<String> PIG = Set.of("ambient", "hurt", "death");
    private static final Set<String> COW = Set.of("ambient", "hurt", "death", "step");
    private static final Set<String> CHICKEN = Set.of("ambient", "hurt", "death", "step");
    private static final Set<String> CAT = Set.of("ambient", "stray_ambient", "hiss", "hurt", "death", "eat", "beg_for_food",
            "purr", "purreow");
    private static final Set<String> WOLF = Set.of("ambient", "death", "growl", "hurt", "pant", "step", "whine");
    private static final Set<String> HORSE = Set.of("ambient", "angry", "breathe", "death", "eat", "hurt", "step", "land");
    private static final Set<String> HORSE_ALL = Set.of("step", "land");

    private SoundRemapper() {
    }

    public static SoundEvent remap(Entity entity, SoundEvent sound) {
        if (sound == null || !TinyTakeoverModule.enabled()) {
            return sound;
        }
        EntityType<?> type = entity.getType();
        boolean pig = type == EntityType.PIG;
        boolean cow = type == EntityType.COW;
        boolean chicken = type == EntityType.CHICKEN;
        boolean cat = type == EntityType.CAT;
        boolean wolf = type == EntityType.WOLF;
        boolean horse = entity instanceof AbstractHorse && !(entity instanceof Llama);
        if (!(pig || cow || chicken || cat || wolf || horse)) {
            return sound;
        }
        ResourceLocation id = BuiltInRegistries.SOUND_EVENT.getKey(sound);
        if (id == null || !id.getNamespace().equals("minecraft")) {
            return sound;
        }
        String path = id.getPath();
        boolean baby = entity instanceof LivingEntity living && living.isBaby()
                && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_SOUNDS, true);
        boolean variants = TwentySixConfig.get(TwentySixConfig.TT_ENABLE_SOUND_VARIANTS, true);
        String variant = variants ? EntityDataUtil.getString(entity, VARIANT_KEY, "classic") : "classic";
        String name = null;
        if (pig && path.startsWith("entity.pig.")) {
            String s = path.substring("entity.pig.".length());
            if (baby && (PIG.contains(s) || s.equals("step") || s.equals("eat"))) {
                name = "entity.baby_pig." + s;
            } else if (!baby && !variant.equals("classic") && (PIG.contains(s) || s.equals("eat"))) {
                name = "entity.pig_" + variant + "." + s;
            }
        } else if (cow && path.startsWith("entity.cow.")) {
            String s = path.substring("entity.cow.".length());
            if (variant.equals("moody") && COW.contains(s)) {
                name = "entity.cow_moody." + s;
            }
        } else if (chicken && path.startsWith("entity.chicken.")) {
            String s = path.substring("entity.chicken.".length());
            if (CHICKEN.contains(s)) {
                name = baby ? "entity.baby_chicken." + s : variant.equals("picky") ? "entity.chicken_picky." + s : null;
            }
        } else if (cat && path.startsWith("entity.cat.")) {
            String s = path.substring("entity.cat.".length());
            if (CAT.contains(s)) {
                name = baby ? "entity.baby_cat." + s : variant.equals("royal") ? "entity.cat_royal." + s : null;
            }
        } else if (wolf && path.startsWith("entity.wolf.")) {
            String s = path.substring("entity.wolf.".length());
            if (baby && WOLF.contains(s)) {
                name = "entity.baby_wolf." + s;
            }
        } else if (horse && baby && path.startsWith("entity.horse.")) {
            String s = path.substring("entity.horse.".length());
            if (type == EntityType.HORSE ? HORSE.contains(s) : HORSE_ALL.contains(s)) {
                name = "entity.baby_horse." + s;
            }
        }
        if (name == null) {
            return sound;
        }
        SoundEvent replaced = TTSounds.get(name);
        return replaced == null ? sound : replaced;
    }

    /** 03 §3: the "eat" sound of the pig's set (26.x Pig.playEatingSound). */
    public static SoundEvent pigEatSound(LivingEntity pig) {
        boolean baby = pig.isBaby() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_SOUNDS, true);
        String variant = TwentySixConfig.get(TwentySixConfig.TT_ENABLE_SOUND_VARIANTS, true)
                ? EntityDataUtil.getString(pig, VARIANT_KEY, "classic") : "classic";
        String name = baby ? "entity.baby_pig.eat" : variant.equals("classic") ? "entity.pig.eat" : "entity.pig_" + variant + ".eat";
        return TTSounds.get(name);
    }
}
