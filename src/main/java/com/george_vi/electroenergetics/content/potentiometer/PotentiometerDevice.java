package com.george_vi.electroenergetics.content.potentiometer;

import com.george_vi.electroenergetics.CEEFluids;
import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.foundation.device.ElectricalDevice;
import com.george_vi.electroenergetics.foundation.device.SimpleElectricalDevice;
import com.george_vi.electroenergetics.simulation.BridgeCollector;
import com.george_vi.electroenergetics.simulation.SimulationResults;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class PotentiometerDevice extends SimpleElectricalDevice {
    public double resistance;
    public float progress;
    public boolean oilLogged;
    public float temp;

    public PotentiometerDevice(Level level, BlockPos pos, DevicesSavedData deviceSD, SimulatedDeviceType<?> type) {
        super(level, pos, deviceSD, type);
    }

    @Override
    public void preTick(BridgeCollector bridges) {
        double resistance = Math.max(this.resistance, 0.001);

        bridges.builder(pos)
                .resistor(0, 1, Math.max(0.001, progress * resistance))
                .resistor(1, 2, Math.max(0.001, (1 - progress) * resistance));
    }

    @Override
    public void postTick(SimulationResults results) {
        float loss = (float) results.getHeatLoss(pos, 0, 1);
        loss += (float) results.getHeatLoss(pos, 1, 2);

        float powerMultiplier = (CEEConfigs.server().powerValues.potentiometerMaxPower.getF() / 1300);

        temp = ElectricalDevice.updateTemp(temp, Math.min(loss / powerMultiplier, 10_000));
        if (oilLogged)
            ElectricalDevice.handleTemp(level, pos, deviceSD, temp, 60_000, 80_000);
        else
            ElectricalDevice.handleTemp(level, pos, deviceSD, temp, 30_000, 40_000);
    }

    @Override
    public void update() {
        super.update();

        oilLogged = level.getFluidState(pos).is(CEEFluids.TRANSFORMER_OIL.get().getSource());
    }

    @Override
    public void read(CompoundTag tag) {
        this.resistance = tag.getDoubleOr("Resistance", 0.0);
        this.temp = tag.getFloatOr("Temp", 0f);
        this.progress = tag.getFloatOr("Progress", 0f);
        this.oilLogged = tag.getBooleanOr("OilLogged", false);
    }

    @Override
    public void write(CompoundTag tag) {
        tag.putDouble("Resistance", resistance);
        tag.putFloat("Temp", temp);
        tag.putFloat("Progress", progress);
        if (oilLogged)
            tag.putBoolean("OilLogged", true);
    }
}
