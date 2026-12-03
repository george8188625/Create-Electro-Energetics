package com.george_vi.electroenergetics.client.scroll_value;

import com.george_vi.electroenergetics.foundation.scroll_value.ServerKineticUnlockableScrollValueBehaviour;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;

import com.zurrtum.create.client.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.scroll_value.ServerKineticUnlockableScrollValueBehaviour;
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

/** Клиентская часть (KineticUnlockableScrollValueBehaviour): доска настройки и формат значения. Серверная часть: ServerKineticUnlockableScrollValueBehaviour. */
public class KineticUnlockableScrollValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    public KineticUnlockableScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
        withFormatter(v -> server().isUnlocked() ?
                CEELang.translateDirect("electric_motor.x_rpm", server().getUnlockedStressRPMMultiplier(v)).getString() :
                String.valueOf(Math.abs(v)));
    }

    private ServerKineticUnlockableScrollValueBehaviour server() {
        return (ServerKineticUnlockableScrollValueBehaviour) behaviour;
    }

    public MutableComponent formatSettings(ValueSettings settings) {
        if (settings.row() == 2)
            return CEELang.translateDirect("electric_motor.x_rpm", server().getUnlockedStressRPMMultiplier(settings.value()));
        return CreateLang.number(Math.max(1, Math.abs(settings.value())))
                .add(CreateLang.text(settings.row() == 0 ? "⟳" : "⟲")
                        .style(ChatFormatting.BOLD))
                .component();
    }


    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        ImmutableList<Component> rows = ImmutableList.of(
                Component.literal("⟳")
                        .withStyle(ChatFormatting.BOLD),
                Component.literal("⟲")
                        .withStyle(ChatFormatting.BOLD),
                Component.literal("🔓")
                        .withStyle(ChatFormatting.BOLD));
        ValueSettingsFormatter formatter = new ValueSettingsFormatter(this::formatSettings);
        return new ValueSettingsBoard(label, 256, 32, rows, formatter);
    }
}
