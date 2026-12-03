package com.rpg.client.jei;

import com.rpg.blacksmith.menu.BlacksmithMenu;
import com.rpg.equipment.armorset.ArmorSet;
import com.rpg.equipment.armorset.ArmorSetRegistry;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.VanillaArtifactRegistry;
import com.rpg.item.BackpackItem;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class ForgeRecipeCatalog {
    private ForgeRecipeCatalog() {}

    static List<ForgeDisplayRecipe> create() {
        List<ForgeDisplayRecipe> recipes = new ArrayList<>();
        List<Item> items = BuiltInRegistries.ITEM.stream()
            .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()))
            .toList();

        addArmorSetRecipes(recipes, items);
        addBackpackRecipes(recipes, items);
        addVanillaArtifactRecipes(recipes, items);
        addArtifactUpgradeRecipes(recipes, items);
        addRubyWeaponRecipes(recipes, items);
        addIceRuneRecipes(recipes, items);

        return List.copyOf(recipes);
    }

    private static void addArmorSetRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        for (ArmorSet set : ArmorSetRegistry.getAllSets()) {
            for (Item item : items) {
                ItemStack armor = new ItemStack(item);
                ItemStack result = ArmorSetRegistry.getTransformationResult(armor, new ItemStack(set.getRune()));
                if (!result.isEmpty()) {
                    Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
                    add(
                        recipes,
                        "armor_set/" + safePath(set.getId()) + "/" + safePath(itemId),
                        armor,
                        new ItemStack(set.getRune()),
                        result,
                        0
                    );
                }
            }
        }
    }

    private static void addBackpackRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        for (Item item : items) {
            if (!(item instanceof BackpackItem)) {
                continue;
            }

            int currentSlots = BackpackItem.MIN_SLOTS;
            while (currentSlots < BackpackItem.MAX_SLOTS) {
                int nextSlots = BackpackItem.getNextSlotTier(currentSlots);
                ItemStack backpack = new ItemStack(item);
                BackpackItem.setUnlockedSlots(backpack, currentSlots);
                ItemStack result = backpack.copy();
                BackpackItem.setUnlockedSlots(result, nextSlots);
                add(
                    recipes,
                    "backpack/" + safePath(BuiltInRegistries.ITEM.getKey(item)) + "/" + currentSlots + "_to_" + nextSlots,
                    backpack,
                    new ItemStack(ModItems.SLOT_RUNE),
                    result,
                    BackpackItem.getUpgradeCost(currentSlots)
                );
                currentSlots = nextSlots;
            }
        }
    }

    private static void addVanillaArtifactRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        for (Item item : items) {
            ItemStack base = new ItemStack(item);
            ItemStack shard = new ItemStack(ModItems.SOUL_SHARD);
            ItemStack result = VanillaArtifactRegistry.getTransformationResult(base, shard);
            if (!result.isEmpty()) {
                add(
                    recipes,
                    "artifact_conversion/" + safePath(BuiltInRegistries.ITEM.getKey(item)),
                    base,
                    shard,
                    result,
                    0
                );
            }
        }
    }

    private static void addArtifactUpgradeRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        ArtifactRarity[] rarities = ArtifactRarity.values();
        Item[] soulItems = {ModItems.SOUL_SHARD, ModItems.SOUL_FRAGMENT, ModItems.SOUL_CRYSTAL};

        for (Item item : items) {
            if (!(item instanceof ArtifactItem artifactItem) || !artifactItem.canBeUpgradedInForge()) {
                continue;
            }

            for (int index = 0; index < soulItems.length; index++) {
                ItemStack artifact = new ItemStack(item);
                artifact.set(ModDataComponents.RARITY, rarities[index]);
                ItemStack result = artifact.copy();
                result.set(ModDataComponents.RARITY, rarities[index + 1]);
                add(
                    recipes,
                    "artifact_upgrade/" + safePath(BuiltInRegistries.ITEM.getKey(item)) + "/" + rarities[index].name().toLowerCase(),
                    artifact,
                    new ItemStack(soulItems[index]),
                    result,
                    0
                );
            }
        }
    }

    private static void addRubyWeaponRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        for (Item item : items) {
            ItemStack weapon = new ItemStack(item);
            if (!BlacksmithMenu.isRubyCapableWeapon(weapon)) {
                continue;
            }
            Item rubyWeapon = BlacksmithMenu.getRubyWeapon(item);
            if (rubyWeapon == null) {
                continue;
            }

            ItemStack rubies = new ItemStack(ModItems.RUBY, 3);
            add(
                recipes,
                "ruby_weapon/" + safePath(BuiltInRegistries.ITEM.getKey(item)),
                weapon,
                rubies,
                new ItemStack(rubyWeapon),
                1500
            );
        }
    }

    private static void addIceRuneRecipes(List<ForgeDisplayRecipe> recipes, List<Item> items) {
        for (Item item : items) {
            ItemStack weapon = new ItemStack(item);
            if (!BlacksmithMenu.isWeapon(weapon) || weapon.getOrDefault(ModDataComponents.ICE_IMBUED, false)) {
                continue;
            }

            ItemStack result = weapon.copy();
            result.set(ModDataComponents.ICE_IMBUED, true);
            add(
                recipes,
                "ice_rune/" + safePath(BuiltInRegistries.ITEM.getKey(item)),
                weapon,
                new ItemStack(ModItems.ICE_RUNE),
                result,
                0
            );
        }
    }

    private static void add(
        List<ForgeDisplayRecipe> recipes,
        String path,
        ItemStack firstInput,
        ItemStack secondInput,
        ItemStack output,
        int bankCost
    ) {
        recipes.add(new ForgeDisplayRecipe(
            Identifier.fromNamespaceAndPath("rpg-perfection", path),
            firstInput.copy(),
            secondInput.copy(),
            output.copy(),
            bankCost
        ));
    }

    private static String safePath(Identifier id) {
        return id.getNamespace() + "_" + id.getPath().replace('/', '_');
    }
}
