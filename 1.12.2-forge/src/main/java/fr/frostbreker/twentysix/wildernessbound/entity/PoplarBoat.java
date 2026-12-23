package fr.frostbreker.twentysix.wildernessbound.entity;

import fr.frostbreker.twentysix.common.compat.C;
import fr.frostbreker.twentysix.wildernessbound.init.WBBlocks;
import fr.frostbreker.twentysix.wildernessbound.init.WBItems;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class PoplarBoat extends EntityBoat {
    public PoplarBoat(World level) {
        super(level);
    }

    public PoplarBoat(World level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public Item getItemBoat() {
        return WBItems.POPLAR_BOAT.get();
    }

    /** A boat that breaks in a fall leaves the planks of its own wood. */
    @Override
    public @Nullable EntityItem entityDropItem(ItemStack stack, float offset) {
        return super.entityDropItem(C.is(stack, Item.getItemFromBlock(Blocks.PLANKS))
                ? new ItemStack(WBBlocks.POPLAR_PLANKS.get(), stack.getCount()) : stack, offset);
    }
}
