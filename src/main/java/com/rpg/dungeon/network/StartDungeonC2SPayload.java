package com.rpg.dungeon.network;

import com.rpg.RpgPerfection;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record StartDungeonC2SPayload(
    BlockPos gatewayPos,
    Identifier dungeonId,
    String selectedDifficulty
) implements CustomPacketPayload {

    public static final Type<StartDungeonC2SPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "start_dungeon")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, StartDungeonC2SPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeBlockPos(payload.gatewayPos());
            buf.writeUtf(payload.dungeonId().toString());
            buf.writeUtf(payload.selectedDifficulty() != null ? payload.selectedDifficulty() : "NORMAL");
        },
        buf -> new StartDungeonC2SPayload(
            buf.readBlockPos(),
            Identifier.parse(buf.readUtf()),
            buf.readUtf()
        )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
