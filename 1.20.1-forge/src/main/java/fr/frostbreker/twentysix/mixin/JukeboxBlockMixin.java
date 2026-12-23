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
}
