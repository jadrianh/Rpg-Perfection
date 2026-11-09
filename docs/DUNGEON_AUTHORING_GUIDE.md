# Guía de Autoría de Mazmorras (SPEC-14 v3.0)
*Documentación oficial para Level Designers y Desarrolladores*
*Motor de Mazmorras de RPG-Perfection — Fabric 26.3 Snapshot / Java 25*

---

## 1. Filosofía de Diseño: Exploración Abierta y Marcadores NBT

El motor de mazmorras de RPG-Perfection abandona el modelo rígido de encierros lineales obligatorios (estilo DMC) y la anotación manual de coordenadas numéricas en JSON. 

### Pilares Fundamentales:
1. **Exploración Abierta No Lineal:** La expedición puede recorrer libremente los pasillos y salas secundarias (`is_locked_arena: false`). Los jugadores pueden replegarse, flanquear o elegir qué ala explorar primero.
2. **Puerta del Jefe como Única Barrera Global:** La entrada a la arena del Boss (`boss_door_marker_tag`) comienza sellada y se abre automáticamente solo cuando la party cumple los objetivos globales (`boss_unlock_conditions`), como abatir a los minibosses guardianes o activar altares.
3. **Cero Coordenadas Manuales en JSON (Flujo NBT Marker):** El Level Designer no anota números de coordenadas en el archivo JSON. Todas las posiciones (spawns de mobs, minibosses, jefes, puertas, portales y zonas de activación) se definen colocando entidades invisibles `minecraft:marker` directamente dentro del mapa con `/summon marker`. Al instanciar la mazmorra, el motor escanea los marcadores por sus Tags NBT, indexa sus posiciones relativas y los descarta del mundo.
4. **Pool de Variantes Ponderadas (`layouts`):** Cada mazmorra puede tener múltiples estructuras prefabricadas alternativas seleccionadas al azar mediante pesos relativos (`weight`).
5. **Categorías de Progresión Real en Botín:** El sistema de preview y entrega de botín refleja fielmente los cuatro niveles de recompensas del RPG: Jefe, Minijefes, Cofres del Mundo (con ratios de artefactos 60/30/10) y Drops Menores.

---

## 2. Flujo de Trabajo del Level Designer (In-Game con Marcadores)

```mermaid
flowchart TD
    A["1. Construir Mapa en Mundo Dev"] --> B["2. Colocar Marcadores /summon marker con Tags"]
    B --> C["3. Guardar Estructura NBT con Structure Block"]
    C --> D["4. Ubicar NBT en data/rpg-perfection/structure/dungeon/"]
    D --> E["5. Configurar JSON con layouts, objetivos y loot"]
    E --> F["6. Recargar /reload y Probar con DungeonGateway"]
```

### 2.1. Catálogo de Marcadores (`minecraft:marker`)

El diseñador solo debe pararse en el bloque deseado y ejecutar el comando correspondiente. El motor reconoce los siguientes tags:

| Propósito | Comando In-Game | Descripción en el Motor |
|---|---|---|
| **Punto de Entrada** | `/summon marker ~ ~ ~ {Tags:["entry_point"]}` | Lugar exacto donde aterriza la expedición al teletransportarse a la mazmorra. |
| **Puerta del Jefe** | `/summon marker ~ ~ ~ {Tags:["boss_door"]}` | Colocar en cada bloque que forma la verja o barrera de la arena. El motor los rellena al inicio y los restaura a aire al cumplir los objetivos. |
| **Puerta de Arena Opcional** | `/summon marker ~ ~ ~ {Tags:["door_desafio"]}` | Solo para salas de desafío opcionales que tengan `is_locked_arena: true`. |
| **Spawn de Mobs** | `/summon marker ~ ~ ~ {Tags:["sp_cave_left"]}` | Posiciones donde aparecerán las oleadas de enemigos comunes. |
| **Spawn de Miniboss** | `/summon marker ~ ~ ~ {Tags:["sp_matriarch_left"]}` | Posición del guardián o miniboss asociado a un `target_key`. |
| **Spawn del Jefe Final** | `/summon marker ~ ~ ~ {Tags:["boss_spawn"]}` | Punto central donde se invocará al Jefe Final (`spawn_boss`). |
| **Zona de Activación (Centro)** | `/summon marker ~ ~ ~ {Tags:["trigger_cave_left"]}` | Centro del área que activa las oleadas de la sala. Se complementa con `trigger_radius` en el JSON. |
| **Zona de Activación (Caja)** | `/summon marker ~ ~ ~ {Tags:["room1_min"]}`<br>`/summon marker ~ ~ ~ {Tags:["room1_max"]}` | Define esquinas opuestas de una sala si se requiere un volumen rectangular exacto sin números en JSON. |
| **Altar / Checkpoint** | `/summon marker ~ ~ ~ {Tags:["checkpoint_altar"]}` | Altar que la party debe alcanzar o activar para desbloquear la puerta del jefe. |
| **Portal de Salida** | `/summon marker ~ ~ ~ {Tags:["exit_portal"]}` | Ubicación donde aparece el `DungeonGateway` de salida tras vencer al jefe. |

