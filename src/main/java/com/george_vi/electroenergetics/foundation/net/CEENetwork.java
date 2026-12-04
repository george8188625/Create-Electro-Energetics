package com.george_vi.electroenergetics.foundation.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Отправка и регистрация пакетов поверх Fabric Networking. Заменяет CEENetwork. */
public final class CEENetwork {
    private CEENetwork() {
    }

    // ----- Отправка -----

    public static void sendToClient(ServerPlayer player, ClientboundPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToClientsAround(ServerLevel level, Vec3 pos, double radius, ClientboundPacketPayload payload) {
        double radiusSq = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(pos) <= radiusSq)
                ServerPlayNetworking.send(player, payload);
        }
    }

    /** Только на клиенте. */
    public static void sendToServer(ServerboundPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    // ----- Регистрация -----

    /** Общая часть: типы пакетов и серверные обработчики. */
    public static <T extends BasePacketPayload> void registerCommon(Class<T> clazz, CustomPacketPayload.Type<T> type,
                                                                    StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        if (ClientboundPacketPayload.class.isAssignableFrom(clazz)) {
            PayloadTypeRegistry.clientboundPlay().register(type, codec);
        } else {
            PayloadTypeRegistry.serverboundPlay().register(type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> ((ServerboundPacketPayload) payload).handle(context.player()));
        }
    }

    /** Клиентская часть: вызывается из ClientModInitializer. */
    public static <T extends BasePacketPayload> void registerClient(Class<T> clazz, CustomPacketPayload.Type<T> type) {
        if (ClientboundPacketPayload.class.isAssignableFrom(clazz)) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> ((ClientboundPacketPayload) payload).handle(context.player()));
        }
    }
}
