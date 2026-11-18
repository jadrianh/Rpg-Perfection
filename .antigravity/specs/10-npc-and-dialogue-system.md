# Especificación Técnica: Sistema de NPCs y Diálogos Desacoplados

## 1. Visión General
El sistema de NPCs (`NpcEntity`) y Diálogos (`DialogueTree`) de `rpg-perfection` proporciona una suite completa para la creación, configuración visual, asignación de comportamiento y gestión de árboles de diálogo completamente independientes y únicos por cada entidad.

## 2. Arquitectura y Desacoplamiento

### 2.1. Identificadores Únicos Basados en UUID
- Cada NPC se crea con un `UUID` (`UUID.randomUUID().toString()`) único e irrepetible.
- Los árboles de diálogo por defecto se vinculan como `<uuid>_tree`, evitando colisiones con archivos globales o plantillas compartidas (`dialogue_default.json`).

### 2.2. Ciclo de Vida y Gestión de Memoria (`LIVE_ENTITIES`)
- **Registro:** [`NpcManager.registerLiveEntity(id, entity)`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/NpcManager.java) almacena la referencia en vivo.
- **Desregistro Automático:** [`NpcEntity.remove(Entity.RemovalReason)`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/NpcEntity.java) desregistra la entidad automáticamente cuando el chunk se descarga (`UNLOADED_TO_CHUNK`) o es eliminada, previniendo fugas de memoria (`memory leaks`).
- **Sincronización Maestra (JSON vs Chunk NBT):** Al cargarse el chunk, [`NpcEntity.readAdditionalSaveData()`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/NpcEntity.java) sincroniza todas sus propiedades visuales y de configuración desde `rpg_npcs.json`. Si la entidad fue eliminada mientras el chunk estaba descargado, se autodestruye (`this.discard()`) inmediatamente.

### 2.3. Limpieza de Archivos Huérfanos
- Al eliminar un NPC mediante [`NpcManager.removeNpc(id)`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/NpcManager.java), si el árbol de diálogo `<id>_tree` no es compartido por otros NPCs ni es el diálogo por defecto, su archivo `.json` en `config/dialogues/` se elimina de forma limpia.

## 3. Estructura de GUIs (`NpcSpawnScreen` y `NpcEditorScreen`)

Ambas interfaces comparten una arquitectura de 3 pestañas coherentes:

### Pestaña 1: General
- **Nombre Visible:** `EditBox` con selector lateral de color Minecraft (`TextColorOption`).
- **Subtítulo / Rol:** `EditBox` opcional con selector lateral de color.
- **Identificador (UUID):** Visualización del UUID y botón `[UUID]` para regenerar un UUID fresco en el spawner.
- **Árbol de Diálogo:** `EditBox` para el ID del árbol y botón `[✏ Árbol]` para editar los nodos de diálogo en tiempo real.
- **Grupo / Categoría:** `CycleButton` (`DEFAULT`, `PLAZA`, `INTERIOR`, `EXTERIOR`, `GUARDIAS`, `COMERCIO`, `TABERNA`).

### Pestaña 2: Apariencia 3D
- **Modelo 3D:** `CycleButton` conectado a [`NpcModelRegistry`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/registry/NpcModelRegistry.java).
- **Textura:** `CycleButton` dinámico según las texturas registradas para el modelo seleccionado.
- **Tamaño / Escala:** `CycleButton` con escalas de `0.50x` a `3.00x`.
- **Rotación Yaw (Horizontal):** `EditBox` numérico (0° a 360°), botón rápido `[+45°]` y botón inteligente `[Mirar a mí]`.
- **Inclinación Pitch (Vertical):** `EditBox` numérico (-45° a +45°) con botones de ajuste `[-15°]`, `[0°]` y `[+15°]`.

### Pestaña 3: Comportamiento & Físicas
- **Modo de Mirada:** `CycleButton` (`Seguir al jugador` vs `Estático (Fijo)`).
- **Rango de Detección:** `CycleButton` con distancias configurables (2, 4, 6, 8, 12, 16 bloques), sincronizado dinámicamente con `LookAtPlayerGoal`.
- **Placa de Nombre:** `CycleButton` (`Siempre Visible`, `Al Apuntar (Hover)`, `Oculta`).
- **Gravedad:** `CycleButton` (`Con Gravedad`, `Sin Gravedad (Flotante)`).
- **Sonido al Interactuar:** `CycleButton` con presets de [`NpcSoundRegistry`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/entity/npc/registry/NpcSoundRegistry.java) y botón `[Play]` de previsualización de audio.

## 4. Red y Payloads
- [`SpawnNpcAtTargetPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
- [`OpenNpcSpawnerPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
- [`OpenNpcEditorPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
- [`SaveNpcEditorPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
- [`DeleteNpcPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
- [`TeleportToNpcPayload`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/netcode/Payloads.java)
