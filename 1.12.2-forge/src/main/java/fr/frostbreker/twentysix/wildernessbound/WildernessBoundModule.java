package fr.frostbreker.twentysix.wildernessbound;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.block.PottedPlantBlock;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.J8;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarHangingSignBlock;
import fr.frostbreker.twentysix.wildernessbound.block.PoplarSignBlock;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import fr.frostbreker.twentysix.wildernessbound.init.WBParticles;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import fr.frostbreker.twentysix.wildernessbound.item.PoplarBoatItem;
import fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;

/**
 * Wilderness Bound (Minecraft Java 26.3) module.
 */
public final class WildernessBoundModule {
    /** FrostBackportLib feature gating the recipes and Creative entries of this module. */
    public static final String FEATURE = "twentysix:wilderness_bound";
    /** Feature of the stew recipes (config enableStewChanges). */
    public static final String STEWS_FEATURE = "twentysix:wilderness_bound_stews";

    private WildernessBoundModule() {
    }

    public static boolean enabled() {
        return TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true);
    }

    public static void init() {
        WBSounds.register();
        DappledForest.register();
        WBEntities.register();
        MinecraftForge.EVENT_BUS.register(WildernessBoundEvents.class);
        WBParticles.register();
        WBBlocks.register();
        WBItems.register();
        BackportCapabilities.registerFeature(FEATURE, WildernessBoundModule::enabled);
        BackportCapabilities.registerFeature(STEWS_FEATURE,
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_STEW_CHANGES, true));
    }

    /** 01 §1.4: flammability; 02 §2.1: flower pot. */
    public static void setup() {
        PoplarBoatItem.registerDispenseBehaviors();
        MinecraftForge.EVENT_BUS.register(PottedPlantBlock.class);
        GameRegistry.registerTileEntity(PoplarSignBlock.SignTile.class, TwentySixMod.id("poplar_sign"));
        GameRegistry.registerTileEntity(PoplarHangingSignBlock.Tile.class, TwentySixMod.id("poplar_hanging_sign"));
        BlockFire fire = Blocks.FIRE;
        for (var b : J8.listOf(WBBlocks.POPLAR_PLANKS, WBBlocks.POPLAR_SLAB, WBBlocks.POPLAR_STAIRS, WBBlocks.POPLAR_FENCE,
                WBBlocks.POPLAR_FENCE_GATE)) {
            fire.setFireInfo(b.get(), 5, 20);
        }
        for (var b : J8.listOf(WBBlocks.POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.POPLAR_WOOD, WBBlocks.STRIPPED_POPLAR_WOOD)) {
            fire.setFireInfo(b.get(), 5, 5);
        }
        for (var b : J8.listOf(WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES, WBBlocks.YELLOW_POPLAR_LEAVES)) {
            fire.setFireInfo(b.get(), 30, 60);
        }
        fire.setFireInfo(WBBlocks.RED_SHRUB.get(), 60, 100);
        fire.setFireInfo(WBBlocks.STRAW_BED.get(), 30, 60);
        for (EnumDyeColor color : EnumDyeColor.values()) {
            fire.setFireInfo(WBBlocks.WOOL_STAIRS.get(color).get(), 30, 60);
            fire.setFireInfo(WBBlocks.WOOL_SLABS.get(color).get(), 30, 60);
        }
    }

    /** Entries of the TwentySix tab. */
    /** 07 §4: order of the Wilderness Bound section of the TwentySix tab. */
    public static void fillCreativeTab(TabOutput output) {
        for (DeferredHolder<Block, ?> block : J8.<DeferredHolder<Block, ?>>listOf(WBBlocks.POPLAR_LOG, WBBlocks.POPLAR_WOOD,
                WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_WOOD, WBBlocks.POPLAR_PLANKS, WBBlocks.POPLAR_STAIRS,
                WBBlocks.POPLAR_SLAB, WBBlocks.POPLAR_FENCE, WBBlocks.POPLAR_FENCE_GATE, WBBlocks.POPLAR_DOOR, WBBlocks.POPLAR_TRAPDOOR,
                WBBlocks.POPLAR_PRESSURE_PLATE, WBBlocks.POPLAR_BUTTON, WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES,
                WBBlocks.YELLOW_POPLAR_LEAVES, WBBlocks.POPLAR_SAPLING, WBBlocks.RED_SHRUB, WBBlocks.SHELF_MUSHROOM)) {
            // Not Item.getItemFromBlock: the game does not link a door to its item.
            add(output, ForgeRegistries.ITEMS.getValue(block.get().getRegistryName()));
            if (block == WBBlocks.POPLAR_BUTTON) {
                add(output, WBItems.POPLAR_SIGN.get());
                add(output, WBItems.POPLAR_HANGING_SIGN.get());
            }
        }
        add(output, WBItems.STRAW_BED.get());
        WBItems.CUSHIONS.values().forEach(item -> add(output, item.get()));
        WBBlocks.WOOL_STAIRS.values().forEach(block -> add(output, Item.getItemFromBlock(block.get())));
        WBBlocks.WOOL_SLABS.values().forEach(block -> add(output, Item.getItemFromBlock(block.get())));
        WBBlocks.CONCRETE_STAIRS.values().forEach(block -> add(output, Item.getItemFromBlock(block.get())));
        WBBlocks.CONCRETE_SLABS.values().forEach(block -> add(output, Item.getItemFromBlock(block.get())));
        add(output, WBItems.POPLAR_BOAT.get());
        add(output, WBItems.POPLAR_CHEST_BOAT.get());
    }

    private static void add(TabOutput output, Item item) {
        TabOutput.acceptIfFeatureEnabled(output, item, FEATURE);
    }
}
