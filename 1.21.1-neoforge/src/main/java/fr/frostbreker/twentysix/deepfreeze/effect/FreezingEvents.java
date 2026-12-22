package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

/**
 * Game-bus handlers of the Freezing effect.
 */
public final class FreezingEvents {
    private FreezingEvents() {
    }

    /** 26.4 aiStep: freeze damage is 1.5 instead of 1.0 while the effect is active (×5 extra types still apply). */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.IS_FREEZING) && event.getEntity().hasEffect(ModEffects.FREEZING)) {
            event.setAmount(event.getAmount() * FreezingMobEffect.DAMAGE_MULTIPLIER);
        }
    }

    /** 26.4 canBeAffected: entities immune to freezing (polar bear, snow golem, undead) never get the effect. */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().is(ModEffects.FREEZING)
                && event.getEntity().getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** Awkward + ice ball: Freezing; water + ice ball: Mundane; Freezing + redstone: Long Freezing. */
    @SubscribeEvent
    public static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
        var builder = event.getBuilder();
        builder.addStartMix(ModItems.ICE_BALL.get(), ModEffects.FREEZING_POTION);
        builder.addMix(ModEffects.FREEZING_POTION, net.minecraft.world.item.Items.REDSTONE, ModEffects.LONG_FREEZING_POTION);
    }
}
