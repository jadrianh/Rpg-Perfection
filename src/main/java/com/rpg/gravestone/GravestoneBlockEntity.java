package com.rpg.gravestone;

import com.rpg.RpgPerfection;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import com.rpg.equipment.preset.PresetData;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GravestoneBlockEntity extends BlockEntity {

    private final NonNullList<ItemStack> items = NonNullList.withSize(41, ItemStack.EMPTY);
    private final List<PresetSnapshot> presetSnapshots = new ArrayList<>();
    private ItemStack storedBackpack = ItemStack.EMPTY;
    private int activePresetIndex = 0;
    private UUID ownerUuid = null;
    private String ownerName = "Jugador";
    private int storedExp = 0;
    private long deathTime = 0L;
    private String deathDimension = "minecraft:overworld";

    public GravestoneBlockEntity(BlockPos pos, BlockState blockState) {
        super(RpgPerfection.GRAVESTONE_BLOCK_ENTITY, pos, blockState);
        for (int i = 0; i < EquipmentPresetManager.PRESET_COUNT; i++) {
            this.presetSnapshots.add(new PresetSnapshot());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String uuidStr = input.getStringOr("owner_uuid", "");
        if (!uuidStr.isBlank()) {
            try {
                this.ownerUuid = UUID.fromString(uuidStr);
            } catch (Exception ignored) {}
        }
        this.ownerName = input.getStringOr("owner_name", "Jugador");
        this.storedExp = input.getIntOr("stored_exp", 0);
        this.deathTime = input.getLongOr("death_time", 0L);
        this.deathDimension = input.getStringOr("death_dimension", "minecraft:overworld");
        java.util.Collections.fill(this.items, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);

        ValueInput equipmentInput = input.childOrEmpty("RpgEquipmentData");
        this.activePresetIndex = Math.clamp(equipmentInput.getIntOr("ActivePresetIndex", 0), 0, 2);
        this.storedBackpack = equipmentInput.read("StoredBackpack", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.presetSnapshots.clear();
        for (int i = 0; i < EquipmentPresetManager.PRESET_COUNT; i++) {
            PresetSnapshot snapshot = new PresetSnapshot();
            snapshot.load(equipmentInput.childOrEmpty("Preset_" + i));
            this.presetSnapshots.add(snapshot);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.ownerUuid != null) {
            output.putString("owner_uuid", this.ownerUuid.toString());
        }
        output.putString("owner_name", this.ownerName);
        output.putInt("stored_exp", this.storedExp);
        output.putLong("death_time", this.deathTime);
        output.putString("death_dimension", this.deathDimension);
        ContainerHelper.saveAllItems(output, this.items);

        ValueOutput equipmentOutput = output.child("RpgEquipmentData");
        equipmentOutput.putInt("ActivePresetIndex", this.activePresetIndex);
        if (!this.storedBackpack.isEmpty()) {
            equipmentOutput.store("StoredBackpack", ItemStack.CODEC, this.storedBackpack);
        }
        for (int i = 0; i < this.presetSnapshots.size(); i++) {
            ValueOutput presetOut = equipmentOutput.child("Preset_" + i);
            this.presetSnapshots.get(i).save(presetOut);
        }
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public void populateFromPlayer(ServerPlayer player) {
        EquipmentPresetManager presetManager = null;
        if (player instanceof IEquipmentPresetHolder holder) {
            presetManager = holder.rpg$getPresetManager();
        }
        int activeIndex = presetManager != null ? presetManager.getActivePresetIndex() : 0;
        this.populateFromPlayer(player, presetManager, activeIndex);
    }

    public void populateFromPlayer(ServerPlayer player, EquipmentPresetManager presetManager, int activeIndex) {
        var inv = player.getInventory();
        for (int i = 0; i < Math.min(this.items.size(), inv.getContainerSize()); i++) {
            // Evitar duplicar armadura viva en el inventario general de la tumba
            if (i >= 36 && i <= 39) {
                continue;
            }
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                this.items.set(i, stack.copy());
            }
        }

        this.activePresetIndex = Math.clamp(activeIndex, 0, EquipmentPresetManager.PRESET_COUNT - 1);
        if (player instanceof com.rpg.inventory.artifact.IArtifactHolder artifactHolder) {
            ArtifactInventory activeArtifacts = artifactHolder.rpg$getArtifactInventory();
            if (activeArtifacts != null) {
                this.storedBackpack = activeArtifacts.getBackpack().copy();
            }
        }
        this.presetSnapshots.clear();
        for (int i = 0; i < EquipmentPresetManager.PRESET_COUNT; i++) {
            PresetSnapshot snapshot = new PresetSnapshot();
            if (presetManager != null) {
                snapshot.copyFrom(presetManager.getPreset(i));
            }
            this.presetSnapshots.add(snapshot);
        }

        int totalExp = calculateTotalExperience(player.experienceLevel, player.experienceProgress, player.getXpNeededForNextLevel());
        if (totalExp <= 0 && player.totalExperience > 0) {
            totalExp = player.totalExperience;
        }
        this.storedExp = (int) Math.floor(totalExp * 0.75f);
        this.ownerUuid = player.getUUID();
        this.ownerName = player.getName().getString();
        this.deathTime = System.currentTimeMillis();
        this.deathDimension = player.level().dimension().identifier().toString();

        this.setChanged();
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public static int calculateTotalExperience(int level, float progress, int xpNeededForNext) {
        int pointsAtLevel;
        if (level <= 15) {
            pointsAtLevel = level * level + 6 * level;
        } else if (level <= 30) {
            pointsAtLevel = (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            pointsAtLevel = (int) (4.5 * level * level - 162.5 * level + 2220);
        }
        int currentLevelPoints = Math.round(progress * xpNeededForNext);
        return Math.max(0, pointsAtLevel + currentLevelPoints);
    }

    public void reclaim(ServerPlayer player, BlockPos pos) {
        var inv = player.getInventory();

        // 1. Reequipar inventario general (0..35 y 40)
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (stack.isEmpty()) continue;

            if (i < inv.getContainerSize() && inv.getItem(i).isEmpty()) {
                inv.setItem(i, stack);
            } else {
                if (!inv.add(stack)) {
                    player.drop(stack, false, Prediction.SERVER_ONLY);
                }
            }
        }
        this.items.clear();

        // 2. Reconstrucción de perfiles en el jugador
        EquipmentPresetManager presetManager = null;
        if (player instanceof IEquipmentPresetHolder holder) {
            presetManager = holder.rpg$getPresetManager();
        }
        ArtifactInventory activeArtifacts = null;
        if (player instanceof IArtifactHolder artifactHolder) {
            activeArtifacts = artifactHolder.rpg$getArtifactInventory();
        }

        if (presetManager != null && !this.presetSnapshots.isEmpty()) {
            presetManager.setActivePresetIndex(this.activePresetIndex);

            // Perfiles inactivos
            for (int i = 0; i < EquipmentPresetManager.PRESET_COUNT && i < this.presetSnapshots.size(); i++) {
                if (i != this.activePresetIndex) {
                    PresetSnapshot snapshot = this.presetSnapshots.get(i);
                    PresetData targetPreset = presetManager.getPreset(i);
                    snapshot.applyTo(targetPreset);
                }
            }

            // Perfil activo
            PresetSnapshot activeSnapshot = this.presetSnapshots.get(this.activePresetIndex);
            PresetData activePresetData = presetManager.getPreset(this.activePresetIndex);
            activeSnapshot.applyTo(activePresetData);

            // Restaura sus artefactos en el ArtifactInventory activo (0..3)
            if (activeArtifacts != null) {
                for (int slot = 0; slot < com.rpg.inventory.artifact.ArtifactInventory.ARTIFACT_SLOTS; slot++) {
                    ItemStack current = activeArtifacts.getItem(slot);
                    ItemStack restored = slot < activeSnapshot.getArtifactItems().size() ? activeSnapshot.getArtifactItems().get(slot) : ItemStack.EMPTY;
                    if (!current.isEmpty() && !restored.isEmpty()) {
                        if (!player.getInventory().add(current)) {
                            player.drop(current, false, Prediction.SERVER_ONLY);
                        }
                    }
                }
                for (int slot = 0; slot < com.rpg.inventory.artifact.ArtifactInventory.ARTIFACT_SLOTS; slot++) {
                    ItemStack artifactStack = slot < activeSnapshot.getArtifactItems().size() ? activeSnapshot.getArtifactItems().get(slot).copy() : ItemStack.EMPTY;
                    activeArtifacts.setItem(slot, artifactStack);
                }

                // Restaura la mochila global en su ranura BACK_SLOT
                if (!this.storedBackpack.isEmpty()) {
                    ItemStack currentBackpack = activeArtifacts.getBackpack();
                    if (!currentBackpack.isEmpty()) {
                        if (!player.getInventory().add(currentBackpack)) {
                            player.drop(currentBackpack, false, Prediction.SERVER_ONLY);
                        }
                    }
                    activeArtifacts.setItem(com.rpg.inventory.artifact.ArtifactInventory.BACK_SLOT, this.storedBackpack.copy());
                    this.storedBackpack = ItemStack.EMPTY;
                }
            }

            // Restaura las 4 piezas de armadura directamente en player.getInventory().armor
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                ItemStack currentArmor = player.getItemBySlot(slot);
                ItemStack restoredArmor = activeSnapshot.getArmor(slot);
                if (!currentArmor.isEmpty() && !restoredArmor.isEmpty()) {
                    if (!player.getInventory().add(currentArmor)) {
                        player.drop(currentArmor, false, Prediction.SERVER_ONLY);
                    }
                }
                player.setItemSlot(slot, restoredArmor);
            }
        }

        // 3. Sincronización de red
        if (presetManager != null) {
            presetManager.syncToClient(player);
        }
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
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != null && player.containerMenu != player.inventoryMenu) {
            player.containerMenu.broadcastChanges();
        }

        // 4. Restituir directamente el 75% de la experiencia al jugador
        if (this.storedExp > 0) {
            int awarded = this.storedExp;
            player.giveExperiencePoints(awarded);
            player.level().playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            this.storedExp = 0;
        }

        // 5. Purgar datos de la tumba
        this.clearPresets();
        this.setChanged();

        player.level().playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
        player.sendSystemMessage(Component.literal("§7Has recuperado todas tus pertenencias y el 75% de tu experiencia."));
    }

    public void dropAllToWorld(ServerLevel level, BlockPos pos) {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            }
        }
        this.items.clear();

        for (PresetSnapshot snapshot : this.presetSnapshots) {
            for (ItemStack armor : snapshot.getArmorItems()) {
                if (!armor.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, armor);
                }
            }
            for (ItemStack artifact : snapshot.getArtifactItems()) {
                if (!artifact.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, artifact);
                }
            }
            snapshot.clear();
        }

        if (!this.storedBackpack.isEmpty()) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.storedBackpack);
            this.storedBackpack = ItemStack.EMPTY;
        }

        if (this.storedExp > 0) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), this.storedExp);
            this.storedExp = 0;
        }
        this.setChanged();
    }

    public void clearPresets() {
        this.activePresetIndex = 0;
        for (PresetSnapshot snapshot : this.presetSnapshots) {
            snapshot.clear();
        }
    }

    public List<PresetSnapshot> getPresetSnapshots() {
        return this.presetSnapshots;
    }

    public int getActivePresetIndex() {
        return this.activePresetIndex;
    }

    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public String getOwnerName() {
        return this.ownerName;
    }

    public int getStoredExp() {
        return this.storedExp;
    }

    public long getDeathTime() {
        return this.deathTime;
    }

    public String getDeathDimension() {
        return this.deathDimension;
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
}
