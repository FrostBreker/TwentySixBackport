package fr.frostbreker.twentysix.wildernessbound.entity;

import net.minecraft.util.NonNullList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import fr.frostbreker.twentysix.wildernessbound.init.WBEntities;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.entity.monster.piglin.PiglinTasks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootParameters;

import javax.annotation.Nullable;

/** Poplar boat with chest: this version has no chest boat, so the mod brings the whole entity. */
public class PoplarChestBoat extends BoatEntity implements IInventory, INamedContainerProvider {
    private static final int CONTAINER_SIZE = 27;
    private NonNullList<ItemStack> itemStacks = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    @Nullable
    private ResourceLocation lootTable;
    private long lootTableSeed;

    public PoplarChestBoat(EntityType<? extends BoatEntity> type, World level) {
        super(type, level);
    }

    public PoplarChestBoat(World level, double x, double y, double z) {
        this(WBEntities.POPLAR_CHEST_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && !this.isEyeInFluid(net.minecraft.tags.FluidTags.WATER);
    }

    @Override
    public void positionRider(Entity passenger) {
        if (this.hasPassenger(passenger)) {
            float xOffset = 0.15F;
            float yOffset = (float) ((this.removed ? 0.01D : this.getPassengersRidingOffset()) + passenger.getMyRidingOffset());
            net.minecraft.util.math.vector.Vector3d vec = (new net.minecraft.util.math.vector.Vector3d(xOffset, 0.0D, 0.0D))
                    .yRot(-this.yRot * ((float) Math.PI / 180F) - ((float) Math.PI / 2F));
            passenger.setPos(this.getX() + vec.x, this.getY() + yOffset, this.getZ() + vec.z);
            passenger.yRot = passenger.yRot + this.yRot - this.yRotO;
            passenger.setYHeadRot(passenger.getYHeadRot() + this.yRot - this.yRotO);
            this.clampRotation(passenger);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.toString());
            if (this.lootTableSeed != 0L) {
                tag.putLong("LootTableSeed", this.lootTableSeed);
            }
        } else {
            ItemStackHelper.saveAllItems(tag, this.itemStacks);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.itemStacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (tag.contains("LootTable", 8)) {
            this.lootTable = new ResourceLocation(tag.getString("LootTable"));
            this.lootTableSeed = tag.getLong("LootTableSeed");
        } else {
            ItemStackHelper.loadAllItems(tag, this.itemStacks);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level.isClientSide && this.removed && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            Entity entity = source.getDirectEntity();
            if (entity instanceof PlayerEntity player) {
                PiglinTasks.angerNearbyPiglins(player, true);
            }
        }
        return result;
    }

    @Override
    public void remove(boolean keepData) {
        // Changing dimension keeps the data; unloading does not come here.
        if (!this.level.isClientSide && !keepData && !this.removed) {
            InventoryHelper.dropContents(this.level, this, this);
        }
        super.remove(keepData);
    }

    @Override
    public ActionResultType interact(PlayerEntity player, Hand hand) {
        if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) {
            return super.interact(player, hand);
        }
        if (!this.level.isClientSide) {
            this.openChestMenu(player);
        }
        return ActionResultType.sidedSuccess(this.level.isClientSide);
    }

    public void openChestMenu(PlayerEntity player) {
        player.openMenu(this);
        if (!player.level.isClientSide) {
            PiglinTasks.angerNearbyPiglins(player, true);
        }
    }

    @Override
    public Item getDropItem() {
        return WBItems.POPLAR_CHEST_BOAT.get();
    }

    public void unpackLootTable(@Nullable PlayerEntity player) {
        if (this.lootTable != null && this.level.getServer() != null) {
            LootTable table = this.level.getServer().getLootTables().get(this.lootTable);
            this.lootTable = null;
            LootContext.Builder builder = new LootContext.Builder((ServerWorld) this.level)
                    .withParameter(LootParameters.ORIGIN, this.position())
                    .withOptionalRandomSeed(this.lootTableSeed);
            if (player != null) {
                builder.withLuck(player.getLuck()).withParameter(LootParameters.THIS_ENTITY, player);
            }
            table.fill(this, builder.create(LootParameterSets.CHEST));
        }
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        this.unpackLootTable(null);
        for (ItemStack stack : this.itemStacks) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        this.unpackLootTable(null);
        return this.itemStacks.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        this.unpackLootTable(null);
        return ItemStackHelper.removeItem(this.itemStacks, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        this.unpackLootTable(null);
        ItemStack stack = this.itemStacks.get(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.itemStacks.set(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.unpackLootTable(null);
        this.itemStacks.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return !this.removed && this.position().closerThan(player.position(), 8.0D);
    }

    @Override
    public void clearContent() {
        this.unpackLootTable(null);
        this.itemStacks.clear();
    }

    @Override
    public void stopOpen(PlayerEntity player) {
    }

    @Nullable
    @Override
    public Container createMenu(int containerId, PlayerInventory playerInventory, PlayerEntity player) {
        if (this.lootTable != null && player.isSpectator()) {
            return null;
        }
        this.unpackLootTable(player);
        return ChestContainer.threeRows(containerId, playerInventory, this);
    }

    /** The vanilla spawn packet of this version only knows the vanilla entity types. */
    @Override
    public net.minecraft.network.IPacket<?> getAddEntityPacket() {
        return net.minecraftforge.fml.network.NetworkHooks.getEntitySpawningPacket(this);
    }
}
