package fr.frostbreker.twentysix.common;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.common.compat.TabOutput;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule;
import fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The creative tab of the mod. */
public final class TwentySixCreativeTab {
    public static final CreativeTabs MAIN = new CreativeTabs(TwentySixMod.MOD_ID) {
        @Override
        public ItemStack createIcon() {
            return ModBlocks.PACKED_ICE_BRICKS.toStack();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllRelevantItems(NonNullList<ItemStack> items) {
            TabOutput output = new TabOutput(items);
            DeepFreezeModule.fillCreativeTab(output);
            ChaosCubedModule.fillCreativeTab(output);
            WildernessBoundModule.fillCreativeTab(output);
            TinyTakeoverModule.fillCreativeTab(output);
        }
    };

    private TwentySixCreativeTab() {
    }
}
