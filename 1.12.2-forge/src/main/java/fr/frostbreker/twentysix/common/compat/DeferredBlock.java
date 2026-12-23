package fr.frostbreker.twentysix.common.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.function.Supplier;

public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> {
    public DeferredBlock(ResourceLocation id, Supplier<? extends T> factory) {
        super(id, factory);
    }

    public Item asItem() {
        return Item.getItemFromBlock(this.get());
    }

    public ItemStack toStack() {
        return new ItemStack(this.asItem());
    }
}
