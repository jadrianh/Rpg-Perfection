# Plan Maestro de Integración Modular: Eternal Caves (Fabric 26.3 / Java 25)

Este plan establece una estrategia de implementación **estrictamente aislada por bioma**, evitando entrelazar dependencias cruzadas y reduciendo al mínimo la sobrecarga cognitiva y posibles errores de compilación o deserialización de datos.

---

## Arquitectura Base y Stack del Proyecto
- **Motor / Versión:** Minecraft `26.3` (Java 25).
- **Modloader:** Fabric Loader `0.20.1` + Fabric API `0.165.0+26.3`.
- **Estructura de Fuentes:** Separación estricta `src/main` (lógica común/servidor) y `src/client` (renderers, modelos, pantallas).
- **Librería de Animación:** AzureLib `4.1.1` (`AzEntityRenderer`, `AzEntityRendererConfig`, `AzEntityAnimator`).
- **Arquitectura de Entidades (Híbrida C):**
  - **Nivel 1 (Vanilla Reskin):** Reutiliza modelos vanilla (`CreeperModel`, `ZombieModel`, `SkeletonModel`, `SpiderModel`). Rendimiento puro.
  - **Nivel 2 (Java Nativo):** Fauna menor/ambiente con `HierarchicalModel` exportado de Blockbench a Java (`createBodyLayer()`).
  - **Nivel 3 (AzureLib 4.1.1):** Criaturas cinematográficas, jefes y mobs multi-segmentados.

---

## Índice de Fases

```
[Fase 0: Cimientos y Registro Base]
       │
       ├──► [Fase 1: Ice Cave (Grupo A)]
       │
       ├──► [Fase 2: Desert Cave (Grupo A)]
       │
       ├──► [Fase 3: Jungle Cave (Grupo A)]
       │
       ├──► [Fase 4: Swamp Cave (Grupo B)]
       │
       ├──► [Fase 5: Mesa Cave (Grupo B)]
       │
       └──► [Fase 6: Snowy Cave (Grupo B)]
```

---

## Fase 0: Cimientos y Registro Base
*Objetivo: Establecer los paquetes y namespaces sin contaminar ningún bioma.*
1. Definir namespace oficial (`rpg-perfection` o sub-paquete `com.rpg.caves`).
2. Tab Creativo dedicado o sub-categoría para las cuevas.
3. Conversor de scripts/utilidades para transformar NBT Little-Endian de Bedrock (`.mcstructure`) a Big-Endian Java (`.nbt`).

---

## Fase 1: Ice Cave (Grupo A) - [COMPLETADA]
*ID Bedrock:* `ice` | *Clima:* Frío extremo bajo cero | *Enfoque:* Hielo empaquetado, carámbanos y ruinas congeladas.

### 1. Bloques y Flora - [COMPLETADO]
- **Flora & Vegetación:**
  - [x] `ice_cabbage` (Bloque de cultivo `BonemealableBlock` + ítem de semilla `ice_cabbage_seeds`).
  - [x] `snowy_bush` y `snowy_grass` (Vegetación baja tipo `BushBlock` con soporte de tijeras).
  - [x] `snowy_cover` (Eliminado por completo según especificación).
  - [x] `icicle` (Estalactita y estalagmita unificada derivada de `SpeleothemBlock` con caída física y conexión natural).
- **Bloques:**
  - [x] Set completo de construcción de hielo: `packed_ice_bricks` (+ losas, escaleras, muros), `packed_ice_pillar`, `polished_packed_ice` (+ losas, escaleras, muros), `chiseled_packed_ice`, `cut_packed_ice`, `chiseled_packed_ice_pillar`, `chiseled_packed_ice_bricks`.
  - [x] Reemplazo de bloques artificiales en generación natural por `minecraft:calcite`.
  - [x] `frozen_treasure_chest` (Contenedor con loot table `rpg-perfection:chests/caves/ice_chest`).

