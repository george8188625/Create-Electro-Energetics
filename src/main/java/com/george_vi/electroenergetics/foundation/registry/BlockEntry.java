package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntry<T extends Block> extends Entry<T> implements ItemLike {
    public BlockEntry(Identifier id, T value) {
        super(id, value);
    }

    public boolean has(BlockState state) {
        return state.is(value);
    }

    public boolean isIn(ItemStack stack) {
        return stack.is(value.asItem());
    }

    public BlockState getDefaultState() {
        return value.defaultBlockState();
    }

    public ItemStack asStack() {
        return new ItemStack(value);
    }

    public ItemStack asStack(int count) {
        return new ItemStack(value, count);
    }

    @Override
    public Item asItem() {
        return value.asItem();
    }
}
