package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import fr.frostbreker.twentysix.wildernessbound.init.WBSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;

/** A cushion on the ground: one player sits on it. */
public class Cushion extends Entity {
    private static final EnumDyeColor DEFAULT_COLOR = EnumDyeColor.WHITE;
    private static final int CHECK_INTERVAL = 100;
    private static final DataParameter<Byte> DATA_COLOR = EntityDataManager.createKey(Cushion.class, DataSerializers.BYTE);
    private int ticksSinceLastCheck;
    /** Ticks during which a cushion broken by lightning protects its item. */
    private static final int LIGHTNING_DROP_INVULNERABLE_TICKS = 20;

    public Cushion(World level) {
        super(level);
        this.setSize(1.0F, 0.25F);
        this.setNoGravity(true);
    }

    public EnumDyeColor getColor() {
        return EnumDyeColor.byMetadata(this.dataManager.get(DATA_COLOR));
    }

    public void setColor(EnumDyeColor color) {
        this.dataManager.set(DATA_COLOR, (byte) color.getMetadata());
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(DATA_COLOR, (byte) DEFAULT_COLOR.getMetadata());
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.world.isRemote) {
            return;
        }
        if (this.posY < -64.0D) {
            this.outOfWorld();
        }
        if (this.ticksSinceLastCheck++ >= CHECK_INTERVAL) {
            this.ticksSinceLastCheck = 0;
            IBlockState state = this.world.getBlockState(new BlockPos(this));
            if (state.getMaterial() == Material.LAVA) {
                this.attackEntityFrom(DamageSource.LAVA, 4.0F);
            }
            this.destroyIfInFire();
            if (!this.isDead && !wouldSurviveAt(this.world, this.getEntityBoundingBox())) {
                this.setDead();
                this.dropItem(null);
            }
        }
    }

    public void destroyIfInFire() {
        AxisAlignedBB box = this.getEntityBoundingBox().shrink(1.0E-7D);
        for (BlockPos p : BlockPos.getAllInBox(new BlockPos(box.minX, box.minY, box.minZ), new BlockPos(box.maxX, box.maxY, box.maxZ))) {
            if (!this.isDead && this.world.getBlockState(p).getMaterial() == Material.FIRE) {
                this.attackEntityFrom(DamageSource.IN_FIRE, 1.0F);
            }
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    public boolean hitByEntity(Entity entity) {
        if (entity instanceof EntityPlayer player) {
            return !this.world.isBlockModifiable(player, new BlockPos(this)) || this.attackEntityFrom(DamageSource.causePlayerDamage(player), 0.0F);
        }
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (source.getTrueSource() instanceof EntityPlayer player
                && (!player.isAllowEdit() || !this.world.isBlockModifiable(player, new BlockPos(this)))) {
            return false;
        }
        if (this.isEntityInvulnerable(source) || source.isExplosion()
                && source.getImmediateSource() != null && source.getImmediateSource().isInWater()) {
            return false;
        }
        if (source.getTrueSource() instanceof EntityLiving && !this.world.getGameRules().getBoolean("mobGriefing")) {
            return false;
        }
        if (!this.isDead && !this.world.isRemote) {
            this.setDead();
            this.markVelocityChanged();
            this.dropItem(source.getTrueSource());
        }
        return true;
    }

    /** Pushed by a piston or by a hit: it comes off. */
    @Override
    public void move(MoverType type, double x, double y, double z) {
        this.breakWhenMoved(x, y, z);
    }

    @Override
    public void addVelocity(double x, double y, double z) {
        this.breakWhenMoved(x, y, z);
    }

    private void breakWhenMoved(double x, double y, double z) {
        if (!this.world.isRemote && !this.isDead && x * x + y * y + z * z > 0.0D) {
            this.setDead();
            this.dropItem(null);
        }
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (player.isSneaking() || this.isBeingRidden()) {
            return false;
        }
        if (!this.world.isRemote && player.startRiding(this)) {
            this.playSound(WBSounds.ENTITY_CUSHION_SIT.get(), 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.world.isRemote && !this.isDead) {
            this.playSound(WBSounds.ENTITY_CUSHION_GET_UP.get(), 1.0F, 1.0F);
        }
    }

    @Override
    public void onStruckByLightning(EntityLightningBolt lightning) {
        if (!this.isDead && !this.world.isRemote) {
            this.setDead();
            this.dropItem(lightning);
        }
    }

    public void dropItem(@Nullable Entity causedBy) {
        this.playSound(WBSounds.ENTITY_CUSHION_BREAK.get(), 1.0F, 1.0F);
        if (!(this.world instanceof WorldServer level)) {
            return;
        }
        level.spawnParticle(EnumParticleTypes.BLOCK_CRACK, this.posX, this.posY + this.height * 2.0D / 3.0D, this.posZ, 10,
                this.width / 4.0F, this.height / 4.0F, this.width / 4.0F, 0.05D,
                Block.getStateId(Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, this.getColor())));
        if (!level.getGameRules().getBoolean("doEntityDrops") || causedBy instanceof EntityPlayer player && player.capabilities.isCreativeMode) {
            return;
        }
        ItemStack stack = new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
        if (this.hasCustomName()) {
            stack.setStackDisplayName(this.getCustomNameTag());
        }
        EntityItem item = this.entityDropItem(stack, 0.0F);
        if (item != null && causedBy instanceof EntityLightningBolt) {
            // The dropped item survives the fire of the lightning.
            item.setEntityInvulnerable(true);
            PROTECTED.put(item, LIGHTNING_DROP_INVULNERABLE_TICKS);
        }
    }

    private static final Map<EntityItem, Integer> PROTECTED = new WeakHashMap<>();

    /** Ends the protection of the items dropped by lightning. */
    public static void tickProtectedItems() {
        PROTECTED.entrySet().removeIf(entry -> {
            entry.setValue(entry.getValue() - 1);
            if (entry.getValue() <= 0) {
                entry.getKey().setEntityInvulnerable(false);
                return true;
            }
            return false;
        });
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(WBItems.CUSHIONS.get(this.getColor()).get());
    }

    public static AxisAlignedBB boxAt(double x, double y, double z) {
        return new AxisAlignedBB(x - 0.5D, y, z - 0.5D, x + 0.5D, y + 0.25D, z + 0.5D);
    }

    public static boolean canBePlacedAt(World level, AxisAlignedBB box) {
        return wouldSurviveAt(level, box) && !isAnchorBuried(level, box);
    }

    public static boolean wouldSurviveAt(World level, AxisAlignedBB box) {
        return hasAnchorBelow(level, box) && !isCoveredBySuffocatingBlocks(level, box);
    }

    /** A block whose outline touches the 1/64 slice under the cushion. */
    private static boolean hasAnchorBelow(World level, AxisAlignedBB box) {
        AxisAlignedBB anchor = new AxisAlignedBB(box.minX, box.minY - 0.015625D, box.minZ, Math.nextDown(box.maxX), box.minY, Math.nextDown(box.maxZ));
        List<AxisAlignedBB> boxes = new ArrayList<>();
        for (BlockPos p : BlockPos.getAllInBox(new BlockPos(anchor.minX, anchor.minY - 0.125D, anchor.minZ),
                new BlockPos(anchor.maxX, anchor.maxY, anchor.maxZ))) {
            IBlockState state = level.getBlockState(p);
            if (C.isAir(state) || state.getMaterial().isLiquid()) {
                continue;
            }
            if (state.getBoundingBox(level, p).offset(p).intersects(anchor)) {
                return true;
            }
            state.addCollisionBoxToList(level, p, anchor, boxes, null, false);
            if (!boxes.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** The slice just above the surface is entirely inside of blocks. */
    private static boolean isAnchorBuried(World level, AxisAlignedBB box) {
        AxisAlignedBB slice = new AxisAlignedBB(box.minX, box.minY, box.minZ, box.maxX, box.minY + 0.015625D, box.maxZ).shrink(1.0E-7D);
        List<AxisAlignedBB> boxes = level.getCollisionBoxes(null, slice);
        for (int i = 0; i < 64; i++) {
            Vec3d point = new Vec3d(slice.minX + (i % 8 + 0.5D) / 8.0D, slice.minY + 0.0078D, slice.minZ + (i / 8 + 0.5D) / 8.0D);
            if (boxes.stream().noneMatch(b -> b.contains(point))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isCoveredBySuffocatingBlocks(World level, AxisAlignedBB box) {
        AxisAlignedBB inner = box.shrink(1.0E-7D);
        for (BlockPos p : BlockPos.getAllInBox(new BlockPos(inner.minX, inner.minY, inner.minZ),
                new BlockPos(inner.maxX, inner.maxY, inner.maxZ))) {
            if (!level.getBlockState(p).causesSuffocation()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setString("color", WBBlocks.name(this.getColor()));
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.setColor(colorByName(tag.getString("color")));
    }

    public static EnumDyeColor colorByName(String name) {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            if (WBBlocks.name(color).equals(name)) {
                return color;
            }
        }
        return DEFAULT_COLOR;
    }
}
