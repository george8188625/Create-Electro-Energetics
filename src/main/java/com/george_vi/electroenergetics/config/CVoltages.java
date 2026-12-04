package com.george_vi.electroenergetics.config;

import com.zurrtum.create.catnip.config.DoubleRawValue;

import com.zurrtum.create.catnip.config.Builder;

import com.zurrtum.create.catnip.config.ConfigBase;

public class CVoltages extends ConfigBase {
    public final ConfigInt motorMinVoltage = i(80, 0, "motorMinVoltage", "[in Volts]");
    public final ConfigInt trainMinVoltage = i(1900, 0, "trainMinVoltage", "[in Volts]");
    public final ConfigInt trainMaxVoltage = i(5000, 0, "trainMaxVoltage", "[in Volts]");
    public final ConfigDouble wireMaxVoltage = d(1500, 0, "wireMaxVoltage", "[in Volts]");
    public final ConfigDouble heavilyInsulatedWireMaxVoltage = d(20_000, 0, "heavilyInsulatedWireMaxVoltage", "[in Volts]");
    public final ConfigDouble highVoltageCapacitorVoltage = d(25_000, 0, "highVoltageCapacitorVoltage", "[in Volts]");
    public final ConfigDouble capacitorVoltage = d(500, 0, "capacitorVoltage", "[in Volts]");
    public final ConfigDouble inductorVoltage = d(500, 0, "inductorVoltage", "[in Volts]");
    public final ConfigDouble maxVoltmeterVoltage = d(10_000, 0, "maxVoltmeterVoltage", "[in Volts]");
    public final ConfigDouble maxAmmeterCurrent = d(200, 0, "maxAmmeterCurrent", "[in Amps]");
    public final ConfigDouble maxAccumulatorCharge = d(360000, 0, "maxAccumulatorCharge", "[in Coulombs]");

    @Override
    public String getName() {
        return "Voltages";
    }

    private ConfigDouble d(double current, double min, String name, String... comments) {
        return new ConfigDouble(name, current, min,  Double.MAX_VALUE, comments);
    }

    public class ConfigDouble extends CValue<Double> {
        private final double current;
        private final double min;
        private final double max;
        private DoubleRawValue raw;

        public ConfigDouble(String name, double current, double min, double max, String... comment) {
            super(name, builder -> null, comment);
            this.current = current;
            this.min = min;
            this.max = max;
        }

        @Override
        public void register(Builder builder) {
            raw = builder.define(name, current);
        }

        @Override
        public Double get() {
            if (raw == null)
                throw new AssertionError("Config " + name + " was accessed, but not registered before!");
            return Math.max(min, Math.min(max, raw.get()));
        }

        @Override
        public void set(Double value) {
            raw.set(value);
        }
    }
}
