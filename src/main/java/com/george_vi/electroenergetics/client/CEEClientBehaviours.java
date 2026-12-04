package com.george_vi.electroenergetics.client;

import com.george_vi.electroenergetics.CEEBlockEntityTypes;
import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.client.scroll_value.CapacitanceScrollValueBehaviour;
import com.george_vi.electroenergetics.client.scroll_value.InductanceScrollValueBehaviour;
import com.george_vi.electroenergetics.client.scroll_value.KineticUnlockableScrollValueBehaviour;
import com.george_vi.electroenergetics.client.scroll_value.ResistanceScrollValueBehaviour;
import com.george_vi.electroenergetics.client.scroll_value.ScalingScrollValueBehaviour;
import com.george_vi.electroenergetics.client.scroll_value.VoltageScrollValueBehaviour;
import com.george_vi.electroenergetics.content.creative_battery.CreativeBatteryBlockEntity;
import com.george_vi.electroenergetics.content.electric_motor.ElectricMotorBlockEntity;
import com.george_vi.electroenergetics.content.electronic_components.capacitor.CapacitorBlockEntity;
import com.george_vi.electroenergetics.content.electronic_components.inductor.InductorBlockEntity;
import com.george_vi.electroenergetics.content.electronic_components.resistor.ResistorBlockEntity;
import com.george_vi.electroenergetics.content.energy_meter.EnergyMeterBlockEntity;
import com.george_vi.electroenergetics.content.gauge.ElectricGaugeBlockEntity;
import com.george_vi.electroenergetics.content.potentiometer.PotentiometerBlockEntity;
import com.george_vi.electroenergetics.content.potentiometer.RedstonePotentiometerBlockEntity;
import com.george_vi.electroenergetics.content.transmission_distribution.current_transformer.CurrentTransformerBlockEntity;
import com.george_vi.electroenergetics.content.transmission_distribution.hv_capacitor.HVCapacitorBlockEntity;
import com.george_vi.electroenergetics.content.transmission_distribution.voltage_regulator.VoltageRegulatorBlockEntity;
import com.george_vi.electroenergetics.client.scroll_value.IntScrollValueBehaviour;
import com.george_vi.electroenergetics.content.converter.ConverterBlockEntity;
import com.george_vi.electroenergetics.content.transmission_distribution.transformer.TransformerBlockEntity;
import com.george_vi.electroenergetics.content.transmission_distribution.transformer.TransformerCoreBlockEntity;
import com.george_vi.electroenergetics.content.variac.RedstoneVariacBlockEntity;
import com.george_vi.electroenergetics.content.variac.VariacBlockEntity;
import net.minecraft.network.chat.Component;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Function;

/**
 * Клиентские поведения BlockEntity (доски настройки, подписи). В Create Fly серверная и клиентская части
 * поведений разделены: серверные создаются в BlockEntity.addBehaviours, клиентские регистрируются здесь.
 */
public class CEEClientBehaviours {

    @SuppressWarnings("unchecked")
    private static <T extends SmartBlockEntity> void add(BlockEntityType<T> type, Function<T, BlockEntityBehaviour<?>> factory) {
        BlockEntityBehaviour.CLIENT_REGISTRY.add(type, (Function<SmartBlockEntity, BlockEntityBehaviour<?>>) factory);
    }

