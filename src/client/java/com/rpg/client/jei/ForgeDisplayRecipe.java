package com.rpg.client.jei;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public record ForgeDisplayRecipe(
    Identifier id,
    ItemStack firstInput,
    ItemStack secondInput,
    ItemStack output,
    int bankCost
) {}
