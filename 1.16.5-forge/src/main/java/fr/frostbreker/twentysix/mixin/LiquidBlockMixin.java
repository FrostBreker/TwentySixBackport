package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.init.ModBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.4 FlowingFluidBlock.shouldSpreadLiquid: water horizontally next to blue ice turns into brittle ice. */
@Mixin(FlowingFluidBlock.class)
public abstract class LiquidBlockMixin {
    @Inject(method = "shouldSpreadLiquid", at = @At("HEAD"), cancellable = true)
    private void twentysix$brittleIce(World level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!state.getFluidState().is(FluidTags.WATER) || !TwentySixConfig.get(TwentySixConfig.DF_ENABLE_BRITTLE_ICE_FROM_BLUE_ICE, true)) {
            return;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(direction)).is(Blocks.BLUE_ICE)) {
                level.setBlockAndUpdate(pos, ForgeEventFactory.fireFluidPlaceBlockEvent(level, pos, pos, ModBlocks.BRITTLE_ICE.get().defaultBlockState()));
                level.levelEvent(1501, pos, 0);
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
