package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.chaoscubed.init.CCItems;
import fr.frostbreker.twentysix.chaoscubed.init.CCParticles;
import fr.frostbreker.twentysix.chaoscubed.init.CCSounds;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.TwentySixConfig;
import fr.frostbreker.twentysix.common.compat.Bucketable;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.Damage;
import fr.frostbreker.twentysix.common.compat.KnownMovement;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;

/**
 * Port of SulfurCube (26.2). 1.21.1 has no bounciness / friction_modifier / air_drag_modifier attributes and clamps
 * knockback_resistance to [0, 1], so the active {@link SulfurCubeArchetype} values are kept in fields and applied by
 * {@link #travel}, {@link #move} and {@link #knockback} (03 §5.2).
 */
public class SulfurCube extends AbstractCubeMob implements Bucketable, IShearable {
    /** 1.21.1 has a BODY slot; older versions keep the swallowed block in the chest slot (saved, synced and dropped alike). */
    public static final EntityEquipmentSlot BODY_SLOT = EntityEquipmentSlot.CHEST;
    private @Nullable Vec3d motionBeforeExplosion;
    public static final int PICKUP_TIMER_DURATION = 100;
    public static final double PUSH_DISTANCE_THRESHOLD = 1.3F;
    private static final double MAX_PLAYER_PUSH_SPEED = 0.5;
    private static final float PLAYER_PUSH_SPEED_SCALE_MULTIPLIER = 0.3F;
    private static final float VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER = 0.16F;
    private static final DataParameter<Integer> MAX_FUSE = EntityDataManager.createKey(SulfurCube.class, DataSerializers.VARINT);
    private static final DataParameter<Boolean> FROM_BUCKET = EntityDataManager.createKey(SulfurCube.class, DataSerializers.BOOLEAN);
    private static final double TEMPT_RANGE = 8.0;
    private static final ResourceLocation UH_OH = TwentySixMod.id("husbandry/uh_oh");
    private static final com.google.common.base.Predicate<EntityItem> ALLOWED_ITEMS = e -> !e.cannotPickup() && e.isEntityAlive() && isSwallowableItem(e.getItem());

    private int pickupTimer;
    private int pushSoundCooldown;
    private int fuse = -1;
    /** Active archetype (server side), or null without a swallowed block. */
    private @Nullable SulfurCubeArchetype archetype;
    private @Nullable ItemStack lastBodyItem;
    /** Source and amount of the hurt in progress, for {@link #knockback} (26.x passes them as arguments). */
    private @Nullable DamageSource pendingSource;
    private float pendingDamage;

    public SulfurCube(World level) {
        super(level);
        this.moveHelper = new SulfurCubeMoveControl(this);
        this.setCanPickUpLoot(true);
    }

