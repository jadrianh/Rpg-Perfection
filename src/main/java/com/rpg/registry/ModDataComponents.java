package com.rpg.registry;

import com.mojang.serialization.Codec;
import com.rpg.RpgPerfection;
import com.rpg.equipment.artifact.ArtifactRarity;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

public class ModDataComponents {

    public static final DataComponentType<ArtifactRarity> RARITY = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rarity"),
        DataComponentType.<ArtifactRarity>builder()
            .persistent(ArtifactRarity.CODEC)
            .networkSynchronized(ArtifactRarity.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<Integer> ARTIFACT_LEVEL = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath("rpg", "artifact_level"),
        DataComponentType.<Integer>builder()
            .persistent(Codec.intRange(1, 3))
            .networkSynchronized(ByteBufCodecs.INT)
            .build()
    );

    public static final DataComponentType<Integer> ARTIFACT_XP = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath("rpg", "artifact_xp"),
        DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.INT)
            .build()
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModDataComponents inicializado.");
    }
}
