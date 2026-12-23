package fr.frostbreker.twentysix.common.worldgen;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.wildernessbound.worldgen.AbandonedCampStructure;
import fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.jigsaw.JigsawPatternRegistry;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.VillageConfig;
import net.minecraft.world.gen.settings.StructureSeparationSettings;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Features, structure and biome of the mod, and their place in the vanilla generation. */
public final class ModWorldGen {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, TwentySixMod.MOD_ID);
    private static final DeferredRegister<Structure<?>> STRUCTURES = DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, TwentySixMod.MOD_ID);
    private static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(ForgeRegistries.BIOMES, TwentySixMod.MOD_ID);

    private static final RegistryObject<EngineFeature> CAVE_BANDS = step("cave_bands", CaveGeneration::bands);
    private static final RegistryObject<EngineFeature> CAVE_ORES = step("cave_ores", CaveGeneration::ores);
    private static final RegistryObject<EngineFeature> CAVE_DECORATION = step("cave_decoration", CaveGeneration::decoration);
    private static final RegistryObject<EngineFeature> DAPPLED_FOREST_GROUND = step("dappled_forest_ground", DappledForest::ground);
    private static final RegistryObject<EngineFeature> DAPPLED_FOREST_PLANTS = step("dappled_forest_plants", DappledForest::plants);
    public static final RegistryObject<AbandonedCampStructure> ABANDONED_CAMP = STRUCTURES.register("abandoned_camp", AbandonedCampStructure::new);

    private static final java.util.List<RegistryObject<EngineFeature.Single>> POOL_FEATURES = new java.util.ArrayList<>();

    static {
        for (String name : new String[]{"red_poplar", "orange_poplar", "yellow_poplar", "bamboo_in_structure"}) {
            POOL_FEATURES.add(FEATURES.register(name, () -> new EngineFeature.Single("twentysix:" + name)));
        }
    }

    /** Biome to camp variant, with the names that the biomes have here. The meadow does not exist yet. */
    public static final Map<String, String> CAMPS = J8.mapOf("minecraft:bamboo_jungle", "bamboo_jungle", "minecraft:birch_forest", "birch_forest",
            "twentysix:dappled_forest", "dappled_forest", "minecraft:flower_forest", "flower_forest", "minecraft:forest", "forest",
            "minecraft:tall_birch_forest", "old_growth_birch_forest", "minecraft:giant_tree_taiga", "old_growth_pine_taiga",
            "minecraft:giant_spruce_taiga", "old_growth_spruce_taiga", "minecraft:savanna", "savanna", "minecraft:snowy_taiga", "snowy_taiga",
            "minecraft:jungle_edge", "sparse_jungle", "minecraft:swamp", "swamp", "minecraft:taiga", "taiga",
            "minecraft:wooded_mountains", "windswept_forest", "minecraft:wooded_badlands_plateau", "wooded_badlands");

    private static final Map<GenerationStage.Decoration, ConfiguredFeature<?, ?>> CAVES = new EnumMap<>(GenerationStage.Decoration.class);
    private static final Map<GenerationStage.Decoration, ConfiguredFeature<?, ?>> FOREST = new EnumMap<>(GenerationStage.Decoration.class);
    private static final Map<String, StructureFeature<?, ?>> CAMP_FEATURES = new HashMap<>();

    private ModWorldGen() {
    }

    private static RegistryObject<EngineFeature> step(String name, EngineFeature.Step step) {
        return FEATURES.register(name, () -> new EngineFeature(step));
    }

    public static void register(IEventBus modEventBus) {
        BIOMES.register("dappled_forest", DappledForest::create);
        FEATURES.register(modEventBus);
        STRUCTURES.register(modEventBus);
        BIOMES.register(modEventBus);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModWorldGen::setup));
        MinecraftForge.EVENT_BUS.register(ModWorldGen.class);
    }

    private static ConfiguredFeature<?, ?> configure(RegistryObject<EngineFeature> feature) {
        return Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, feature.getId(), feature.get().configured(IFeatureConfig.NONE));
    }

    private static void setup() {
        CAVES.put(GenerationStage.Decoration.RAW_GENERATION, configure(CAVE_BANDS));
        CAVES.put(GenerationStage.Decoration.UNDERGROUND_ORES, configure(CAVE_ORES));
        CAVES.put(GenerationStage.Decoration.UNDERGROUND_DECORATION, configure(CAVE_DECORATION));
        FOREST.put(GenerationStage.Decoration.RAW_GENERATION, configure(DAPPLED_FOREST_GROUND));
        FOREST.put(GenerationStage.Decoration.VEGETAL_DECORATION, configure(DAPPLED_FOREST_PLANTS));
        POOL_FEATURES.forEach(feature -> Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, feature.getId(),
                feature.get().configured(IFeatureConfig.NONE)));
        DappledForest.addToOverworld();

        AbandonedCampStructure structure = ABANDONED_CAMP.get();
        Structure.STRUCTURES_REGISTRY.put(ABANDONED_CAMP.getId().toString(), structure);
        Structure.NOISE_AFFECTING_FEATURES = ImmutableList.<Structure<?>>builder().addAll(Structure.NOISE_AFFECTING_FEATURES).add(structure).build();
        WorldGenRegistries.NOISE_GENERATOR_SETTINGS.entrySet().forEach(entry ->
                entry.getValue().structureSettings().structureConfig().put(structure, separation()));
        CAMPS.forEach((biome, variant) -> {
            // The real pools are data files: the start pool only needs a built-in placeholder of the same id.
            JigsawPattern pool = JigsawPatternRegistry.register(new JigsawPattern(TwentySixMod.id("abandoned_camp/tent/" + variant),
                    new ResourceLocation("empty"), ImmutableList.of(), JigsawPattern.PlacementBehaviour.RIGID));
            CAMP_FEATURES.put(biome, Registry.register(WorldGenRegistries.CONFIGURED_STRUCTURE_FEATURE,
                    TwentySixMod.id("abandoned_camp_" + variant), structure.configured(new VillageConfig(() -> pool, 2))));
        });
    }

    private static StructureSeparationSettings separation() {
        int spacing = TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SPACING, 37);
        int separation = Math.min(spacing - 1, TwentySixConfig.get(TwentySixConfig.WB_ABANDONED_CAMP_SEPARATION, 8));
        return new StructureSeparationSettings(spacing, separation, 91231127);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (event.getName() == null || category == Biome.Category.NETHER || category == Biome.Category.THEEND || category == Biome.Category.NONE) {
            return;
        }
        String biome = event.getName().toString();
        // First of their step: the vanilla ores and lakes come after the bands.
        CAVES.forEach((step, feature) -> event.getGeneration().getFeatures(step).add(0, () -> feature));
        if (biome.equals("twentysix:dappled_forest")) {
            FOREST.forEach((step, feature) -> event.getGeneration().getFeatures(step).add(0, () -> feature));
        }
        StructureFeature<?, ?> camp = CAMP_FEATURES.get(biome);
        if (camp != null) {
            event.getGeneration().addStructureStart(camp);
        }
    }

    /** Worlds whose generator settings were saved before the mod was added do not list the structure. */
    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld() instanceof ServerWorld level && level.dimension() == World.OVERWORLD) {
            Map<Structure<?>, StructureSeparationSettings> map = level.getChunkSource().generator.getSettings().structureConfig();
            if (!map.containsKey(ABANDONED_CAMP.get())) {
                map.put(ABANDONED_CAMP.get(), separation());
            }
        }
    }
}
