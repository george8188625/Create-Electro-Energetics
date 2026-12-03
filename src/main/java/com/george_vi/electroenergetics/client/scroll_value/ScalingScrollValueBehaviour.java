package com.george_vi.electroenergetics.client.scroll_value;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.world.level.storage.ValueInput;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import java.util.UUID;
import java.util.function.Predicate;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.scroll_value.ServerScalingScrollValueBehaviour;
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

/** Клиентская часть (ScalingScrollValueBehaviour): доска настройки и формат значения. Серверная часть: ServerScalingScrollValueBehaviour. */
public class ScalingScrollValueBehaviour extends ScrollValueBehaviour<SmartBlockEntity, ServerScrollValueBehaviour> {
    public ScalingScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot) {
        super(label, be, slot);
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        return new ValueSettingsBoard(label, 6, 1, ImmutableList.of(CEELang.translate("gauge.scaling_symbol").component()),
                new ValueSettingsFormatter(valueSettings ->
                        CEELang.translateDirect(valueSettings.value() > 2 ? "gauge.scaling_forward" : "gauge.scaling_backward").append(String.valueOf(ServerScalingScrollValueBehaviour.displayScales[Mth.clamp(valueSettings.value(), 0, ServerScalingScrollValueBehaviour.scales.length - 1)]))));
    }

    @Override
    public boolean isActive() {
        if (behaviour instanceof ServerScalingScrollValueBehaviour server && !canLocalPlayerSet(server.getPlayerPredicate()))
            return false;
        return super.isActive();
    }

    public static boolean canLocalPlayerSet(Predicate<UUID> p) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null)
            return false;
        return p.test(player.getUUID());
    }

    @Override
    public String formatValue() {
        return CEELang.string(behaviour.getValue() > 2 ? "gauge.scaling_forward" : "gauge.scaling_backward") + ServerScalingScrollValueBehaviour.displayScales[Mth.clamp(behaviour.getValue(), 0, ServerScalingScrollValueBehaviour.scales.length - 1)];
    }
}
