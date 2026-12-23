package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import fr.frostbreker.twentysix.common.compat.C;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

/** Dispensers put blocks into a sulfur cube in front of them. */
public final class EquipSulfurCubeDispenseBehavior implements IBehaviorDispenseItem {
    private final IBehaviorDispenseItem fallback;

    private EquipSulfurCubeDispenseBehavior(IBehaviorDispenseItem fallback) {
        this.fallback = fallback;
    }

    public static void registerAll() {
        for (Item item : Item.REGISTRY) {
            if (item instanceof ItemBlock) {
                IBehaviorDispenseItem previous = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(item);
                if (!(previous instanceof EquipSulfurCubeDispenseBehavior)) {
                    BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, new EquipSulfurCubeDispenseBehavior(previous));
                }
            }
        }
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        if (C.is(stack, CCTags.SULFUR_CUBE_SWALLOWABLE)) {
            BlockPos pos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
            for (SulfurCube cube : source.getWorld().getEntitiesWithinAABB(SulfurCube.class, new AxisAlignedBB(pos))) {
                if (cube.equipItem(stack)) {
                    stack.shrink(1);
                    source.getWorld().playEvent(1000, source.getBlockPos(), 0);
                    return stack;
                }
            }
        }
        return this.fallback.dispense(source, stack);
    }
}
