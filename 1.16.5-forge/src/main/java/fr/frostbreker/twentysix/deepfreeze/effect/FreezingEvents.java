package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.potion.Potions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionEvent;

/**
 * Game-bus handlers of the Freezing effect.
 */
public final class FreezingEvents {
    private FreezingEvents() {
    }

    /** 26.4 canBeAffected: entities immune to freezing (polar bear, snow golem, undead) never get the effect. */
    @SubscribeEvent
    public static void onEffectApplicable(PotionEvent.PotionApplicableEvent event) {
        if (event.getPotionEffect().getEffect() == ModEffects.FREEZING.get()
                && fr.frostbreker.twentysix.common.compat.Frost.isImmune(event.getEntityLiving().getType())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    /** Awkward + ice ball: Freezing; water + ice ball: Mundane; Freezing + redstone: Long Freezing. */
    public static void registerBrewing() {
        PotionMix.register(net.minecraft.potion.Potions.AWKWARD, ModItems.ICE_BALL.get(), ModEffects.FREEZING_POTION.get());
        PotionMix.register(net.minecraft.potion.Potions.WATER, ModItems.ICE_BALL.get(), net.minecraft.potion.Potions.MUNDANE);
        PotionMix.register(ModEffects.FREEZING_POTION.get(), net.minecraft.item.Items.REDSTONE, ModEffects.LONG_FREEZING_POTION.get());
    }

    /** The snowflakes replace the coloured swirls when Freezing is the only visible effect. */
    @SubscribeEvent
    public static void onPotionColor(net.minecraftforge.event.entity.living.PotionColorCalculationEvent event) {
        if (!event.getEffects().isEmpty() && event.getEffects().stream().allMatch(e -> e.getEffect() == ModEffects.FREEZING.get())) {
            event.shouldHideParticles(true);
        }
    }

    /** 26.4 withSoundOnAdded. */
    @SubscribeEvent
    public static void onEffectAdded(PotionEvent.PotionAddedEvent event) {
        if (event.getPotionEffect().getEffect() == ModEffects.FREEZING.get() && event.getOldPotionEffect() == null
                && !event.getEntityLiving().level.isClientSide) {
            event.getEntityLiving().level.playSound(null, event.getEntityLiving().getX(), event.getEntityLiving().getY(), event.getEntityLiving().getZ(),
                    fr.frostbreker.twentysix.deepfreeze.init.ModSounds.EVENT_MOB_EFFECT_FREEZING.get(), event.getEntityLiving().getSoundSource(), 1.0F, 1.0F);
        }
    }
}
