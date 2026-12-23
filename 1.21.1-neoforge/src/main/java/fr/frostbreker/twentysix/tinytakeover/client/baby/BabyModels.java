package fr.frostbreker.twentysix.tinytakeover.client.baby;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Tiny Takeover 04: baby models and textures of 26.1. The 26.x baby geometry is baked for each mob; the
 * LivingEntityRenderer mixin swaps the renderer's model and texture while a baby is drawn (26.x
 * AdultAndBabyModelPair). The 1.21.1 adult model class animates the baby when it accepts its part tree,
 * otherwise, or when the adult animation sets absolute poses that do not fit the baby (cat, ocelot, fox, polar bear),
 * {@link BabyGenericModel} does.
 */
public final class BabyModels {
    private record Entry(ModelLayerLocation layer, Supplier<LayerDefinition> definition, Function<ModelPart, EntityModel<?>> adult) {
    }

    private static final Map<EntityType<?>, Entry> ENTRIES = new IdentityHashMap<>();
    private static final Map<EntityType<?>, EntityModel<?>> BAKED = new IdentityHashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES = new HashMap<>();
    public static final ModelLayerLocation CAT_COLLAR = layer("cat_baby_collar");
    public static final ModelLayerLocation SHEEP_WOOL = layer("sheep_baby_wool");
    public static final ModelLayerLocation DROWNED_OUTER = layer("drowned_baby_outer_layer");
    private static EntityModel<?> catCollar;
    private static EntityModel<?> sheepWool;
    private static EntityModel<?> drownedOuter;

