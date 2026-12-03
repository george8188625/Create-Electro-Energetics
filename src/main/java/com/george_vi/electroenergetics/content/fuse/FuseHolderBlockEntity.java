package com.george_vi.electroenergetics.content.fuse;

import net.minecraft.world.Containers;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.content.fuse.fuse_held.FuseHoldable;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class FuseHolderBlockEntity extends SmartBlockEntity {
    Pair<FuseHoldable, CompoundTag> firstFuse;
    Pair<FuseHoldable, CompoundTag> secondFuse;

    public FuseHolderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        if (firstFuse != null) {
            tag.putString("FirstID", firstFuse.getFirst().getID().toString());
            tag.store("FirstData", CompoundTag.CODEC, firstFuse.getSecond());
        }
        if (secondFuse != null) {
            tag.putString("SecondID", secondFuse.getFirst().getID().toString());
            tag.store("SecondData", CompoundTag.CODEC, secondFuse.getSecond());
        }
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);

        Identifier firstID = Identifier.tryParse(tag.getStringOr("FirstID", ""));
        if (firstID != null) {
            FuseHoldable type = FuseHoldable.ALL.get(firstID);
            if (type != null) {
                firstFuse = Pair.of(type, tag.read("FirstData", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            } else
                firstFuse = null;
        } else
            firstFuse = null;

        Identifier secondID = Identifier.tryParse(tag.getStringOr("SecondID", ""));
        if (secondID != null) {
            FuseHoldable type = FuseHoldable.ALL.get(secondID);
            if (type != null) {
                secondFuse = Pair.of(type, tag.read("SecondData", CompoundTag.CODEC).orElseGet(CompoundTag::new));
            } else
                secondFuse = null;
        } else
            secondFuse = null;
    }

    public void updateFuses() {
        sendData();
        if (level instanceof ServerLevel sl) {
            FuseHolderDevice device = DevicesSavedData.load(sl).getDevice(worldPosition, FuseHolderDevice.class);
            if (device == null)
                return;

            if (firstFuse != null) {
                device.firstFuse = firstFuse.getFirst();
                device.firstData = firstFuse.getSecond();
            } else {
                device.firstFuse = null;
                device.firstData = null;
            }

            if (secondFuse != null) {
                device.secondFuse = secondFuse.getFirst();
                device.secondData = secondFuse.getSecond();
            } else {
                device.secondFuse = null;
                device.secondData = null;
            }
        }
    }

    public void updateFusesFromDevice(CompoundTag firstData, CompoundTag secondData) {
        boolean update = false;
        if (firstFuse != null && firstData != null) {
            if (firstData.getBooleanOr("UpdateThisTick", false)) {
                firstData.remove("UpdateThisTick");
                update = true;
            }
            firstFuse = Pair.of(firstFuse.getFirst(), firstData);
        }
        if (secondFuse != null && secondData != null) {
            if (secondData.getBooleanOr("UpdateThisTick", false)) {
                secondData.remove("UpdateThisTick");
                update = true;
            }
            secondFuse = Pair.of(secondFuse.getFirst(), secondData);
        }

        if (update)
            sendData();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null)
            return;
        if (firstFuse != null)
            Containers.dropContents(level, pos, firstFuse.getFirst().getDrops(firstFuse.getSecond()));
        if (secondFuse != null)
            Containers.dropContents(level, pos, secondFuse.getFirst().getDrops(secondFuse.getSecond()));
    }
}
