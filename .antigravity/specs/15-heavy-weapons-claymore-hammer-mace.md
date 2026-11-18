# SPEC-15: Armas Pesadas Nativas (Claymore, Great Hammer, Mace)

## 1. Objetivo y Filosofía Vanilla
Integrar un trío de armas pesadas y contundentes (**Claymore**, **Great Hammer** y **Mace**) que amplíen el arsenal táctico del jugador en `rpg-perfection`, respetando de manera estricta la experiencia de usuario y la estética nativa de **Minecraft 26.3**.

### Principios de Diseño Vanilla:
- **Cero Tooltips Invasivos:** Las armas prescinden de párrafos descriptivos o textos artificiales de perks en sus tooltips. Muestran exclusivamente el formato limpio oficial de Minecraft:
  - Nombre del arma en texto blanco nativo (o color de rareza oficial para variantes exóticas).
  - Bloque estándar del motor: `En la mano principal:` acompañado de `+X Daño de ataque` y `X Velocidad de ataque`.
  - Durabilidad vanilla visible únicamente con `F3 + H` (información avanzada).
- **Mecánicas Tácticas Intuitivas:** Las habilidades especiales de cada arma (ruptura de escudos, trauma contundente y daño en área) se expresan a través de eventos físicos en el juego, efectos de estado y partículas nativas, no a través de cajas de texto sobrecargadas.
- **Documentación Centralizada:** Toda la información técnica, estadísticas exactas, fórmulas de daño y métodos de obtención quedan documentados formalmente en esta especificación.

---

## 2. Recursos y Archivos Afectados

### Código Fuente Java:
- `src/main/java/com/rpg/item/material/ModToolMaterials.java`: Declaración del `ToolMaterial` para **Rubí** (`RUBY`), con durabilidad de 1850 usos, velocidad 9.0F, daño bonus +4.0F y encantabilidad 16.
- `src/main/java/com/rpg/item/weapon/ClaymoreItem.java`: Mandoble cortante a dos manos con daño de barrido amplio (`SWEEP_ATTACK`).
- `src/main/java/com/rpg/item/weapon/GreatHammerItem.java`: Martillo de guerra masivo con rotura de bloqueo de escudos y partículas de impacto crítico (`CRIT`).
- `src/main/java/com/rpg/item/weapon/MaceItem.java`: Maza contundente medieval a una mano con trauma y ralentización contra enemigos con armadura.
- `src/main/java/com/rpg/registry/ModItems.java`: Registro de las 15 variantes asociando obligatoriamente `.setId(KEY)` en su builder y rareza nativa (`Rarity.COMMON` para tiers convencionales, `Rarity.RARE` para Rubí).
- `src/main/java/com/rpg/registry/ModItemGroups.java`: Integración organizada en la pestaña creativa oficial `COMBAT`.

### Recursos Visuales y Modelos:
- `src/main/resources/assets/rpg-perfection/models/item/base/`:
  - `claymore_28.json`: Modelo con escalado y rotaciones a dos manos en primera y tercera persona.
  - `great_hammer.json`: Modelo 3D voxel Blockbench (196 líneas de elementos geométricos).
  - `mace.json`: Modelo 3D voxel Blockbench (237 líneas de elementos geométricos).
- `src/main/resources/assets/rpg-perfection/models/item/`: 15 archivos JSON vinculados a los materiales respectivos.
- `src/main/resources/assets/rpg-perfection/items/`: 15 definiciones de ítem modernas formato 26.3 (`"type": "minecraft:model"`).
- `src/main/resources/assets/rpg-perfection/textures/item/`: 15 texturas PNG extraídas y adaptadas.
- `src/main/resources/assets/rpg-perfection/lang/`: Nombres localizados en `en_us.json` y `es_es.json`.

### Datos y Recetas:
- `src/main/resources/data/rpg-perfection/recipe/`:
  - 9 recetas de crafteo en mesa (Hierro, Oro, Diamante).
  - 3 recetas de herrería (*Smithing*) para Netherita.
  - 18 recetas de reciclaje en horno convencional y alto horno.
