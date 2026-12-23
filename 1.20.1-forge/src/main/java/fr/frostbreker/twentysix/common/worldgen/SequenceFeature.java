package fr.frostbreker.twentysix.common.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleRandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * 26.x sequence feature: places every feature of the list in order, at the same origin, with the same random
 * (not reset between features). Config: "features" = list of placed features (inline allowed).
 */
public class SequenceFeature extends Feature<SimpleRandomFeatureConfiguration> {
    public SequenceFeature() {
        super(SimpleRandomFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleRandomFeatureConfiguration> context) {
        boolean placed = false;
        for (Holder<PlacedFeature> feature : context.config().features) {
            placed |= feature.value().place(context.level(), context.chunkGenerator(), context.random(), context.origin());
        }
        return placed;
    }
}
