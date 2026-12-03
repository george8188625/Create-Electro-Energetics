package com.george_vi.electroenergetics.mixins;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mutable;

@Mixin(BlockEntity.class)
public interface BlockEntityTypeAccessor {
    @Mutable
    @Accessor("type")
    void electroEnergetics$setType(BlockEntityType<?> type);
}
