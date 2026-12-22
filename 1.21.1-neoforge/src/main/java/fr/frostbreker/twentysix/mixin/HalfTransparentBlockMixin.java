package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reason: 26.4 IceBlock.skipRendering hides the faces between different ice blocks
 * (#face_occluding_ice_blocks: ice, brittle ice, frosted ice) (02 §5).
 */
@Mixin(HalfTransparentBlock.class)
public abstract class HalfTransparentBlockMixin {
    @Inject(method = "skipRendering", at = @At("HEAD"), cancellable = true)
    private void twentysix$occludeIceFaces(BlockState state, BlockState neighbour, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof IceBlock && neighbour.is(ModTags.Blocks.FACE_OCCLUDING_ICE_BLOCKS)) {
            cir.setReturnValue(true);
        }
    }
}
