package com.george_vi.electroenergetics;

import net.fabricmc.api.ClientModInitializer;

public class CEEClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CEEPackets.registerClient();
        // TODO(26.2): экран конфигов, рендереры BlockEntity/сущностей, визуалы Flywheel, частичные модели.
    }
}
