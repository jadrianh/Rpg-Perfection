package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SatchelStatusS2CPayload(boolean enabled, int offset) implements CustomPacketPayload {
    public static final Type<SatchelStatusS2CPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SatchelStatusS2CPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeBoolean(payload.enabled());
            buf.writeVarInt(payload.offset());
        },
        buf -> new SatchelStatusS2CPayload(buf.readBoolean(), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
