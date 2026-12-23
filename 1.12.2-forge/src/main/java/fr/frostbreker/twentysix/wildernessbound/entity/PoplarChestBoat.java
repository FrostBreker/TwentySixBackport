package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;

import javax.annotation.Nullable;

/** Boat with a chest: one passenger and 27 slots. */
public class PoplarChestBoat extends PoplarBoat {
    private final InventoryBasic inventory = new InventoryBasic("entity.twentysix.poplar_chest_boat.name", false, 27) {
        @Override
        public boolean isUsableByPlayer(EntityPlayer player) {
            return !PoplarChestBoat.this.isDead && PoplarChestBoat.this.getDistanceSq(player) <= 64.0D;
        }
    };
    private boolean dropContents = true;

    public PoplarChestBoat(World level) {
        super(level);
    }

    public PoplarChestBoat(World level, double x, double y, double z) {
        super(level, x, y, z);
    }

    public IInventory getInventory() {
        return this.inventory;
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    /** The passenger sits in front of the chest. */
    @Override
    public void updatePassenger(Entity passenger) {
        if (this.isPassenger(passenger)) {
            double y = this.posY + (this.isDead ? 0.01D : this.getMountedYOffset()) + passenger.getYOffset();
            Vec3d vec = new Vec3d(0.15D, 0.0D, 0.0D).rotateYaw(-this.rotationYaw * ((float) Math.PI / 180F) - ((float) Math.PI / 2F));
            passenger.setPosition(this.posX + vec.x, y, this.posZ + vec.z);
            float turn = this.rotationYaw - this.prevRotationYaw;
            passenger.rotationYaw += turn;
            passenger.setRotationYawHead(passenger.getRotationYawHead() + turn);
            this.applyYawToEntity(passenger);
        }
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (this.canFitPassenger(player) && !player.isSneaking()) {
            return super.processInitialInteract(player, hand);
        }
        if (!this.world.isRemote) {
            player.displayGUIChest(this.inventory);
        }
        return true;
    }

    @Override
    public void setDead() {
        if (this.dropContents && !this.isDead && !this.world.isRemote) {
            InventoryHelper.dropInventoryItems(this.world, this, this.inventory);
        }
        super.setDead();
    }

    /** The items go with the boat to the other dimension. */
    @Override
    public @Nullable Entity changeDimension(int dimension, ITeleporter teleporter) {
        this.dropContents = false;
        return super.changeDimension(dimension, teleporter);
    }

    @Override
    public Item getItemBoat() {
        return WBItems.POPLAR_CHEST_BOAT.get();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NonNullList<ItemStack> stacks = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < stacks.size(); i++) {
            stacks.set(i, this.inventory.getStackInSlot(i));
        }
        ItemStackHelper.saveAllItems(tag, stacks);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        NonNullList<ItemStack> stacks = NonNullList.withSize(27, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, stacks);
        for (int i = 0; i < stacks.size(); i++) {
            this.inventory.setInventorySlotContents(i, stacks.get(i));
        }
    }
}
