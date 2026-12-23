package fr.frostbreker.twentysix.common.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIZombieAttack;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.Item;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.function.IntSupplier;

/** 26.4 RangedZombie: throws its weapon from a distance and fights by hand when the target is near. */
public abstract class RangedZombie extends EntityZombie implements IRangedAttackMob {
    private static final float MELEE_MODE_DISTANCE_SQR = 9.0F;
    private static final float RANGED_MODE_DISTANCE_SQR = 25.0F;
    /** 26.x ProjectileEntity.getTrajectoryCorrectionFactor: gravity (0.03) × 4. */
    private static final double TRAJECTORY_CORRECTION = 0.12D;
    private boolean isRanged;

    protected RangedZombie(World level) {
        super(level);
    }

    public boolean isRanged() {
        return this.isRanged;
    }

    public abstract Item getRangedWeaponType();

    protected abstract EntityThrowable getProjectile(World level, EntityLivingBase owner);

    protected abstract SoundEvent getRangedAttackSound();

    protected abstract float getMaxRangedAttackDistance();

    @Override
    public void setSwingingArms(boolean swinging) {
        this.setArmsRaised(swinging);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
        EntityThrowable projectile = this.getProjectile(this.world, this);
        double dx = target.posX - this.posX;
        double dy = target.posY + target.height / 3.0D - projectile.posY;
        double dz = target.posZ - this.posZ;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        projectile.shoot(dx, dy + horizontal * TRAJECTORY_CORRECTION, dz, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        this.world.spawnEntity(projectile);
        this.playSound(this.getRangedAttackSound(), 1.0F, 0.4F / (this.rand.nextFloat() * 0.4F + 0.8F));
    }

    protected boolean shouldDoRangedAttack() {
        if (this.getHeldItemMainhand().getItem() != this.getRangedWeaponType()) {
            return false;
        }
        EntityLivingBase target = this.getAttackTarget();
        if (target == null || !target.isEntityAlive()) {
            return false;
        }
        float max = this.getMaxRangedAttackDistance();
        double distanceSqr = this.getDistanceSq(target);
        if (distanceSqr > max * max) {
            return false;
        }
        if (distanceSqr >= (this.isRanged ? MELEE_MODE_DISTANCE_SQR : RANGED_MODE_DISTANCE_SQR)) {
            return true;
        }
        if (distanceSqr <= this.width * 2.0F * this.width * 2.0F + target.width) {
            return false;
        }
        Path path = this.navigator.getPath() != null ? this.navigator.getPath() : this.navigator.getPathToEntityLiving(target);
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        return end != null && target.getDistanceSq(end.x + 0.5D, end.y, end.z + 0.5D) > 2.25D;
    }

    /** The zombie attack with a custom interval. */
    public static class RangedZombieMeleeAttackGoal extends EntityAIZombieAttack {
        private final int interval;

        public RangedZombieMeleeAttackGoal(EntityZombie mob, double speed, boolean longMemory, int interval) {
            super(mob, speed, longMemory);
            this.interval = interval;
        }

        @Override
        protected void checkAndPerformAttack(EntityLivingBase enemy, double distanceSqr) {
            super.checkAndPerformAttack(enemy, distanceSqr);
            if (this.attackTick == 20) {
                this.attackTick = this.interval;
            }
        }
    }

    /**
     * 26.4 RangedAttackGoal with intervals read on each shot (they depend on the difficulty), restricted to the
     * moments when the zombie prefers ranged combat. stopWhenInRange false: the zombie keeps walking toward the target.
     */
    public static class RangedZombieRangedAttackGoal extends EntityAIBase {
        private final RangedZombie zombie;
        private final double speed;
        private final IntSupplier intervalMin;
        private final IntSupplier intervalMax;
        private final float attackRadius;
        private final boolean stopWhenInRange;
        private EntityLivingBase target;
        private int attackTime = -1;
        private int seeTime;

        public RangedZombieRangedAttackGoal(RangedZombie zombie, double speed, IntSupplier intervalMin, IntSupplier intervalMax,
                                            float attackRadius, boolean stopWhenInRange) {
            this.zombie = zombie;
            this.speed = speed;
            this.intervalMin = intervalMin;
            this.intervalMax = intervalMax;
            this.attackRadius = attackRadius;
            this.stopWhenInRange = stopWhenInRange;
            this.setMutexBits(3);
        }

        private boolean hasTarget() {
            EntityLivingBase current = this.zombie.getAttackTarget();
            if (current != null && current.isEntityAlive()) {
                this.target = current;
                return true;
            }
            return false;
        }

        @Override
        public boolean shouldExecute() {
            return this.hasTarget() && this.zombie.shouldDoRangedAttack();
        }

        @Override
        public void startExecuting() {
            this.zombie.setArmsRaised(true);
            this.zombie.isRanged = true;
        }

        @Override
        public void resetTask() {
            this.target = null;
            this.seeTime = 0;
            this.attackTime = -1;
            this.zombie.setArmsRaised(false);
            this.zombie.isRanged = false;
        }

        @Override
        public void updateTask() {
            double distanceSqr = this.zombie.getDistanceSq(this.target);
            boolean canSee = this.zombie.getEntitySenses().canSee(this.target);
            this.seeTime = canSee ? this.seeTime + 1 : 0;
            if (this.stopWhenInRange && distanceSqr <= this.attackRadius * this.attackRadius && this.seeTime >= 5) {
                this.zombie.getNavigator().clearPath();
            } else {
                this.zombie.getNavigator().tryMoveToEntityLiving(this.target, this.speed);
            }
            this.zombie.getLookHelper().setLookPositionWithEntity(this.target, 30.0F, 30.0F);
            int min = this.intervalMin.getAsInt();
            int max = this.intervalMax.getAsInt();
            float ratio = (float) Math.sqrt(distanceSqr) / this.attackRadius;
            if (--this.attackTime == 0) {
                if (!canSee) {
                    return;
                }
                this.zombie.attackEntityWithRangedAttack(this.target, MathHelper.clamp(ratio, 0.1F, 1.0F));
                this.attackTime = MathHelper.floor(ratio * (max - min) + min);
            } else if (this.attackTime < 0) {
                this.attackTime = MathHelper.floor(ratio * (max - min) + min);
            }
        }
    }
}
