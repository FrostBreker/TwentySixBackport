package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.compat.ParticleType;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** 26.x cube mob: the hops, the sizes and the split of slimes, for a mob with an age. */
public abstract class AbstractCubeMob extends EntityAgeable {
    protected static final DataParameter<Integer> ID_SIZE = EntityDataManager.createKey(AbstractCubeMob.class, DataSerializers.VARINT);
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 127;
    /** Width and height of the size 1. */
    public static final float BASE_SIZE = 0.49F;
    public float targetSquish;
    public float squish;
    public float oSquish;
    private boolean wasOnGround;

    protected AbstractCubeMob(World level) {
        super(level);
        this.refreshDimensions();
        this.moveHelper = new CubeMobMoveControl(this);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new CubeMobFloatGoal(this));
        this.tasks.addTask(4, new CubeMobRandomDirectionGoal(this));
        this.tasks.addTask(5, new CubeMobKeepOnJumpingGoal(this));
        this.addBehaviourGoals();
    }

    protected abstract void addBehaviourGoals();

    @Override
    public float getEyeHeight() {
        return this.height * 0.175F / BASE_SIZE;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(ID_SIZE, 1);
    }

    public void setSize(int size, boolean updateHealth) {
        int actual = MathHelper.clamp(size, MIN_SIZE, MAX_SIZE);
        this.dataManager.set(ID_SIZE, actual);
        this.refreshDimensions();
        this.setCubeMobHealth(actual);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.2F + 0.1F * actual);
        if (updateHealth) {
            this.setHealth(this.getMaxHealth());
        }
    }

    protected void setCubeMobHealth(int size) {
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(size * size);
    }

    public int getSize() {
        return this.dataManager.get(ID_SIZE);
    }

    private void refreshDimensions() {
        this.setSize(BASE_SIZE * this.getSize(), BASE_SIZE * this.getSize());
        // EntityAgeable only keeps the new size until the next change of scale.
        this.setScale(1.0F);
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    /** The size, not the age, gives the dimensions. */
    @Override
    public void setScaleForAge(boolean child) {
        this.setScale(1.0F);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Size", this.getSize() - 1);
        tag.setBoolean("wasOnGround", this.wasOnGround);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        this.setSize(tag.getInteger("Size") + 1, false);
        super.readEntityFromNBT(tag);
        this.wasOnGround = tag.getBoolean("wasOnGround");
    }

    public boolean isTiny() {
        return this.getSize() <= 1;
    }

    protected abstract @Nullable ParticleType getParticleType();

    @Override
    public void onUpdate() {
        this.oSquish = this.squish;
        this.squish += (this.targetSquish - this.squish) * 0.5F;
        super.onUpdate();
        if (this.onGround && !this.wasOnGround) {
            float size = this.width * 2.0F;
            float radius = size / 2.0F;
            ParticleType particle = this.getParticleType();
            for (int i = 0; i < size * 16.0F; ++i) {
                float dir = this.rand.nextFloat() * (float) (Math.PI * 2);
                float d = this.rand.nextFloat() * 0.5F + 0.5F;
                if (particle != null) {
                    C.addParticle(this.world, particle, this.posX + MathHelper.sin(dir) * radius * d, this.posY,
                            this.posZ + MathHelper.cos(dir) * radius * d, 0.0, 0.0, 0.0);
                }
            }
            this.playSound(this.getSquishSound(), this.getSoundVolume(), ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            this.targetSquish = -0.5F;
        } else if (!this.onGround && this.wasOnGround) {
            this.targetSquish = 1.0F;
        }
        this.wasOnGround = this.onGround;
        this.targetSquish *= 0.6F;
    }

    protected int getJumpDelay() {
        return this.rand.nextInt(20) + 10;
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> accessor) {
        if (ID_SIZE.equals(accessor)) {
            this.refreshDimensions();
            this.rotationYaw = this.rotationYawHead;
            this.renderYawOffset = this.rotationYawHead;
            if (this.isInWater() && this.rand.nextInt(20) == 0) {
                this.doWaterSplashEffect();
            }
        }
        super.notifyDataManagerChange(accessor);
    }

    /** Split on death. */
    @Override
    public void setDead() {
        int size = this.getSize();
        if (!this.world.isRemote && size > 1 && !this.isDead && this.getHealth() <= 0.0F) {
            float offset = this.width / 2.0F;
            int count = this.getSplitCount();
            for (int i = 0; i < count; ++i) {
                float xd = (i % 2 - 0.5F) * offset;
                float zd = (i / 2 - 0.5F) * offset;
                AbstractCubeMob cube = this.createCube();
                if (this.hasCustomName()) {
                    cube.setCustomNameTag(this.getCustomNameTag());
                }
                if (this.isNoDespawnRequired()) {
                    cube.enablePersistence();
                }
                cube.setNoAI(this.isAIDisabled());
                cube.setEntityInvulnerable(this.getIsInvulnerable());
                if (this.getTeam() != null) {
                    this.world.getScoreboard().addPlayerToTeam(cube.getCachedUniqueIdString(), this.getTeam().getName());
                }
                this.setUpSplitCube(cube, size / 2, xd, zd);
                this.world.spawnEntity(cube);
            }
        }
        super.setDead();
    }

    protected abstract AbstractCubeMob createCube();

    protected void setUpSplitCube(AbstractCubeMob cube, int halfSize, float xd, float zd) {
        cube.setSize(halfSize, true);
        cube.setLocationAndAngles(this.posX + xd, this.posY + 0.5, this.posZ + zd, this.rand.nextFloat() * 360.0F, 0.0F);
    }

    protected int getSplitCount() {
        return 2 + this.rand.nextInt(3);
    }

    @Override
    public double getMountedYOffset() {
        return this.height - 0.015625 * this.getSize();
    }

    @Override
    protected void jump() {
        this.motionY = this.getJumpUpwardsMotion();
        this.isAirBorne = true;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F * this.getSize();
    }

    @Override
    public int getVerticalFaceSpeed() {
        return 0;
    }

    protected float getHopPitch() {
        return ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F) * (this.isTiny() ? 1.4F : 0.8F);
    }

    protected abstract SoundEvent getJumpSound();

    @Override
    protected abstract SoundEvent getHurtSound(DamageSource source);

    @Override
    protected abstract SoundEvent getDeathSound();

    protected abstract SoundEvent getSquishSound();

    @Override
    public @Nullable IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        IEntityLivingData result = super.onInitialSpawn(difficulty, data);
        this.setSpawnSize();
        return result;
    }

    protected abstract void setSpawnSize();

    static class CubeMobFloatGoal extends EntityAIBase {
        private final AbstractCubeMob cube;

        CubeMobFloatGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setMutexBits(5);
            ((PathNavigateGround) cube.getNavigator()).setCanSwim(true);
        }

        @Override
        public boolean shouldExecute() {
            return this.cube.isInWater() || this.cube.isInLava();
        }

        @Override
        public void updateTask() {
            if (this.cube.rand.nextFloat() < 0.8F) {
                this.cube.getJumpHelper().setJumping();
            }
            if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(1.2);
            }
        }
    }

    static class CubeMobKeepOnJumpingGoal extends EntityAIBase {
        private final AbstractCubeMob cube;

        CubeMobKeepOnJumpingGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setMutexBits(5);
        }

        @Override
        public boolean shouldExecute() {
            return !this.cube.isRiding();
        }

        @Override
        public void updateTask() {
            if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(1.0);
            }
        }
    }

    static class CubeMobRandomDirectionGoal extends EntityAIBase {
        private final AbstractCubeMob cube;
        private float chosenDegrees;
        private int nextRandomizeTime;

        CubeMobRandomDirectionGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setMutexBits(2);
        }

        @Override
        public boolean shouldExecute() {
            return this.cube.getAttackTarget() == null
                    && (this.cube.onGround || this.cube.isInWater() || this.cube.isInLava() || this.cube.isPotionActive(MobEffects.LEVITATION));
        }

        @Override
        public void updateTask() {
            if (--this.nextRandomizeTime <= 0) {
                this.nextRandomizeTime = 40 + this.cube.rand.nextInt(60);
                this.chosenDegrees = this.cube.rand.nextInt(360);
            }
            if (this.cube.getMoveHelper() instanceof CubeMobMoveControl control) {
                control.setDirection(this.chosenDegrees, false);
            }
        }
    }

    public static class CubeMobMoveControl extends EntityMoveHelper {
        private final AbstractCubeMob cube;
        private float yRot;
        private int jumpDelay;
        private boolean isAggressive;

        public CubeMobMoveControl(AbstractCubeMob cube) {
            super(cube);
            this.cube = cube;
            this.yRot = 180.0F * cube.rotationYaw / (float) Math.PI;
        }

        public void setDirection(float yRot, boolean aggressive) {
            this.yRot = yRot;
            this.isAggressive = aggressive;
        }

        public void setWantedMovement(double speed) {
            this.speed = speed;
            this.action = EntityMoveHelper.Action.MOVE_TO;
        }

        @Override
        public void onUpdateMoveHelper() {
            this.cube.rotationYaw = this.limitAngle(this.cube.rotationYaw, this.yRot, 90.0F);
            this.cube.rotationYawHead = this.cube.rotationYaw;
            this.cube.renderYawOffset = this.cube.rotationYaw;
            if (this.action != EntityMoveHelper.Action.MOVE_TO) {
                this.cube.setMoveForward(0.0F);
                return;
            }
            this.action = EntityMoveHelper.Action.WAIT;
            float moveSpeed = (float) (this.speed * this.cube.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue());
            if (this.cube.onGround) {
                this.cube.setAIMoveSpeed(moveSpeed);
                if (this.jumpDelay-- <= 0) {
                    this.jumpDelay = this.cube.getJumpDelay();
                    if (this.isAggressive) {
                        this.jumpDelay /= 3;
                    }
                    this.cube.getJumpHelper().setJumping();
                    this.cube.playSound(this.cube.getJumpSound(), this.cube.getSoundVolume(), this.cube.getHopPitch());
                } else {
                    this.cube.moveStrafing = 0.0F;
                    this.cube.moveForward = 0.0F;
                    this.cube.setAIMoveSpeed(0.0F);
                }
            } else {
                this.cube.setAIMoveSpeed(moveSpeed);
            }
        }
    }
}
