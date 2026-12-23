package fr.frostbreker.twentysix.deepfreeze.init;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu;
import net.minecraft.util.registry.Registry;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import fr.frostbreker.twentysix.common.compat.DeferredHolder;
import fr.frostbreker.twentysix.common.compat.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<ContainerType<?>> MENUS = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.CONTAINERS, TwentySixMod.MOD_ID);

    public static final DeferredHolder<ContainerType<?>, ContainerType<JukeboxPlaylistMenu>> JUKEBOX =
            MENUS.register("jukebox", () -> new ContainerType<>(JukeboxPlaylistMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
