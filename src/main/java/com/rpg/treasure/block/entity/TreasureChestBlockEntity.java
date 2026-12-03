package com.rpg.treasure.block.entity;

import com.rpg.registry.ModBlockEntities;
import com.rpg.treasure.TreasureChestBiomeLoot;
import com.rpg.treasure.TreasureChestVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * BlockEntity del cofre de tesoro instanciado por jugador y con expiración basada en gameTime.
 */
public class TreasureChestBlockEntity extends BlockEntity {

    @FunctionalInterface
    public interface ClientParticleCallback {
        void emit(Level level, BlockPos pos, BlockState state, TreasureChestBlockEntity be, RandomSource random);
    }

    public static @Nullable ClientParticleCallback clientAmbientParticleCallback;

    private final Set<UUID> openedByPlayers = new HashSet<>();
    private long expiresAtGameTime = -1L;
    private boolean naturalSpawn = false;
    private @Nullable ResourceKey<LootTable> customLootTable;

    public TreasureChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TREASURE_CHEST_BLOCK_ENTITY, pos, state);
    }

    public boolean hasPlayerOpened(UUID playerUuid) {
        return this.openedByPlayers.contains(playerUuid);
    }

    public void markPlayerOpened(UUID playerUuid) {
        if (this.openedByPlayers.add(playerUuid)) {
            this.setChanged();
        }
    }

    public void markOpenedOnClient(UUID playerUuid) {
        this.openedByPlayers.add(playerUuid);
    }

    public Set<UUID> getOpenedByPlayers() {
        return Collections.unmodifiableSet(this.openedByPlayers);
    }

    public long getExpiresAtGameTime() {
        return this.expiresAtGameTime;
    }

    public void setExpiresAtGameTime(long expiresAtGameTime) {
        this.expiresAtGameTime = expiresAtGameTime;
        this.setChanged();
    }

    public boolean isExpired(long currentGameTime) {
        return this.expiresAtGameTime > 0L && currentGameTime >= this.expiresAtGameTime;
    }

    public boolean isNaturalSpawn() {
        return this.naturalSpawn;
    }

    public void setNaturalSpawn(boolean naturalSpawn) {
        this.naturalSpawn = naturalSpawn;
        this.setChanged();
    }

    public @Nullable ResourceKey<LootTable> getCustomLootTable() {
        return this.customLootTable;
    }

    public void setCustomLootTable(@Nullable ResourceKey<LootTable> customLootTable) {
        this.customLootTable = customLootTable;
        this.setChanged();
    }

    public ResourceKey<LootTable> getEffectiveLootTable(TreasureChestVariant variant) {
        return this.customLootTable != null ? this.customLootTable : variant.getLootTable();
    }

    public ResourceKey<LootTable> getEffectiveLootTable(TreasureChestVariant variant, Holder<Biome> biome) {
        if (this.customLootTable != null) {
            return this.customLootTable;
        }
        return TreasureChestBiomeLoot.resolve(biome, variant).orElseGet(variant::getLootTable);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.openedByPlayers.clear();
        input.read("opened_by", UUIDUtil.CODEC.listOf()).ifPresent(this.openedByPlayers::addAll);
        this.expiresAtGameTime = input.getLongOr("expires_at_game_time", -1L);
        this.naturalSpawn = input.getBooleanOr("natural_spawn", false);
        this.customLootTable = input.read("custom_loot_table", ResourceKey.codec(Registries.LOOT_TABLE)).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("opened_by", UUIDUtil.CODEC.listOf(), List.copyOf(this.openedByPlayers));
        output.putLong("expires_at_game_time", this.expiresAtGameTime);
        output.putBoolean("natural_spawn", this.naturalSpawn);
        if (this.customLootTable != null) {
            output.store("custom_loot_table", ResourceKey.codec(Registries.LOOT_TABLE), this.customLootTable);
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
