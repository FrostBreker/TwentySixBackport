package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.mixin.SkeletonAccessor;
import fr.frostbreker.twentysix.mixin.ZombieInvoker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * 26.4 ConversionTracker for the freezing conversions (04 §2–3), without fields in vanilla classes:
 * the counters live in the entity persistent data under the 26.4 names, prefixed.
 * <ul>
 *   <li>zombie to frostbite, husk and drowned to zombie: 140 ticks in powder snow without leather, then 300 ticks of shaking;
 *   leaving the snow cancels the conversion;</li>
 *   <li>skeleton: leather armor stops its vanilla conversion to stray.</li>
 * </ul>
 */
public final class FreezeConversions {
    private static final String AFFLICTION_TAG = "twentysix:FreezingTime";
    private static final String CONVERSION_TAG = "twentysix:FrostbiteConversionTime";
    private static final int TOTAL_AFFLICTION_TIME = 140;
    private static final int TOTAL_CONVERSION_TIME = 300;
    private static final int NOT_CONVERTING = -1;

    private FreezeConversions() {
    }

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level instanceof ServerLevel level) || !mob.isAlive() || mob.isNoAi()) {
            return;
        }
        Class<?> type = mob.getClass();
        if (type == Skeleton.class) {
            if (TwentySixConfig.get(TwentySixConfig.DF_LEATHER_BLOCKS_SKELETON_CONVERSION, true)
                    && mob.isInPowderSnow && isWearingFreezeImmuneWearables(mob)) {
                ((SkeletonAccessor) mob).twentysix$setInPowderSnowTime(-1);
                ((Skeleton) mob).setFreezeConverting(false);
            }
            return;
        }
        EntityType<? extends Zombie> target;
        SoundEvent sound;
        if (type == Zombie.class) {
            if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ZOMBIE_FREEZE_CONVERSION, true)
                    || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_FROSTBITE, true)) {
                return;
            }
            target = ModEntities.FROSTBITE.get();
            sound = ModSounds.ENTITY_ZOMBIE_CONVERTED_TO_FROSTBITE.get();
        } else if (type == Husk.class || type == Drowned.class) {
            if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_HUSK_DROWNED_FREEZE_CONVERSION, true)) {
                return;
            }
            target = EntityType.ZOMBIE;
            sound = type == Husk.class ? SoundEvents.HUSK_CONVERTED_TO_ZOMBIE : ModSounds.ENTITY_DROWNED_CONVERTED_TO_ZOMBIE.get();
        } else {
            return;
        }
        tickZombie((Zombie) mob, level, target, sound);
    }

    private static void tickZombie(Zombie zombie, ServerLevel level, EntityType<? extends Zombie> target, SoundEvent sound) {
        CompoundTag data = zombie.getPersistentData();
        boolean afflicted = zombie.isInPowderSnow && !isWearingFreezeImmuneWearables(zombie);
        int conversion = data.contains(CONVERSION_TAG) ? data.getInt(CONVERSION_TAG) : NOT_CONVERTING;
        if (!afflicted) {
            if (data.contains(AFFLICTION_TAG) || data.contains(CONVERSION_TAG)) {
                // 26.4 resets to -1 (not 0): the next time takes 141 ticks.
                data.putInt(AFFLICTION_TAG, -1);
                data.remove(CONVERSION_TAG);
            }
            return;
        }
        if (conversion != NOT_CONVERTING) {
            conversion--;
            if (conversion < 0) {
                convert(zombie, level, target, sound);
                return;
            }
            data.putInt(CONVERSION_TAG, conversion);
            shake(zombie);
        } else {
            int affliction = data.contains(AFFLICTION_TAG) ? data.getInt(AFFLICTION_TAG) : 0;
            affliction++;
            data.putInt(AFFLICTION_TAG, affliction);
            if (affliction >= TOTAL_AFFLICTION_TIME) {
                data.putInt(CONVERSION_TAG, TOTAL_CONVERSION_TIME);
                shake(zombie);
            }
        }
    }

    /**
     * 26.4 synchronizes a "converting" flag to make the mob shake. 1.21.1 shakes a fully frozen mob: keep it frozen.
     * The tick event runs before aiStep, which removes 2 (undead cannot freeze, so they never take freeze damage).
     */
    private static void shake(Zombie zombie) {
        zombie.setTicksFrozen(zombie.getTicksRequiredToFreeze() + 2);
    }

    private static void convert(Zombie zombie, ServerLevel level, EntityType<? extends Zombie> target, SoundEvent sound) {
        if (!ForgeEventFactory.canLivingConvert(zombie, target, timer -> zombie.getPersistentData().putInt(CONVERSION_TAG, timer))) {
            return;
        }
        Zombie converted = zombie.convertTo(target, true);
        if (converted == null) {
            return;
        }
        converted.getPersistentData().remove(AFFLICTION_TAG);
        converted.getPersistentData().remove(CONVERSION_TAG);
        converted.setTicksFrozen(0);
        ((ZombieInvoker) converted).twentysix$handleAttributes(
                level.getCurrentDifficultyAt(converted.blockPosition()).getSpecialMultiplier());
        ForgeEventFactory.onLivingConvert(zombie, converted);
        if (!converted.isSilent()) {
            level.playSound(null, converted.blockPosition(), sound, SoundSource.HOSTILE, 2.0F,
                    (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.0F);
        }
    }

    private static boolean isWearingFreezeImmuneWearables(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR && entity.getItemBySlot(slot).is(ItemTags.FREEZE_IMMUNE_WEARABLES)) {
                return true;
            }
        }
        return false;
    }
}
