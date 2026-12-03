package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/** Запись реестра: значение создаётся и регистрируется сразу при вызове {@code register()} билдера. */
public class Entry<T> implements Supplier<T> {
    protected final Identifier id;
    protected final T value;

    public Entry(Identifier id, T value) {
        this.id = id;
        this.value = value;
    }

    @Override
    public T get() {
        return value;
    }

    public Identifier getId() {
        return id;
    }

    /** Для совместимости со старым кодом, где запись была Holder-ом. */
    public T value() {
        return value;
    }
}