> [!TIP]
> **Puertas de Múltiples Bloques:** Para una verja de $3 \times 3$ bloques, simplemente coloca un marcador con el tag `boss_door` en cada uno de los 9 bloques. Al desbloquearse, el motor convertirá todos los bloques con ese tag en aire simultáneamente.

---

## 3. Especificación del JSON de Mazmorra (SPEC-14 v3.0)

Ubicación del archivo:
`src/main/resources/data/<namespace>/dungeons/<dungeon_id>.json`

### 3.1. Estructura Completa Anotada

```json
{
  "id": "rpg-perfection:deep_spider_nest",
  "display_name": "Nido Subterráneo de Voras",
  "description": "Un abismo subterráneo infestado de arácnidos ancestrales y capullos gigantescos. La reina Voras aguarda en las profundidades tras la puerta sellada.",
  "banner_texture": "rpg-perfection:textures/gui/dungeon/banner_spider_nest.png",
  "icon_item": "rpg-perfection:voras_bow",
  "min_players": 1,
  "max_players": 4,
  "time_limit_seconds": 1800,

  "difficulties": {
    "NORMAL": {
      "display_name": "Normal",
      "health_multiplier": 1.0,
      "damage_multiplier": 1.0,
      "loot_multiplier": 1.0,
      "xp_multiplier": 1.0
    },
    "HEROIC": {
      "display_name": "Heroico",
      "health_multiplier": 1.5,
      "damage_multiplier": 1.4,
      "loot_multiplier": 1.5,
      "xp_multiplier": 1.5
    },
    "MYTHIC": {
      "display_name": "Mítico",
      "health_multiplier": 2.5,
      "damage_multiplier": 2.0,
      "loot_multiplier": 3.0,
      "xp_multiplier": 2.5
    }
  },

  "loot_preview": {
    "boss_loot": [
      {
        "item_id": "rpg-perfection:voras_bow",
        "count": 1,
        "rarity": "SPECIAL",
        "display_name": "Arco de Voras",
        "drop_chance": "15%"
      },
      {
        "item_id": "rpg-perfection:voras_tombstone_shield",
        "count": 1,
        "rarity": "SPECIAL",
        "display_name": "Escudo Lápida de Voras",
        "drop_chance": "15%"
      },
      {
        "item_id": "rpg-perfection:slot_rune",
        "count": 1,
        "rarity": "EPIC",
        "display_name": "Runa de Ranura",
        "drop_chance": "35%"
      }
    ],
    "miniboss_loot": [
      {
        "item_id": "rpg-perfection:barrel_rune",
        "count": 1,
        "rarity": "RARE",
        "display_name": "Runa de Barril",
        "drop_chance": "50%"
      },
      {
        "item_id": "rpg-perfection:scrap_shard",
        "count": 3,
        "rarity": "UNCOMMON",
        "display_name": "Fragmento de Desguace",
        "drop_chance": "80%"
      },
      {
        "item_id": "rpg-perfection:dungeon_key",
        "count": 1,
        "rarity": "RARE",
        "display_name": "Llave de Cripta Antigua",
        "drop_chance": "60%"
      },
      {
        "item_id": "minecraft:diamond",
        "count": 2,
        "rarity": "RARE",
        "display_name": "Diamante",
        "drop_chance": "75%"
      }
    ],
    "chest_loot": [
      {
        "item_id": "rpg-perfection:broken_totem",
        "count": 1,
        "rarity": "COMMON",
        "display_name": "Tótem Quebrado (Artefacto)",
        "drop_chance": "60%"
      },
      {
        "item_id": "rpg-perfection:ancient_necklace",
        "count": 1,
        "rarity": "RARE",
        "display_name": "Collar Ancestral (Artefacto)",
        "drop_chance": "30%"
      },
      {
        "item_id": "rpg-perfection:spider_queen_relic",
        "count": 1,
        "rarity": "SPECIAL",
        "display_name": "Reliquia de la Reina Araña",
        "drop_chance": "10%"
      },
      {
        "item_id": "minecraft:emerald",
        "count": 8,
        "rarity": "UNCOMMON",
        "display_name": "Esmeralda",
        "drop_chance": "100%"
      },
      {
        "item_id": "minecraft:golden_apple",
        "count": 1,
        "rarity": "RARE",
        "display_name": "Manzana Dorada",
        "drop_chance": "40%"
      }
    ],
    "mob_loot": [
      {
        "item_id": "minecraft:string",
        "count": 4,
        "rarity": "COMMON",
        "display_name": "Hilo",
        "drop_chance": "100%"
      },
      {
        "item_id": "minecraft:spider_eye",
        "count": 2,
        "rarity": "COMMON",
        "display_name": "Ojo de Araña",
        "drop_chance": "80%"
      },
      {
        "item_id": "rpg-perfection:soul_shard",
        "count": 1,
        "rarity": "UNCOMMON",
        "display_name": "Fragmento de Alma",
        "drop_chance": "25%"
      }
    ]
  },

  "boss_unlock_conditions": {
    "mode": "ALL",
    "requirements": [
      {
        "type": "kill_named_targets",
        "target_keys": [
          "matriarch_left",
          "matriarch_right"
        ]
      }
    ]
  },

  "layouts": [
    {
      "variant_id": "crypt",
      "display_subtitle": "Cripta Ancestral",
      "weight": 50,
      "structure": "rpg-perfection:dungeon/spider_crypt",
      "entry_point": [10.0, 2.0, 10.0],
      "boss_door_marker_tag": "boss_door",
      "rooms": [
        {
          "id": "spider_cave_left",
          "trigger_marker": "trigger_cave_left",
          "trigger_radius": 15.0,
          "is_locked_arena": false,
          "on_enter": [
            {
              "type": "send_title",
              "title": "§c§lAla Oeste: Caverna Tóxica",
              "subtitle": "§7La matriarca acecha en las telarañas"
            }
          ],
          "waves": [
            {
              "delay_ticks": 20,
              "spawns": [
                {
                  "marker_tag": "sp_cave_left",
                  "entity_type": "rpg-perfection:dungeon_spider",
                  "count": 4
                },
                {
                  "marker_tag": "sp_matriarch_left",
                  "entity_type": "rpg-perfection:soul_corrupted_skeleton",
                  "count": 1,
                  "target_key": "matriarch_left"
                }
              ]
            }
          ],
          "on_cleared": [
            {
              "type": "send_title",
              "title": "§a§l¡Matriarca Caída!",
              "subtitle": "§7Un sello de la puerta central se ha quebrado"
            }
          ]
        },
        {
          "id": "spider_cave_right",
          "trigger_marker": "trigger_cave_right",
          "trigger_radius": 15.0,
          "is_locked_arena": false,
          "on_enter": [
            {
              "type": "send_title",
              "title": "§c§lAla Este: Galería de Capullos",
              "subtitle": "§7La matriarca guarda la entrada oriental"
            }
          ],
          "waves": [
            {
              "delay_ticks": 20,
              "spawns": [
                {
                  "marker_tag": "sp_cave_right",
                  "entity_type": "rpg-perfection:dungeon_spider",
                  "count": 4
                },
                {
                  "marker_tag": "sp_matriarch_right",
                  "entity_type": "rpg-perfection:soul_corrupted_zombie",
                  "count": 1,
                  "target_key": "matriarch_right"
                }
              ]
            }
          ],
          "on_cleared": [
            {
              "type": "send_title",
              "title": "§a§l¡Matriarca Caída!",
              "subtitle": "§7Un sello de la puerta central se ha quebrado"
            }
          ]
        },
        {
          "id": "boss_arena",
          "trigger_marker": "trigger_boss_arena",
          "trigger_radius": 20.0,
          "is_locked_arena": true,
          "on_enter": [
            {
              "type": "lock_door",
              "marker_tag": "boss_door"
            },
            {
              "type": "spawn_boss",
              "marker_tag": "boss_spawn",
              "entity_type": "rpg-perfection:voras_boss",
              "base_health": 350.0
            },
            {
              "type": "send_title",
              "title": "§4§l¡REINA VORAS!",
              "subtitle": "§c¡La dueña del abismo despierta!"
            }
          ],
          "waves": [],
          "on_cleared": [
            {
              "type": "unlock_door",
              "marker_tag": "boss_door"
            },
            {
              "type": "open_exit_portal",
              "marker_tag": "exit_portal"
            },
            {
              "type": "send_title",
              "title": "§6§l¡MAZMORRA CONQUISTADA!",
              "subtitle": "§eEl portal de escape ha aparecido"
            }
          ]
        }
      ]
    },
    {
      "variant_id": "canyon",
      "display_subtitle": "Cañón Profundo",
      "weight": 30,
      "structure": "rpg-perfection:dungeon/spider_canyon",
      "entry_point": [5.0, 2.0, 5.0],
      "boss_door_marker_tag": "boss_door",
      "rooms": []
    },
    {
      "variant_id": "flooded",
      "display_subtitle": "Abismo Inundado",
      "weight": 20,
      "structure": "rpg-perfection:dungeon/spider_flooded",
      "entry_point": [12.0, 2.0, 8.0],
      "boss_door_marker_tag": "boss_door",
      "rooms": []
    }
  ]
}
```

