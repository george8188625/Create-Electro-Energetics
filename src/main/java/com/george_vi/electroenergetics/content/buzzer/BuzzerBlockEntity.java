package com.george_vi.electroenergetics.content.buzzer;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.CEESoundEvents;
import com.george_vi.electroenergetics.content.ElectricHumSoundInstance;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

public class BuzzerBlockEntity extends SmartBlockEntity {
    double voltage = 0;

    @Environment(EnvType.CLIENT)
    private ElectricHumSoundInstance soundInstance;

    public BuzzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        CatnipServices.PLATFORM.executeOnClientOnly(() -> this::tickAudio);
    }

    @Environment(EnvType.CLIENT)
    void tickAudio() {
        if (Math.abs(voltage) < 0.1) {
            if (soundInstance != null) {
                soundInstance.setVolumeImmediately(0);
                soundInstance = null;
            }
            return;
        }
        if (soundInstance == null || soundInstance.isStopped()) {
            Minecraft.getInstance().getSoundManager()
                    .play(soundInstance = new ElectricHumSoundInstance(CEESoundEvents.BUZZER.get(), worldPosition));
        }
        soundInstance.setPitch(1f);
        soundInstance.keepAlive();
        soundInstance.setVolumeImmediately((float) Mth.clamp(Mth.lerp(voltage / 100f, -0.04f, 1.4f), 0f, 1.4f));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putDouble("Voltage", voltage);
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);
        voltage = tag.getDoubleOr("Voltage", 0.0);
    }

    public void setVoltage(double voltage) {
        if (Math.abs(this.voltage - voltage) < 0.1)
            return;
        this.voltage = voltage;
        sendData();
    }
}
