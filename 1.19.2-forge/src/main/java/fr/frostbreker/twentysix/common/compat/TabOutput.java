package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

/** Creative tab entries, with the shape of the 1.20 CreativeModeTab.Output. */
public final class TabOutput {
    private final List<ItemStack> stacks;

    public TabOutput(List<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public void accept(ItemLike item) {
        this.stacks.add(new ItemStack(item));
    }

    public static void acceptIfFeatureEnabled(TabOutput output, ItemLike item, String feature) {
        if (!CreativeVisibilityHelper.shouldHideUnavailable() || BackportCapabilities.isFeatureEnabled(feature)) {
            output.accept(item);
        }
    }
}
