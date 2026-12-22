package fr.frostbreker.twentysix.chaoscubed.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/**
 * Options of the geyser_base and geyser_poof particles (26.2).
 */
public record GeyserBaseParticleOptions(ParticleType<GeyserBaseParticleOptions> type, int waterBlocks, float burstImpulseBase)
        implements ParticleOptions {
    public static MapCodec<GeyserBaseParticleOptions> codec(ParticleType<GeyserBaseParticleOptions> type) {
        return RecordCodecBuilder.mapCodec(i -> i.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("water_blocks").forGetter(GeyserBaseParticleOptions::waterBlocks),
                Codec.FLOAT.fieldOf("burst_impulse_base").forGetter(GeyserBaseParticleOptions::burstImpulseBase)
        ).apply(i, (waterBlocks, impulse) -> new GeyserBaseParticleOptions(type, waterBlocks, impulse)));
    }

    public static StreamCodec<? super ByteBuf, GeyserBaseParticleOptions> streamCodec(ParticleType<GeyserBaseParticleOptions> type) {
        return StreamCodec.composite(ByteBufCodecs.INT, GeyserBaseParticleOptions::waterBlocks,
                ByteBufCodecs.FLOAT, GeyserBaseParticleOptions::burstImpulseBase,
                (waterBlocks, impulse) -> new GeyserBaseParticleOptions(type, waterBlocks, impulse));
    }

    @Override
    public ParticleType<GeyserBaseParticleOptions> getType() {
        return this.type;
    }
}
