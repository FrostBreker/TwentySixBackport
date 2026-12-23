package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Golden dandelion age lock (02 §2), after 26.4.1 AgeableMob.canUseGoldenDandelion / setAgeLocked /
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

    /** Implemented by the AgeableMob and Tadpole mixins: cached lock flag. */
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
        return (entity instanceof SkeletonHorse || entity instanceof ZombieHorse) && behaviourChanges();
    }

    /** Reads the persistent flag (used by the mixins to fill their cache). */
    public static boolean readFlag(Entity entity) {
        return EntityDataUtil.getBoolean(entity, KEY);
    }

    public static boolean isBaby(Entity entity) {
        return entity instanceof Tadpole || entity instanceof AgeableMob ageable && ageable.isBaby();
    }

    /** Rules 1, 2 and 4 of 02 §2.1 (the client cannot see the cooldown). */
    public static boolean canUse(ItemStack stack, Entity target) {
        return stack.is(TTRegistries.GOLDEN_DANDELION_ITEM.get()) && isBaby(target) && target instanceof Holder
                && !target.getType().is(TTRegistries.CANNOT_BE_AGE_LOCKED);
    }

    public static boolean onCooldown(Entity target) {
        return PARTICLE_TIMERS.getOrDefault(target, 0) > 0;
    }

    /** 02 §2.2: toggles the lock, restarts the baby age, consumes the item and plays the sound. */
    public static void toggle(Mob mob, Player player, ItemStack stack) {
        Holder holder = (Holder) mob;
        boolean locked = !holder.twentysix$isAgeLocked();
        holder.twentysix$setAgeLocked(locked);
        EntityDataUtil.setBoolean(mob, KEY, locked);
        if (mob instanceof AgeableMob ageable) {
            ageable.setAge(BABY_START_AGE);
        } else if (mob instanceof Tadpole tadpole) {
            ((fr.frostbreker.twentysix.mixin.TadpoleAccessor) tadpole).twentysix$setAgeField(0);
        }
        PARTICLE_TIMERS.put(mob, COOLDOWN_TICKS);
        fr.frostbreker.twentysix.common.compat.Compat.consume(stack, player);
        if (locked) {
            mob.setPersistenceRequired();
        }
        if (!mob.isSilent()) {
            mob.level.playSound(null, mob.blockPosition(),
                    TTSounds.get(locked ? "item.golden_dandelion.use" : "item.golden_dandelion.unuse"), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** 02 §2.3: one particle every other tick while the timer runs. */
    public static void tickParticles(Mob mob) {
        Integer timer = PARTICLE_TIMERS.get(mob);
        if (timer == null || !(mob.level instanceof ServerLevel level)) {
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
