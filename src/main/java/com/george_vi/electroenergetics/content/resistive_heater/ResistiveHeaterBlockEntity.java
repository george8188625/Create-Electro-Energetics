package com.george_vi.electroenergetics.content.resistive_heater;

import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.george_vi.electroenergetics.foundation.scroll_value.IntServerScrollValueBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.client.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.config.CEEConfigs;
import com.zurrtum.create.client.api.goggles.IHaveGoggleInformation;
import com.zurrtum.create.content.processing.burner.BlazeBurnerBlock;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class ResistiveHeaterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    public float heat;
    public float voltage;
    /** Есть ли напряжение на клеммах (синхронизируется клиенту для индикатора). */
    public boolean powered;
    public LerpedFloat smoothPowered = LerpedFloat.linear();
    public float prevSentHeat;
    public LerpedFloat smoothHeat = LerpedFloat.linear();

    public ResistiveHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Режим, выбираемый игроком на блоке: 0 = Heated, 1 = Superheated. */
    public IntServerScrollValueBehaviour mode;

    public static final int MODE_HEATED = 0;
    public static final int MODE_SUPERHEATED = 1;

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {
        mode = new IntServerScrollValueBehaviour(this, 0, 1, MODE_HEATED);
        behaviours.add(mode);
    }

    public boolean isSuperheatedMode() {
        return mode != null && mode.getValue() == MODE_SUPERHEATED;
    }

    public static String modeName(int value) {
        return net.minecraft.network.chat.Component.translatable("electroenergetics.resistive_heater.setting." + (value == MODE_SUPERHEATED ? "superheated" : "heated")).getString();
    }

    public static class ValueBox extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 9, 16);
        }

        /** Настройки на лицевой стороне, клеммы с обратной: доска не перехватывает клики катушкой по клеммам. */
        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction == state.getValue(ResistiveHeaterBlock.FACING).getOpposite();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide()) {
            smoothHeat.tickChaser();
            smoothPowered.tickChaser();
            return;
        }

        BlazeBurnerBlock.HeatLevel heatLevel = calculateHeatLevel(heat);
        if (getBlockState().getValue(ResistiveHeaterBlock.HEAT_LEVEL) != heatLevel) {
            level.setBlockAndUpdate(worldPosition, getBlockState()
                    .setValue(ResistiveHeaterBlock.HEAT_LEVEL, heatLevel)
                    .setValue(ResistiveHeaterBlock.LIT, heatLevel != BlazeBurnerBlock.HeatLevel.NONE));
            notifyUpdate();
        }
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putFloat("Heat", heat);
        tag.putBoolean("Powered", powered);
        if (!clientPacket)
            tag.putFloat("Voltage", voltage);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        heat = tag.getFloatOr("Heat", 0f);
        powered = tag.getBooleanOr("Powered", false);
        if (!clientPacket)
            voltage = tag.getFloatOr("Voltage", 0f);
        else
            smoothHeat.chase(heat, 0.02, LerpedFloat.Chaser.LINEAR);
        if (clientPacket)
            smoothPowered.chase(powered ? 1 : 0, 0.07, LerpedFloat.Chaser.LINEAR);

    }

    public void setVoltage(float voltage) {
        this.voltage = voltage;
        boolean nowPowered = voltage > 1f;
        if (nowPowered != powered) {
            powered = nowPowered;
            sendData();
        }
        float power = (float) (voltage * voltage / CEEConfigs.server().resistanceValues.resistiveHeaterResistance.get());


        heat += Mth.clamp(power / 16000, 0, 1) * 0.05f;
        heat *= 0.977f;
        heat = Mth.clamp(heat, 0, 1);
        if ((prevSentHeat < 0.05) != (heat < 0.05) ||
                Math.abs(prevSentHeat - heat) > 0.05) {
            sendData();
            prevSentHeat = heat;
        }
    }

    /** Пороги нагрева: режим Heated не поднимается выше KINDLED, а для SEETHING (superheated) нужен нагрев повыше. */
    public static final float HEATED_AT = 0.6f;
    public static final float SUPERHEATED_AT = 0.9f;

    public BlazeBurnerBlock.HeatLevel calculateHeatLevel(float heat) {
        if (isSuperheatedMode() && heat >= SUPERHEATED_AT)
            return BlazeBurnerBlock.HeatLevel.SEETHING;
        if (heat >= HEATED_AT)
            return BlazeBurnerBlock.HeatLevel.KINDLED;
        if (heat >= 0.2)
            return BlazeBurnerBlock.HeatLevel.FADING;
        if (heat >= 0.1)
            return BlazeBurnerBlock.HeatLevel.SMOULDERING;
        return BlazeBurnerBlock.HeatLevel.NONE;
    }

    /** Название режима для игрока: при каком уровне нагрева что получает рецепт Create. */
    public static String modeKey(BlazeBurnerBlock.HeatLevel level) {
        return switch (level) {
            case NONE -> "off";
            case SMOULDERING, FADING -> "warming";
            case KINDLED -> "heated";
            case SEETHING -> "superheated";
        };
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        BlazeBurnerBlock.HeatLevel level = getBlockState().getValue(ResistiveHeaterBlock.HEAT_LEVEL);
        CreateLang.translate("gui.gauge.info_header").forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID).translate("resistive_heater.mode").style(ChatFormatting.GRAY).forGoggles(tooltip);
        ChatFormatting color = switch (level) {
            case NONE -> ChatFormatting.DARK_GRAY;
            case SMOULDERING, FADING -> ChatFormatting.RED;
            case KINDLED -> ChatFormatting.GOLD;
            case SEETHING -> ChatFormatting.AQUA;
        };
        Lang.builder(CreateElectroEnergetics.ID).translate("resistive_heater.mode." + modeKey(level)).style(color).forGoggles(tooltip, 1);
        Lang.builder(CreateElectroEnergetics.ID).translate("resistive_heater.heat").style(ChatFormatting.GRAY).forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID).text(TooltipHelper.makeProgressBar(5, Math.round(Mth.clamp(heat, 0, 1) * 5)))
                .space().add(CreateLang.number(Math.round(heat * 100))).text("%").style(color).forGoggles(tooltip);
        Lang.builder(CreateElectroEnergetics.ID).translate(isSuperheatedMode() ? "resistive_heater.hint.superheated" : "resistive_heater.hint.heated").style(ChatFormatting.DARK_GRAY).forGoggles(tooltip);
        return true;
    }
}
