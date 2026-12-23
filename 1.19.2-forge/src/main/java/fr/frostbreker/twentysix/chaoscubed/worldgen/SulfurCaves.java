package fr.frostbreker.twentysix.chaoscubed.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.init.CCBlocks;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.worldgen.NoiseThreshold3dCondition;
import fr.frostbreker.twentysix.deepfreeze.worldgen.IceCavesPlacement;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Sulfur Caves biome (04): key, climate point and sulfur / cinnabar bands.
 */
public final class SulfurCaves {
    public static final ResourceKey<Biome> SULFUR_CAVES = ResourceKey.create(Registry.BIOME_REGISTRY, TwentySixMod.id("sulfur_caves"));
    public static final ResourceKey<NormalNoise.NoiseParameters> SULFUR_CAVE_GRADIENT =
            ResourceKey.create(Registry.NOISE_REGISTRY, TwentySixMod.id("sulfur_cave_gradient"));

    private SulfurCaves() {
    }

    /** False while VanillaRegistries builds the code registries (no mod biome there), or when disabled in config. */
    public static boolean shouldAdd() {
        return !IceCavesPlacement.BUILT_IN_REGISTRIES.get() && TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true)
                && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CAVES, true);
    }

    /**
     * 04 §2 (26.4.1 OverworldBiomeBuilder line 308): full temperature, humidity -1..0.7, continentalness
     * coast..inland (-0.19..0.55), erosion erosions[5]..erosions[6] (0.45..1.0), weirdness -1.1..-0.85, cave depth.
     */
    public static Climate.ParameterPoint parameters() {
        return Climate.parameters(
                Climate.Parameter.span(-1.0F, 1.0F),
                Climate.Parameter.span(-1.0F, 0.7F),
                Climate.Parameter.span(-0.19F, 0.55F),
                Climate.Parameter.span(0.45F, 1.0F),
                Climate.Parameter.span(0.2F, 0.9F),
                Climate.Parameter.span(-1.1F, -0.85F),
                0.0F);
    }

    private static SurfaceRules.RuleSource band(double min, double max, SurfaceRules.RuleSource block) {
        return SurfaceRules.ifTrue(new NoiseThreshold3dCondition(SULFUR_CAVE_GRADIENT, min, max), block);
    }

    /** 26.4.1 material_rule overworld/sulfur_cave_bands. */
    public static SurfaceRules.RuleSource bands() {
        SurfaceRules.RuleSource cinnabar = SurfaceRules.state(CCBlocks.CINNABAR.get().defaultBlockState());
        SurfaceRules.RuleSource sulfur = SurfaceRules.state(CCBlocks.SULFUR.get().defaultBlockState());
        return SurfaceRules.sequence(
                band(-0.4000000059604645D, -0.10000000149011612D, cinnabar),
                band(0.0D, 0.4000000059604645D, sulfur),
                band(0.4000000059604645D, Double.MAX_VALUE, cinnabar));
    }

    /** Bands first in the Sulfur Caves biome (kept out of the bedrock floor, like the Ice Caves bands). */
    public static SurfaceRules.RuleSource wrap(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource sulfurCaves = SurfaceRules.ifTrue(SurfaceRules.isBiome(SULFUR_CAVES),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.aboveBottom(5), 0), bands()));
        return SurfaceRules.sequence(sulfurCaves, original);
    }
}
