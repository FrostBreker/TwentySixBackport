package fr.frostbreker.twentysix.common.gen;

import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.Features;
import net.minecraft.world.gen.feature.ProbabilityConfig;

/** Vanilla features named by the mod's files. */
final class VanillaFeatures {
    private static ConfiguredFeature<?, ?> bamboo;

    private VanillaFeatures() {
    }

    private static ConfiguredFeature<?, ?> feature(String id) {
        switch (id) {
            case "minecraft:spruce_checked":
                return Features.SPRUCE;
            case "minecraft:patch_brown_mushroom":
                return Features.PATCH_BROWN_MUSHROOM;
            case "minecraft:bamboo_no_podzol":
                if (bamboo == null) {
                    bamboo = Feature.BAMBOO.configured(new ProbabilityConfig(0.0F));
                }
                return bamboo;
            default:
                throw new IllegalStateException("Unknown vanilla feature " + id);
        }
    }

    static GenFeature.Configured configured(String id) {
        ConfiguredFeature<?, ?> feature = feature(id);
        return (level, random, pos, biome) -> feature.place(level, level.getLevel().getChunkSource().getGenerator(), random, pos);
    }

    static PlacedFeature placed(String id) {
        return PlacedFeature.of(configured(id));
    }
}
