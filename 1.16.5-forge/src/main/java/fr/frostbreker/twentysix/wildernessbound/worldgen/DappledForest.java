package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.gen.BlockPredicate;
import fr.frostbreker.twentysix.common.gen.CaveZones;
import fr.frostbreker.twentysix.common.worldgen.EngineFeature;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilders;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;

import java.util.Random;

/** The Dappled Forest biome (04 §2). */
public final class DappledForest {
    public static final RegistryKey<Biome> DAPPLED_FOREST = RegistryKey.create(Registry.BIOME_REGISTRY, TwentySixMod.id("dappled_forest"));

    private DappledForest() {
    }

    public static Biome create() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        DefaultBiomeFeatures.farmAnimals(spawns);
        DefaultBiomeFeatures.commonSpawns(spawns);
        spawns.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.RABBIT, 4, 2, 4));
        spawns.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.FOX, 4, 2, 4));
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder().surfaceBuilder(ConfiguredSurfaceBuilders.GRASS);
        DefaultBiomeFeatures.addDefaultOverworldLandStructures(generation);
        DefaultBiomeFeatures.addDefaultCarvers(generation);
        DefaultBiomeFeatures.addDefaultLakes(generation);
        DefaultBiomeFeatures.addDefaultMonsterRoom(generation);
        DefaultBiomeFeatures.addDefaultUndergroundVariety(generation);
        DefaultBiomeFeatures.addDefaultOres(generation);
        DefaultBiomeFeatures.addDefaultSoftDisks(generation);
        DefaultBiomeFeatures.addForestGrass(generation);
        DefaultBiomeFeatures.addDefaultSprings(generation);
        DefaultBiomeFeatures.addSurfaceFreezing(generation);
        return new Biome.Builder().precipitation(Biome.RainType.RAIN).biomeCategory(Biome.Category.FOREST).depth(0.1F).scale(0.2F)
                .temperature(0.6F).downfall(0.6F)
                .specialEffects(new BiomeAmbience.Builder().waterColor(3625300).waterFogColor(3625300).fogColor(13424866).skyColor(8168447)
                        .grassColorOverride(14641191).foliageColorOverride(15109680)
                        .ambientMoodSound(MoodSoundAmbience.LEGACY_CAVE_SETTINGS).build())
                .mobSpawnSettings(spawns.build()).generationSettings(generation.build()).build();
    }

    /** Next to the other temperate biomes, about as common as the birch forest. */
    public static void addToOverworld() {
        BiomeDictionary.addTypes(DAPPLED_FOREST, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.OVERWORLD);
        if (TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_DAPPLED_FOREST, true)) {
            BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(DAPPLED_FOREST, 6));
            BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(DAPPLED_FOREST, 6));
        }
    }

    private static BlockPredicate biome() {
        return (level, pos) -> DAPPLED_FOREST.location().equals(level.getBiome(pos).getRegistryName());
    }

    /** 26.4.1 biome_surface/dappled_forest: coarse dirt where small_patch is at least 1.2, on the floor above water. */
    public static void ground(ISeedReader level, Random random, BlockPos chunk) {
        CaveZones zones = CaveZones.of(level.getSeed());
        BlockPredicate biome = biome();
        for (int x = chunk.getX(); x < chunk.getX() + 16; x++) {
            for (int z = chunk.getZ(); z < chunk.getZ() + 16; z++) {
                BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1, z);
                if (zones.isCoarseDirt(x, z) && level.getBlockState(pos).is(Blocks.GRASS_BLOCK) && biome.test(level, pos)) {
                    level.setBlock(pos, Blocks.COARSE_DIRT.defaultBlockState(), 2);
                }
            }
        }
    }

    public static void plants(ISeedReader level, Random random, BlockPos chunk) {
        EngineFeature.run(level, random, chunk, biome(), "trees_dappled_forest", "brown_mushroom_dappled_forest", "patch_red_shrub");
    }
}
