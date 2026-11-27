package com.rpg.dungeon.data;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record DifficultyModifier(
    String key,
    String displayName,
    float healthMultiplier,
    float damageMultiplier,
    float lootMultiplier,
    float xpMultiplier
) {
    public static final DifficultyModifier DEFAULT = new DifficultyModifier("normal", "Normal", 1.0f, 1.0f, 1.0f, 1.0f);

    public static final StreamCodec<FriendlyByteBuf, DifficultyModifier> STREAM_CODEC = StreamCodec.of(
        (buf, mod) -> {
            buf.writeUtf(mod.key());
            buf.writeUtf(mod.displayName());
            buf.writeFloat(mod.healthMultiplier());
            buf.writeFloat(mod.damageMultiplier());
            buf.writeFloat(mod.lootMultiplier());
            buf.writeFloat(mod.xpMultiplier());
        },
        buf -> new DifficultyModifier(
            buf.readUtf(),
            buf.readUtf(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat(),
            buf.readFloat()
        )
    );
}
