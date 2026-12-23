package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingMobEffect;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPolarBear;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.UUID;

/**
 * Freezing of the later versions: ticks that grow under the Freezing effect, a slowness that follows them, and damage once fully frozen.
 * Powder snow comes from the Caves and Cliffs backport.
 */
public final class Frost {
    public static final int TICKS_REQUIRED = 140;
    public static final DamageSource FREEZE = new DamageSource("freeze").setDamageBypassesArmor();
    private static final String TICKS_TAG = "twentysix:TicksFrozen";
    private static final UUID SPEED_ID = UUID.fromString("1eaf83ff-7207-4596-b37a-d7a07b3ec4cf");
    private static final double SLOWNESS = -0.05D;
    private static final ResourceLocation POWDER_SNOW = new ResourceLocation("cavesandcliffs", "powder_snow");

    private Frost() {
    }

    public static boolean isImmune(Entity entity) {
        return entity instanceof EntityStray || entity instanceof EntityPolarBear || entity instanceof EntitySnowman || entity instanceof EntityWither
                || entity instanceof Frostbite;
    }

    public static boolean isWearingLeather(EntityLivingBase entity) {
        for (ItemStack stack : entity.getArmorInventoryList()) {
            if (stack.getItem() instanceof ItemArmor armor && armor.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) {
                return true;
            }
        }
        return false;
    }

    public static boolean canFreeze(EntityLivingBase entity) {
        return !(entity instanceof EntityPlayer player && player.isSpectator()) && !entity.isBurning() && !isImmune(entity) && !isWearingLeather(entity)
                && !(entity instanceof SulfurCube cube && cube.hasBodyItem());
    }

    public static boolean isInPowderSnow(Entity entity) {
        return isPowderSnow(entity.world.getBlockState(C.blockPosition(entity)).getBlock());
    }

    public static boolean isPowderSnow(Block block) {
        return POWDER_SNOW.equals(block.getRegistryName());
    }

    public static int getTicks(EntityLivingBase entity) {
        return entity.getEntityData().getInteger(TICKS_TAG);
    }

    public static void setTicks(EntityLivingBase entity, int ticks) {
        if (ticks == getTicks(entity)) {
            return;
        }
        if (ticks <= 0) {
            entity.getEntityData().removeTag(TICKS_TAG);
        } else {
            entity.getEntityData().setInteger(TICKS_TAG, ticks);
        }
        IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_ID);
            if (ticks > 0) {
                speed.applyModifier(new AttributeModifier(SPEED_ID, "Freezing slow", SLOWNESS * Math.min(ticks, TICKS_REQUIRED) / TICKS_REQUIRED, 0)
                        .setSaved(false));
            }
        }
    }

    /** How frozen the entity is, 0 to 1. Both sides know it, through the speed attribute. */
    public static float getPercent(EntityLivingBase entity) {
        IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier modifier = speed == null ? null : speed.getModifier(SPEED_ID);
        return modifier == null ? 0.0F : (float) (modifier.getAmount() / SLOWNESS);
    }

    public static boolean isFullyFrozen(EntityLivingBase entity) {
        return getPercent(entity) >= 0.999F;
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote || !entity.isEntityAlive()) {
            return;
        }
        int ticks = getTicks(entity);
        boolean freezing = entity.isPotionActive(ModEffects.FREEZING.get()) && canFreeze(entity);
        if (freezing) {
            setTicks(entity, Math.min(TICKS_REQUIRED, ticks + (isInPowderSnow(entity) ? 2 : 1)));
        } else if (ticks > 0) {
            setTicks(entity, Math.max(0, ticks - 2));
        }
        if (freezing && getTicks(entity) >= TICKS_REQUIRED && entity.ticksExisted % 40 == 0) {
            boolean hurtMore = entity instanceof EntityBlaze || entity instanceof EntityMagmaCube;
            entity.attackEntityFrom(FREEZE, (hurtMore ? 5.0F : 1.0F) * FreezingMobEffect.DAMAGE_MULTIPLIER);
        }
    }
}
