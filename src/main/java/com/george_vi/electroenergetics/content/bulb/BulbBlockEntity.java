package com.george_vi.electroenergetics.content.bulb;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class BulbBlockEntity extends SmartBlockEntity {
    float light = 0;
    LerpedFloat smoothLight = LerpedFloat.linear();
    public BulbBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    @Override
    public void tick() {
        if (level.isClientSide())
            smoothLight.tickChaser();
    }

    public void setLight(float light) {
        this.light = light;
        smoothLight.chase(light, 0.5f, LerpedFloat.Chaser.LINEAR);
        if (!level.isClientSide())
            sendData();
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putFloat("Light", light);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        light = tag.getFloatOr("Light", 0f);
        if (clientPacket)
            smoothLight.chase(light, 0.5f, LerpedFloat.Chaser.EXP);
    }
}