    /** Counted with the monsters, as their spawner makes it. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return forSpawnCount ? type == EnumCreatureType.MONSTER : super.isCreatureType(type, false);
    }

    @Override
    protected AbstractCubeMob createCube() {
        return new SulfurCube(this.world);
    }

    @Override
    protected @Nullable ResourceLocation getLootTable() {
        return TwentySixMod.id("entities/sulfur_cube");
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(FROM_BUCKET, false);
        this.dataManager.register(MAX_FUSE, -1);
    }

    @Override
    protected void addBehaviourGoals() {
        this.tasks.addTask(2, new SulfurCubeTemptGoal(this,
                stack -> this.isChild() ? C.is(stack, CCTags.SULFUR_CUBE_FOOD) : isSwallowableItem(stack)));
        this.tasks.addTask(3, new SulfurCubeSearchForItemsGoal(this));
    }

    // ------------------------------------------------------------------ state

    public boolean hasBodyItem() {
        return !this.getItemStackFromSlot(BODY_SLOT).isEmpty();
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
        return this.explosive() && this.isEntityAlive() && !this.isPrimed();
    }

    private float knockbackResistance() {
        // 26.4.1: knockback_resistance (base 0) + (-speed), clamped to [-2, 1].
        return this.archetype == null ? 0.0F : MathHelper.clamp(-this.archetype.speed(), -2.0F, 1.0F);
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> accessor) {
        if (MAX_FUSE.equals(accessor)) {
            this.fuse = this.dataManager.get(MAX_FUSE);
        }
        super.notifyDataManagerChange(accessor);
    }

    // ------------------------------------------------------------------ bucket

    @Override
    public boolean fromBucket() {
        return this.dataManager.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.dataManager.set(FROM_BUCKET, fromBucket);
    }

    @Override
    public SoundEvent getPickupSound() {
        return CCSounds.ITEM_BUCKET_FILL_SULFUR_CUBE.get();
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        ItemStack body = this.getItemStackFromSlot(BODY_SLOT);
        NBTTagCompound tag = C.getTagCompoundSafe(bucket);
        tag.setInteger("age", this.getGrowingAge());
        if (!body.isEmpty()) {
            tag.setTag("body_item", body.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void loadFromBucketTag(NBTTagCompound tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        this.setGrowingAge(tag.getInteger("age"));
        if (tag.hasKey("body_item", 10)) {
            this.setItemStackToSlot(BODY_SLOT, new ItemStack(tag.getCompoundTag("body_item")));
            this.setDropChance(BODY_SLOT, 2.0F);
        }
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(CCItems.SULFUR_CUBE_BUCKET.get());
    }

    /** 26.x Bucketable.bucketMobPickup, with an empty bucket. */
    private boolean bucketPickup(EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!C.is(held, Items.BUCKET) || !this.isEntityAlive()) {
            return false;
        }
        this.playSound(this.getPickupSound(), 1.0F, 1.0F);
        ItemStack bucket = this.getBucketItemStack();
        this.saveToBucketTag(bucket);
        if (!player.capabilities.isCreativeMode) {
            held.shrink(1);
        }
        if (held.isEmpty()) {
            player.setHeldItem(hand, bucket);
        } else if (!player.inventory.addItemStackToInventory(bucket)) {
            player.dropItem(bucket, false);
        }
        this.setDead();
        return true;
    }

    // ------------------------------------------------------------------ misc overrides

    @Override
    public boolean canBreatheUnderwater() {
        return this.hasBodyItem() || super.canBreatheUnderwater();
    }

    private double getFluidJumpThreshold() {
        return C.getBbHeight(this) * 0.2;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    protected boolean canDespawn() {
        return !this.hasBodyItem() && !this.fromBucket();
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return this.hasBodyItem();
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.NEUTRAL;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer killer) {
        return this.isChild() ? 0 : 1 + this.rand.nextInt(2);
    }

    @Override
    protected int getSplitCount() {
        return this.isPrimed() ? 0 : 2;
    }

    @Override
    protected @Nullable ParticleType getParticleType() {
        return CCParticles.SULFUR_CUBE_GOO;
    }

    @Override
    protected void setCubeMobHealth(int size) {
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(4 * size);
    }

    // ------------------------------------------------------------------ damage, fuse

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (this.world.isRemote || this.isEntityInvulnerable(source)) {
            return super.attackEntityFrom(source, damage);
        }
        if (this.hasBodyItem()) {
            if (this.canExplode()) {
                Entity direct = source.getImmediateSource();
                if (source.isFireDamage() || direct instanceof EntityArrow arrow && arrow.isBurning()) {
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
            this.motionBeforeExplosion = C.getDeltaMovement(this);
        }
        this.pendingSource = source;
        this.pendingDamage = damage;
        try {
            return super.attackEntityFrom(source, damage);
        } finally {
            this.pendingSource = null;
        }
    }

    /** LivingEntity.hurt's knockback for damage the cube is immune to (26.x dealDefaultKnockback). */
    private void dealDefaultKnockback(DamageSource source, float damage) {
        Vec3d from = source.getDamageLocation();
        if (from == null) {
            return;
        }
        double xd = from.x - this.posX;
        double zd = from.z - this.posZ;
        while (xd * xd + zd * zd < 1.0E-4) {
            xd = (Math.random() - Math.random()) * 0.01;
            zd = (Math.random() - Math.random()) * 0.01;
        }
        if (source.isExplosion() && this.archetype != null && this.archetype.speed() < 0.0F) {
            this.motionBeforeExplosion = C.getDeltaMovement(this);
        }
        this.pendingSource = source;
        this.pendingDamage = damage;
        try {
            this.knockBack(source.getTrueSource(), 0.4F, xd, zd);
        } finally {
            this.pendingSource = null;
        }
    }

    @Override
    public void onUpdate() {
        this.tickFuse();
        this.primeWhenOnPoweredPosition();
        if (!this.world.isRemote) {
            this.refreshArchetype();
        }
        super.onUpdate();
    }

    private void tickFuse() {
        if (this.fuse > 0) {
            --this.fuse;
        }
        if (this.explosive() && this.fuse == 0) {
            this.clearLeashed(true, false);
            if (!this.world.isRemote) {
                float power = this.archetype.explosionPower();
                this.setDead();
                this.world.createExplosion(this, this.posX, this.posY + this.height * 0.0625D, this.posZ, power,
                        this.world.getGameRules().getBoolean("mobGriefing"));
            }
        }
    }

    private void primeWhenOnPoweredPosition() {
        if (!this.world.isRemote && this.canExplode() && this.world.getRedstonePowerFromNeighbors(new BlockPos(this)) != 0) {
            this.primeTime(false);
        }
    }

    public boolean primeTime(boolean imminent) {
        if (this.explosive() && this.isEntityAlive() && !this.world.isRemote && !this.isPrimed()) {
            int max = this.archetype.fuse();
            // PrimedTnt.getRandomShortFuse (26.x) = the 1.21.1 formula of TNT hit by an explosion.
            int fuseTime = imminent ? this.rand.nextInt(Math.max(1, max / 4)) + max / 8 : max;
            this.setEntityInvulnerable(true);
            this.fuse = fuseTime;
            this.dataManager.set(MAX_FUSE, fuseTime);
            this.playSound(SoundEvents.ENTITY_TNT_PRIMED, 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ archetype (26.x collectEquipmentChanges)

    /** Applies the archetype of the swallowed block when it changes (1.21.1 collectEquipmentChanges is private). */
    private void refreshArchetype() {
        ItemStack current = this.getItemStackFromSlot(BODY_SLOT);
        if (this.lastBodyItem != null && ItemStack.areItemStacksEqual(this.lastBodyItem, current)) {
            return;
        }
        boolean hadBlock = this.lastBodyItem != null && !this.lastBodyItem.isEmpty();
        this.lastBodyItem = current.copy();
        this.stepHeight = current.isEmpty() ? 0.6F : 0.0F;
        if (!current.isEmpty()) {
            C.removeGoals(this.tasks, g -> true);
            this.setAIMoveSpeed(0.0F);
        } else if (hadBlock) {
            C.removeGoals(this.tasks, g -> true);
            this.initEntityAI();
        }
        this.archetype = SulfurCubeArchetype.of(current);
    }

    /** 26.4 cold archetype: a Frost Walker I disk (radius 3) of frosted ice under the cube when on ground. */
    @Override
    protected void frostWalk(BlockPos pos) {
        super.frostWalk(pos);
        World level = this.world;
        if (this.archetype == null || !this.archetype.frostWalker()) {
            return;
        }
        if (!this.onGround || this.isRiding()) {
                return;
        }
        BlockPos center = pos.down();
        for (BlockPos p : BlockPos.getAllInBox(center.add(-3, 0, -3), center.add(3, 0, 3))) {
            if (p.distanceSq(center) > 9.0) {
                continue;
            }
            if (level.isAirBlock(p.up()) && C.isWaterSource(level, p)) {
                level.setBlockState(p, Blocks.FROSTED_ICE.getDefaultState());
                level.scheduleUpdate(p, Blocks.FROSTED_ICE, MathHelper.getInt(this.rand, 60, 120));
            }
        }
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.hasBodyItem()) {
            // 26.x wrapDegrees90: snap the full cube to the closest quarter turn.
            float angle = MathHelper.wrapDegrees(this.rotationYaw);
            this.rotationYaw -= angle - Math.round(angle / 90.0F) * 90.0F;
            this.setRotationYawHead(this.rotationYaw);
            this.renderYawOffset = this.rotationYaw;
        }
        if (this.motionBeforeExplosion != null) {
            // explosion_knockback_resistance (1.21.1 attribute): keep only part of the push of the explosion.
            double kept = this.archetype == null ? 1.0 : 1.0 - MathHelper.clamp(-this.archetype.speed(), 0.0F, 1.0F);
            Vec3d push = C.getDeltaMovement(this).subtract(this.motionBeforeExplosion);
            C.setDeltaMovement(this, this.motionBeforeExplosion.add(push.scale(kept)));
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
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (this.isChild()) {
            if (C.is(held, CCTags.SULFUR_CUBE_FOOD) && this.getGrowingAge() < 0) {
                int age = this.getGrowingAge();
                C.consume(held, player);
                this.ageUp((int) (-age / 20 * 0.1F), true);
                this.playSound(CCSounds.ENTITY_SMALL_SULFUR_CUBE_EAT.get(), 1.0F, 1.0F);
                return true;
            }
            return super.processInteract(player, hand);
        }
        if (this.isPrimed()) {
            return false;
        }
        // The archetype is known on the server only: the client takes any item that can light it.
        boolean fire = C.is(held, Items.FLINT_AND_STEEL) || C.is(held, Items.FIRE_CHARGE);
        if (fire && (this.canExplode() || this.world.isRemote && this.hasBodyItem()
                && SulfurCubeArchetype.explodes(this.getItemStackFromSlot(BODY_SLOT)))) {
            this.primeTime(false);
            if (C.is(held, Items.FLINT_AND_STEEL)) {
                this.world.playSound(player, new BlockPos(this), SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F,
                        this.rand.nextFloat() * 0.4F + 0.8F);
                C.hurtAndBreak(held, 1, player, hand);
            } else {
                this.world.playSound(null, new BlockPos(this), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F,
                        (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
                C.consume(held, player);
            }
            return true;
        }
        if (C.is(held, Items.SHEARS) && this.readyForShearing()) {
            if (!this.world.isRemote) {
                this.shear();
                C.hurtAndBreak(held, 1, player, hand);
            }
            return true;
        }
        if (isSwallowableItem(held)) {
            boolean tnt = SulfurCubeArchetype.explodes(held);
            if (this.equipItem(held)) {
                C.consume(held, player);
                if (tnt && player instanceof EntityPlayerMP serverPlayer) {
                    C.grant(serverPlayer, UH_OH);
                }
                return true;
            }
            return false;
        }
        return this.bucketPickup(player, hand) || super.processInteract(player, hand);
    }

    /** Swallow one item of the stack (player or dispenser). */
    public boolean equipItem(ItemStack stack) {
        if (this.isChild() || this.isPrimed()) {
            return false;
        }
        if (this.hasBodyItem()) {
            ItemStack swallowed = this.getItemStackFromSlot(BODY_SLOT);
            if (stack.isItemEqual(swallowed)) {
                return false;
            }
            if (!this.world.isRemote) {
                this.spawnAtPassengerPoint(swallowed);
            }
        }
        if (!this.world.isRemote) {
            this.setItemStackToSlot(BODY_SLOT, C.copyWithCount(stack, 1));
            this.setDropChance(BODY_SLOT, 2.0F);
            this.refreshArchetype();
        }
        this.playSound(CCSounds.ENTITY_SULFUR_CUBE_ABSORB.get(), 1.0F, 1.0F);
        return true;
    }

    private @Nullable EntityItem spawnAtPassengerPoint(ItemStack stack) {
        // 26.x spawns at the average passenger attachment point.
        return this.entityDropItem(stack, (float) this.getMountedYOffset());
    }

    public void shear() {
        ItemStack body = this.getItemStackFromSlot(BODY_SLOT);
        this.setItemStackToSlot(BODY_SLOT, ItemStack.EMPTY);
        if (this.spawnAtPassengerPoint(body) != null) {
            this.playSound(CCSounds.ENTITY_SULFUR_CUBE_EJECT.get(), 1.0F, 1.0F);
            this.pickupTimer = PICKUP_TIMER_DURATION;
        }
        this.refreshArchetype();
    }

    public boolean readyForShearing() {
        return this.hasBodyItem() && !this.isPrimed();
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess level, BlockPos pos) {
        return this.readyForShearing();
    }

    /** The block leaves the cube as an entity: nothing more to drop. */
    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess level, BlockPos pos, int fortune) {
        this.shear();
        return new ArrayList<>();
    }

    // ------------------------------------------------------------------ pick up and equipment

    private static boolean isSwallowableItem(ItemStack stack) {
        return C.is(stack, CCTags.SULFUR_CUBE_SWALLOWABLE);
    }

    @Override
    public boolean canPickUpLoot() {
        return !this.hasBodyItem() && TwentySixConfig.get(TwentySixConfig.CC_SULFUR_CUBE_ABSORBS_DROPPED_BLOCKS, true);
    }

    @Override
    protected boolean canEquipItem(ItemStack stack) {
        return !this.hasBodyItem() && isSwallowableItem(stack) && !this.isChild();
    }

    @Override
    protected void updateEquipmentIfNeeded(EntityItem entity) {
        ItemStack stack = entity.getItem();
        if (this.canEquipItem(stack) && this.pickupTimer <= 0) {
            if (SulfurCubeArchetype.explodes(stack) && entity.getThrower() != null
                    && this.world.getPlayerEntityByName(entity.getThrower()) instanceof EntityPlayerMP player) {
                C.grant(player, UH_OH);
            }
            this.onItemPickup(entity, 1);
            this.setItemStackToSlot(BODY_SLOT, stack.splitStack(1));
            this.playSound(CCSounds.ENTITY_SULFUR_CUBE_ABSORB.get(), 1.0F, 1.0F);
            this.setDropChance(BODY_SLOT, 2.0F);
            if (stack.isEmpty()) {
                entity.setDead();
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
    protected void playStepSound(BlockPos pos, Block block) {
        if (!this.hasBodyItem()) {
            super.playStepSound(pos, block);
        }
    }

    private String soundSet() {
        return this.archetype == null ? SulfurCubeArchetype.DEFAULT_SOUND_SET : this.archetype.soundSet();
    }

    // ------------------------------------------------------------------ size and age

    @Override
    protected void setSpawnSize() {
        this.setSize(this.isChild() ? 1 : 2, true);
    }

    @Override
    public void setSize(int size, boolean updateHealth) {
        super.setSize(size, updateHealth);
        if (updateHealth && size == 1 && !this.isChild()) {
            this.setGrowingAge(-24000);
        }
    }

    @Override
    protected void setUpSplitCube(AbstractCubeMob cube, int halfSize, float xd, float zd) {
        super.setUpSplitCube(cube, halfSize, xd, zd);
        cube.setGrowingAge(-24000);
    }

    @Override
    public @Nullable EntityAgeable createChild(EntityAgeable partner) {
        SulfurCube cube = new SulfurCube(this.world);
        cube.setSize(1, true);
        return cube;
    }

    @Override
    protected void onGrowingAdult() {
        super.onGrowingAdult();
        if (!this.isChild()) {
            this.setSize(2, true);
        }
    }

    public boolean isFood(ItemStack stack) {
        return C.is(stack, CCTags.SULFUR_CUBE_FOOD);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("pickup_timer", this.pickupTimer);
        tag.setBoolean("from_bucket", this.fromBucket());
        tag.setInteger("fuse", this.fuse);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        this.pickupTimer = tag.getInteger("pickup_timer");
        this.setFromBucket(tag.getBoolean("from_bucket"));
        this.fuse = tag.hasKey("fuse") ? tag.getInteger("fuse") : -1;
        this.dataManager.set(MAX_FUSE, this.fuse);
        super.readEntityFromNBT(tag);
    }

    // ------------------------------------------------------------------ contact and push

    @Override
    protected void collideWithEntity(Entity entity) {
        super.collideWithEntity(entity);
        this.applyContactDamage(entity);
    }

    private void applyContactDamage(Entity entity) {
        if (!this.world.isRemote && this.archetype != null && this.archetype.contactDamage() > 0.0F) {
            Entity source = entity instanceof EntityPlayer ? this : null;
            entity.attackEntityFrom(Damage.sulfurCubeHot(source), this.archetype.contactDamage());
        }
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        super.onCollideWithPlayer(player);
        if (!this.hasBodyItem()) {
            return;
        }
        Entity pusher = player.isRiding() ? player.getLowestRidingEntity() : player;
        Vec3d cubeToPusher = C.position(this).subtract(C.position(pusher));
        double pusherFeet = pusher.posY;
        double cubeBottom = this.posY;
        double cubeTop = cubeBottom + C.getBbHeight(this);
        double pusherTop = pusherFeet + C.getBbHeight(pusher);
        if (Math.sqrt(cubeToPusher.x * cubeToPusher.x + cubeToPusher.z * cubeToPusher.z) < PUSH_DISTANCE_THRESHOLD && pusherFeet <= cubeTop && pusherTop > cubeBottom) {
            double knockback = Math.max(0.0, 1.0 - this.knockbackResistance());
            Vec3d horizontal = new Vec3d(cubeToPusher.x, 0.0, cubeToPusher.z).normalize().scale(knockback);
            float scale = player.isRiding() ? VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER : PLAYER_PUSH_SPEED_SCALE_MULTIPLIER;
            // 26.x getKnownSpeed: 1.21.1 tracks the client movement of a server player as getKnownMovement.
            double speed = MathHelper.clamp(KnownMovement.of(player).length() * 2.0 * scale, 0.0, MAX_PLAYER_PUSH_SPEED);
            Vec3d push = new Vec3d(horizontal.x, this.onGround ? knockback * 0.3F : 0.0, horizontal.z).scale(speed);
            this.isAirBorne = true;
            float threshold = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_THRESHOLD : this.archetype.pushSoundThreshold();
            float cooldown = this.archetype == null ? SulfurCubeArchetype.DEFAULT_PUSH_COOLDOWN : this.archetype.pushSoundCooldown();
            if ((push.x * push.x + push.y * push.y + push.z * push.z) > threshold * threshold && this.pushSoundCooldown <= 0) {
                this.pushSoundCooldown = (int) (cooldown * 20.0F);
                this.playSound(SulfurCubeArchetype.pushSound(this.soundSet()).get(), 1.0F, 1.0F);
            }
            C.setDeltaMovement(this, C.getDeltaMovement(this).add(push));
            this.applyContactDamage(player);
        }
    }

    // ------------------------------------------------------------------ knockback (03 §4.3)

    @Override
    public void knockBack(@Nullable Entity entity, float power, double xd, double zd) {
        DamageSource source = this.pendingSource;
        if (!this.hasBodyItem()) {
            super.knockBack(entity, power, xd, zd);
            return;
        }
        if (source == null || source.getTrueSource() == null) {
            // 26.x vanilla path with the archetype's knockback resistance (which may be negative).
            super.knockBack(entity, power * (1.0F - this.knockbackResistance()), xd, zd);
            return;
        }
        Entity attacker = source.getTrueSource();
        float horizontalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_HORIZONTAL_POWER : this.archetype.horizontalPower();
        float verticalPower = this.archetype == null ? SulfurCubeArchetype.DEFAULT_VERTICAL_POWER : this.archetype.verticalPower();
        Vec3d aim = attacker.getLookVec().normalize();
        Vec2f newAngle = applyHorizontalHitAngleScale(1.6F, new Vec2f((float) xd, (float) zd), attacker.getPositionEyes(1.0F), aim,
                this.getEntityBoundingBox().getCenter());
        Vec2f newPower = applyVerticalHitAnglePowerTransfer(0.5F, horizontalPower, verticalPower, attacker.getPositionEyes(1.0F), aim,
                this.getEntityBoundingBox().getCenter(), C.getBbHeight(this));
        newPower = applyVerticalPositionAnglePowerRotation(0.8F, newPower.x, newPower.y, horizontalPower, verticalPower,
                C.position(attacker), C.position(this));
        float multiplier = MathHelper.sqrt(this.pendingDamage);
        float resistance = this.knockbackResistance();
        float h = newPower.x * multiplier * (1.0F - resistance) * 0.4F;
        float v = newPower.y * multiplier * (1.0F - resistance);
        h = MathHelper.clamp(h, -128.0F, 128.0F);
        v = MathHelper.clamp(v, -128.0F, 128.0F);
        this.isAirBorne = true;
        Vec3d horizontal = new Vec3d(newAngle.x, 0.0, newAngle.y).normalize().scale(h);
        C.setDeltaMovement(this, C.getDeltaMovement(this).add(new Vec3d(-horizontal.x, v * 1.2, -horizontal.z)));
        this.playSound(SulfurCubeArchetype.hitSound(this.soundSet()).get(), 1.0F, 1.0F);
    }

    private static Vec2f rotate(Vec2f v, double angle) {
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        return new Vec2f(v.x * cos - v.y * sin, v.x * sin + v.y * cos);
    }

    private static Vec2f applyHorizontalHitAngleScale(float scale, Vec2f original, Vec3d attackerPos, Vec3d aim, Vec3d targetCenter) {
        Vec3d toTarget = targetCenter.subtract(attackerPos).normalize();
        float diff = (float) Math.atan2(aim.x * toTarget.z - aim.z * toTarget.x, aim.x * toTarget.x + aim.z * toTarget.z);
        return rotate(original, diff * scale);
    }

    private static Vec2f applyVerticalHitAnglePowerTransfer(float scale, float horizontalPower, float verticalPower, Vec3d attackerPos,
                                                           Vec3d aim, Vec3d targetCenter, float targetHeight) {
        float half = 0.5F * targetHeight;
        Vec3d toTop = targetCenter.add(0.0, half, 0.0).subtract(attackerPos).normalize();
        Vec3d toBottom = targetCenter.add(0.0, -half, 0.0).subtract(attackerPos).normalize();
        float factor = (float) MathHelper.clampedLerp(-1.0, 1.0, (aim.y - toTop.y) / (toBottom.y - toTop.y));
        float ratio = Math.abs(factor * scale);
        if (factor < 0.0F) {
            ratio = -ratio;
        }
        return new Vec2f(horizontalPower * (1.0F - ratio), verticalPower * (1.0F + ratio));
    }

    private static Vec2f applyVerticalPositionAnglePowerRotation(float scale, float horizontalPower, float verticalPower,
                                                                float originalHorizontal, float originalVertical,
                                                                Vec3d attackerFeet, Vec3d targetFeet) {
        Vec3d delta = targetFeet.subtract(attackerFeet);
        float angle = (float) Math.atan2(-delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z));
        Vec2f rotated = rotate(new Vec2f(horizontalPower, verticalPower), -angle * scale);
        float hr = originalHorizontal > 0.0F ? MathHelper.abs(rotated.x) / originalHorizontal : 0.0F;
        float vr = originalVertical > 0.0F ? MathHelper.abs(rotated.y) / originalVertical : 0.0F;
        float max = Math.max(hr, vr);
        if (max > 1.0F) {
            rotated = new Vec2f(rotated.x / max, rotated.y / max);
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
    public void travel(float strafe, float vertical, float forward) {
        if (!this.hasBodyItem() || !this.isServerWorld()) {
            super.travel(strafe, vertical, forward);
            return;
        }
        if (this.isInWater() || this.isInLava()) {
            super.travel(strafe, vertical, forward);
            // 26.x travelInFluid: buoyant archetypes float.
            if (this.archetype != null && this.archetype.buoyant()) {
                float vibe = 0.2F * MathHelper.sin(this.ticksExisted * 0.4F);
                double immersion = C.getFluidHeight(this, this.isInWater() ? Material.WATER : Material.LAVA) - this.getFluidJumpThreshold() + vibe;
                if (immersion > 0.0) {
                    this.motionY += Math.min(1.0, immersion) * 0.04F;
                }
            }
            return;
        }
        // 26.4.1 LivingEntity.travelInAir with the archetype's friction and air drag modifiers.
        float frictionModifier = this.archetype == null ? 1.0F : this.archetype.friction();
        BlockPos below = new BlockPos(this.posX, this.getEntityBoundingBox().minY - 0.5D, this.posZ);
        IBlockState ground = this.world.getBlockState(below);
        float blockFriction = this.onGround
                ? computeModifiedFriction(ground.getBlock().getSlipperiness(ground, this.world, below, this), frictionModifier) : 1.0F;
        float acceleration = this.onGround ? this.getAIMoveSpeed() * (0.21600002F / (blockFriction * blockFriction * blockFriction))
                : this.jumpMovementFactor;
        this.moveRelative(strafe, vertical, forward, acceleration);
        this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        if (this.isPotionActive(MobEffects.LEVITATION)) {
            this.motionY += (0.05 * (this.getActivePotionEffect(MobEffects.LEVITATION).getAmplifier() + 1) - this.motionY) * 0.2;
        } else {
            this.motionY -= this.gravityValue();
        }
        float drag = this.airDrag();
        this.motionX *= blockFriction * drag;
        this.motionY *= drag;
        this.motionZ *= blockFriction * drag;
    }

    @Override
    public void move(MoverType type, double x, double y, double z) {
        if (!this.hasBodyItem() || this.noClip) {
            super.move(type, x, y, z);
            return;
        }
        Vec3d before = C.getDeltaMovement(this);
        Vec3d start = C.position(this);
        super.move(type, x, y, z);
        Vec3d moved = C.position(this).subtract(start);
        boolean xCollision = Math.abs(x - moved.x) > 1.0E-5D;
        boolean zCollision = Math.abs(z - moved.z) > 1.0E-5D;
        if (Math.abs(y) > 0.0 && this.collidedVertically || xCollision || zCollision) {
            this.restituteMovementAfterCollisions(before, xCollision, zCollision, moved);
        }
    }

    private double gravityValue() {
        return this.hasNoGravity() ? 0.0 : 0.08;
    }

    /** 26.4.1 Entity.restituteMovementAfterCollisions, from the velocity before 1.21.1 zeroed it. */
    private void restituteMovementAfterCollisions(Vec3d velocity, boolean xCollision, boolean zCollision, Vec3d movement) {
        double r = this.isSneaking() || this.archetype == null ? 0.0 : MathHelper.clamp(this.archetype.bounce(), 0.0F, 1.0F);
        Vec3d result = C.getDeltaMovement(this);
        if (xCollision) {
            result = new Vec3d(-velocity.x * r, result.y, result.z);
        }
        if (zCollision) {
            result = new Vec3d(result.x, result.y, -velocity.z * r);
        }
        if (this.collidedVertically) {
            IBlockState effect = this.world.getBlockState(new BlockPos(this.posX, this.posY - 0.2D, this.posZ));
            if (this.onGround) {
                r = -velocity.y > this.gravityValue() && !this.isSneaking() && !C.is(effect, CCTags.SUPPRESSES_BOUNCE)
                        ? Math.max(r, blockBounciness(effect.getBlock())) : 0.0;
            }
            double gravityCompensation;
            double drag;
            if (r > 0.0 && velocity.y != 0.0) {
                double part = movement.y / velocity.y;
                gravityCompensation = part * this.gravityValue();
                drag = 1.0 + part * (this.airDrag() - 1.0);
            } else {
                gravityCompensation = 0.0;
                drag = 1.0;
            }
            result = new Vec3d(result.x, (gravityCompensation - velocity.y) * drag * r, result.z);
        }
        C.setDeltaMovement(this, result);
    }

    /** 03 §5.2: slime block 1.0 (its own 1.21.1 bounce is overridden here), beds 0.75 (05 §4.1), otherwise 0. */
    private static double blockBounciness(Block block) {
        if (block == Blocks.SLIME_BLOCK) {
            return 1.0;
        }
        return block instanceof BlockBed ? 0.75 : 0.0;
    }

    // ------------------------------------------------------------------ controls and goals

    private static class SulfurCubeMoveControl extends CubeMobMoveControl {
        private final SulfurCube cube;

        SulfurCubeMoveControl(SulfurCube cube) {
            super(cube);
            this.cube = cube;
        }

        @Override
        public void onUpdateMoveHelper() {
            if (!this.cube.hasBodyItem()) {
                super.onUpdateMoveHelper();
            }
        }
    }

    private static class SulfurCubeSearchForItemsGoal extends EntityAIBase {
        private final SulfurCube cube;
        private @Nullable EntityItem targetItem;

        SulfurCubeSearchForItemsGoal(SulfurCube cube) {
            this.cube = cube;
            this.setMutexBits(2);
        }

        @Override
        public boolean shouldExecute() {
            if (this.cube.isChild() || this.cube.pickupTimer > 0 || !this.cube.canPickUpLoot()) {
                return false;
            }
            List<EntityItem> items = this.cube.world.getEntitiesWithinAABB(EntityItem.class, this.cube.getEntityBoundingBox().grow(8.0), ALLOWED_ITEMS);
            this.targetItem = null;
            double best = Double.MAX_VALUE;
            for (EntityItem item : items) {
                double d = C.distanceToSqr(item, this.cube);
                if (d < best) {
                    best = d;
                    this.targetItem = item;
                }
            }
            return this.targetItem != null;
        }

        @Override
        public void updateTask() {
            if (this.targetItem != null) {
                this.cube.faceEntity(this.targetItem, 10.0F, 10.0F);
            }
            if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                control.setDirection(this.cube.rotationYaw, true);
            }
        }
    }

    /** 26.x TemptGoal.ForNonPathfinders: turn to the player and jump towards it instead of path finding. */
    private static class SulfurCubeTemptGoal extends EntityAIBase {
        private final SulfurCube cube;
        private final Predicate<ItemStack> items;
        private @Nullable EntityPlayer player;
        private int calmDown;

        SulfurCubeTemptGoal(SulfurCube cube, Predicate<ItemStack> items) {
            this.cube = cube;
            this.items = items;
            this.setMutexBits(2);
        }

        private boolean shouldFollow(EntityLivingBase entity) {
            return this.items.test(entity.getHeldItemMainhand()) || this.items.test(entity.getHeldItemOffhand());
        }

        @Override
        public boolean shouldExecute() {
            if (this.calmDown > 0) {
                --this.calmDown;
                return false;
            }
            this.player = this.cube.world.getClosestPlayer(this.cube.posX, this.cube.posY, this.cube.posZ, TEMPT_RANGE,
                    entity -> entity instanceof EntityPlayer candidate && !candidate.isSpectator() && this.shouldFollow(candidate));
            return this.player != null;
        }

        @Override
        public boolean shouldContinueExecuting() {
            return this.shouldExecute();
        }

        @Override
        public void resetTask() {
            this.player = null;
            this.calmDown = 100;
            if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(0.0);
            }
        }

        @Override
        public void updateTask() {
            if (this.player == null) {
                return;
            }
            if (C.distanceToSqr(this.cube, this.player) < 1.0) {
                if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                    control.setWantedMovement(0.0);
                }
            } else {
                this.cube.faceEntity(this.player, 10.0F, 10.0F);
                if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                    control.setDirection(this.cube.rotationYaw, true);
                }
            }
        }
    }
}
