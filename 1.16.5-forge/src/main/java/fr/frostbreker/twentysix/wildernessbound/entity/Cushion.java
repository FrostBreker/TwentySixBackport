package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.registry.Registry;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.MobEntity;
import fr.frostbreker.twentysix.common.compat.BlockAttachedEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.shapes.IBooleanFunction;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import javax.annotation.Nullable;

import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;

/**
 * Cushion (03, 26.4.1 Cushion and BlockAttachedEntity): an entity laid on top of a block that a player sits on. It
 * has no collision, breaks with one hit, when moved or pushed, in fire, or when nothing holds it any more.
 */
public class Cushion extends BlockAttachedEntity {
    private static final DyeColor DEFAULT_COLOR = DyeColor.WHITE;
    private static final int CHECK_INTERVAL = 100;
    private static final int LIGHTNING_DROP_INVULNERABLE_TICKS = 20;
    /** No DyeColor serializer in 1.21.1: the color id as a byte. */
    private static final DataParameter<Byte> DATA_COLOR = EntityDataManager.defineId(Cushion.class, DataSerializers.BYTE);
    private int ticksSinceLastCheck;

    public Cushion(EntityType<? extends Cushion> type, World level) {
        super(type, level);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLOR));
    }

    public void setColor(DyeColor color) {
        this.entityData.set(DATA_COLOR, (byte) color.getId());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_COLOR, (byte) DEFAULT_COLOR.getId());
    }

    @Override
    public void tick() {
        if (this.level instanceof ServerWorld level) {
            if (this.getY() < -64.0D) {
                this.outOfWorld();
            }
            if (this.ticksSinceLastCheck++ >= CHECK_INTERVAL) {
                this.ticksSinceLastCheck = 0;
                this.tickAtCheckInterval(level);
                if (!this.removed && !this.survives()) {
                    this.remove();
                    this.dropItem(null);
                }
            }
        }
    }

    /** Fluid effects (lava sets on fire and burns, water puts out), then the fire check. */
    private void tickAtCheckInterval(ServerWorld level) {
        BlockPos blockPos = this.blockPosition();
        FluidState fluid = level.getBlockState(blockPos).getFluidState();
        if (!fluid.isEmpty() && blockPos.getY() + fluid.getHeight(level, blockPos) >= this.getY()) {
            if (fluid.is(FluidTags.LAVA)) {
                this.lavaHurt();
            } else if (fluid.is(FluidTags.WATER)) {
                this.clearFire();
            }
        }
        this.destroyIfInFire(level);
    }

    public void destroyIfInFire(ServerWorld level) {
        if (this.removed) {
            return;
        }
        AxisAlignedBB box = this.getBoundingBox().deflate(1.0E-7D);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(box.minX, box.minY, box.minZ),
                new BlockPos(box.maxX, box.maxY, box.maxZ))) {
            if (level.getBlockState(p).is(BlockTags.FIRE)) {
                this.hurt(net.minecraft.util.DamageSource.IN_FIRE, 1.0F);
                return;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (source.getEntity() instanceof PlayerEntity player) {
            if (!player.mayBuild()) {
                return false;
            }
            if (this.level instanceof ServerWorld level && !level.mayInteract(player, this.pos)) {
                return false;
            }
        }
        if (this.isInvulnerableTo(source) || source.isExplosion()
                && source.getDirectEntity() != null && source.getDirectEntity().isInWater()) {
            return false;
        }
        if (this.level instanceof ServerWorld level && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                && source.getEntity() instanceof MobEntity) {
            return false;
        }
        return super.hurt(source, damage);
    }

    @Override
    public ActionResultType interact(PlayerEntity player, Hand hand) {
        if (player.isSecondaryUseActive() || this.isVehicle()) {
            return ActionResultType.PASS;
        }
        if (!this.level.isClientSide && player.startRiding(this)) {
            this.playSound(WBSounds.ENTITY_CUSHION_SIT.get());
            return ActionResultType.SUCCESS;
        }
        return ActionResultType.CONSUME;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level.isClientSide && !this.removed) {
            this.playSound(WBSounds.ENTITY_CUSHION_GET_UP.get());
        }
    }

    @Override
    public void thunderHit(ServerWorld level, LightningBoltEntity lightning) {
        if (!this.removed) {
            this.kill();
            this.dropItem(lightning);
        }
    }

    @Override
    public void dropItem(@Nullable Entity causedBy) {
        this.playSound(WBSounds.ENTITY_CUSHION_BREAK.get());
        if (!(this.level instanceof ServerWorld level)) {
            return;
        }
        Block wool = Registry.BLOCK.get(new ResourceLocation(this.getColor().getName() + "_wool"));
        level.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, wool.defaultBlockState()), this.getX(),
                this.getY(2.0D / 3.0D), this.getZ(), 10, this.getBbWidth() / 4.0F, this.getBbHeight() / 4.0F,
                this.getBbWidth() / 4.0F, 0.05D);
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            return;
        }
        if (causedBy instanceof PlayerEntity player && player.abilities.instabuild) {
            return;
        }
        if (causedBy instanceof LightningBoltEntity) {
            level.addFreshEntity(new LightningDrop(level, this.getX(), this.getY(), this.getZ(), this.getCushionItemStack()));
        } else {
            this.spawnAtLocation(this.getCushionItemStack());
        }
    }

    private ItemStack getCushionItemStack() {
        ItemStack stack = new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
        if (this.hasCustomName()) {
            stack.setHoverName(this.getCustomName());
        }
        return stack;
    }

    @Override
    public ItemStack getPickedResult(net.minecraft.util.math.RayTraceResult target) {
        return new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
    }

    public void playSound(SoundEvent sound) {
        this.playSound(sound, 1.0F, 1.0F);
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.setPosRaw(x, y, z);
        super.setPos(x, y, z);
    }

    @Override
    protected void recalculateBoundingBox() {
        this.setBoundingBox(this.getType().getDimensions().makeBoundingBox(this.getX(), this.getY(), this.getZ()));
    }

    @Override
    public boolean survives() {
        return wouldSurviveAt(this.level, this.getBoundingBox());
    }

    public static boolean canBePlacedAt(World level, AxisAlignedBB box) {
        return wouldSurviveAt(level, box) && !isAnchorBuried(level, box);
    }

    public static boolean wouldSurviveAt(World level, AxisAlignedBB box) {
        return hasAnchorBelow(level, box) && !isCoveredBySuffocatingBlocks(level, box);
    }

    /** A block whose outline touches the 1/64 slice under the cushion (searched 1/8 lower). */
    private static boolean hasAnchorBelow(World level, AxisAlignedBB box) {
        AxisAlignedBB anchor = new AxisAlignedBB(box.minX, box.minY - 0.015625D, box.minZ, Math.nextDown(box.maxX), box.minY, Math.nextDown(box.maxZ));
        AxisAlignedBB search = anchor.expandTowards(0.0D, -0.125D, 0.0D);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(search.minX, search.minY, search.minZ),
                new BlockPos(search.maxX, search.maxY, search.maxZ))) {
            BlockState state = level.getBlockState(p);
            VoxelShape shape = state.getShape(level, p);
            if (!shape.isEmpty() && shape.bounds().move(p).intersects(anchor)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAnchorBuried(World level, AxisAlignedBB box) {
        AxisAlignedBB slice = new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, box.minY + 0.015625D, box.maxZ).deflate(1.0E-7D);
        VoxelShape exposed = VoxelShapes.create(slice);
        for (VoxelShape collider : (Iterable<VoxelShape>) level.getBlockCollisions(null, slice)::iterator) {
            exposed = VoxelShapes.join(exposed, collider, IBooleanFunction.ONLY_FIRST);
            if (exposed.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCoveredBySuffocatingBlocks(World level, AxisAlignedBB box) {
        AxisAlignedBB inner = box.deflate(1.0E-7D);
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(inner.minX, inner.minY, inner.minZ),
                new BlockPos(inner.maxX, inner.maxY, inner.maxZ))) {
            if (!level.getBlockState(p).isSuffocating(level, p)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("color", this.getColor().getSerializedName());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        // Templates (abandoned camps) carry no block position: the cushion takes it from its own position.
        if (tag.contains("TileX")) {
            super.readAdditionalSaveData(tag);
        }
        this.setColor(DyeColor.byName(tag.getString("color"), DEFAULT_COLOR));
    }

    /** 26.x setInvulnerableTime(20): the item of a struck cushion survives the lightning, which hits for several ticks. */
    private static final class LightningDrop extends ItemEntity {
        private LightningDrop(World level, double x, double y, double z, ItemStack stack) {
            super(level, x, y, z, stack);
            this.setDefaultPickUpDelay();
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return this.tickCount < LIGHTNING_DROP_INVULNERABLE_TICKS || super.isInvulnerableTo(source);
        }

        @Override
        public void thunderHit(ServerWorld level, LightningBoltEntity lightning) {
            if (this.tickCount >= LIGHTNING_DROP_INVULNERABLE_TICKS) {
                super.thunderHit(level, lightning);
            }
        }
    }
}
