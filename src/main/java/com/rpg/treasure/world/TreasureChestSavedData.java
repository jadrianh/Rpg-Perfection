package com.rpg.treasure.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rpg.RpgPerfection;
import com.rpg.treasure.TreasureChestVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Estado persistente global para el ciclo de vida y aparición periódica de cofres de tesoro (servidor 24/7).
 */
public class TreasureChestSavedData extends SavedData {

    public static final long DEFAULT_SPAWN_INTERVAL_TICKS = 144000L; // 2 horas (2 * 60 * 60 * 20)
    public static final long DEFAULT_CHEST_LIFETIME_TICKS = 54000L;  // 45 minutos (45 * 60 * 20)

    public record ActiveChestEntry(
        ResourceKey<Level> dimension,
        BlockPos pos,
        TreasureChestVariant variant,
        long expiresAtGameTime
    ) {
        public static final Codec<ActiveChestEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(ActiveChestEntry::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(ActiveChestEntry::pos),
                TreasureChestVariant.CODEC.fieldOf("variant").forGetter(ActiveChestEntry::variant),
                Codec.LONG.fieldOf("expires_at").forGetter(ActiveChestEntry::expiresAtGameTime)
            ).apply(instance, ActiveChestEntry::new)
        );
    }

    public record PendingRemovalEntry(
        ResourceKey<Level> dimension,
        BlockPos pos
    ) {
        public static final Codec<PendingRemovalEntry> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(PendingRemovalEntry::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(PendingRemovalEntry::pos)
            ).apply(instance, PendingRemovalEntry::new)
        );
    }

    public static final Codec<TreasureChestSavedData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.LONG.optionalFieldOf("next_spawn_game_time", -1L).forGetter(TreasureChestSavedData::getNextSpawnGameTime),
            Codec.LONG.optionalFieldOf("spawn_interval_ticks", DEFAULT_SPAWN_INTERVAL_TICKS).forGetter(TreasureChestSavedData::getSpawnIntervalTicks),
            Codec.LONG.optionalFieldOf("chest_lifetime_ticks", DEFAULT_CHEST_LIFETIME_TICKS).forGetter(TreasureChestSavedData::getChestLifetimeTicks),
            Codec.list(ActiveChestEntry.CODEC).optionalFieldOf("active_chests", List.of()).forGetter(TreasureChestSavedData::getActiveChests),
            Codec.list(PendingRemovalEntry.CODEC).optionalFieldOf("pending_removals", List.of()).forGetter(TreasureChestSavedData::getAllPendingRemovals)
        ).apply(instance, TreasureChestSavedData::new)
    );

    public static final SavedDataType<TreasureChestSavedData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "treasure_chests"),
        TreasureChestSavedData::new,
        CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private long nextSpawnGameTime;
    private long spawnIntervalTicks;
    private long chestLifetimeTicks;
    private final List<ActiveChestEntry> activeChests = new ArrayList<>();
    private final Map<Long, List<PendingRemovalEntry>> pendingRemovalsByChunk = new HashMap<>();

    public TreasureChestSavedData() {
        this(-1L, DEFAULT_SPAWN_INTERVAL_TICKS, DEFAULT_CHEST_LIFETIME_TICKS, List.of(), List.of());
    }

    public TreasureChestSavedData(
        long nextSpawnGameTime,
        long spawnIntervalTicks,
        long chestLifetimeTicks,
        List<ActiveChestEntry> activeChests,
        List<PendingRemovalEntry> pendingRemovals
    ) {
        this.nextSpawnGameTime = nextSpawnGameTime;
        this.spawnIntervalTicks = spawnIntervalTicks > 0L ? spawnIntervalTicks : DEFAULT_SPAWN_INTERVAL_TICKS;
        this.chestLifetimeTicks = chestLifetimeTicks > 0L ? chestLifetimeTicks : DEFAULT_CHEST_LIFETIME_TICKS;
        if (activeChests != null) {
            this.activeChests.addAll(activeChests);
        }
        if (pendingRemovals != null) {
            for (PendingRemovalEntry entry : pendingRemovals) {
                long chunkKey = ChunkPos.pack(entry.pos());
                this.pendingRemovalsByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(entry);
            }
        }
    }

    public static TreasureChestSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public long getNextSpawnGameTime() {
        return this.nextSpawnGameTime;
    }

    public void setNextSpawnGameTime(long nextSpawnGameTime) {
        this.nextSpawnGameTime = nextSpawnGameTime;
        this.setDirty();
    }

    public long getSpawnIntervalTicks() {
        return this.spawnIntervalTicks;
    }

    public void setSpawnIntervalTicks(long spawnIntervalTicks) {
        this.spawnIntervalTicks = Math.max(20L, spawnIntervalTicks);
        this.setDirty();
    }

    public long getChestLifetimeTicks() {
        return this.chestLifetimeTicks;
    }

    public void setChestLifetimeTicks(long chestLifetimeTicks) {
        this.chestLifetimeTicks = Math.max(20L, chestLifetimeTicks);
        this.setDirty();
    }

    public List<ActiveChestEntry> getActiveChests() {
        return this.activeChests;
    }

    public List<PendingRemovalEntry> getAllPendingRemovals() {
        List<PendingRemovalEntry> flat = new ArrayList<>();
        for (List<PendingRemovalEntry> list : this.pendingRemovalsByChunk.values()) {
            flat.addAll(list);
        }
        return flat;
    }

    public void addActiveChest(ResourceKey<Level> dimension, BlockPos pos, TreasureChestVariant variant, long expiresAtGameTime) {
        this.activeChests.removeIf(e -> e.dimension().equals(dimension) && e.pos().equals(pos));
        this.activeChests.add(new ActiveChestEntry(dimension, pos.immutable(), variant, expiresAtGameTime));
        this.setDirty();
    }

    public void removeActiveChest(ResourceKey<Level> dimension, BlockPos pos) {
        boolean removed = this.activeChests.removeIf(e -> e.dimension().equals(dimension) && e.pos().equals(pos));
        long chunkKey = ChunkPos.pack(pos);
        List<PendingRemovalEntry> pending = this.pendingRemovalsByChunk.get(chunkKey);
        if (pending != null) {
            boolean pendingRemoved = pending.removeIf(p -> p.dimension().equals(dimension) && p.pos().equals(pos));
            if (pending.isEmpty()) {
                this.pendingRemovalsByChunk.remove(chunkKey);
            }
            removed |= pendingRemoved;
        }
        if (removed) {
            this.setDirty();
        }
    }

    public void queuePendingRemoval(ResourceKey<Level> dimension, BlockPos pos) {
        long chunkKey = ChunkPos.pack(pos);
        List<PendingRemovalEntry> list = this.pendingRemovalsByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>());
        for (PendingRemovalEntry existing : list) {
            if (existing.dimension().equals(dimension) && existing.pos().equals(pos)) {
                return;
            }
        }
        list.add(new PendingRemovalEntry(dimension, pos.immutable()));
        this.setDirty();
    }

    public List<BlockPos> consumePendingRemovalsForChunk(ResourceKey<Level> dimension, ChunkPos chunkPos) {
        long chunkKey = ChunkPos.pack(chunkPos.x(), chunkPos.z());
        List<PendingRemovalEntry> list = this.pendingRemovalsByChunk.get(chunkKey);
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        List<BlockPos> result = new ArrayList<>();
        Iterator<PendingRemovalEntry> it = list.iterator();
        while (it.hasNext()) {
            PendingRemovalEntry entry = it.next();
            if (entry.dimension().equals(dimension)) {
                result.add(entry.pos());
                it.remove();
            }
        }
        if (list.isEmpty()) {
            this.pendingRemovalsByChunk.remove(chunkKey);
        }
        if (!result.isEmpty()) {
            this.setDirty();
        }
        return result;
    }
}
