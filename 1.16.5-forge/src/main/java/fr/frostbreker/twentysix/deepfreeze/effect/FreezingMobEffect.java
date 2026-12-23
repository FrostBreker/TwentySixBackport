package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.deepfreeze.init.ModParticles;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraft.entity.LivingEntity;

/**
 * Freezing (26.4): freezes the entity by one tick every tick, even outside powder snow.
 * The freezing itself is in {@link fr.frostbreker.twentysix.common.compat.Frost}.
 */
public class FreezingMobEffect extends Effect {
    public static final float DAMAGE_MULTIPLIER = 1.5F;

    public FreezingMobEffect(EffectType category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level instanceof net.minecraft.world.server.ServerWorld level && !entity.isSpectator()) {
            // Effects have their own particle since 1.20.5: older versions send the snowflakes from the server.
            net.minecraft.potion.EffectInstance instance = entity.getEffect(this);
            if (instance != null && instance.isVisible()
                    && entity.getRandom().nextInt((entity.isInvisible() ? 15 : 4) * (instance.isAmbient() ? 5 : 1)) == 0) {
                level.sendParticles(ModParticles.FREEZING_TYPE, entity.getRandomX(0.5D), entity.getRandomY(), entity.getRandomZ(0.5D),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
