package com.george_vi.electroenergetics.compat.computercraft;

import com.george_vi.electroenergetics.CEEBlockEntityTypes;
import com.george_vi.electroenergetics.compat.computercraft.peripherals.AccumulatorPeripheral;
import com.george_vi.electroenergetics.compat.computercraft.peripherals.ElectricGaugePeripheral;
import com.george_vi.electroenergetics.compat.computercraft.peripherals.EnergyMeterPeripheral;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.compat.computercraft.AbstractComputerBehaviour;
import com.zurrtum.create.compat.computercraft.implementation.ComputerBehaviour;
import com.zurrtum.create.compat.computercraft.implementation.peripherals.SyncedPeripheral;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Function;

/** Интеграция с CC: Tweaked. Вызывать только если мод computercraft загружен. */
public class CEEComputerPeripherals {
    private static <T extends SmartBlockEntity> void registerPeripheral(BlockEntityType<T> type, Function<T, SyncedPeripheral<T>> factory) {
        BlockEntityBehaviour.add(type, ComputerBehaviour::new);
        PeripheralLookup.get().registerForBlockEntity((blockEntity, direction) -> {
            if (blockEntity.getBehaviour(AbstractComputerBehaviour.TYPE) instanceof ComputerBehaviour behaviour) {
                if (behaviour.peripheral == null)
                    behaviour.peripheral = factory.apply(blockEntity);
                return behaviour.peripheral;
            }
            return null;
        }, type);
    }

    public static void register() {
        registerPeripheral(CEEBlockEntityTypes.ENERGY_METER.get(), EnergyMeterPeripheral::new);
        registerPeripheral(CEEBlockEntityTypes.ACCUMULATOR.get(), AccumulatorPeripheral::new);
        registerPeripheral(CEEBlockEntityTypes.VOLTMETER.get(), ElectricGaugePeripheral::new);
        registerPeripheral(CEEBlockEntityTypes.AMMETER.get(), ElectricGaugePeripheral::new);
    }
}
