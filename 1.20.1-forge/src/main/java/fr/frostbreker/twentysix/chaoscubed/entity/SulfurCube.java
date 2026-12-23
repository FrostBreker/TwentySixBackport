package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

/**
 * Port of SulfurCube (26.2). 1.21.1 has no bounciness / friction_modifier / air_drag_modifier attributes and clamps
 * knockback_resistance to [0, 1], so the active {@link SulfurCubeArchetype} values are kept in fields and applied by
 * {@link #travel}, {@link #move} and {@link #knockback} (03 §5.2).
 */
public class SulfurCube extends AbstractCubeMob implements Bucketable, Shearable {
    /** 1.21.1 has a BODY slot; older versions keep the swallowed block in the chest slot (saved, synced and dropped alike). */
    public static final EquipmentSlot BODY_SLOT = EquipmentSlot.CHEST;
    private @Nullable Vec3 motionBeforeExplosion;
    public static final int PICKUP_TIMER_DURATION = 100;
    public static final double PUSH_DISTANCE_THRESHOLD = 1.3F;
    private static final double MAX_PLAYER_PUSH_SPEED = 0.5;
    private static final float PLAYER_PUSH_SPEED_SCALE_MULTIPLIER = 0.3F;
    private static final float VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER = 0.16F;
    private static final EntityDataAccessor<Integer> MAX_FUSE = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceKey<DamageType> SULFUR_CUBE_HOT = ResourceKey.create(Registries.DAMAGE_TYPE, TwentySixMod.id("sulfur_cube_hot"));
    private static final net.minecraft.resources.ResourceLocation EXPLOSION_RESISTANCE_ID = TwentySixMod.id("sulfur_cube_archetype_explosion_knockback_resistance");
    private static final double TEMPT_RANGE = 8.0;
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> !e.hasPickUpDelay() && e.isAlive() && isSwallowableItem(e.getItem());

    private int pickupTimer;
    private int pushSoundCooldown;
    private int fuse = -1;
    /** Active archetype (server side), or null without a swallowed block. */
    private @Nullable SulfurCubeArchetype archetype;
    private @Nullable ItemStack lastBodyItem;
    private boolean frostWalkerActive;
    /** Source and amount of the hurt in progress, for {@link #knockback} (26.x passes them as arguments). */
    private @Nullable DamageSource pendingSource;
    private float pendingDamage;

    public SulfurCube(EntityType<? extends SulfurCube> type, Level level) {
        super(type, level);
        this.lookControl = new SulfurCubeLookControl();
        this.moveControl = new SulfurCubeMoveControl(this);
        this.setCanPickUpLoot(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // 26.x tempt_range attribute (absent in 1.21.1): TEMPT_RANGE below.
        return Mob.createMobAttributes();
    }

    public static boolean checkSulfurCubeSpawnRules(EntityType<SulfurCube> type, LevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION
                || TwentySixConfig.get(TwentySixConfig.CC_ENABLED, true) && TwentySixConfig.get(TwentySixConfig.CC_ENABLE_SULFUR_CUBE, true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FROM_BUCKET, false);
        this.entityData.define(MAX_FUSE, -1);
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new SulfurCubeTemptGoal(this,
                stack -> this.isBaby() ? stack.is(CCTags.SULFUR_CUBE_FOOD) : isSwallowableItem(stack)));
        this.goalSelector.addGoal(3, new SulfurCubeSearchForItemsGoal(this));
    }

    // ------------------------------------------------------------------ state

    public boolean hasBodyItem() {
        return !this.getItemBySlot(BODY_SLOT).isEmpty();
    }

    public int getFuse() {
        return this.fuse;
    }

    public boolean isPrimed() {
        return this.fuse >= 0;
    }

    private boolean explosive() {
        return this.archetype != null && this.archetype.explodes();
    }

    public boolean canExplode() {
        return this.explosive() && this.isAlive() && !this.isPrimed();
    }

