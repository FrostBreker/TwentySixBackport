package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.common.compat.Compat;
import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.util.registry.Registry;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.AxisAlignedBB;

/**
 * 26.x EquipSulfurCubeDispenseBehavior (03 §6.11): a dispenser makes a sulfur cube in front swallow a block of
 * #sulfur_cube_swallowable; otherwise the item's previous behaviour runs (TNT priming, block placing, dropping…).
 * Tags are not bound at setup, so every block item is wrapped and the tag is tested on dispense.
 */
public final class EquipSulfurCubeDispenseBehavior implements IDispenseItemBehavior {
    private final IDispenseItemBehavior fallback;

    private EquipSulfurCubeDispenseBehavior(IDispenseItemBehavior fallback) {
        this.fallback = fallback;
    }

    /** Call from FMLCommonSetupEvent.enqueueWork, after vanilla bootstrap registered its behaviours. */
    public static void registerAll() {
        for (Item item : Registry.ITEM) {
            if (item instanceof BlockItem) {
                IDispenseItemBehavior previous = DispenserBlock.DISPENSER_REGISTRY.get(item);
                if (!(previous instanceof EquipSulfurCubeDispenseBehavior)) {
                    DispenserBlock.registerBehavior(item, new EquipSulfurCubeDispenseBehavior(previous));
                }
            }
        }
    }

    @Override
    public ItemStack dispense(IBlockSource source, ItemStack stack) {
        if (Compat.is(stack, CCTags.SULFUR_CUBE_SWALLOWABLE)) {
            BlockPos pos = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            for (SulfurCube cube : source.getLevel().getEntitiesOfClass(SulfurCube.class, new AxisAlignedBB(pos))) {
                if (cube.equipItem(stack)) {
                    stack.shrink(1);
                    source.getLevel().levelEvent(1000, source.getPos(), 0);
                    return stack;
                }
            }
        }
        return this.fallback.dispense(source, stack);
    }
}
