package com.george_vi.electroenergetics.config;

import com.zurrtum.create.catnip.config.DoubleRawValue;

import com.zurrtum.create.catnip.config.Builder;

import com.zurrtum.create.catnip.config.ConfigBase;

public class CRatings extends ConfigBase {
    public final ConfigFloat variacMaxPower = f(20_000, 1, "variacMaxPower", "[in Watts]");
    public final ConfigFloat potentiometerMaxPower = f(1_300, 1, "potentiometerMaxPower", "[in Watts]");
    public final ConfigFloat resistorMaxPower = f(1_300, 1, "resistorMaxPower", "[in Watts]");
    public final ConfigFloat transformerMaxPower = f(25_000, 1, "transformerMaxPower", "[in Watts]");
    public final ConfigFloat miniatureTransformerMaxPower = f(2_500, 1, "miniatureTransformerMaxPower", "[in Watts]");
    public final ConfigFloat electricFanMaxPower = f(750, 1, "electricFanMaxPower", "[in Watts]");

    @Override
    public String getName() {
        return "Ratings";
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