    private BabyModels() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(TwentySixMod.id(name), "main");
    }

    private static void add(EntityType<?> type, String layer, Supplier<LayerDefinition> def, Function<ModelPart, EntityModel<?>> adult) {
        ENTRIES.put(type, new Entry(layer(layer), def, adult));
    }

    // Squids and dolphins have no babies in 1.21.1 (they are WaterAnimal), so their 26.x baby models are not used.
    static {
        CubeDeformation none = CubeDeformation.NONE;
        add(EntityType.PIG, "pig_baby", () -> BabyLayerDefinitions.pig_createBodyLayer(none), PigModel::new);
        add(EntityType.COW, "cow_baby", BabyLayerDefinitions::cow_createBodyLayer, CowModel::new);
        add(EntityType.MOOSHROOM, "cow_baby", BabyLayerDefinitions::cow_createBodyLayer, CowModel::new);
        add(EntityType.CHICKEN, "chicken_baby", BabyLayerDefinitions::chicken_createBodyLayer, ChickenModel::new);
        add(EntityType.SHEEP, "sheep_baby", BabyLayerDefinitions::sheep_createBodyLayer, SheepModel::new);
        add(EntityType.WOLF, "wolf_baby", BabyLayerDefinitions::wolf_createBodyLayer, WolfModel::new);
        add(EntityType.CAT, "cat_baby", BabyLayerDefinitions::feline_createBabyLayer, BabyGenericModel::new);
        add(EntityType.OCELOT, "ocelot_baby", BabyLayerDefinitions::feline_createBabyLayer, BabyGenericModel::new);
        Supplier<LayerDefinition> horse = () -> LayerDefinition.create(BabyLayerDefinitions.horse_createBabyMesh(none), 64, 64);
        add(EntityType.HORSE, "horse_baby", horse, HorseModel::new);
        add(EntityType.SKELETON_HORSE, "skeleton_horse_baby", horse, HorseModel::new);
        add(EntityType.ZOMBIE_HORSE, "zombie_horse_baby", horse, HorseModel::new);
        add(EntityType.DONKEY, "donkey_baby", BabyLayerDefinitions::donkey_createBabyLayer, ChestedHorseModel::new);
        add(EntityType.MULE, "mule_baby", BabyLayerDefinitions::donkey_createBabyLayer, ChestedHorseModel::new);
        add(EntityType.LLAMA, "llama_baby", () -> BabyLayerDefinitions.llama_createBodyLayer(none), LlamaModel::new);
        add(EntityType.TRADER_LLAMA, "trader_llama_baby", () -> BabyLayerDefinitions.llama_createBodyLayer(none), LlamaModel::new);
        add(EntityType.PANDA, "panda_baby", BabyLayerDefinitions::panda_createBodyLayer, PandaModel::new);
        add(EntityType.POLAR_BEAR, "polar_bear_baby", BabyLayerDefinitions::polar_bear_createBodyLayer, BabyGenericModel::new);
        add(EntityType.RABBIT, "rabbit_baby", BabyLayerDefinitions::rabbit_createBodyLayer, RabbitModel::new);
        add(EntityType.FOX, "fox_baby", BabyLayerDefinitions::fox_createBodyLayer, BabyGenericModel::new);
        add(EntityType.GOAT, "goat_baby", BabyLayerDefinitions::goat_createBodyLayer, GoatModel::new);
        add(EntityType.HOGLIN, "hoglin_baby", BabyLayerDefinitions::hoglin_createBodyLayer, HoglinModel::new);
        add(EntityType.ZOGLIN, "zoglin_baby", BabyLayerDefinitions::hoglin_createBodyLayer, HoglinModel::new);
        add(EntityType.BEE, "bee_baby", BabyLayerDefinitions::bee_createBodyLayer, BeeModel::new);
        add(EntityType.STRIDER, "strider_baby", BabyLayerDefinitions::strider_createBodyLayer, StriderModel::new);
        add(EntityType.TURTLE, "turtle_baby", BabyLayerDefinitions::turtle_createBodyLayer, TurtleModel::new);
        add(EntityType.AXOLOTL, "axolotl_baby", BabyLayerDefinitions::axolotl_createBodyLayer, AxolotlModel::new);
        add(EntityType.CAMEL, "camel_baby", BabyLayerDefinitions::camel_createBodyLayer, CamelModel::new);
        add(EntityType.ARMADILLO, "armadillo_baby", BabyLayerDefinitions::armadillo_createBodyLayer, ArmadilloModel::new);
        add(EntityType.ZOMBIE, "zombie_baby", () -> BabyLayerDefinitions.zombie_createBodyLayer(none), ZombieModel::new);
        add(EntityType.HUSK, "husk_baby", () -> BabyLayerDefinitions.zombie_createBodyLayer(none), ZombieModel::new);
        add(EntityType.DROWNED, "drowned_baby", () -> BabyLayerDefinitions.drowned_createBodyLayer(none), DrownedModel::new);
        add(EntityType.PIGLIN, "piglin_baby", BabyLayerDefinitions::piglin_createBodyLayer, PiglinModel::new);
        add(EntityType.ZOMBIFIED_PIGLIN, "zombified_piglin_baby", BabyLayerDefinitions::zombified_piglin_createBodyLayer, PiglinModel::new);
        add(EntityType.VILLAGER, "villager_baby", () -> LayerDefinition.create(BabyLayerDefinitions.villager_createBodyModel(), 64, 64),
                VillagerModel::new);
        add(EntityType.ZOMBIE_VILLAGER, "zombie_villager_baby", BabyLayerDefinitions::zombie_villager_createBodyLayer, ZombieVillagerModel::new);
    }

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BabyModels::onRegisterLayers);
        modEventBus.addListener(BabyModels::onAddLayers);
    }

    private static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        // Deep Freeze frostbite: 26.x BabyFrostbiteModel is the baby zombie model.
        add(fr.frostbreker.twentysix.deepfreeze.init.ModEntities.FROSTBITE.get(), "frostbite_baby",
                () -> BabyLayerDefinitions.zombie_createBodyLayer(CubeDeformation.NONE), ZombieModel::new);
        Map<ModelLayerLocation, Supplier<LayerDefinition>> seen = new HashMap<>();
        ENTRIES.values().forEach(e -> seen.putIfAbsent(e.layer(), e.definition()));
        seen.forEach(event::registerLayerDefinition);
        event.registerLayerDefinition(CAT_COLLAR, BabyLayerDefinitions::feline_createBabyLayer);
        event.registerLayerDefinition(SHEEP_WOOL, BabyLayerDefinitions::sheep_createBodyLayer);
        event.registerLayerDefinition(DROWNED_OUTER, () -> BabyLayerDefinitions.drowned_createBodyLayer(new CubeDeformation(0.25F)));
    }

    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        BAKED.clear();
        TEXTURES.clear();
        ENTRIES.forEach((type, entry) -> BAKED.put(type, bake(event.getEntityModels().bakeLayer(entry.layer()), entry.adult(), type)));
        catCollar = new BabyGenericModel<>(event.getEntityModels().bakeLayer(CAT_COLLAR));
        sheepWool = bake(event.getEntityModels().bakeLayer(SHEEP_WOOL), SheepModel::new, EntityType.SHEEP);
        drownedOuter = bake(event.getEntityModels().bakeLayer(DROWNED_OUTER), DrownedModel::new, EntityType.DROWNED);
    }

    private static EntityModel<?> bake(ModelPart part, Function<ModelPart, EntityModel<?>> adult, EntityType<?> type) {
        try {
            return adult.apply(part);
        } catch (RuntimeException e) {
            TwentySixMod.LOGGER.debug("Baby model of {}: generic animation ({})", EntityType.getKey(type), e.getMessage());
            return new BabyGenericModel<>(part);
        }
    }

    public static boolean active(LivingEntity entity) {
        if (!entity.isBaby() || !ENTRIES.containsKey(entity.getType()) || !TinyTakeoverModule.enabled()
                || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_MODELS, true)) {
            return false;
        }
        try {
            return !TwentySixConfig.TT_BABY_MODEL_BLACKLIST.get().contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        } catch (IllegalStateException e) {
            return true;
        }
    }

    /** True for a baby model baked by this class (an adult model class holding 26.x baby parts). */
    public static boolean isBabyModel(Object model) {
        return model instanceof EntityModel<?> m && (m == drownedOuter || BAKED.containsValue(m));
    }

    public static java.util.Set<EntityType<?>> types() {
        return java.util.Collections.unmodifiableSet(ENTRIES.keySet());
    }

    /** Model class used for each baby (debug). */
    public static Map<String, String> describe() {
        Map<String, String> out = new java.util.TreeMap<>();
        BAKED.forEach((type, model) -> out.put(EntityType.getKey(type).getPath(), model.getClass().getSimpleName()));
        return out;
    }

    public static EntityModel<?> model(EntityType<?> type) {
        return BAKED.get(type);
    }

    private static int rendering;

    /** Called by the renderer mixin around the drawing of a baby that uses its 26.x model. */
    public static void beginRendering() {
        rendering++;
    }

    public static void endRendering() {
        rendering = Math.max(0, rendering - 1);
    }

    /** True while a baby is drawn with its 26.x model (textures are then swapped to the baby ones). */
    public static boolean rendering() {
        return rendering > 0;
    }

    /** Baby model a layer should draw in place of its adult copy model, chosen by the layer texture; null hides the layer. */
    public static EntityModel<?> layerModel(ResourceLocation texture) {
        String path = texture.getPath();
        if (path.endsWith("sheep/sheep_fur.png")) {
            return sheepWool;
        } else if (path.endsWith("zombie/drowned_outer_layer.png")) {
            return drownedOuter;
        } else if (path.endsWith("cat/cat_collar.png")) {
            return catCollar;
        }
        return null;
    }

    public static boolean isLayerModel(EntityModel<?> model) {
        return model != null && (model == sheepWool || model == drownedOuter || model == catCollar);
    }

    /** Texture used while a 26.x baby is drawn: the baby texture when the mod has one, else the given texture. */
    public static ResourceLocation swapTexture(ResourceLocation texture) {
        if (rendering > 0 && texture != null && ("minecraft".equals(texture.getNamespace())
                || TwentySixMod.MOD_ID.equals(texture.getNamespace()))) {
            ResourceLocation baby = babyTexture(texture);
            return baby != null ? baby : texture;
        }
        return texture;
    }

    public static EntityModel<?> catCollar() {
        return catCollar;
    }

    public static EntityModel<?> sheepWool() {
        return sheepWool;
    }

    public static EntityModel<?> drownedOuter() {
        return drownedOuter;
    }

    /** 26.x baby texture of a 1.21.1 adult texture, or null when the mod has none. */
    public static ResourceLocation babyTexture(ResourceLocation adult) {
        return TEXTURES.computeIfAbsent(adult, BabyModels::findBabyTexture) == MISSING ? null : TEXTURES.get(adult);
    }

    private static final ResourceLocation MISSING = TwentySixMod.id("missing");

    private static ResourceLocation findBabyTexture(ResourceLocation adult) {
        String path = adult.getPath();
        if (!path.startsWith("textures/entity/") || !path.endsWith(".png")) {
            return MISSING;
        }
        String p = path.substring("textures/entity/".length(), path.length() - 4);
        String baby = switch (p) {
            case "chicken" -> "chicken/chicken_temperate_baby";
            case "cow/cow" -> "cow/cow_temperate_baby";
            case "cow/red_mooshroom" -> "cow/mooshroom_red_baby";
            case "cow/brown_mooshroom" -> "cow/mooshroom_brown_baby";
            case "pig/pig" -> "pig/pig_temperate_baby";
            case "turtle/big_sea_turtle" -> "turtle/turtle_baby";
            case "sheep/sheep_fur" -> "sheep/sheep_wool_baby";
            case "llama/decor/trader_llama" -> "equipment/llama_body/trader_llama_baby";
            case "fox/snow_fox" -> "fox/fox_snow_baby";
            case "fox/snow_fox_sleep" -> "fox/fox_snow_sleep_baby";
            case "cat/ocelot", "cat/cat_collar" -> p + "_baby";
            default -> {
                if (p.startsWith("villager/type/") || p.startsWith("zombie_villager/type/")) {
                    yield p.replace("/type/", "/baby/");
                } else if (p.startsWith("cat/")) {
                    yield "cat/cat_" + p.substring(4) + "_baby";
                } else if (p.startsWith("llama/")) {
                    yield "llama/llama_" + p.substring(6) + "_baby";
                } else if (p.startsWith("rabbit/")) {
                    yield "rabbit/rabbit_" + p.substring(7) + "_baby";
                }
                yield p + "_baby";
            }
        };
        ResourceLocation loc = TwentySixMod.id("textures/entity/" + baby + ".png");
        return Minecraft.getInstance().getResourceManager().getResource(loc).isPresent() ? loc : MISSING;
    }
}
