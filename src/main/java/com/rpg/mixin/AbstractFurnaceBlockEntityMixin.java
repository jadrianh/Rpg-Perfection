package com.rpg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
    private static final java.util.Map<Recipe<?>, Boolean> FOOD_CACHE = new java.util.WeakHashMap<>();

    @SuppressWarnings("unchecked")
    @Redirect(
        method = "serverTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;"
        )
    )
    private static Optional<RecipeHolder<?>> filterFoodForRegularFurnace(
        RecipeManager.CachedCheck instance,
        RecipeInput input,
        ServerLevel level,
        ServerLevel levelParam,
        BlockPos pos,
        BlockState state,
        AbstractFurnaceBlockEntity blockEntity
    ) {
        Optional<RecipeHolder<?>> recipe = instance.getRecipeFor(input, level);
        if (recipe.isPresent() && (blockEntity instanceof FurnaceBlockEntity)) {
            Recipe<RecipeInput> recipeVal = (Recipe<RecipeInput>) recipe.get().value();
            Boolean isFood = FOOD_CACHE.get(recipeVal);
            if (isFood == null) {
                isFood = recipeVal.assemble(input).has(DataComponents.FOOD);
                FOOD_CACHE.put(recipeVal, isFood);
            }
            if (isFood) {
                return Optional.empty();
            }
        }
        return recipe;
    }
}
