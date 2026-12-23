package fr.frostbreker.twentysix.chaoscubed.entity;

import fr.frostbreker.twentysix.chaoscubed.init.CCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

/**
 * 26.x EquipSulfurCubeDispenseBehavior (03 §6.11): a dispenser makes a sulfur cube in front swallow a block of
 * #sulfur_cube_swallowable; otherwise the item's previous behaviour runs (TNT priming, block placing, dropping…).
 * Tags are not bound at setup, so every block item is wrapped and the tag is tested on dispense.
 */
public final class EquipSulfurCubeDispenseBehavior implements DispenseItemBehavior {
    private final DispenseItemBehavior fallback;

    private EquipSulfurCubeDispenseBehavior(DispenseItemBehavior fallback) {
        this.fallback = fallback;
    }

    /** Call from FMLCommonSetupEvent.enqueueWork, after vanilla bootstrap registered its behaviours. */
    public static void registerAll() {
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof BlockItem) {
                DispenseItemBehavior previous = DispenserBlock.DISPENSER_REGISTRY.get(item);
                if (!(previous instanceof EquipSulfurCubeDispenseBehavior)) {
                    DispenserBlock.registerBehavior(item, new EquipSulfurCubeDispenseBehavior(previous));
                }
            }
        }
    }

    @Override
    public ItemStack dispense(BlockSource source, ItemStack stack) {
        if (stack.is(CCTags.SULFUR_CUBE_SWALLOWABLE)) {
            BlockPos pos = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            for (SulfurCube cube : source.getLevel().getEntitiesOfClass(SulfurCube.class, new AABB(pos))) {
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
