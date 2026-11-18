Actúa como Desarrollador Senior de Mods para Fabric (Minecraft 26.3 + Java 25).

Tu objetivo es implementar el núcleo del Dungeon Engine correspondiente a la SPEC-14 v3.0: arquitectura Data-Driven con exploración abierta por objetivos de desbloqueo de Boss (sin encierros tipo DMC obligatorios), terminal de entrada con interfaz gráfica interactiva (DungeonTerminalScreen con banner, selector de dificultad y visualizador de loot pool por pestañas), pool de layouts NBT ponderados, retención forzada de chunks, blindaje contra despawn vanilla y reciclaje limpio de celdas.

Desarrolla las siguientes capas técnicas en el proyecto rpg-perfection:

1. DEFINICIÓN DE DATOS, OBJETIVOS Y PREVIEW DE LOOT (src/main/java/com/rpg/dungeon/data/)
   - Implementa clases y records inmutables:
     * DungeonDefinition:
       - id (Identifier), displayName (Component), description (Component), bannerTexture (Identifier), iconItem (Item), minPlayers, maxPlayers, timeLimitSeconds.
       - difficulties (Map<String, DifficultyModifier>): multiplicadores de salud, daño y drops.
       - lootPreview: LootPreviewData con listas clasificadas de ItemStacks/componentes de recompensa para:
         * bossLoot (Runas, armas/escudos legendarios).
         * minibossLoot (Fragmentos, llaves, gemas).
         * chestLoot (Ratios 60/30/10 de artefactos).
         * mobLoot (Materiales y consumibles comunes).
       - bossUnlockConditions: BossUnlockRequirementGroup (mode: ALL o ANY) con lista de DungeonRequirement:
         * 'kill_named_targets': lista de targetKeys obligatorios (ej. matriarcas o minibosses).
         * 'reach_checkpoint': markerTag de punto de control o altar que debe ser activado.
         * 'collect_items': itemId y count requerido que la party debe reunir durante la incursión.
         * 'clear_specific_rooms': roomIds requeridos (opcional si alguna sala técnica sí requiere limpieza).
       - layouts: List<DungeonLayoutDefinition> con selectRandomLayout(RandomSource random) por suma de pesos.
     * DungeonLayoutDefinition: variantId (String), displaySubtitle (String), weight (int), structure (Identifier), entryPoint (Vec3), bossDoorMarkerTag (String), rooms (List<DungeonRoom>).
     * DungeonRoom: id (String), triggerBox (AABB local), isLockedArena (boolean: si es false, los jugadores entran y salen libremente sin bloquear puertas), onEnter (List<DungeonAction>), waves (List<DungeonWave>), onCleared (List<DungeonAction>).
     * DungeonWave: delayTicks (int), spawns (List<DungeonMobSpawn> con markerTag, entityType Identifier, count, y targetKey opcional para rastrear minibosses/objetivos).
     * DungeonAction: record discriminado por 'type':
       - 'lock_door': markerTag, block (BlockState).
       - 'unlock_door': markerTag.
       - 'spawn_boss': bossType (Identifier dinámico), markerTag, baseHealth.
       - 'spawn_entity': entityType (Identifier), markerTag, count, targetKey.
       - 'send_title': title (Component), subtitle (Component).
       - 'play_sound': sound (Identifier), volume, pitch.
       - 'open_exit_portal': markerTag.

2. TERMINAL DE ENTRADA, RED Y GUI DE EXPEDICIÓN (src/main/java/com/rpg/dungeon/block/ y client/)
   - Bloque Físico Colocable: DungeonGatewayBlock (y su BlockEntity DungeonGatewayBlockEntity)
     * No depende de generación procedural en el mundo. El administrador o mapa lo coloca en coordenadas designadas (aldeas, templos, cuevas).
     * Guarda el dungeonId configurado en sus datos NBT.
     * Al hacer clic derecho (interacción):
       - Si el jugador está en cliente o servidor, sincroniza y abre DungeonTerminalScreen pasando la DungeonDefinition y el estado de la party cercana.
   - Paquetes de Red (Payloads):
     * OpenDungeonTerminalS2CPayload: envía metadatos de la mazmorra, banner, dificultades y loot pools al cliente.
     * StartDungeonC2SPayload: el líder envía la dificultad elegida y la posición del bloque gateway.
   - Pantalla Cliente (DungeonTerminalScreen):
     * Renderiza banner superior panorámico (ej. 256x64 px) desde bannerTexture.
     * Muestra título, descripción y badges de requisitos (tiempo, jugadores recomendados).
     * Selector interactivo de dificultad: botones para Normal, Heroico y Mítico actualizando los modificadores visuales en pantalla.
     * Panel de Recompensas (Loot Pool Preview):
       - Sistema de pestañas intercambiables: [Jefe] | [Minijefes] | [Cofres (60/30/10)] | [Mobs].
       - Renderiza la cuadrícula de items con slots de Minecraft, cantidad y tooltips descriptivos al posar el cursor.
     * Botón Principal "Iniciar Expedición":
       - Valida que el jugador tenga los requisitos/llaves.
       - Envía StartDungeonC2SPayload al servidor y cierra la interfaz.

