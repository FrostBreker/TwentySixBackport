package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.common.entity.RangedZombie;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Frostbite (26.4): an icy zombie that throws ice balls and freezes what it hits in melee.
 */
public class Frostbite extends RangedZombie {
    private static final int MELEE_ATTACK_TICKS = 30;
    private static final int FREEZING_TICKS_ON_MELEE = 60;
    private static final float MAX_RANGED_ATTACK_DISTANCE = 16.0F;

    public Frostbite(EntityType<? extends Frostbite> type, Level level) {
        super(type, level);
        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, 0.0F);
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(1, new RangedZombieRangedAttackGoal(this, 1.0D, this::getRangedAttackIntervalMin,
                this::getRangedAttackIntervalMax, MAX_RANGED_ATTACK_DISTANCE, false));
        this.goalSelector.addGoal(2, new RangedZombieMeleeAttackGoal(this, 1.0D, false, MELEE_ATTACK_TICKS));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes().add(Attributes.MAX_HEALTH, 24.0D).add(Attributes.MOVEMENT_SPEED, 0.21F);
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
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        if (random.nextFloat() > 0.75F) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.ICE_BALL.get()));
        }
    }

    /** 26.4 preferred weapon (#frostbite_preferred_weapons): an ice ball beats anything else. */
    @Override
    protected boolean canReplaceCurrentItem(ItemStack candidate, ItemStack existing) {
        boolean candidatePreferred = candidate.is(ModTags.Items.FROSTBITE_PREFERRED_WEAPONS);
        boolean existingPreferred = existing.is(ModTags.Items.FROSTBITE_PREFERRED_WEAPONS);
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
    protected Projectile getProjectile(Level level, LivingEntity owner, ItemStack item) {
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
            this.level().playSound(null, this.blockPosition(), ModSounds.ENTITY_FROSTBITE_CONVERTED_TO_ZOMBIE.get(), SoundSource.HOSTILE,
                    2.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModEffects.FREEZING.get(), FREEZING_TICKS_ON_MELEE), this);
        }
        return hit;
    }

    private int getRangedAttackIntervalMin() {
        float seconds = switch (this.level().getDifficulty()) {
            case PEACEFUL, NORMAL -> 1.0F;
            case EASY -> 3.0F;
            case HARD -> 0.75F;
        };
        return (int) (20.0F * seconds);
    }

    private int getRangedAttackIntervalMax() {
        float seconds = switch (this.level().getDifficulty()) {
            case PEACEFUL, NORMAL -> 2.0F;
            case EASY -> 3.0F;
            case HARD -> 1.5F;
        };
        return (int) (20.0F * seconds);
    }

    /** Not slowed by powder snow. */
    @Override
    public void makeStuckInBlock(BlockState state, Vec3 speedMultiplier) {
        if (!state.is(Blocks.POWDER_SNOW)) {
            super.makeStuckInBlock(state, speedMultiplier);
        }
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        super.performRangedAttack(target, power);
        this.swingForAttack(InteractionHand.MAIN_HAND);
    }

    /** Used by the freezing conversions: Zombie.handleAttributes is protected. */
    public void applyConversionAttributes(float specialMultiplier) {
        this.handleAttributes(specialMultiplier);
    }
}
