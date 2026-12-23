package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.common.compat.Damage;
import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.init.CCEntities;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.IParticleData;
import net.minecraft.util.registry.Registry;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.RegistryKey;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.MathHelper;
import java.util.Random;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.IShearable;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.LookController;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.EntityPredicate;
import fr.frostbreker.twentysix.common.compat.Bucketable;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DrinkHelper;
import net.minecraft.item.Items;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IServerWorld;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.vector.Vector2f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.shapes.ISelectionContext;
import javax.annotation.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

/**
 * Port of SulfurCube (26.2). 1.21.1 has no bounciness / friction_modifier / air_drag_modifier attributes and clamps
 * knockback_resistance to [0, 1], so the active {@link SulfurCubeArchetype} values are kept in fields and applied by
 * {@link #travel}, {@link #move} and {@link #knockback} (03 §5.2).
 */
public class SulfurCube extends AbstractCubeMob implements Bucketable, IShearable {
    /** 1.21.1 has a BODY slot; older versions keep the swallowed block in the chest slot (saved, synced and dropped alike). */
    public static final EquipmentSlotType BODY_SLOT = EquipmentSlotType.CHEST;
    private @Nullable Vector3d motionBeforeExplosion;
    public static final int PICKUP_TIMER_DURATION = 100;
    public static final double PUSH_DISTANCE_THRESHOLD = 1.3F;
    private static final double MAX_PLAYER_PUSH_SPEED = 0.5;
    private static final float PLAYER_PUSH_SPEED_SCALE_MULTIPLIER = 0.3F;
    private static final float VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER = 0.16F;
    private static final DataParameter<Integer> MAX_FUSE = EntityDataManager.defineId(SulfurCube.class, DataSerializers.INT);
    private static final DataParameter<Boolean> FROM_BUCKET = EntityDataManager.defineId(SulfurCube.class, DataSerializers.BOOLEAN);
    private static final net.minecraft.util.ResourceLocation EXPLOSION_RESISTANCE_ID = TwentySixMod.id("sulfur_cube_archetype_explosion_knockback_resistance");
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

    public SulfurCube(EntityType<? extends SulfurCube> type, World level) {
        super(type, level);
        this.lookControl = new SulfurCubeLookControl();
        this.moveControl = new SulfurCubeMoveControl(this);
        this.setCanPickUpLoot(true);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        // 26.x tempt_range attribute (absent in 1.21.1): TEMPT_RANGE below.
        return MobEntity.createMobAttributes();
    }

