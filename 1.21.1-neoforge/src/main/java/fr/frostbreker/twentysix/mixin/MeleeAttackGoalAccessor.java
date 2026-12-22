package fr.frostbreker.twentysix.mixin;

import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reason: 26.4 MeleeAttackGoal takes the attack interval as a parameter (frostbite: 30 ticks);
 * 1.21.1 hard-codes 20 in resetAttackCooldown (04 §1.2).
 */
@Mixin(MeleeAttackGoal.class)
public interface MeleeAttackGoalAccessor {
    @Accessor("ticksUntilNextAttack")
    void twentysix$setTicksUntilNextAttack(int ticks);
}
