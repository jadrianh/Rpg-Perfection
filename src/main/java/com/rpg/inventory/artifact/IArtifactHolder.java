package com.rpg.inventory.artifact;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.Set;

public interface IArtifactHolder {
    ArtifactInventory rpg$getArtifactInventory();

    default ItemStack rpg$getEquippedBackpack() {
        ArtifactInventory inv = rpg$getArtifactInventory();
        return inv != null ? inv.getBackpack() : ItemStack.EMPTY;
    }

    default Set<Identifier> rpg$getUnlockedCosmetics() {
        return Collections.emptySet();
    }

    default boolean rpg$isCosmeticUnlocked(Identifier cosmetic) {
        return false;
    }

    default void rpg$unlockCosmetic(Identifier cosmetic) {
    }

    default int rpg$getCosmeticProgress(Identifier cosmetic) {
        return 0;
    }

    default void rpg$setCosmeticProgress(Identifier cosmetic, int value) {
    }

    default void rpg$addCosmeticProgress(Identifier cosmetic, int amount) {
    }

    default java.util.Map<Identifier, Integer> rpg$getAllCosmeticProgress() {
        return Collections.emptyMap();
    }

    default void rpg$copyCosmeticsFrom(IArtifactHolder other) {
        if (other == null) return;
        for (Identifier id : other.rpg$getUnlockedCosmetics()) {
            rpg$unlockCosmetic(id);
        }
        for (java.util.Map.Entry<Identifier, Integer> entry : other.rpg$getAllCosmeticProgress().entrySet()) {
            rpg$setCosmeticProgress(entry.getKey(), entry.getValue());
        }
    }
}
