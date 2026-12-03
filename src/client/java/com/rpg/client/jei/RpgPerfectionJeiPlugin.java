package com.rpg.client.jei;

import com.rpg.RpgPerfection;
import com.rpg.registry.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

@JeiPlugin
public final class RpgPerfectionJeiPlugin implements IModPlugin {
    private static final Identifier PLUGIN_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jei_plugin");
    private final Consumer<List<GrillDisplayRecipe>> grillRecipeListener = this::updateGrillRecipes;
    private Map<Identifier, GrillDisplayRecipe> registeredGrillRecipes = Map.of();
    private IJeiRuntime runtime;
    private boolean listenerRegistered;

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
            new BlacksmithForgeCategory(guiHelper),
            new GrillRecipeCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BlacksmithForgeCategory.RECIPE_TYPE, ForgeRecipeCatalog.create());
        List<GrillDisplayRecipe> grillRecipes = GrillRecipeClientCache.getRecipes();
        registration.addRecipes(GrillRecipeCategory.RECIPE_TYPE, grillRecipes);
        this.registeredGrillRecipes = indexById(grillRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(GrillRecipeCategory.RECIPE_TYPE, ModBlocks.GRILL);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
            com.rpg.client.ui.blacksmith.BlacksmithScreen.class,
            102,
            42,
            28,
            24,
            BlacksmithForgeCategory.RECIPE_TYPE
        );
        registration.addRecipeClickArea(
            com.rpg.client.ui.cooking.GrillScreen.class,
            89,
            35,
            24,
            16,
            GrillRecipeCategory.RECIPE_TYPE
        );
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        if (!this.listenerRegistered) {
            GrillRecipeClientCache.addListener(this.grillRecipeListener);
            this.listenerRegistered = true;
        }
        this.updateGrillRecipes(GrillRecipeClientCache.getRecipes());
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
        this.registeredGrillRecipes = Map.of();
        if (this.listenerRegistered) {
            GrillRecipeClientCache.removeListener(this.grillRecipeListener);
            this.listenerRegistered = false;
        }
    }

    private void updateGrillRecipes(List<GrillDisplayRecipe> recipes) {
        IJeiRuntime activeRuntime = this.runtime;
        if (activeRuntime == null) {
            return;
        }

        Map<Identifier, GrillDisplayRecipe> nextRecipes = indexById(recipes);
        if (nextRecipes.equals(this.registeredGrillRecipes)) {
            return;
        }
        if (!this.registeredGrillRecipes.isEmpty()) {
            activeRuntime.getRecipeManager().hideRecipes(
                GrillRecipeCategory.RECIPE_TYPE,
                List.copyOf(this.registeredGrillRecipes.values())
            );
        }
        if (!nextRecipes.isEmpty()) {
            activeRuntime.getRecipeManager().addRecipes(
                GrillRecipeCategory.RECIPE_TYPE,
                List.copyOf(nextRecipes.values())
            );
        }
        this.registeredGrillRecipes = nextRecipes;
    }

    private static Map<Identifier, GrillDisplayRecipe> indexById(List<GrillDisplayRecipe> recipes) {
        Map<Identifier, GrillDisplayRecipe> indexed = new LinkedHashMap<>();
        for (GrillDisplayRecipe recipe : recipes) {
            indexed.put(recipe.id(), recipe);
        }
        return Map.copyOf(indexed);
    }
}
