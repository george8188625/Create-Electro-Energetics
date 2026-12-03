package com.george_vi.electroenergetics.foundation.scroll_value;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.google.common.collect.ImmutableList;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class CapacitanceScrollValueBehaviour extends ScrollValueBehaviour {
    public CapacitanceScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
        this.between(0, 1_000_000_000);
        this.value = 300_000;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, 190, 10, ImmutableList.of(
                CEELang.translate("capacitor.nano_capacitance_symbol").component(),
                CEELang.translate("capacitor.micro_capacitance_symbol").component(),
                CEELang.translate("capacitor.milli_capacitance_symbol").component()),
                new ValueSettingsFormatter(valueSettings -> CEELang.formatCapacitance(indexToCapacitance(valueSettings.value(), valueSettings.row())).component()));
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = Math.max(1, valueSetting.value());
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue((int) (indexToCapacitance(value, valueSetting.row()) * 1e+9d));
    }

    @Override
    public ValueSettings getValueSettings() {

        if (value <= 1_000_000) {
            if (value <= 100_000)
                return new ValueSettings(0, value / 1_000);
            else
                return new ValueSettings(0, (value / 10_000) + 90);
        }

        if (value <= 100_000_000)
            return new ValueSettings(1, value / 1_000_000);
        else
            return new ValueSettings(1, (value / 10_000_000) + 90);

    }

    @Override
    public String formatValue() {
        return CEELang.formatCapacitance(value / 1e+9d).string();
    }

    public double getCapacitance() {
        return value / 1e+9d;
    }

    private static double indexToCapacitance(int i, int row) {
        if (row == 0) {

            if (i < 100)
                return i * 1e-9d;
            else
                return (i - 90) * 1e-8d;
        }

        if (row == 1) {

            if (i < 100)
                return i == 0 ? 1e-6d : i * 1e-6d;
            else
                return (i - 90) * 1e-5d;
        }

        if (i < 100)
            return i == 0 ? 1e-3d : i * 1e-3d;
        else
            return (i - 90) * 1e-2d;
    }
}
