package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Resultado de una recuperación del sistema de presets.
 * Los booleanos se empaquetan en una máscara de bits para mantener el paquete pequeño.
 */
public record PresetRecoveryResultS2CPayload(
    boolean cursorMoved,
    boolean cursorBlocked,
    boolean combatCleared,
    boolean combatBlocked,
    boolean cooldownCleared,
    boolean rateLimited
) implements CustomPacketPayload {

    public static final int FLAG_CURSOR_MOVED = 1;
    public static final int FLAG_CURSOR_BLOCKED = 1 << 1;
    public static final int FLAG_COMBAT_CLEARED = 1 << 2;
    public static final int FLAG_COMBAT_BLOCKED = 1 << 3;
    public static final int FLAG_COOLDOWN_CLEARED = 1 << 4;
    public static final int FLAG_RATE_LIMITED = 1 << 5;

    public static final Type<PresetRecoveryResultS2CPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "preset_recovery_result")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PresetRecoveryResultS2CPayload> CODEC =
        CustomPacketPayload.codec(
            (payload, buf) -> buf.writeByte(payload.toFlags()),
            buf -> fromFlags(buf.readUnsignedByte())
        );

    public int toFlags() {
        int flags = 0;
        if (this.cursorMoved) flags |= FLAG_CURSOR_MOVED;
        if (this.cursorBlocked) flags |= FLAG_CURSOR_BLOCKED;
        if (this.combatCleared) flags |= FLAG_COMBAT_CLEARED;
        if (this.combatBlocked) flags |= FLAG_COMBAT_BLOCKED;
        if (this.cooldownCleared) flags |= FLAG_COOLDOWN_CLEARED;
        if (this.rateLimited) flags |= FLAG_RATE_LIMITED;
        return flags;
    }

    public static PresetRecoveryResultS2CPayload fromFlags(int flags) {
        return new PresetRecoveryResultS2CPayload(
            (flags & FLAG_CURSOR_MOVED) != 0,
            (flags & FLAG_CURSOR_BLOCKED) != 0,
            (flags & FLAG_COMBAT_CLEARED) != 0,
            (flags & FLAG_COMBAT_BLOCKED) != 0,
            (flags & FLAG_COOLDOWN_CLEARED) != 0,
            (flags & FLAG_RATE_LIMITED) != 0
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
