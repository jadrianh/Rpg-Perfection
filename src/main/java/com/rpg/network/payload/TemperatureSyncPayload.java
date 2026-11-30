package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TemperatureSyncPayload(float temperature) implements CustomPacketPayload {
    public static final Type<TemperatureSyncPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "temperature_sync")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TemperatureSyncPayload> CODEC =
        CustomPacketPayload.codec(
            (payload, buf) -> buf.writeFloat(payload.temperature()),
            buf -> new TemperatureSyncPayload(buf.readFloat())
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}