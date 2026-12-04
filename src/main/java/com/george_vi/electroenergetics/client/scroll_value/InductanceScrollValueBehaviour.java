package com.george_vi.electroenergetics.client.scroll_value;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.scroll_value.ServerInductanceScrollValueBehaviour;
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

/** Клиентская часть (InductanceScrollValueBehaviour): доска настройки и формат значения. Серверная часть: ServerInductanceScrollValueBehaviour. */
public class InductanceScrollValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    public InductanceScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, 190, 10, ImmutableList.of(
                CEELang.translate("inductor.nano_inductance_symbol").component(),
                CEELang.translate("inductor.micro_inductance_symbol").component(),
                CEELang.translate("inductor.milli_inductance_symbol").component()),
                new ValueSettingsFormatter(valueSettings -> CEELang.formatInductance(ServerInductanceScrollValueBehaviour.indexToInductance(valueSettings.value(), valueSettings.row())).component()));
    }

    @Override
    public String formatValue() {
        return CEELang.formatInductance(behaviour.getValue() / 1e+9d).string();
    }
}
