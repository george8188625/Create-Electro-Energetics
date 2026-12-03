package com.george_vi.electroenergetics;

import com.george_vi.electroenergetics.content.electrical_panel.attachments.PanelAttachmentType;
import com.george_vi.electroenergetics.content.railway_electrification.pantograph.PantographType;
import com.george_vi.electroenergetics.content.railway_electrification.sound_effects.sound_types.ElectricTrainSoundType;
import com.george_vi.electroenergetics.content.wire.WireAttachmentType;
import com.george_vi.electroenergetics.content.wire.interaction.WireInteractionBehaviour;
import com.george_vi.electroenergetics.devices.device.DeviceFeatureType;
import com.george_vi.electroenergetics.devices.device.SimulatedDeviceType;
import com.george_vi.electroenergetics.simulation.WireType;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

public class CEERegistries {

    public static final Registry<WireType> WIRE_TYPE = synced("wire_type", "standard");

    public static final Registry<WireAttachmentType> WIRE_ATTACHMENT_TYPE = synced("wire_attachment_type", "empty");

    public static final Registry<WireInteractionBehaviour> WIRE_INTERACTION_BEHAVIOUR = synced("wire_interaction_behaviour", "empty");

    public static final Registry<ElectricTrainSoundType> ELECTRIC_TRAIN_SOUND_TYPE = synced("electric_train_sound_type", "modern");

    public static final Registry<PantographType> PANTOGRAPH_TYPE = synced("pantograph_type", "standard");

    public static final Registry<PanelAttachmentType> PANEL_ATTACHMENT_TYPE = syncedSimple("panel_attachment_type");

    public static final Registry<SimulatedDeviceType<?>> SIMULATED_DEVICE_TYPE = local("simulated_device_type");

    public static final Registry<DeviceFeatureType> SIMULATED_DEVICE_FEATURE_TYPE = local("simulated_device_feature_type");

    static {
        // Раньше: RegistryBuilder.onAdd. Привязываем блоки к типу устройства при добавлении записи.
        RegistryEntryAddedCallback.event(SIMULATED_DEVICE_TYPE).register((rawId, id, value) -> {
            for (Block block : value.validBlocks())
                SimulatedDeviceType.BY_BLOCK.put(block, value);
        });
        // Раньше: RegistryBuilder.onBake -> DeviceFeatureType.freeze(). Вызывается из CreateElectroEnergetics.onInitialize после регистраций.
    }

    private static <T> Registry<T> synced(String name, String defaultId) {
        ResourceKey<Registry<T>> key = ResourceKey.createRegistryKey(CreateElectroEnergetics.rl(name));
        return FabricRegistryBuilder.createDefaulted(key, CreateElectroEnergetics.rl(defaultId))
                .attribute(RegistryAttribute.SYNCED)
                .buildAndRegister();
    }

    private static <T> Registry<T> syncedSimple(String name) {
        ResourceKey<Registry<T>> key = ResourceKey.createRegistryKey(CreateElectroEnergetics.rl(name));
        return FabricRegistryBuilder.create(key)
                .attribute(RegistryAttribute.SYNCED)
                .buildAndRegister();
    }

    private static <T> Registry<T> local(String name) {
        ResourceKey<Registry<T>> key = ResourceKey.createRegistryKey(CreateElectroEnergetics.rl(name));
        return FabricRegistryBuilder.create(key).buildAndRegister();
    }

    public static void init() {
    }
}
