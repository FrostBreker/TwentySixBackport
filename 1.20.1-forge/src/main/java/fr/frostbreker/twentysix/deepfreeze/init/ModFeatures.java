package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.worldgen.CrevasseFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TwentySixMod.MOD_ID);

    public static final DeferredHolder<Feature<?>, CrevasseFeature> CREVASSE = FEATURES.register("crevasse", CrevasseFeature::new);

    public static final ResourceKey<Biome> ICE_CAVES = ResourceKey.create(Registries.BIOME, TwentySixMod.id("ice_caves"));

    private ModFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
