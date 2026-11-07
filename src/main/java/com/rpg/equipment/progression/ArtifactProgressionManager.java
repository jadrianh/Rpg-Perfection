package com.rpg.equipment.progression;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import com.rpg.equipment.preset.PresetData;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModSoundEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArtifactProgressionManager {

    public static final int MAX_LEVEL = 3;

    /**
     * Calcula la experiencia requerida para ascender al siguiente nivel según la rareza del artefacto.
     * Nivel 1 -> 2:
     *   Common: 1,500 XP
     *   Rare: 2,500 XP
     *   Special: 3,500 XP
     * Nivel 2 -> 3:
     *   Common: 7,500 XP
     *   Rare: 10,000 XP
     *   Special: 12,500 XP
     */
    public static int getXpRequiredForNextLevel(int currentLevel, ArtifactRarity rarity) {
        if (rarity == null) {
            rarity = ArtifactRarity.RARE;
        }
        if (currentLevel == 1) {
            return switch (rarity) {
                case COMMON -> 1500;
                case RARE -> 2500;
                case SPECIAL -> 3500;
                case UNIQUE -> 5000;
            };
        } else if (currentLevel == 2) {
            return switch (rarity) {
                case COMMON -> 7500;
                case RARE -> 10000;
                case SPECIAL -> 12500;
                case UNIQUE -> 15000;
            };
        }
        return Integer.MAX_VALUE;
    }

    /**
     * Distribuye la experiencia recolectada entre los artefactos equipados en el perfil ACTIVO.
     * Cero retención sobre la barra de experiencia vainilla del jugador.
     */
    public static void distributeXpToActiveArtifacts(ServerPlayer player, int xp) {
        if (player == null || xp <= 0) {
            return;
        }

        if (!(player instanceof IEquipmentPresetHolder presetHolder) || !(player instanceof IArtifactHolder artifactHolder)) {
            return;
        }

        EquipmentPresetManager presetManager = presetHolder.rpg$getPresetManager();
        if (presetManager == null) {
            return;
        }

        ArtifactInventory inventory = artifactHolder.rpg$getArtifactInventory();
        if (inventory == null) {
            return;
        }

        boolean anyModified = false;
        boolean anyLeveledUp = false;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ArtifactItem) || stack.getItem() instanceof com.rpg.item.BackpackItem) {
                continue;
            }

            int currentLevel = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
            if (currentLevel >= MAX_LEVEL) {
                continue; // Artefacto al nivel máximo descarta cualquier ganancia de XP
            }

            ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
            int currentXp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
            int newXp = currentXp + xp;
            boolean stackLeveledUp = false;

            while (currentLevel < MAX_LEVEL) {
                int requiredXp = getXpRequiredForNextLevel(currentLevel, rarity);
                if (newXp >= requiredXp) {
                    newXp -= requiredXp;
                    currentLevel++;
                    stackLeveledUp = true;
                } else {
                    break;
                }
            }

            if (currentLevel >= MAX_LEVEL) {
                currentLevel = MAX_LEVEL;
                newXp = 0;
            }

            stack.set(ModDataComponents.ARTIFACT_LEVEL, currentLevel);
            stack.set(ModDataComponents.ARTIFACT_XP, newXp);
            anyModified = true;

            if (stackLeveledUp) {
                anyLeveledUp = true;
            }
        }

        if (anyModified) {
            inventory.setChanged();
            PresetData activePreset = presetManager.getActivePreset();
            if (activePreset != null) {
                activePreset.getArtifacts().copyFrom(inventory);
            }

            // Sincronizar columna de artefactos activos con el cliente
            List<ItemStack> artifactStacks = new ArrayList<>();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                artifactStacks.add(inventory.getItem(i).copy());
            }
            ServerPlayNetworking.send(player, new Payloads.SyncArtifactInventoryPayload(artifactStacks));
        }

        if (anyLeveledUp) {
            // Feedback auditivo: sonido de subida de nivel
            player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSoundEvents.ARTIFACT_LEVEL_UP,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
            );

            // Feedback visual: partículas de felicidad de aldeano en el servidor
            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    player.getX(),
                    player.getY() + 1.0,
                    player.getZ(),
                    16,
                    0.5,
                    0.5,
                    0.5,
                    0.15
                );
            }
        }
    }
}
