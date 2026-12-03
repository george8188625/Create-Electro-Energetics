package com.george_vi.electroenergetics.content.transmission_distribution.voltage_regulator;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.CEEBlocks;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.george_vi.electroenergetics.content.ElectricHumSoundInstance;
import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.scroll_value.VoltageScrollValueBehaviour;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.zurrtum.create.client.catnip.lang.LangNumberFormat;
import com.zurrtum.create.catnip.math.VecHelper;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

public class VoltageRegulatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    public VoltageRegulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    protected VoltageScrollValueBehaviour voltage;
    protected double power;
    protected double lastSentPower = -1;
    protected double inputVoltage;
    protected double outputVoltage;

    @Environment(EnvType.CLIENT)
    protected ElectricHumSoundInstance soundInstance;

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {

        if (!getBlockState().getValue(VoltageRegulatorBlock.BOTTOM)) {
            for (int i = 1;; i++) {
                BlockPos pos = worldPosition.below(i);
                if (!CEEBlocks.VOLTAGE_REGULATOR.has(level.getBlockState(pos))) {
                    BlockPos bottomPos = worldPosition.below(i - 1);
                    if (level.getBlockEntity(bottomPos) instanceof VoltageRegulatorBlockEntity be)
                        return be.addToGoggleTooltip(tooltip, isPlayerSneaking);
                    return false;
                }
            }
        }

        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.electric_stats")
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.input_voltage")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .text(LangNumberFormat.format(Math.round(Math.abs(inputVoltage))))
                .translate("generic.volts")
                .style(ChatFormatting.AQUA)
                .forGoggles(tooltip, 1);

        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.output_voltage")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .text(LangNumberFormat.format(Math.round(Math.abs(outputVoltage))))
                .translate("generic.volts")
                .style(ChatFormatting.AQUA)
                .forGoggles(tooltip, 1);

        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.power")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .text(LangNumberFormat.format(Math.round(power)))
                .translate("generic.watts")
                .style(ChatFormatting.AQUA)
                .forGoggles(tooltip, 1);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide())
            if (Math.abs(lastSentPower - power) > 100) {
                lastSentPower = power;
                sendData();
            }

        if (!level.isClientSide())
            return;

        CatnipServices.PLATFORM.executeOnClientOnly(() -> this::tickAudio);
    }

    @Override
    public void lazyTick() {
        if (level.isClientSide())
            return;
        lastSentPower = power;
        sendData();
    }

    @Environment(EnvType.CLIENT)
    protected void tickAudio() {
        if (power > 100) {
            if (soundInstance == null || soundInstance.isStopped())
                Minecraft.getInstance()
                        .getSoundManager()
                        .play(soundInstance = new ElectricHumSoundInstance(worldPosition));
            else if (soundInstance != null) {
                soundInstance.setVolume((float) Mth.clamp(power / 800000, 0.02, 0.25));
                soundInstance.keepAlive();
            }
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

        voltage = new VoltageScrollValueBehaviour(CEELang.translate("voltage_regulator.voltage").component(), this, new ValueBox());

        voltage.withCallback(i -> this.updateVoltage());
        behaviours.add(voltage);
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        if (clientPacket) {
            tag.putDouble("P", power);
            tag.putDouble("I", inputVoltage);
            tag.putDouble("O", outputVoltage);
        }
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        if (clientPacket) {
            power = tag.getDoubleOr("P", 0.0);
            inputVoltage = tag.getDoubleOr("I", 0.0);
            outputVoltage = tag.getDoubleOr("O", 0.0);
        }
    }

    private void updateVoltage() {
        if (!(level instanceof ServerLevel sl))
            return;
        VoltageRegulatorDevice device = DevicesSavedData.load(sl).getDevice(worldPosition, VoltageRegulatorDevice.class);

        if (device != null) {
            device.targetVoltage = voltage.getVoltage();
        }

        if (!getBlockState().getValue(VoltageRegulatorBlock.BOTTOM))
            if (level.getBlockEntity(worldPosition.below()) instanceof VoltageRegulatorBlockEntity be)
                be.voltage.setValue(voltage.value);
    }

    static class ValueBox extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 10, 13);
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return super.getLocalOffset(level, pos, state);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getValue(VoltageRegulatorBlock.TOP) &&  direction.getAxis().isHorizontal() && direction.getAxis() == state.getValue(VoltageRegulatorBlock.FACING).getAxis();
        }
    }
}
