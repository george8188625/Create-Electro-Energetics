package com.george_vi.electroenergetics.client.scroll_value;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.scroll_value.ServerVoltageScrollValueBehaviour;
import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/** Клиентская часть (VoltageScrollValueBehaviour): доска настройки и формат значения. Серверная часть: ServerVoltageScrollValueBehaviour. */
public class VoltageScrollValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    public VoltageScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, 190, 10, ImmutableList.of(CEELang.translate("creative_battery.voltage_symbol").component(),
                CEELang.translate("creative_battery.kilo_voltage_symbol").component()),
                new ValueSettingsFormatter(valueSettings -> CEELang.formatVoltage(ServerVoltageScrollValueBehaviour.indexToVoltage(valueSettings.value(), valueSettings.row())).component()));
    }

    @Override
    public String formatValue() {
        return CEELang.formatVoltage(behaviour.getValue() / 1000d).string();
    }
}
