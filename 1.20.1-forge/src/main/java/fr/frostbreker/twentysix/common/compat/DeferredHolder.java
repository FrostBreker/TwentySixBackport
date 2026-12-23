package fr.frostbreker.twentysix.common.compat;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/** Registered object with the shape of the 1.21.1 holder, so that all versions share the same registration code. */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    protected final RegistryObject<T> object;

    public DeferredHolder(RegistryObject<T> object) {
        this.object = object;
    }

    @Override
    public T get() {
        return object.get();
    }

    public T value() {
        return object.get();
    }

    public ResourceLocation getId() {
        return object.getId();
    }

    public boolean isPresent() {
        return object.isPresent();
    }

    @SuppressWarnings("unchecked")
    public Holder<R> holder() {
        return (Holder<R>) object.getHolder().orElseThrow();
    }
}
