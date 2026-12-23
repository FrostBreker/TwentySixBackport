package fr.frostbreker.twentysix.common;

import fr.frostbreker.twentysix.common.compat.J8;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * twentysix-common.toml: one section per drop module. Registry entries are never toggled
 * (world safety); only recipes, loot, world generation, spawns and Creative visibility are.
 */
public final class TwentySixConfig {
    public static final ForgeConfigSpec SPEC;

    // [deepFreeze]
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_RECIPES;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_ICE_CAVES;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_CREVASSES;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_STRAY_EXTRA_BIOMES;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_FROSTBITE;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_ZOMBIE_FREEZE_CONVERSION;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_HUSK_DROWNED_FREEZE_CONVERSION;
    public static final ForgeConfigSpec.BooleanValue DF_LEATHER_BLOCKS_SKELETON_CONVERSION;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_BRITTLE_ICE_FROM_BLUE_ICE;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_ICE_BLOCK_SOUNDS;
    public static final ForgeConfigSpec.BooleanValue DF_SHOW_CHISELED_SOULSHALE_IN_CREATIVE;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_JUKEBOX_PLAYLIST;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_LOOT_CHANGES;
    public static final ForgeConfigSpec.BooleanValue DF_ENABLE_VANILLA_TWEAKS;

    // [chaosCubed]
    public static final ForgeConfigSpec.BooleanValue CC_ENABLED;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_SULFUR_CAVES;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_SULFUR_SPRINGS;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_SULFUR_CUBE;
    public static final ForgeConfigSpec.BooleanValue CC_SULFUR_CUBE_ABSORBS_DROPPED_BLOCKS;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_GEYSERS;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_BED_BOUNCE_CHANGE;
    public static final ForgeConfigSpec.BooleanValue CC_ENABLE_LOOT_CHANGES;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLED;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_DAPPLED_FOREST;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_ABANDONED_CAMPS;
    public static final ForgeConfigSpec.IntValue WB_ABANDONED_CAMP_SPACING;
    public static final ForgeConfigSpec.IntValue WB_ABANDONED_CAMP_SEPARATION;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_STRAW_BED_RULES;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_TRADE_CHANGES;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_STEW_CHANGES;
    public static final ForgeConfigSpec.BooleanValue WB_ENABLE_LEAF_PARTICLES;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_GOLDEN_DANDELION;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_SOUND_VARIANTS;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_BABY_SOUNDS;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_TRUMPET;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_NAME_TAG_CHANGES;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_STONECUTTER_RECIPES;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_MOB_BEHAVIOUR_CHANGES;
    public static final ForgeConfigSpec.BooleanValue TT_ENABLE_BABY_MODELS;
    public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> TT_BABY_MODEL_BLACKLIST;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Deep Freeze (26.4) module").push("deepFreeze");
        DF_ENABLE_RECIPES = b.comment("Crafting and stonecutting recipes of the Deep Freeze blocks, and their Creative tab entries.")
                .define("enableRecipes", true);
        DF_ENABLE_ICE_CAVES = b.comment("Generate the Ice Caves biome in new chunks.").define("enableIceCaves", true);
        DF_ENABLE_CREVASSES = b.comment("Generate crevasses in new chunks.").define("enableCrevasses", true);
        DF_ENABLE_STRAY_EXTRA_BIOMES = b.comment("Strays also spawn in the six extra cold biomes of 26.4.").define("enableStrayExtraBiomes", true);
        DF_ENABLE_FROSTBITE = b.comment("Natural spawns of the Frostbite (the entity stays registered).").define("enableFrostbite", true);
        DF_ENABLE_ZOMBIE_FREEZE_CONVERSION = b.comment("A zombie freezing in powder snow turns into a Frostbite.").define("enableZombieFreezeConversion", true);
        DF_ENABLE_HUSK_DROWNED_FREEZE_CONVERSION = b.comment("A husk or drowned freezing in powder snow turns into a zombie.").define("enableHuskDrownedFreezeConversion", true);
        DF_LEATHER_BLOCKS_SKELETON_CONVERSION = b.comment("Leather armor stops a skeleton from turning into a stray in powder snow.").define("leatherBlocksSkeletonConversion", true);
        DF_ENABLE_BRITTLE_ICE_FROM_BLUE_ICE = b.comment("Water next to blue ice turns into brittle ice.").define("enableBrittleIceFromBlueIce", true);
        DF_ENABLE_ICE_BLOCK_SOUNDS = b.comment("New sounds of ice, packed ice, blue ice and frosted ice, and the ambient sound of ice.").define("enableIceBlockSounds", true);
        DF_SHOW_CHISELED_SOULSHALE_IN_CREATIVE = b.comment("Chiseled soulshale is command-only in vanilla 26.4: hidden from the Creative tab unless true.").define("showChiseledSoulshaleInCreative", false);
        DF_ENABLE_JUKEBOX_PLAYLIST = b.comment("A jukebox with a chest on top plays the discs of the chest one after another.").define("enableJukeboxPlaylist", true);
        DF_ENABLE_LOOT_CHANGES = b.comment("Flurry disc in igloo chests, chiseled soulshale in Ancient City chests.").define("enableLootChanges", true);
        DF_ENABLE_VANILLA_TWEAKS = b.comment("Snow on packed ice, mushrooms on any full face, snowballs knock players back.").define("enableVanillaTweaks", true);
        b.pop();

