package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record TriggerArtifactC2SPayload(int slotIndex, byte actionType) implements CustomPacketPayload {
    public static final byte ACTION_PRESS = 0;
    public static final byte ACTION_RELEASE = 1;

    public static final Type<TriggerArtifactC2SPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "trigger_artifact"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TriggerArtifactC2SPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeVarInt(payload.slotIndex());
            buf.writeByte(payload.actionType());
        },
        buf -> new TriggerArtifactC2SPayload(buf.readVarInt(), buf.readByte())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
