package com.rpg.treasure;

import com.mojang.serialization.Codec;
import com.rpg.RpgPerfection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Variantes del cofre de tesoro con sus probabilidades, texturas, animaciones y tablas de botín.
 */
public enum TreasureChestVariant implements StringRepresentable {
    WOODEN("wooden", 65, false, "wooden_treasure_chest", "chests/treasure_chest_wooden"),
    FANCY("fancy", 25, true, "fancy_treasure_chest", "chests/treasure_chest_fancy"),
    OBSIDIAN("obsidian", 10, true, "obsidian_treasure_chest", "chests/treasure_chest_obsidian");

    public static final Codec<TreasureChestVariant> CODEC = StringRepresentable.fromEnum(TreasureChestVariant::values);

    private final String serializedName;
    private final int weight;
    private final boolean specialAnimation;
    private final Identifier textureLocation;
    private final ResourceKey<LootTable> lootTable;

    TreasureChestVariant(String serializedName, int weight, boolean specialAnimation, String textureName, String lootPath) {
        this.serializedName = serializedName;
        this.weight = weight;
        this.specialAnimation = specialAnimation;
        this.textureLocation = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/block/" + textureName + ".png");
        this.lootTable = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, lootPath));
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public int getWeight() {
        return this.weight;
    }

    public boolean isSpecialAnimation() {
        return this.specialAnimation;
    }

    public String getOpenAnimationName() {
        return this.specialAnimation ? "animation.chest.open_special" : "animation.chest.open";
    }

    public Identifier getTextureLocation() {
        return this.textureLocation;
    }

    public ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }

    public String getTranslationKey() {
        return "item.rpg-perfection.treasure_chest." + this.serializedName;
    }

    public static TreasureChestVariant byName(String name) {
        for (TreasureChestVariant variant : values()) {
            if (variant.serializedName.equals(name)) {
                return variant;
            }
        }
        return WOODEN;
    }

    public static TreasureChestVariant rollWeighted(RandomSource random) {
        int totalWeight = 0;
        for (TreasureChestVariant variant : values()) {
            totalWeight += variant.weight;
        }
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        for (TreasureChestVariant variant : values()) {
            cumulative += variant.weight;
            if (roll < cumulative) {
                return variant;
            }
        }
        return WOODEN;
    }
}
