package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.CreativeVisibilityHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IItemProvider;

import java.util.List;

/** Creative tab entries, with the shape of the 1.20 CreativeModeTab.Output. */
public final class TabOutput {
    private final List<ItemStack> stacks;

    public TabOutput(List<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public void accept(IItemProvider item) {
        this.stacks.add(new ItemStack(item));
    }

    public static void acceptIfFeatureEnabled(TabOutput output, IItemProvider item, String feature) {
        if (!CreativeVisibilityHelper.shouldHideUnavailable() || BackportCapabilities.isFeatureEnabled(feature)) {
            output.accept(item);
        }
    }
}
