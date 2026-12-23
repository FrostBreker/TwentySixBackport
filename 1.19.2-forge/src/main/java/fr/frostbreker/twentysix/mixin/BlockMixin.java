package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.block.AmbientIceSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Reason: ambient sound of ice (26.4 IceBlock.animateTick). Vanilla IceBlock and FrostedIceBlock do not
 * override Block.animateTick in 1.21.1, so the hook goes on Block, filtered on IceBlock (02 §5).
 * Brittle ice calls the same helper from its own animateTick.
 */
@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "animateTick", at = @At("HEAD"))
    private void twentysix$iceAmbientSound(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        Object self = this;
        if (self.getClass() == IceBlock.class || self instanceof FrostedIceBlock) {
            AmbientIceSounds.playAmbientIceSounds(level, pos, random);
        }
    }
}
