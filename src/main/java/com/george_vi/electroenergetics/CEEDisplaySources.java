package com.george_vi.electroenergetics;

import com.george_vi.electroenergetics.content.energy_meter.ActivePowerDisplaySource;
import com.george_vi.electroenergetics.content.energy_meter.EnergyMeterDisplaySource;
import com.george_vi.electroenergetics.content.gauge.AmperageDisplaySource;
import com.george_vi.electroenergetics.content.gauge.VoltageDisplaySource;
import com.zurrtum.create.api.behaviour.display.DisplaySource;
import com.zurrtum.create.api.registry.CreateRegistries;
import net.minecraft.core.Registry;

import java.util.List;
import java.util.function.Supplier;

public class CEEDisplaySources {
    public static final EnergyMeterDisplaySource ENERGY_METER = simple("energy_meter", EnergyMeterDisplaySource::new);
    public static final ActivePowerDisplaySource WATTMETER = simple("wattmeter", ActivePowerDisplaySource::new);
    public static final VoltageDisplaySource VOLTAGE = simple("voltage", VoltageDisplaySource::new);
    public static final AmperageDisplaySource AMPERAGE = simple("amperage", AmperageDisplaySource::new);

    private static <T extends DisplaySource> T simple(String name, Supplier<T> supplier) {
        return Registry.register(CreateRegistries.DISPLAY_SOURCE, CreateElectroEnergetics.rl(name), supplier.get());
    }

    /** Привязка источников к BlockEntity (вызывается после регистрации BlockEntity). */
    public static void register() {
        DisplaySource.BY_BLOCK_ENTITY.register(CEEBlockEntityTypes.ENERGY_METER.get(), List.of(ENERGY_METER, WATTMETER));
        DisplaySource.BY_BLOCK_ENTITY.register(CEEBlockEntityTypes.VOLTMETER.get(), List.of(VOLTAGE));
        DisplaySource.BY_BLOCK_ENTITY.register(CEEBlockEntityTypes.AMMETER.get(), List.of(AMPERAGE));
    }
}
