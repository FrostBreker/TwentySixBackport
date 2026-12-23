package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Before 1.19.3 the overworld biome list is built against the code registries, so the biome ids must exist there. These
 * entries are never used in a world: data/twentysix/worldgen/biome replaces them.
 */
public final class PlaceholderBiomes {
    private static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(ForgeRegistries.BIOMES, TwentySixMod.MOD_ID);

    private PlaceholderBiomes() {
    }

    private static Biome placeholder(Biome.BiomeCategory category) {
        return new Biome.BiomeBuilder().biomeCategory(category).precipitation(Biome.Precipitation.RAIN).temperature(0.5F).downfall(0.5F)
                .specialEffects(new BiomeSpecialEffects.Builder().fogColor(12638463).waterColor(4159204).waterFogColor(329011).skyColor(8103167).build())
                .mobSpawnSettings(MobSpawnSettings.EMPTY).generationSettings(BiomeGenerationSettings.EMPTY).build();
    }

    public static void register(IEventBus modEventBus) {
        for (String name : new String[]{"ice_caves", "sulfur_caves", "dappled_forest"}) {
            BIOMES.register(name, () -> placeholder(name.endsWith("caves") ? Biome.BiomeCategory.UNDERGROUND : Biome.BiomeCategory.FOREST));
        }
        BIOMES.register(modEventBus);
    }
}
