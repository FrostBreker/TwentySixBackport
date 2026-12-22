package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.effect.FreezingMobEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, TwentySixMod.MOD_ID);
    public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, TwentySixMod.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> FREEZING = MOB_EFFECTS.register("freezing",
            () -> new FreezingMobEffect(MobEffectCategory.HARMFUL, 0x9EEEEE).withSoundOnAdded(ModSounds.EVENT_MOB_EFFECT_FREEZING.get()));

    // Base name "freezing": lang keys item.minecraft.potion.effect.freezing, like vanilla potions.
    public static final DeferredHolder<Potion, Potion> FREEZING_POTION = POTIONS.register("freezing",
            () -> new Potion("freezing", new MobEffectInstance(FREEZING, 900)));
    public static final DeferredHolder<Potion, Potion> LONG_FREEZING_POTION = POTIONS.register("long_freezing",
            () -> new Potion("freezing", new MobEffectInstance(FREEZING, 1800)));

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
        POTIONS.register(modEventBus);
    }
}
