package com.rpg.dungeon.session;

import com.rpg.RpgPerfection;
import com.rpg.dungeon.block.DungeonGatewayBlock;
import com.rpg.dungeon.block.entity.DungeonGatewayBlockEntity;
import com.rpg.dungeon.data.*;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class DungeonSession {

    private final UUID sessionId;
    private final DungeonDefinition definition;
    private final DungeonLayoutDefinition layout;
    private final String difficultyKey;
    private final DifficultyModifier difficultyModifier;
    private final ServerLevel level;
    private final BlockPos cellOrigin;
    private final AABB cellBounds;
    private final Set<UUID> partyMembers = new HashSet<>();
    private final Map<UUID, GlobalPos> returnPositions = new HashMap<>();

    private DungeonSessionState state = DungeonSessionState.PREPARING;
    private final Map<String, List<BlockPos>> markerPositions = new HashMap<>();
    private final Map<String, RoomRuntimeState> roomStates = new LinkedHashMap<>();
    private final Map<UUID, String> targetKeyByMob = new HashMap<>();
    private final Set<UUID> activeTrackedEntities = new HashSet<>();
    private final Map<BlockPos, BlockState> lockedDoorsOriginalBlocks = new HashMap<>();
    private final Set<ChunkPos> forcedChunks = new HashSet<>();

    private BossObjectiveTracker objectiveTracker;
    private int remainingTimeTicks;
    private int elapsedTicks = 0;
    private UUID bossEntityUuid = null;
    private boolean bossFightActive = false;
    private boolean exitPortalOpened = false;

    public DungeonSession(
        UUID sessionId,
        DungeonDefinition definition,
        DungeonLayoutDefinition layout,
        String difficultyKey,
        DifficultyModifier difficultyModifier,
        ServerLevel level,
        BlockPos cellOrigin,
        AABB cellBounds,
        Set<UUID> partyMembers,
        Map<UUID, GlobalPos> returnPositions
    ) {
        this.sessionId = sessionId;
        this.definition = definition;
        this.layout = layout;
        this.difficultyKey = difficultyKey;
        this.difficultyModifier = difficultyModifier != null ? difficultyModifier : DifficultyModifier.DEFAULT;
        this.level = level;
        this.cellOrigin = cellOrigin;
        this.cellBounds = cellBounds;
        if (partyMembers != null) {
            this.partyMembers.addAll(partyMembers);
        }
        if (returnPositions != null) {
            this.returnPositions.putAll(returnPositions);
        }
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public DungeonDefinition getDefinition() {
        return definition;
    }

    public DungeonLayoutDefinition getLayout() {
        return layout;
    }

    public String getDifficultyKey() {
        return difficultyKey;
    }

    public DifficultyModifier getDifficultyModifier() {
        return difficultyModifier;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public BlockPos getCellOrigin() {
        return cellOrigin;
    }

    public AABB getCellBounds() {
        return cellBounds;
    }

    public Set<UUID> getPartyMembers() {
        return Collections.unmodifiableSet(partyMembers);
    }

    public Map<UUID, GlobalPos> getReturnPositions() {
        return Collections.unmodifiableMap(returnPositions);
    }

    public DungeonSessionState getState() {
        return state;
    }

    public BossObjectiveTracker getObjectiveTracker() {
        return objectiveTracker;
    }

    public int getRemainingTimeTicks() {
        return remainingTimeTicks;
    }

    public Map<String, List<BlockPos>> getMarkerPositions() {
        return markerPositions;
    }

    public Optional<BlockPos> getFirstMarkerPosition(String tag) {
        List<BlockPos> list = this.markerPositions.get(tag);
        if (list != null && !list.isEmpty()) {
            return Optional.of(list.get(0));
        }
        return Optional.empty();
    }

    public Set<UUID> getActiveTrackedEntities() {
        return activeTrackedEntities;
    }

    public void initialize() {
        // 1. Aplicar ChunkTickets forzados sobre los chunks del bounding box
        int minChunkX = (int) Math.floor(cellBounds.minX) >> 4;
        int maxChunkX = (int) Math.floor(cellBounds.maxX) >> 4;
        int minChunkZ = (int) Math.floor(cellBounds.minZ) >> 4;
        int maxChunkZ = (int) Math.floor(cellBounds.maxZ) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                this.level.setChunkForced(cx, cz, true);
                this.forcedChunks.add(new ChunkPos(cx, cz));
            }
        }

        // 2. Escaneo de marcadores minecraft:marker en el espacio de la celda
        List<Marker> markers = this.level.getEntitiesOfClass(Marker.class, this.cellBounds);
        for (Marker marker : markers) {
            for (String tag : marker.entityTags()) {
                this.markerPositions.computeIfAbsent(tag, k -> new ArrayList<>()).add(marker.blockPosition());
            }
            marker.discard();
        }

        // 3. Bloqueo inicial de la puerta del Jefe si está configurada
        String bossDoorTag = this.layout.bossDoorMarkerTag();
        if (bossDoorTag != null && !bossDoorTag.isBlank()) {
            executeAction(DungeonAction.lockDoor(bossDoorTag, Blocks.IRON_BARS.defaultBlockState()));
        }

        // 4. Inicialización del estado de las salas
        if (this.layout.rooms() != null) {
            for (DungeonRoom room : this.layout.rooms()) {
                AABB worldBox = null;

                // Estrategia A: Marcadores de esquinas <roomId>_min y <roomId>_max
                List<BlockPos> minPos = this.markerPositions.get(room.id() + "_min");
                List<BlockPos> maxPos = this.markerPositions.get(room.id() + "_max");
                if (minPos != null && !minPos.isEmpty() && maxPos != null && !maxPos.isEmpty()) {
                    BlockPos p1 = minPos.get(0);
                    BlockPos p2 = maxPos.get(0);
                    worldBox = new AABB(
                        Math.min(p1.getX(), p2.getX()), Math.min(p1.getY(), p2.getY()), Math.min(p1.getZ(), p2.getZ()),
                        Math.max(p1.getX(), p2.getX()) + 1, Math.max(p1.getY(), p2.getY()) + 1, Math.max(p1.getZ(), p2.getZ()) + 1
                    );
                }

                // Estrategia B: Marcador de centro con radio (trigger_marker o markerTag del id de la sala)
                if (worldBox == null) {
                    String markerTagToLookup = (room.triggerMarkerTag() != null && !room.triggerMarkerTag().isBlank())
                        ? room.triggerMarkerTag()
                        : "trigger_" + room.id();
                    List<BlockPos> centerPositions = this.markerPositions.get(markerTagToLookup);
                    if (centerPositions != null && !centerPositions.isEmpty()) {
                        BlockPos center = centerPositions.get(0);
                        double r = room.triggerRadius() > 0 ? room.triggerRadius() : 10.0;
                        worldBox = new AABB(
                            center.getX() - r, center.getY() - r, center.getZ() - r,
                            center.getX() + r, center.getY() + r, center.getZ() + r
                        );
                    }
                }

                // Estrategia C: Fallback a coordenadas locales AABB relativas al origen
                if (worldBox == null) {
                    worldBox = room.triggerBox().move(cellOrigin.getX(), cellOrigin.getY(), cellOrigin.getZ());
                }

                this.roomStates.put(room.id(), new RoomRuntimeState(room.id(), room, worldBox));
            }
        }

        // 5. Inicialización del gestor de objetivos del jefe
        this.objectiveTracker = new BossObjectiveTracker(this, this.definition.bossUnlockConditions());
        this.objectiveTracker.checkUnlockConditions();

        // 6. Temporizador de mazmorra
        this.remainingTimeTicks = this.definition.timeLimitSeconds() > 0 ? this.definition.timeLimitSeconds() * 20 : -1;
        this.state = DungeonSessionState.ACTIVE;

        RpgPerfection.LOGGER.info("DungeonSession {} inicializada para {} [{}]. Chunks forzados: {}",
            this.sessionId, this.definition.id(), this.difficultyKey, this.forcedChunks.size());
    }

    public void tick() {
        if (this.state == DungeonSessionState.CLEANED_UP || this.state == DungeonSessionState.COMPLETED || this.state == DungeonSessionState.FAILED) {
            return;
        }

        this.elapsedTicks++;

        // 1. Temporizador límite
        if (this.remainingTimeTicks > 0) {
            this.remainingTimeTicks--;
            if (this.remainingTimeTicks == 0) {
                failSession("¡El tiempo límite de la mazmorra se ha agotado!");
                return;
            }

            // Avisos periódicos de tiempo
            if (this.remainingTimeTicks == 6000) { // 5 min
                broadcastActionBar(Component.literal("§c⏱ ¡Quedan 5 minutos para que la mazmorra colapse!"));
            } else if (this.remainingTimeTicks == 1200) { // 1 min
                broadcastActionBar(Component.literal("§c⏱ ¡Queda 1 minuto!"));
            } else if (this.remainingTimeTicks == 200) { // 10s
                broadcastActionBar(Component.literal("§4⏱ ¡10 segundos restantes!"));
            }
        }

        // 2. Control de wipeout: verificar que queden miembros vivos en la sesión
        List<ServerPlayer> aliveParty = getAlivePartyMembers();
        if (aliveParty.isEmpty() && this.elapsedTicks > 60) {
            failSession("Toda la expedición ha caído en combate.");
            return;
        }

        // 3. Verificación periódica de items de objetivos en inventario (cada 20 ticks)
        if (this.elapsedTicks % 20 == 0 && this.objectiveTracker != null) {
            this.objectiveTracker.tickInventoryCheck();
        }

        // 4. Tick de salas
        for (RoomRuntimeState roomState : this.roomStates.values()) {
            roomState.tick(this);
        }

        // 5. Monitoreo de Jefe activo
        if (this.bossEntityUuid != null) {
            Entity boss = this.level.getEntity(this.bossEntityUuid);
            if (boss == null || !boss.isAlive()) {
                completeSession();
            }
        }
    }

    public void onMobKilled(LivingEntity entity, ServerPlayer killer) {
        if (entity == null) return;
        UUID mobUuid = entity.getUUID();

        if (this.activeTrackedEntities.remove(mobUuid)) {
            // Notificar a las salas activas
            for (RoomRuntimeState room : this.roomStates.values()) {
                room.onMobKilled(mobUuid);
            }

            // Notificar a tracker de objetivos si correspondía a un targetKey
            String targetKey = this.targetKeyByMob.remove(mobUuid);
            if (targetKey != null && this.objectiveTracker != null) {
                this.objectiveTracker.onTargetKilled(targetKey);
            }

            // Victoria si era el jefe de la sesión
            if (mobUuid.equals(this.bossEntityUuid)) {
                completeSession();
            }
        }
    }

    public void onBossDoorUnlocked() {
        String bossDoorTag = this.layout.bossDoorMarkerTag();
        if (bossDoorTag != null && !bossDoorTag.isBlank()) {
            executeAction(DungeonAction.unlockDoor(bossDoorTag));
        }

        broadcastTitle(
            Component.literal("§6§lPUERTA DEL JEFE DESBLOQUEADA"),
            Component.literal("§eEl camino hacia la arena final está despejado")
        );
        broadcastSound(SoundEvents.END_PORTAL_SPAWN, 1.0F, 1.0F);
        broadcastActionBar(Component.literal("§a¡Todas las condiciones de desbloqueo han sido cumplidas!"));
    }

    public void completeSession() {
        if (this.state == DungeonSessionState.COMPLETED || this.state == DungeonSessionState.CLEANED_UP) {
            return;
        }

        this.state = DungeonSessionState.COMPLETED;
        RpgPerfection.LOGGER.info("DungeonSession {} completada con exito por la party.", this.sessionId);

        broadcastTitle(
            Component.literal("§6§l¡VICTORIA!"),
            Component.literal("§aLa mazmorra ha sido purificada")
        );
        broadcastSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F);

        // Abrir portal de salida en el marcador exit_portal o entry_point
        if (!this.exitPortalOpened) {
            String exitTag = this.markerPositions.containsKey("exit_portal") ? "exit_portal" : "entry_point";
            executeAction(DungeonAction.openExitPortal(exitTag));
            this.exitPortalOpened = true;
        }
    }

    public void failSession(String reason) {
        if (this.state == DungeonSessionState.FAILED || this.state == DungeonSessionState.CLEANED_UP) {
            return;
        }

        this.state = DungeonSessionState.FAILED;
        RpgPerfection.LOGGER.warn("DungeonSession {} ha fallado: {}", this.sessionId, reason);

        broadcastTitle(
            Component.literal("§c§lEXPEDICIÓN FALLIDA"),
            Component.literal("§7" + reason)
        );
        broadcastSound(SoundEvents.WITHER_DEATH, 0.8F, 0.8F);

        // Abrir portal de evacuación de emergencia
        if (!this.exitPortalOpened) {
            executeAction(DungeonAction.openExitPortal("entry_point"));
            this.exitPortalOpened = true;
        }
    }

    public void cleanup() {
        this.state = DungeonSessionState.CLEANED_UP;

        // 1. Eliminar todas las entidades generadas en la mazmorra
        for (UUID uuid : this.activeTrackedEntities) {
            Entity ent = this.level.getEntity(uuid);
            if (ent != null) {
                ent.discard();
            }
        }
        this.activeTrackedEntities.clear();
        this.targetKeyByMob.clear();

        // 2. Restaurar bloques de puertas bloqueadas
        for (Map.Entry<BlockPos, BlockState> entry : this.lockedDoorsOriginalBlocks.entrySet()) {
            this.level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_ALL);
        }
        this.lockedDoorsOriginalBlocks.clear();

        // 3. Liberar tickets forzados de chunks
        for (ChunkPos cp : this.forcedChunks) {
            this.level.setChunkForced(cp.x(), cp.z(), false);
        }
        this.forcedChunks.clear();

        RpgPerfection.LOGGER.info("DungeonSession {} limpiada y recursos liberados.", this.sessionId);
    }

    public List<UUID> spawnMob(Identifier entityTypeId, String markerTag, int count, String targetKey) {
        List<UUID> spawnedUuids = new ArrayList<>();
        if (entityTypeId == null) return spawnedUuids;

        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(entityTypeId);
        if (type == null) return spawnedUuids;

        List<BlockPos> positions = this.markerPositions.get(markerTag);
        if (positions == null || positions.isEmpty()) {
            positions = List.of(this.cellOrigin);
        }

        for (int i = 0; i < Math.max(1, count); i++) {
            BlockPos spawnPos = positions.get(i % positions.size());
            Entity entity = type.create(this.level, EntitySpawnReason.TRIGGERED);
            if (entity instanceof Mob mob) {
                mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);

                // Escalar salud y ataque con la dificultad
                var maxHp = mob.getAttribute(Attributes.MAX_HEALTH);
                if (maxHp != null) {
                    maxHp.setBaseValue(maxHp.getBaseValue() * this.difficultyModifier.healthMultiplier());
                }
                var atkDmg = mob.getAttribute(Attributes.ATTACK_DAMAGE);
                if (atkDmg != null) {
                    atkDmg.setBaseValue(atkDmg.getBaseValue() * this.difficultyModifier.damageMultiplier());
                }

                mob.setHealth(mob.getMaxHealth());
                mob.setPersistenceRequired();
                this.level.addFreshEntity(mob);

                UUID mobUuid = mob.getUUID();
                spawnedUuids.add(mobUuid);
                this.activeTrackedEntities.add(mobUuid);

                if (targetKey != null && !targetKey.isBlank()) {
                    this.targetKeyByMob.put(mobUuid, targetKey);
                }
            }
        }

        return spawnedUuids;
    }

    public void executeAction(DungeonAction action) {
        if (action == null) return;

        String type = action.type();
        if ("lock_door".equalsIgnoreCase(type)) {
            List<BlockPos> positions = this.markerPositions.get(action.markerTag());
            if (positions != null) {
                BlockState doorState = action.blockState() != null ? action.blockState() : Blocks.IRON_BARS.defaultBlockState();
                for (BlockPos pos : positions) {
                    this.lockedDoorsOriginalBlocks.putIfAbsent(pos, this.level.getBlockState(pos));
                    this.level.setBlock(pos, doorState, Block.UPDATE_ALL);
                }
            }
        } else if ("unlock_door".equalsIgnoreCase(type)) {
            List<BlockPos> positions = this.markerPositions.get(action.markerTag());
            if (positions != null) {
                for (BlockPos pos : positions) {
                    BlockState original = this.lockedDoorsOriginalBlocks.remove(pos);
                    this.level.setBlock(pos, original != null ? original : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
                if (!positions.isEmpty()) {
                    this.level.playSound(null, positions.get(0), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        } else if ("spawn_boss".equalsIgnoreCase(type)) {
            spawnBoss(action.entityType(), action.markerTag(), action.baseHealth());
        } else if ("spawn_entity".equalsIgnoreCase(type)) {
            spawnMob(action.entityType(), action.markerTag(), action.count(), action.targetKey());
        } else if ("send_title".equalsIgnoreCase(type)) {
            broadcastTitle(action.title(), action.subtitle());
        } else if ("play_sound".equalsIgnoreCase(type)) {
            if (action.sound() != null && BuiltInRegistries.SOUND_EVENT.containsKey(action.sound())) {
                SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(action.sound());
                broadcastSound(sound, action.volume(), action.pitch());
            }
        } else if ("open_exit_portal".equalsIgnoreCase(type)) {
            List<BlockPos> positions = this.markerPositions.get(action.markerTag());
            BlockPos portalPos = (positions != null && !positions.isEmpty()) ? positions.get(0) : this.cellOrigin;

            this.level.setBlock(portalPos, ModBlocks.DUNGEON_GATEWAY.defaultBlockState().setValue(DungeonGatewayBlock.ACTIVE, true), Block.UPDATE_ALL);
            if (this.level.getBlockEntity(portalPos) instanceof DungeonGatewayBlockEntity gateway) {
                gateway.setDungeonId(this.definition.id());
            }
            broadcastActionBar(Component.literal("§a¡El portal de salida ha sido materializado!"));
        }
    }

    private void spawnBoss(Identifier bossTypeId, String markerTag, float baseHealth) {
        if (bossTypeId == null) return;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(bossTypeId);
        if (type == null) return;

        List<BlockPos> positions = this.markerPositions.get(markerTag);
        BlockPos spawnPos = (positions != null && !positions.isEmpty()) ? positions.get(0) : this.cellOrigin;

        Entity entity = type.create(this.level, EntitySpawnReason.TRIGGERED);
        if (entity instanceof LivingEntity living) {
            living.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);

            float targetHp = (baseHealth > 0 ? baseHealth : (float) living.getMaxHealth()) * this.difficultyModifier.healthMultiplier();
            var hpAttr = living.getAttribute(Attributes.MAX_HEALTH);
            if (hpAttr != null) {
                hpAttr.setBaseValue(targetHp);
            }
            var atkAttr = living.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atkAttr != null) {
                atkAttr.setBaseValue(atkAttr.getBaseValue() * this.difficultyModifier.damageMultiplier());
            }

            living.setHealth(living.getMaxHealth());
            if (living instanceof Mob mob) {
                mob.setPersistenceRequired();
            }

            this.level.addFreshEntity(living);
            this.bossEntityUuid = living.getUUID();
            this.activeTrackedEntities.add(this.bossEntityUuid);
            this.bossFightActive = true;
            this.state = DungeonSessionState.BOSS_FIGHT;

            broadcastTitle(
                Component.literal("§4§l¡JEFE DE MAZMORRA!"),
                Component.literal("§c" + living.getName().getString())
            );
            broadcastSound(SoundEvents.WITHER_SPAWN, 1.0F, 1.0F);
        }
    }

    public boolean isEntityDeadOrRemoved(UUID uuid) {
        if (uuid == null) return true;
        Entity ent = this.level.getEntity(uuid);
        return ent == null || !ent.isAlive();
    }

    public boolean isAnyPartyPlayerIn(AABB box) {
        for (ServerPlayer player : getAlivePartyMembers()) {
            if (box.contains(player.position())) {
                return true;
            }
        }
        return false;
    }

    public List<ServerPlayer> getAlivePartyMembers() {
        List<ServerPlayer> list = new ArrayList<>();
        if (this.level.getServer() == null) return list;

        for (UUID playerUuid : this.partyMembers) {
            ServerPlayer player = this.level.getServer().getPlayerList().getPlayer(playerUuid);
            if (player != null && player.isAlive() && player.level() == this.level) {
                list.add(player);
            }
        }
        return list;
    }

    public int countItemInParty(Identifier itemId) {
        int total = 0;
        for (ServerPlayer player : getAlivePartyMembers()) {
            var inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(itemId)) {
                    total += stack.getCount();
                }
            }
        }
        return total;
    }

    public void broadcastTitle(Component title, Component subtitle) {
        for (ServerPlayer player : getAlivePartyMembers()) {
            player.connection.send(new ClientboundSetTitleTextPacket(title != null ? title : Component.empty()));
            if (subtitle != null) {
                player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            }
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
        }
    }

    public void broadcastActionBar(Component message) {
        if (message == null) return;
        for (ServerPlayer player : getAlivePartyMembers()) {
            player.sendSystemMessage(message, true);
        }
    }

    public void broadcastSound(SoundEvent sound, float volume, float pitch) {
        if (sound == null) return;
        for (ServerPlayer player : getAlivePartyMembers()) {
            this.level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
        }
    }
}
