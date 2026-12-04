package com.george_vi.electroenergetics.foundation.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockEntityEntry<T extends BlockEntity> extends Entry<BlockEntityType<T>> {
    public BlockEntityEntry(Identifier id, BlockEntityType<T> value) {
        super(id, value);
    }

    public boolean is(BlockEntity be) {
        return be != null && be.getType() == value;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public T get(BlockGetter level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.getType() == value ? (T) be : null;
    }

    public boolean isIn(BlockState state) {
        return value.isValid(state);
    }
}
