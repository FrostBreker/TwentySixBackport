package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingMobEffect;
import net.minecraft.util.registry.Registry;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Potion;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<Effect> MOB_EFFECTS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.POTIONS, TwentySixMod.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.POTION_TYPES, TwentySixMod.MOD_ID);

    public static final DeferredHolder<Effect, Effect> FREEZING = MOB_EFFECTS.register("freezing",
            () -> new FreezingMobEffect(EffectType.HARMFUL, 0x9EEEEE));

    // Base name "freezing": lang keys item.minecraft.potion.effect.freezing, like vanilla potions.
    public static final DeferredHolder<Potion, Potion> FREEZING_POTION = POTIONS.register("freezing",
            () -> new Potion("freezing", new EffectInstance(FREEZING.get(), 900)));
    public static final DeferredHolder<Potion, Potion> LONG_FREEZING_POTION = POTIONS.register("long_freezing",
            () -> new Potion("freezing", new EffectInstance(FREEZING.get(), 1800)));

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
        POTIONS.register(modEventBus);
    }
}