    public static boolean checkSulfurCubeSpawnRules(EntityType<SulfurCube> type, IWorld level, SpawnReason spawnType,
                                                    BlockPos pos, Random random) {
        return spawnType != SpawnReason.NATURAL && spawnType != SpawnReason.CHUNK_GENERATION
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
                stack -> this.isBaby() ? Compat.is(stack, CCTags.SULFUR_CUBE_FOOD) : isSwallowableItem(stack)));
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
        return this.archetype == null ? 0.0F : MathHelper.clamp(-this.archetype.speed(), -2.0F, 1.0F);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> accessor) {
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
        CompoundNBT tag = bucket.getOrCreateTag();
            tag.putInt("age", this.getAge());
            if (!body.isEmpty()) {
                // 26.x: data component sulfur_cube_content; here a tag of the bucket's entity data.
                tag.put("body_item", body.save(new CompoundNBT()));
        }
    }

    @Override
    public void loadFromBucketTag(CompoundNBT tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        this.setAge(tag.getInt("age"));
        if (tag.contains("body_item", 10)) {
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
    private ActionResultType bucketPickup(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!Compat.is(held, Items.BUCKET) || !this.isAlive()) {
            return ActionResultType.PASS;
        }
        this.playSound(this.getPickupSound(), 1.0F, 1.0F);
        ItemStack bucket = this.getBucketItemStack();
        this.saveToBucketTag(bucket);
        player.setItemInHand(hand, DrinkHelper.createFilledResult(held, player, bucket, false));
        if (!this.level.isClientSide && player instanceof net.minecraft.entity.player.ServerPlayerEntity serverPlayer) {
            net.minecraft.advancements.CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, bucket);
        }
        this.remove();
        return ActionResultType.sidedSuccess(this.level.isClientSide);
    }

    // ------------------------------------------------------------------ misc overrides

    @Override
    public boolean canBreatheUnderwater() {
        return this.hasBodyItem() || super.canBreatheUnderwater();
    }

    @Override
    public double getFluidJumpThreshold() {
        return this.getBbHeight() * 0.2;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.hasBodyItem() || this.fromBucket();
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return this.hasBodyItem();
    }

    @Override
    public SoundCategory getSoundSource() {
        return SoundCategory.NEUTRAL;
    }

    @Override
    protected int getExperienceReward(PlayerEntity killer) {
        return this.isBaby() ? 0 : 1 + this.random.nextInt(2);
    }

    @Override
    protected int getSplitCount() {
        return this.isPrimed() ? 0 : 2;
    }

    @Override
    protected @Nullable IParticleData getParticleType() {
        return CCParticles.SULFUR_CUBE_GOO.get();
    }

    @Override
    protected void setCubeMobHealth(int size) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(4 * size);
    }

    // ------------------------------------------------------------------ damage, fuse

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (this.level.isClientSide || this.isInvulnerableTo(source)) {
            return super.hurt(source, damage);
        }
        if (this.hasBodyItem()) {
            if (this.canExplode()) {
                Entity direct = source.getDirectEntity();
                if (source.isFire() || direct instanceof AbstractArrowEntity arrow && arrow.isOnFire()) {
                    this.primeTime(false);
                } else if (source.isExplosion()) {
                    this.primeTime(true);
                }
            }
            if (Damage.isSulfurCubeWithBlockImmuneTo(source)) {
                if (!source.isExplosion()) {
                    this.dealDefaultKnockback(source, damage);
                }
                return true;
            }
        }
        if (source.isExplosion() && this.archetype != null && this.archetype.speed() < 0.0F) {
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
        Vector3d from = source.getSourcePosition();
        if (from == null) {
            return;
        }
        double xd = from.x - this.getX();
        double zd = from.z - this.getZ();
        while (xd * xd + zd * zd < 1.0E-4) {
            xd = (Math.random() - Math.random()) * 0.01;
            zd = (Math.random() - Math.random()) * 0.01;
        }
        if (source.isExplosion() && this.archetype != null && this.archetype.speed() < 0.0F) {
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
        if (!this.level.isClientSide) {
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
            if (this.level instanceof ServerWorld level) {
                Explosion.Mode interaction = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                        ? Explosion.Mode.BREAK : Explosion.Mode.NONE;
                level.explode(this, null, null, this.getX(), this.getY(0.0625), this.getZ(),
                        this.archetype.explosionPower(), false, interaction);
            }
            this.remove();
        }
    }

    private void primeWhenOnPoweredPosition() {
        if (this.level instanceof ServerWorld level && this.canExplode()
                && level.getBestNeighborSignal(new BlockPos(this.position())) != 0) {
            this.primeTime(false);
        }
    }

    public boolean primeTime(boolean imminent) {
        if (this.explosive() && this.isAlive() && this.level instanceof ServerWorld && !this.isPrimed()) {
            int max = this.archetype.fuse();
            // PrimedTnt.getRandomShortFuse (26.x) = the 1.21.1 formula of TNT hit by an explosion.
            int fuseTime = imminent ? this.random.nextInt(Math.max(1, max / 4)) + max / 8 : max;
            this.setInvulnerable(true);
            this.fuse = fuseTime;
            this.entityData.set(MAX_FUSE, fuseTime);
            this.playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ archetype (26.x collectEquipmentChanges)

    /** Applies the archetype of the swallowed block when it changes (1.21.1 collectEquipmentChanges is private). */
    private void refreshArchetype() {
        ItemStack current = this.getItemBySlot(BODY_SLOT);
        if (this.lastBodyItem != null && (ItemStack.isSame(this.lastBodyItem, current) && ItemStack.tagMatches(this.lastBodyItem, current))) {
            return;
        }
        boolean hadBlock = this.lastBodyItem != null && !this.lastBodyItem.isEmpty();
        this.lastBodyItem = current.copy();
        this.maxUpStep = current.isEmpty() ? 0.6F : 0.0F;
        if (!current.isEmpty()) {
            fr.frostbreker.twentysix.common.compat.Compat.removeGoals(this.goalSelector, g -> true);
            this.setSpeed(0.0F);
        } else if (hadBlock) {
            fr.frostbreker.twentysix.common.compat.Compat.removeGoals(this.goalSelector, g -> true);
            this.registerGoals();
        }
        this.archetype = SulfurCubeArchetype.of(current);
        this.frostWalkerActive = false;
    }

    /** 26.4 cold archetype: a Frost Walker I disk (radius 3) of frosted ice under the cube when on ground. */
    @Override
    protected void onChangedBlock(BlockPos pos) {
        super.onChangedBlock(pos);
        World level = this.level;
        if (this.archetype == null || !this.archetype.frostWalker()) {
            return;
        }
        if (!this.isOnGround() || this.isPassenger()) {
            this.frostWalkerActive = false;
            return;
        }
        this.frostWalkerActive = true;
        BlockState frostedIce = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos center = pos.below();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, 0, -3), center.offset(3, 0, 3))) {
            if (p.distSqr(center.getX() + 0.5, p.getY() + 0.5, center.getZ() + 0.5, true) > 9.0) {
                continue;
            }
            if (level.getBlockState(p.above()).isAir() && level.getBlockState(p).is(Blocks.WATER)
                    && level.getFluidState(p).isSource()
                    && level.isUnobstructed(frostedIce, p, ISelectionContext.empty())) {
                level.setBlockAndUpdate(p, frostedIce);
                level.getBlockTicks().scheduleTick(p, Blocks.FROSTED_ICE, MathHelper.nextInt(this.random, 60, 120));
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.motionBeforeExplosion != null) {
            // explosion_knockback_resistance (1.21.1 attribute): keep only part of the push of the explosion.
            double kept = this.archetype == null ? 1.0 : 1.0 - MathHelper.clamp(-this.archetype.speed(), 0.0F, 1.0F);
            Vector3d push = this.getDeltaMovement().subtract(this.motionBeforeExplosion);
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
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (this.isBaby()) {
            if (Compat.is(held, CCTags.SULFUR_CUBE_FOOD) && this.getAge() < 0) {
                int age = this.getAge();
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
                this.ageUp((int) (-age / 20 * 0.1F), true);
                this.playSound(CCSounds.ENTITY_SMALL_SULFUR_CUBE_EAT.get(), 1.0F, 1.0F);
                return ActionResultType.sidedSuccess(this.level.isClientSide);
            }
            return super.mobInteract(player, hand);
        }
        if (this.isPrimed()) {
            return ActionResultType.PASS;
        }
        if (this.canExplode() && (Compat.is(held, Items.FLINT_AND_STEEL) || Compat.is(held, Items.FIRE_CHARGE))) {
            this.primeTime(false);
            if (Compat.is(held, Items.FLINT_AND_STEEL)) {
                this.level.playSound(player, this.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F,
                        this.level.getRandom().nextFloat() * 0.4F + 0.8F);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            } else {
                this.level.playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F,
                        (this.level.getRandom().nextFloat() - this.level.getRandom().nextFloat()) * 0.2F + 1.0F);
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
            }
            player.awardStat(Stats.ITEM_USED.get(held.getItem()));
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        if (Compat.is(held, Items.SHEARS) && this.readyForShearing()) {
            if (!this.level.isClientSide) {
                this.shear(SoundCategory.PLAYERS);
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        if (isSwallowableItem(held)) {
            boolean worked = this.equipItem(held);
            if (worked) {
                fr.frostbreker.twentysix.common.compat.Compat.consume(held, player);
                return ActionResultType.sidedSuccess(this.level.isClientSide);
            }
            return ActionResultType.PASS;
        }
        ActionResultType bucket = this.bucketPickup(player, hand);
        return bucket != ActionResultType.PASS ? bucket : super.mobInteract(player, hand);
    }

    /** Swallow one item of the stack (player or dispenser). */
    public boolean equipItem(ItemStack stack) {
        if (this.isBaby() || this.isPrimed()) {
            return false;
        }
        if (this.hasBodyItem()) {
            ItemStack swallowed = this.getItemBySlot(BODY_SLOT);
            if (Compat.is(stack, swallowed.getItem())) {
                return false;
            }
            if (!this.level.isClientSide) {
                this.spawnAtPassengerPoint(swallowed);
            }
        }
        if (!this.level.isClientSide) {
            this.setItemSlot(BODY_SLOT, fr.frostbreker.twentysix.common.compat.Compat.copyWithCount(stack, 1));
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
    public void shear(SoundCategory source) {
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
        return Compat.is(stack, CCTags.SULFUR_CUBE_SWALLOWABLE);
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
                entity.remove();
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
    protected void setSpawnSize(IServerWorld level, DifficultyInstance difficulty) {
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
    public @Nullable AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity partner) {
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
        return Compat.is(stack, CCTags.SULFUR_CUBE_FOOD);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("pickup_timer", this.pickupTimer);
        tag.putBoolean("from_bucket", this.fromBucket());
        tag.putInt("fuse", this.fuse);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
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
        if (this.level instanceof ServerWorld level && this.archetype != null && this.archetype.contactDamage() > 0.0F) {
            Entity source = entity instanceof PlayerEntity ? this : null;
            entity.hurt(Damage.sulfurCubeHot(source), this.archetype.contactDamage());
        }
    }

    @Override
    public void playerTouch(PlayerEntity player) {
        super.playerTouch(player);
        if (!this.hasBodyItem()) {
            return;
        }
        Entity pusher = player.isPassenger() ? player.getRootVehicle() : player;
        Vector3d cubeToPusher = this.position().subtract(pusher.position());
        double pusherFeet = pusher.getY();
        double cubeBottom = this.getY();
        double cubeTop = cubeBottom + this.getBbHeight();
        double pusherTop = pusherFeet + pusher.getBbHeight();
        if (Math.sqrt(Entity.getHorizontalDistanceSqr(cubeToPusher)) < PUSH_DISTANCE_THRESHOLD && pusherFeet <= cubeTop && pusherTop > cubeBottom) {
            double knockback = Math.max(0.0, 1.0 - this.knockbackResistance());
            Vector3d horizontal = new Vector3d(cubeToPusher.x, 0.0, cubeToPusher.z).normalize().scale(knockback);
            float scale = player.isPassenger() ? VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER : PLAYER_PUSH_SPEED_SCALE_MULTIPLIER;
            // 26.x getKnownSpeed: 1.21.1 tracks the client movement of a server player as getKnownMovement.
            double speed = MathHelper.clamp(fr.frostbreker.twentysix.common.compat.KnownMovement.of(player).length() * 2.0 * scale, 0.0, MAX_PLAYER_PUSH_SPEED);
            Vector3d push = new Vector3d(horizontal.x, this.isOnGround() ? knockback * 0.3F : 0.0, horizontal.z).scale(speed);
            this.hasImpulse = true;
            float threshold = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_THRESHOLD : this.archetype.pushSoundThreshold();
            float cooldown = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_COOLDOWN : this.archetype.pushSoundCooldown();
            if (push.lengthSqr() > threshold * threshold && this.pushSoundCooldown <= 0) {
                this.pushSoundCooldown = (int) (cooldown * 20.0F);
                this.playSound(SulfurCubeArchetype.pushSound(this.soundSet()).get(), 1.0F, 1.0F);
            }
            this.setDeltaMovement(this.getDeltaMovement().add(push));
            this.applyContactDamage(player);
        }
    }

    // ------------------------------------------------------------------ knockback (03 §4.3)

    @Override
    public void knockback(float power, double xd, double zd) {
        DamageSource source = this.pendingSource;
        if (!this.hasBodyItem()) {
            super.knockback(power, xd, zd);
            return;
        }
        if (source == null || source.getEntity() == null) {
            // 26.x vanilla path with the archetype's knockback resistance (which may be negative).
            super.knockback(power * (1.0F - this.knockbackResistance()), xd, zd);
            return;
        }
        Entity attacker = source.getEntity();
        float horizontalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_HORIZONTAL_POWER : this.archetype.horizontalPower();
        float verticalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_VERTICAL_POWER : this.archetype.verticalPower();
        Vector3d aim = attacker.getLookAngle().normalize();
        Vector2f newAngle = applyHorizontalHitAngleScale(1.6F, new Vector2f((float) xd, (float) zd), attacker.getEyePosition(1.0F), aim,
                this.getBoundingBox().getCenter());
        Vector2f newPower = applyVerticalHitAnglePowerTransfer(0.5F, horizontalPower, verticalPower, attacker.getEyePosition(1.0F), aim,
                this.getBoundingBox().getCenter(), this.getBbHeight());
        newPower = applyVerticalPositionAnglePowerRotation(0.8F, newPower.x, newPower.y, horizontalPower, verticalPower,
                attacker.position(), this.position());
        float multiplier = MathHelper.sqrt(this.pendingDamage);
        float resistance = this.knockbackResistance();
        float h = newPower.x * multiplier * (1.0F - resistance) * 0.4F;
        float v = newPower.y * multiplier * (1.0F - resistance);
        h = MathHelper.clamp(h, -128.0F, 128.0F);
        v = MathHelper.clamp(v, -128.0F, 128.0F);
        this.hasImpulse = true;
        Vector3d horizontal = new Vector3d(newAngle.x, 0.0, newAngle.y).normalize().scale(h);
        this.setDeltaMovement(this.getDeltaMovement().add(new Vector3d(-horizontal.x, v * 1.2, -horizontal.z)));
        this.playSound(SulfurCubeArchetype.hitSound(this.soundSet()).get(), 1.0F, 1.0F);
    }

    private static Vector2f rotate(Vector2f v, double angle) {
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        return new Vector2f(v.x * cos - v.y * sin, v.x * sin + v.y * cos);
    }

    private static Vector2f applyHorizontalHitAngleScale(float scale, Vector2f original, Vector3d attackerPos, Vector3d aim, Vector3d targetCenter) {
        Vector3d toTarget = targetCenter.subtract(attackerPos).normalize();
        float diff = (float) Math.atan2(aim.x * toTarget.z - aim.z * toTarget.x, aim.x * toTarget.x + aim.z * toTarget.z);
        return rotate(original, diff * scale);
    }

    private static Vector2f applyVerticalHitAnglePowerTransfer(float scale, float horizontalPower, float verticalPower, Vector3d attackerPos,
                                                           Vector3d aim, Vector3d targetCenter, float targetHeight) {
        float half = 0.5F * targetHeight;
        Vector3d toTop = targetCenter.add(0.0, half, 0.0).subtract(attackerPos).normalize();
        Vector3d toBottom = targetCenter.add(0.0, -half, 0.0).subtract(attackerPos).normalize();
        float factor = (float) MathHelper.clampedLerp(-1.0, 1.0, MathHelper.inverseLerp(aim.y, toTop.y, toBottom.y));
        float ratio = Math.abs(factor * scale);
        if (factor < 0.0F) {
            ratio = -ratio;
        }
        return new Vector2f(horizontalPower * (1.0F - ratio), verticalPower * (1.0F + ratio));
    }

    private static Vector2f applyVerticalPositionAnglePowerRotation(float scale, float horizontalPower, float verticalPower,
                                                                float originalHorizontal, float originalVertical,
                                                                Vector3d attackerFeet, Vector3d targetFeet) {
        Vector3d delta = targetFeet.subtract(attackerFeet);
        float angle = (float) Math.atan2(-delta.y, Math.sqrt(Entity.getHorizontalDistanceSqr(delta)));
        Vector2f rotated = rotate(new Vector2f(horizontalPower, verticalPower), -angle * scale);
        float hr = originalHorizontal > 0.0F ? MathHelper.abs(rotated.x) / originalHorizontal : 0.0F;
        float vr = originalVertical > 0.0F ? MathHelper.abs(rotated.y) / originalVertical : 0.0F;
        float max = Math.max(hr, vr);
        if (max > 1.0F) {
            rotated = new Vector2f(rotated.x / max, rotated.y / max);
        }
        return rotated;
    }

    // ------------------------------------------------------------------ physics (03 §5)

    private static float computeModifiedFriction(float friction, float modifier) {
        return MathHelper.clamp(1.0F - (1.0F - friction) * modifier, 0.0F, 1.0F);
    }

    private float airDrag() {
        // omnidirectionalAirMover() == hasBodyItem(): the horizontal base 0.91 applies vertically too.
        return computeModifiedFriction(0.91F, this.archetype == null ? 1.0F : this.archetype.drag());
    }

    @Override
    public void travel(Vector3d input) {
        if (!this.hasBodyItem() || !this.isEffectiveAi()) {
            super.travel(input);
            return;
        }
        if (this.isInWater() || this.isInLava()) {
            super.travel(input);
            // 26.x travelInFluid: buoyant archetypes float.
            if (this.archetype != null && this.archetype.buoyant()) {
                float vibe = 0.2F * MathHelper.sin(this.tickCount * 0.4F);
                double immersion = this.getFluidHeight(this.isInWater() ? FluidTags.WATER : FluidTags.LAVA)
                        - this.getFluidJumpThreshold() + vibe;
                if (immersion > 0.0) {
                    this.setDeltaMovement(this.getDeltaMovement().add(new Vector3d(0.0, Math.min(1.0, immersion) * 0.04F, 0.0)));
                }
            }
            return;
        }
        // 26.4.1 LivingEntity.travelInAir with the archetype's friction and air drag modifiers.
        float frictionModifier = this.archetype == null ? 1.0F : this.archetype.friction();
        BlockPos below = this.getBlockPosBelowThatAffectsMyMovement();
        float blockFriction = this.isOnGround()
                ? computeModifiedFriction(this.level.getBlockState(below).getSlipperiness(this.level, below, this), frictionModifier)
                : 1.0F;
        Vector3d movement = this.handleRelativeFrictionAndCalculateMovement(input, blockFriction);
        double y = movement.y;
        if (this.hasEffect(net.minecraft.potion.Effects.LEVITATION)) {
            y += (0.05 * (this.getEffect(net.minecraft.potion.Effects.LEVITATION).getAmplifier() + 1) - movement.y) * 0.2;
        } else if (this.level.isClientSide && !this.level.hasChunkAt(below)) {
            y = this.getY() > 0 ? -0.1 : 0.0;
        } else {
            y -= this.gravityValue();
        }
        float drag = this.airDrag();
        float horizontal = blockFriction * drag;
        this.setDeltaMovement(movement.x * horizontal, y * drag, movement.z * horizontal);
        this.calculateEntityAnimation(this, true);
    }

    @Override
    public void move(MoverType type, Vector3d delta) {
        if (!this.hasBodyItem() || this.noPhysics) {
            super.move(type, delta);
            return;
        }
        Vector3d before = this.getDeltaMovement();
        Vector3d start = this.position();
        super.move(type, delta);
        Vector3d moved = this.position().subtract(start);
        boolean xCollision = !MathHelper.equal(delta.x, moved.x);
        boolean zCollision = !MathHelper.equal(delta.z, moved.z);
        if (Math.abs(delta.y) > 0.0 && this.verticalCollision || xCollision || zCollision) {
            this.restituteMovementAfterCollisions(before, xCollision, zCollision, moved);
        }
    }

    private double gravityValue() {
        return this.isNoGravity() ? 0.0 : this.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_GRAVITY.get());
    }

    /** 26.4.1 Entity.restituteMovementAfterCollisions, from the velocity before 1.21.1 zeroed it. */
    private void restituteMovementAfterCollisions(Vector3d velocity, boolean xCollision, boolean zCollision, Vector3d movement) {
        double r = this.isSuppressingBounce() || this.archetype == null ? 0.0 : MathHelper.clamp(this.archetype.bounce(), 0.0F, 1.0F);
        Vector3d result = this.getDeltaMovement();
        if (xCollision) {
            result = new Vector3d(-velocity.x * r, result.y, result.z);
        }
        if (zCollision) {
            result = new Vector3d(result.x, result.y, -velocity.z * r);
        }
        if (this.verticalCollision) {
            BlockState effect = this.level.getBlockState(this.getOnPos());
            if (this.isOnGround()) {
                r = -velocity.y > this.gravityValue() && !this.isSuppressingBounce() && !effect.is(CCTags.SUPPRESSES_BOUNCE)
                        ? Math.max(r, blockBounciness(effect.getBlock())) : 0.0;
            }
            double gravityCompensation;
            double drag;
            if (r > 0.0 && velocity.y != 0.0) {
                double part = movement.y / velocity.y;
                gravityCompensation = part * this.gravityValue();
                drag = MathHelper.lerp(part, 1.0, this.airDrag());
            } else {
                gravityCompensation = 0.0;
                drag = 1.0;
            }
            result = new Vector3d(result.x, (gravityCompensation - velocity.y) * drag * r, result.z);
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

    private class SulfurCubeLookControl extends LookController {
        SulfurCubeLookControl() {
            super(SulfurCube.this);
        }

        @Override
        public void tick() {
            if (!SulfurCube.this.hasBodyItem()) {
                super.tick();
            } else {
                float close = MathHelper.wrapDegrees(SulfurCube.this.yRot);
                // 26.x MathHelper.wrapDegrees90: snap the full cube to the closest quarter turn.
                float quarter = close - Math.round(close / 90.0F) * 90.0F;
                SulfurCube.this.yRot = SulfurCube.this.yRot - quarter;
                SulfurCube.this.setYHeadRot(SulfurCube.this.yRot);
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
            List<ItemEntity> items = this.cube.level.getEntitiesOfClass(ItemEntity.class, this.cube.getBoundingBox().inflate(8.0), ALLOWED_ITEMS);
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
                control.setDirection(this.cube.yRot, true);
            }
        }
    }

    /** 26.x TemptGoal.ForNonPathfinders: turn to the player and jump towards it instead of path finding. */
    private static class SulfurCubeTemptGoal extends Goal {
        private final SulfurCube cube;
        private final Predicate<ItemStack> items;
        private final EntityPredicate targeting;
        private @Nullable PlayerEntity player;
        private int calmDown;

        SulfurCubeTemptGoal(SulfurCube cube, Predicate<ItemStack> items) {
            this.cube = cube;
            this.items = items;
            this.targeting = tempting().selector(this::shouldFollow);
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        private static EntityPredicate tempting() {
            return new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable().allowUnseeable();
        }

        private boolean shouldFollow(net.minecraft.entity.LivingEntity entity) {
            return this.items.test(entity.getMainHandItem()) || this.items.test(entity.getOffhandItem());
        }

        @Override
        public boolean canUse() {
            if (this.calmDown > 0) {
                --this.calmDown;
                return false;
            }
            this.targeting.range(TEMPT_RANGE);
            this.player = this.cube.level.getNearestPlayer(this.targeting, this.cube);
            return this.player != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void stop() {
            this.player = null;
            this.calmDown = 100;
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
                    control.setDirection(this.cube.yRot, true);
                }
            }
        }
    }

    /** Hand to EquipmentSlotType (1.21.5+ has Hand.asEquipmentSlot). */
    private static final class LivingEntityHelper {
        static EquipmentSlotType slot(Hand hand) {
            return hand == Hand.MAIN_HAND ? EquipmentSlotType.MAINHAND : EquipmentSlotType.OFFHAND;
        }
    }
}
