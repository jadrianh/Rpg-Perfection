package com.rpg.item;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class TotemOfKeepingItem extends Item implements ArtifactItem {

    public TotemOfKeepingItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Component.translatable(this.getDescriptionId()).withColor(rarity.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.SPECIAL);
        return Optional.of(new ArtifactTooltipData(
            rarity,
            "Protección contra la muerte y teletransporte seguro",
            0
        ));
    }

    /**
     * Busca y consume un Totem of Keeping en cualquier ranura del inventario del jugador o en sus artefactos.
     * @param player Jugador que está sufriendo daño letal.
     * @return true si se encontró y consumió el tótem, false en caso contrario.
     */
    public static boolean tryConsume(ServerPlayer player) {
        if (player == null) return false;

        // 1. Revisar ranuras de artefactos primero
        if (player instanceof IArtifactHolder holder) {
            var artifactInv = holder.rpg$getArtifactInventory();
            if (artifactInv != null) {
                for (int i = 0; i < artifactInv.getContainerSize(); i++) {
                    ItemStack stack = artifactInv.getItem(i);
                    if (!stack.isEmpty() && stack.is(RpgItems.TOTEM_OF_KEEPING)) {
                        stack.shrink(1);
                        return true;
                    }
                }
            }
        }

        // 2. Revisar inventario normal de jugador
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(RpgItems.TOTEM_OF_KEEPING)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}
