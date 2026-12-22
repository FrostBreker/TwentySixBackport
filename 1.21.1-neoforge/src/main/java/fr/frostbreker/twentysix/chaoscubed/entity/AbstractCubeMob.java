package fr.frostbreker.twentysix.chaoscubed.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Port of AbstractCubeMob (26.2): the shared base of slime-like mobs, here used only by the sulfur cube
 * (vanilla Slime and MagmaCube are not changed). Size, squish, jumps, split on death, movement control and goals.
 */
public abstract class AbstractCubeMob extends AgeableMob {
    protected static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(AbstractCubeMob.class, EntityDataSerializers.INT);
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 127;
    public float targetSquish;
    public float squish;
    public float oSquish;
    private boolean wasOnGround;

    protected AbstractCubeMob(EntityType<? extends AbstractCubeMob> type, Level level) {
        super(type, level);
        this.fixupDimensions();
        this.moveControl = new CubeMobMoveControl(this);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new CubeMobFloatGoal(this));
        this.goalSelector.addGoal(4, new CubeMobRandomDirectionGoal(this));
        this.goalSelector.addGoal(5, new CubeMobKeepOnJumpingGoal(this));
        this.addBehaviourGoals();
    }

    protected abstract void addBehaviourGoals();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_SIZE, 1);
    }

    public void setSize(int size, boolean updateHealth) {
        int actual = Mth.clamp(size, MIN_SIZE, MAX_SIZE);
        this.entityData.set(ID_SIZE, actual);
        this.reapplyPosition();
        this.refreshDimensions();
        this.setCubeMobHealth(actual);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.2F + 0.1F * actual);
        if (updateHealth) {
            this.setHealth(this.getMaxHealth());
        }
    }

    protected void setCubeMobHealth(int size) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(size * size);
    }

    public int getSize() {
        return this.entityData.get(ID_SIZE);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Size", this.getSize() - 1);
        tag.putBoolean("wasOnGround", this.wasOnGround);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        this.setSize(tag.getInt("Size") + 1, false);
        super.readAdditionalSaveData(tag);
        this.wasOnGround = tag.getBoolean("wasOnGround");
    }

    public boolean isTiny() {
        return this.getSize() <= 1;
    }

    protected abstract @Nullable ParticleOptions getParticleType();

    @Override
    public void tick() {
        this.oSquish = this.squish;
        this.squish += (this.targetSquish - this.squish) * 0.5F;
        super.tick();
        if (this.onGround() && !this.wasOnGround) {
            float size = this.getDimensions(this.getPose()).width() * 2.0F;
            float radius = size / 2.0F;
            ParticleOptions particle = this.getParticleType();
            for (int i = 0; i < size * 16.0F; ++i) {
                float dir = this.random.nextFloat() * (float) (Math.PI * 2);
                float d = this.random.nextFloat() * 0.5F + 0.5F;
                float xd = Mth.sin(dir) * radius * d;
                float zd = Mth.cos(dir) * radius * d;
                if (particle != null) {
                    this.level().addParticle(particle, this.getX() + xd, this.getY(), this.getZ() + zd, 0.0, 0.0, 0.0);
                }
            }
            this.playSound(this.getSquishSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            this.targetSquish = -0.5F;
        } else if (!this.onGround() && this.wasOnGround) {
            this.targetSquish = 1.0F;
        }
        this.wasOnGround = this.onGround();
        this.targetSquish *= 0.6F;
    }

    protected int getJumpDelay() {
        return this.random.nextInt(20) + 10;
    }

    @Override
    public void refreshDimensions() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (ID_SIZE.equals(accessor)) {
            this.refreshDimensions();
            this.setYRot(this.yHeadRot);
            this.yBodyRot = this.yHeadRot;
            if (this.isInWater() && this.random.nextInt(20) == 0) {
                this.doWaterSplashEffect();
            }
        }
        super.onSyncedDataUpdated(accessor);
    }

    /** Split on death (26.x conversion SPLIT_ON_DEATH; NeoForge MobSplitEvent like the 1.21.1 slime). */
    @Override
    public void remove(Entity.RemovalReason reason) {
        int size = this.getSize();
        if (!this.level().isClientSide && size > 1 && this.isDeadOrDying()) {
            float offset = this.getDimensions(this.getPose()).width() / 2.0F;
            int halfSize = size / 2;
            int count = this.getSplitCount();
            PlayerTeam team = this.getTeam();
            Component name = this.getCustomName();
            List<Mob> children = new ArrayList<>();
            for (int i = 0; i < count; ++i) {
                float xd = ((i % 2) - 0.5F) * offset;
                float zd = ((i / 2) - 0.5F) * offset;
                Entity created = this.getType().create(this.level());
                if (created instanceof AbstractCubeMob cube) {
                    if (this.isPersistenceRequired()) {
                        cube.setPersistenceRequired();
                    }
                    cube.setCustomName(name);
                    cube.setNoAi(this.isNoAi());
                    cube.setInvulnerable(this.isInvulnerable());
                    if (team != null) {
                        this.level().getScoreboard().addPlayerToTeam(cube.getScoreboardName(), team);
                    }
                    this.setUpSplitCube(cube, halfSize, xd, zd);
                    children.add(cube);
                }
            }
            if (!net.neoforged.neoforge.event.EventHooks.onMobSplit(this, children).isCanceled()) {
                children.forEach(this.level()::addFreshEntity);
            }
        }
        super.remove(reason);
    }

    protected void setUpSplitCube(AbstractCubeMob cube, int halfSize, float xd, float zd) {
        cube.setSize(halfSize, true);
        cube.moveTo(this.getX() + xd, this.getY() + 0.5, this.getZ() + zd, this.random.nextFloat() * 360.0F, 0.0F);
    }

    protected int getSplitCount() {
        return 2 + this.random.nextInt(3);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return new Vec3(0.0, dimensions.height() - 0.015625 * this.getSize() * scale, 0.0);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.getType().getDimensions().scale(this.getSize());
    }

    @Override
    public void jumpFromGround() {
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(movement.x, this.getJumpPower(), movement.z);
        this.hasImpulse = true;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F * this.getSize();
    }

    @Override
    public int getMaxHeadXRot() {
        return 0;
    }

    protected boolean doPlayJumpSound() {
        return this.getSize() > 0;
    }

    public float getSoundPitch() {
        float adjuster = this.isTiny() ? 1.4F : 0.8F;
        return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * adjuster;
    }

    protected abstract SoundEvent getJumpSound();

    @Override
    protected abstract SoundEvent getHurtSound(DamageSource source);

    @Override
    protected abstract SoundEvent getDeathSound();

    protected abstract SoundEvent getSquishSound();

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                                  @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, groupData);
        this.setSpawnSize(level, difficulty);
        return data;
    }

    protected abstract void setSpawnSize(ServerLevelAccessor level, DifficultyInstance difficulty);

    static class CubeMobFloatGoal extends Goal {
        private final AbstractCubeMob cube;

        CubeMobFloatGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
            cube.getNavigation().setCanFloat(true);
        }

        @Override
        public boolean canUse() {
            return (this.cube.isInWater() || this.cube.isInLava()) && this.cube.getMoveControl() instanceof CubeMobMoveControl;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.cube.getRandom().nextFloat() < 0.8F) {
                this.cube.getJumpControl().jump();
            }
            if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(1.2);
            }
        }
    }

    static class CubeMobKeepOnJumpingGoal extends Goal {
        private final AbstractCubeMob cube;

        CubeMobKeepOnJumpingGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return !this.cube.isPassenger();
        }

        @Override
        public void tick() {
            if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                control.setWantedMovement(1.0);
            }
        }
    }

    static class CubeMobRandomDirectionGoal extends Goal {
        private final AbstractCubeMob cube;
        private float chosenDegrees;
        private int nextRandomizeTime;

        CubeMobRandomDirectionGoal(AbstractCubeMob cube) {
            this.cube = cube;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.cube.getTarget() == null
                    && (this.cube.onGround() || this.cube.isInWater() || this.cube.isInLava() || this.cube.hasEffect(MobEffects.LEVITATION))
                    && this.cube.getMoveControl() instanceof CubeMobMoveControl;
        }

        @Override
        public void tick() {
            if (--this.nextRandomizeTime <= 0) {
                this.nextRandomizeTime = this.adjustedTickDelay(40 + this.cube.getRandom().nextInt(60));
                this.chosenDegrees = this.cube.getRandom().nextInt(360);
            }
            if (this.cube.getMoveControl() instanceof CubeMobMoveControl control) {
                control.setDirection(this.chosenDegrees, false);
            }
        }
    }

    public static class CubeMobMoveControl extends MoveControl {
        private final AbstractCubeMob cube;
        private float yRot;
        private int jumpDelay;
        private boolean isAggressive;

        public CubeMobMoveControl(AbstractCubeMob cube) {
            super(cube);
            this.cube = cube;
            this.yRot = 180.0F * cube.getYRot() / (float) Math.PI;
        }

        public void setDirection(float yRot, boolean aggressive) {
            this.yRot = yRot;
            this.isAggressive = aggressive;
        }

        public void setWantedMovement(double speedModifier) {
            this.speedModifier = speedModifier;
            this.operation = MoveControl.Operation.MOVE_TO;
        }

        @Override
        public void tick() {
            this.cube.setYRot(this.rotlerp(this.cube.getYRot(), this.yRot, 90.0F));
            this.cube.yHeadRot = this.cube.getYRot();
            this.cube.yBodyRot = this.cube.getYRot();
            if (this.operation != MoveControl.Operation.MOVE_TO) {
                this.cube.setZza(0.0F);
                return;
            }
            this.operation = MoveControl.Operation.WAIT;
            if (this.cube.onGround()) {
                this.cube.setSpeed((float) (this.speedModifier * this.cube.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                if (this.jumpDelay-- <= 0) {
                    this.jumpDelay = this.cube.getJumpDelay();
                    if (this.isAggressive) {
                        this.jumpDelay /= 3;
                    }
                    this.cube.getJumpControl().jump();
                    if (this.cube.doPlayJumpSound()) {
                        this.cube.playSound(this.cube.getJumpSound(), this.cube.getSoundVolume(), this.cube.getSoundPitch());
                    }
                } else {
                    this.cube.xxa = 0.0F;
                    this.cube.zza = 0.0F;
                    this.cube.setSpeed(0.0F);
                }
            } else {
                this.cube.setSpeed((float) (this.speedModifier * this.cube.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            }
        }
    }
}
