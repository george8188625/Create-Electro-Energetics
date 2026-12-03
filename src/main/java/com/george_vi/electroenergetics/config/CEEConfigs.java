package com.george_vi.electroenergetics.config;

import com.george_vi.electroenergetics.CreateElectroEnergetics;
import com.zurrtum.create.catnip.config.Builder;

/**
 * Конфиги мода (config/electroenergetics/client.json и server.json) на системе конфигов Create Fly.
 * TODO(26.2): перезагрузка серверного конфига на лету должна выставлять ModEvents.changedConfigs.
 */
public class CEEConfigs {
    private static CServer server;
    private static CClient client;

    public static CServer server() {
        return server;
    }

    public static CClient client() {
        return client;
    }

    public static void register() {
        client = Builder.create(CClient::new, CreateElectroEnergetics.ID, "client");
        server = Builder.create(CServer::new, CreateElectroEnergetics.ID, "server");
    }
}
