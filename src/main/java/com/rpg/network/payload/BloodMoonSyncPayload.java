package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BloodMoonSyncPayload(boolean active) implements CustomPacketPayload {
    public static final Type<BloodMoonSyncPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blood_moon_sync")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, BloodMoonSyncPayload> CODEC =
        CustomPacketPayload.codec(
            (payload, buf) -> buf.writeBoolean(payload.active()),
            buf -> new BloodMoonSyncPayload(buf.readBoolean())
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
