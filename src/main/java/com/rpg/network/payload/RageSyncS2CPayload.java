package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RageSyncS2CPayload(
    int killCount,
    int remainingTicks,
    int maxTicks,
    int phase,
    boolean active
) implements CustomPacketPayload {

    public static final Type<RageSyncS2CPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rage_sync")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, RageSyncS2CPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeVarInt(payload.killCount());
            buf.writeVarInt(payload.remainingTicks());
            buf.writeVarInt(payload.maxTicks());
            buf.writeVarInt(payload.phase());
            buf.writeBoolean(payload.active());
        },
        buf -> new RageSyncS2CPayload(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readBoolean()
        )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
