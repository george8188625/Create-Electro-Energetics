package com.george_vi.electroenergetics.content.wire.interaction;

import com.george_vi.electroenergetics.client.WireRenderer;
import com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlock;
import com.george_vi.electroenergetics.content.wire.WireAttachment;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNodeConnection;
import com.george_vi.electroenergetics.foundation.nodes.NodeConnectionPoint;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import com.george_vi.electroenergetics.simulation.infrastructure.WireData;
import com.zurrtum.create.AllSoundEvents;
import com.zurrtum.create.catnip.data.Pair;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

public abstract class WireInteractionBehaviour {
    public abstract void interactWire(NodeConnectionPoint point, Level level, Player player, ItemStack stack);

    public abstract boolean isActiveFor(ItemStack stack, Player player);

    public boolean isActuallyActiveFor(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public DisplayType getWireDisplayType(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        return DisplayType.DOT;
    }

    @Environment(EnvType.CLIENT)
    public int getWireDisplayColor(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        return 0xFFFFFFFF;
    }

    public boolean tryUseOnWire(Level level, Player player, InteractionHand usedHand) {
        if (level.isClientSide()) {
            NodeConnectionPoint point = WireInteractionHandler.targetedPoint;
            if (point == null || usedHand != InteractionHand.MAIN_HAND)
                return false;
            CEENetwork.sendToServer(new InteractWirePacket(point));
            return true;
        }
        return true;
    }

    public void attachToWire(NodeConnectionPoint point, Level level, Player player, ItemStack stack, WireAttachment toAttach) {
        if (!(level instanceof ServerLevel sl))
            return;

        InfrastructureSavedData sd = InfrastructureSavedData.load(sl);
        WireData data = sd.getConnectionData(new InWorldNodeConnection(point.node1(), point.node2()));
        for (Pair<Float, WireAttachment> attachment : data.attachments()) {
            if (Math.abs(point.point() - attachment.getFirst()) * Math.sqrt(point.node1().sourcePos().distSqr(point.node2().sourcePos())) < attachment.getSecond().getWidth() / 2 + 0.25)
                return;
        }

        List<Pair<Float, WireAttachment>> attachments = new ArrayList<>(data.attachments());
        attachments.add(Pair.of(point.point(), toAttach));
        sd.setConnectionData(new InWorldNodeConnection(point.node1(), point.node2()), new WireData(data.wireType(), data.temperature(), attachments, data.length));

        AllSoundEvents.WRENCH_ROTATE.playOnServer(level, BlockPos.containing(point.posAt(Vec3.atCenterOf(point.node1().sourcePos()), Vec3.atCenterOf(point.node2().sourcePos()), data.wireType().getSag())));

        if (!player.isCreative())
            stack.shrink(1);
    }

    public int attachmentColor() {
        NodeConnectionPoint point = WireInteractionHandler.targetedPoint;
        if (point == null)
            return 0;
        WireData data = WireRenderer.getConnectionData(new InWorldNodeConnection(point.node1(), point.node2()));
        if (data == null)
            return 0x9ede73;

        for (Pair<Float, WireAttachment> attachment : data.attachments()) {
            if (Math.abs(point.point() - attachment.getFirst()) * Math.sqrt(point.node1().sourcePos().distSqr(point.node2().sourcePos())) < attachment.getSecond().getWidth() / 2 + 0.25)
                return 0xff7171;
        }

        return 0x9ede73;
    }

    public boolean canInteractOn(ClientLevel level, BlockState state, BlockPos pos) {
        return !(state.getBlock() instanceof ElectricalPanelBlock);
    }

    public enum DisplayType {
        DOT, LINE, NONE;
    }

    public static class Empty extends WireInteractionBehaviour {
        @Override
        public void interactWire(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {

        }

        @Override
        public boolean isActiveFor(ItemStack stack, Player player) {
            return false;
        }
    }
}
