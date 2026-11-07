package com.rpg.equipment.artifact;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum ArtifactRarity implements StringRepresentable {
    COMMON("common", "§fComún", 0xFFFFFFFF, ChatFormatting.WHITE),
    RARE("rare", "§aRaro", 0xFF55FF55, ChatFormatting.GREEN),
    SPECIAL("special", "§9Especial", 0xFF5599FF, ChatFormatting.BLUE),
    UNIQUE("unique", "§6Único", 0xFFFFAA00, ChatFormatting.GOLD);

    public static final Codec<ArtifactRarity> CODEC = StringRepresentable.fromEnum(ArtifactRarity::values);
    public static final StreamCodec<ByteBuf, ArtifactRarity> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private final String name;
    private final String displayName;
    private final int color;
    private final ChatFormatting formatting;

    ArtifactRarity(String name, String displayName, int color, ChatFormatting formatting) {
        this.name = name;
        this.displayName = displayName;
        this.color = color;
        this.formatting = formatting;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public int getColor() {
        return this.color;
    }

    public ChatFormatting getFormatting() {
        return this.formatting;
    }

    public static ArtifactRarity fromName(String name) {
        for (ArtifactRarity r : values()) {
            if (r.name.equalsIgnoreCase(name)) {
                return r;
            }
        }
        return COMMON;
    }
}
