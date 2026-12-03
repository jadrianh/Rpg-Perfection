package com.rpg.cooking.recipe;

import com.rpg.RpgPerfection;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public record GrillRecipeSyncPayload(List<Entry> recipes) implements CustomPacketPayload {
    public static final Type<GrillRecipeSyncPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sync_grill_recipes")
    );

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> ENTRIES_CODEC =
        ByteBufCodecs.<RegistryFriendlyByteBuf, Entry>list().apply(Entry.STREAM_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, GrillRecipeSyncPayload> CODEC = StreamCodec.composite(
        ENTRIES_CODEC,
        GrillRecipeSyncPayload::recipes,
        GrillRecipeSyncPayload::new
    );

    public GrillRecipeSyncPayload {
        recipes = List.copyOf(recipes);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registerServerSync() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            List<Entry> recipes = server.getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.value() instanceof GrillRecipe)
                .map(holder -> new Entry(holder.id().identifier(), (GrillRecipe) holder.value()))
                .toList();
            ServerPlayNetworking.send(player, new GrillRecipeSyncPayload(recipes));
        });
    }

    public record Entry(Identifier id, GrillRecipe recipe) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC,
            Entry::id,
            GrillRecipeSerializer.STREAM_CODEC,
            Entry::recipe,
            Entry::new
        );
    }
}
