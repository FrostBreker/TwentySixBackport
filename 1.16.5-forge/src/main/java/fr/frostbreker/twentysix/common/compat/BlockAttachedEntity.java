package fr.frostbreker.twentysix.common.compat;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.client.network.play.IClientPlayNetHandler;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.fml.network.NetworkHooks;
import javax.annotation.Nullable;

/** An entity fixed to a block position that breaks when hit, pushed or moved (class of the same name since 1.20.5). */
public abstract class BlockAttachedEntity extends Entity {
    protected BlockPos pos = BlockPos.ZERO;

    protected BlockAttachedEntity(EntityType<? extends BlockAttachedEntity> type, World level) {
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
        if (entity instanceof PlayerEntity player) {
            return !this.level.mayInteract(player, this.pos) || this.hurt(net.minecraft.util.DamageSource.playerAttack(player), 0.0F);
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.removed && !this.level.isClientSide) {
            this.kill();
            this.markHurt();
            this.dropItem(source.getEntity());
        }
        return true;
    }

    @Override
    public void move(MoverType type, Vector3d delta) {
        this.breakWhenMoved(delta.x, delta.y, delta.z);
    }

    @Override
    public void push(double x, double y, double z) {
        this.breakWhenMoved(x, y, z);
    }

    private void breakWhenMoved(double x, double y, double z) {
        if (!this.level.isClientSide && !this.removed && x * x + y * y + z * z > 0.0D) {
            this.kill();
            this.dropItem(null);
        }
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.pos = new BlockPos(x, y, z);
        this.recalculateBoundingBox();
        this.hasImpulse = true;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        tag.putInt("TileX", this.pos.getX());
        tag.putInt("TileY", this.pos.getY());
        tag.putInt("TileZ", this.pos.getZ());
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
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
    public void thunderHit(ServerWorld level, LightningBoltEntity lightning) {
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
