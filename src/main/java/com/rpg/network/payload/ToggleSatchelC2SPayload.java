package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ToggleSatchelC2SPayload(boolean enabled) implements CustomPacketPayload {
    public static final Type<ToggleSatchelC2SPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "toggle_satchel"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleSatchelC2SPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> buf.writeBoolean(payload.enabled()),
        buf -> new ToggleSatchelC2SPayload(buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
