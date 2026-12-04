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
        CEEPackets.registerClient();
        com.george_vi.electroenergetics.client.CEEClientBehaviours.register();
        com.george_vi.electroenergetics.events.GameEventsClient.registerClient();
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementAfter(net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CROSSHAIR, CreateElectroEnergetics.rl("electric_properties"), com.george_vi.electroenergetics.client.ElectricPropertiesOverlay.INSTANCE);
        com.zurrtum.create.client.AllMenuScreens.register(CEEMenuTypes.ELECTRICAL_PANEL_LINK_MENU, com.george_vi.electroenergetics.content.electrical_panel.link.ElectricalPanelLinkScreen::create);
        com.zurrtum.create.client.AllMenuScreens.register(CEEMenuTypes.BIDIRECTIONAL_LINK_MENU, com.george_vi.electroenergetics.content.electrical_panel.link.BiDirectionalLinkScreen::create);
        // TODO(26.2): экран конфигов, рендереры BlockEntity/сущностей, визуалы Flywheel, частичные модели.
    }
}
