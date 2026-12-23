package fr.frostbreker.twentysix.deepfreeze.effect;

import fr.frostbreker.twentysix.common.compat.Frost;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.potion.PotionHelper;
import net.minecraftforge.event.entity.living.PotionColorCalculationEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Rules, colors and brewing of the Freezing effect. */
public final class FreezingEvents {
    private FreezingEvents() {
    }

    /** 26.4 canBeAffected: entities immune to freezing (polar bear, snow golem, stray) never get the effect. */
    @SubscribeEvent
    public static void onEffectApplicable(PotionEvent.PotionApplicableEvent event) {
        if (event.getPotionEffect().getPotion() == ModEffects.FREEZING.get() && Frost.isImmune(event.getEntityLiving())) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** Awkward + ice ball: Freezing; water + ice ball: Mundane; Freezing + redstone: Long Freezing. */
    public static void registerBrewing() {
        PotionHelper.addMix(PotionTypes.AWKWARD, ModItems.ICE_BALL.get(), ModEffects.FREEZING_POTION.get());
        PotionHelper.addMix(PotionTypes.WATER, ModItems.ICE_BALL.get(), PotionTypes.MUNDANE);
        PotionHelper.addMix(ModEffects.FREEZING_POTION.get(), Items.REDSTONE, ModEffects.LONG_FREEZING_POTION.get());
    }

    /** The snowflakes replace the coloured swirls when Freezing is the only visible effect. */
    @SubscribeEvent
    public static void onPotionColor(PotionColorCalculationEvent event) {
        if (!event.getEffects().isEmpty() && event.getEffects().stream().allMatch(e -> e.getPotion() == ModEffects.FREEZING.get())) {
            event.shouldHideParticles(true);
        }
    }

    /** 26.4 withSoundOnAdded. */
    @SubscribeEvent
    public static void onEffectAdded(PotionEvent.PotionAddedEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (event.getPotionEffect().getPotion() == ModEffects.FREEZING.get() && event.getOldPotionEffect() == null && !entity.world.isRemote) {
            entity.world.playSound(null, entity.posX, entity.posY, entity.posZ, ModSounds.EVENT_MOB_EFFECT_FREEZING.get(),
                    entity.getSoundCategory(), 1.0F, 1.0F);
        }
    }
}
