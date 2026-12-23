package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 (06 §5.1): packed ice is no longer in #cannot_support_snow_layer. A mixin rather than a tag "remove",
 * so the change follows the enableVanillaTweaks option.
 */
@Mixin(SnowBlock.class)
public abstract class SnowLayerBlockMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void twentysix$snowOnPackedIce(BlockState state, IWorldReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (level.getBlockState(pos.below()).is(Blocks.PACKED_ICE) && TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            cir.setReturnValue(true);
        }
    }
}
