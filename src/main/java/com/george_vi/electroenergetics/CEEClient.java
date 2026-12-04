package com.george_vi.electroenergetics;

import net.fabricmc.api.ClientModInitializer;

public class CEEClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Необязательные встроенные ресурспаки (включаются в меню ресурспаков): альтернативные текстуры.
        net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("electroenergetics").ifPresent(mod ->
                net.fabricmc.fabric.api.resource.v1.ResourceLoader.registerBuiltinPack(
                        CreateElectroEnergetics.rl("alt_seed_meal"), mod,
                        net.minecraft.network.chat.Component.literal("EE: альтернативный жмых семян"),
                        net.fabricmc.fabric.api.resource.v1.pack.PackActivationType.NORMAL));
        com.zurrtum.create.client.ponder.foundation.PonderIndex.addPlugin(new com.george_vi.electroenergetics.ponder.CEEPonderPlugin());
        registerBlockEntityRenderers();
        registerFlywheelVisuals();
        net.minecraft.client.renderer.entity.EntityRenderers.register(CEEEntityTypes.DETACHED_NODE.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        CEEPackets.registerClient();
        com.george_vi.electroenergetics.client.CEEClientBehaviours.register();
        com.george_vi.electroenergetics.events.GameEventsClient.registerClient();
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementAfter(net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CROSSHAIR, CreateElectroEnergetics.rl("electric_properties"), com.george_vi.electroenergetics.client.ElectricPropertiesOverlay.INSTANCE);
        com.zurrtum.create.client.AllMenuScreens.register(CEEMenuTypes.ELECTRICAL_PANEL_LINK_MENU, com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLinkScreen::create);
        com.zurrtum.create.client.AllMenuScreens.register(CEEMenuTypes.BIDIRECTIONAL_LINK_MENU, com.george_vi.electroenergetics.content.electrical_panel.link.BiDirectionalLinkScreen::create);
        // TODO(26.2): экран конфигов, рендереры BlockEntity/сущностей, визуалы Flywheel, частичные модели.
    }

    /** Рендереры блок-сущностей (в NeoForge-версии шли через Registrate .renderer(...), здесь регистрируются явно). */
    private static void registerBlockEntityRenderers() {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.VOLTMETER.get(), com.george_vi.electroenergetics.content.gauge.ElectricGaugeRenderer::voltmeter);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.AMMETER.get(), com.george_vi.electroenergetics.content.gauge.ElectricGaugeRenderer::ammeter);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.ELECTRIC_FAN.get(), com.george_vi.electroenergetics.content.electric_fan.ElectricFanBlockEntityRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.BULB.get(), com.george_vi.electroenergetics.content.bulb.BulbBlockEntityRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.ELECTRIC_MOTOR.get(), com.george_vi.electroenergetics.content.electric_motor.ElectricMotorRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.ALTERNATOR_ROTOR.get(), com.george_vi.electroenergetics.client.render.CEEKineticRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.ALTERNATOR_BRUSHES.get(), com.george_vi.electroenergetics.content.rotor.AlternatorBrushesRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.HV_SWITCH.get(), com.george_vi.electroenergetics.content.transmission_distribution.hv_switch.HVSwitchRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.PANTOGRAPH.get(), com.george_vi.electroenergetics.content.railway_electrification.pantograph.PantographRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.RAIL_CONTACT_SHOE.get(), com.george_vi.electroenergetics.content.railway_electrification.third_rail.RailContactShoeRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.CATENARY_HOLDER.get(), com.george_vi.electroenergetics.content.railway_electrification.catenary.CatenaryHolderRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.RESISTOR.get(), com.george_vi.electroenergetics.content.electronic_components.resistor.ResistorRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.FUSE_HOLDER.get(), com.george_vi.electroenergetics.content.fuse.FuseHolderRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.INDICATOR_BULB.get(), com.george_vi.electroenergetics.content.indicator_bulb.IndicatorBulbRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.POTENTIOMETER.get(), com.george_vi.electroenergetics.content.potentiometer.PotentiometerRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.REDSTONE_POTENTIOMETER.get(), com.george_vi.electroenergetics.content.potentiometer.RedstonePotentiometerRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.RESISTIVE_HEATER.get(), com.george_vi.electroenergetics.content.resistive_heater.ResistiveHeaterRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.SYNCHROSCOPE.get(), com.george_vi.electroenergetics.content.synchroscope.SynchroscopeRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.FREQUENCY_METER.get(), com.george_vi.electroenergetics.content.frequency_meter.FrequencyMeterRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.ELECTRICAL_PANEL.get(), com.george_vi.electroenergetics.content.electrical_panel.ElectricalPanelRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.VARIAC.get(), com.george_vi.electroenergetics.content.variac.VariacRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(CEEBlockEntityTypes.REDSTONE_VARIAC.get(), com.george_vi.electroenergetics.content.variac.RedstoneVariacRenderer::new);
    }

    /** Flywheel-визуалы валов (как .visual(..., false) в NeoForge-версии: ванильный рендерер пропускается). */
    private static void registerFlywheelVisuals() {
        com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer.builder(CEEBlockEntityTypes.ELECTRIC_MOTOR.get())
                .factory(com.zurrtum.create.client.content.kinetics.base.OrientedRotatingVisual.of(CEEPartialModels.ELECTRIC_MOTOR_SHAFT))
                .skipVanillaRender(be -> true).apply();
        com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer.builder(CEEBlockEntityTypes.ALTERNATOR_ROTOR.get())
                .factory(com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual.of(CEEPartialModels.ROTOR))
                .skipVanillaRender(be -> true).apply();
        com.zurrtum.create.client.flywheel.lib.visualization.SimpleBlockEntityVisualizer.builder(CEEBlockEntityTypes.ALTERNATOR_BRUSHES.get())
                .factory(com.zurrtum.create.client.content.kinetics.base.OrientedRotatingVisual.of(CEEPartialModels.ALTERNATOR_BRUSHES_SHAFT))
                .skipVanillaRender(be -> true).apply();
    }
}
