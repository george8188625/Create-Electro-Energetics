package com.george_vi.electroenergetics;

import com.george_vi.electroenergetics.client.ElectricStatsTooltipModifier;
import com.george_vi.electroenergetics.compat.computercraft.CCProxy;
import com.george_vi.electroenergetics.compat.strut_your_stuff.StrutYourStuffRegistryEntries;
import com.george_vi.electroenergetics.config.CEEConfigs;
import com.george_vi.electroenergetics.content.electrical_panel.attachments.CEEPanelAttachmentTypes;
import com.george_vi.electroenergetics.content.fuse.FuseHoldables;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(CreateElectroEnergetics.ID)
public class CreateElectroEnergetics
{
    public static final String ID = "electroenergetics";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static CreateRegistrate REGISTRATE;

    public CreateElectroEnergetics(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE = CreateRegistrate.create(ID)
                .setTooltipModifierFactory(item ->
                        new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                                .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
                                .andThen(TooltipModifier.mapNull(new ElectricStatsTooltipModifier(item)))
                );
        REGISTRATE.registerEventListeners(modEventBus);
        ModLoadingContext modLoadingContext = ModLoadingContext.get();

        CEEItems.register();
        CEEBlocks.register();
        CEEFluids.register();
        CEEPackets.register();
        CEEMenuTypes.register();
        CEEEntityTypes.register();
        CEEPartialModels.register();
        CEEDisplaySources.register();
        CEEBlockEntityTypes.register();
        CEEWireTypes.register(modEventBus);
        CEEMobEffects.register(modEventBus);
        CEESoundEvents.register(modEventBus);
        CEECreativeTab.register(modEventBus);
        CEEDataComponents.register(modEventBus);
        CEEPantographTypes.register(modEventBus);
        CEEWireAttachments.register(modEventBus);
        CEESimulatedDevices.register(modEventBus);
        CEEPanelAttachmentTypes.register(modEventBus);
        CEEElectricTrainSoundTypes.register(modEventBus);
        CEEWireInteractionBehaviours.register(modEventBus);
        CEESimulatedDeviceFeatureTypes.register(modEventBus);
        CEEConfigs.register(modLoadingContext, modContainer);

        if (ModList.get().isLoaded("struts"))
            StrutYourStuffRegistryEntries.register();

        FuseHoldables.register();

        CCProxy.register();
    }

    public static Identifier rl(String path) {
        return Identifier.tryBuild(ID, path);
    }
}
