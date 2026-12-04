package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ItemEntry<T extends Item> extends Entry<T> implements ItemLike {
    public ItemEntry(Identifier id, T value) {
        super(id, value);
    }

    public boolean isIn(ItemStack stack) {
        return stack.is(value);
    }

    public ItemStack asStack() {
        return new ItemStack(value);
    }

    public ItemStack asStack(int count) {
        return new ItemStack(value, count);
    }

    @Override
    public Item asItem() {
        return value;
    }
}
