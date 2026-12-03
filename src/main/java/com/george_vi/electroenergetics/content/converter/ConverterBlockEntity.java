package com.george_vi.electroenergetics.content.converter;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.CEEBlockEntityTypes;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.zurrtum.create.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import team.reborn.energy.api.EnergyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import java.util.List;

public class ConverterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    ConverterDevice converterDevice = null;

    public ConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected ScrollValueBehaviour voltage;
    double power;
    double storedEnergy;

    ConverterEnergyStorage capability = new ConverterEnergyStorage(this);

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        voltage = new ScrollValueBehaviour(Component.translatable("electroenergetics.converter.voltage"),
                this, new ValueBox()) {
            @Override
            public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
                return new ValueSettingsBoard(
                        label, max, 10,
                        ImmutableList.of(Component.translatable("electroenergetics.converter.voltage_symbol")),
                        new ValueSettingsFormatter(valueSettings ->
                                CEELang.formatVoltage(valueSettings.value() * 10).component()));
            }
        };
        voltage.between(0, 432);
        voltage.value = 10;
        voltage.withFormatter(v -> CEELang.formatVoltage(v * 10).string());
        voltage.withCallback(i -> this.updateVoltage());
        behaviours.add(voltage);
    }

    private void updateVoltage() {
        if (!(level instanceof ServerLevel sl))
            return;

        if (converterDevice == null || !converterDevice.isValid()) {
            converterDevice = DevicesSavedData.load(sl).getDevice(getBlockPos(), ConverterDevice.class);
        }

        if (converterDevice != null) {
            converterDevice.voltage = voltage.value * 10;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel sl))
            return;

        if (converterDevice == null || !converterDevice.isValid()) {
            converterDevice = DevicesSavedData.load(sl).getDevice(getBlockPos(), ConverterDevice.class);
        }
    }

    /** Регистрация поиска EnergyStorage (Team Reborn Energy): доступен только с задней стороны блока. */
    public static void registerCapabilities() {
        EnergyStorage.SIDED.registerForBlockEntity(
                (be, context) ->
                        context == null || be.getBlockState().getValue(ConverterBlock.FACING).getOpposite() == context ? be.capability : null,
                CEEBlockEntityTypes.CONVERTER.get());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (Math.abs(power) <= 1)
            return false;
        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.energy_consumption")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .add(power < 0 ? CEELang.formatPower(Math.abs(power)) :
                        CEELang.formatFEPerTick(Math.abs(power / CEEConfigs.server().wattFeTConversionRate.get())))
                .style(ChatFormatting.AQUA)
                .space()
                .add(Component.translatable("electroenergetics.gui.goggles.at_current_load")
                        .withStyle(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);

        Lang.builder(CreateElectroEnergetics.ID)
                .translate("gui.goggles.energy_generation")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID)
                .add(power > 0 ? CEELang.formatPower(Math.abs(power)) :
                        CEELang.formatFEPerTick(Math.abs(power / CEEConfigs.server().wattFeTConversionRate.get())))
                .style(ChatFormatting.AQUA)
                .space()
                .add(Component.translatable("electroenergetics.gui.goggles.at_current_load")
                        .withStyle(ChatFormatting.DARK_GRAY))
                .forGoggles(tooltip, 1);
        return true;
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putDouble("Power", power);
        tag.putDouble("StoredEnergy", storedEnergy);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        power = tag.getDoubleOr("Power", 0.0);
        storedEnergy = tag.getDoubleOr("StoredEnergy", 0.0);
    }

    static class ValueBox extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 5);
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            return super.getLocalOffset(level, pos, state);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction.getAxis() == state.getValue(ConverterBlock.FACING).getAxis() &&
                    state.getValue(ConverterBlock.SOURCE);
        }
    }

    /**
     * Витринный накопитель: реальная передача энергии делает ConverterDevice (сам тянет/толкает энергию соседу),
     * поэтому insert/extract возвращают 0, а getAmount нужен соседним модам и очкам для отображения заряда.
     */
    public static class ConverterEnergyStorage implements EnergyStorage {

        final ConverterBlockEntity be;

        public ConverterEnergyStorage(ConverterBlockEntity be) {
            this.be = be;
        }

        private static double rate() {
            return CEEConfigs.server().wattFeTConversionRate.get();
        }

        @Override
        public long getAmount() {
            if (be.converterDevice != null)
                return Mth.floor(be.converterDevice.storedEnergy / rate());
            return be.level != null && be.level.isClientSide() ? Mth.floor(be.storedEnergy / rate()) : 0;
        }

        @Override
        public long getCapacity() {
            return Mth.floor(CEEConfigs.server().converterMaxPowerKw.get() * 1000 / rate());
        }

        @Override
        public long insert(long maxAmount, TransactionContext transaction) {
            return 0;
        }

        @Override
        public long extract(long maxAmount, TransactionContext transaction) {
            return 0;
        }
    }
}
