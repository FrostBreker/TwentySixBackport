package fr.frostbreker.twentysix.tinytakeover.client.baby;

import java.util.IdentityHashMap;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.client.model.CubeDeformation;
import fr.frostbreker.twentysix.client.model.LayerDefinition;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.entity.Frostbite;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityPolarBear;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityDonkey;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityMule;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.passive.EntityZombieHorse;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;

/** Models and textures of the 26.x babies, by class of mob. */
@SideOnly(Side.CLIENT)
public final class BabyModels {
    private static final Map<Class<?>, ModelBase> MODELS = new IdentityHashMap<>();
    private static final Map<ResourceLocation, Optional<ResourceLocation>> TEXTURES = new HashMap<>();
    private static ModelBase sheepWool;

    private BabyModels() {
    }

    /** Builds the models when the first baby is drawn. */
    private static void bake() {
        CubeDeformation none = CubeDeformation.NONE;
        ModelBase cow = new BabyGenericModel(BabyLayerDefinitions.cow_createBodyLayer().bakeRoot());
        ModelBase horse = new BabyGenericModel(LayerDefinition.create(BabyLayerDefinitions.horse_createBabyMesh(none), 64, 64).bakeRoot());
        ModelBase donkey = new BabyGenericModel(BabyLayerDefinitions.donkey_createBabyLayer().bakeRoot());
        ModelBase zombie = new BabyHumanoidModel(BabyLayerDefinitions.zombie_createBodyLayer(none).bakeRoot());
        MODELS.put(EntityPig.class, new BabyGenericModel(BabyLayerDefinitions.pig_createBodyLayer(none).bakeRoot()));
        MODELS.put(EntityCow.class, cow);
        MODELS.put(EntityMooshroom.class, cow);
        MODELS.put(EntityChicken.class, new BabyGenericModel(BabyLayerDefinitions.chicken_createBodyLayer().bakeRoot()));
        MODELS.put(EntitySheep.class, new BabyGenericModel(BabyLayerDefinitions.sheep_createBodyLayer().bakeRoot()));
        MODELS.put(EntityWolf.class, new BabyGenericModel(BabyLayerDefinitions.wolf_createBodyLayer().bakeRoot()));
        MODELS.put(EntityOcelot.class, new BabyGenericModel(BabyLayerDefinitions.feline_createBabyLayer().bakeRoot()));
        MODELS.put(EntityHorse.class, horse);
        MODELS.put(EntitySkeletonHorse.class, horse);
        MODELS.put(EntityZombieHorse.class, horse);
        MODELS.put(EntityDonkey.class, donkey);
        MODELS.put(EntityMule.class, donkey);
        MODELS.put(EntityLlama.class, new BabyGenericModel(BabyLayerDefinitions.llama_createBodyLayer(none).bakeRoot()));
        MODELS.put(EntityPolarBear.class, new BabyGenericModel(BabyLayerDefinitions.polar_bear_createBodyLayer().bakeRoot()));
        MODELS.put(EntityRabbit.class, new BabyGenericModel(BabyLayerDefinitions.rabbit_createBodyLayer().bakeRoot()));
        MODELS.put(EntityVillager.class, new BabyGenericModel(LayerDefinition.create(BabyLayerDefinitions.villager_createBodyModel(), 64, 64).bakeRoot()));
        MODELS.put(EntityZombie.class, zombie);
        MODELS.put(EntityHusk.class, zombie);
        MODELS.put(Frostbite.class, zombie);
        MODELS.put(EntityZombieVillager.class, new BabyHumanoidModel(BabyLayerDefinitions.zombie_villager_createBodyLayer().bakeRoot()));
        MODELS.put(EntityPigZombie.class, new BabyHumanoidModel(BabyLayerDefinitions.zombified_piglin_createBodyLayer().bakeRoot()));
        sheepWool = new BabyGenericModel(BabyLayerDefinitions.sheep_createBodyLayer().bakeRoot());
    }

    public static Set<Class<?>> types() {
        if (MODELS.isEmpty()) {
            bake();
        }
        return Collections.unmodifiableSet(MODELS.keySet());
    }

    /** The model of this baby; null when the vanilla one is kept. */
    public static @Nullable ModelBase model(EntityLivingBase entity) {
        if (!entity.isChild() || !TinyTakeoverModule.enabled() || !TwentySixConfig.get(TwentySixConfig.TT_ENABLE_BABY_MODELS, true)) {
            return null;
        }
        if (MODELS.isEmpty()) {
            bake();
        }
        ModelBase model = MODELS.get(entity.getClass());
        return model == null || TwentySixConfig.TT_BABY_MODEL_BLACKLIST.get().contains(String.valueOf(EntityList.getKey(entity))) ? null : model;
    }

    public static ModelBase sheepWool() {
        return sheepWool;
    }

    /** 26.x baby texture of an adult texture, or null when the mod has none. */
    public static @Nullable ResourceLocation texture(EntityLivingBase entity, @Nullable ResourceLocation adult) {
        if (entity instanceof EntityHorse horse) {
            // The adult texture is made of layers.
            String[] colors = {"white", "creamy", "chestnut", "brown", "black", "gray", "darkbrown"};
            return baby("horse/horse_" + colors[(horse.getHorseVariant() & 255) % colors.length] + "_baby");
        }
        return adult == null ? null : TEXTURES.computeIfAbsent(adult, a -> Optional.ofNullable(findBabyTexture(a))).orElse(null);
    }

    public static ResourceLocation baby(String name) {
        return TwentySixMod.id("textures/entity/" + name + ".png");
    }

    private static @Nullable ResourceLocation findBabyTexture(ResourceLocation adult) {
        String path = adult.getPath();
        if (!path.startsWith("textures/entity/") || !path.endsWith(".png")) {
            return null;
        }
        String p = path.substring("textures/entity/".length(), path.length() - 4);
        String baby = switch (p) {
            case "chicken" -> "chicken/chicken_temperate_baby";
            case "cow/cow" -> "cow/cow_temperate_baby";
            case "cow/mooshroom" -> "cow/mooshroom_red_baby";
            case "pig/pig" -> "pig/pig_temperate_baby";
            case "cat/ocelot" -> "cat/ocelot_baby";
            case "zombie_pigman" -> "piglin/zombified_piglin_baby";
            default -> {
                if (p.startsWith("villager/")) {
                    yield "villager/villager_baby";
                } else if (p.startsWith("zombie_villager/")) {
                    yield "zombie_villager/zombie_villager_baby";
                } else if (p.startsWith("cat/")) {
                    yield "cat/cat_" + p.substring(4) + "_baby";
                } else if (p.startsWith("rabbit/")) {
                    yield "rabbit/rabbit_" + p.substring(7) + "_baby";
                }
                yield p + "_baby";
            }
        };
        ResourceLocation location = baby(baby);
        try {
            Minecraft.getMinecraft().getResourceManager().getResource(location).close();
            return location;
        } catch (IOException e) {
            return null;
        }
    }
}
