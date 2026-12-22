package fr.frostbreker.twentysix.chaoscubed.particle;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/**
 * Options of the geyser and geyser_plume particles (26.2): the number of water blocks above the potent sulfur.
 */
public record GeyserParticleOptions(ParticleType<GeyserParticleOptions> type, int waterBlocks) implements ParticleOptions {
    public static MapCodec<GeyserParticleOptions> codec(ParticleType<GeyserParticleOptions> type) {
        return RecordCodecBuilder.mapCodec(i -> i.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("water_blocks").forGetter(GeyserParticleOptions::waterBlocks)
        ).apply(i, waterBlocks -> new GeyserParticleOptions(type, waterBlocks)));
    }

    public static StreamCodec<? super ByteBuf, GeyserParticleOptions> streamCodec(ParticleType<GeyserParticleOptions> type) {
        return StreamCodec.composite(ByteBufCodecs.INT, GeyserParticleOptions::waterBlocks, waterBlocks -> new GeyserParticleOptions(type, waterBlocks));
    }

    @Override
    public ParticleType<GeyserParticleOptions> getType() {
        return this.type;
    }
}
