package fr.frostbreker.twentysix.wildernessbound.worldgen;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.deepfreeze.worldgen.IceCavesPlacement;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * The Dappled Forest biome (04 §2): its key, the climate slot and the coarse dirt surface rule.
 */
public final class DappledForest {
    public static final ResourceKey<Biome> DAPPLED_FOREST = ResourceKey.create(Registry.BIOME_REGISTRY, TwentySixMod.id("dappled_forest"));
    public static final ResourceKey<NormalNoise.NoiseParameters> SMALL_PATCH = ResourceKey.create(Registry.NOISE_REGISTRY, TwentySixMod.id("small_patch"));

    private DappledForest() {
    }

    /**
     * False while VanillaRegistries builds the code registries (no mod biome there), or when disabled in config. The
     * Overworld climate table is read when a world loads: a config change applies to the next world load.
     */
    public static boolean shouldAdd() {
        return !IceCavesPlacement.BUILT_IN_REGISTRIES.get() && TwentySixConfig.get(TwentySixConfig.WB_ENABLED, true)
                && TwentySixConfig.get(TwentySixConfig.WB_ENABLE_DAPPLED_FOREST, true);
    }

    /**
     * 26.4.1 biome_surface/dappled_forest: coarse dirt where small_patch is at least 1.2, on the floor above water,
     * before the default grass rule (1.21.1 SurfaceRuleData.overworldLike puts the grass rule under the same tests).
     */
    public static SurfaceRules.RuleSource wrap(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource coarseDirt = SurfaceRules.ifTrue(SurfaceRules.isBiome(DAPPLED_FOREST),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR,
                                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0),
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(SMALL_PATCH, 1.2000000476837158D),
                                                SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState()))))));
        return SurfaceRules.sequence(coarseDirt, original);
    }
}
