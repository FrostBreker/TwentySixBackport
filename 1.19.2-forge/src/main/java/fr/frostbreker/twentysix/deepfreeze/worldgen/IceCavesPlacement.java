package fr.frostbreker.twentysix.deepfreeze.worldgen;

import fr.frostbreker.twentysix.common.TwentySixConfig;

/** When the Ice Caves climate point is added to the overworld biome list. */
public final class IceCavesPlacement {
    /** True while VanillaRegistries builds the code registries (no mod biome there). */
    public static final ThreadLocal<Boolean> BUILT_IN_REGISTRIES = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private IceCavesPlacement() {
    }

    public static boolean shouldAdd() {
        return !BUILT_IN_REGISTRIES.get() && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_ICE_CAVES, true);
    }
}
