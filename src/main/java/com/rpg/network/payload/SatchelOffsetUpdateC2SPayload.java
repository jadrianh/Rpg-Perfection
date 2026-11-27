package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SatchelOffsetUpdateC2SPayload(int offset) implements CustomPacketPayload {
    public static final Type<SatchelOffsetUpdateC2SPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_offset_update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SatchelOffsetUpdateC2SPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> buf.writeVarInt(payload.offset()),
        buf -> new SatchelOffsetUpdateC2SPayload(buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
