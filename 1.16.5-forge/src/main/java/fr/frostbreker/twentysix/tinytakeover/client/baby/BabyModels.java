package fr.frostbreker.twentysix.tinytakeover.client.baby;

import com.github.bsideup.jabel.Desugar;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.client.model.CubeDeformation;
import fr.frostbreker.twentysix.client.model.LayerDefinition;
import fr.frostbreker.twentysix.client.model.Part;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.DrownedModel;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.ZombieModel;
import net.minecraft.client.renderer.entity.model.ZombieVillagerModel;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Tiny Takeover 04: baby models and textures of 26.1. The 26.x baby geometry is baked for each mob; the
 * LivingEntityRenderer mixin swaps the renderer's model and texture while a baby is drawn (26.x
 * AdultAndBabyModelPair). The humanoid models of this version take the baby parts as their own; the other
 * models build their parts themselves, so {@link BabyGenericModel} animates those babies.
 */
public final class BabyModels {
    @Desugar
    private record Entry(Supplier<LayerDefinition> definition, Function<Part, EntityModel<?>> model) {
    }

    private static final Map<EntityType<?>, Entry> ENTRIES = new IdentityHashMap<>();
    private static final Map<EntityType<?>, EntityModel<?>> BAKED = new IdentityHashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES = new HashMap<>();
    private static EntityModel<?> catCollar;
    private static EntityModel<?> sheepWool;
    private static EntityModel<?> drownedOuter;

    private BabyModels() {
    }

    private static void add(EntityType<?> type, Supplier<LayerDefinition> definition, Function<Part, EntityModel<?>> model) {
        ENTRIES.put(type, new Entry(definition, model));
    }

    // Squids and dolphins have no babies in this version (they are WaterMobEntity), so their 26.x baby models are not used.
    static {
        CubeDeformation none = CubeDeformation.NONE;
        Supplier<LayerDefinition> horse = () -> LayerDefinition.create(BabyLayerDefinitions.horse_createBabyMesh(none), 64, 64);
        add(EntityType.PIG, () -> BabyLayerDefinitions.pig_createBodyLayer(none), BabyGenericModel::new);
        add(EntityType.COW, () -> BabyLayerDefinitions.cow_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.MOOSHROOM, () -> BabyLayerDefinitions.cow_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.CHICKEN, () -> BabyLayerDefinitions.chicken_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.SHEEP, () -> BabyLayerDefinitions.sheep_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.WOLF, () -> BabyLayerDefinitions.wolf_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.CAT, () -> BabyLayerDefinitions.feline_createBabyLayer(), BabyGenericModel::new);
        add(EntityType.OCELOT, () -> BabyLayerDefinitions.feline_createBabyLayer(), BabyGenericModel::new);
        add(EntityType.HORSE, horse, BabyGenericModel::new);
        add(EntityType.SKELETON_HORSE, horse, BabyGenericModel::new);
        add(EntityType.ZOMBIE_HORSE, horse, BabyGenericModel::new);
        add(EntityType.DONKEY, () -> BabyLayerDefinitions.donkey_createBabyLayer(), BabyGenericModel::new);
        add(EntityType.MULE, () -> BabyLayerDefinitions.donkey_createBabyLayer(), BabyGenericModel::new);
        add(EntityType.LLAMA, () -> BabyLayerDefinitions.llama_createBodyLayer(none), BabyGenericModel::new);
        add(EntityType.TRADER_LLAMA, () -> BabyLayerDefinitions.llama_createBodyLayer(none), BabyGenericModel::new);
        add(EntityType.PANDA, () -> BabyLayerDefinitions.panda_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.POLAR_BEAR, () -> BabyLayerDefinitions.polar_bear_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.RABBIT, () -> BabyLayerDefinitions.rabbit_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.FOX, () -> BabyLayerDefinitions.fox_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.HOGLIN, () -> BabyLayerDefinitions.hoglin_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.ZOGLIN, () -> BabyLayerDefinitions.hoglin_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.BEE, () -> BabyLayerDefinitions.bee_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.STRIDER, () -> BabyLayerDefinitions.strider_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.TURTLE, () -> BabyLayerDefinitions.turtle_createBodyLayer(), BabyGenericModel::new);
        add(EntityType.ZOMBIE, () -> BabyLayerDefinitions.zombie_createBodyLayer(none), BabyModels::zombie);
        add(EntityType.HUSK, () -> BabyLayerDefinitions.zombie_createBodyLayer(none), BabyModels::zombie);
        add(EntityType.DROWNED, () -> BabyLayerDefinitions.drowned_createBodyLayer(none), BabyModels::drowned);
        add(EntityType.PIGLIN, BabyLayerDefinitions::piglin_createBodyLayer, part -> humanoid(new BipedModel<>(0.0F), part));
        add(EntityType.ZOMBIFIED_PIGLIN, BabyLayerDefinitions::zombified_piglin_createBodyLayer, BabyModels::zombie);
        add(EntityType.VILLAGER, () -> LayerDefinition.create(BabyLayerDefinitions.villager_createBodyModel(), 64, 64), BabyVillagerModel::new);
        add(EntityType.ZOMBIE_VILLAGER, BabyLayerDefinitions::zombie_villager_createBodyLayer,
                part -> humanoid(new ZombieVillagerModel<>(0.0F, false), part));
    }

