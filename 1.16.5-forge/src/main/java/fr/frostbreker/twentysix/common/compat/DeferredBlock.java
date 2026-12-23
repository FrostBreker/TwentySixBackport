package fr.frostbreker.twentysix.common.compat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IItemProvider;
import net.minecraft.block.Block;
import net.minecraftforge.fml.RegistryObject;

public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements IItemProvider {
    public DeferredBlock(RegistryObject<T> object) {
        super(object);
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }

    public ItemStack toStack() {
        return new ItemStack(asItem());
    }
}