### 2. Fauna (Estratificada Path C) - [COMPLETADO]
- **Nivel 1 (Vanilla Reskin):**
  - [x] `frozen_creeper` -> Extiende `Creeper`, usa `CreeperModel` + `frozen_creeper.png`. Explosión aplica `Slowness` y congelamiento. Inmune al congelamiento.
  - [x] `bleak_zombie` -> Extiende `Zombie`, usa `ZombieModel` + `bleak_zombie.png`. Inmune al congelamiento y ralentiza al impactar.
  - [x] `pale_spider` -> Extiende `Spider`, usa `SpiderModel` + `pale_spider.png`. Salto de caverna e inflige frío y lentitud.
- **Nivel 3 (AzureLib 4.1.1):**
  - [x] `yak` -> Mamífero lanudo neutral (40 HP), montable, ordeñable con cubo, reproducible con trigo. Dropea `yak_meat`, `cooked_yak_meat` y cuero.
  - [x] `specter` -> Mini-jefe volador hostil (120 HP), barra de jefe azul (`ServerBossEvent`), levitación, ataque en picada y desvanecimiento con spawn rate raro y balanceado.
  - [x] `ghost_bud` -> Brote espiritual flotante con 2 variantes cosméticas (`ghost_bud_0`, `ghost_bud_1`). Defiende la flora y responde al daño.

### 3. Estructuras y Worldgen - [COMPLETADO]
- **Estructuras NBT (14 convertidas y validadas al estándar Minecraft 26.3):**
  - [x] Esquema de paleta convertido a `id` y `properties` en minúsculas (corrigiendo el fallo donde todos los bloques cargaban como `minecraft:air`).
  - [x] Limpieza de propiedades de bloques en plantillas (`vertical_direction` en `icicle`, omisión de propiedad `type` obsoleta en escaleras, reemplazo de `snowy_cover` residual por `minecraft:air`).
  - [x] Verificado con `StructureTemplate.load`: todas las estructuras cargan entre 190 y 1800 bloques sólidos reales.
  - [x] `ice_ruin` (0-5) -> `rpg-perfection:structure/caves/ice/ice_ruin_*.nbt`
  - [x] `ice_spike_dungeon` (0-2) + `large_ice_spike_dungeon.0` + `ice_rune.0` -> `rpg-perfection:structure/caves/ice/*.nbt`
  - [x] `snow_ruin` (0-2) -> `rpg-perfection:structure/caves/ice/snow_ruin_*.nbt`