- `src/main/resources/data/minecraft/tags/item/swords.json`: Inclusión de las 15 armas para habilitar encantamientos de combate vanilla.
- `src/main/resources/data/rpg-perfection/weapon_attributes/`: 15 archivos JSON de compatibilidad directa con las animaciones y combos de Better Combat.

---

## 3. Especificación de Armas y Arquetipos

### A. Mandoble (Claymore)
- **Arquetipo:** Arma cortante pesada a dos manos.
- **Comportamiento Vanilla:**
  - Ofrece un alcance de barrido horizontal amplio al impactar a un enemigo, emitiendo partículas `SWEEP_ATTACK`.
  - Daño significativamente superior al de una espada estándar del mismo material (`+5.0F` de base), a cambio de una velocidad de ataque reducida a `1.2` ataques por segundo (`-2.8F`).
  - Durabilidad reforzada: `+100` usos sobre la espada base del mismo material.
- **Compatibilidad Better Combat:** Asignado a `bettercombat:claymore` (animaciones de tajo horizontal con inercia, combo de dos golpes y deshabilitación de mano secundaria).

### B. Gran Martillo de Guerra (Great Hammer)
- **Arquetipo:** Mazo contundente colosal de impacto demoledor.
- **Comportamiento Vanilla:**
  - **Ruptura de Escudos:** Al golpear a cualquier entidad o jugador que se encuentre bloqueando activamente con un escudo, cancela de inmediato el bloqueo y coloca el escudo en enfriamiento durante **5 segundos** (100 ticks en `player.getCooldowns()`).
  - Emite una lluvia concentrada de partículas de impacto crítico (`CRIT`) al golpear.
  - Daño extremo (`+7.0F` de base) a cambio de una velocidad de ataque extraordinariamente lenta de `0.8` ataques por segundo (`-3.2F`).
  - Durabilidad masiva: `+200` usos sobre el material base.
- **Compatibilidad Better Combat:** Asignado a `bettercombat:hammer` (golpes verticales aplastantes, impacto contra el suelo y gran arco de derribo).

### C. Maza Medieval con Púas (Mace)
- **Arquetipo:** Arma contundente a una mano de diseño histórico (diferenciada de la maza de ráfaga de viento vanilla).
- **Comportamiento Vanilla:**
  - **Trauma Contundente:** Diseñada para combatir enemigos fuertemente blindados. Si el objetivo posee armadura (`target.getArmorValue() > 0`), el impacto le inflige **Lentitud I** (`MobEffects.SLOWNESS`) durante **2 segundos** (40 ticks), simulando la conmoción del golpe.
  - Daño balanceado (`+4.0F` de base) con velocidad moderada de `1.4` ataques por segundo (`-2.6F`), permitiendo emparejarse con un escudo u objeto en la mano secundaria.
- **Compatibilidad Better Combat:** Asignado a `bettercombat:mace` (estilo de combate contundente a una mano con balanceos rápidos y estocadas rompe-huesos).

---

## 4. Tabla Maestra de Estadísticas

| Arma | Variante | Daño Total | Vel. Ataque | DPS Teórico | Durabilidad | Rareza en UI | Resistencia al Fuego |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Claymore** | Hierro | **8.0** (4.0 corazones) | 1.2 | 9.6 | 350 | Común (Blanco) | No |
| **Claymore** | Oro | **6.0** (3.0 corazones) | 1.2 | 7.2 | 64 | Común (Blanco) | No |
| **Claymore** | Diamante | **9.0** (4.5 corazones) | 1.2 | 10.8 | 1661 | Común (Blanco) | No |
| **Claymore** | Netherita | **10.0** (5.0 corazones) | 1.2 | 12.0 | 2131 | Común (Blanco) | Sí |
| **Claymore** | Rubí | **10.0** (5.0 corazones) | 1.2 | 12.0 | 1950 | Rara (Aqua) | Sí |
| **Great Hammer** | Hierro | **10.0** (5.0 corazones) | 0.8 | 8.0 | 450 | Común (Blanco) | No |
| **Great Hammer** | Oro | **8.0** (4.0 corazones) | 0.8 | 6.4 | 80 | Común (Blanco) | No |
| **Great Hammer** | Diamante | **11.0** (5.5 corazones) | 0.8 | 8.8 | 1761 | Común (Blanco) | No |
| **Great Hammer** | Netherita | **12.0** (6.0 corazones) | 0.8 | 9.6 | 2231 | Común (Blanco) | Sí |
| **Great Hammer** | Rubí | **12.0** (6.0 corazones) | 0.8 | 9.6 | 2050 | Rara (Aqua) | Sí |
| **Mace** | Hierro | **7.0** (3.5 corazones) | 1.4 | 9.8 | 250 | Común (Blanco) | No |
| **Mace** | Oro | **5.0** (2.5 corazones) | 1.4 | 7.0 | 32 | Común (Blanco) | No |
| **Mace** | Diamante | **8.0** (4.0 corazones) | 1.4 | 11.2 | 1561 | Común (Blanco) | No |
| **Mace** | Netherita | **9.0** (4.5 corazones) | 1.4 | 12.6 | 2031 | Común (Blanco) | Sí |
| **Mace** | Rubí | **9.0** (4.5 corazones) | 1.4 | 12.6 | 1850 | Rara (Aqua) | Sí |

