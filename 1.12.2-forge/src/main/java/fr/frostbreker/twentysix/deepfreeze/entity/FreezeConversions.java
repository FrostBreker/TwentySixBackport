package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.Frost;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.function.Function;

/** Zombies become frostbites and husks become zombies in powder snow (when a mod has it). */
public final class FreezeConversions {
    private static final String AFFLICTION_TAG = "twentysix:FreezingTime";
    private static final String CONVERSION_TAG = "twentysix:FrostbiteConversionTime";
    private static final int TOTAL_AFFLICTION_TIME = 140;
    private static final int TOTAL_CONVERSION_TIME = 300;

    private FreezeConversions() {
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntityLiving() instanceof EntityZombie zombie) || zombie.world.isRemote || !zombie.isEntityAlive() || zombie.isAIDisabled()) {
            return;
        }
        Class<?> type = zombie.getClass();
        if (type == EntityZombie.class && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ZOMBIE_FREEZE_CONVERSION, true)
                && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_FROSTBITE, true)) {
            tick(zombie, Frostbite::new, ModSounds.ENTITY_ZOMBIE_CONVERTED_TO_FROSTBITE.get());
        } else if (type == EntityHusk.class && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_HUSK_DROWNED_FREEZE_CONVERSION, true)) {
            tick(zombie, EntityZombie::new, ModSounds.ENTITY_DROWNED_CONVERTED_TO_ZOMBIE.get());
        }
    }

    private static void tick(EntityZombie zombie, Function<World, EntityZombie> target, SoundEvent sound) {
        NBTTagCompound data = zombie.getEntityData();
        if (!Frost.isInPowderSnow(zombie) || Frost.isWearingLeather(zombie)) {
            if (data.hasKey(AFFLICTION_TAG) || data.hasKey(CONVERSION_TAG)) {
                // 26.4 resets to -1 (not 0): the next time takes 141 ticks.
                data.setInteger(AFFLICTION_TAG, -1);
                data.removeTag(CONVERSION_TAG);
            }
            return;
        }
        if (data.hasKey(CONVERSION_TAG)) {
            int conversion = data.getInteger(CONVERSION_TAG) - 1;
            if (conversion < 0) {
                convert(zombie, target.apply(zombie.world), sound);
                return;
            }
            data.setInteger(CONVERSION_TAG, conversion);
            shake(zombie);
        } else {
            int affliction = data.getInteger(AFFLICTION_TAG) + 1;
            data.setInteger(AFFLICTION_TAG, affliction);
            if (affliction >= TOTAL_AFFLICTION_TIME) {
                data.setInteger(CONVERSION_TAG, TOTAL_CONVERSION_TIME);
                shake(zombie);
            }
        }
    }

    /** 26.4 synchronizes a "converting" flag to make the mob shake. Here a fully frozen mob shakes: keep it frozen. */
    private static void shake(EntityZombie zombie) {
        Frost.setTicks(zombie, Frost.TICKS_REQUIRED + 2);
    }

    /** Replaces the zombie and keeps its age, name, equipment and rules. */
    static void convert(EntityZombie zombie, EntityZombie converted, SoundEvent sound) {
        World level = zombie.world;
        converted.copyLocationAndAnglesFrom(zombie);
        converted.setChild(zombie.isChild());
        converted.setNoAI(zombie.isAIDisabled());
        converted.setCanPickUpLoot(zombie.canPickUpLoot());
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = zombie.getItemStackFromSlot(slot);
            if (!stack.isEmpty()) {
                converted.setItemStackToSlot(slot, stack.copy());
                zombie.setItemStackToSlot(slot, ItemStack.EMPTY);
            }
        }
        if (zombie.hasCustomName()) {
            converted.setCustomNameTag(zombie.getCustomNameTag());
            converted.setAlwaysRenderNameTag(zombie.getAlwaysRenderNameTag());
        }
        if (zombie.isNoDespawnRequired()) {
            converted.enablePersistence();
        }
        converted.setHealth(Math.min(converted.getMaxHealth(), Math.max(1.0F, zombie.getHealth())));
        Frost.setTicks(converted, 0);
        zombie.setDead();
        level.spawnEntity(converted);
        if (!converted.isSilent()) {
            level.playSound(null, new BlockPos(converted), sound, SoundCategory.HOSTILE, 2.0F,
                    (level.rand.nextFloat() - level.rand.nextFloat()) * 0.2F + 1.0F);
        }
    }
}
