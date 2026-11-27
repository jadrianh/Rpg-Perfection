package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SwitchPresetC2SPayload(int targetIndex) implements CustomPacketPayload {
    public static final Type<SwitchPresetC2SPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "switch_preset"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SwitchPresetC2SPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> buf.writeVarInt(payload.targetIndex()),
        buf -> new SwitchPresetC2SPayload(buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
