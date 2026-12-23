package fr.frostbreker.twentysix.chaoscubed.particle;

import com.github.bsideup.jabel.Desugar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;

/**
 * Options of the geyser_base and geyser_poof particles (26.2).
 */
@Desugar
public record GeyserBaseParticleOptions(ParticleType<GeyserBaseParticleOptions> type, int waterBlocks, float burstImpulseBase)
        implements IParticleData {
    public static Codec<GeyserBaseParticleOptions> codec(ParticleType<GeyserBaseParticleOptions> type) {
        return RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("water_blocks").forGetter(GeyserBaseParticleOptions::waterBlocks),
                Codec.FLOAT.fieldOf("burst_impulse_base").forGetter(GeyserBaseParticleOptions::burstImpulseBase)
        ).apply(i, (waterBlocks, impulse) -> new GeyserBaseParticleOptions(type, waterBlocks, impulse)));
    }

    @SuppressWarnings("deprecation")
    public static final IParticleData.IDeserializer<GeyserBaseParticleOptions> DESERIALIZER = new IParticleData.IDeserializer<>() {
        @Override
        public GeyserBaseParticleOptions fromCommand(ParticleType<GeyserBaseParticleOptions> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            int blocks = reader.readInt();
            reader.expect(' ');
            return new GeyserBaseParticleOptions(type, blocks, reader.readFloat());
        }

        @Override
        public GeyserBaseParticleOptions fromNetwork(ParticleType<GeyserBaseParticleOptions> type, net.minecraft.network.PacketBuffer buffer) {
            return new GeyserBaseParticleOptions(type, buffer.readVarInt(), buffer.readFloat());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.PacketBuffer buffer) {
        buffer.writeVarInt(this.waterBlocks);
        buffer.writeFloat(this.burstImpulseBase);
    }

    @Override
    public String writeToString() {
        return net.minecraft.util.registry.Registry.PARTICLE_TYPE.getKey(this.type) + " " + this.waterBlocks + " " + this.burstImpulseBase;
    }

    @Override
    public ParticleType<GeyserBaseParticleOptions> getType() {
        return this.type;
    }
}
