package fr.frostbreker.twentysix.common.entity;

import fr.frostbreker.twentysix.common.compat.Compat;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Hand;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.pathfinding.Path;

import java.util.EnumSet;
import java.util.function.IntSupplier;

/**
 * 26.4 RangedZombie: a zombie that throws its ranged weapon when the target is far or out of reach,
 * and fights in melee otherwise. Rewritten for 1.21.1.
 */
public abstract class RangedZombie extends ZombieEntity implements IRangedAttackMob {
    private static final float MELEE_MODE_DISTANCE_SQR = 9.0F;
    private static final float RANGED_MODE_DISTANCE_SQR = 25.0F;
    /** 26.x ProjectileEntity.getTrajectoryCorrectionFactor: gravity (0.03) × 4. */
    private static final double TRAJECTORY_CORRECTION = 0.12D;
    private boolean isRanged;

    protected RangedZombie(EntityType<? extends ZombieEntity> type, World level) {
        super(type, level);
    }

    public boolean isRanged() {
        return this.isRanged;
    }

    /** 26.x IRangedAttackMob.rangedAttackUncertainty: 14 - difficulty id × 4. */
    public float rangedAttackUncertainty(World level) {
        return 14 - level.getDifficulty().getId() * 4;
    }

    public abstract Item getRangedWeaponType();

    protected abstract ProjectileEntity getProjectile(World level, LivingEntity owner, ItemStack item);

    protected abstract SoundEvent getRangedAttackSound();

    protected abstract float getMaxRangedAttackDistance();

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        ItemStack held = this.getMainHandItem();
        ItemStack ammo = Compat.is(held, this.getRangedWeaponType()) ? held : new ItemStack(this.getRangedWeaponType());
        ProjectileEntity projectile = this.getProjectile(this.level, this, ammo);
        double dx = target.getX() - this.getX();
        double dy = target.getY(1.0D / 3.0D) - projectile.getY();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (this.level instanceof ServerWorld serverLevel) {
            projectile.shoot(dx, dy + horizontal * TRAJECTORY_CORRECTION, dz, 1.6F, this.rangedAttackUncertainty(serverLevel));
            serverLevel.addFreshEntity(projectile);
        }
        this.playSound(this.getRangedAttackSound(), 1.0F, 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    protected boolean shouldDoRangedAttack() {
        if (this.getMainHandItem().getItem() != this.getRangedWeaponType()) {
            return false;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        float max = this.getMaxRangedAttackDistance();
        double distanceSqr = this.distanceToSqr(target);
        if (distanceSqr > max * max) {
            return false;
        }
        float threshold = this.isRanged ? MELEE_MODE_DISTANCE_SQR : RANGED_MODE_DISTANCE_SQR;
        if (distanceSqr >= threshold) {
            return true;
        }
        if (this.distanceToSqr(target) <= this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + target.getBbWidth()) {
            return false;
        }
        Path path = this.navigation.getPath() != null ? this.navigation.getPath() : this.navigation.createPath(target, 0);
        return path != null && path.getTarget().equals(target.blockPosition()) && !path.canReach();
    }

    /** ZombieAttackGoal with a custom attack interval (26.4 passes it to the constructor). */
    public static class RangedZombieMeleeAttackGoal extends ZombieAttackGoal {
        private final int attackInterval;

        public RangedZombieMeleeAttackGoal(ZombieEntity mob, double speedModifier, boolean trackTarget, int attackInterval) {
            super(mob, speedModifier, trackTarget);
            this.attackInterval = attackInterval;
        }

        @Override
        protected void resetAttackCooldown() {
            // MeleeAttackGoal hard-codes 20 ticks here in 1.21.1.
            this.setCooldown(this.attackInterval);
        }

        @Override
        protected int getAttackInterval() {
            return this.attackInterval;
        }

        private void setCooldown(int ticks) {
            ((fr.frostbreker.twentysix.mixin.MeleeAttackGoalAccessor) this).twentysix$setTicksUntilNextAttack(ticks);
        }
    }

    /**
     * 26.4 RangedAttackGoal with intervals read on each shot (they depend on the difficulty), restricted to the
     * moments when the zombie prefers ranged combat. stopWhenInRange false: the zombie keeps walking toward the target.
     */
    public static class RangedZombieRangedAttackGoal extends Goal {
        private final RangedZombie zombie;
        private final double speedModifier;
        private final IntSupplier attackIntervalMin;
        private final IntSupplier attackIntervalMax;
        private final float attackRadius;
        private final float attackRadiusSqr;
        private final boolean stopWhenInRange;
        private LivingEntity target;
        private int attackTime = -1;
        private int seeTime;

        public RangedZombieRangedAttackGoal(RangedZombie zombie, double speedModifier, IntSupplier attackIntervalMin,
                                            IntSupplier attackIntervalMax, float attackRadius, boolean stopWhenInRange) {
            this.zombie = zombie;
            this.speedModifier = speedModifier;
            this.attackIntervalMin = attackIntervalMin;
            this.attackIntervalMax = attackIntervalMax;
            this.attackRadius = attackRadius;
            this.attackRadiusSqr = attackRadius * attackRadius;
            this.stopWhenInRange = stopWhenInRange;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean hasTarget() {
            LivingEntity current = this.zombie.getTarget();
            if (current != null && current.isAlive()) {
                this.target = current;
                return true;
            }
            return false;
        }

        @Override
        public boolean canUse() {
            return this.hasTarget() && this.zombie.shouldDoRangedAttack();
        }

        @Override
        public boolean canContinueToUse() {
            return (this.hasTarget() || this.target.isAlive() && !this.zombie.getNavigation().isDone())
                    && this.zombie.shouldDoRangedAttack();
        }

        @Override
        public void start() {
            super.start();
            this.zombie.setAggressive(true);
            this.zombie.isRanged = true;
        }

        @Override
        public void stop() {
            this.target = null;
            this.seeTime = 0;
            this.attackTime = -1;
            this.zombie.setAggressive(false);
            this.zombie.isRanged = false;
        }

        @Override
        public void tick() {
            double distanceSqr = this.zombie.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
            boolean canSee = this.zombie.getSensing().canSee(this.target);
            this.seeTime = canSee ? this.seeTime + 1 : 0;
            if (this.stopWhenInRange && distanceSqr <= this.attackRadiusSqr && this.seeTime >= 5) {
                this.zombie.getNavigation().stop();
            } else {
                this.zombie.getNavigation().moveTo(this.target, this.speedModifier);
            }
            this.zombie.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
            int min = this.attackIntervalMin.getAsInt();
            int max = this.attackIntervalMax.getAsInt();
            if (--this.attackTime == 0) {
                if (!canSee) {
                    return;
                }
                float ratio = (float) Math.sqrt(distanceSqr) / this.attackRadius;
                this.zombie.performRangedAttack(this.target, MathHelper.clamp(ratio, 0.1F, 1.0F));
                this.attackTime = MathHelper.floor(ratio * (max - min) + min);
            } else if (this.attackTime < 0) {
                this.attackTime = MathHelper.floor(MathHelper.lerp(Math.sqrt(distanceSqr) / this.attackRadius, min, max));
            }
        }
    }

    /** Swing helper kept for subclasses (26.x swingForAttack). */
    protected void swingForAttack(Hand hand) {
        this.swing(hand);
    }
}