---

## 4. Requerimientos de Desbloqueo del Jefe (`boss_unlock_conditions`)

El `BossObjectiveTracker` evalúa el cumplimiento de las condiciones en tiempo real y notifica el progreso a través de la **Action Bar** de la party (ej. `Objetivo: Matriarcas eliminadas (1/2)`):

| Tipo de Requisito (`type`) | Parámetros | Comportamiento |
|---|---|---|
| `kill_named_targets` | `target_keys`: `["matriarch_left", "matriarch_right"]` | Monitorea la baja de entidades invocadas con ese `target_key` específico. Ideal para guardianes en diferentes alas del mapa. |
| `reach_checkpoint` | `marker_tag`: `"altar_norte"` | Se completa cuando cualquier miembro de la expedición entra en el radio de 3 bloques del marcador de altar. |
| `collect_items` | `item_id`: `"rpg-perfection:spider_essence"`<br>`count`: `3` | Escanea los inventarios de toda la party cada segundo buscando que reúnan la cantidad requerida de dicho ítem de misión. |
| `clear_specific_rooms` | `room_ids`: `["sala_trampas"]` | Se cumple cuando las salas técnicas o arenas indicadas han superado todas sus oleadas. |

Al satisfacerse las condiciones (bajo modo `ALL` o `ANY`), el motor:
1. Ejecuta automáticamente `unlock_door` sobre todos los bloques con el tag `boss_door_marker_tag`.
2. Reproduce el sonido ceremonial `minecraft:block.end_portal.spawn`.
3. Envía el título en pantalla: **"¡PUERTA DEL JEFE DESBLOQUEADA!"**.