> [!NOTE]
> El daño total en Minecraft se calcula como: `1.0 (Daño base del jugador) + Daño del Material + Bonus del Arma`.

---

## 5. Métodos de Obtención y Recetas

### A. Fabricación en Mesa de Crafteo (Tiers Básicos)
Los materiales requeridos corresponden al tier: `minecraft:iron_ingot`, `minecraft:gold_ingot` o `minecraft:diamond`.

#### 1. Claymore:
```
[   ] [   ] [Mat]
[Mat] [Mat] [   ]
[Palo][Mat] [   ]
```

#### 2. Great Hammer:
```
[   ] [Mat] [Mat]
[   ] [Mat] [Mat]
[Palo][   ] [   ]
```

#### 3. Mace:
```
[   ] [   ] [Mat]
[   ] [Palo][Mat]
[   ] [   ] [   ]
```

### B. Mejora en Mesa de Herrería (Netherita)
Las armas de diamante se transforman en sus variantes de Netherita utilizando la mesa de herrería:
- **Plantilla:** `minecraft:netherite_upgrade_smithing_template`
- **Base:** Arma de Diamante correspondiente (`diamond_claymore`, `diamond_great_hammer`, `diamond_mace`).
- **Ingrediente:** `minecraft:netherite_ingot` (etiqueta `#minecraft:netherite_tool_materials`).
- **Resultado:** Arma de Netherita que conserva sus encantamientos.

### C. Estado de las Variantes de Rubí (Sin Crafteo)
- **Directiva:** Las tres variantes (`ruby_claymore`, `ruby_great_hammer`, `ruby_mace`) **no poseen recetas de fabricación en mesa ni de herrería**.
- **Propósito:** Se reservan como **botín exclusivo de alta dificultad**, destinadas a generarse en cofres de mazmorras de nivel superior (SPEC-14), recompensas por derrotar jefes o intercambios especiales de comerciantes legendarios.

### D. Reciclaje (Fundición y Alto Horno)
- Las armas de hierro fundidas en horno o alto horno otorgan `1x minecraft:iron_nugget`.
- Las armas de oro otorgan `1x minecraft:gold_nugget`.
- Las armas de netherita otorgan `1x minecraft:netherite_scrap`.

---

## 6. Verificación de Compatibilidad y Convenciones
- **Regla 1 (Entorno):** Probado y validado en Fabric Loader 0.20.1+, Minecraft 26.3, Java 25.
- **Regla 2 (Registro con `setId`):** Cada arma define su `ResourceKey` y llama a `.setId(KEY)` en su builder.
- **Regla 4 (Tooltips):** 100% libre de emojis y lore artificial; formato limpio y nativo del juego.
- **Regla 6 (Data Components):** Estadísticas y atributos montados sobre la arquitectura nativa de componentes de ítem de Minecraft 26.3.
- **Regla 8 (Separación Client/Common):** Cero dependencias de clases cliente en `src/main/java/com/rpg/item/weapon/`.
