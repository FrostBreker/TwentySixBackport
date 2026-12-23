package fr.frostbreker.twentysix.common.block;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;

/** A falling piece of a spike: it hurts what it falls on and always drops as an item. */
public class FallingSpeleothemEntity extends Entity implements IEntityAdditionalSpawnData {
    public static final DamageSource FALLING_STALACTITE = new DamageSource("fallingStalactite");
    private IBlockState state = net.minecraft.init.Blocks.AIR.getDefaultState();
    private int time;
    private float damagePerBlock;
    private int maxDamage;

    public FallingSpeleothemEntity(World level) {
        super(level);
        this.setSize(0.98F, 0.98F);
        this.preventEntitySpawning = true;
    }

    public FallingSpeleothemEntity(World level, BlockPos pos, IBlockState state) {
        this(level);
        this.state = state;
        this.setPosition(pos.getX() + 0.5D, pos.getY() + (1.0F - this.height) / 2.0F, pos.getZ() + 0.5D);
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
    }

    public void setDamage(float perBlock, int max) {
        this.damagePerBlock = perBlock;
        this.maxDamage = max;
    }

    public IBlockState getState() {
        return this.state;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.time++ == 0 && !this.world.isRemote) {
            BlockPos pos = new BlockPos(this);
            if (this.world.getBlockState(pos).getBlock() != this.state.getBlock()) {
                this.setDead();
                return;
            }
            this.world.setBlockToAir(pos);
        }
        this.motionY -= 0.04D;
        this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
        this.motionX *= 0.98D;
        this.motionY *= 0.98D;
        this.motionZ *= 0.98D;
        if (!this.world.isRemote && (this.onGround || this.time > 600 || this.time > 100 && this.posY < 1.0D)) {
            this.setDead();
            if (this.world.getGameRules().getBoolean("doEntityDrops")) {
                SoundEvent sound = this.state.getBlock() instanceof SpeleothemBlock block ? block.getStalactiteLandingSound() : null;
                if (sound != null && !this.isSilent()) {
                    this.world.playSound(null, new BlockPos(this), sound, SoundCategory.BLOCKS, 2.0F, this.rand.nextFloat() * 0.1F + 0.9F);
                }
                this.entityDropItem(new ItemStack(this.state.getBlock()), 0.0F);
            }
        }
    }

    @Override
    public void fall(float distance, float multiplier) {
        int blocks = MathHelper.ceil(distance - 1.0F);
        if (this.damagePerBlock > 0.0F && blocks > 0) {
            float damage = Math.min(MathHelper.floor(blocks * this.damagePerBlock), this.maxDamage);
            for (Entity entity : this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox())) {
                entity.attackEntityFrom(FALLING_STALACTITE, damage);
            }
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("State", Block.getStateId(this.state));
        tag.setInteger("Time", this.time);
        tag.setFloat("Damage", this.damagePerBlock);
        tag.setInteger("MaxDamage", this.maxDamage);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.state = Block.getStateById(tag.getInteger("State"));
        this.time = tag.getInteger("Time");
        this.damagePerBlock = tag.getFloat("Damage");
        this.maxDamage = tag.getInteger("MaxDamage");
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(Block.getStateId(this.state));
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.state = Block.getStateById(buffer.readInt());
    }

    @Override
    public boolean canRenderOnFire() {
        return false;
    }

    @Override
    public EnumFacing getHorizontalFacing() {
        return EnumFacing.NORTH;
    }
}