---

## 5. Catálogo de Acciones del Motor (`DungeonAction`)

Todas las acciones se basan en **Tags de Marcadores**:

- **`lock_door`:**
  - Parámetros: `marker_tag` (ej. `"boss_door"`), `block` (opcional, por defecto `"minecraft:iron_bars"`).
  - Rellena todos los bloques con ese marcador por el bloque sólido configurado.
- **`unlock_door`:**
  - Parámetros: `marker_tag` (ej. `"boss_door"`).
  - Restaura los bloques del marcador a su estado previo (o `minecraft:air`).
- **`spawn_boss`:**
  - Parámetros: `marker_tag` (ej. `"boss_spawn"`), `entity_type` (ej. `"rpg-perfection:voras_boss"`), `base_health` (ej. `350.0`).
  - Invoca al jefe en la posición del marcador, escala sus atributos según la dificultad y lo vincula al trackeo de victoria de la sesión.
- **`spawn_entity`:**
  - Parámetros: `marker_tag`, `entity_type`, `count`, `target_key` (opcional).
  - Invoca entidades auxiliares o patrullas en los marcadores designados.
- **`open_exit_portal`:**
  - Parámetros: `marker_tag` (ej. `"exit_portal"`).
  - Materializa el `DungeonGatewayBlock` interactivo para que los jugadores regresen al Overworld y concluyan la sesión con éxito.
- **`send_title`:**
  - Parámetros: `title`, `subtitle`.
  - Muestra avisos visuales inmersivos a la party.
- **`play_sound`:**
  - Parámetros: `sound`, `volume`, `pitch`.
  - Emite efectos de audio envolventes a los miembros de la sesión.

---

## 6. Guía Rápida para Diseñadores: Errores Evitados

> [!IMPORTANT]
> **No inventes coordenadas manuales:** Usa `/summon marker ~ ~ ~ {Tags:["mi_tag"]}` in-game. El motor se encarga de calcular todo matemáticamente en relación con la esquina $(0,0,0)$ de la estructura.

> [!TIP]
> **Exploración No Lineal:** Deja que los pasillos conecten libremente las alas de la mazmorra. Coloca las matriarcas o guardianes al final de cada ala con `target_key` y deja que los jugadores decidan el orden de ataque sin encerrarlos en cada habitación.

> [!WARNING]
> **El tag del marcador de la puerta:** Debe coincidir exactamente entre el comando in-game (`{Tags:["boss_door"]}`) y el campo `"boss_door_marker_tag": "boss_door"` en el JSON del layout.
