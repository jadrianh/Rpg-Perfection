package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.block.entity.GrillBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public class ModBlockEntities {
    public static final ResourceKey<BlockEntityType<?>> GRILL_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill")
    );

    public static final BlockEntityType<GrillBlockEntity> GRILL_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        GRILL_BE_KEY,
        new BlockEntityType<>(GrillBlockEntity::new, Set.of(ModBlocks.GRILL))
    );

    public static final ResourceKey<BlockEntityType<?>> DUNGEON_GATEWAY_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dungeon_gateway")
    );

    public static final BlockEntityType<com.rpg.dungeon.block.entity.DungeonGatewayBlockEntity> DUNGEON_GATEWAY_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        DUNGEON_GATEWAY_BE_KEY,
        new BlockEntityType<>(com.rpg.dungeon.block.entity.DungeonGatewayBlockEntity::new, Set.of(ModBlocks.DUNGEON_GATEWAY))
    );

    public static final ResourceKey<BlockEntityType<?>> FROZEN_TREASURE_CHEST_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "frozen_treasure_chest")
    );

    public static final BlockEntityType<com.rpg.caves.block.entity.FrozenTreasureChestBlockEntity> FROZEN_TREASURE_CHEST_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        FROZEN_TREASURE_CHEST_BE_KEY,
        new BlockEntityType<>(com.rpg.caves.block.entity.FrozenTreasureChestBlockEntity::new, Set.of(com.rpg.caves.registry.IceCaveBlocks.FROZEN_TREASURE_CHEST))
    );

    public static final ResourceKey<BlockEntityType<?>> SAFE_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "safe")
    );

    public static final BlockEntityType<com.rpg.security.block.entity.SafeBlockEntity> SAFE_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        SAFE_BE_KEY,
        new BlockEntityType<>(com.rpg.security.block.entity.SafeBlockEntity::new, Set.of(ModBlocks.SAFE))
    );

    public static final ResourceKey<BlockEntityType<?>> ROPE_KNOT_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rope_knot")
    );

    public static final BlockEntityType<com.rpg.architecture.block.entity.RopeKnotBlockEntity> ROPE_KNOT_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        ROPE_KNOT_BE_KEY,
        new BlockEntityType<>(com.rpg.architecture.block.entity.RopeKnotBlockEntity::new, Set.of(ModBlocks.ROPE_KNOT))
    );

    public static final ResourceKey<BlockEntityType<?>> BOOK_PILE_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "book_pile")
    );

    public static final BlockEntityType<com.rpg.architecture.block.entity.BookPileBlockEntity> BOOK_PILE_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        BOOK_PILE_BE_KEY,
        new BlockEntityType<>(com.rpg.architecture.block.entity.BookPileBlockEntity::new, Set.of(ModBlocks.BOOK_PILE, ModBlocks.BOOK_PILE_HORIZONTAL))
    );

    public static final ResourceKey<BlockEntityType<?>> FISHTRAP_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "fishtrap")
    );

    public static final BlockEntityType<com.rpg.block.entity.FishtrapBlockEntity> FISHTRAP_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        FISHTRAP_BE_KEY,
        new BlockEntityType<>(com.rpg.block.entity.FishtrapBlockEntity::new, Set.of(ModBlocks.FISHTRAP))
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModBlockEntities inicializado.");
    }
}
