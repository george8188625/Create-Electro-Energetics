package com.george_vi.electroenergetics.content.wire_spool;

import net.minecraft.core.component.DataComponents;
import com.george_vi.electroenergetics.client.WireRenderer;
import com.george_vi.electroenergetics.content.wire.interaction.WireInteractionBehaviour;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNodeConnection;
import com.george_vi.electroenergetics.foundation.nodes.NodeConnectionPoint;
import com.george_vi.electroenergetics.simulation.WireType;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import com.george_vi.electroenergetics.simulation.infrastructure.WireData;
import com.zurrtum.create.catnip.data.Pair;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DyeWireInteractionBehaviour extends WireInteractionBehaviour {
    @Override
    public void interactWire(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        DyeColor color = stack.get(DataComponents.DYE);
        if (!(player.level() instanceof ServerLevel sl) || color == null)
            return;

        InfrastructureSavedData sd = InfrastructureSavedData.load(sl);
        WireData wireData = sd.getConnectionData(point.connection());
        if (!(wireData.wireType() instanceof WireType.Dyeable dyeableWire))
            return;

        sd.setConnectionData(point.connection(), new WireData(dyeableWire.getDyed(color), wireData.temperature(),
                wireData.attachments(), wireData.length));

    }

    @Override
    public boolean isActiveFor(ItemStack stack, Player player) {
        return stack.getItem() instanceof DyeItem;
    }

    @Override
    public DisplayType getWireDisplayType(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        Pair<InWorldNodeConnection, WireData> wireData = WireRenderer.getAllConnections().stream().filter(p -> p.getFirst().equals(point.connection())).findFirst().orElse(null);
        if (wireData == null ||
            !(wireData.getSecond().wireType() instanceof WireType.Dyeable))
            return null;

        return DisplayType.LINE;
    }

    @Override
    public int getWireDisplayColor(NodeConnectionPoint point, Level level, Player player, ItemStack stack) {
        DyeColor color = stack.get(DataComponents.DYE);
        if (color == null)
            return super.getWireDisplayColor(point, level, player, stack);
        return color.getTextColor();
    }
}
