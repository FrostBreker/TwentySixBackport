package fr.frostbreker.twentysix.deepfreeze.entity;

import fr.frostbreker.twentysix.TwentySixMod;
import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.common.entity.RangedZombie;
import fr.frostbreker.twentysix.deepfreeze.init.ModEffects;
import fr.frostbreker.twentysix.deepfreeze.init.ModItems;
import fr.frostbreker.twentysix.deepfreeze.init.ModSounds;
import fr.frostbreker.twentysix.deepfreeze.init.ModTags;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A frozen zombie that throws ice balls (26.4). */
public class Frostbite extends RangedZombie {
    private static final int MELEE_ATTACK_TICKS = 30;
    private static final int FREEZING_TICKS_ON_MELEE = 60;
    private static final float MAX_RANGED_ATTACK_DISTANCE = 16.0F;
    private static final int UNDER_WATER_TIME = 600;
    private static final int CONVERSION_TIME = 300;
    private int underWaterTime;

    public Frostbite(World level) {
        super(level);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new RangedZombieRangedAttackGoal(this, 1.0D, this::getRangedAttackIntervalMin,
                this::getRangedAttackIntervalMax, MAX_RANGED_ATTACK_DISTANCE, false));
        this.tasks.addTask(2, new RangedZombieMeleeAttackGoal(this, 1.0D, false, MELEE_ATTACK_TICKS));
        this.tasks.addTask(3, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true, EntityPigZombie.class));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityVillager.class, false));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityIronGolem.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.21D);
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

    @Override
    protected @Nullable ResourceLocation getLootTable() {
        return TwentySixMod.id("entities/frostbite");
    }

    @Override
    protected ItemStack getSkullDrop() {
        return ItemStack.EMPTY;
    }

    /** No random armor and no iron tool: only an ice ball, 25% of the time. */
    @Override
    protected void setEquipmentBasedOnDifficulty(DifficultyInstance difficulty) {
        if (this.rand.nextFloat() > 0.75F) {
            this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(ModItems.ICE_BALL.get()));
        }
    }

    /** 26.4 preferred weapon (#frostbite_preferred_weapons): an ice ball in the hand stays there. */
    @Override
    protected boolean canEquipItem(ItemStack stack) {
        return super.canEquipItem(stack) && (!C.is(this.getHeldItemMainhand(), ModTags.Items.FROSTBITE_PREFERRED_WEAPONS)
                || getSlotForItemStack(stack) != EntityEquipmentSlot.MAINHAND);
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
    protected EntityThrowable getProjectile(World level, EntityLivingBase owner) {
        return new IceBall(level, owner);
    }

    @Override
    protected SoundEvent getRangedAttackSound() {
        return ModSounds.ENTITY_FROSTBITE_THROW.get();
    }

    /** Drowning turns a frostbite back into a zombie (26.4), with its own sound. */
    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.world.isRemote && this.isEntityAlive() && !this.isAIDisabled()) {
            this.underWaterTime = C.isEyeInWater(this) ? this.underWaterTime + 1 : 0;
            if (this.underWaterTime >= UNDER_WATER_TIME + CONVERSION_TIME) {
                FreezeConversions.convert(this, new EntityZombie(this.world), ModSounds.ENTITY_FROSTBITE_CONVERTED_TO_ZOMBIE.get());
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("InWaterTime", this.underWaterTime);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.underWaterTime = tag.getInteger("InWaterTime");
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && target instanceof EntityLivingBase living) {
            living.addPotionEffect(new PotionEffect(ModEffects.FREEZING.get(), FREEZING_TICKS_ON_MELEE));
        }
        return hit;
    }

    private int getRangedAttackIntervalMin() {
        float seconds = switch (this.world.getDifficulty()) {
            case PEACEFUL, NORMAL -> 1.0F;
            case EASY -> 3.0F;
            case HARD -> 0.75F;
        };
        return (int) (20.0F * seconds);
    }

    private int getRangedAttackIntervalMax() {
        float seconds = switch (this.world.getDifficulty()) {
            case PEACEFUL, NORMAL -> 2.0F;
            case EASY -> 3.0F;
            case HARD -> 1.5F;
        };
        return (int) (20.0F * seconds);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
        super.attackEntityWithRangedAttack(target, power);
        this.swingArm(EnumHand.MAIN_HAND);
    }
}
