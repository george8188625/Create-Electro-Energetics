package com.george_vi.electroenergetics.foundation.net;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;

/** Пакет сервер -> клиент. */
public interface ClientboundPacketPayload extends BasePacketPayload {
    @Environment(EnvType.CLIENT)
    void handle(LocalPlayer player);
}
