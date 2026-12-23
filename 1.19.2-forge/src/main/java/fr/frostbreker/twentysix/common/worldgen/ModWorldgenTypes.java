package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.twentysix.TwentySixMod;
import net.minecraft.core.Registry;
import net.minecraft.util.valueproviders.IntProviderType;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * Worldgen types shared by the modules: generic 26.x features (speleothems, sequence), the trapezoid int provider,
 * positional rule tests and the 3D noise surface condition.
 */
public final class ModWorldgenTypes {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registry.FEATURE_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredRegister<IntProviderType<?>> INT_PROVIDERS = DeferredRegister.create(Registry.INT_PROVIDER_TYPE_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredRegister<RuleTestType<?>> RULE_TESTS = DeferredRegister.create(Registry.RULE_TEST_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>> PLACEMENT_MODIFIERS =
            DeferredRegister.create(Registry.PLACEMENT_MODIFIER_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>,
            net.minecraft.world.level.levelgen.placement.PlacementModifierType<ConfigFlagFilter>> CONFIG_FLAG =
            PLACEMENT_MODIFIERS.register("config_flag", () -> () -> ConfigFlagFilter.CODEC);
    public static final DeferredRegister<Codec<? extends SurfaceRules.ConditionSource>> MATERIAL_CONDITIONS =
            DeferredRegister.create(Registry.CONDITION_REGISTRY, TwentySixMod.MOD_ID);

    public static final DeferredHolder<Feature<?>, LargeSpeleothemFeature> LARGE_SPELEOTHEM = FEATURES.register("large_speleothem", LargeSpeleothemFeature::new);
    public static final DeferredHolder<Feature<?>, SpeleothemClusterFeature> SPELEOTHEM_CLUSTER = FEATURES.register("speleothem_cluster", SpeleothemClusterFeature::new);
    public static final DeferredHolder<Feature<?>, SpeleothemFeature> SPELEOTHEM = FEATURES.register("speleothem", SpeleothemFeature::new);
    public static final DeferredHolder<Feature<?>, TemplateFeature> TEMPLATE = FEATURES.register("template", TemplateFeature::new);
    public static final DeferredHolder<Feature<?>, RootSystemFeature> ROOT_SYSTEM = FEATURES.register("root_system", RootSystemFeature::new);
    public static final DeferredHolder<Feature<?>, LakeFeature> LAKE = FEATURES.register("lake", LakeFeature::new);
    public static final DeferredHolder<Feature<?>, FallenTreeFeature> FALLEN_TREE = FEATURES.register("fallen_tree", FallenTreeFeature::new);
    public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>> TREE_DECORATORS =
            DeferredRegister.create(Registry.TREE_DECORATOR_TYPE_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>,
            net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<AttachedToLogsDecorator>> ATTACHED_TO_LOGS =
            TREE_DECORATORS.register("attached_to_logs",
                    () -> new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(AttachedToLogsDecorator.CODEC));
    public static final DeferredRegister<net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType<?>> STRUCTURE_PLACEMENTS =
            DeferredRegister.create(Registry.STRUCTURE_PLACEMENT_TYPE_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType<?>,
            net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType<fr.frostbreker.twentysix.wildernessbound.worldgen.CampSpreadPlacement>>
            CAMP_SPREAD = STRUCTURE_PLACEMENTS.register("camp_spread",
                    () -> () -> fr.frostbreker.twentysix.wildernessbound.worldgen.CampSpreadPlacement.CODEC);
    public static final DeferredRegister<net.minecraft.world.level.storage.loot.functions.LootItemFunctionType> LOOT_FUNCTIONS =
            DeferredRegister.create(Registry.LOOT_FUNCTION_REGISTRY, TwentySixMod.MOD_ID);
    public static final DeferredHolder<net.minecraft.world.level.storage.loot.functions.LootItemFunctionType,
            net.minecraft.world.level.storage.loot.functions.LootItemFunctionType>
            DISCARD_UNFILLED_MAP = LOOT_FUNCTIONS.register("discard_unfilled_map",
                    () -> new net.minecraft.world.level.storage.loot.functions.LootItemFunctionType(
                            new fr.frostbreker.twentysix.common.loot.DiscardUnfilledMapFunction.Serializer()));
    public static final DeferredHolder<Feature<?>, Feature<SimpleRandomFeatureConfiguration>> SEQUENCE = FEATURES.register("sequence", SequenceFeature::new);

    public static final DeferredHolder<IntProviderType<?>, IntProviderType<TrapezoidInt>> TRAPEZOID =
            INT_PROVIDERS.register("trapezoid", () -> () -> TrapezoidInt.CODEC);

    public static final DeferredHolder<RuleTestType<?>, RuleTestType<PositionalRuleTests.HeightMatch>> HEIGHT_MATCH =
            RULE_TESTS.register("height_match", () -> () -> PositionalRuleTests.HeightMatch.CODEC);
    public static final DeferredHolder<RuleTestType<?>, RuleTestType<PositionalRuleTests.AnyOf>> ANY_OF =
            RULE_TESTS.register("any_of", () -> () -> PositionalRuleTests.AnyOf.CODEC);
    public static final DeferredHolder<RuleTestType<?>, RuleTestType<PositionalRuleTests.AllOf>> ALL_OF =
            RULE_TESTS.register("all_of", () -> () -> PositionalRuleTests.AllOf.CODEC);

    static {
        MATERIAL_CONDITIONS.register("noise_threshold_3d", () -> NoiseThreshold3dCondition.CODEC);
        TrapezoidInt.type = TRAPEZOID;
        ConfigFlagFilter.type = CONFIG_FLAG;
        AttachedToLogsDecorator.type = ATTACHED_TO_LOGS;
        fr.frostbreker.twentysix.wildernessbound.worldgen.CampSpreadPlacement.type = CAMP_SPREAD;
        fr.frostbreker.twentysix.common.loot.DiscardUnfilledMapFunction.type = DISCARD_UNFILLED_MAP;
        PositionalRuleTests.heightMatchType = HEIGHT_MATCH;
        PositionalRuleTests.anyOfType = ANY_OF;
        PositionalRuleTests.allOfType = ALL_OF;
    }

    private ModWorldgenTypes() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        INT_PROVIDERS.register(modEventBus);
        RULE_TESTS.register(modEventBus);
        PLACEMENT_MODIFIERS.register(modEventBus);
        MATERIAL_CONDITIONS.register(modEventBus);
        TREE_DECORATORS.register(modEventBus);
        STRUCTURE_PLACEMENTS.register(modEventBus);
        LOOT_FUNCTIONS.register(modEventBus);
    }
}
