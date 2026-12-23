package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundCategory;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.horse.SkeletonHorseEntity;
import net.minecraft.entity.passive.horse.ZombieHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Golden dandelion age lock (02 §2), after 26.4.1 AgeableEntity.canUseGoldenDandelion / setAgeLocked /
 * makeAgeLockedParticle. The flag is the persistent data "twentysix:age_locked" (26.x: NBT AgeLocked).
 */
public final class AgeLock {
    public static final String KEY = "twentysix:age_locked";
    public static final int BABY_START_AGE = -24000;
    public static final int COOLDOWN_TICKS = 40;
    /** Server-side particle timers (not saved, as in vanilla). */
    private static final Map<Entity, Integer> PARTICLE_TIMERS = new WeakHashMap<>();

    private AgeLock() {
    }

    /** Implemented by the AgeableEntity mixin: cached lock flag. */
    public interface Holder {
        boolean twentysix$isAgeLocked();

        void twentysix$setAgeLocked(boolean locked);
    }

    public static boolean enabled() {
        return TinyTakeoverModule.enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, true);
    }

    public static boolean behaviourChanges() {
        return TinyTakeoverModule.enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_MOB_BEHAVIOUR_CHANGES, true);
    }

    public static boolean isLocked(Entity entity) {
        return entity instanceof Holder holder && holder.twentysix$isAgeLocked();
    }

    /** 26.x canAgeUp() = false for undead horses: their babies never grow up. */
    public static boolean neverGrows(Entity entity) {
        return (entity instanceof SkeletonHorseEntity || entity instanceof ZombieHorseEntity) && behaviourChanges();
    }

    /** Reads the persistent flag (used by the mixins to fill their cache). */
    public static boolean readFlag(Entity entity) {
        return EntityDataUtil.getBoolean(entity, KEY);
    }

    public static boolean isBaby(Entity entity) {
        return entity instanceof AgeableEntity ageable && ageable.isBaby();
    }

    /** Rules 1, 2 and 4 of 02 §2.1 (the client cannot see the cooldown). */
    public static boolean canUse(ItemStack stack, Entity target) {
        return Compat.is(stack, TTRegistries.GOLDEN_DANDELION_ITEM.get()) && isBaby(target) && target instanceof Holder
                && !target.getType().is(TTRegistries.CANNOT_BE_AGE_LOCKED);
    }

    public static boolean onCooldown(Entity target) {
        return PARTICLE_TIMERS.getOrDefault(target, 0) > 0;
    }

    /** 02 §2.2: toggles the lock, restarts the baby age, consumes the item and plays the sound. */
    public static void toggle(MobEntity mob, PlayerEntity player, ItemStack stack) {
        Holder holder = (Holder) mob;
        boolean locked = !holder.twentysix$isAgeLocked();
        holder.twentysix$setAgeLocked(locked);
        EntityDataUtil.setBoolean(mob, KEY, locked);
        if (mob instanceof AgeableEntity ageable) {
            ageable.setAge(BABY_START_AGE);
        }
        PARTICLE_TIMERS.put(mob, COOLDOWN_TICKS);
        fr.frostbreker.twentysix.common.compat.Compat.consume(stack, player);
        if (locked) {
            mob.setPersistenceRequired();
        }
        if (!mob.isSilent()) {
            mob.level.playSound(null, mob.blockPosition(),
                    TTSounds.get(locked ? "item.golden_dandelion.use" : "item.golden_dandelion.unuse"), SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** 02 §2.3: one particle every other tick while the timer runs. */
    public static void tickParticles(MobEntity mob) {
        Integer timer = PARTICLE_TIMERS.get(mob);
        if (timer == null || !(mob.level instanceof ServerWorld level)) {
            return;
        }
        if (timer % 2 == 0) {
            boolean locked = isLocked(mob);
            double y = mob.getY() + mob.getBbHeight() * (2.0 * mob.getRandom().nextDouble() - 1.0) * 0.2 + mob.getBbHeight()
                    + (locked ? 0.2 : 0.0);
            level.sendParticles(locked ? TTRegistries.PAUSE_MOB_GROWTH.get() : TTRegistries.RESET_MOB_GROWTH.get(),
                    mob.getRandomX(1.0), y, mob.getRandomZ(1.0), 1, 0.0, 0.0, 0.0, 0.0);
        }
        if (timer <= 1) {
            PARTICLE_TIMERS.remove(mob);
        } else {
            PARTICLE_TIMERS.put(mob, timer - 1);
        }
    }
}
