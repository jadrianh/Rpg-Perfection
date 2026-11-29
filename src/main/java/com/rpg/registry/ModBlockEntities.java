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

    public static final ResourceKey<BlockEntityType<?>> TREASURE_CHEST_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "treasure_chest")
    );

    public static final BlockEntityType<com.rpg.treasure.block.entity.TreasureChestBlockEntity> TREASURE_CHEST_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        TREASURE_CHEST_BE_KEY,
        new BlockEntityType<>(com.rpg.treasure.block.entity.TreasureChestBlockEntity::new, Set.of(ModBlocks.TREASURE_CHEST))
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

    public static final ResourceKey<BlockEntityType<?>> SACK_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sack")
    );

    public static final BlockEntityType<com.rpg.deco.block.entity.SackBlockEntity> SACK_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        SACK_BE_KEY,
        new BlockEntityType<>(com.rpg.deco.block.entity.SackBlockEntity::new, Set.of(ModBlocks.SACK))
    );

    public static final ResourceKey<BlockEntityType<?>> DISPLAY_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "display")
    );

    public static final BlockEntityType<com.rpg.deco.block.entity.DisplayBlockEntity> DISPLAY_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        DISPLAY_BE_KEY,
        new BlockEntityType<>(com.rpg.deco.block.entity.DisplayBlockEntity::new, Set.of(ModBlocks.FANCY_TABLE))
    );

    public static final ResourceKey<BlockEntityType<?>> LAMPOST_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "lamppost")
    );

    public static final BlockEntityType<com.rpg.deco.block.entity.LampostBlockEntity> LAMPOST_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        LAMPOST_BE_KEY,
        new BlockEntityType<>(com.rpg.deco.block.entity.LampostBlockEntity::new, Set.of(ModBlocks.LAMPPOST))
    );

    public static final ResourceKey<BlockEntityType<?>> BANNER_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "banner")
    );

    public static final BlockEntityType<com.rpg.deco.block.entity.BannerBlockEntity> BANNER_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        BANNER_BE_KEY,
        new BlockEntityType<>(com.rpg.deco.block.entity.BannerBlockEntity::new, Set.of(ModBlocks.BANNER))
    );

    public static final ResourceKey<BlockEntityType<?>> PLATINUM_BE_KEY = ResourceKey.create(
        Registries.BLOCK_ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "platinum_block")
    );

    public static final BlockEntityType<com.rpg.deco.block.entity.PlatinumBlockEntity> PLATINUM_BLOCK_ENTITY = Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,
        PLATINUM_BE_KEY,
        new BlockEntityType<>(com.rpg.deco.block.entity.PlatinumBlockEntity::new, Set.of(ModBlocks.PLATINUM_BLOCK, ModBlocks.PLATINUM_BRICKS, ModBlocks.PLATINUM_PILLAR))
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModBlockEntities inicializado.");
    }
}
