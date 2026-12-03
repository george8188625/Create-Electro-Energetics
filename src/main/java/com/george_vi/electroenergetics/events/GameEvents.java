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

/**
 * Обработчики игровых событий. На NeoForge это были @SubscribeEvent на шине, здесь - колбэки Fabric API.
 * TODO(26.2, клиентский порт): стадия рендера мира (провода),
 * ReloadLevelRendererEvent (Flywheel), прокрутка колеса мыши (миксин на MouseHandler),
 * запрет спавна мобов у ламп (миксин на SpawnPlacements).
 */
public class GameEvents {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(GameEvents::serverTick);
        ServerTickEvents.END_LEVEL_TICK.register(GameEvents::serverLevelTick);
        ServerTickEvents.START_LEVEL_TICK.register(level -> {
            for (ServerPlayer player : level.players())
                LinemansStickItem.tickPlayerRange(player);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> enterWorld(handler.getPlayer()));
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> enterWorld(player));
        UseItemCallback.EVENT.register(GameEvents::playerInteractItem);
        UseBlockCallback.EVENT.register(GameEvents::playerInteractOnBlock);
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> CEECommands.register(dispatcher));
        ConverterBlockEntity.registerCapabilities();
    }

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

    private static void serverTick(net.minecraft.server.MinecraftServer server) {
        if (ModEvents.changedConfigs.getAndSet(false))
            for (ServerLevel level : server.getAllLevels()) {
                InfrastructureSavedData sd = InfrastructureSavedData.load(level);
                sd.wireSimulationState.onReloadConfigs();
            }
    }

    private static void serverLevelTick(ServerLevel level) {
        InfrastructureSavedData sd = InfrastructureSavedData.load(level);
        sd.tick();

        // It's not done through EntityEvent.EnteringSection, because other mods may position the entity multiple
        // times a tick.
        // e.g. Sitting in a seat on a sable contraption causes it to teleport twice a tick between the plot
        // location and the normal location, causing WireSync to send a ton of wire update packets and flickering.
        for (ServerPlayer player : level.players()) {
            Vec3 pos = player.position();
            sd.wireSync.handlePlayerEnterNewSection(player,
                    new ChunkPos(Mth.floor(pos.x) >> 4, Mth.floor(pos.z) >> 4).pack());
        }

        BlownFuseTracker.tick();
    }

    private static void enterWorld(ServerPlayer player) {
        InfrastructureSavedData sd = InfrastructureSavedData.load((ServerLevel) player.level());
        WireSync wireSync = sd.wireSync;
        wireSync.unloadForPlayer(player);
        wireSync.handlePlayerEnterNewSection(player, ChunkPos.containing(player.blockPosition()).pack());
    }

    private static InteractionResult playerInteractItem(Player player, Level level, InteractionHand hand) {
        if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;

        ItemStack stack = player.getItemInHand(hand);

        if (CEEHoldInteractionHandler.isInteracting()) {
            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.FAIL;
        }

        // Detached Node Interactions:
        if (WireApplyingBehaviour.targetingDetachedNode != null) {
            CEENetwork.sendToServer(new InteractDetachedNodePacket(WireApplyingBehaviour.targetingDetachedNode));
            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.SUCCESS;
        }

        // Wire interactions:
        WireInteractionBehaviour behaviour = CEERegistries.WIRE_INTERACTION_BEHAVIOUR.stream()
                .filter(h -> h.isActiveFor(stack, player))
                .findFirst().orElse(null);
        if (behaviour == null)
            return InteractionResult.PASS;

        if (behaviour.tryUseOnWire(level, player, hand))
            return InteractionResult.SUCCESS;
        return InteractionResult.PASS;
    }

    private static InteractionResult playerInteractOnBlock(Player player, Level plainLevel, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;

        ItemStack stack = player.getItemInHand(hand);
        BlockPos pos = hit.getBlockPos();
        if (plainLevel instanceof ServerLevel level) {
            // Node label renaming functionality:
            if (!stack.is(CEETags.NODE_RENAME_ITEM))
                return InteractionResult.PASS;

            InWorldNode hoveredNode = InWorldNode.closestNode(level, hit.getLocation(), 1.5f, pos);
            BlockState hoveredBlockState = level.getBlockState(pos);

            if (stack.is(CEETags.PANEL_ATTACHMENT_RENAME_ITEM) && hoveredBlockState.getBlock() instanceof ElectricalPanelBlock)
                return InteractionResult.PASS;

            if (hoveredNode == null)
                hoveredNode = InWorldNode.closestNode(level, pos, hoveredBlockState, 1.5f, hit.getLocation());

            if (hoveredNode == null)
                return InteractionResult.PASS;

            InfrastructureSavedData sd = InfrastructureSavedData.load(level);

            InWorldNodeData nodeData = sd.getNodeData(hoveredNode);
            if (nodeData == null)
                return InteractionResult.PASS;

            String prevLabel = nodeData.label;
            nodeData.label = Optional.ofNullable(stack.get(DataComponents.CUSTOM_NAME))
                    .map(Component::getString)
                    .orElse(null);

            sd.wireSync.handleNodeLabelRename(nodeData);

            if (!Objects.equals(prevLabel, nodeData.label))
                if (nodeData.label == null)
                    AllSoundEvents.CLIPBOARD_ERASE.playOnServer(level, hoveredNode.sourcePos());
                else
                    AllSoundEvents.CLIPBOARD_CHECKMARK.playOnServer(level, hoveredNode.sourcePos());

            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.SUCCESS;
        }

        if (CEEHoldInteractionHandler.isInteracting()) {
            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.FAIL;
        }

        // Detached Node Interactions:
        if (WireApplyingBehaviour.targetingDetachedNode != null) {
            CEENetwork.sendToServer(new InteractDetachedNodePacket(WireApplyingBehaviour.targetingDetachedNode));
            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.SUCCESS;
        }

        // Wire interactions:
        WireInteractionBehaviour behaviour = CEERegistries.WIRE_INTERACTION_BEHAVIOUR.stream()
                .filter(h -> h.isActiveFor(stack, player))
                .findFirst().orElse(null);
        if (behaviour == null)
            return InteractionResult.PASS;

        if (behaviour.tryUseOnWire(plainLevel, player, hand)) {
            WireInteractionHandler.preventUseOnBlockPacket = true;
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static void addToElectricGraph(AddToElectricGraphEvent event) {
        InfrastructureSavedData sd = event.sd;
        if (sd.wireSimulationState.rebuild)
            sd.wireSimulationState.rebuild();

        sd.catenaryModule.buildCircuit(event.builder);
        sd.wireElectrocutionModule.buildCircuit(event.builder);
        WireSparkEffectTicker.preTick(event.level);
    }

    public static void finishElectricSimulation(FinishElectricSimulationEvent event) {
        InfrastructureSavedData sd = event.sd;
        sd.wireElectrocutionModule.finishSimulation(event.results);
        sd.catenaryModule.finishSimulation(event.results);
        WireSparkEffectTicker.postTick(event.level, event.results);
    }
}
