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

    public static final DataComponentType<Boolean> IS_ARTIFACT = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "is_artifact"),
        DataComponentType.<Boolean>builder()
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL)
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

    public static final DataComponentType<Identifier> BASE_ARMOR_ID = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "base_armor_id"),
        DataComponentType.<Identifier>builder()
            .persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<Integer> BACKPACK_SLOTS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack_slots"),
        DataComponentType.<Integer>builder()
            .persistent(Codec.intRange(9, 27))
            .networkSynchronized(ByteBufCodecs.INT)
            .build()
    );

    public static final DataComponentType<Identifier> BACKPACK_COSMETIC = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack_cosmetic"),
        DataComponentType.<Identifier>builder()
            .persistent(Identifier.CODEC)
            .networkSynchronized(Identifier.STREAM_CODEC)
            .build()
    );

    public static final DataComponentType<Boolean> ICE_IMBUED = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_imbued"),
        DataComponentType.<Boolean>builder()
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL)
            .build()
    );

    public static final DataComponentType<Integer> STORED_XP = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "stored_xp"),
        DataComponentType.<Integer>builder()
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.INT)
            .build()
    );

    public static final DataComponentType<String> KEY_CODE = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "key_code"),
        DataComponentType.<String>builder()
            .persistent(Codec.STRING)
            .networkSynchronized(ByteBufCodecs.STRING_UTF8)
            .build()
    );

    public static final DataComponentType<com.rpg.item.bucket.GoldBucketContents> GOLD_BUCKET_CONTENTS = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "gold_bucket_contents"),
        DataComponentType.<com.rpg.item.bucket.GoldBucketContents>builder()
            .persistent(com.rpg.item.bucket.GoldBucketContents.CODEC)
            .networkSynchronized(com.rpg.item.bucket.GoldBucketContents.STREAM_CODEC)
            .build()
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModDataComponents inicializado.");
    }
}
