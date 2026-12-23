package fr.frostbreker.twentysix.common.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.chaoscubed.entity.SulfurCube;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityStray;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.init.Biomes;
import net.minecraft.world.DimensionType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/** Natural spawns of the mod's mobs and of the cave zones. */
public final class BiomeSpawns {
    private static final List<Biome.SpawnListEntry> SULFUR = new ArrayList<>();
    private static final List<Biome.SpawnListEntry> ICE = new ArrayList<>();

    private BiomeSpawns() {
    }

    static void setup() {
        if (BackportCapabilities.isFeatureEnabled("twentysix:frostbite_spawns")) {
            Biomes.ICE_PLAINS.getSpawnableList(EnumCreatureType.MONSTER).add(new Biome.SpawnListEntry(Frostbite.class, 10, 4, 4));
            Biomes.ICE_MOUNTAINS.getSpawnableList(EnumCreatureType.MONSTER).add(new Biome.SpawnListEntry(Frostbite.class, 15, 4, 4));
            for (Biome biome : new Biome[]{Biomes.FROZEN_OCEAN, Biomes.FROZEN_RIVER, Biomes.MUTATED_ICE_FLATS}) {
                biome.getSpawnableList(EnumCreatureType.MONSTER).add(new Biome.SpawnListEntry(Frostbite.class, 25, 4, 4));
            }
            add(ICE, Frostbite.class, 50, 4);
        }
        if (BackportCapabilities.isFeatureEnabled("twentysix:stray_extra_biomes")) {
            for (Biome biome : new Biome[]{Biomes.FROZEN_OCEAN, Biomes.FROZEN_RIVER}) {
                biome.getSpawnableList(EnumCreatureType.MONSTER).add(new Biome.SpawnListEntry(EntityStray.class, 95, 4, 4));
            }
        }
        if (TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CUBE, true)) {
            SULFUR.add(new Biome.SpawnListEntry(SulfurCube.class, 100, 2, 4));
        }
        add(SULFUR, EntityCreeper.class, 50, 2);
        add(SULFUR, EntitySkeleton.class, 50, 2);
        add(SULFUR, EntitySlime.class, 25, 1);
        add(SULFUR, EntityCaveSpider.class, 20, 1);
        add(SULFUR, EntityZombie.class, 50, 2);
        add(SULFUR, EntityEnderman.class, 10, 1);
        add(SULFUR, EntityWitch.class, 1, 1);
        add(SULFUR, EntityZombieVillager.class, 5, 1);
        add(ICE, EntityCreeper.class, 100, 4);
        add(ICE, EntitySkeleton.class, 90, 4);
        add(ICE, EntityStray.class, 10, 4);
        add(ICE, EntitySlime.class, 100, 4);
        add(ICE, EntitySpider.class, 100, 4);
        add(ICE, EntityZombie.class, 50, 4);
        add(ICE, EntityEnderman.class, 10, 1);
        add(ICE, EntityWitch.class, 5, 1);
        add(ICE, EntityZombieVillager.class, 5, 1);
    }

    private static void add(List<Biome.SpawnListEntry> list, Class<? extends EntityLiving> type, int weight, int count) {
        list.add(new Biome.SpawnListEntry(type, weight, count, count));
    }

    /** The spawner compares the entries by identity: the lists of the zones are constant. */
    @SubscribeEvent
    public static void onPotentialSpawns(WorldEvent.PotentialSpawns event) {
        World level = event.getWorld();
        if (event.getType() != EnumCreatureType.MONSTER || level.provider.getDimensionType() != DimensionType.OVERWORLD) {
            return;
        }
        if (CaveGeneration.isSulfur(level, level.getSeed(), event.getPos())) {
            event.getList().clear();
            event.getList().addAll(SULFUR);
        } else if (CaveGeneration.isIce(level, level.getSeed(), event.getPos())) {
            event.getList().clear();
            event.getList().addAll(ICE);
        }
    }
}
