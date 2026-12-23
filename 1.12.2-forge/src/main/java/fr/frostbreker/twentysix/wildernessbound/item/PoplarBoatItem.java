package fr.frostbreker.twentysix.wildernessbound.item;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarBoat;
import fr.frostbreker.twentysix.wildernessbound.entity.PoplarChestBoat;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PoplarBoatItem extends Item {
    private final boolean chest;

    public PoplarBoatItem(boolean chest) {
        this.chest = chest;
        this.setMaxStackSize(1);
    }

    private EntityBoat createBoat(World level, double x, double y, double z) {
        return this.chest ? new PoplarChestBoat(level, x, y, z) : new PoplarBoat(level, x, y, z);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        RayTraceResult hit = this.rayTrace(level, player, true);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        Vec3d eye = player.getPositionEyes(1.0F);
        Vec3d reach = player.getLook(1.0F).scale(5.0D);
        for (Entity entity : level.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().expand(reach.x, reach.y, reach.z).grow(1.0D))) {
            if (entity.canBeCollidedWith() && entity.getEntityBoundingBox().grow(entity.getCollisionBorderSize()).contains(eye)) {
                return new ActionResult<>(EnumActionResult.PASS, stack);
            }
        }
        EntityBoat boat = this.createBoat(level, hit.hitVec.x, hit.hitVec.y, hit.hitVec.z);
        boat.rotationYaw = player.rotationYaw;
        if (!level.getCollisionBoxes(boat, boat.getEntityBoundingBox().grow(-0.1D)).isEmpty()) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        if (!level.isRemote) {
            level.spawnEntity(boat);
        }
        C.consume(stack, player);
        player.addStat(StatList.getObjectUseStats(this));
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    public static void registerDispenseBehaviors() {
        for (PoplarBoatItem item : new PoplarBoatItem[]{WBItems.POPLAR_BOAT.get(), WBItems.POPLAR_CHEST_BOAT.get()}) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, new BehaviorDefaultDispenseItem() {
                @Override
                protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                    EnumFacing direction = source.getBlockState().getValue(BlockDispenser.FACING);
                    World level = source.getWorld();
                    double x = source.getX() + direction.getXOffset() * 1.125D;
                    double y = source.getY() + direction.getYOffset() * 1.125D;
                    double z = source.getZ() + direction.getZOffset() * 1.125D;
                    BlockPos front = source.getBlockPos().offset(direction);
                    double offset;
                    if (level.getBlockState(front).getMaterial() == Material.WATER) {
                        offset = 1.0D;
                    } else if (level.isAirBlock(front) && level.getBlockState(front.down()).getMaterial() == Material.WATER) {
                        offset = 0.0D;
                    } else {
                        return super.dispenseStack(source, stack);
                    }
                    EntityBoat boat = item.createBoat(level, x, y + offset, z);
                    boat.rotationYaw = direction.getHorizontalAngle();
                    level.spawnEntity(boat);
                    stack.shrink(1);
                    return stack;
                }
            });
        }
    }
}