- **Generación Subterránea y Algoritmo de Cámaras de Cuevas:**
  - [x] [`CaveJigsawStructure.java`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/caves/worldgen/structure/CaveJigsawStructure.java) actualizado con detección volumétrica 3D y centrado espacial:
    - Despeje vertical continuo parametrizable (`min_vertical_clearance`): 6 bloques para ruinas menores, 10 para mazmorras y 12 para ruinas de nieve masivas sobre suelo sólido no sumergido.
    - Despeje horizontal radial parametrizable (`horizontal_clearance_radius`): 5 a 9 bloques evaluados en 8 puntos perimetrales e intermedios (mínimo 62% de apertura libre en alturas de cintura y elevación).
    - Centrado geométrico automático del Bounding Box de la estructura sobre el punto medio de la cavidad (`placePos = bestPos - midExtents`), evitando que piezas de 24 a 31 bloques queden desplazadas unilateralmente hacia paredes sólidas.
    - Adaptación de terreno configurada en `none` (eliminando `beard_box` que causaba el relleno de terreno sólido en cavidades naturales por el `Beardifier` de Minecraft).
    - Selección por puntuación de la cámara más amplia y espaciosa del chunk; ponderada con respecto a la altura objetivo de la distribución uniforme.
  - [x] Bioma subterráneo registrado: `rpg-perfection:ice_cave` con niebla helada (`#284d75`), cielo azul abismal (`#487ca3`), agua azul profundo y spawns ponderados de las criaturas de hielo.
    - Confinamiento multi-noise estricto en [`OverworldBiomeBuilderMixin.java`](file:///C:/Users/jadrianhz/Proyectos/Minecraft/development/rpg-perfection/src/main/java/com/rpg/mixin/OverworldBiomeBuilderMixin.java): inyectado exclusivamente en la franja climática `FROZEN_RANGE` (`temperatures[0]`, -1.0 a -0.45, correspondiente a biomas superficiales de nieve y picos helados). Se blindaron los intervalos no helados (`temperatures[1..4]`) para garantizar matemáticamente que las cavernas heladas jamás aparezcan bajo desiertos, sabanas, planicies, bosques o taigas templadas.

---

## Fase 2: Desert Cave (Grupo A)
*ID Bedrock:* `desert` | *Clima:* Árido caluroso | *Enfoque:* Dunas subterráneas, caliza, quicksand y momias.

### 1. Bloques y Flora
- **Flora & Vegetación:**
  - `saguaro_cactus` (Cactus ramificado de 3 bloques de alto).
  - `bulbous_cactus` (Cactus redondo de 1 bloque con daño por espinas).
  - `scorched_bush`, `palm_bush` y `roots` (arbustos y raizes vanilla).
  - `dry_bush` y `dry_reeds` (Arbustos desérticos).
  - `failling_sand` (arena que cae del techo).
  - Set de madera de palmera: `palm_log`, `palm_planks`, `palm_sapling`, `palm_leaves`.
- **Bloques & Minerales:**
  - `quicksand` (Arena movediza: entidad se hunde lentamente con asfixia).
  - `limestone` (+ baldosas, ladrillos, pilares, muros, escaleras).
  - `sand_layer`, `sandy_stone`, `sandstone_sledge`.
  - `ancient_sandstone_statue` y `mummy_treasure_chest`.
  - `ruby` (ya dentro del juego, solo agregar su spawn en este bioma).

### 2. Fauna (Estratificada)
- **Nivel 1 (Vanilla Reskin):**
  - `mummy_zombie` -> Extiende `Zombie`, usa `ZombieModel` equipado con armadura de momia completa. Aplica Fatiga de Minería al golpear.
  - `drought_skeleton` -> Extiende `AbstractSkeleton`, usa `SkeletonModel` + `drought_skeleton.png`. Dispara flechas de hambre.
  - `petrified_creeper` -> Extiende `Creeper`, textura de arenisca petrificada.
  - `scald_spider` -> Extiende `Spider`, textura rojiza/seca con probabilidad de prender fuego leve.
- **Nivel 2 (Java Nativo - HierarchicalModel):**
  - `jerboa` -> Pequeño roedor saltador del desierto.
  - `groundhog` -> Marmota que se esconde bajo tierra (`burrow`).
- **Nivel 3 (AzureLib 4.1.1):**
  - `sand_critter` -> Depredador de enjambre con animaciones de acecho en arena y salto violento.
  - `horned_snake` -> Serpiente cornuda articulada con movimiento sinusoidal y mordisco tóxico.
  - `screecher` -> Depredador chillón subterráneo con alas/garras articuladas.

### 3. Estructuras y Worldgen
- **Estructuras NBT:** `desert_camp` (0-3), `desert_ruin` (0-7), `desert_temple.0`, `palm_tree` (0-4).
- **Generación 3D Java:**
  - Bioma `rpg-perfection:desert_cave`.
  - Suelos de arena, techos de arenisca/caliza, lagunas subterráneas con papiro y oasis ocultos.

---

## Fase 3: Jungle Cave (Grupo A)
*ID Bedrock:* `jungle` | *Clima:* Húmedo y tropical | *Enfoque:* Selva subterránea, dunita verde y flora carnívora.

### 1. Bloques y Flora
- **Flora & Vegetación:**
  - `rafflesia` (Flor gigante con efecto de náusea/veneno a corta distancia).
  - `venus_flytrap` (Planta carnívora animada que muerde si se pisa).
  - `timberfungus` (Hongo de estante para troncos).
  - `thorn_vines` (Lianas espinosas trepables con daño).
  - `mist_vines` y `hanging_moss` (Lianas y musgo de techo).
  - `lush_bush`, `lush_grass`, `blushgrass` (Manto vegetal vivo).
- **Bloques & Minerales:**
  - `dunite` (+ variantes pulidas, ladrillos, cinceladas, escaleras, losas).
  - `overgrown_treasure_chest`.

### 2. Fauna (Estratificada)
- **Nivel 1 (Vanilla Reskin):**
  - `gnarl_skeleton` -> Extiende `AbstractSkeleton`, textura con enredaderas y musgo.
  - `blight_spider` -> Extiende `Spider`, textura tropical con veneno prolongado.
- **Nivel 2 (Java Nativo - HierarchicalModel):**
  - `toucan` -> Ave de selva subterránea con vuelo suave y graznidos.
  - `lumibug` -> Luciérnaga flotante emisora de luz.
- **Nivel 3 (AzureLib 4.1.1):**
  - `centipede` -> Ciempiés gigante articulado con patas independientes que trepa paredes.
  - `horned_snake` (variante jungla) y `screecher`.

### 3. Estructuras y Worldgen
- **Estructuras NBT:** `jungle_ruin` (0-3), árboles titánicos de jungla subterráneos `jungle_tree` (0-3).
- **Generación 3D Java:**
  - Bioma `rpg-perfection:jungle_cave`.
  - Columnas de dunita, techos de follaje espeso con lianas que caen hasta el suelo.

---

## Fase 4: Swamp Cave (Grupo B)
*ID Bedrock:* `swamp` | *Clima:* Pantanoso y lúgubre | *Enfoque:* Lodo quebradizo, manglares subterráneos y aguas turbias.

### 1. Bloques y Flora
- **Flora & Vegetación:**
  - `cattail` (Tifa / espadaña de agua poco profunda).
  - `roots` (Bloque de raíces colgantes y de suelo).
  - `mossy_cover` (Capa de musgo húmedo).
  - Integración de hojas y raíces de manglar vanilla (`mangrove_roots`, `muddy_mangrove_roots`).
- **Bloques & Minerales:**
  - Set de Lodo quebradizo: `brittle_mud`, `dirty_brittle_mud`, `mossy_brittle_mud`, `overgrown_brittle_mud`.
  - `mud_pebbles` y `wet_sand`.
  - Fósiles decorativos: `turtle_skeleton`, `fish_skeleton`, `large_fish_skeleton`.

### 2. Fauna (Estratificada)
- **Nivel 1 (Vanilla Reskin):**
  - `weaver_skeleton` -> Extiende `AbstractSkeleton`, lanza proyectiles con telarañas que atrapan.
  - `blight_spider` -> Reutiliza el reskin de araña de pantano.
  - Integración nativa de `minecraft:bogged` y `minecraft:slime`.
- **Nivel 2 (Java Nativo - HierarchicalModel):**
  - `cave_duck` -> Pato de caverna adaptado a nado y buceo.
  - `crayfish` -> Cangrejo de río pequeño comestible.
  - `bone_fish` -> Pez agresivo esquelético carnívoro.
- **Nivel 3 (AzureLib 4.1.1):**
  - `dustwraith` -> Espectro silente que acecha a distancia sin atacar al ser mirado.
  - `wayfarer` -> Criatura encapuchada mística de las profundidades (dropea `wayfarer_tear`).
  - `leviathan` -> Depredador ápice semi-acuático de gran tamaño (respetando amortiguación acuática y `dismountsUnderwater` según AGENTS.md).

### 3. Estructuras y Worldgen
- **Estructuras NBT:** `swamp_ruin` (0-3), `swamp_tree` (0-4).
- **Generación 3D Java:**
  - Bioma `rpg-perfection:swamp_cave`.
  - Encharcamientos profundos con fango y raíces de manglar expuestas.

---

## Fase 5: Mesa Cave (Grupo B)
*ID Bedrock:* `badlands` | *Clima:* Cálido mineral | *Enfoque:* Estratos geológicos de terracota y puestos mineros.

### 1. Bloques y Flora
- **Flora & Vegetación:**
  - `arid_bush`, `arid_grass`, `dry_bush`.
  - `closed_eyeblossom` (Ojos de flor integrados en nichos de roca).
- **Bloques & Minerales:**
  - Pilares de terracota natural de diferentes colores (usando `ColorCollection<Block>` según AGENTS.md).
  - `red_sand_layer` y `terracotta_sediment`.
  - Caliza labrada (`chiseled_limestone`, `limestone_pillar`).
  - Fósiles: `spinal_skeleton`, `skeleton`, `bones`.
  - Vetas ricas de oro (`gold_ore`).

### 2. Fauna (Estratificada)
- **Nivel 1 (Vanilla Reskin):**
  - `petrified_creeper` -> Variante de terracota.
  - `scald_spider` -> Variante ígnea.
  - `drought_skeleton` -> Variante reseca.
- **Nivel 2 (Java Nativo - HierarchicalModel):**
  - `jerboa`, `rat`, `ant`.
- **Nivel 3 (AzureLib 4.1.1):**
  - `addax` -> Bóvido con cuernos espirales y animación de embestida con la cabeza.
  - `witness` -> Entidad oscura de proporciones gigantescas que acecha en la oscuridad (dropea `umbral_stems`).
  - `dustwraith` y `centipede`.

### 3. Estructuras y Worldgen
- **Estructuras NBT:** `badlands_outpost` (0-4), pilares geológicos `pillar2x2` (0-14) y `pillar3x3` (0-11).
- **Generación 3D Java:**
  - Bioma `rpg-perfection:mesa_cave`.
  - Estratos horizontales de terracota y cañones interiores con puentes naturales.

---

## Fase 6: Snowy Cave (Grupo B)
*ID Bedrock:* `snowy_plains` | *Clima:* Nevado subterráneo | *Enfoque:* Bosque congelado subterráneo de abetos y nieve.

### 1. Bloques y Flora
- **Flora & Vegetación:**
  - Árboles subterráneos de nieve (`snow_tree.0` a `snow_tree.3` con hojas de abeto nevadas).
  - `snowy_bush` y `snowy_grass`.
  - `snowy_cover` (Manto de nieve sobre rocas).
  - `standing_icicle` y `hanging_icicle`.
- **Bloques & Minerales:**
  - Hielo empaquetado, nieve en capas, troncos de abeto descortezados cubiertos de escarcha.

### 2. Fauna (Estratificada)
- **Nivel 1 (Vanilla Reskin):**
  - Reutiliza `frozen_creeper`, `bleak_zombie` y `pale_spider` de la Ice Cave con ajustes de spawn weight propios del bosque nevado.
- **Nivel 2 (Java Nativo - HierarchicalModel):**
  - `rat` y `ant`.
- **Nivel 3 (AzureLib 4.1.1):**
  - `yak` (Rebaños en los pastos nevados subterráneos).
  - `ghost_bud` y `specter`.

### 3. Estructuras y Worldgen
- **Estructuras NBT:** Conjunto `snow_tree` (0-3).
- **Generación 3D Java:**
  - Bioma `rpg-perfection:snowy_cave`.
  - Cueva espaciosa con claros y coníferas enterradas que tocan el techo rocoso.

---

## Verificación y Criterios de Aceptación por Fase
Cada fase concluye con un checklist estricto antes de pasar a la siguiente:
1. `.\gradlew compileJava compileClientJava` sin errores de compilación ni advertencias de deprecación de AzureLib o Minecraft 26.x.
2. Los bloques cargan sus modelos, texturas y estados de bloque sin texturas rosas de error.
3. Las entidades de Nivel 1, 2 y 3 spawnean correctamente mediante spawn egg en creativo sin crasheos de renderer.
4. El bioma es localizable con `/locate biome` y sus decoraciones se distribuyen correctamente.
5. Las tablas de botín se validan sin disparar la pantalla de **Safe Mode**.
