package fr.frostbreker.twentysix.chaoscubed.particle;

import com.github.bsideup.jabel.Desugar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;

/**
 * Options of the geyser and geyser_plume particles (26.2): the number of water blocks above the potent sulfur.
 */
@Desugar
public record GeyserParticleOptions(ParticleType<GeyserParticleOptions> type, int waterBlocks) implements IParticleData {
    public static Codec<GeyserParticleOptions> codec(ParticleType<GeyserParticleOptions> type) {
        return RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(1, Integer.MAX_VALUE).fieldOf("water_blocks").forGetter(GeyserParticleOptions::waterBlocks)
        ).apply(i, waterBlocks -> new GeyserParticleOptions(type, waterBlocks)));
    }

    @SuppressWarnings("deprecation")
    public static final IParticleData.IDeserializer<GeyserParticleOptions> DESERIALIZER = new IParticleData.IDeserializer<>() {
        @Override
        public GeyserParticleOptions fromCommand(ParticleType<GeyserParticleOptions> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            int blocks = reader.readInt();
            return new GeyserParticleOptions(type, blocks);
        }

        @Override
        public GeyserParticleOptions fromNetwork(ParticleType<GeyserParticleOptions> type, net.minecraft.network.PacketBuffer buffer) {
            return new GeyserParticleOptions(type, buffer.readVarInt());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.PacketBuffer buffer) {
        buffer.writeVarInt(this.waterBlocks);
    }

    @Override
    public String writeToString() {
        return net.minecraft.util.registry.Registry.PARTICLE_TYPE.getKey(this.type) + " " + this.waterBlocks;
    }

    @Override
    public ParticleType<GeyserParticleOptions> getType() {
        return this.type;
    }
}