    private static EntityModel<?> zombie(Part root) {
        return humanoid(new ZombieModel<>(0.0F, false), root);
    }

    private static EntityModel<?> drowned(Part root) {
        return humanoid(new DrownedModel<>(0.0F, 0.0F, 64, 64), root);
    }

    /** Gives the baby parts to a humanoid model. */
    private static EntityModel<?> humanoid(BipedModel<?> model, Part root) {
        model.head = part(root, "head");
        model.hat = part(root, "hat");
        model.body = part(root, "body");
        model.rightArm = part(root, "right_arm");
        model.leftArm = part(root, "left_arm");
        model.rightLeg = part(root, "right_leg");
        model.leftLeg = part(root, "left_leg");
        return model;
    }

    /** A part of the root, or an empty one: a part that hangs from another part is drawn with its parent. */
    private static Part part(Part root, String name) {
        try {
            return root.getChild(name);
        } catch (IllegalArgumentException e) {
            return LayerDefinition.create(new fr.frostbreker.twentysix.client.model.MeshDefinition(), 64, 64).bakeRoot();
        }
    }

    /** Builds the models when the first baby is drawn: the entity renderers exist by then. */
    private static void bake() {
        if (!BAKED.isEmpty()) {
            return;
        }
        // Deep Freeze frostbite: 26.x BabyFrostbiteModel is the baby zombie model.
        add(fr.frostbreker.twentysix.deepfreeze.init.ModEntities.FROSTBITE.get(),
                () -> BabyLayerDefinitions.zombie_createBodyLayer(CubeDeformation.NONE), BabyModels::zombie);
        ENTRIES.forEach((type, entry) -> BAKED.put(type, entry.model().apply(entry.definition().get().bakeRoot())));
        catCollar = new BabyGenericModel<>(BabyLayerDefinitions.feline_createBabyLayer().bakeRoot());
        sheepWool = new BabyGenericModel<>(BabyLayerDefinitions.sheep_createBodyLayer().bakeRoot());
        drownedOuter = drowned(BabyLayerDefinitions.drowned_createBodyLayer(new CubeDeformation(0.25F)).bakeRoot());
    }

    public static boolean active(LivingEntity entity) {
        bake();
        if (!entity.isBaby() || !ENTRIES.containsKey(entity.getType()) || !TinyTakeoverModule.enabled()
                || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_MODELS, true)) {
            return false;
        }
        try {
            return !TwentySixConfig.TT_BABY_MODEL_BLACKLIST.get().contains(Registry.ENTITY_TYPE.getKey(entity.getType()).toString());
        } catch (IllegalStateException e) {
            return true;
        }
    }

    /** True for a baby model baked by this class (an adult model class holding 26.x baby parts). */
    public static boolean isBabyModel(Object model) {
        return model == drownedOuter && model != null || model instanceof EntityModel<?> m && BAKED.containsValue(m);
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
        return Minecraft.getInstance().getResourceManager().hasResource(loc) ? loc : MISSING;
    }
}
