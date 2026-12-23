package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.Block;
import net.minecraft.block.MushroomBlock;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.4 mushrooms (06 §5.2): survive on any block whose top can hold the center, in any light. Light and
 * #mushroom_grow_block (26.4 #overrides_mushroom_light_requirement) only limit spreading.
 */
@Mixin(MushroomBlock.class)
public abstract class MushroomBlockMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void twentysix$surviveAnywhere(BlockState state, IWorldReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            cir.setReturnValue(Block.canSupportCenter(level, pos.below(), Direction.UP));
        }
    }

    /** 26.4 canSpreadTo (the empty check is already done by the vanilla loop). */
    @Redirect(method = "randomTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;canSurvive(Lnet/minecraft/world/IWorldReader;Lnet/minecraft/util/math/BlockPos;)Z"))
    private boolean twentysix$canSpreadTo(BlockState state, IWorldReader level, BlockPos pos) {
        if (!TwentySixConfig.get(TwentySixConfig.DF_ENABLE_VANILLA_TWEAKS, true)) {
            return state.canSurvive(level, pos);
        }
        if (level.getBlockState(pos.below()).is(BlockTags.MUSHROOM_GROW_BLOCK)) {
            return true;
        }
        return level.getRawBrightness(pos, 0) < 13 && Block.canSupportCenter(level, pos.below(), Direction.UP);
    }
}
