package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

/** The list of a creative tab. */
public final class TabOutput {
    private final List<ItemStack> stacks;

    public TabOutput(List<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public void accept(Item item) {
        this.stacks.add(new ItemStack(item));
    }

    public static void acceptIfFeatureEnabled(TabOutput output, Item item, String feature) {
        if (BackportCapabilities.isFeatureEnabled(feature)) {
            output.accept(item);
        }
    }
}