    private float knockbackResistance() {
        // 26.4.1: knockback_resistance (base 0) + (-speed), clamped to [-2, 1].
        return this.archetype == null ? 0.0F : Mth.clamp(-this.archetype.speed(), -2.0F, 1.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (MAX_FUSE.equals(accessor)) {
            this.fuse = this.entityData.get(MAX_FUSE);
        }
        super.onSyncedDataUpdated(accessor);
    }

    // ------------------------------------------------------------------ bucket

    @Override
    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    @Override
    public SoundEvent getPickupSound() {
        return CCSounds.ITEM_BUCKET_FILL_SULFUR_CUBE.get();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        ItemStack body = this.getItemBySlot(BODY_SLOT);
        CompoundTag tag = bucket.getOrCreateTag();
            tag.putInt("age", this.getAge());
            if (!body.isEmpty()) {
                // 26.x: data component sulfur_cube_content; here a tag of the bucket's entity data.
                tag.put("body_item", body.save(new CompoundTag()));
        }
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        this.setAge(tag.getInt("age"));
        if (tag.contains("body_item", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.of(tag.getCompound("body_item"));
                this.setItemSlot(BODY_SLOT, stack);
                this.setGuaranteedDrop(BODY_SLOT);
        }
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(CCItems.SULFUR_CUBE_BUCKET.get());
    }

    /** 26.x Bucketable.bucketMobPickup with canBePickedUpWithBucket = empty bucket (1.21.1 only takes a water bucket). */
    private InteractionResult bucketPickup(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.BUCKET) || !this.isAlive()) {
            return InteractionResult.PASS;
        }
        this.playSound(this.getPickupSound(), 1.0F, 1.0F);
        ItemStack bucket = this.getBucketItemStack();
        this.saveToBucketTag(bucket);
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, bucket, false));
        if (!this.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            net.minecraft.advancements.CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, bucket);
        }
        this.discard();
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // ------------------------------------------------------------------ misc overrides

    /** 26.x canBreatheUnderwater override (final in 1.21.1): NeoForge's drowning hook. */
    @Override
    public boolean canDrownInFluidType(net.minecraftforge.fluids.FluidType type) {
        return !this.hasBodyItem() && super.canDrownInFluidType(type);
    }

    @Override
    public double getFluidJumpThreshold() {
        return this.getBbHeight() * 0.2;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.hasBodyItem() || this.fromBucket();
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return this.hasBodyItem();
    }

    @Override
    public float maxUpStep() {
        return this.hasBodyItem() ? 0.0F : super.maxUpStep();
    }

    @Override
    public boolean canFreeze() {
        return !this.hasBodyItem() && super.canFreeze();
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override
    public int getExperienceReward() {
        return this.isBaby() ? 0 : 1 + this.random.nextInt(2);
    }

    @Override
    protected int getSplitCount() {
        return this.isPrimed() ? 0 : 2;
    }

    @Override
    protected @Nullable ParticleOptions getParticleType() {
        return CCParticles.SULFUR_CUBE_GOO.get();
    }

    @Override
    protected void setCubeMobHealth(int size) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(4 * size);
    }

    // ------------------------------------------------------------------ damage, fuse

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (this.level().isClientSide || this.isInvulnerableTo(source)) {
            return super.hurt(source, damage);
        }
        if (this.hasBodyItem()) {
            if (this.canExplode()) {
                Entity direct = source.getDirectEntity();
                if (source.is(DamageTypeTags.IS_FIRE) || direct instanceof AbstractArrow arrow && arrow.isOnFire()) {
                    this.primeTime(false);
                } else if (source.is(DamageTypeTags.IS_EXPLOSION)) {
                    this.primeTime(true);
                }
            }
            if (source.is(CCTags.SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO)) {
                if (!source.is(DamageTypeTags.IS_EXPLOSION)) {
                    this.dealDefaultKnockback(source, damage);
                }
                return true;
            }
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) && this.archetype != null && this.archetype.speed() < 0.0F) {
            this.motionBeforeExplosion = this.getDeltaMovement();
        }
        this.pendingSource = source;
        this.pendingDamage = damage;
        try {
            return super.hurt(source, damage);
        } finally {
            this.pendingSource = null;
        }
    }

    /** LivingEntity.hurt's knockback for damage the cube is immune to (26.x dealDefaultKnockback). */
    private void dealDefaultKnockback(DamageSource source, float damage) {
        Vec3 from = source.getSourcePosition();
        if (from == null) {
            return;
        }
        double xd = from.x - this.getX();
        double zd = from.z - this.getZ();
        while (xd * xd + zd * zd < 1.0E-4) {
            xd = (Math.random() - Math.random()) * 0.01;
            zd = (Math.random() - Math.random()) * 0.01;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION) && this.archetype != null && this.archetype.speed() < 0.0F) {
            this.motionBeforeExplosion = this.getDeltaMovement();
        }
        this.pendingSource = source;
        this.pendingDamage = damage;
        try {
            this.knockback(0.4F, xd, zd);
        } finally {
            this.pendingSource = null;
        }
    }

    @Override
    public void tick() {
        this.tickFuse();
        this.primeWhenOnPoweredPosition();
        if (!this.level().isClientSide) {
            this.refreshArchetype();
        }
        super.tick();
    }

    private void tickFuse() {
        if (this.fuse > 0) {
            --this.fuse;
        }
        if (this.explosive() && this.fuse == 0) {
            this.dropLeash(true, false);
            this.dead = true;
            if (this.level() instanceof ServerLevel level) {
                Level.ExplosionInteraction interaction = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                        ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
                level.explode(this, null, null, this.getX(), this.getY(0.0625), this.getZ(),
                        this.archetype.explosionPower(), false, interaction);
            }
            this.discard();
        }
    }

    private void primeWhenOnPoweredPosition() {
        if (this.level() instanceof ServerLevel level && this.canExplode()
                && level.getBestNeighborSignal(BlockPos.containing(this.position())) != 0) {
            this.primeTime(false);
        }
    }

    public boolean primeTime(boolean imminent) {
        if (this.explosive() && this.isAlive() && this.level() instanceof ServerLevel && !this.isPrimed()) {
            int max = this.archetype.fuse();
            // PrimedTnt.getRandomShortFuse (26.x) = the 1.21.1 formula of TNT hit by an explosion.
            int fuseTime = imminent ? this.random.nextInt(Math.max(1, max / 4)) + max / 8 : max;
            this.setInvulnerable(true);
            this.fuse = fuseTime;
            this.entityData.set(MAX_FUSE, fuseTime);
            this.playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.0F);
            this.gameEvent(GameEvent.PRIME_FUSE);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ archetype (26.x collectEquipmentChanges)

    /** Applies the archetype of the swallowed block when it changes (1.21.1 collectEquipmentChanges is private). */
    private void refreshArchetype() {
        ItemStack current = this.getItemBySlot(BODY_SLOT);
        if (this.lastBodyItem != null && ItemStack.isSameItemSameTags(this.lastBodyItem, current)) {
            return;
        }
        boolean hadBlock = this.lastBodyItem != null && !this.lastBodyItem.isEmpty();
        this.lastBodyItem = current.copy();
        if (!current.isEmpty()) {
            this.removeAllGoals(g -> true);
            this.setSpeed(0.0F);
        } else if (hadBlock) {
            this.removeAllGoals(g -> true);
            this.registerGoals();
        }
        this.archetype = SulfurCubeArchetype.of(current);
        this.frostWalkerActive = false;
    }

    /** 26.4 cold archetype: a Frost Walker I disk (radius 3) of frosted ice under the cube when on ground. */
    @Override
    protected void onChangedBlock(BlockPos pos) {
        super.onChangedBlock(pos);
        Level level = this.level();
        if (this.archetype == null || !this.archetype.frostWalker()) {
            return;
        }
        if (!this.onGround() || this.isPassenger()) {
            this.frostWalkerActive = false;
            return;
        }
        this.frostWalkerActive = true;
        BlockState frostedIce = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos center = pos.below();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, 0, -3), center.offset(3, 0, 3))) {
            if (p.distToCenterSqr(center.getX() + 0.5, p.getY() + 0.5, center.getZ() + 0.5) > 9.0) {
                continue;
            }
            if (level.getBlockState(p.above()).isAir() && level.getBlockState(p).is(Blocks.WATER)
                    && level.getFluidState(p).isSource()
                    && level.isUnobstructed(frostedIce, p, CollisionContext.empty())) {
                level.setBlockAndUpdate(p, frostedIce);
                level.scheduleTick(p, Blocks.FROSTED_ICE, Mth.nextInt(this.random, 60, 120));
                level.gameEvent(GameEvent.BLOCK_PLACE, p, GameEvent.Context.of(this, frostedIce));
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.motionBeforeExplosion != null) {
            // explosion_knockback_resistance (1.21.1 attribute): keep only part of the push of the explosion.
            double kept = this.archetype == null ? 1.0 : 1.0 - Mth.clamp(-this.archetype.speed(), 0.0F, 1.0F);
            Vec3 push = this.getDeltaMovement().subtract(this.motionBeforeExplosion);
            this.setDeltaMovement(this.motionBeforeExplosion.add(push.scale(kept)));
            this.motionBeforeExplosion = null;
        }
        if (this.pickupTimer > 0) {
            --this.pickupTimer;
        }
        if (this.pushSoundCooldown > 0) {
            --this.pushSoundCooldown;
        }
    }

    // ------------------------------------------------------------------ interactions

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (this.isBaby()) {
            if (held.is(CCTags.SULFUR_CUBE_FOOD) && this.getAge() < 0) {
                int age = this.getAge();
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-age), true);
                this.playSound(CCSounds.ENTITY_SMALL_SULFUR_CUBE_EAT.get(), 1.0F, 1.0F);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            return super.mobInteract(player, hand);
        }
        if (this.isPrimed()) {
            return InteractionResult.PASS;
        }
        if (this.canExplode() && (held.is(Items.FLINT_AND_STEEL) || held.is(Items.FIRE_CHARGE))) {
            this.primeTime(false);
            if (held.is(Items.FLINT_AND_STEEL)) {
                this.level().playSound(player, this.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F,
                        this.level().getRandom().nextFloat() * 0.4F + 0.8F);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            } else {
                this.level().playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F,
                        (this.level().getRandom().nextFloat() - this.level().getRandom().nextFloat()) * 0.2F + 1.0F);
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
            }
            player.awardStat(Stats.ITEM_USED.get(held.getItem()));
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (held.is(Items.SHEARS) && this.readyForShearing()) {
            if (!this.level().isClientSide) {
                this.shear(SoundSource.PLAYERS);
                this.gameEvent(GameEvent.SHEAR, player);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (isSwallowableItem(held)) {
            boolean worked = this.equipItem(held);
            if (worked) {
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
                this.gameEvent(GameEvent.ENTITY_INTERACT);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            return InteractionResult.PASS;
        }
        InteractionResult bucket = this.bucketPickup(player, hand);
        return bucket != InteractionResult.PASS ? bucket : super.mobInteract(player, hand);
    }

    /** Swallow one item of the stack (player or dispenser). */
    public boolean equipItem(ItemStack stack) {
        if (this.isBaby() || this.isPrimed()) {
            return false;
        }
        if (this.hasBodyItem()) {
            ItemStack swallowed = this.getItemBySlot(BODY_SLOT);
            if (stack.is(swallowed.getItem())) {
                return false;
            }
            if (!this.level().isClientSide) {
                this.spawnAtPassengerPoint(swallowed);
            }
        }
        if (!this.level().isClientSide) {
            this.setItemSlot(BODY_SLOT, stack.copyWithCount(1));
            this.setGuaranteedDrop(BODY_SLOT);
            this.refreshArchetype();
        }
        this.playSound(CCSounds.ENTITY_SULFUR_CUBE_ABSORB.get(), 1.0F, 1.0F);
        return true;
    }

    private @Nullable ItemEntity spawnAtPassengerPoint(ItemStack stack) {
        // 26.x spawns at the average passenger attachment point.
        return this.spawnAtLocation(stack, (float) (this.getBbHeight() - 0.015625 * this.getSize()));
    }

    @Override
    public void shear(SoundSource source) {
        ItemStack body = this.getItemBySlot(BODY_SLOT);
        this.setItemSlot(BODY_SLOT, ItemStack.EMPTY);
        if (this.spawnAtPassengerPoint(body) != null) {
            this.playSound(CCSounds.ENTITY_SULFUR_CUBE_EJECT.get(), 1.0F, 1.0F);
            this.pickupTimer = PICKUP_TIMER_DURATION;
        }
        this.refreshArchetype();
    }

    @Override
    public boolean readyForShearing() {
        return this.hasBodyItem() && !this.isPrimed();
    }

    // ------------------------------------------------------------------ pick up and equipment

    private static boolean isSwallowableItem(ItemStack stack) {
        return stack.is(CCTags.SULFUR_CUBE_SWALLOWABLE);
    }

    @Override
    public boolean canPickUpLoot() {
        return !this.hasBodyItem() && TwentySixConfig.get(TwentySixConfig.CC_SULFUR_CUBE_ABSORBS_DROPPED_BLOCKS, true);
    }

    /** Dispensers must not put a chestplate into the swallowed block slot. */
    @Override
    public boolean canTakeItem(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return this.getItemBySlot(BODY_SLOT).isEmpty() && isSwallowableItem(stack) && !this.isBaby();
    }

    @Override
    protected void pickUpItem(ItemEntity entity) {
        ItemStack stack = entity.getItem();
        if (this.canHoldItem(stack) && this.pickupTimer <= 0) {
            this.onItemPickup(entity);
            this.setItemSlot(BODY_SLOT, stack.split(1));
            this.playSound(CCSounds.ENTITY_SULFUR_CUBE_ABSORB.get(), 1.0F, 1.0F);
            this.setGuaranteedDrop(BODY_SLOT);
            this.take(entity, 1);
            if (stack.isEmpty()) {
                entity.discard();
            }
            this.refreshArchetype();
        }
    }

    // ------------------------------------------------------------------ sounds

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isTiny() ? CCSounds.ENTITY_SMALL_SULFUR_CUBE_HURT.get() : CCSounds.ENTITY_SULFUR_CUBE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isTiny() ? CCSounds.ENTITY_SMALL_SULFUR_CUBE_DEATH.get() : CCSounds.ENTITY_SULFUR_CUBE_DEATH.get();
    }

    @Override
    protected SoundEvent getSquishSound() {
        if (this.isTiny()) {
            return CCSounds.ENTITY_SMALL_SULFUR_CUBE_SQUISH.get();
        }
        return this.hasBodyItem() ? CCSounds.ENTITY_SULFUR_CUBE_BOUNCE.get() : CCSounds.ENTITY_SULFUR_CUBE_SQUISH.get();
    }

    @Override
    protected SoundEvent getJumpSound() {
        return this.isTiny() ? CCSounds.ENTITY_SMALL_SULFUR_CUBE_JUMP.get() : CCSounds.ENTITY_SULFUR_CUBE_JUMP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (!this.hasBodyItem()) {
            super.playStepSound(pos, state);
        }
    }

    private String soundSet() {
        return this.archetype == null ? SulfurCubeArchetype.DEFAULT_SOUND_SET : this.archetype.soundSet();
    }

    // ------------------------------------------------------------------ size and age

    @Override
    protected void setSpawnSize(ServerLevelAccessor level, DifficultyInstance difficulty) {
        this.setSize(this.isBaby() ? 1 : 2, true);
    }

    @Override
    public void setSize(int size, boolean updateHealth) {
        super.setSize(size, updateHealth);
        if (updateHealth && size == 1 && !this.isBaby()) {
            this.setBaby(true);
        }
    }

    @Override
    protected void setUpSplitCube(AbstractCubeMob cube, int halfSize, float xd, float zd) {
        super.setUpSplitCube(cube, halfSize, xd, zd);
        cube.setBaby(true);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        SulfurCube cube = CCEntities.SULFUR_CUBE.get().create(level);
        if (cube != null) {
            cube.setSize(1, true);
        }
        return cube;
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.isBaby()) {
            this.setSize(2, true);
        }
    }

    public boolean isFood(ItemStack stack) {
        return stack.is(CCTags.SULFUR_CUBE_FOOD);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("pickup_timer", this.pickupTimer);
        tag.putBoolean("from_bucket", this.fromBucket());
        tag.putInt("fuse", this.fuse);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        this.pickupTimer = tag.getInt("pickup_timer");
        this.setFromBucket(tag.getBoolean("from_bucket"));
        this.fuse = tag.contains("fuse") ? tag.getInt("fuse") : -1;
        this.entityData.set(MAX_FUSE, this.fuse);
        super.readAdditionalSaveData(tag);
    }

    // ------------------------------------------------------------------ contact and push

    @Override
    protected void doPush(Entity entity) {
        super.doPush(entity);
        this.applyContactDamage(entity);
    }

    private void applyContactDamage(Entity entity) {
        if (this.level() instanceof ServerLevel level && this.archetype != null && this.archetype.contactDamage() > 0.0F) {
            Entity source = entity instanceof Player ? this : null;
            entity.hurt(new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SULFUR_CUBE_HOT),
                    source), this.archetype.contactDamage());
        }
    }

    @Override
    public void playerTouch(Player player) {
        super.playerTouch(player);
        if (!this.hasBodyItem()) {
            return;
        }
        Entity pusher = player.isPassenger() ? player.getRootVehicle() : player;
        Vec3 cubeToPusher = this.position().subtract(pusher.position());
        double pusherFeet = pusher.getY();
        double cubeBottom = this.getY();
        double cubeTop = cubeBottom + this.getBbHeight();
        double pusherTop = pusherFeet + pusher.getBbHeight();
        if (cubeToPusher.horizontalDistance() < PUSH_DISTANCE_THRESHOLD && pusherFeet <= cubeTop && pusherTop > cubeBottom) {
            double knockback = Math.max(0.0, 1.0 - this.knockbackResistance());
            Vec3 horizontal = new Vec3(cubeToPusher.x, 0.0, cubeToPusher.z).normalize().scale(knockback);
            float scale = player.isPassenger() ? VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER : PLAYER_PUSH_SPEED_SCALE_MULTIPLIER;
            // 26.x getKnownSpeed: 1.21.1 tracks the client movement of a server player as getKnownMovement.
            double speed = Mth.clamp(fr.frostbreker.twentysix.common.compat.KnownMovement.of(player).length() * 2.0 * scale, 0.0, MAX_PLAYER_PUSH_SPEED);
            Vec3 push = new Vec3(horizontal.x, this.onGround() ? knockback * 0.3F : 0.0, horizontal.z).scale(speed);
            this.hasImpulse = true;
            float threshold = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_THRESHOLD : this.archetype.pushSoundThreshold();
            float cooldown = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_COOLDOWN : this.archetype.pushSoundCooldown();
            if (push.lengthSqr() > threshold * threshold && this.pushSoundCooldown <= 0) {
                this.pushSoundCooldown = (int) (cooldown * 20.0F);
                this.playSound(SulfurCubeArchetype.pushSound(this.soundSet()).get(), 1.0F, 1.0F);
            }
            this.addDeltaMovement(push);
            this.applyContactDamage(player);
        }
    }

    // ------------------------------------------------------------------ knockback (03 §4.3)

    @Override
    public void knockback(double power, double xd, double zd) {
        DamageSource source = this.pendingSource;
        if (!this.hasBodyItem()) {
            super.knockback(power, xd, zd);
            return;
        }
        if (source == null || source.getEntity() == null) {
            // 26.x vanilla path with the archetype's knockback resistance (which may be negative).
            super.knockback(power * (1.0 - this.knockbackResistance()), xd, zd);
            return;
        }
        Entity attacker = source.getEntity();
        float horizontalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_HORIZONTAL_POWER : this.archetype.horizontalPower();
        float verticalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_VERTICAL_POWER : this.archetype.verticalPower();
        Vec3 aim = attacker.getLookAngle().normalize();
        Vec2 newAngle = applyHorizontalHitAngleScale(1.6F, new Vec2((float) xd, (float) zd), attacker.getEyePosition(), aim,
                this.getBoundingBox().getCenter());
        Vec2 newPower = applyVerticalHitAnglePowerTransfer(0.5F, horizontalPower, verticalPower, attacker.getEyePosition(), aim,
                this.getBoundingBox().getCenter(), this.getBbHeight());
        newPower = applyVerticalPositionAnglePowerRotation(0.8F, newPower.x, newPower.y, horizontalPower, verticalPower,
                attacker.position(), this.position());
        float multiplier = Mth.sqrt(this.pendingDamage);
        float resistance = this.knockbackResistance();
        float h = newPower.x * multiplier * (1.0F - resistance) * 0.4F;
        float v = newPower.y * multiplier * (1.0F - resistance);
        h = Mth.clamp(h, -128.0F, 128.0F);
        v = Mth.clamp(v, -128.0F, 128.0F);
        this.hasImpulse = true;
        Vec3 horizontal = new Vec3(newAngle.x, 0.0, newAngle.y).normalize().scale(h);
        this.addDeltaMovement(new Vec3(-horizontal.x, v * 1.2, -horizontal.z));
        this.playSound(SulfurCubeArchetype.hitSound(this.soundSet()).get(), 1.0F, 1.0F);
    }

    private static Vec2 rotate(Vec2 v, double angle) {
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        return new Vec2(v.x * cos - v.y * sin, v.x * sin + v.y * cos);
    }

    private static Vec2 applyHorizontalHitAngleScale(float scale, Vec2 original, Vec3 attackerPos, Vec3 aim, Vec3 targetCenter) {
        Vec3 toTarget = targetCenter.subtract(attackerPos).normalize();
        float diff = (float) Math.atan2(aim.x * toTarget.z - aim.z * toTarget.x, aim.x * toTarget.x + aim.z * toTarget.z);
        return rotate(original, diff * scale);
    }

    private static Vec2 applyVerticalHitAnglePowerTransfer(float scale, float horizontalPower, float verticalPower, Vec3 attackerPos,
                                                           Vec3 aim, Vec3 targetCenter, float targetHeight) {
        float half = 0.5F * targetHeight;
        Vec3 toTop = targetCenter.add(0.0, half, 0.0).subtract(attackerPos).normalize();
        Vec3 toBottom = targetCenter.add(0.0, -half, 0.0).subtract(attackerPos).normalize();
        float factor = (float) Mth.clampedMap(aim.y, toTop.y, toBottom.y, -1.0, 1.0);
        float ratio = Math.abs(factor * scale);
        if (factor < 0.0F) {
            ratio = -ratio;
        }
        return new Vec2(horizontalPower * (1.0F - ratio), verticalPower * (1.0F + ratio));
    }

    private static Vec2 applyVerticalPositionAnglePowerRotation(float scale, float horizontalPower, float verticalPower,
                                                                float originalHorizontal, float originalVertical,
                                                                Vec3 attackerFeet, Vec3 targetFeet) {
        Vec3 delta = targetFeet.subtract(attackerFeet);
        float angle = (float) Math.atan2(-delta.y, delta.horizontalDistance());
        Vec2 rotated = rotate(new Vec2(horizontalPower, verticalPower), -angle * scale);
        float hr = originalHorizontal > 0.0F ? Mth.abs(rotated.x) / originalHorizontal : 0.0F;
        float vr = originalVertical > 0.0F ? Mth.abs(rotated.y) / originalVertical : 0.0F;
        float max = Math.max(hr, vr);
        if (max > 1.0F) {
            rotated = rotated.scale(1.0F / max);
        }
        return rotated;
    }

    // ------------------------------------------------------------------ physics (03 §5)

    private static float computeModifiedFriction(float friction, float modifier) {
        return Mth.clamp(1.0F - (1.0F - friction) * modifier, 0.0F, 1.0F);
    }

    private float airDrag() {
        // omnidirectionalAirMover() == hasBodyItem(): the horizontal base 0.91 applies vertically too.
        return computeModifiedFriction(0.91F, this.archetype == null ? 1.0F : this.archetype.drag());
    }

    @Override
    public void travel(Vec3 input) {
        if (!this.hasBodyItem() || !this.isControlledByLocalInstance()) {
            super.travel(input);
            return;
        }
        if (this.isInWater() || this.isInLava()) {
            super.travel(input);
            // 26.x travelInFluid: buoyant archetypes float.
            if (this.archetype != null && this.archetype.buoyant()) {
                float vibe = 0.2F * Mth.sin(this.tickCount * 0.4F);
                double immersion = this.getFluidHeight(this.isInWater() ? FluidTags.WATER : FluidTags.LAVA)
                        - this.getFluidJumpThreshold() + vibe;
                if (immersion > 0.0) {
                    this.addDeltaMovement(new Vec3(0.0, Math.min(1.0, immersion) * 0.04F, 0.0));
                }
            }
            return;
        }
        // 26.4.1 LivingEntity.travelInAir with the archetype's friction and air drag modifiers.
        float frictionModifier = this.archetype == null ? 1.0F : this.archetype.friction();
        BlockPos below = this.getBlockPosBelowThatAffectsMyMovement();
        float blockFriction = this.onGround()
                ? computeModifiedFriction(this.level().getBlockState(below).getFriction(this.level(), below, this), frictionModifier)
                : 1.0F;
        Vec3 movement = this.handleRelativeFrictionAndCalculateMovement(input, blockFriction);
        double y = movement.y;
        if (this.hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION)) {
            y += (0.05 * (this.getEffect(net.minecraft.world.effect.MobEffects.LEVITATION).getAmplifier() + 1) - movement.y) * 0.2;
        } else if (this.level().isClientSide && !this.level().hasChunkAt(below)) {
            y = this.getY() > this.level().getMinBuildHeight() ? -0.1 : 0.0;
        } else {
            y -= this.gravityValue();
        }
        float drag = this.airDrag();
        float horizontal = blockFriction * drag;
        this.setDeltaMovement(movement.x * horizontal, y * drag, movement.z * horizontal);
        this.calculateEntityAnimation(true);
    }

    @Override
    public void move(MoverType type, Vec3 delta) {
        if (!this.hasBodyItem() || this.noPhysics) {
            super.move(type, delta);
            return;
        }
        Vec3 before = this.getDeltaMovement();
        Vec3 start = this.position();
        super.move(type, delta);
        Vec3 moved = this.position().subtract(start);
        boolean xCollision = !Mth.equal(delta.x, moved.x);
        boolean zCollision = !Mth.equal(delta.z, moved.z);
        if (Math.abs(delta.y) > 0.0 && this.verticalCollision || xCollision || zCollision) {
            this.restituteMovementAfterCollisions(before, xCollision, zCollision, moved);
        }
    }

    private double gravityValue() {
        return this.isNoGravity() ? 0.0 : this.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
    }

    /** 26.4.1 Entity.restituteMovementAfterCollisions, from the velocity before 1.21.1 zeroed it. */
    private void restituteMovementAfterCollisions(Vec3 velocity, boolean xCollision, boolean zCollision, Vec3 movement) {
        double r = this.isSuppressingBounce() || this.archetype == null ? 0.0 : Mth.clamp(this.archetype.bounce(), 0.0F, 1.0F);
        Vec3 result = this.getDeltaMovement();
        if (xCollision) {
            result = new Vec3(-velocity.x * r, result.y, result.z);
        }
        if (zCollision) {
            result = new Vec3(result.x, result.y, -velocity.z * r);
        }
        if (this.verticalCollision) {
            BlockState effect = this.level().getBlockState(this.getOnPosLegacy());
            if (this.verticalCollisionBelow) {
                r = -velocity.y > this.gravityValue() && !this.isSuppressingBounce() && !effect.is(CCTags.SUPPRESSES_BOUNCE)
                        ? Math.max(r, blockBounciness(effect.getBlock())) : 0.0;
            }
            double gravityCompensation;
            double drag;
            if (r > 0.0 && velocity.y != 0.0) {
                double part = movement.y / velocity.y;
                gravityCompensation = part * this.gravityValue();
                drag = Mth.lerp(part, 1.0, this.airDrag());
            } else {
                gravityCompensation = 0.0;
                drag = 1.0;
            }
            result = new Vec3(result.x, (gravityCompensation - velocity.y) * drag * r, result.z);
        }
        this.setDeltaMovement(result);
    }

    /** 03 §5.2: slime block 1.0 (its own 1.21.1 bounce is overridden here), beds 0.75 (05 §4.1), otherwise 0. */
    private static double blockBounciness(Block block) {
        if (block == Blocks.SLIME_BLOCK) {
            return 1.0;
        }
        return block instanceof BedBlock ? 0.75 : 0.0;
    }

    // ------------------------------------------------------------------ controls and goals

    private class SulfurCubeLookControl extends LookControl {
        SulfurCubeLookControl() {
            super(SulfurCube.this);
        }

        @Override
        public void tick() {
            if (!SulfurCube.this.hasBodyItem()) {
                super.tick();
            } else {
                float close = Mth.wrapDegrees(SulfurCube.this.getYRot());
                // 26.x Mth.wrapDegrees90: snap the full cube to the closest quarter turn.
                float quarter = close - Math.round(close / 90.0F) * 90.0F;
                SulfurCube.this.setYRot(SulfurCube.this.getYRot() - quarter);
                SulfurCube.this.setYHeadRot(SulfurCube.this.getYRot());
            }
        }
    }

    private static class SulfurCubeMoveControl extends CubeMobMoveControl {
        private final SulfurCube cube;

        SulfurCubeMoveControl(SulfurCube cube) {
            super(cube);
            this.cube = cube;
        }

        @Override
        public void tick() {
            if (!this.cube.hasBodyItem()) {
                super.tick();
            }
        }
    }

    private static class SulfurCubeSearchForItemsGoal extends Goal {
        private final SulfurCube cube;
        private @Nullable ItemEntity targetItem;

        SulfurCubeSearchForItemsGoal(SulfurCube cube) {
            this.cube = cube;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.cube.isBaby() || this.cube.pickupTimer > 0 || !this.cube.canPickUpLoot()) {
                return false;
            }
            List<ItemEntity> items = this.cube.level().getEntitiesOfClass(ItemEntity.class, this.cube.getBoundingBox().inflate(8.0), ALLOWED_ITEMS);
            this.targetItem = null;
            double best = Double.MAX_VALUE;
            for (ItemEntity item : items) {
                double d = item.distanceToSqr(this.cube);
                if (d < best) {
                    best = d;
                    this.targetItem = item;
                }
            }
            return this.targetItem != null;
        }

        @Override
        public void tick() {
            if (this.targetItem != null) {
                this.cube.lookAt(this.targetItem, 10.0F, 10.0F);
            }
            if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                control.setDirection(this.cube.getYRot(), true);
            }
        }
    }

    /** 26.x TemptGoal.ForNonPathfinders: turn to the player and jump towards it instead of path finding. */
    private static class SulfurCubeTemptGoal extends Goal {
        private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();
        private final SulfurCube cube;
        private final Predicate<ItemStack> items;
        private final TargetingConditions targeting;
        private @Nullable Player player;
        private int calmDown;

        SulfurCubeTemptGoal(SulfurCube cube, Predicate<ItemStack> items) {
            this.cube = cube;
            this.items = items;
            this.targeting = TEMPT_TARGETING.copy().selector(this::shouldFollow);
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        private boolean shouldFollow(net.minecraft.world.entity.LivingEntity entity) {
            return this.items.test(entity.getMainHandItem()) || this.items.test(entity.getOffhandItem());
        }

        @Override
        public boolean canUse() {
            if (this.calmDown > 0) {
                --this.calmDown;
                return false;
            }
            this.targeting.range(TEMPT_RANGE);
            this.player = this.cube.level().getNearestPlayer(this.targeting, this.cube);
            return this.player != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.player = null;
            this.calmDown = reducedTickDelay(100);
            if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(0.0);
            }
        }

        @Override
        public void tick() {
            if (this.player == null) {
                return;
            }
            if (this.cube.distanceToSqr(this.player) < 1.0) {
                if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                    control.setWantedMovement(0.0);
                }
            } else {
                this.cube.lookAt(this.player, 10.0F, 10.0F);
                if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                    control.setDirection(this.cube.getYRot(), true);
                }
            }
        }
    }

    /** InteractionHand to EquipmentSlot (1.21.5+ has InteractionHand.asEquipmentSlot). */
    private static final class LivingEntityHelper {
        static EquipmentSlot slot(InteractionHand hand) {
            return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        }
    }
}
