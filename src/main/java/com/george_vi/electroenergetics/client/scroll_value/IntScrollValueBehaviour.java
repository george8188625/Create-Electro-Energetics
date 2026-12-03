package com.george_vi.electroenergetics.client.scroll_value;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Function;
import java.util.function.IntSupplier;

/** Универсальная клиентская часть для целочисленных настроек (индекс -> значение) с одной строкой доски. */
public class IntScrollValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    private final IntSupplier stepsPerRow;
    private final Component rowLabel;
    private final Function<ValueSettings, MutableComponent> settingsFormat;

    public IntScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot, IntSupplier stepsPerRow, Component rowLabel,
                                   Function<ValueSettings, MutableComponent> settingsFormat, Function<Integer, String> valueFormat) {
        super(label, be, slot);
        this.stepsPerRow = stepsPerRow;
        this.rowLabel = rowLabel;
        this.settingsFormat = settingsFormat;
        withFormatter(valueFormat);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, behaviour.getMax(), stepsPerRow.getAsInt(), ImmutableList.of(rowLabel), new ValueSettingsFormatter(settingsFormat));
    }
}
