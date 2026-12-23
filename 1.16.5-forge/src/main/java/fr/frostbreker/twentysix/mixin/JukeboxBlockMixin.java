package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.world.World;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 jukebox tickers (tickWithRecord / tickWithoutRecord). Placing a chest above does not change the jukebox
 * state, so an empty jukebox always ticks on the server and checks the playlist mode each tick.
 */
@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin extends net.minecraft.block.ContainerBlock {
    protected JukeboxBlockMixin(Properties properties) {
        super(properties);
    }

    /** 26.4: in playlist mode the disc comes out above the chest. */
    @Inject(method = "dropRecording", at = @At("HEAD"), cancellable = true)
    private void twentysix$popAboveChest(World level, net.minecraft.util.math.BlockPos pos, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (level.isClientSide || !JukeboxPlaylist.isInPlaylistMode(level, pos)
                || !(level.getBlockEntity(pos) instanceof net.minecraft.tileentity.JukeboxTileEntity jukebox) || jukebox.getRecord().isEmpty()) {
            return;
        }
        net.minecraft.item.ItemStack disc = jukebox.getRecord().copy();
        level.levelEvent(1010, pos, 0);
        jukebox.clearContent();
        var item = new net.minecraft.entity.item.ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 2.2D, pos.getZ() + 0.5D, disc);
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
        ci.cancel();
    }
}
