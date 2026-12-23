package fr.frostbreker.twentysix.common;

import net.minecraftforge.fml.common.registry.ForgeRegistries;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.DeferredBlock;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraftforge.oredict.OreDictionary;

/** Ore dictionary names: the ones of the game for the poplar set, and the groups that the recipes use. */
public final class OreNames {
    private static boolean done;

    private OreNames() {
    }

    public static void register() {
        if (done) {
            return;
        }
        done = true;
        add("logWood", WBBlocks.POPLAR_LOG, WBBlocks.POPLAR_WOOD, WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_WOOD);
        add("twentysixPoplarLog", WBBlocks.POPLAR_LOG, WBBlocks.POPLAR_WOOD, WBBlocks.STRIPPED_POPLAR_LOG, WBBlocks.STRIPPED_POPLAR_WOOD);
        add("plankWood", WBBlocks.POPLAR_PLANKS);
        add("slabWood", WBBlocks.POPLAR_SLAB);
        add("stairWood", WBBlocks.POPLAR_STAIRS);
        add("fenceWood", WBBlocks.POPLAR_FENCE);
        add("fenceGateWood", WBBlocks.POPLAR_FENCE_GATE);
        OreDictionary.registerOre("doorWood", ForgeRegistries.ITEMS.getValue(WBBlocks.POPLAR_DOOR.get().getRegistryName()));
        add("treeSapling", WBBlocks.POPLAR_SAPLING);
        add("treeLeaves", WBBlocks.RED_POPLAR_LEAVES, WBBlocks.ORANGE_POPLAR_LEAVES, WBBlocks.YELLOW_POPLAR_LEAVES);
        add("twentysixCalcite", ModBlocks.CALCITE);
        Item calcite = C.optionalItem("cavesandcliffs:calcite");
        if (calcite != null) {
            OreDictionary.registerOre("twentysixCalcite", calcite);
        }
        add("twentysixMushroom", WBBlocks.SHELF_MUSHROOM);
        OreDictionary.registerOre("twentysixMushroom", Blocks.BROWN_MUSHROOM);
        OreDictionary.registerOre("twentysixMushroom", Blocks.RED_MUSHROOM);
        OreDictionary.registerOre("twentysixMetalNugget", Items.IRON_NUGGET);
        OreDictionary.registerOre("twentysixMetalNugget", Items.GOLD_NUGGET);
    }

    @SafeVarargs
    private static void add(String name, DeferredBlock<? extends Block>... blocks) {
        for (DeferredBlock<? extends Block> block : blocks) {
            OreDictionary.registerOre(name, block.toStack());
        }
    }
}
