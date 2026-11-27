package com.rpg.dungeon.session;

import com.rpg.RpgPerfection;
import com.rpg.dungeon.data.DifficultyModifier;
import com.rpg.dungeon.data.DungeonDefinition;
import com.rpg.dungeon.data.DungeonLayoutDefinition;
import com.rpg.dungeon.loader.DungeonRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DungeonSessionManager {

    public static final ResourceKey<Level> DUNGEON_DIMENSION_KEY = ResourceKey.create(
        Registries.DIMENSION,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dungeons")
    );

    private static final int CELL_SPACING_X = 512;
    private static final int CELL_BASE_Y = -50;
    private static final int CELL_BASE_Z = -128;
    private static final int CELL_BOUNDS_EXTENT = 256;

    private static DungeonSessionManager instance;

    private MinecraftServer server;
    private final Map<UUID, DungeonSession> activeSessions = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> sessionCellIndices = new ConcurrentHashMap<>();
    private final Queue<Integer> freeCellIndices = new LinkedList<>();
    private int nextCellIndex = 0;
    private final Map<UUID, Integer> teardownTimers = new ConcurrentHashMap<>();

    private DungeonSessionManager() {}

    public static synchronized DungeonSessionManager get() {
        if (instance == null) {
            instance = new DungeonSessionManager();
        }
        return instance;
    }

    public static void init() {
        DungeonSessionManager manager = get();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            manager.server = server;
            RpgPerfection.LOGGER.info("DungeonSessionManager inicializado en el servidor.");
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            manager.onServerStopping();
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            manager.tick(server);
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            manager.onEntityDeath(entity, damageSource);
        });
    }

    public synchronized void createSessionFromGateway(ServerPlayer leader, BlockPos gatewayPos, Identifier dungeonId, String difficulty) {
        if (this.server == null) {
            this.server = leader.level().getServer();
        }

        // 1. Validar que la definición de la mazmorra exista
        DungeonDefinition def = DungeonRegistry.get(dungeonId).orElse(null);
        if (def == null) {
            leader.sendSystemMessage(Component.literal("La mazmorra especificada no existe: " + dungeonId).withStyle(ChatFormatting.RED));
            return;
        }

        // 2. Detección de miembros de la party por proximidad física (radio de 10 bloques)
        ServerLevel sourceLevel = (ServerLevel) leader.level();
        List<ServerPlayer> party = sourceLevel.getEntitiesOfClass(
            ServerPlayer.class,
            new AABB(gatewayPos).inflate(10.0),
            ServerPlayer::isAlive
        );

        if (party.size() < def.minPlayers()) {
            leader.sendSystemMessage(Component.literal("§cSe requieren al menos §e" + def.minPlayers() + " §cjugadores cerca del portal para ingresar (Actual: " + party.size() + ")."));
            return;
        }

        if (party.size() > def.maxPlayers()) {
            leader.sendSystemMessage(Component.literal("§cEl grupo excede el máximo permitido de §e" + def.maxPlayers() + " §cjugadores."));
            return;
        }

        // 3. Validación y consumo de la llave de mazmorra si aplica
        if (def.entryKeyItem().isPresent()) {
            Identifier keyId = def.entryKeyItem().get();
            Item keyItem = BuiltInRegistries.ITEM.getValue(keyId);
            boolean hasKey = false;

            var inv = leader.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty() && stack.is(keyItem)) {
                    stack.shrink(1);
                    hasKey = true;
                    break;
                }
            }

            if (!hasKey) {
                leader.sendSystemMessage(Component.literal("§cNo tienes la llave requerida para abrir este portal: §e" + keyId));
                return;
            }
        }

        // 4. Obtener la dimensión de mazmorras
        ServerLevel dungeonLevel = this.server.getLevel(DUNGEON_DIMENSION_KEY);
        if (dungeonLevel == null) {
            RpgPerfection.LOGGER.warn("Dimension de mazmorras '{}' no encontrada. Utilizando Overworld como fallback.", DUNGEON_DIMENSION_KEY.identifier());
            dungeonLevel = this.server.overworld();
        }

        // 5. Asignación de celda espacial mediante el Grid Allocator
        int cellIndex = allocateCellIndex();
        BlockPos cellOrigin = new BlockPos(cellIndex * CELL_SPACING_X, CELL_BASE_Y, CELL_BASE_Z);
        AABB cellBounds = new AABB(
            cellOrigin.getX() - 10,
            -64,
            cellOrigin.getZ() - 10,
            cellOrigin.getX() + CELL_BOUNDS_EXTENT,
            200,
            cellOrigin.getZ() + CELL_BOUNDS_EXTENT
        );

        // 6. Selección ponderada de layout
        DungeonLayoutDefinition layout = def.selectRandomLayout(dungeonLevel.getRandom());

        // 7. Colocación de la estructura NBT en la celda
        StructureTemplateManager templateManager = this.server.getStructureTemplateManager();
        Optional<StructureTemplate> templateOpt = templateManager.get(layout.structure());
        Vec3i structureSize = new Vec3i(64, 40, 64);

        if (templateOpt.isPresent()) {
            StructureTemplate template = templateOpt.get();
            structureSize = template.getSize();

            // Vaciado previo higiénico con Blocks.AIR en el volumen de la estructura
            clearStructureArea(dungeonLevel, cellOrigin, cellOrigin.offset(structureSize));

            StructurePlaceSettings settings = new StructurePlaceSettings();
            template.placeInWorld(dungeonLevel, cellOrigin, cellOrigin, settings, dungeonLevel.getRandom(), Block.UPDATE_ALL);
        } else {
            RpgPerfection.LOGGER.warn("Estructura NBT '{}' no encontrada en el DataPack para la mazmorra '{}'. Se crea la instancia sin estructura fÃ­sica.",
                layout.structure(), def.id());
        }

        // 8. Registro de posiciones de retorno de los jugadores
        UUID sessionId = UUID.randomUUID();
        Set<UUID> partyUuids = new HashSet<>();
        Map<UUID, GlobalPos> returnPositions = new HashMap<>();

        for (ServerPlayer player : party) {
            partyUuids.add(player.getUUID());
            returnPositions.put(player.getUUID(), GlobalPos.of(player.level().dimension(), player.blockPosition()));
        }

        DifficultyModifier diffMod = def.difficulties().getOrDefault(difficulty, DifficultyModifier.DEFAULT);

        // 9. Creación e inicialización de la sesión
        DungeonSession session = new DungeonSession(
            sessionId,
            def,
            layout,
            difficulty,
            diffMod,
            dungeonLevel,
            cellOrigin,
            cellBounds,
            partyUuids,
            returnPositions
        );

        session.initialize();
        this.activeSessions.put(sessionId, session);
        this.sessionCellIndices.put(sessionId, cellIndex);

        // 10. Teletransporte de la expedición al punto de entrada (prioriza marcador 'entry_point' del NBT)
        double targetX;
        double targetY;
        double targetZ;

        Optional<BlockPos> entryMarker = session.getFirstMarkerPosition("entry_point");
        if (entryMarker.isPresent()) {
            BlockPos ep = entryMarker.get();
            targetX = ep.getX() + 0.5;
            targetY = ep.getY();
            targetZ = ep.getZ() + 0.5;
        } else {
            Vec3 entryOffset = layout.entryPoint();
            targetX = cellOrigin.getX() + entryOffset.x();
            targetY = cellOrigin.getY() + entryOffset.y();
            targetZ = cellOrigin.getZ() + entryOffset.z();
        }

        for (ServerPlayer player : party) {
            player.teleportTo(dungeonLevel, targetX, targetY, targetZ, Set.of(), player.getYRot(), player.getXRot(), true);
            player.sendSystemMessage(Component.literal("§6Has ingresado a: §f" + def.displayName().getString() + " §7[" + difficulty + "]"));
        }

        RpgPerfection.LOGGER.info("Sesion de mazmorra {} creada para {} miembros en celda {}", sessionId, party.size(), cellIndex);
    }

    private int allocateCellIndex() {
        if (!freeCellIndices.isEmpty()) {
            return freeCellIndices.poll();
        }
        return nextCellIndex++;
    }

    private void clearStructureArea(ServerLevel level, BlockPos min, BlockPos max) {
        BlockPos.betweenClosedStream(min, max).forEach(pos -> {
            if (!level.isEmptyBlock(pos)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        });
    }

    public void tick(MinecraftServer server) {
        if (this.activeSessions.isEmpty()) {
            return;
        }

        for (Iterator<Map.Entry<UUID, DungeonSession>> it = this.activeSessions.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, DungeonSession> entry = it.next();
            UUID sessionId = entry.getKey();
            DungeonSession session = entry.getValue();

            // 1. Barrera de seguridad: expulsar jugadores no autorizados que crucen el perímetro de la celda
            List<ServerPlayer> playersInCell = session.getLevel().getEntitiesOfClass(
                ServerPlayer.class,
                session.getCellBounds()
            );
            for (ServerPlayer p : playersInCell) {
                if (!session.getPartyMembers().contains(p.getUUID())) {
                    teleportToOverworldSpawn(p);
                    p.sendSystemMessage(Component.literal("§cHas sido expulsado: Esta mazmorra pertenece a otra expedición.").withStyle(ChatFormatting.RED));
                }
            }

            // 2. Tick de la sesión
            session.tick();

            // 3. Manejo de cierre cuando finaliza (completada o fallida)
            DungeonSessionState state = session.getState();
            if (state == DungeonSessionState.COMPLETED || state == DungeonSessionState.FAILED) {
                int timer = this.teardownTimers.getOrDefault(sessionId, 0) + 1;
                this.teardownTimers.put(sessionId, timer);

                // Desalojar tras 60 segundos (1200 ticks) de gracia o inmediatamente si todos salieron
                boolean allLeft = session.getAlivePartyMembers().isEmpty();
                if (allLeft || timer >= 1200) {
                    endSession(sessionId, state == DungeonSessionState.COMPLETED);
                }
            }
        }
    }

    public synchronized void endSession(UUID sessionId, boolean success) {
        DungeonSession session = this.activeSessions.remove(sessionId);
        if (session == null) {
            return;
        }

        this.teardownTimers.remove(sessionId);
        Integer cellIndex = this.sessionCellIndices.remove(sessionId);

        // 1. Retornar a los jugadores a sus coordenadas previas
        if (this.server != null) {
            for (UUID playerUuid : session.getPartyMembers()) {
                ServerPlayer player = this.server.getPlayerList().getPlayer(playerUuid);
                if (player != null && player.level() == session.getLevel()) {
                    GlobalPos returnPos = session.getReturnPositions().get(playerUuid);
                    if (returnPos != null) {
                        ServerLevel targetLevel = this.server.getLevel(returnPos.dimension());
                        if (targetLevel != null) {
                            BlockPos bp = returnPos.pos();
                            player.teleportTo(targetLevel, bp.getX() + 0.5, bp.getY(), bp.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
                        } else {
                            teleportToOverworldSpawn(player);
                        }
                    } else {
                        teleportToOverworldSpawn(player);
                    }
                }
            }
        }

        // 2. Limpieza de entidades, puertas y chunk tickets
        session.cleanup();

        // 3. Vaciado de la celda y reincorporación al pool de disponibles
        if (cellIndex != null) {
            BlockPos cellOrigin = session.getCellOrigin();
            clearStructureArea(session.getLevel(), cellOrigin, cellOrigin.offset(64, 40, 64));
            this.freeCellIndices.offer(cellIndex);
        }

        RpgPerfection.LOGGER.info("DungeonSession {} finalizada y celda {} liberada al pool.", sessionId, cellIndex);
    }

    private void teleportToOverworldSpawn(ServerPlayer player) {
        if (this.server != null) {
            TeleportTransition transition = player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
            player.teleportTo(
                transition.newLevel(),
                transition.position().x(),
                transition.position().y(),
                transition.position().z(),
                Set.of(),
                transition.yRot(),
                transition.xRot(),
                true
            );
        }
    }

    public void onEntityDeath(LivingEntity entity, net.minecraft.world.damagesource.DamageSource damageSource) {
        if (this.activeSessions.isEmpty()) {
            return;
        }

        ServerPlayer killer = damageSource.getEntity() instanceof ServerPlayer sp ? sp : null;
        for (DungeonSession session : this.activeSessions.values()) {
            if (session.getLevel() == entity.level()) {
                session.onMobKilled(entity, killer);
            }
        }
    }

    public void onServerStopping() {
        for (UUID sessionId : new ArrayList<>(this.activeSessions.keySet())) {
            endSession(sessionId, false);
        }
        this.activeSessions.clear();
        this.sessionCellIndices.clear();
        this.freeCellIndices.clear();
        this.teardownTimers.clear();
    }

    public Optional<DungeonSession> getSession(UUID sessionId) {
        return Optional.ofNullable(this.activeSessions.get(sessionId));
    }

    public Collection<DungeonSession> getActiveSessions() {
        return Collections.unmodifiableCollection(this.activeSessions.values());
    }
}