3. SESIÓN DE MAZMORRA Y SEGUIMIENTO DE OBJETIVOS (src/main/java/com/rpg/dungeon/session/DungeonSession.java)
   - Ciclo de Vida y Despliegue:
     * Celdas aisladas en dimensión 'rpg:dungeons' o coordenadas lejanas ($X = index \times 512, Y = -50, Z = 0$).
     * Vaciado previo en boundingBoxTotal reemplazando por Blocks.AIR para evitar colisiones con roca o lava previa.
     * Estampa el NBT seleccionado, escanea y mapea todos los marcadores 'minecraft:marker' por sus Tags NBT, y luego los descarta del mundo.
     * Aplica ChunkTicketType forzado sobre todos los chunks del bounding box durante la sesión.
     * Coloca la barrera inicial en 'bossDoorMarkerTag' bloqueando el acceso a la arena del Jefe.
   - Gestor de Objetivos del Jefe (BossObjectiveTracker):
     * Monitorea el progreso de bossUnlockConditions en tiempo real.
     * Registra bajas de entidades que tengan targetKey asignado (ej. matriarcas/minibosses eliminados).
     * Registra activación de checkpoints o ítems de misión recogidos por miembros de la party.
     * Muestra el progreso en la barra de acción (Action Bar) de la party al actualizarse (ej. "Objetivo: Matriarcas eliminadas (1/2)").
     * Al cumplirse todas las condiciones: ejecuta 'unlock_door' en bossDoorMarkerTag, reproduce sonido ceremonial y emite título a la party: "§6¡El camino al Jefe Final ha sido desbloqueado!".
   - Blindaje y Despawn:
     * A toda entidad hostil invocada se le asigna mob.setPersistenceRequired().
     * Rastreo en activeTrackedEntities limpiando referencias muertas o descartadas.
   - Arena del Boss y Victoria:
     * La arena del Boss se activa cuando la party entra a su triggerBox una vez abierta la puerta.
     * Invoca al jefe configurado ('spawn_boss' dinámico), monitorea su muerte y detona 'on_boss_death', activando la tumba ceremonial, el cofre y el portal de salida.
   - Derrota y Desconexiones:
     * Almacena playerReturnPoints (GlobalPos previa) de cada miembro.
     * Si toda la party muere simultáneamente (wipeout) o se agota el tiempo: finaliza la sesión en derrota y desaloja al Overworld.
     * Maneja desconexiones inesperadas persistiendo el punto de retorno en el login del jugador.

4. GESTOR GLOBAL Y CONTROL DE ACCESO (src/main/java/com/rpg/dungeon/session/DungeonSessionManager.java)
   - Singleton en el servidor:
     * 'createSessionFromGateway(ServerPlayer leader, BlockPos gatewayPos, Identifier dungeonId, String difficulty)':
       - Detecta a todos los jugadores en un radio de 8 bloques alrededor del gatewayPos y valida el tamaño de party (min/max).
       - Consume la llave del inventario del líder.
       - Asigna celda espacial, selecciona variante de layout ponderada y levanta DungeonSession.
       - Guarda los puntos de origen y teletransporta al grupo al entryPoint de la mazmorra.
     * 'endSession(UUID sessionId, boolean success)':
       - Teletransporta a los miembros de vuelta a sus GlobalPos registradas.
       - Mata y limpia cualquier entidad residual en la celda.
       - Rellena boundingBoxTotal con aire, libera los chunk tickets y reincorpora la celda al pool de disponibles.
     * Barrera de Seguridad: repele o expulsa a cualquier jugador ajeno a la sesión que intente traspasar la celda.

5. VERIFICACIÓN Y COMPILACIÓN
   - Genera el archivo data-driven 'src/main/resources/data/rpg-perfection/dungeons/deep_spider_nest.json' configurado con:
     * Banner y preview de recompensas (Voras Bow, Voras Shield, Runas, Fragmentos de desguace).
     * bossUnlockConditions exigiendo eliminar a los 2 minibosses guardianes ('spider_matriarch_left', 'spider_matriarch_right') antes de abrir la puerta de Voras.
     * 3 layouts NBT (crypt, canyon, flooded).
   - Registra DungeonGatewayBlock y sus items en ModBlocks y ModItems.
   - Ejecuta './gradlew compileJava compileClientJava build' garantizando compilación limpia y sin advertencias en Java 25 y Fabric 26.3.