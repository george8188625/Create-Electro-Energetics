package com.george_vi.electroenergetics;

import com.george_vi.electroenergetics.foundation.CEEPlayerNames;

import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.CEEPanelAttachmentTypes;
import com.george_vi.electroenergetics.content.fuse.FuseHoldables;
import com.george_vi.electroenergetics.foundation.registry.CEERegistrate;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class CreateElectroEnergetics implements ModInitializer {
    public static final String ID = "electroenergetics";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final CEERegistrate REGISTRATE = CEERegistrate.create(ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Ported by Nikki (https://mitsuki.cc)... and Claude code ;3");
        // ElectricStatsTooltipModifier подключается в GameEvents.registerClient (ItemTooltipCallback).
        // Порядок важен: сначала блоки (вместе с BlockItem), потом предметы, BlockEntity и всё, что на них ссылается.
        CEERegistries.init();
        com.george_vi.electroenergetics.foundation.CEEPlayerNames.register();
        com.george_vi.electroenergetics.events.advancement.CEEAdvancements.register();
        CEEConfigs.register();
        CEEBlocks.register();
        CEEItems.register();
        CEEFluids.register();
        CEEBlockEntityTypes.register();
        CEEDisplaySources.register();
        CEEMenuTypes.register();
        CEEEntityTypes.register();
        CEEPackets.register();
        CEEPartialModels.register();
        CEEWireTypes.register();
        CEEMobEffects.register();
        CEESoundEvents.register();
        CEECreativeTab.register();
        CEEDataComponents.register();
        CEEPantographTypes.register();
        CEEWireAttachments.register();
        CEESimulatedDevices.register();
        CEEPanelAttachmentTypes.register();
        CEEElectricTrainSoundTypes.register();
        CEEWireInteractionBehaviours.register();
        CEESimulatedDeviceFeatureTypes.register();
        FuseHoldables.register();
        com.george_vi.electroenergetics.events.GameEvents.register();
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("computercraft"))
            com.george_vi.electroenergetics.compat.computercraft.CEEComputerPeripherals.register();
        com.george_vi.electroenergetics.devices.device.DeviceFeatureType.freeze();
        // TODO(после релиза): CC: Tweaked (todo-integrations/computercraft), Strut Your Stuff, JEI, Sable/Simulated.
    }

    public static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
