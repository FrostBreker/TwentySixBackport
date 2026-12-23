package fr.frostbreker.twentysix.wildernessbound;

import net.minecraft.world.level.block.Block;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import fr.frostbreker.twentysix.common.CreativeTabs;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.client.WildernessBoundClient;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import fr.frostbreker.twentysix.wildernessbound.init.WBParticles;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import fr.frostbreker.twentysix.wildernessbound.init.WBStats;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import net.minecraft.world.level.ItemLike;
import java.util.ArrayList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;

import java.util.ArrayList;
import java.util.List;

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

    public static void init(IEventBus modEventBus) {
        WBSounds.register(modEventBus);
        WBStats.register(modEventBus);
        WBEntities.register(modEventBus);
        fr.frostbreker.twentysix.wildernessbound.worldgen.WBWorldgen.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(WildernessBoundEvents.class);
        WBParticles.register(modEventBus);
        WBBlocks.register(modEventBus);
        WBItems.register(modEventBus);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            WildernessBoundClient.init(modEventBus);
        }
        modEventBus.addListener(WildernessBoundModule::onBuildCreativeTabs);
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(WildernessBoundModule::setup));
        BackportCapabilities.registerFeature(FEATURE, WildernessBoundModule::enabled);
        BackportCapabilities.registerFeature(STEWS_FEATURE,
                () -> enabled() && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_STEW_CHANGES, true));
    }

    /** The vanilla sign block entities accept the poplar signs. */
    private static void addSignBlocks() {
        addBlocks(BlockEntityType.SIGN, WBBlocks.POPLAR_SIGN.get(), WBBlocks.POPLAR_WALL_SIGN.get());
        addBlocks(BlockEntityType.HANGING_SIGN, WBBlocks.POPLAR_HANGING_SIGN.get(), WBBlocks.POPLAR_WALL_HANGING_SIGN.get());
    }

    private static void addBlocks(BlockEntityType<?> type, Block... blocks) {
        java.util.Set<Block> valid = new java.util.HashSet<>(type.validBlocks);
        valid.addAll(List.of(blocks));
        type.validBlocks = valid;
    }

    /** 01 §1.4: flammability; 02 §2.1: flower pot. */
    private static void setup() {
        addSignBlocks();
        fr.frostbreker.twentysix.wildernessbound.item.PoplarBoatItem.registerDispenseBehaviors();
        ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(WBBlocks.POPLAR_SAPLING.getId(), WBBlocks.POTTED_POPLAR_SAPLING);
        FireBlock fire = (FireBlock) Blocks.FIRE;
        for (var b : List.of(WBBlocks.POPLAR_PLANKS, WBBlocks.POPLAR_SLAB, WBBlocks.POPLAR_STAIRS, WBBlocks.POPLAR_FENCE,
                WBBlocks.POPLAR_FENCE_GATE)) {
            fire.setFlammable(b.get(), 5, 20);
        }
        for (var b : List.of(WBBlocks.POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.POPLAR_WOOD, WBBlocks.STRIPPED_POPLAR_WOOD)) {
            fire.setFlammable(b.get(), 5, 5);
        }
        for (var b : List.of(WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES, WBBlocks.YELLOW_POPLAR_LEAVES)) {
            fire.setFlammable(b.get(), 30, 60);
        }
        fire.setFlammable(WBBlocks.RED_SHRUB.get(), 60, 100);
        fire.setFlammable(WBBlocks.STRAW_BED.get(), 30, 60);
        for (DyeColor color : DyeColor.values()) {
            fire.setFlammable(WBBlocks.WOOL_STAIRS.get(color).get(), 30, 60);
            fire.setFlammable(WBBlocks.WOOL_SLABS.get(color).get(), 30, 60);
        }
    }

    /** Entries of the TwentySix tab. */
    /** 07 §4: order of the Wilderness Bound section of the TwentySix tab. */
    public static void fillCreativeTab(CreativeModeTab.Output output) {
        List<ItemLike> items = new ArrayList<>(List.of(WBBlocks.POPLAR_LOG, WBBlocks.POPLAR_WOOD, WBBlocks.STRIPPED_POPLAR_LOG,
                WBBlocks.STRIPPED_POPLAR_WOOD, WBBlocks.POPLAR_PLANKS, WBBlocks.POPLAR_STAIRS, WBBlocks.POPLAR_SLAB,
                WBBlocks.POPLAR_FENCE, WBBlocks.POPLAR_FENCE_GATE, WBBlocks.POPLAR_DOOR, WBBlocks.POPLAR_TRAPDOOR,
                WBBlocks.POPLAR_PRESSURE_PLATE, WBBlocks.POPLAR_BUTTON, WBItems.POPLAR_SIGN, WBItems.POPLAR_HANGING_SIGN,
                WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES, WBBlocks.YELLOW_POPLAR_LEAVES, WBBlocks.POPLAR_SAPLING,
                WBBlocks.RED_SHRUB, WBBlocks.SHELF_MUSHROOM, WBItems.STRAW_BED));
        items.addAll(WBItems.CUSHIONS.values());
        items.addAll(WBBlocks.WOOL_STAIRS.values());
        items.addAll(WBBlocks.WOOL_SLABS.values());
        items.addAll(WBBlocks.CONCRETE_STAIRS.values());
        items.addAll(WBBlocks.CONCRETE_SLABS.values());
        items.add(WBItems.POPLAR_BOAT);
        items.add(WBItems.POPLAR_CHEST_BOAT);
        for (ItemLike item : items) {
            CreativeVisibilityHelper.acceptIfFeatureEnabled(output, item.asItem(), FEATURE);
        }
    }

    /** Vanilla tabs (07 §5): wool stairs and slabs after each wool, concrete ones after each concrete. */
    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (CreativeVisibilityHelper.shouldHideUnavailable() && !BackportCapabilities.isFeatureEnabled(FEATURE)) {
            return;
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.CHERRY_BUTTON, List.of(WBBlocks.POPLAR_LOG, WBBlocks.POPLAR_WOOD,
                    WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_WOOD, WBBlocks.POPLAR_PLANKS, WBBlocks.POPLAR_STAIRS,
                    WBBlocks.POPLAR_SLAB, WBBlocks.POPLAR_FENCE, WBBlocks.POPLAR_FENCE_GATE, WBBlocks.POPLAR_DOOR,
                    WBBlocks.POPLAR_TRAPDOOR, WBBlocks.POPLAR_PRESSURE_PLATE, WBBlocks.POPLAR_BUTTON));
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.CHERRY_LOG, List.of(WBBlocks.POPLAR_LOG));
            CreativeTabs.insertAfter(event, Items.CHERRY_LEAVES, List.of(WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES,
                    WBBlocks.YELLOW_POPLAR_LEAVES));
            CreativeTabs.insertAfter(event, Items.CHERRY_SAPLING, List.of(WBBlocks.POPLAR_SAPLING));
            CreativeTabs.insertAfter(event, Items.DEAD_BUSH, List.of(WBBlocks.RED_SHRUB));
            CreativeTabs.insertAfter(event, Items.RED_MUSHROOM, List.of(WBBlocks.SHELF_MUSHROOM));
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            CreativeTabs.insertAfter(event, Items.CHERRY_HANGING_SIGN, List.of(WBItems.POPLAR_SIGN, WBItems.POPLAR_HANGING_SIGN));
            List<ItemLike> beds = new ArrayList<>(List.of(WBItems.STRAW_BED));
            beds.addAll(WBItems.CUSHIONS.values());
            CreativeTabs.insertAfter(event, Items.PINK_BED, beds);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            CreativeTabs.insertAfter(event, Items.CHERRY_CHEST_BOAT, List.of(WBItems.POPLAR_BOAT, WBItems.POPLAR_CHEST_BOAT));
        }
        if (event.getTabKey() == CreativeModeTabs.COLORED_BLOCKS) {
            for (DyeColor color : DyeColor.values()) {
                CreativeTabs.insertAfter(event, WBBlocks.vanillaItem(color + "_wool"),
                        List.of(WBBlocks.WOOL_STAIRS.get(color), WBBlocks.WOOL_SLABS.get(color)));
                CreativeTabs.insertAfter(event, WBBlocks.vanillaItem(color + "_concrete"),
                        List.of(WBBlocks.CONCRETE_STAIRS.get(color), WBBlocks.CONCRETE_SLABS.get(color)));
            }
        }
    }
}
