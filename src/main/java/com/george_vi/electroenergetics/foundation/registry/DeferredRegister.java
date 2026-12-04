package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * Замена NeoForge DeferredRegister: значение создаётся и регистрируется сразу при вызове
 * {@link #register(String, Supplier)} (вызывается из инициализации мода, пока реестры не заморожены).
 */
public class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String namespace;

    private DeferredRegister(Registry<T> registry, String namespace) {
        this.registry = registry;
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry, namespace);
    }

    @SuppressWarnings("unchecked")
    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(key.identifier());
        if (registry == null)
            throw new IllegalStateException("Registry not found: " + key.identifier());
        return new DeferredRegister<>(registry, namespace);
    }

    public static <T> DeferredRegister<T> createDataComponents(ResourceKey<? extends Registry<T>> key, String namespace) {
        return create(key, namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        ResourceKey<T> key = ResourceKey.create(registry.key(), id);
        I value = factory.get();
        Holder.Reference<T> holder = Registry.registerForHolder(registry, key, value);
        return new DeferredHolder<>(id, value, holder);
    }

    /** Совместимость со старым кодом (раньше подписывало регистр на шину событий): регистрация уже выполнена. */
    public void register() {
    }

    public Registry<T> registry() {
        return registry;
    }
}
