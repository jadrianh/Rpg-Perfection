package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ArtifactCooldownSyncS2CPayload(int slotIndex, int durationTicks) implements CustomPacketPayload {
    public static final Type<ArtifactCooldownSyncS2CPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "artifact_cooldown_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ArtifactCooldownSyncS2CPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeVarInt(payload.slotIndex());
            buf.writeVarInt(payload.durationTicks());
        },
        buf -> new ArtifactCooldownSyncS2CPayload(buf.readVarInt(), buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
