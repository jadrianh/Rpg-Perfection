package com.rpg.treasure.network;

import com.rpg.RpgPerfection;
import com.rpg.treasure.TreasureChestVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Paquete S2C enviado exclusivamente al jugador que abrió un cofre de tesoro
 * para reproducir la animación y mantenerlo abierto solo en su cliente.
 */
public record TreasureChestOpenPayload(BlockPos pos, TreasureChestVariant variant) implements CustomPacketPayload {

    public static final Type<TreasureChestOpenPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "treasure_chest_open")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, TreasureChestOpenPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeBlockPos(payload.pos());
            buf.writeVarInt(payload.variant().ordinal());
        },
        buf -> {
            BlockPos pos = buf.readBlockPos();
            int ord = buf.readVarInt();
            TreasureChestVariant[] values = TreasureChestVariant.values();
            TreasureChestVariant variant = (ord >= 0 && ord < values.length) ? values[ord] : TreasureChestVariant.WOODEN;
            return new TreasureChestOpenPayload(pos, variant);
        }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
