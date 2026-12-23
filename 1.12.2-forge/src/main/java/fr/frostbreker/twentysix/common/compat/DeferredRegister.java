package fr.frostbreker.twentysix.common.compat;

import fr.frostbreker.twentysix.common.TwentySixCreativeTab;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** The objects of one registry, in registration order. */
public class DeferredRegister<R extends IForgeRegistryEntry<R>> {
    private static final List<DeferredRegister<?>> ALL = new ArrayList<>();
    protected final Class<R> type;
    protected final String namespace;
    protected final List<DeferredHolder<R, ? extends R>> entries = new ArrayList<>();

    protected DeferredRegister(Class<R> type, String namespace) {
        this.type = type;
        this.namespace = namespace;
        ALL.add(this);
    }

    public static <R extends IForgeRegistryEntry<R>> DeferredRegister<R> create(Class<R> type, String namespace) {
        return new DeferredRegister<>(type, namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    /** Registers every object of the type of the event. */
    public static <R extends IForgeRegistryEntry<R>> void onRegister(RegistryEvent.Register<R> event) {
        for (DeferredRegister<?> register : ALL) {
            if (register.type == event.getGenericType()) {
                for (DeferredHolder<?, ?> holder : register.entries) {
                    @SuppressWarnings("unchecked")
                    R value = (R) holder.get();
                    if (value.getRegistryName() == null) {
                        value.setRegistryName(holder.getId());
                    }
                    event.getRegistry().register(value);
                }
            }
        }
    }

    protected ResourceLocation id(String name) {
        return new ResourceLocation(this.namespace, name);
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Supplier<? extends T> factory) {
        DeferredHolder<R, T> holder = new DeferredHolder<>(this.id(name), factory);
        this.entries.add(holder);
        return holder;
    }

    public Collection<DeferredHolder<R, ? extends R>> getEntries() {
        return Collections.unmodifiableList(this.entries);
    }

    /** Loads the class of the caller; the registration is done by the registry events. */
    public void register() {
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Block.class, namespace);
        }

        @Override
        public <T extends Block> DeferredBlock<T> register(String name, Supplier<? extends T> factory) {
            DeferredBlock<T> holder = new DeferredBlock<>(this.id(name), () -> {
                T block = factory.get();
                block.setTranslationKey(this.namespace + "." + name);
                return block;
            });
            this.entries.add(holder);
            return holder;
        }

        public <T extends Block> DeferredBlock<T> registerBlock(String name, Function<Props, ? extends T> factory, Props properties) {
            return this.register(name, () -> factory.apply(properties));
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, Props properties) {
            return this.register(name, () -> new fr.frostbreker.twentysix.common.block.ModBlock(properties));
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(Item.class, namespace);
        }

        @Override
        public <T extends Item> DeferredItem<T> register(String name, Supplier<? extends T> factory) {
            DeferredItem<T> holder = new DeferredItem<>(this.id(name), () -> {
                T item = factory.get();
                if (!(item instanceof ItemBlock)) {
                    item.setTranslationKey(this.namespace + "." + name);
                }
                item.setCreativeTab(TwentySixCreativeTab.MAIN);
                return item;
            });
            this.entries.add(holder);
            return holder;
        }

        public DeferredItem<Item> registerSimpleBlockItem(DeferredBlock<?> block) {
            return this.register(block.getId().getPath(), () -> itemOf(block.get()));
        }

        private static Item itemOf(Block block) {
            if (block instanceof fr.frostbreker.twentysix.common.block.ModSlab) {
                return new fr.frostbreker.twentysix.common.block.ItemModSlab(block);
            }
            return block instanceof net.minecraft.block.BlockDoor ? new net.minecraft.item.ItemDoor(block) : new ItemBlock(block);
        }
    }
}
