package com.rpg.client.jei;

import com.rpg.cooking.recipe.GrillRecipeSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class GrillRecipeClientCache {
    private static final List<Consumer<List<GrillDisplayRecipe>>> LISTENERS = new CopyOnWriteArrayList<>();
    private static volatile List<GrillDisplayRecipe> recipes = List.of();

    private GrillRecipeClientCache() {}

    public static void registerReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(GrillRecipeSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> setRecipes(toDisplayRecipes(payload)))
        );
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
            client.execute(() -> setRecipes(List.of()))
        );
    }

    public static List<GrillDisplayRecipe> getRecipes() {
        return recipes;
    }

    public static void addListener(Consumer<List<GrillDisplayRecipe>> listener) {
        LISTENERS.add(listener);
        listener.accept(recipes);
    }

    public static void removeListener(Consumer<List<GrillDisplayRecipe>> listener) {
        LISTENERS.remove(listener);
    }

    private static List<GrillDisplayRecipe> toDisplayRecipes(GrillRecipeSyncPayload payload) {
        return payload.recipes().stream()
            .map(entry -> new GrillDisplayRecipe(entry.id(), entry.recipe()))
            .toList();
    }

    private static void setRecipes(List<GrillDisplayRecipe> newRecipes) {
        recipes = List.copyOf(newRecipes);
        for (Consumer<List<GrillDisplayRecipe>> listener : LISTENERS) {
            listener.accept(recipes);
        }
    }
}
