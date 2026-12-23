package fr.frostbreker.twentysix.common.gen;

import net.minecraft.init.Blocks;
import net.minecraft.world.gen.feature.WorldGenBush;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

/** Vanilla features named by the mod's files. */
final class VanillaFeatures {
    private VanillaFeatures() {
    }

    static GenFeature.Configured configured(String id) {
        switch (id) {
            case "minecraft:spruce_checked":
                return (level, random, pos, biome) -> new WorldGenTaiga2(false).generate(level, random, pos);
            case "minecraft:patch_brown_mushroom":
                return (level, random, pos, biome) -> new WorldGenBush(Blocks.BROWN_MUSHROOM).generate(level, random, pos);
            case "minecraft:bamboo_no_podzol":
                // No bamboo in this version.
                return (level, random, pos, biome) -> false;
            default:
                throw new IllegalStateException("Unknown vanilla feature " + id);
        }
    }

    static PlacedFeature placed(String id) {
        return PlacedFeature.of(configured(id));
    }
}
