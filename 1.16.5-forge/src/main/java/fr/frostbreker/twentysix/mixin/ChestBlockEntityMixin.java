package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.tileentity.ChestTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.4 ChestTileEntity.createMenu: a chest on a jukebox opens the jukebox menu ("Playing Next"). */
@Mixin(ChestTileEntity.class)
public abstract class ChestBlockEntityMixin {
    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void twentysix$jukeboxMenu(int containerId, PlayerInventory inventory, CallbackInfoReturnable<Container> cir) {
        ChestTileEntity self = (ChestTileEntity) (Object) this;
        if (JukeboxPlaylist.enabled() && self.getLevel() != null
                && self.getLevel().getBlockEntity(self.getBlockPos().below()) instanceof JukeboxPlaylist.Access jukebox) {
            cir.setReturnValue(new JukeboxPlaylistMenu(containerId, inventory, (IInventory) self, jukebox.twentysix$dataAccess()));
        }
    }
}
