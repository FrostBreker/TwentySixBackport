package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.jukebox.JukeboxPlaylist;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 jukebox tickers (tickWithRecord / tickWithoutRecord). Placing a chest above does not change the jukebox
 * state, so an empty jukebox always ticks on the server and checks the playlist mode each tick.
 */
@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin {
    @Inject(method = "getTicker", at = @At("RETURN"), cancellable = true)
    private <T extends BlockEntity> void twentysix$playlistTicker(Level level, BlockState state, BlockEntityType<T> type,
                                                                 CallbackInfoReturnable<BlockEntityTicker<T>> cir) {
        if (!JukeboxPlaylist.enabled()) {
            return;
        }
        if (state.getValue(JukeboxBlock.HAS_RECORD)) {
            cir.setReturnValue(BaseEntityBlockInvoker.twentysix$createTickerHelper(type, BlockEntityType.JUKEBOX, JukeboxPlaylist::tickWithRecord));
        } else if (!level.isClientSide) {
            cir.setReturnValue(BaseEntityBlockInvoker.twentysix$createTickerHelper(type, BlockEntityType.JUKEBOX, JukeboxPlaylist::tickWithoutRecord));
        }
    }

    /** 26.4: in playlist mode the disc comes out above the chest. */
    @Inject(method = "dropRecording", at = @At("HEAD"), cancellable = true)
    private void twentysix$popAboveChest(Level level, net.minecraft.core.BlockPos pos, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (level.isClientSide || !JukeboxPlaylist.isInPlaylistMode(level, pos)
                || !(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.JukeboxBlockEntity jukebox) || jukebox.getRecord().isEmpty()) {
            return;
        }
        net.minecraft.world.item.ItemStack disc = jukebox.getRecord().copy();
        level.levelEvent(1010, pos, 0);
        jukebox.clearContent();
        var item = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 2.2D, pos.getZ() + 0.5D, disc);
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
        ci.cancel();
    }
}
