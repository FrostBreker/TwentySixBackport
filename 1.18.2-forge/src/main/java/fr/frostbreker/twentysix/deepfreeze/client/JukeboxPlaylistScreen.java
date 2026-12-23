package fr.frostbreker.twentysix.deepfreeze.client;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** 26.4 JukeboxScreen: chest screen with "Playing Next" on the slot that plays next. */
public class JukeboxPlaylistScreen extends ContainerScreen {
    private static final Component PLAYING_NEXT_TOOLTIP = new net.minecraft.network.chat.TranslatableComponent("record.playingNext");
    private final JukeboxPlaylistMenu jukeboxMenu;

    public JukeboxPlaylistScreen(JukeboxPlaylistMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.jukeboxMenu = menu;
    }

    @Override
    public List<Component> getTooltipFromItem(ItemStack stack) {
        List<Component> lines = new ArrayList<>(super.getTooltipFromItem(stack));
        OptionalInt next = this.jukeboxMenu.getPlayingNextPos();
        if (next.isPresent() && this.hoveredSlot != null && this.hoveredSlot.index == next.getAsInt()) {
            lines.add(PLAYING_NEXT_TOOLTIP);
        }
        return lines;
    }
}
