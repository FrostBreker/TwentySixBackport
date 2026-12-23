package fr.frostbreker.twentysix.common;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The "TwentySix Backport" Creative tab, sorted by module. Before 1.19.3 an item belongs to one tab only, so the items are
 * not in the vanilla tabs (they are found in the search tab).
 */
public final class TwentySixCreativeTab {
    public static final CreativeModeTab MAIN = new CreativeModeTab(TwentySixMod.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModBlocks.PACKED_ICE_BRICKS.get());
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> items) {
            TabOutput output = new TabOutput(items);
            DeepFreezeModule.fillCreativeTab(output);
            ChaosCubedModule.fillCreativeTab(output);
            WildernessBoundModule.fillCreativeTab(output);
            TinyTakeoverModule.fillCreativeTab(output);
        }
    };

    private TwentySixCreativeTab() {
    }

    public static Item.Properties itemProperties() {
        return new Item.Properties().tab(MAIN);
    }
}
