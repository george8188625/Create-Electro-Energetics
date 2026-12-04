package com.george_vi.electroenergetics.foundation.net;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Базовый пакет мода (то же API, что было у Catnip). */
public interface BasePacketPayload extends CustomPacketPayload {
    PacketTypeProvider getTypeProvider();

    @Override
    default Type<? extends CustomPacketPayload> type() {
        return getTypeProvider().getType();
    }

    interface PacketTypeProvider {
        <T extends CustomPacketPayload> Type<T> getType();
    }
}
