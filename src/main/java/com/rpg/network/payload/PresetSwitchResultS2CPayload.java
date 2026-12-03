package com.rpg.network.payload;

import com.rpg.RpgPerfection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Resultado tipado de un intento de cambio de preset.
 * El valor de {@code result} corresponde al ordinal de
 * {@link com.rpg.equipment.preset.EquipmentPresetManager.SwitchResult}.
 */
public record PresetSwitchResultS2CPayload(
    int result,
    int targetIndex
) implements CustomPacketPayload {

    public static final Type<PresetSwitchResultS2CPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "preset_switch_result")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PresetSwitchResultS2CPayload> CODEC =
        CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeVarInt(payload.result());
                buf.writeVarInt(payload.targetIndex());
            },
            buf -> new PresetSwitchResultS2CPayload(
                buf.readVarInt(),
                buf.readVarInt()
            )
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
