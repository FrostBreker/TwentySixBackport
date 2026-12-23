package fr.frostbreker.twentysix.mixin;

import com.google.common.collect.MapMaker;
import fr.frostbreker.twentysix.deepfreeze.worldgen.IceCaveSurfaceRules;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/**
 * In 1.21.1 the overworld surface rule is loaded from the vanilla datapack, so SurfaceRuleData is not used:
 * the Ice Caves bands are put in front of the loaded rule. The rule is biome-gated, so other dimensions are unchanged.
 */
@Mixin(NoiseGeneratorSettings.class)
public abstract class NoiseGeneratorSettingsMixin {
    @Unique
    private static final Map<SurfaceRules.RuleSource, SurfaceRules.RuleSource> TWENTYSIX$WRAPPED = new MapMaker().weakKeys().makeMap();

    @Inject(method = "surfaceRule", at = @At("RETURN"), cancellable = true)
    private void twentysix$prependIceCaves(CallbackInfoReturnable<SurfaceRules.RuleSource> cir) {
        SurfaceRules.RuleSource original = cir.getReturnValue();
        cir.setReturnValue(TWENTYSIX$WRAPPED.computeIfAbsent(original,
                o -> fr.frostbreker.twentysix.wildernessbound.worldgen.DappledForest.wrap(
                        fr.frostbreker.twentysix.chaoscubed.worldgen.SulfurCaves.wrap(IceCaveSurfaceRules.wrap(o)))));
    }
}
