package fr.frostbreker.twentysix.mixin;

import fr.frostbreker.twentysix.common.worldgen.PositionalRuleTests;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Function;

/**
 * Gives the block position to the 26.x positional rule tests (height_match inside any_of/all_of).
 */
@Mixin(OreFeature.class)
public abstract class OreFeatureMixin {
    @Redirect(method = "canPlaceOre", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/RuleTest;test(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)Z"))
    private static boolean twentysix$positionalTest(RuleTest rule, BlockState state, RandomSource random,
                                                    BlockState stateArg, Function<BlockPos, BlockState> adjacent, RandomSource randomArg,
                                                    OreConfiguration config, OreConfiguration.TargetBlockState target, BlockPos.MutableBlockPos pos) {
        return PositionalRuleTests.test(rule, state, random, pos);
    }
}
