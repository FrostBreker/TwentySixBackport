package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Freezing (26.4): freezes the entity by one tick every tick, even outside powder snow.
 * 1.21.1 LivingEntity.aiStep removes 2 frozen ticks every tick outside powder snow, where 26.4 skips the
 * decay while the effect is active. The effect compensates: +3 here, -2 in aiStep, net +1, and the
 * value stays at or above the threshold after the decay so the entity counts as fully frozen.
 */
public class FreezingMobEffect extends MobEffect {
    public static final float DAMAGE_MULTIPLIER = 1.5F;

    public FreezingMobEffect(MobEffectCategory category, int color) {
        super(category, color, ModParticles.FREEZING_TYPE);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide && canFreeze(entity)) {
            int required = entity.getTicksRequiredToFreeze();
            int frozen = entity.getTicksFrozen();
            if (entity.isInPowderSnow) {
                // aiStep adds its own +1 in powder snow: +2 per tick, like 26.4.
                entity.setTicksFrozen(Math.min(required, frozen + 1));
            } else {
                entity.setTicksFrozen(Math.min(required + 2, frozen + 3));
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    /** 26.4 canFreeze: an entity on fire does not freeze. */
    public static boolean canFreeze(LivingEntity entity) {
        return entity.canFreeze() && !entity.isOnFire();
    }
}
