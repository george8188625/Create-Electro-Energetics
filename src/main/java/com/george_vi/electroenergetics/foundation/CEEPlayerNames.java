package com.george_vi.electroenergetics.foundation;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Замена UsernameCache из NeoForge: последний известный ник игрока по UUID (онлайн-игроки и кэш имён сервера). */
public final class CEEPlayerNames {
    private static volatile MinecraftServer server;

    private CEEPlayerNames() {
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> server = s);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> server = null);
    }

    @Nullable
    public static String getLastKnownUsername(UUID uuid) {
        MinecraftServer s = server;
        if (s == null)
            return null;
        ServerPlayer online = s.getPlayerList().getPlayer(uuid);
        if (online != null)
            return online.getGameProfile().name();
        return s.services().nameToIdCache().get(uuid).map(n -> n.name()).orElse(null);
    }
}
