package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.mixin.ZombieInvoker;
import fr.frostbreker.twentysix.common.compat.Frost;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.tags.ItemTags;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.entity.monster.HuskEntity;
import net.minecraft.entity.monster.SkeletonEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * 26.4 ConversionTracker for the freezing conversions (04 §2–3), without fields in vanilla classes:
 * the counters live in the entity persistent data under the 26.4 names, prefixed.
 * <ul>
 *   <li>zombie to frostbite, husk and drowned to zombie: 140 ticks in powder snow without leather, then 300 ticks of shaking;
 *   leaving the snow cancels the conversion;</li>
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
        if (!(event.getEntity() instanceof MobEntity mob) || !(mob.level instanceof ServerWorld level) || !mob.isAlive() || mob.isNoAi()) {
            return;
        }
        Class<?> type = mob.getClass();
        EntityType<? extends ZombieEntity> target;
        SoundEvent sound;
        if (type == ZombieEntity.class) {
            if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ZOMBIE_FREEZE_CONVERSION, true)
                    || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_FROSTBITE, true)) {
                return;
            }
            target = ModEntities.FROSTBITE.get();
            sound = ModSounds.ENTITY_ZOMBIE_CONVERTED_TO_FROSTBITE.get();
        } else if (type == HuskEntity.class || type == DrownedEntity.class) {
            if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_HUSK_DROWNED_FREEZE_CONVERSION, true)) {
                return;
            }
            target = EntityType.ZOMBIE;
            sound = type == HuskEntity.class ? SoundEvents.HUSK_CONVERTED_TO_ZOMBIE : ModSounds.ENTITY_DROWNED_CONVERTED_TO_ZOMBIE.get();
        } else {
            return;
        }
        tickZombie((ZombieEntity) mob, level, target, sound);
    }

    private static void tickZombie(ZombieEntity zombie, ServerWorld level, EntityType<? extends ZombieEntity> target, SoundEvent sound) {
        CompoundNBT data = zombie.getPersistentData();
        boolean afflicted = Frost.isInPowderSnow(zombie) && !Frost.isWearingLeather(zombie);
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
     * 26.4 synchronizes a "converting" flag to make the mob shake. Here a fully frozen mob shakes: keep it frozen.
     */
    private static void shake(ZombieEntity zombie) {
        Frost.setTicks(zombie, Frost.TICKS_REQUIRED + 2);
    }

    private static void convert(ZombieEntity zombie, ServerWorld level, EntityType<? extends ZombieEntity> target, SoundEvent sound) {
        if (!ForgeEventFactory.canLivingConvert(zombie, target, timer -> zombie.getPersistentData().putInt(CONVERSION_TAG, timer))) {
            return;
        }
        ZombieEntity converted = zombie.convertTo(target, true);
        if (converted == null) {
            return;
        }
        converted.getPersistentData().remove(AFFLICTION_TAG);
        converted.getPersistentData().remove(CONVERSION_TAG);
        Frost.setTicks(converted, 0);
        ((ZombieInvoker) converted).twentysix$handleAttributes(
                level.getCurrentDifficultyAt(converted.blockPosition()).getSpecialMultiplier());
        ForgeEventFactory.onLivingConvert(zombie, converted);
        if (!converted.isSilent()) {
            level.playSound(null, converted.blockPosition(), sound, SoundCategory.HOSTILE, 2.0F,
                    (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F + 1.0F);
        }
    }
}
