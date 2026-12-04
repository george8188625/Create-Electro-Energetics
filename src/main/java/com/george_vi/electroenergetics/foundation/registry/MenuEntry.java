package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuEntry<T extends AbstractContainerMenu> extends Entry<MenuType<T>> {
    public MenuEntry(Identifier id, MenuType<T> value) {
        super(id, value);
    }
}
