package fr.frostbreker.twentysix.chaoscubed.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.ExtraCodecs;

/**
 * Options of the geyser and geyser_plume particles (26.2): the number of water blocks above the potent sulfur.
 */
public record GeyserParticleOptions(ParticleType<GeyserParticleOptions> type, int waterBlocks) implements ParticleOptions {
    public static Codec<GeyserParticleOptions> codec(ParticleType<GeyserParticleOptions> type) {
        return RecordCodecBuilder.create(i -> i.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("water_blocks").forGetter(GeyserParticleOptions::waterBlocks)
        ).apply(i, waterBlocks -> new GeyserParticleOptions(type, waterBlocks)));
    }

    @SuppressWarnings("deprecation")
    public static final ParticleOptions.Deserializer<GeyserParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public GeyserParticleOptions fromCommand(ParticleType<GeyserParticleOptions> type, com.mojang.brigadier.StringReader reader)
                throws com.mojang.brigadier.exceptions.CommandSyntaxException {
            reader.expect(' ');
            int blocks = reader.readInt();
            return new GeyserParticleOptions(type, blocks);
        }

        @Override
        public GeyserParticleOptions fromNetwork(ParticleType<GeyserParticleOptions> type, net.minecraft.network.FriendlyByteBuf buffer) {
            return new GeyserParticleOptions(type, buffer.readVarInt());
        }
    };

    @Override
    public void writeToNetwork(net.minecraft.network.FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.waterBlocks);
    }

    @Override
    public String writeToString() {
        return net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.getKey(this.type) + " " + this.waterBlocks;
    }

    @Override
    public ParticleType<GeyserParticleOptions> getType() {
        return this.type;
    }
}
