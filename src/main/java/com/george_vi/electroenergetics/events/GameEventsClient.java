package com.george_vi.electroenergetics.events;
import com.george_vi.electroenergetics.*;
import com.george_vi.electroenergetics.client.ClientNodeData;
import com.george_vi.electroenergetics.client.ElectricPropertiesOverlay;
import com.george_vi.electroenergetics.client.WireEffects;
import com.george_vi.electroenergetics.client.WireRenderer;
import com.george_vi.electroenergetics.commands.CEECommands;
import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.content.accumulator.AccumulatorBlock;
import com.george_vi.electroenergetics.content.converter.ConverterBlockEntity;
import com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlock;
import com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelClientTicker;
import com.george_vi.electroenergetics.content.fuse.BlownFuseTracker;
import com.george_vi.electroenergetics.content.fuse.FuseBlockItem;
import com.george_vi.electroenergetics.content.linemans_stick.LinemansStickClientHandler;
import com.george_vi.electroenergetics.content.linemans_stick.LinemansStickItem;
import com.george_vi.electroenergetics.content.railway_electrification.gauges.ClientTrainGaugeData;
import com.george_vi.electroenergetics.content.railway_electrification.sound_effects.ElectricTrainSounds;
import com.george_vi.electroenergetics.content.wire.WireSync;
import com.george_vi.electroenergetics.content.wire.interaction.InteractDetachedNodePacket;
import com.george_vi.electroenergetics.content.wire.interaction.OutlinesOnWireRenderer;
import com.george_vi.electroenergetics.content.wire.interaction.WireInteractionBehaviour;
import com.george_vi.electroenergetics.content.wire.interaction.WireInteractionHandler;
import com.george_vi.electroenergetics.content.wire_spool.ChangeLengthWireInteractionBehaviour;
import com.george_vi.electroenergetics.content.wire_spool.WireApplyingBehaviour;
import com.george_vi.electroenergetics.content.wire_spool.WireSparkEffectTicker;
import com.george_vi.electroenergetics.devices.device.DevicesSavedData;
import com.george_vi.electroenergetics.foundation.CEEHoldInteractionHandler;
import com.george_vi.electroenergetics.foundation.CEELang;
import com.george_vi.electroenergetics.foundation.nodes.InWorldNode;
import com.george_vi.electroenergetics.simulation.infrastructure.InWorldNodeData;
import com.george_vi.electroenergetics.simulation.infrastructure.InfrastructureSavedData;
import com.zurrtum.create.AllSoundEvents;
import com.george_vi.electroenergetics.foundation.net.CEENetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import java.util.Objects;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.phys.BlockHitResult;

@Environment(EnvType.CLIENT)
public class GameEventsClient {
    @Environment(EnvType.CLIENT)
    public static void registerClient() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> tickClient());
        ClientTickEvents.START_LEVEL_TICK.register(level -> {
            for (Player player : level.players())
                LinemansStickItem.tickPlayerRange(player);
        });
        net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.COLLECT_SUBMITS.register(com.george_vi.electroenergetics.client.WireRenderer::render);
        net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((ctx, outline) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || mc.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.MISS)
                return true;
            net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(hit.getBlockPos());
            net.minecraft.world.phys.Vec3 cam = mc.gameRenderer.mainCamera().position();
            boolean handled = false;
            if (state.getBlock() instanceof com.george_vi.electroenergetics.content.accumulator.AccumulatorBlock)
                handled = com.george_vi.electroenergetics.content.accumulator.AccumulatorBlock.renderHighlightBlock(hit, ctx.poseStack(), ctx.submitNodeCollector(), cam, state);
            else if (state.getBlock() instanceof com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelBlock)
                handled = com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelClientTicker.renderHighlightBlock(hit, ctx.poseStack(), ctx.submitNodeCollector(), cam, state);
            return !handled;
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (com.george_vi.electroenergetics.client.ElectricStatsTooltipModifier.ALL_ENTRIES.get(stack.getItem()) != null)
                new com.george_vi.electroenergetics.client.ElectricStatsTooltipModifier(stack.getItem()).modify(lines, Minecraft.getInstance().player);
            if (stack.is(CEETags.ELECTRICAL_PANEL_ATTACHMENT) && CEEConfigs.client().displayPanelTooltip.get())
                lines.add(CEELang.translateDirect("hint.placeable_in_electrical_panel"));
        });
    }

    @Environment(EnvType.CLIENT)
    private static void tickClient() {
        if (Minecraft.getInstance().level == null || Minecraft.getInstance().player == null)
            return;
        WireApplyingBehaviour.tick();
        WireInteractionHandler.tick();
        OutlinesOnWireRenderer.OutlinerExt.tick();
        WireEffects.tick();
        CEEHoldInteractionHandler.tick();
        ElectricTrainSounds.tick();
        ClientTrainGaugeData.tick();
        LinemansStickClientHandler.tick();
        FuseBlockItem.tickClient();
        ElectricalPanelClientTicker.tick();

        ElectricPropertiesOverlay.INSTANCE.ticks++;

        // Safety?
        WireInteractionHandler.preventUseOnBlockPacket = false;

        for (ClientNodeData nodeData : WireRenderer.NODE_DATA.values()) {
            nodeData.tick();
        }
    }

    /** Колесо мыши. Возвращает true, если событие поглощено (вызывается из миксина на MouseHandler). */
    @Environment(EnvType.CLIENT)
    public static boolean mouseScrolled(double deltaY) {
        return FuseBlockItem.mouseScrolled(deltaY) || ChangeLengthWireInteractionBehaviour.mouseScrolled(deltaY);
    }
}
