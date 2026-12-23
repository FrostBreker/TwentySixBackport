package fr.frostbreker.twentysix.common.compat;

import net.minecraft.util.ResourceLocation;
import java.util.function.Supplier;

/** An object of the mod, created on first use and registered by {@link DeferredRegister}. */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final ResourceLocation id;
    private final Supplier<? extends T> factory;
    private T value;

    public DeferredHolder(ResourceLocation id, Supplier<? extends T> factory) {
        this.id = id;
        this.factory = factory;
    }

    @Override
    public T get() {
        if (this.value == null) {
            this.value = this.factory.get();
        }
        return this.value;
    }

    public ResourceLocation getId() {
        return this.id;
    }
}
