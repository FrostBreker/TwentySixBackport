package fr.frostbreker.twentysix.network;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** Packets of the mod: particles, and small per-entity values that the client needs. */
public final class ModNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(TwentySixMod.MOD_ID);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(ParticleHandler.class, ParticleMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(EntityValueHandler.class, EntityValueMessage.class, 1, Side.CLIENT);
    }

    public static void sendParticles(WorldServer level, ParticleType type, double x, double y, double z, int count, double dx, double dy, double dz,
                                     double speed) {
        ParticleMessage message = new ParticleMessage();
        message.type = type;
        message.values = new double[]{x, y, z, dx, dy, dz, speed};
        message.count = count;
        CHANNEL.sendToAllAround(message, new NetworkRegistry.TargetPoint(level.provider.getDimension(), x, y, z, 48.0D));
    }

    /** Sends a value of an entity to the players that see it. */
    public static void sendValue(net.minecraft.entity.Entity entity, String key, int value) {
        CHANNEL.sendToAllTracking(new EntityValueMessage(entity.getEntityId(), key, value), entity);
        if (entity instanceof net.minecraft.entity.player.EntityPlayerMP player) {
            CHANNEL.sendTo(new EntityValueMessage(entity.getEntityId(), key, value), player);
        }
    }

    public static void sendValue(net.minecraft.entity.Entity entity, String key, int value, net.minecraft.entity.player.EntityPlayerMP player) {
        CHANNEL.sendTo(new EntityValueMessage(entity.getEntityId(), key, value), player);
    }

    public static final class ParticleMessage implements IMessage {
        private ParticleType type;
        private double[] values = new double[7];
        private int count;

        @Override
        public void fromBytes(ByteBuf buf) {
            ParticleType base = ParticleType.byIndex(buf.readShort());
            float[] args = new float[buf.readByte()];
            for (int i = 0; i < args.length; i++) {
                args[i] = buf.readFloat();
            }
            this.type = base.with(args);
            for (int i = 0; i < this.values.length; i++) {
                this.values[i] = buf.readDouble();
            }
            this.count = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeShort(this.type.index);
            buf.writeByte(this.type.args.length);
            for (float arg : this.type.args) {
                buf.writeFloat(arg);
            }
            for (double value : this.values) {
                buf.writeDouble(value);
            }
            buf.writeInt(this.count);
        }
    }

    public static final class ParticleHandler implements IMessageHandler<ParticleMessage, IMessage> {
        @Override
        public IMessage onMessage(ParticleMessage message, MessageContext context) {
            TwentySixMod.proxy.runOnClient(() -> {
                java.util.Random random = new java.util.Random();
                double[] v = message.values;
                if (message.count == 0) {
                    TwentySixMod.proxy.spawnParticle(message.type, v[0], v[1], v[2], v[3] * v[6], v[4] * v[6], v[5] * v[6]);
                }
                for (int i = 0; i < message.count; i++) {
                    TwentySixMod.proxy.spawnParticle(message.type, v[0] + random.nextGaussian() * v[3], v[1] + random.nextGaussian() * v[4],
                            v[2] + random.nextGaussian() * v[5], random.nextGaussian() * v[6], random.nextGaussian() * v[6], random.nextGaussian() * v[6]);
                }
            });
            return null;
        }
    }

    public static final class EntityValueMessage implements IMessage {
        private int entity;
        private String key;
        private int value;

        public EntityValueMessage() {
        }

        private EntityValueMessage(int entity, String key, int value) {
            this.entity = entity;
            this.key = key;
            this.value = value;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.entity = buf.readInt();
            this.key = net.minecraftforge.fml.common.network.ByteBufUtils.readUTF8String(buf);
            this.value = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(this.entity);
            net.minecraftforge.fml.common.network.ByteBufUtils.writeUTF8String(buf, this.key);
            buf.writeInt(this.value);
        }
    }

    public static final class EntityValueHandler implements IMessageHandler<EntityValueMessage, IMessage> {
        @Override
        public IMessage onMessage(EntityValueMessage message, MessageContext context) {
            TwentySixMod.proxy.runOnClient(() -> TwentySixMod.proxy.setEntityValue(message.entity, message.key, message.value));
            return null;
        }
    }
}
