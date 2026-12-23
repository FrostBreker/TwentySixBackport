package fr.frostbreker.twentysix.common.compat;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import java.util.function.Supplier;

public class DeferredItem<T extends Item> extends DeferredHolder<Item, T> {
    public DeferredItem(ResourceLocation id, Supplier<? extends T> factory) {
        super(id, factory);
    }
}
