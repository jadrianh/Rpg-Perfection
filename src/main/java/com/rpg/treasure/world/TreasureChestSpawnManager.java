package com.rpg.treasure.world;

import com.rpg.RpgPerfection;
import com.rpg.claim.ClaimSavedData;
import com.rpg.registry.ModBlocks;
import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Gestor global 24/7 para la aparición periódica y expiración ligera de cofres de tesoro sin forzar carga de chunks.
 */
public final class TreasureChestSpawnManager {

    private static final int CHECK_INTERVAL_TICKS = 20;
    private static final int SPAWN_RETRY_TICKS = 1200;
    private static final int INITIAL_SPAWN_DELAY_TICKS = 1200;
    private static final int MIN_SPAWN_RADIUS = 24;
    private static final int MAX_SPAWN_RADIUS = 64;
    private static final int MAX_ATTEMPTS_PER_CYCLE = 16;
    private static final Map<MinecraftServer, Queue<PendingChunkRemoval>> PENDING_CHUNK_REMOVALS =
        new ConcurrentHashMap<>();

    private record PendingChunkRemoval(ServerLevel level, ChunkPos chunkPos) {
    }

    private TreasureChestSpawnManager() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(TreasureChestSpawnManager::onEndServerTick);
        ServerLifecycleEvents.SERVER_STARTED.register(TreasureChestSpawnManager::scheduleInitialSpawn);
        ServerLifecycleEvents.SERVER_STOPPING.register(PENDING_CHUNK_REMOVALS::remove);
        ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> {
            MinecraftServer server = level.getServer();
            if (server != null) {
                PENDING_CHUNK_REMOVALS
                    .computeIfAbsent(server, ignored -> new ConcurrentLinkedQueue<>())
                    .add(new PendingChunkRemoval(level, chunk.getPos()));
            }
        });
        RpgPerfection.LOGGER.info("TreasureChestSpawnManager inicializado para servidor 24/7.");
    }

    private static void scheduleInitialSpawn(MinecraftServer server) {
        TreasureChestSavedData data = TreasureChestSavedData.get(server);
        long gameTime = server.overworld().getGameTime();
        long earliestSpawn = gameTime + INITIAL_SPAWN_DELAY_TICKS;
        if (data.getActiveChests().isEmpty()
            && (data.getNextSpawnGameTime() < 0L || data.getNextSpawnGameTime() > earliestSpawn)) {
            data.setNextSpawnGameTime(earliestSpawn);
            RpgPerfection.LOGGER.info("Primer spawn de cofre programado en {} ticks.", INITIAL_SPAWN_DELAY_TICKS);
        }
    }

    private static void onEndServerTick(MinecraftServer server) {
        processPendingChunkRemovals(server);

        if (server.getTickCount() % CHECK_INTERVAL_TICKS != 0) {
            return;
        }

        ServerLevel overworld = server.overworld();
        long gameTime = overworld.getGameTime();
        TreasureChestSavedData data = TreasureChestSavedData.get(server);

        processExpiredChests(server, data, gameTime);
        processPeriodicSpawn(overworld, data, gameTime);
    }

    private static void processPendingChunkRemovals(MinecraftServer server) {
        Queue<PendingChunkRemoval> queue = PENDING_CHUNK_REMOVALS.get(server);
        if (queue == null) {
            return;
        }

        PendingChunkRemoval pendingChunk;
        while ((pendingChunk = queue.poll()) != null) {
            ServerLevel level = pendingChunk.level();
            ChunkPos chunkPos = pendingChunk.chunkPos();
            if (level.getServer() != server
                || !level.getChunkSource().hasChunk(chunkPos.x(), chunkPos.z())) {
                continue;
            }

            TreasureChestSavedData data = TreasureChestSavedData.get(server);
            List<BlockPos> toPurge = data.consumePendingRemovalsForChunk(level.dimension(), chunkPos);
            for (BlockPos pos : toPurge) {
                if (!level.isLoaded(pos)) {
                    data.queuePendingRemoval(level.dimension(), pos);
                    continue;
                }

                BlockState state = level.getBlockState(pos);
                if (state.is(ModBlocks.TREASURE_CHEST)) {
                    clearChestBlock(level, pos, state, false);
                }
            }
        }
    }

    private static void processExpiredChests(MinecraftServer server, TreasureChestSavedData data, long gameTime) {
        List<TreasureChestSavedData.ActiveChestEntry> active = new ArrayList<>(data.getActiveChests());
        if (active.isEmpty()) {
            return;
        }

        for (TreasureChestSavedData.ActiveChestEntry entry : active) {
            if (gameTime < entry.expiresAtGameTime()) {
                continue;
            }

            ServerLevel targetLevel = server.getLevel(entry.dimension());
            if (targetLevel == null) {
                data.removeActiveChest(entry.dimension(), entry.pos());
                continue;
            }

            BlockPos pos = entry.pos();
            if (targetLevel.isLoaded(pos)) {
                BlockState state = targetLevel.getBlockState(pos);
                if (state.is(ModBlocks.TREASURE_CHEST)) {
                    clearChestBlock(targetLevel, pos, state, true);
                }
                data.removeActiveChest(entry.dimension(), pos);
            } else {
                // Chunk descargado: no forzar carga; diferir a ServerChunkEvents.CHUNK_LOAD
                data.removeActiveChest(entry.dimension(), pos);
                data.queuePendingRemoval(entry.dimension(), pos);
            }
        }
    }

    private static void processPeriodicSpawn(ServerLevel overworld, TreasureChestSavedData data, long gameTime) {
        if (data.getNextSpawnGameTime() < 0L) {
            data.setNextSpawnGameTime(gameTime + data.getSpawnIntervalTicks());
            return;
        }

        if (gameTime < data.getNextSpawnGameTime()) {
            return;
        }

        List<ServerPlayer> candidates = new ArrayList<>();
        for (ServerPlayer player : overworld.players()) {
            if (!player.isSpectator()) {
                candidates.add(player);
            }
        }
        if (candidates.isEmpty()) {
            data.setNextSpawnGameTime(gameTime + SPAWN_RETRY_TICKS);
            return;
        }

        RandomSource random = overworld.getRandom();
        Collections.shuffle(candidates);

        int maxPlayersToTry = Math.min(3, candidates.size());
        for (int pIdx = 0; pIdx < maxPlayersToTry; pIdx++) {
            ServerPlayer anchor = candidates.get(pIdx);
            if (trySpawnNearPlayer(overworld, data, anchor, gameTime, random)) {
                data.setNextSpawnGameTime(gameTime + data.getSpawnIntervalTicks());
                return;
            }
        }

        RpgPerfection.LOGGER.warn(
            "No se pudo generar un cofre de tesoro: {} jugador(es) elegible(s), hasta {} intentos por jugador. Se reintentará en {} ticks.",
            maxPlayersToTry,
            MAX_ATTEMPTS_PER_CYCLE,
            SPAWN_RETRY_TICKS
        );
        data.setNextSpawnGameTime(gameTime + SPAWN_RETRY_TICKS);
    }

    private static boolean trySpawnNearPlayer(
        ServerLevel level,
        TreasureChestSavedData data,
        ServerPlayer anchor,
        long gameTime,
        RandomSource random
    ) {
        BlockPos anchorPos = anchor.blockPosition();
        boolean surfaceMode = level.canSeeSky(anchorPos.above());

        for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_CYCLE; attempt++) {
            double angle = random.nextDouble() * (Math.PI * 2.0);
            double dist = MIN_SPAWN_RADIUS + random.nextDouble() * (MAX_SPAWN_RADIUS - MIN_SPAWN_RADIUS);
            int x = anchorPos.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = anchorPos.getZ() + (int) Math.round(Math.sin(angle) * dist);

            int chunkX = SectionPos.blockToSectionCoord(x);
            int chunkZ = SectionPos.blockToSectionCoord(z);
            if (!level.getChunkSource().hasChunk(chunkX, chunkZ)) {
                continue;
            }

            BlockPos candidate = surfaceMode
                ? findSurfaceSpot(level, x, z)
                : findCaveSpot(level, x, anchorPos.getY(), z);

            if (candidate == null || !level.isLoaded(candidate)) {
                continue;
            }
            if (ClaimSavedData.isClaimed(level, candidate)) {
                continue;
            }
            if (hasAdjacentBlockEntity(level, candidate)) {
                continue;
            }

            TreasureChestVariant variant = TreasureChestVariant.rollWeighted(random);
            Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            if (placeChestAt(level, data, candidate, variant, facing, gameTime)) {
                return true;
            }
        }
        return false;
    }

    static boolean placeChestAt(
        ServerLevel level,
        TreasureChestSavedData data,
        BlockPos pos,
        TreasureChestVariant variant,
        Direction facing,
        long gameTime
    ) {
        if (!isValidChestSpot(level, pos)) {
            return false;
        }

        boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
        BlockState chestState = ModBlocks.TREASURE_CHEST.defaultBlockState()
            .setValue(TreasureChestBlock.VARIANT, variant)
            .setValue(TreasureChestBlock.FACING, facing)
            .setValue(TreasureChestBlock.WATERLOGGED, waterlogged);
        if (!level.setBlock(pos, chestState, Block.UPDATE_ALL)) {
            return false;
        }

        long expiresAt = gameTime + data.getChestLifetimeTicks();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TreasureChestBlockEntity chest) {
            chest.setNaturalSpawn(true);
            chest.setExpiresAtGameTime(expiresAt);
        } else {
            level.removeBlock(pos, false);
            RpgPerfection.LOGGER.error("No se creó BlockEntity para el cofre de tesoro en {}.", pos);
            return false;
        }

        data.addActiveChest(level.dimension(), pos, variant, expiresAt);
        return true;
    }

    private static BlockPos findSurfaceSpot(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= level.getMinY() + 1 || y >= level.getMaxY() - 1) {
            return null;
        }
        BlockPos pos = new BlockPos(x, y, z);
        if (!isValidChestSpot(level, pos)) {
            return null;
        }
        return pos;
    }

    private static BlockPos findCaveSpot(ServerLevel level, int x, int baseY, int z) {
        int minY = Math.max(level.getMinY() + 2, baseY - 16);
        int maxY = Math.min(level.getMaxY() - 2, baseY + 16);
        for (int offset = 0; offset <= 16; offset++) {
            int upY = baseY + offset;
            if (upY <= maxY) {
                BlockPos upPos = new BlockPos(x, upY, z);
                if (isValidChestSpot(level, upPos)) {
                    return upPos;
                }
            }
            if (offset > 0) {
                int downY = baseY - offset;
                if (downY >= minY) {
                    BlockPos downPos = new BlockPos(x, downY, z);
                    if (isValidChestSpot(level, downPos)) {
                        return downPos;
                    }
                }
            }
        }
        return null;
    }

    private static boolean isValidChestSpot(ServerLevel level, BlockPos pos) {
        BlockState atPos = level.getBlockState(pos);
        if (!atPos.isAir() && !atPos.canBeReplaced()) {
            return false;
        }
        if (atPos.getFluidState().is(Fluids.LAVA) || atPos.getFluidState().is(Fluids.FLOWING_LAVA)) {
            return false;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isFaceSturdy(level, below, Direction.UP)) {
            return false;
        }
        return !belowState.is(Blocks.MAGMA_BLOCK) && !belowState.is(Blocks.LAVA);
    }

    private static boolean hasAdjacentBlockEntity(ServerLevel level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) != null) {
                return true;
            }
        }
        return false;
    }

    public static void expireChestNow(ServerLevel level, BlockPos pos, BlockState state) {
        clearChestBlock(level, pos, state, true);
        if (level.getServer() != null) {
            TreasureChestSavedData.get(level.getServer()).removeActiveChest(level.dimension(), pos);
        }
    }

    public static void onChestRemoved(ServerLevel level, BlockPos pos) {
        if (level.getServer() != null) {
            TreasureChestSavedData.get(level.getServer()).removeActiveChest(level.dimension(), pos);
        }
    }

    private static void clearChestBlock(ServerLevel level, BlockPos pos, BlockState state, boolean withParticles) {
        if (!level.isLoaded(pos)) {
            return;
        }

        boolean waterlogged = state.hasProperty(TreasureChestBlock.WATERLOGGED) && state.getValue(TreasureChestBlock.WATERLOGGED);
        BlockState replacement = waterlogged ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        level.setBlock(pos, replacement, Block.UPDATE_ALL);
        if (withParticles) {
            level.sendParticles(
                ParticleTypes.POOF,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                10,
                0.25,
                0.25,
                0.25,
                0.02
            );
        }
    }
}
