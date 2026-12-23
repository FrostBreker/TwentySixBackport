package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.twentysix.deepfreeze.effect.FreezingMobEffect;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.UUID;

/**
 * The freezing of entities, which vanilla has since 1.17: frozen ticks, slowness, damage and shaking. Clients read the
 * frozen part of an entity from its speed modifier, the only value that vanilla sends to every player.
 */
public final class Frost {
    public static final int TICKS_REQUIRED = 140;
    public static final DamageSource FREEZE = new DamageSource("freeze").bypassArmor();
    private static final String TICKS_TAG = "twentysix:TicksFrozen";
    private static final UUID SPEED_ID = UUID.fromString("1eaf83ff-7207-4596-b37a-d7a07b3ec4cf");
    private static final double SLOWNESS = -0.05D;
    private static final ResourceLocation POWDER_SNOW = new ResourceLocation("cavesandcliffs", "powder_snow");
    private static final Set<Item> LEATHER = J8.setOf(Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS,
            Items.LEATHER_BOOTS, Items.LEATHER_HORSE_ARMOR);
    private static final Set<EntityType<?>> IMMUNE = J8.setOf(EntityType.STRAY, EntityType.POLAR_BEAR, EntityType.SNOW_GOLEM, EntityType.WITHER);
    private static final Set<EntityType<?>> HURT_MORE = J8.setOf(EntityType.STRIDER, EntityType.BLAZE, EntityType.MAGMA_CUBE);

    private Frost() {
    }

    public static boolean isImmune(EntityType<?> type) {
        return IMMUNE.contains(type) || type == fr.frostbreker.twentysix.deepfreeze.init.ModEntities.FROSTBITE.get();
    }

    public static boolean isWearingLeather(LivingEntity entity) {
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            if (slot.getType() == EquipmentSlotType.Group.ARMOR && LEATHER.contains(entity.getItemBySlot(slot).getItem())) {
                return true;
            }
        }
        return false;
    }

    public static boolean canFreeze(LivingEntity entity) {
        return !entity.isSpectator() && !entity.isOnFire() && !isImmune(entity.getType()) && !isWearingLeather(entity)
                && !(entity instanceof fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube cube && cube.hasBodyItem());
    }

    /** Powder snow only exists here with the Caves and Cliffs backport. */
    public static boolean isInPowderSnow(Entity entity) {
        return isPowderSnow(entity.level.getBlockState(entity.blockPosition()).getBlock());
    }

    public static boolean isPowderSnow(Block block) {
        return POWDER_SNOW.equals(ForgeRegistries.BLOCKS.getKey(block));
    }

    public static int getTicks(LivingEntity entity) {
        return entity.getPersistentData().getInt(TICKS_TAG);
    }

    public static void setTicks(LivingEntity entity, int ticks) {
        int previous = getTicks(entity);
        if (ticks == previous) {
            return;
        }
        if (ticks <= 0) {
            entity.getPersistentData().remove(TICKS_TAG);
        } else {
            entity.getPersistentData().putInt(TICKS_TAG, ticks);
        }
        ModifiableAttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(SPEED_ID);
            if (ticks > 0) {
                speed.addTransientModifier(new AttributeModifier(SPEED_ID, "Freezing slow",
                        SLOWNESS * Math.min(ticks, TICKS_REQUIRED) / TICKS_REQUIRED, AttributeModifier.Operation.ADDITION));
            }
        }
    }

    /** From 0 to 1; works on both sides. */
    public static float getPercent(LivingEntity entity) {
        ModifiableAttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier modifier = speed == null ? null : speed.getModifier(SPEED_ID);
        return modifier == null ? 0.0F : (float) (modifier.getAmount() / SLOWNESS);
    }

    public static boolean isFullyFrozen(LivingEntity entity) {
        return getPercent(entity) >= 0.999F;
    }

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity.level.isClientSide || !entity.isAlive()) {
            return;
        }
        int ticks = getTicks(entity);
        boolean freezing = entity.hasEffect(ModEffects.FREEZING.get()) && canFreeze(entity);
        if (freezing) {
            setTicks(entity, Math.min(TICKS_REQUIRED, ticks + (isInPowderSnow(entity) ? 2 : 1)));
        } else if (ticks > 0) {
            setTicks(entity, Math.max(0, ticks - 2));
        }
        if (freezing && getTicks(entity) >= TICKS_REQUIRED && entity.tickCount % 40 == 0) {
            entity.hurt(FREEZE, (HURT_MORE.contains(entity.getType()) ? 5.0F : 1.0F) * FreezingMobEffect.DAMAGE_MULTIPLIER);
        }
    }
}
