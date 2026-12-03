package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Solicitud del jugador para recuperar el sistema de presets (soft reset).
 */
public record RecoverPresetsC2SPayload() implements CustomPacketPayload {

    public static final Type<RecoverPresetsC2SPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "recover_presets")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, RecoverPresetsC2SPayload> CODEC =
        CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new RecoverPresetsC2SPayload()
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
