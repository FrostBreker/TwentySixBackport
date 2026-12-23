package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingMobEffect;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;

/** The Freezing effect and its potions. */
public final class ModEffects {
    public static final DeferredRegister<Potion> MOB_EFFECTS = DeferredRegister.create(Potion.class, TwentySixMod.MOD_ID);
    public static final DeferredRegister<PotionType> POTIONS = DeferredRegister.create(PotionType.class, TwentySixMod.MOD_ID);
    public static final DeferredHolder<Potion, Potion> FREEZING = MOB_EFFECTS.register("freezing", () -> new FreezingMobEffect(true, 0x9EEEEE));
    public static final DeferredHolder<PotionType, PotionType> FREEZING_POTION = POTIONS.register("freezing",
            () -> new PotionType("freezing", new PotionEffect(FREEZING.get(), 900)));
    public static final DeferredHolder<PotionType, PotionType> LONG_FREEZING_POTION = POTIONS.register("long_freezing",
            () -> new PotionType("freezing", new PotionEffect(FREEZING.get(), 1800)));

    private ModEffects() {
    }

    public static void register() {
        MOB_EFFECTS.register();
        POTIONS.register();
    }
}
