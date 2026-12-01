package com.rpg.equipment.preset;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import com.rpg.network.payload.SyncPresetDataS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class EquipmentPresetManager {

    public static final int PRESET_COUNT = 3;
    public static final int SWITCH_COOLDOWN_DEFAULT = 4;
    public static final int COMBAT_LOCK_DEFAULT = 60;

    private final PresetData[] presets = new PresetData[PRESET_COUNT];
    private int activePresetIndex = 0;
    private int switchCooldownTicks = 0;
    private int combatLockTicks = 0;

    public EquipmentPresetManager(Player player) {
        for (int i = 0; i < PRESET_COUNT; i++) {
            this.presets[i] = new PresetData(player);
        }
    }

    public int getActivePresetIndex() {
        return this.activePresetIndex;
    }

    public void setActivePresetIndex(int index) {
        this.activePresetIndex = Math.clamp(index, 0, PRESET_COUNT - 1);
    }

    public void clearAllPresets() {
        for (int i = 0; i < PRESET_COUNT; i++) {
            this.presets[i].clear();
        }
    }

    public int getSwitchCooldownTicks() {
        return this.switchCooldownTicks;
    }

    public int getCombatLockTicks() {
        return this.combatLockTicks;
    }

    public void setCombatLockTicks(int ticks) {
        this.combatLockTicks = Math.clamp(ticks, 0, COMBAT_LOCK_DEFAULT);
    }

    public PresetData getPreset(int index) {
        if (index < 0 || index >= PRESET_COUNT) {
            return this.presets[0];
        }
        return this.presets[index];
    }

    public PresetData getActivePreset() {
        return this.presets[this.activePresetIndex];
    }

    public boolean canSwitch() {
        return this.switchCooldownTicks <= 0 && this.combatLockTicks <= 0;
    }

    public boolean switchPreset(ServerPlayer player, int targetIndex) {
        if (targetIndex < 0 || targetIndex >= PRESET_COUNT) {
            return false;
        }
        if (targetIndex == this.activePresetIndex) {
            return false;
        }
        if (!this.canSwitch()) {
            String messageKey = this.combatLockTicks > 0
                ? "rpg.preset.switch.blocked_combat"
                : "rpg.preset.switch.blocked_cooldown";
            player.sendSystemMessage(Component.translatable(messageKey).withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!player.containerMenu.getCarried().isEmpty()) {
            player.sendSystemMessage(
                Component.translatable("rpg.preset.switch.blocked_cursor").withStyle(ChatFormatting.RED),
                true
            );
            return false;
        }

        // 1. Guardar armadura y todos los artefactos/accesorios actuales (incluyendo BACK_SLOT) en el preset saliente
        PresetData outgoingPreset = this.presets[this.activePresetIndex];
        outgoingPreset.setArmor(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD));
        outgoingPreset.setArmor(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST));
        outgoingPreset.setArmor(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS));
        outgoingPreset.setArmor(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET));

        ArtifactInventory activeArtifacts = null;
        if (player instanceof IArtifactHolder holder) {
            activeArtifacts = holder.rpg$getArtifactInventory();
            com.rpg.inventory.satchel.SatchelData satchelData = com.rpg.inventory.satchel.SatchelData.get(player);
            if (satchelData != null) {
                ItemStack backStack = activeArtifacts.getItem(ArtifactInventory.BACK_SLOT);
                if (!backStack.isEmpty() && backStack.getItem() instanceof com.rpg.item.SatchelItem) {
                    satchelData.getSatchelInventory().saveToSatchelStack(backStack);
                }
            }
            for (int i = 0; i < ArtifactInventory.TOTAL_SLOTS; i++) {
                outgoingPreset.getArtifacts().setItem(i, activeArtifacts.getItem(i).copy());
            }
        }

        // 2. Desactivar modificadores de atributos del perfil saliente y vaciar temporalmente ranuras activas
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);

        // 3. Actualizar índice activo al nuevo preset
        this.activePresetIndex = targetIndex;
        PresetData incomingPreset = this.presets[this.activePresetIndex];

        // 4. Cargar la armadura del nuevo preset en el jugador
        player.setItemSlot(EquipmentSlot.HEAD, incomingPreset.getArmor(EquipmentSlot.HEAD));
        player.setItemSlot(EquipmentSlot.CHEST, incomingPreset.getArmor(EquipmentSlot.CHEST));
        player.setItemSlot(EquipmentSlot.LEGS, incomingPreset.getArmor(EquipmentSlot.LEGS));
        player.setItemSlot(EquipmentSlot.FEET, incomingPreset.getArmor(EquipmentSlot.FEET));

        // 5. Cargar todos los artefactos y accesorio de espalda del nuevo preset
        if (activeArtifacts != null) {
            for (int i = 0; i < ArtifactInventory.TOTAL_SLOTS; i++) {
                activeArtifacts.setItem(i, incomingPreset.getArtifacts().getItem(i).copy());
            }
            com.rpg.inventory.satchel.SatchelData satchelData = com.rpg.inventory.satchel.SatchelData.get(player);
            if (satchelData != null) {
                ServerPlayNetworking.send(player, new com.rpg.network.payload.SatchelStatusS2CPayload(satchelData.isActive(), satchelData.getHotbarOffset()));
            }
        }

        // 6. Iniciar enfriamiento y notificar al cliente
        this.switchCooldownTicks = SWITCH_COOLDOWN_DEFAULT;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.PLAYERS, 1.0f, 1.0f);

        this.syncToClient(player);

        // Sincronizar columna lateral de artefactos con el cliente
        if (activeArtifacts != null) {
            List<ItemStack> artifactStacks = new ArrayList<>();
            for (int i = 0; i < activeArtifacts.getContainerSize(); i++) {
                artifactStacks.add(activeArtifacts.getItem(i).copy());
            }
            ServerPlayNetworking.send(player, new Payloads.SyncArtifactInventoryPayload(artifactStacks));
        }

        player.inventoryMenu.sendAllDataToRemote();
        if (player.containerMenu != null && player.containerMenu != player.inventoryMenu) {
            player.containerMenu.sendAllDataToRemote();
        }
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();

        return true;
    }

    public void tick(Player player) {
        boolean wasBlocked = !this.canSwitch();
        if (this.switchCooldownTicks > 0) {
            this.switchCooldownTicks--;
        }
        if (this.combatLockTicks > 0) {
            this.combatLockTicks--;
        }
        if (wasBlocked && this.canSwitch() && player instanceof ServerPlayer serverPlayer) {
            this.syncToClient(serverPlayer);
        }
    }

    public void syncToClient(ServerPlayer player) {
        ServerPlayNetworking.send(player, new SyncPresetDataS2CPayload(
            this.activePresetIndex,
            this.switchCooldownTicks,
            this.combatLockTicks
        ));
    }

    public void save(ValueOutput output, Player player) {
        // Asegurar que el preset activo refleje el equipo actual antes de serializar
        PresetData activePreset = this.presets[this.activePresetIndex];
        activePreset.setArmor(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD));
        activePreset.setArmor(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST));
        activePreset.setArmor(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS));
        activePreset.setArmor(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET));
        if (player instanceof IArtifactHolder holder) {
            ArtifactInventory activeArtifacts = holder.rpg$getArtifactInventory();
            com.rpg.inventory.satchel.SatchelData satchelData = com.rpg.inventory.satchel.SatchelData.get(player);
            if (satchelData != null) {
                ItemStack backStack = activeArtifacts.getItem(ArtifactInventory.BACK_SLOT);
                if (!backStack.isEmpty() && backStack.getItem() instanceof com.rpg.item.SatchelItem) {
                    satchelData.getSatchelInventory().saveToSatchelStack(backStack);
                }
            }
            for (int i = 0; i < ArtifactInventory.TOTAL_SLOTS; i++) {
                activePreset.getArtifacts().setItem(i, activeArtifacts.getItem(i).copy());
            }
        }

        output.putInt("ActivePresetIndex", this.activePresetIndex);

        for (int i = 0; i < PRESET_COUNT; i++) {
            ValueOutput childOutput = output.child("Preset_" + i);
            this.presets[i].save(childOutput);
        }
    }

    public void load(ValueInput input) {
        this.activePresetIndex = Math.clamp(input.getIntOr("ActivePresetIndex", 0), 0, PRESET_COUNT - 1);
        this.switchCooldownTicks = 0;
        this.combatLockTicks = 0;

        for (int i = 0; i < PRESET_COUNT; i++) {
            ValueInput childInput = input.childOrEmpty("Preset_" + i);
            this.presets[i].load(childInput);
        }
    }

    public void copyFrom(EquipmentPresetManager other) {
        if (other == null) return;
        this.activePresetIndex = other.activePresetIndex;
        this.switchCooldownTicks = 0;
        this.combatLockTicks = 0;
        for (int i = 0; i < PRESET_COUNT; i++) {
            this.presets[i].copyFrom(other.presets[i]);
        }
    }
}
