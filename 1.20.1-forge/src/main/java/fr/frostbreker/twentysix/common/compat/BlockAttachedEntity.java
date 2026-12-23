package fr.frostbreker.twentysix.common.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/** An entity fixed to a block position that breaks when hit, pushed or moved (class of the same name since 1.20.5). */
public abstract class BlockAttachedEntity extends Entity {
    protected BlockPos pos = BlockPos.ZERO;

    protected BlockAttachedEntity(EntityType<? extends BlockAttachedEntity> type, Level level) {
        super(type, level);
    }

    protected abstract void recalculateBoundingBox();

    public abstract boolean survives();

    public abstract void dropItem(@Nullable Entity causedBy);

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean skipAttackInteraction(Entity entity) {
        if (entity instanceof Player player) {
            return !this.level().mayInteract(player, this.pos) || this.hurt(this.damageSources().playerAttack(player), 0.0F);
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.isRemoved() && !this.level().isClientSide) {
            this.kill();
            this.markHurt();
            this.dropItem(source.getEntity());
        }
        return true;
    }

    @Override
    public void move(MoverType type, Vec3 delta) {
        this.breakWhenMoved(delta.x, delta.y, delta.z);
    }

    @Override
    public void push(double x, double y, double z) {
        this.breakWhenMoved(x, y, z);
    }

    private void breakWhenMoved(double x, double y, double z) {
        if (!this.level().isClientSide && !this.isRemoved() && x * x + y * y + z * z > 0.0D) {
            this.kill();
            this.dropItem(null);
        }
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.pos = BlockPos.containing(x, y, z);
        this.recalculateBoundingBox();
        this.hasImpulse = true;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TileX", this.pos.getX());
        tag.putInt("TileY", this.pos.getY());
        tag.putInt("TileZ", this.pos.getZ());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.pos = new BlockPos(tag.getInt("TileX"), tag.getInt("TileY"), tag.getInt("TileZ"));
    }

    @Override
    protected boolean repositionEntityAfterLoad() {
        return false;
    }

    @Override
    public void refreshDimensions() {
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
