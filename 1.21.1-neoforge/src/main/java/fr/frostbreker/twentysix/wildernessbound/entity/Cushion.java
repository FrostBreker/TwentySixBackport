package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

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
    private static final EntityDataAccessor<Byte> DATA_COLOR = SynchedEntityData.defineId(Cushion.class, EntityDataSerializers.BYTE);
    private int ticksSinceLastCheck;

    public Cushion(EntityType<? extends Cushion> type, Level level) {
        super(type, level);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLOR));
    }

    public void setColor(DyeColor color) {
        this.entityData.set(DATA_COLOR, (byte) color.getId());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_COLOR, (byte) DEFAULT_COLOR.getId());
    }

    @Override
    public void tick() {
        if (this.level() instanceof ServerLevel level) {
            this.checkBelowWorld();
            if (this.ticksSinceLastCheck++ >= CHECK_INTERVAL) {
                this.ticksSinceLastCheck = 0;
                this.tickAtCheckInterval(level);
                if (!this.isRemoved() && !this.survives()) {
                    this.discard();
                    this.dropItem(null);
                }
            }
        }
    }

    /** Fluid effects (lava sets on fire and burns, water puts out), then the fire check. */
    private void tickAtCheckInterval(ServerLevel level) {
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

    public void destroyIfInFire(ServerLevel level) {
        if (this.isRemoved()) {
            return;
        }
        AABB box = this.getBoundingBox().deflate(1.0E-7D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (level.getBlockState(p).is(BlockTags.FIRE)) {
                this.hurt(this.damageSources().inFire(), 1.0F);
                return;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (source.getEntity() instanceof Player player) {
            if (!player.mayBuild()) {
                return false;
            }
            if (this.level() instanceof ServerLevel level && !level.mayInteract(player, this.pos)) {
                return false;
            }
        }
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (this.level() instanceof ServerLevel level && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                && source.getEntity() instanceof Mob) {
            return false;
        }
        return super.hurt(source, damage);
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        Entity direct = explosion.getDirectSourceEntity();
        return direct != null && direct.isInWater() || super.ignoreExplosion(explosion);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive() || this.isVehicle()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && player.startRiding(this)) {
            this.playSound(WBSounds.ENTITY_CUSHION_SIT.get());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && this.getRemovalReason() == null) {
            this.playSound(WBSounds.ENTITY_CUSHION_GET_UP.get());
        }
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
        if (!this.isRemoved()) {
            this.kill();
            this.dropItem(lightning);
        }
    }

    @Override
    public void dropItem(@Nullable Entity causedBy) {
        this.playSound(WBSounds.ENTITY_CUSHION_BREAK.get());
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Block wool = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(this.getColor().getName() + "_wool"));
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wool.defaultBlockState()), this.getX(),
                this.getY(2.0D / 3.0D), this.getZ(), 10, this.getBbWidth() / 4.0F, this.getBbHeight() / 4.0F,
                this.getBbWidth() / 4.0F, 0.05D);
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            return;
        }
        if (causedBy instanceof Player player && player.hasInfiniteMaterials()) {
            return;
        }
        if (causedBy instanceof LightningBolt) {
            level.addFreshEntity(new LightningDrop(level, this.getX(), this.getY(), this.getZ(), this.getCushionItemStack()));
        } else {
            this.spawnAtLocation(this.getCushionItemStack());
        }
    }

    private ItemStack getCushionItemStack() {
        ItemStack stack = new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
        if (this.hasCustomName()) {
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, this.getCustomName());
        }
        return stack;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
    }

    @Override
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
        this.setBoundingBox(this.makeBoundingBox());
    }

    @Override
    public boolean survives() {
        return wouldSurviveAt(this.level(), this.getBoundingBox());
    }

    public static boolean canBePlacedAt(Level level, AABB box) {
        return wouldSurviveAt(level, box) && !isAnchorBuried(level, box);
    }

    public static boolean wouldSurviveAt(Level level, AABB box) {
        return hasAnchorBelow(level, box) && !isCoveredBySuffocatingBlocks(level, box);
    }

    /** A block whose outline touches the 1/64 slice under the cushion (searched 1/8 lower). */
    private static boolean hasAnchorBelow(Level level, AABB box) {
        AABB anchor = new AABB(box.minX, box.minY - 0.015625D, box.minZ, Math.nextDown(box.maxX), box.minY, Math.nextDown(box.maxZ));
        AABB search = anchor.expandTowards(0.0D, -0.125D, 0.0D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(search.minX, search.minY, search.minZ),
                BlockPos.containing(search.maxX, search.maxY, search.maxZ))) {
            BlockState state = level.getBlockState(p);
            VoxelShape shape = state.getShape(level, p);
            if (!shape.isEmpty() && shape.bounds().move(p).intersects(anchor)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAnchorBuried(Level level, AABB box) {
        AABB slice = new AABB(box.minX, box.minY, box.minZ, box.maxX, box.minY + 0.015625D, box.maxZ).deflate(1.0E-7D);
        VoxelShape exposed = Shapes.create(slice);
        for (VoxelShape collider : level.getBlockCollisions(null, slice)) {
            exposed = Shapes.join(exposed, collider, BooleanOp.ONLY_FIRST);
            if (exposed.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCoveredBySuffocatingBlocks(Level level, AABB box) {
        AABB inner = box.deflate(1.0E-7D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(inner.minX, inner.minY, inner.minZ),
                BlockPos.containing(inner.maxX, inner.maxY, inner.maxZ))) {
            if (!level.getBlockState(p).isSuffocating(level, p)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("color", this.getColor().getSerializedName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        // Templates (abandoned camps) carry no block position: the cushion takes it from its own position.
        if (tag.contains("TileX")) {
            super.readAdditionalSaveData(tag);
        }
        this.setColor(DyeColor.byName(tag.getString("color"), DEFAULT_COLOR));
    }

    /** 26.x setInvulnerableTime(20): the item of a struck cushion survives the lightning, which hits for several ticks. */
    private static final class LightningDrop extends ItemEntity {
        private LightningDrop(Level level, double x, double y, double z, ItemStack stack) {
            super(level, x, y, z, stack);
            this.setDefaultPickUpDelay();
        }

        @Override
        public boolean isInvulnerableTo(DamageSource source) {
            return this.tickCount < LIGHTNING_DROP_INVULNERABLE_TICKS || super.isInvulnerableTo(source);
        }

        @Override
        public void thunderHit(ServerLevel level, LightningBolt lightning) {
            if (this.tickCount >= LIGHTNING_DROP_INVULNERABLE_TICKS) {
                super.thunderHit(level, lightning);
            }
        }
    }
}
