package fr.frostbreker.twentysix.chaoscubed.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.ExtraCodecs;

/**
 * Options of the geyser_base and geyser_poof particles (26.2).
 */
public record GeyserBaseParticleOptions(ParticleType<GeyserBaseParticleOptions> type, int waterBlocks, float burstImpulseBase)
        implements ParticleOptions {
    public static Codec<GeyserBaseParticleOptions> codec(ParticleType<GeyserBaseParticleOptions> type) {
        return RecordCodecBuilder.create(i -> i.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("water_blocks").forGetter(GeyserBaseParticleOptions::waterBlocks),
                Codec.FLOAT.fieldOf("burst_impulse_base").forGetter(GeyserBaseParticleOptions::burstImpulseBase)
        ).apply(i, (waterBlocks, impulse) -> new GeyserBaseParticleOptions(type, waterBlocks, impulse)));
    }

    @SuppressWarnings("deprecation")
    public static final ParticleOptions.Deserializer<GeyserBaseParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public GeyserBaseParticleOptions fromCommand(ParticleType<GeyserBaseParticleOptions> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            int blocks = reader.readInt();
            reader.expect(' ');
            return new GeyserBaseParticleOptions(type, blocks, reader.readFloat());
        }

        @Override
        public GeyserBaseParticleOptions fromNetwork(ParticleType<GeyserBaseParticleOptions> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new GeyserBaseParticleOptions(type, buffer.readVarInt(), buffer.readFloat());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.waterBlocks);
        buffer.writeFloat(this.burstImpulseBase);
    }

    @Override
    public String writeToString() {
        return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(this.type) + " " + this.waterBlocks + " " + this.burstImpulseBase;
    }

    @Override
    public ParticleType<GeyserBaseParticleOptions> getType() {
        return this.type;
    }
}
