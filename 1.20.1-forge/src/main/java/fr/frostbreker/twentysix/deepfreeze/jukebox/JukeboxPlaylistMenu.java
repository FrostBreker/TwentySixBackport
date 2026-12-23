package fr.frostbreker.twentysix.deepfreeze.jukebox;

import fr.frostbreker.twentysix.deepfreeze.init.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

import java.util.OptionalInt;

/** 26.4 JukeboxMenu: the chest above a jukebox, plus the playlist position (data slot 0). */
public class JukeboxPlaylistMenu extends ChestMenu {
    private final Container container;
    private final ContainerData data;

    public JukeboxPlaylistMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(27), new SimpleContainerData(1));
    }

    public JukeboxPlaylistMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.JUKEBOX.get(), containerId, inventory, container, 3);
        this.container = container;
        this.data = data;
        this.addDataSlots(data);
    }

    public OptionalInt getPlayingNextPos() {
        return JukeboxPlaylist.findNextPlaylistPosition(this.container, this.data.get(0));
    }
}
