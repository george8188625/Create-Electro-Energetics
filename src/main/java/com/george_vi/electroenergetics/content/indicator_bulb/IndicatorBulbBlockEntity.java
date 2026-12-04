package com.george_vi.electroenergetics.content.indicator_bulb;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class IndicatorBulbBlockEntity extends SmartBlockEntity {
    DyeColor firstColor = DyeColor.WHITE;
    DyeColor secondColor = DyeColor.WHITE;
    float firstLight = 0f;
    float secondLight = 0f;

    LerpedFloat firstSmoothLight = LerpedFloat.linear();
    LerpedFloat secondSmoothLight = LerpedFloat.linear();

    public IndicatorBulbBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        firstSmoothLight.tickChaser();
        secondSmoothLight.tickChaser();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        firstColor = DyeColor.byName(tag.getStringOr("FirstColor", ""), DyeColor.WHITE);
        secondColor = DyeColor.byName(tag.getStringOr("SecondColor", ""), DyeColor.WHITE);
        firstLight = tag.getFloatOr("FirstLight", 0f);
        secondLight = tag.getFloatOr("SecondLight", 0f);
        if (clientPacket) {
            firstSmoothLight.chase(firstLight, 0.75, LerpedFloat.Chaser.EXP);
            secondSmoothLight.chase(secondLight, 0.75, LerpedFloat.Chaser.EXP);
        }
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putString("FirstColor", firstColor.getSerializedName());
        tag.putString("SecondColor", secondColor.getSerializedName());
        tag.putFloat("FirstLight", firstLight);
        tag.putFloat("SecondLight", secondLight);
    }
}
