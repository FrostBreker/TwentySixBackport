package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylistMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.4 ChestBlockEntity.createMenu: a chest on a jukebox opens the jukebox menu ("Playing Next"). */
@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityMixin {
    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void twentysix$jukeboxMenu(int containerId, Inventory inventory, CallbackInfoReturnable<AbstractContainerMenu> cir) {
        ChestBlockEntity self = (ChestBlockEntity) (Object) this;
        if (JukeboxPlaylist.enabled() && self.getLevel() != null
                && self.getLevel().getBlockEntity(self.getBlockPos().below()) instanceof JukeboxPlaylist.Access jukebox) {
            cir.setReturnValue(new JukeboxPlaylistMenu(containerId, inventory, (Container) self, jukebox.twentysix$dataAccess()));
        }
    }
}
