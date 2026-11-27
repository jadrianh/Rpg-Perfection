package com.rpg.cooking.recipe;

import com.rpg.registry.ModRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public record GrillRecipe(
    List<Ingredient> ingredients,
    ItemStackTemplate result,
    Optional<ItemStackTemplate> specialResult,
    int cookingTime
) implements Recipe<GrillRecipeInput> {

    public GrillRecipe(List<Ingredient> ingredients, ItemStackTemplate result, Optional<ItemStackTemplate> specialResult, int cookingTime) {
        this.ingredients = ingredients;
        this.result = result;
        this.specialResult = specialResult;
        this.cookingTime = cookingTime > 0 ? cookingTime : 200;
    }

    public boolean hasSpecialResult() {
        return specialResult.isPresent();
    }

    @Override
    public boolean matches(GrillRecipeInput input, Level level) {
        if (this.ingredients.size() != 3) {
            return false;
        }
        ItemStack item0 = input.getItem(0);
        ItemStack item1 = input.getItem(1);
        ItemStack item2 = input.getItem(2);

        if (item0.isEmpty() || item1.isEmpty() || item2.isEmpty()) {
            return false;
        }

        ItemStack[] items = new ItemStack[]{item0, item1, item2};
        int[][] permutations = {
            {0, 1, 2}, {0, 2, 1},
            {1, 0, 2}, {1, 2, 0},
            {2, 0, 1}, {2, 1, 0}
        };

        for (int[] p : permutations) {
            if (this.ingredients.get(0).test(items[p[0]]) &&
                this.ingredients.get(1).test(items[p[1]]) &&
                this.ingredients.get(2).test(items[p[2]])) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(GrillRecipeInput input) {
        return this.result.create();
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<? extends Recipe<GrillRecipeInput>> getSerializer() {
        return ModRecipeTypes.GRILL_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<GrillRecipeInput>> getType() {
        return ModRecipeTypes.GRILL_TYPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CAMPFIRE;
    }
}
