package com.george_vi.electroenergetics.content.synchroscope;

import net.minecraft.world.level.storage.ValueOutput;

import net.minecraft.world.level.storage.ValueInput;

import com.george_vi.electroenergetics.foundation.CEELang;
import com.zurrtum.create.client.api.goggles.IHaveHoveringInformation;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.foundation.item.TooltipHelper;
import com.zurrtum.create.client.foundation.utility.CreateLang;
import com.zurrtum.create.catnip.animation.LerpedFloat;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class SynchroscopeBlockEntity extends SmartBlockEntity implements IHaveHoveringInformation {
    float phaseOffset = 0;
    float prevPhaseOffset = 0;
    float dialSpeed = 0;
    int tickLength = 0;
    int counter = 0;
    public boolean validConnection;
    LerpedFloat smoothPhase = LerpedFloat.angular();
    int redstoneSignal;
    int ccwRedstoneSignal;
    int cwRedstoneSignal;

    public SynchroscopeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour<?>> behaviours) {

    }

    @Override
    public void tick() {
        super.tick();
        counter = Mth.clamp(counter + 1, 0, 20);
        if (counter > 20)
            prevPhaseOffset = phaseOffset;
        smoothPhase.tickChaser();

        if (!level.isClientSide()) {
            float unwrappedPhase = (phaseOffset + 360) % 360 - 180;
            if (unwrappedPhase > 0)
                unwrappedPhase = 180 - unwrappedPhase;
            else if (unwrappedPhase < 0)
                unwrappedPhase = -180 - unwrappedPhase;
            int newRedstoneSignal = ((-Math.round(unwrappedPhase * (16.0f / 360.0f)) % 16) + 16) % 16;
            int newCwSignal = Mth.clamp(Mth.floor(unwrappedPhase * 15 / 180 + 0.9), 0, 15);
            int newCcwRightSignal = Mth.clamp(Mth.floor(-unwrappedPhase * 15 / 180 + 0.9), 0, 15);
            if (newRedstoneSignal != redstoneSignal || newCwSignal != ccwRedstoneSignal || newCcwRightSignal != cwRedstoneSignal) {
                redstoneSignal = newRedstoneSignal;
                ccwRedstoneSignal = newCwSignal;
                cwRedstoneSignal = newCcwRightSignal;
                setChanged();
            }
        }
    }

    @Override
    protected void read(ValueInput tag, boolean clientPacket) {
        super.read(tag, clientPacket);

        if (clientPacket) {
            prevPhaseOffset = phaseOffset;
            tickLength = Math.max(1, counter);
            counter = 0;
        }
        phaseOffset = tag.getFloatOr("PhaseOffset", 0f);
        validConnection = tag.getBooleanOr("ValidConnection", false);

        smoothPhase.chase(phaseOffset, 0.2f, LerpedFloat.Chaser.EXP);
    }

    @Override
    protected void write(ValueOutput tag, boolean clientPacket) {
        super.write(tag, clientPacket);
        tag.putFloat("PhaseOffset", phaseOffset);
        tag.putBoolean("ValidConnection", validConnection);
    }

    @Override
    public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        if (validConnection)
            return false;
        CEELang.translate("hint.synchroscope_misconfigured.title")
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip);
        Component hint = CEELang.translateDirect("hint.synchroscope_misconfigured");
        List<Component> cutComponent = TooltipHelper.cutTextComponent(hint, FontHelper.Palette.GRAY_AND_WHITE);
        for (Component component : cutComponent)
            CreateLang.builder().add(component).forGoggles(tooltip);
        return true;
    }
}
