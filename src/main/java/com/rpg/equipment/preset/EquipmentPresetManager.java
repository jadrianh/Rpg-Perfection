package com.rpg.equipment.preset;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import com.rpg.network.payload.SyncPresetDataS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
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
    public static final int RECOVERY_RATE_LIMIT_TICKS = 20;

    /**
     * Motivo del resultado de un intento de cambio de preset.
     * El orden forma parte del protocolo de red: no reordenar.
     */
    public enum SwitchResult {
        SUCCESS,
        SAME_INDEX,
        INVALID_INDEX,
        COMBAT_LOCKED,
        COOLDOWN,
        INVENTORY_FULL
    }

    /**
     * Resultado de una recuperación (tecla o comando).
     */
    public record RecoveryResult(
        boolean cursorMoved,
        boolean cursorBlocked,
        boolean combatCleared,
        boolean combatBlocked,
        boolean cooldownCleared,
        boolean rateLimited
    ) {}

    private final PresetData[] presets = new PresetData[PRESET_COUNT];
    private int activePresetIndex = 0;
    private int switchCooldownTicks = 0;
    private int combatLockTicks = 0;
    private long lastCombatDamageTick = Long.MIN_VALUE;
    private long lastRecoveryTick = Long.MIN_VALUE;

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

    /**
     * Arma el candado de combate y registra el tick del último daño real.
     * Solo debe invocarse con daño de combate (atacante vivo o proyectil con dueño).
     */
    public void markCombatDamage(Player player) {
        this.combatLockTicks = COMBAT_LOCK_DEFAULT;
        this.lastCombatDamageTick = player.level().getGameTime();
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

    public SwitchResult switchPreset(ServerPlayer player, int targetIndex) {
        return this.switchPreset(player, targetIndex, false);
    }

    /**
     * @param force {@code true} solo para el comando de operador: ignora el candado
     *              de combate y el enfriamiento, pero mantiene la devolución segura
     *              del cursor y las comprobaciones de espacio.
     */
    public SwitchResult switchPreset(ServerPlayer player, int targetIndex, boolean force) {
        if (targetIndex < 0 || targetIndex >= PRESET_COUNT) {
            return SwitchResult.INVALID_INDEX;
        }
        if (targetIndex == this.activePresetIndex) {
            return SwitchResult.SAME_INDEX;
        }
        if (!force && this.combatLockTicks > 0) {
            return SwitchResult.COMBAT_LOCKED;
        }
        if (!force && this.switchCooldownTicks > 0) {
            return SwitchResult.COOLDOWN;
        }

        // El cursor con objetos ya no bloquea el cambio: se intenta devolver al inventario.
        // Si no cabe completo, se conserva el remanente en el cursor y se rechaza sin dupe ni pérdida.
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty()) {
            if (player.hasInfiniteMaterials() && !canStoreAtLeastOne(player, carried)) {
                // En creativo, Inventory.add puede vaciar la pila de un objeto dañado
                // cuando no cabe nada; evitar la pérdida comprobando antes el espacio.
                return SwitchResult.INVENTORY_FULL;
            }
            player.getInventory().add(carried);
            player.containerMenu.broadcastChanges();
            if (!carried.isEmpty()) {
                return SwitchResult.INVENTORY_FULL;
            }
            player.containerMenu.setCarried(ItemStack.EMPTY);
            player.containerMenu.broadcastChanges();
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
            syncArtifacts(player);
        }

        player.inventoryMenu.sendAllDataToRemote();
        if (player.containerMenu != null && player.containerMenu != player.inventoryMenu) {
            player.containerMenu.sendAllDataToRemote();
        }
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();

        return SwitchResult.SUCCESS;
    }

    /**
     * Comprueba si al menos parte de la pila puede entrar en el inventario.
     * Evita el comportamiento de creativo de {@code Inventory.add}, que puede vaciar
     * la pila de un objeto dañado cuando no cabe nada (riesgo de pérdida del cursor).
     */
    private static boolean canStoreAtLeastOne(ServerPlayer player, ItemStack stack) {
        return player.getInventory().getFreeSlot() != -1
            || player.getInventory().getSlotWithRemainingSpace(stack) != -1;
    }

    private static void syncArtifacts(ServerPlayer player) {
        if (player instanceof IArtifactHolder holder) {
            ArtifactInventory inventory = holder.rpg$getArtifactInventory();
            List<ItemStack> artifactStacks = new ArrayList<>();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                artifactStacks.add(inventory.getItem(i).copy());
            }
            ServerPlayNetworking.send(player, new Payloads.SyncArtifactInventoryPayload(artifactStacks));
        }
    }

    /**
     * Recuperación segura del sistema de presets.
     *
     * @param force si es {@code true} (comando de operador) limpia el candado de combate
     *              aunque haya daño reciente; si es {@code false} (tecla del jugador)
     *              respeta el combate real.
     */
    public RecoveryResult recover(ServerPlayer player, boolean force) {
        return this.recover(player, force, false);
    }

    /**
     * @param bypassRateLimit {@code true} para acciones administrativas (comando de operador),
     *                        que no deben quedar bloqueadas por el límite de la tecla.
     */
    public RecoveryResult recover(ServerPlayer player, boolean force, boolean bypassRateLimit) {
        long now = player.level().getGameTime();
        if (!bypassRateLimit && !force && this.lastRecoveryTick != Long.MIN_VALUE
            && now - this.lastRecoveryTick < RECOVERY_RATE_LIMIT_TICKS) {
            return new RecoveryResult(false, false, false, false, false, true);
        }
        this.lastRecoveryTick = now;

        boolean cursorMoved = false;
        boolean cursorBlocked = false;
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty()) {
            if (player.hasInfiniteMaterials() && !canStoreAtLeastOne(player, carried)) {
                cursorBlocked = true;
            } else {
                player.getInventory().add(carried);
                if (!carried.isEmpty()) {
                    cursorBlocked = true;
                } else {
                    player.containerMenu.setCarried(ItemStack.EMPTY);
                    cursorMoved = true;
                }
            }
        }

        boolean combatCleared = false;
        boolean combatBlocked = false;
        if (this.combatLockTicks > 0) {
            boolean noRecentCombat = this.lastCombatDamageTick == Long.MIN_VALUE
                || now - this.lastCombatDamageTick >= COMBAT_LOCK_DEFAULT;
            if (force || noRecentCombat) {
                this.combatLockTicks = 0;
                combatCleared = true;
            } else {
                combatBlocked = true;
            }
        }

        boolean cooldownCleared = this.switchCooldownTicks > 0;
        this.switchCooldownTicks = 0;

        player.inventoryMenu.sendAllDataToRemote();
        if (player.containerMenu != player.inventoryMenu) {
            player.containerMenu.sendAllDataToRemote();
        }
        player.containerMenu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        syncArtifacts(player);
        syncToClient(player);

        return new RecoveryResult(cursorMoved, cursorBlocked, combatCleared, combatBlocked, cooldownCleared, false);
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
