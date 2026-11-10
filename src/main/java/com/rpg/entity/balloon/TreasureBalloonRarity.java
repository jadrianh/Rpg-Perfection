package com.rpg.entity.balloon;

import com.rpg.RpgPerfection;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum TreasureBalloonRarity {
    COMMON(1, "common", ChatFormatting.WHITE, 0.60, 2, 4, Blocks.WOOL.white()),
    UNCOMMON(2, "uncommon", ChatFormatting.GREEN, 0.25, 4, 8, Blocks.WOOL.lime()),
    RARE(3, "rare", ChatFormatting.AQUA, 0.10, 8, 16, Blocks.WOOL.lightBlue()),
    EPIC(4, "epic", ChatFormatting.LIGHT_PURPLE, 0.04, 16, 32, Blocks.WOOL.magenta()),
    LEGENDARY(5, "legendary", ChatFormatting.GOLD, 0.01, 32, 48, Blocks.WOOL.yellow());

    private final int id;
    private final String name;
    private final ChatFormatting formatting;
    private final double weight;
    private final int minXp;
    private final int maxXp;
    private final Block woolBlock;
    private final Identifier lootTableId;
    private final Identifier textureLocation;

    TreasureBalloonRarity(int id, String name, ChatFormatting formatting, double weight, int minXp, int maxXp, Block woolBlock) {
        this.id = id;
        this.name = name;
        this.formatting = formatting;
        this.weight = weight;
        this.minXp = minXp;
        this.maxXp = maxXp;
        this.woolBlock = woolBlock;
        this.lootTableId = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "chests/balloon/" + name + "_balloon");
        this.textureLocation = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/balloon/treasure_balloon_" + name + ".png");
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ChatFormatting getFormatting() {
        return formatting;
    }

    public double getWeight() {
        return weight;
    }

    public int rollXp(RandomSource random) {
        return Mth.nextInt(random, minXp, maxXp);
    }

    public Block getWoolBlock() {
        return woolBlock;
    }

    public Identifier getLootTableId() {
        return lootTableId;
    }

    public Identifier getTextureLocation() {
        return textureLocation;
    }

    public static TreasureBalloonRarity byId(int id) {
        for (TreasureBalloonRarity rarity : values()) {
            if (rarity.id == id) {
                return rarity;
            }
        }
        return COMMON;
    }

    public static TreasureBalloonRarity rollRandom(RandomSource random) {
        // Roll rarity matching the design probabilities:
        // Common ~ 60%, Uncommon ~ 25%, Rare ~ 10%, Epic ~ 4%, Legendary ~ 1%
        double roll = random.nextDouble();
        if (roll < 0.60) {
            return COMMON;
        } else if (roll < 0.85) {
            return UNCOMMON;
        } else if (roll < 0.95) {
            return RARE;
        } else if (roll < 0.99) {
            return EPIC;
        } else {
            return LEGENDARY;
        }
    }
}
