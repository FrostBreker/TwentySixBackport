package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.world.level.block.BedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Chaos Cubed 05 §4.1: beds bounce with restitution 0.75 (26.2) instead of 0.66.
 */
@Mixin(BedBlock.class)
public abstract class BedBlockMixin {
    /** javac folds {@code vy * 0.66F} into the double constant {@code (double) 0.66F}. */
    @ModifyConstant(method = "bounceUp", constant = @Constant(doubleValue = (double) 0.66F))
    private double twentysix$bedBounce(double original) {
        return TwentySixConfig.get(TwentySixConfig.CC_ENABLE_BED_BOUNCE_CHANGE, true) ? 0.75D : original;
    }
}