        b.comment("Chaos Cubed (26.2) module").push("chaosCubed");
        CC_ENABLED = b.comment("Module switch: recipes, loot, generation, spawns and Creative entries (blocks and entities stay registered).")
                .define("enabled", true);
        CC_ENABLE_SULFUR_CAVES = b.comment("Generate the Sulfur Caves biome in new chunks.").define("enableSulfurCaves", true);
        CC_ENABLE_SULFUR_SPRINGS = b.comment("Sulfur springs on the surface above the Sulfur Caves.").define("enableSulfurSprings", true);
        CC_ENABLE_SULFUR_CUBE = b.comment("Natural spawns of the Sulfur Cube (spawn egg and bucket always work).").define("enableSulfurCube", true);
        CC_SULFUR_CUBE_ABSORBS_DROPPED_BLOCKS = b.comment("A Sulfur Cube swallows block items on the ground (also needs the mobGriefing rule).")
                .define("sulfurCubeAbsorbsDroppedBlocks", true);
        CC_ENABLE_GEYSERS = b.comment("Geyser eruptions of potent sulfur (the noxious gas stays).").define("enableGeysers", true);
        CC_ENABLE_BED_BOUNCE_CHANGE = b.comment("Beds bounce back 0.75 of the impact speed (26.2), instead of 0.66.").define("enableBedBounceChange", true);
        CC_ENABLE_LOOT_CHANGES = b.comment("Bounce disc in Sulfur Caves mineshafts, sulfur spikes sold by the Wandering Trader.").define("enableLootChanges", true);
        b.pop();

        b.comment("Wilderness Bound (26.3) module").push("wildernessBound");
        WB_ENABLED = b.comment("Module switch: recipes, loot, generation, trades and Creative entries (blocks and entities stay registered).")
                .define("enabled", true);
        WB_ENABLE_DAPPLED_FOREST = b.comment("Generate the Dappled Forest biome in new chunks.").define("enableDappledForest", true);
        WB_ENABLE_ABANDONED_CAMPS = b.comment("Generate abandoned camps in new chunks.").define("enableAbandonedCamps", true);
        WB_ABANDONED_CAMP_SPACING = b.comment("Grid spacing of abandoned camps, in chunks (vanilla 37). Applies to new worlds.")
                .defineInRange("abandonedCampSpacing", 37, 2, 4096);
        WB_ABANDONED_CAMP_SEPARATION = b.comment("Minimum separation of abandoned camps, in chunks (vanilla 8, less than the spacing).")
                .defineInRange("abandonedCampSeparation", 8, 1, 4095);
        WB_ENABLE_STRAW_BED_RULES = b.comment("A straw bed does not set the spawn point. If false, it still breaks when the player gets up.")
                .define("enableStrawBedRules", true);
        WB_ENABLE_TRADE_CHANGES = b.comment("Poplar logs, poplar saplings and shelf mushrooms sold by the Wandering Trader.").define("enableTradeChanges", true);
        WB_ENABLE_STEW_CHANGES = b.comment("Stews with the shelf mushroom.").define("enableStewChanges", true);
        WB_ENABLE_LEAF_PARTICLES = b.comment("Falling leaf particles of poplar leaves (client).").define("enableLeafParticles", true);
        b.pop();

        b.comment("Tiny Takeover (26.1) module").push("tinyTakeover");
        TT_ENABLED = b.comment("Module switch: recipes, trades, sounds, behaviours and Creative entries (blocks stay registered).")
                .define("enabled", true);
        TT_ENABLE_GOLDEN_DANDELION = b.comment("Golden dandelion recipes, trade and age lock of baby mobs.").define("enableGoldenDandelion", true);
        TT_ENABLE_SOUND_VARIANTS = b.comment("Random sound variants of pigs, cows, chickens and cats.").define("enableSoundVariants", true);
        TT_ENABLE_BABY_SOUNDS = b.comment("Own sounds of kittens, chicks, foals, piglets and puppies.").define("enableBabySounds", true);
        TT_ENABLE_TRUMPET = b.comment("Trumpet instrument of note blocks placed on copper.").define("enableTrumpet", true);
        TT_ENABLE_NAME_TAG_CHANGES = b.comment("Name tag recipe, loot and trade changes (librarian sells candles instead).")
                .define("enableNameTagChanges", true);
        TT_ENABLE_STONECUTTER_RECIPES = b.comment("Stonecutter recipes from deepslate and stone.").define("enableStonecutterRecipes", true);
        TT_ENABLE_MOB_BEHAVIOUR_CHANGES = b.comment("Undead horses do not panic nor grow up, baby polar bears do not attack foxes, "
                + "striders riding a warm strider stay warm.").define("enableMobBehaviourChanges", true);
        TT_ENABLE_BABY_MODELS = b.comment("(Client) New models and textures of baby mobs.").define("enableBabyModels", true);
        TT_BABY_MODEL_BLACKLIST = b.comment("(Client) Entity ids that keep the old baby model, e.g. [\"minecraft:pig\"].")
                .defineListAllowEmpty(J8.listOf("babyModelBlacklist"), () -> J8.listOf(), o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private TwentySixConfig() {
    }

    /**
     * Reads a value, or returns the fallback when the config is not loaded yet.
     */
    public static boolean get(ForgeConfigSpec.BooleanValue value, boolean fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }

    /**
     * Reads an int value, or returns the fallback when the config is not loaded yet.
     */
    public static int get(ForgeConfigSpec.IntValue value, int fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }
}
