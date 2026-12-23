package fr.frostbreker.twentysix.common;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import java.util.List;

/**
 * Inserts module items into the vanilla Creative tabs, after the vanilla item they extend.
 */
public final class CreativeTabs {
    private CreativeTabs() {
    }

    /** Inserts the items one after another, right after the anchor, when the anchor is in the tab. */
    public static void insertAfter(BuildCreativeModeTabContentsEvent event, ItemLike anchor, List<? extends ItemLike> items) {
        ItemStack previous = new ItemStack(anchor);
        if (!containsItem(event, anchor)) {
            return;
        }
        for (ItemLike item : items) {
            ItemStack stack = new ItemStack(item);
            event.getEntries().putAfter(previous, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            previous = stack;
        }
    }

    private static boolean containsItem(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        for (var entry : event.getEntries()) {
            if (entry.getKey().is(item.asItem())) {
                return true;
            }
        }
        return false;
    }
}
