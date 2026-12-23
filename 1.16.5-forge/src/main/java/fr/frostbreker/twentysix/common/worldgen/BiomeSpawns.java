package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.deepfreeze.init.ModEntities;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Spawns that 26.4 adds to the cold biomes (Deep Freeze 04), and the spawns of the two cave zones. */
public final class BiomeSpawns {
    /** The mountain biomes of the later versions are the snowy mountains here. */
    private static final Map<String, Integer> FROSTBITE = J8.mapOf("minecraft:snowy_mountains", 15, "minecraft:snowy_tundra", 10,
            "minecraft:deep_frozen_ocean", 25, "minecraft:frozen_ocean", 25, "minecraft:frozen_river", 25, "minecraft:ice_spikes", 25);
    private static final Set<String> STRAY = J8.setOf("minecraft:deep_frozen_ocean", "minecraft:frozen_ocean", "minecraft:frozen_river");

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
            event.getSpawns().addSpawn(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(ModEntities.FROSTBITE.get(), weight, 4, 4));
        }
        if (STRAY.contains(biome) && BackportCapabilities.isFeatureEnabled("twentysix:stray_extra_biomes")) {
            event.getSpawns().addSpawn(EntityClassification.MONSTER, new MobSpawnInfo.Spawners(EntityType.STRAY, 95, 4, 4));
        }
    }

    /** The monsters of the Sulfur Caves and the Ice Caves biomes, inside their zones. */
    @SubscribeEvent
    public static void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
        if (event.getType() != EntityClassification.MONSTER || !(event.getWorld() instanceof ServerWorld level)
                || level.dimension() != World.OVERWORLD) {
            return;
        }
        List<MobSpawnInfo.Spawners> list = event.getList();
        if (CaveGeneration.isSulfur(level, level.getSeed(), event.getPos())) {
            list.clear();
            if (TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CUBE, true)) {
                list.add(new MobSpawnInfo.Spawners(CCEntities.SULFUR_CUBE.get(), 100, 2, 4));
            }
            add(list, EntityType.CREEPER, 50, 2);
            add(list, EntityType.SKELETON, 50, 2);
            add(list, EntityType.SLIME, 25, 1);
            add(list, EntityType.CAVE_SPIDER, 20, 1);
            add(list, EntityType.ZOMBIE, 50, 2);
            add(list, EntityType.ENDERMAN, 10, 1);
            add(list, EntityType.WITCH, 1, 1);
            add(list, EntityType.ZOMBIE_VILLAGER, 5, 1);
        } else if (CaveGeneration.isIce(level, level.getSeed(), event.getPos())) {
            list.clear();
            if (BackportCapabilities.isFeatureEnabled("twentysix:frostbite_spawns")) {
                add(list, ModEntities.FROSTBITE.get(), 50, 4);
            }
            add(list, EntityType.CREEPER, 100, 4);
            add(list, EntityType.SKELETON, 90, 4);
            add(list, EntityType.STRAY, 10, 4);
            add(list, EntityType.SLIME, 100, 4);
            add(list, EntityType.SPIDER, 100, 4);
            add(list, EntityType.ZOMBIE, 50, 4);
            add(list, EntityType.ENDERMAN, 10, 1);
            add(list, EntityType.WITCH, 5, 1);
            add(list, EntityType.ZOMBIE_VILLAGER, 5, 1);
        }
    }

    private static void add(List<MobSpawnInfo.Spawners> list, EntityType<?> type, int weight, int count) {
        list.add(new MobSpawnInfo.Spawners(type, weight, count, count));
    }
}
