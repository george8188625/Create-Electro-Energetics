package com.george_vi.electroenergetics.foundation.net;

import net.minecraft.server.level.ServerPlayer;

/** Пакет клиент -> сервер. */
public interface ServerboundPacketPayload extends BasePacketPayload {
    void handle(ServerPlayer player);
}
