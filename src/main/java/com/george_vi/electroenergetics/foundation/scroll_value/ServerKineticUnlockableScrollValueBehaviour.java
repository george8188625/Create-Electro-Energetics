package com.george_vi.electroenergetics.foundation.scroll_value;

import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.BlockHitResult;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.world.entity.player.Player;

/** Серверная часть (KineticUnlockableScrollValueBehaviour): значение, диапазон и перевод в ValueSettings. Клиентская часть: client.scroll_value. */
public class ServerKineticUnlockableScrollValueBehaviour extends ServerScrollValueBehaviour {
    public ServerKineticUnlockableScrollValueBehaviour(SmartBlockEntity be) {
        super(be);
    }

    public boolean isUnlocked() {
        return value >= 1_000_000;
    }

    @Override
    public ServerScrollValueBehaviour between(int min, int max) {
        return super.between(min, 1_000_000 + max);
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value;
        if (valueSetting.row() == 2)
            value = 1_000_000 + Math.max(1, valueSetting.value());
        else
            value = Math.max(1, valueSetting.value());
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(valueSetting.row() == 0 ? -value : value);
    }

    @Override
    public ValueSettings getValueSettings() {
        if (value >= 1_000_000)
            return new ValueSettings(2, Math.abs(value - 1_000_000));
        return new ValueSettings(value < 0 ? 0 : 1, Math.abs(value));
    }

    public int getUnlockedStressRPMMultiplier(int value) {
        if (value < 1_000_000)
            return value;
        return value - 1_000_000;
    }

    public float getUnlockedStressRPMMultiplier() {
        return getUnlockedStressRPMMultiplier(value);
    }

    @Override
    public String getClipboardKey() {
        return "SpeedLockable";
    }
}
