package com.rpg.network;

import com.rpg.ModVersion;
import com.rpg.RpgPerfection;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class VersionHandshake {
    private static final Identifier VERSION_CHANNEL = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "version_check"
    );

    private VersionHandshake() {
    }

    public static void register() {
        ServerLoginNetworking.registerGlobalReceiver(VERSION_CHANNEL, (server, listener, understood, buf, synchronizer, responseSender) -> {
            String serverVersion = ModVersion.getInstalledVersion();
            if (!understood) {
                listener.disconnect(Component.literal(
                    "Tu mod rpg-perfection no permite verificar la versión (el servidor usa v"
                        + serverVersion
                        + "). Actualiza el mod desde el aviso del menú principal."
                ));
                return;
            }

            String clientVersion = buf.readUtf(64);
            if (!serverVersion.equals(clientVersion)) {
                listener.disconnect(Component.literal(
                    "Tu mod rpg-perfection está desactualizado (tienes v"
                        + clientVersion
                        + ", el servidor usa v"
                        + serverVersion
                        + "). Haz clic en el aviso del menú principal para descargarlo."
                ));
            }
        });

        ServerLoginConnectionEvents.QUERY_START.register((listener, server, sender, synchronizer) ->
            sender.sendPacket(VERSION_CHANNEL, new FriendlyByteBuf(Unpooled.buffer()))
        );
    }
}
