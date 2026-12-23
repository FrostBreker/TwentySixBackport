package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.Set;

/** Spawns that 26.4 adds to the cold biomes (Deep Freeze 04): the biome modifiers of the later versions. */
public final class BiomeSpawns {
    private static final Map<String, Integer> FROSTBITE = Map.of("minecraft:jagged_peaks", 10, "minecraft:snowy_plains", 10, "minecraft:snowy_slopes", 10,
            "minecraft:deep_frozen_ocean", 25, "minecraft:frozen_ocean", 25, "minecraft:frozen_peaks", 25, "minecraft:frozen_river", 25,
            "minecraft:ice_spikes", 25, "twentysix:ice_caves", 50);
    private static final Set<String> STRAY = Set.of("minecraft:deep_frozen_ocean", "minecraft:frozen_ocean", "minecraft:frozen_peaks",
            "minecraft:frozen_river", "minecraft:jagged_peaks", "minecraft:snowy_slopes");

    private BiomeSpawns() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        if (event.getName() == null) {
            return;
        }
        String biome = event.getName().toString();
        Integer weight = FROSTBITE.get(biome);
        if (weight != null && BackportCapabilities.isFeatureEnabled("twentysix:frostbite_spawns")) {
            event.getSpawns().addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(ModEntities.FROSTBITE.get(), weight, 4, 4));
        }
        if (STRAY.contains(biome) && BackportCapabilities.isFeatureEnabled("twentysix:stray_extra_biomes")) {
            event.getSpawns().addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.STRAY, 95, 4, 4));
        }
    }
}
