package fr.frostbreker.twentysix.tinytakeover;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.entity.EntityDataUtil;
import fr.frostbreker.twentysix.network.ModNetwork;
import fr.frostbreker.twentysix.tinytakeover.init.TTRegistries;
import fr.frostbreker.twentysix.tinytakeover.init.TTSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/** Golden dandelion: stops and restarts the growth of a baby. */
public final class AgeLock {
    public static final String KEY = "twentysix:age_locked";
    public static final int BABY_START_AGE = -24000;
    public static final int COOLDOWN_TICKS = 40;
    /** Server-side particle timers (not saved, as in vanilla). */
    private static final Map<Entity, Integer> PARTICLE_TIMERS = new WeakHashMap<>();

    private AgeLock() {
    }

    public static boolean enabled() {
        return TinyTakeoverModule.enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_GOLDEN_DANDELION, true);
    }

    public static boolean behaviourChanges() {
        return TinyTakeoverModule.enabled() && TwentySixConfig.get(TwentySixConfig.TT_ENABLE_MOB_BEHAVIOUR_CHANGES, true);
    }

    /** Both sides know it: the client gets the value when it starts to track the mob. */
    public static boolean isLocked(Entity entity) {
        return entity instanceof EntityAgeable && EntityDataUtil.getBoolean(entity, KEY);
    }

    /** 26.x canAgeUp() = false for undead horses: their babies never grow up. */
    public static boolean neverGrows(Entity entity) {
        return (entity instanceof EntitySkeletonHorse || entity instanceof EntityZombieHorse) && behaviourChanges();
    }

    public static boolean isBaby(Entity entity) {
        return entity instanceof EntityAgeable ageable && ageable.isChild();
    }

    public static boolean canUse(ItemStack stack, Entity target) {
        return C.is(stack, TTRegistries.GOLDEN_DANDELION_ITEM.get()) && isBaby(target) && !C.is(target, TTRegistries.CANNOT_BE_AGE_LOCKED);
    }

    public static boolean onCooldown(Entity target) {
        return PARTICLE_TIMERS.getOrDefault(target, 0) > 0;
    }

    /** Toggles the lock, restarts the baby age, consumes the item and plays the sound. */
    public static void toggle(EntityAgeable mob, EntityPlayer player, ItemStack stack) {
        boolean locked = !isLocked(mob);
        EntityDataUtil.setBoolean(mob, KEY, locked);
        ModNetwork.sendValue(mob, KEY, locked ? 1 : 0);
        mob.setGrowingAge(BABY_START_AGE);
        PARTICLE_TIMERS.put(mob, COOLDOWN_TICKS);
        C.consume(stack, player);
        if (locked) {
            mob.enablePersistence();
        }
        if (!mob.isSilent()) {
            mob.world.playSound(null, new BlockPos(mob), TTSounds.get(locked ? "item.golden_dandelion.use" : "item.golden_dandelion.unuse"),
                    SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** Before the update of the mob: a stopped age is set back, so that it never passes. */
    public static void tick(EntityLiving mob) {
        if (mob instanceof EntityAgeable ageable && ageable.getGrowingAge() < 0 && (isLocked(mob) || neverGrows(mob))) {
            ageable.setGrowingAge(BABY_START_AGE);
        }
        tickParticles(mob);
    }

    /** One particle every other tick while the timer runs. */
    private static void tickParticles(EntityLiving mob) {
        Integer timer = PARTICLE_TIMERS.get(mob);
        if (timer == null) {
            return;
        }
        if (timer % 2 == 0) {
            boolean locked = isLocked(mob);
            Random random = mob.getRNG();
            double y = mob.posY + mob.height * (2.0 * random.nextDouble() - 1.0) * 0.2 + mob.height + (locked ? 0.2 : 0.0);
            C.sendParticles(mob.world, locked ? TTRegistries.PAUSE_MOB_GROWTH : TTRegistries.RESET_MOB_GROWTH,
                    mob.posX + mob.width * (2.0 * random.nextDouble() - 1.0), y, mob.posZ + mob.width * (2.0 * random.nextDouble() - 1.0),
                    1, 0.0, 0.0, 0.0, 0.0);
        }
        if (timer <= 1) {
            PARTICLE_TIMERS.remove(mob);
        } else {
            PARTICLE_TIMERS.put(mob, timer - 1);
        }
    }
}
