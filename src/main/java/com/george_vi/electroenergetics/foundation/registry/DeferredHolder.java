package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/** Значение, уже зарегистрированное в реестре. Держит и ваниль-Holder, если он нужен API Minecraft. */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final Identifier id;
    private final T value;
    private final Holder.Reference<R> holder;

    DeferredHolder(Identifier id, T value, Holder.Reference<R> holder) {
        this.id = id;
        this.value = value;
        this.holder = holder;
    }

    @Override
    public T get() {
        return value;
    }

    public T value() {
        return value;
    }

    public Identifier getId() {
        return id;
    }

    public ResourceKey<R> getKey() {
        return holder.key();
    }

    /** Настоящий Holder для API, которым нужен именно он (например, MobEffect). */
    public Holder.Reference<R> holder() {
        return holder;
    }
}
