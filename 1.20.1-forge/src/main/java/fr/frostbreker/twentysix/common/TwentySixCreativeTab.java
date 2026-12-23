package fr.frostbreker.twentysix.common;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.ChaosCubedModule;
import fr.frostbreker.twentysix.deepfreeze.DeepFreezeModule;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

/**
 * The "TwentySix Backport" Creative tab, sorted by module. Modules also insert their items
 * into the vanilla tabs (BuildCreativeModeTabContentsEvent), next to the vanilla blocks they extend.
 */
public final class TwentySixCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TwentySixMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.twentysix"))
            .icon(() -> new ItemStack(ModBlocks.PACKED_ICE_BRICKS.get()))
            .displayItems((parameters, output) -> {
                DeepFreezeModule.fillCreativeTab(output);
                ChaosCubedModule.fillCreativeTab(output);
                fr.frostbreker.twentysix.wildernessbound.WildernessBoundModule.fillCreativeTab(output);
                fr.frostbreker.twentysix.tinytakeover.TinyTakeoverModule.fillCreativeTab(output);
            })
            .build());

    private TwentySixCreativeTab() {
    }

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
