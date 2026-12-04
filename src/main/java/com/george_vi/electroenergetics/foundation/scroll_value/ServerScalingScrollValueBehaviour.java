package com.george_vi.electroenergetics.foundation.scroll_value;

import net.minecraft.world.level.storage.ValueInput;
import com.google.common.collect.ImmutableList;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsBoard;
import com.zurrtum.create.client.foundation.blockEntity.ValueSettingsFormatter;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import java.util.UUID;
import java.util.function.Predicate;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.foundation.blockEntity.behaviour.ValueSettings;
import com.zurrtum.create.foundation.blockEntity.behaviour.scrollValue.ServerScrollValueBehaviour;
import net.minecraft.world.entity.player.Player;

/** Серверная часть (ScalingScrollValueBehaviour): значение, диапазон и перевод в ValueSettings. Клиентская часть: client.scroll_value. */
public class ServerScalingScrollValueBehaviour extends ServerScrollValueBehaviour {
    public ServerScalingScrollValueBehaviour(SmartBlockEntity be) {
        super(be);
        this.between(0, 7);
        this.value = 3;
        playerPredicate = u -> true;
    }

    public static final double[] scales = new double[]{1/1000d, 1/100d, 1/10d, 1d, 10d, 100d, 1000d};

    public static final int[] displayScales = new int[]{1000, 100, 10, 1, 10, 100, 1000};

    private Predicate<UUID> playerPredicate;

    public void setPlayerPredicate(Predicate<UUID> playerPredicate) {
        this.playerPredicate = playerPredicate;
    }

    public Predicate<UUID> getPlayerPredicate() {
        return playerPredicate;
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlDown) {
        if (!playerPredicate.test(player.getUUID()))
            return;
        super.setValueSettings(player, valueSetting, ctrlDown);
    }

    @Override
    public void read(ValueInput nbt, boolean clientPacket) {
        super.read(nbt, clientPacket);
        value = nbt.getIntOr("ScrollValue", 3);
    }

    public double getScale() {
        return scales[Mth.clamp(value, 0, scales.length - 1)];
    }
}
