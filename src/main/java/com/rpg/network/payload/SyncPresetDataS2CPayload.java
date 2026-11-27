package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncPresetDataS2CPayload(
    int activeIndex,
    int switchCooldownTicks,
    int combatLockTicks
) implements CustomPacketPayload {

    public static final Type<SyncPresetDataS2CPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sync_preset_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPresetDataS2CPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeVarInt(payload.activeIndex());
            buf.writeVarInt(payload.switchCooldownTicks());
            buf.writeVarInt(payload.combatLockTicks());
        },
        buf -> new SyncPresetDataS2CPayload(
            buf.readVarInt(),
            buf.readVarInt(),
            buf.readVarInt()
        )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
