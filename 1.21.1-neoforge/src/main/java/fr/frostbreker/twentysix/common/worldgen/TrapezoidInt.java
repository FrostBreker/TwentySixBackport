package fr.frostbreker.twentysix.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviderType;

import java.util.function.Supplier;

/**
 * 26.x trapezoid int provider (same distribution as the 1.21.1 trapezoid height provider).
 */
public class TrapezoidInt extends IntProvider {
    public static final MapCodec<TrapezoidInt> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("min").forGetter(p -> p.min),
            Codec.INT.fieldOf("max").forGetter(p -> p.max),
            Codec.INT.optionalFieldOf("plateau", 0).forGetter(p -> p.plateau)
    ).apply(i, TrapezoidInt::new));

    /** Set by the registration (twentysix:trapezoid). */
    public static Supplier<IntProviderType<TrapezoidInt>> type;

    private final int min;
    private final int max;
    private final int plateau;

    public TrapezoidInt(int min, int max, int plateau) {
        this.min = min;
        this.max = max;
        this.plateau = plateau;
    }

    @Override
    public int sample(RandomSource random) {
        int range = this.max - this.min;
        if (this.plateau >= range) {
            return random.nextIntBetweenInclusive(this.min, this.max);
        }
        int slope = (range - this.plateau) / 2;
        int rest = range - slope;
        return this.min + random.nextIntBetweenInclusive(0, rest) + random.nextIntBetweenInclusive(0, slope);
    }

    @Override
    public int getMinValue() {
        return this.min;
    }

    @Override
    public int getMaxValue() {
        return this.max;
    }

    @Override
    public IntProviderType<?> getType() {
        return type.get();
    }
}
