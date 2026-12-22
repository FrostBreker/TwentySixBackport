package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * 26.4 noise_threshold with is_3d: the noise is sampled at (x, y, z) instead of (x, 0, z).
 * Needs the access transformer on SurfaceRules.Context and SurfaceRules.Condition.
 */
public record NoiseThreshold3dCondition(ResourceKey<NormalNoise.NoiseParameters> noise, double minThreshold, double maxThreshold)
        implements SurfaceRules.ConditionSource {
    public static final MapCodec<NoiseThreshold3dCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceKey.codec(Registries.NOISE).fieldOf("noise").forGetter(NoiseThreshold3dCondition::noise),
            Codec.DOUBLE.fieldOf("min_threshold").forGetter(NoiseThreshold3dCondition::minThreshold),
            Codec.DOUBLE.fieldOf("max_threshold").forGetter(NoiseThreshold3dCondition::maxThreshold)
    ).apply(i, NoiseThreshold3dCondition::new));
    private static final KeyDispatchDataCodec<NoiseThreshold3dCondition> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);

    @Override
    public KeyDispatchDataCodec<? extends SurfaceRules.ConditionSource> codec() {
        return KEY_CODEC;
    }

    @Override
    public SurfaceRules.Condition apply(SurfaceRules.Context context) {
        NormalNoise sampler = context.randomState.getOrCreateNoise(this.noise);
        return () -> {
            double value = sampler.getValue(context.blockX, context.blockY, context.blockZ);
            return value >= this.minThreshold && value <= this.maxThreshold;
        };
    }
}