    public static void register() {
        add(CEEBlockEntityTypes.CREATIVE_BATTERY.get(), be -> new VoltageScrollValueBehaviour(CEELang.translateDirect("creative_battery.voltage"), be, new CreativeBatteryBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.ELECTRIC_MOTOR.get(), be -> new KineticUnlockableScrollValueBehaviour(CreateLang.translateDirect("kinetics.creative_motor.rotation_speed"), be, new ElectricMotorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.CAPACITOR.get(), be -> new CapacitanceScrollValueBehaviour(CEELang.translate("capacitor.capacitance").component(), be, new CapacitorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.INDUCTOR.get(), be -> new InductanceScrollValueBehaviour(CEELang.translate("inductor.inductance").component(), be, new InductorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.RESISTOR.get(), be -> new ResistanceScrollValueBehaviour(CEELang.translate("resistor.resistance").component(), be, new ResistorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.ENERGY_METER.get(), be -> new ScalingScrollValueBehaviour(CEELang.translateDirect("gauge.scaling"), be, new EnergyMeterBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.VOLTMETER.get(), be -> new ScalingScrollValueBehaviour(CEELang.translateDirect("gauge.scaling"), be, new ElectricGaugeBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.AMMETER.get(), be -> new ScalingScrollValueBehaviour(CEELang.translateDirect("gauge.scaling"), be, new ElectricGaugeBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.POTENTIOMETER.get(), be -> new ResistanceScrollValueBehaviour(CEELang.translate("resistor.resistance").component(), be, new PotentiometerBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.REDSTONE_POTENTIOMETER.get(), be -> new ResistanceScrollValueBehaviour(CEELang.translate("resistor.resistance").component(), be, new RedstonePotentiometerBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.CURRENT_TRANSFORMER.get(), be -> new ScalingScrollValueBehaviour(CEELang.translateDirect("gauge.scaling"), be, new CurrentTransformerBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.HV_CAPACITOR.get(), be -> new CapacitanceScrollValueBehaviour(CEELang.translate("capacitor.capacitance").component(), be, new HVCapacitorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.VOLTAGE_REGULATOR.get(), be -> new VoltageScrollValueBehaviour(CEELang.translate("voltage_regulator.voltage").component(), be, new VoltageRegulatorBlockEntity.ValueBox()));
        add(CEEBlockEntityTypes.RESISTIVE_HEATER.get(), be -> new IntScrollValueBehaviour(CEELang.translate("resistive_heater.setting").component(), be,
                new com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity.ValueBox(), () -> 1,
                CEELang.translate("resistive_heater.setting_symbol").component(),
                vs -> Component.literal(com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity.modeName(vs.value())),
                com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterBlockEntity::modeName));
        add(CEEBlockEntityTypes.TRANSFORMER.get(), be -> new IntScrollValueBehaviour(CEELang.translate("transformer.ratio").component(), be,
                new TransformerBlockEntity.ValueBox(), () -> TransformerBlockEntity.ratios.length / 11,
                CEELang.translate("transformer.ratio_symbol").component(),
                vs -> Component.literal(TransformerBlockEntity.indexToRatioString(vs.value())), TransformerBlockEntity::indexToRatioString));
        add(CEEBlockEntityTypes.TRANSFORMER_CORE.get(), be -> new IntScrollValueBehaviour(CEELang.translate("transformer.turns").component(), be,
                new TransformerCoreBlockEntity.ValueBox(), () -> 10, CEELang.translate("transformer.turns_symbol").component(),
                vs -> Component.literal(Integer.toString(vs.value())), i -> Integer.toString(i)));
        add(CEEBlockEntityTypes.VARIAC.get(), be -> new IntScrollValueBehaviour(CEELang.translate("variac.ratio").component(), be,
                new VariacBlockEntity.ValueBox(), () -> VariacBlockEntity.ratios.length / 11,
                CEELang.translate("transformer.ratio_symbol").component(),
                vs -> Component.literal(VariacBlockEntity.indexToRatio(vs.value()) + CEELang.string("variac.ratio_scaling_symbol")),
                i -> VariacBlockEntity.indexToRatio(i) + CEELang.string("variac.ratio_scaling_symbol")));
        add(CEEBlockEntityTypes.REDSTONE_VARIAC.get(), be -> new IntScrollValueBehaviour(CEELang.translate("variac.ratio").component(), be,
                new RedstoneVariacBlockEntity.ValueBox(), () -> RedstoneVariacBlockEntity.ratios.length / 11,
                CEELang.translate("transformer.ratio_symbol").component(),
                vs -> Component.literal(RedstoneVariacBlockEntity.indexToRatio(vs.value()) + CEELang.string("variac.ratio_scaling_symbol")),
                i -> RedstoneVariacBlockEntity.indexToRatio(i) + CEELang.string("variac.ratio_scaling_symbol")));
        add(CEEBlockEntityTypes.CONVERTER.get(), be -> new IntScrollValueBehaviour(Component.translatable("electroenergetics.converter.voltage"), be,
                new ConverterBlockEntity.ValueBox(), () -> 10, Component.translatable("electroenergetics.converter.voltage_symbol"),
                vs -> CEELang.formatVoltage(vs.value() * 10).component(), v -> CEELang.formatVoltage(v * 10).string()));
    }
}
