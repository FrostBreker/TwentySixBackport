package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.common.entity.RangedZombie;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import java.util.Random;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.EffectInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.RandomWalkingGoal;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.TurtleEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.monster.ZombifiedPiglinEntity;
import net.minecraft.entity.merchant.villager.AbstractVillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Frostbite (26.4): an icy zombie that throws ice balls and freezes what it hits in melee.
 */
public class Frostbite extends RangedZombie {
    private static final int MELEE_ATTACK_TICKS = 30;
    private static final int FREEZING_TICKS_ON_MELEE = 60;
    private static final float MAX_RANGED_ATTACK_DISTANCE = 16.0F;

    public Frostbite(EntityType<? extends Frostbite> type, World level) {
        super(type, level);
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new RangedZombieRangedAttackGoal(this, 1.0D, this::getRangedAttackIntervalMin,
                this::getRangedAttackIntervalMax, MAX_RANGED_ATTACK_DISTANCE, false));
        this.goalSelector.addGoal(2, new RangedZombieMeleeAttackGoal(this, 1.0D, false, MELEE_ATTACK_TICKS));
        this.goalSelector.addGoal(3, new RandomWalkingGoal(this, 1.0D));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(ZombifiedPiglinEntity.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillagerEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, TurtleEntity.class, 10, true, false, TurtleEntity.BABY_ON_LAND_SELECTOR));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return ZombieEntity.createAttributes().add(Attributes.MAX_HEALTH, 24.0D).add(Attributes.MOVEMENT_SPEED, 0.21F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_FROSTBITE_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_FROSTBITE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ENTITY_FROSTBITE_DEATH.get();
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.ENTITY_FROSTBITE_STEP.get();
    }

    /** No random armor and no iron tool: only an ice ball, 25% of the time. */
    @Override
    protected void populateDefaultEquipmentSlots(DifficultyInstance difficulty) {
        if (this.random.nextFloat() > 0.75F) {
            this.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(ModItems.ICE_BALL.get()));
        }
    }

    /** 26.4 preferred weapon (#frostbite_preferred_weapons): an ice ball beats anything else. */
    @Override
    protected boolean canReplaceCurrentItem(ItemStack candidate, ItemStack existing) {
        boolean candidatePreferred = Compat.is(candidate, ModTags.Items.FROSTBITE_PREFERRED_WEAPONS);
        boolean existingPreferred = Compat.is(existing, ModTags.Items.FROSTBITE_PREFERRED_WEAPONS);
        if (candidatePreferred != existingPreferred) {
            return candidatePreferred;
        }
        return super.canReplaceCurrentItem(candidate, existing);
    }

    @Override
    public Item getRangedWeaponType() {
        return ModItems.ICE_BALL.get();
    }

    @Override
    protected float getMaxRangedAttackDistance() {
        return MAX_RANGED_ATTACK_DISTANCE;
    }

    @Override
    protected ProjectileEntity getProjectile(World level, LivingEntity owner, ItemStack item) {
        return new IceBall(level, owner, item);
    }

    @Override
    protected SoundEvent getRangedAttackSound() {
        return ModSounds.ENTITY_FROSTBITE_THROW.get();
    }

    /** Drowning turns a frostbite back into a zombie (26.4), with its own sound. */
    @Override
    protected void doUnderWaterConversion() {
        if (!ForgeEventFactory.canLivingConvert(this, EntityType.ZOMBIE, timer -> { })) {
            return;
        }
        this.convertToZombieType(EntityType.ZOMBIE);
        if (!this.isSilent()) {
            this.level.playSound(null, this.blockPosition(), ModSounds.ENTITY_FROSTBITE_CONVERTED_TO_ZOMBIE.get(), SoundCategory.HOSTILE,
                    2.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new EffectInstance(ModEffects.FREEZING.get(), FREEZING_TICKS_ON_MELEE));
        }
        return hit;
    }

    private int getRangedAttackIntervalMin() {
        float seconds = switch (this.level.getDifficulty()) {
            case PEACEFUL, NORMAL -> 1.0F;
            case EASY -> 3.0F;
            case HARD -> 0.75F;
        };
        return (int) (20.0F * seconds);
    }

    private int getRangedAttackIntervalMax() {
        float seconds = switch (this.level.getDifficulty()) {
            case PEACEFUL, NORMAL -> 2.0F;
            case EASY -> 3.0F;
            case HARD -> 1.5F;
        };
        return (int) (20.0F * seconds);
    }

    /** Not slowed by powder snow. */
    @Override
    public void makeStuckInBlock(BlockState state, Vector3d speedMultiplier) {
        if (!fr.frostbreker.twentysix.common.compat.Frost.isPowderSnow(state.getBlock())) {
            super.makeStuckInBlock(state, speedMultiplier);
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        super.performRangedAttack(target, power);
        this.swingForAttack(Hand.MAIN_HAND);
    }

    /** Used by the freezing conversions: ZombieEntity.handleAttributes is protected. */
    public void applyConversionAttributes(float specialMultiplier) {
        this.handleAttributes(specialMultiplier);
    }
}
