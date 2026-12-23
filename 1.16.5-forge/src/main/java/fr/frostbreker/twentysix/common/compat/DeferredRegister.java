package fr.frostbreker.twentysix.common.compat;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractBlock;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Thin wrapper over the Forge register with the 1.21.1 helper methods. */
public class DeferredRegister<R extends net.minecraftforge.registries.IForgeRegistryEntry<R>> {
    protected final net.minecraftforge.registries.DeferredRegister<R> register;
    protected final String namespace;
    protected final List<DeferredHolder<R, ? extends R>> entries = new ArrayList<>();

    protected DeferredRegister(net.minecraftforge.registries.IForgeRegistry<R> key, String namespace) {
        this.register = net.minecraftforge.registries.DeferredRegister.create(key, namespace);
        this.namespace = namespace;
    }

    public static <R extends net.minecraftforge.registries.IForgeRegistryEntry<R>> DeferredRegister<R> create(net.minecraftforge.registries.IForgeRegistry<R> key, String namespace) {
        return new DeferredRegister<>(key, namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Supplier<? extends T> factory) {
        DeferredHolder<R, T> holder = new DeferredHolder<>(register.register(name, factory));
        entries.add(holder);
        return holder;
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Function<ResourceLocation, ? extends T> factory) {
        return register(name, () -> factory.apply(new ResourceLocation(namespace, name)));
    }

    public Collection<DeferredHolder<R, ? extends R>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void register(IEventBus modEventBus) {
        register.register(modEventBus);
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(net.minecraftforge.registries.ForgeRegistries.BLOCKS, namespace);
        }

        @Override
        public <T extends Block> DeferredBlock<T> register(String name, Supplier<? extends T> factory) {
            DeferredBlock<T> holder = new DeferredBlock<>(register.register(name, factory));
            entries.add(holder);
            return holder;
        }

        public <T extends Block> DeferredBlock<T> registerBlock(String name, Function<AbstractBlock.Properties, ? extends T> factory,
                                                                AbstractBlock.Properties properties) {
            return register(name, () -> factory.apply(properties));
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, AbstractBlock.Properties properties) {
            return register(name, () -> new Block(properties));
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(net.minecraftforge.registries.ForgeRegistries.ITEMS, namespace);
        }

        @Override
        public <T extends Item> DeferredItem<T> register(String name, Supplier<? extends T> factory) {
            DeferredItem<T> holder = new DeferredItem<>(register.register(name, factory));
            entries.add(holder);
            return holder;
        }

        public <T extends Item> DeferredItem<T> registerItem(String name, Function<Item.Properties, ? extends T> factory, Item.Properties properties) {
            return register(name, () -> factory.apply(properties));
        }

        public <T extends Item> DeferredItem<T> registerItem(String name, Function<Item.Properties, ? extends T> factory) {
            return registerItem(name, factory, fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties());
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties properties) {
            return register(name, () -> new Item(properties));
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerSimpleItem(name, fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<?> block) {
            return register(block.getId().getPath(), () -> new BlockItem(block.get(), fr.frostbreker.twentysix.common.TwentySixCreativeTab.itemProperties()));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<?> block, Item.Properties properties) {
            return register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
        }
    }
}
