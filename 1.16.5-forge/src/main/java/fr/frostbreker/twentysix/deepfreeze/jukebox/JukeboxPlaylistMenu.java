package fr.frostbreker.twentysix.deepfreeze.jukebox;

import fr.frostbreker.twentysix.deepfreeze.init.ModMenus;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.util.IIntArray;
import net.minecraft.util.IntArray;

import java.util.OptionalInt;

/** 26.4 JukeboxMenu: the chest above a jukebox, plus the playlist position (data slot 0). */
public class JukeboxPlaylistMenu extends ChestContainer {
    private final IInventory container;
    private final IIntArray data;

    public JukeboxPlaylistMenu(int containerId, PlayerInventory inventory) {
        this(containerId, inventory, new Inventory(27), new IntArray(1));
    }

    public JukeboxPlaylistMenu(int containerId, PlayerInventory inventory, IInventory container, IIntArray data) {
        super(ModMenus.JUKEBOX.get(), containerId, inventory, container, 3);
        this.container = container;
        this.data = data;
        this.addDataSlots(data);
    }

    public OptionalInt getPlayingNextPos() {
        return JukeboxPlaylist.findNextPlaylistPosition(this.container, this.data.get(0));
    }
}
