package com.george_vi.electroenergetics.foundation.scroll_value;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.world.entity.player.Player;

/** Серверная часть (VoltageScrollValueBehaviour): значение, диапазон и перевод в ValueSettings. Клиентская часть: client.scroll_value. */
public class ServerVoltageScrollValueBehaviour extends ServerScrollValueBehaviour {
    public ServerVoltageScrollValueBehaviour(SmartBlockEntity be) {
        super(be);
        this.between(0, 1_000_000_000);
        this.value = 300_000;
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = Math.max(1, valueSetting.value());
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue((int) (indexToVoltage(value, valueSetting.row()) * 1000d));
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

    public double getVoltage() {
        return value / 1000d;
    }

    public static double indexToVoltage(int i, int row) {
        if (row == 0) {

            if (i < 100)
                return i;
            else
                return (i - 90) * 10;
        }

        if (i < 100)
            return i == 0 ? 1000 : i * 1000;
        else
            return (i - 90) * 10000;
    }
}
