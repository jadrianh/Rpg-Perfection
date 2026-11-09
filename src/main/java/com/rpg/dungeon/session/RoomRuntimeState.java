package com.rpg.dungeon.session;

import com.rpg.dungeon.data.DungeonAction;
import com.rpg.dungeon.data.DungeonMobSpawn;
import com.rpg.dungeon.data.DungeonRoom;
import com.rpg.dungeon.data.DungeonWave;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RoomRuntimeState {

    private final String roomId;
    private final DungeonRoom room;
    private final AABB worldTriggerBox;

    private boolean playerEntered = false;
    private boolean cleared = false;
    private int currentWaveIndex = -1;
    private int waveDelayTimer = 0;
    private final Set<UUID> aliveMobUuids = new HashSet<>();

    public RoomRuntimeState(String roomId, DungeonRoom room, AABB worldTriggerBox) {
        this.roomId = roomId;
        this.room = room;
        this.worldTriggerBox = worldTriggerBox;
    }

    public String getRoomId() {
        return roomId;
    }

    public DungeonRoom getRoom() {
        return room;
    }

    public AABB getWorldTriggerBox() {
        return worldTriggerBox;
    }

    public boolean isCleared() {
        return cleared;
    }

    public boolean hasPlayerEntered() {
        return playerEntered;
    }

    public void tick(DungeonSession session) {
        if (this.cleared) {
            return;
        }

        // 1. Detección de entrada de jugadores
        if (!this.playerEntered) {
            if (session.isAnyPartyPlayerIn(this.worldTriggerBox)) {
                this.playerEntered = true;
                // Ejecutar acciones de entrada (ej: lock_door en arenas)
                for (DungeonAction action : room.onEnter()) {
                    session.executeAction(action);
                }

                if (room.waves() == null || room.waves().isEmpty()) {
                    completeRoom(session);
                    return;
                }

                // Iniciar primera oleada
                this.currentWaveIndex = 0;
                DungeonWave firstWave = room.waves().get(0);
                this.waveDelayTimer = firstWave.delayTicks();
                if (this.waveDelayTimer <= 0) {
                    spawnWave(session, firstWave);
                }
            }
            return;
        }

        // 2. Procesamiento de oleadas activas
        if (this.currentWaveIndex >= 0 && this.currentWaveIndex < room.waves().size()) {
            if (this.waveDelayTimer > 0) {
                this.waveDelayTimer--;
                if (this.waveDelayTimer == 0) {
                    spawnWave(session, room.waves().get(this.currentWaveIndex));
                }
            } else {
                // Limpiar entidades descartadas o muertas
                this.aliveMobUuids.removeIf(session::isEntityDeadOrRemoved);

                if (this.aliveMobUuids.isEmpty()) {
                    // Oleada superada
                    this.currentWaveIndex++;
                    if (this.currentWaveIndex < room.waves().size()) {
                        DungeonWave nextWave = room.waves().get(this.currentWaveIndex);
                        this.waveDelayTimer = nextWave.delayTicks();
                        session.broadcastActionBar(Component.literal("§e¡Oleada " + (this.currentWaveIndex + 1) + "/" + room.waves().size() + " en camino!"));
                    } else {
                        // Todas las oleadas completadas
                        completeRoom(session);
                    }
                }
            }
        }
    }

    private void spawnWave(DungeonSession session, DungeonWave wave) {
        if (wave == null || wave.spawns() == null) return;

        for (DungeonMobSpawn spawn : wave.spawns()) {
            var spawned = session.spawnMob(spawn.entityType(), spawn.markerTag(), spawn.count(), spawn.targetKey());
            this.aliveMobUuids.addAll(spawned);
        }
    }

    private void completeRoom(DungeonSession session) {
        this.cleared = true;
        // Ejecutar acciones de salida (ej: unlock_door)
        for (DungeonAction action : room.onCleared()) {
            session.executeAction(action);
        }
        session.getObjectiveTracker().onRoomCleared(this.roomId);
    }

    public void onMobKilled(UUID mobUuid) {
        this.aliveMobUuids.remove(mobUuid);
    }
}
