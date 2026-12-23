package fr.frostbreker.twentysix.deepfreeze.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.worldgen.NoiseThreshold3dCondition;
import fr.frostbreker.twentysix.deepfreeze.init.ModFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Ice Caves calcite / packed ice bands (26.4.1 material_rule overworld/ice_cave_bands), sampled in 3D.
 */
public final class IceCaveSurfaceRules {
    public static final ResourceKey<NormalNoise.NoiseParameters> ICE_CAVE_GRADIENT =
            ResourceKey.create(Registries.NOISE, TwentySixMod.id("ice_cave_gradient"));

    private IceCaveSurfaceRules() {
    }

    private static SurfaceRules.RuleSource band(double min, double max, SurfaceRules.RuleSource block) {
        return SurfaceRules.ifTrue(new NoiseThreshold3dCondition(ICE_CAVE_GRADIENT, min, max), block);
    }

    public static SurfaceRules.RuleSource bands() {
        SurfaceRules.RuleSource calcite = SurfaceRules.state(Blocks.CALCITE.defaultBlockState());
        SurfaceRules.RuleSource packedIce = SurfaceRules.state(Blocks.PACKED_ICE.defaultBlockState());
        return SurfaceRules.sequence(
                band(-0.6000000238418579D, -0.5D, calcite),
                band(-0.5D, 0.20000000298023224D, packedIce),
                band(0.20000000298023224D, 0.30000001192092896D, calcite),
                band(0.30000001192092896D, 0.5D, packedIce),
                band(0.5D, 0.699999988079071D, calcite));
    }

    /**
     * Runs the bands first in the Ice Caves biome. The y check keeps the bedrock floor (vanilla rule runs first
     * in 26.4; here the bands come first, so they stay out of the bottom 5 blocks).
     */
    public static SurfaceRules.RuleSource wrap(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource iceCaves = SurfaceRules.ifTrue(SurfaceRules.isBiome(ModFeatures.ICE_CAVES),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.aboveBottom(5), 0), bands()));
        return SurfaceRules.sequence(iceCaves, original);
    }
}
