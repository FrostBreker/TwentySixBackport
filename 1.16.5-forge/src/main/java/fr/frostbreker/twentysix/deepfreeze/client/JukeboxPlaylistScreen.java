package fr.frostbreker.twentysix.deepfreeze.client;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu;
import net.minecraft.client.gui.screen.inventory.ChestScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** 26.4 JukeboxScreen: chest screen with "Playing Next" on the slot that plays next. */
public class JukeboxPlaylistScreen extends ChestScreen {
    private static final ITextComponent PLAYING_NEXT_TOOLTIP = new net.minecraft.util.text.TranslationTextComponent("record.playingNext");
    private final JukeboxPlaylistMenu jukeboxMenu;

    public JukeboxPlaylistScreen(JukeboxPlaylistMenu menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        this.jukeboxMenu = menu;
    }

    @Override
    public List<ITextComponent> getTooltipFromItem(ItemStack stack) {
        List<ITextComponent> lines = new ArrayList<>(super.getTooltipFromItem(stack));
        OptionalInt next = this.jukeboxMenu.getPlayingNextPos();
        if (next.isPresent() && this.hoveredSlot != null && this.hoveredSlot.index == next.getAsInt()) {
            lines.add(PLAYING_NEXT_TOOLTIP);
        }
        return lines;
    }
}
