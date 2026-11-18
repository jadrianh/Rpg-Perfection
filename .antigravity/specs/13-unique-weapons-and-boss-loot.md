# SPEC-13: Armas Únicas (Filosofía Elden Ring) y Botín del Jefe Voras

## 1. Objetivo
Implementar la filosofía de diseño inspirada en *Elden Ring* para el equipamiento exclusivo de jefes en `rpg-perfection`. Las armas obtenidas tras vencer a los encuentros mayores son **piezas únicas de trofeo**, con mecánicas activas/pasivas tácticas temáticas y una tasa de aparición calculada para recompensar la repetición saludable de la mazmorra (1 en 8 a 10 victorias en promedio), evitando tanto el farmeo excesivo de miles de intentos como la entrega garantizada y trivial del 100%.

Además, se rediseña la apertura del Cofre de Voras (`VorasCrateEntity`) para que **cada victoria** proporcione una recompensa común abundante y satisfactoria (diamantes, oro, hierro, netherita, libros encantados de nivel alto, materiales de alma y esmeraldas).

---

## 2. Recursos y Archivos Afectados

### Clases Creadas:
- `src/main/java/com/rpg/item/weapon/VorasBowItem.java`: Arco único de Voras con perks sedosos, título coloreado según rareza y badge gráfico `unique_tag.png`.
- `src/main/java/com/rpg/item/weapon/VorasTombstoneShieldItem.java`: Escudo único de Voras con represalia espectral al bloquear y badge gráfico `unique_tag.png`.
- `src/main/java/com/rpg/item/weapon/PitchforkItem.java`: Lanza/horca especial del set de Caballero Barril (arma cinética, rareza `SPECIAL`, badge gráfico `special_tag.png`).
- `src/main/java/com/rpg/item/weapon/WoodenWheelItem.java`: Escudo especial de rueda de carroza (rareza `SPECIAL`, badge gráfico `special_tag.png`).
- `src/main/java/com/rpg/equipment/artifact/RarityTagTooltipData.java`: Componente de datos visuales común para renderizar badges gráficos de rareza.
- `src/client/java/com/rpg/client/ui/tooltip/ClientRarityTagTooltipComponent.java`: Renderizador cliente de badges gráficos de rareza (`unique_tag.png`, `special_tag.png`, `rare_tag.png`, `common_tag.png`).
- `src/main/java/com/rpg/mixin/AbstractArrowMixin.java`: Inyección en `AbstractArrow.doPostHurtEffects` para aplicar el efecto `Webbed II` al impactar flechas disparadas por el Arco de Voras.

### Clases Modificadas:
- `src/main/java/com/rpg/equipment/artifact/ArtifactRarity.java`: Constantes de rareza `SPECIAL` ("§9Especial") y `UNIQUE` ("§6Único").
- `src/main/java/com/rpg/registry/ModItems.java`: Registro de etiquetas `UNIQUE_ITEMS` y `SPECIAL_ITEMS`, asignando `UNIQUE` a armas de Voras y `SPECIAL` a armas de Caballero Barril.
- `src/main/java/com/rpg/entity/boss/voras/VorasCrateEntity.java`: Reestructuración del botín: drops comunes garantizados (minerales, libros, materiales) y roll probabilístico (~12%) para armas únicas/especiales con feedback audiovisual épico.
- `src/main/java/com/rpg/mixin/PlayerEntityArtifactMixin.java`: Inyección en `Player.blockUsingItem` para activar la represalia funeraria de Voras y la absorción de impacto del Escudo de Rueda.
- `src/client/java/com/rpg/client/mixin/ClientTooltipComponentMixin.java`: Mapeo de `RarityTagTooltipData` a `ClientRarityTagTooltipComponent`.
- `src/main/resources/rpg-perfection.mixins.json`: Inclusión de `AbstractArrowMixin`.

### Archivos de Datos y Tags:
- `data/rpg-perfection/tags/item/unique.json`: Tag `#rpg-perfection:unique` con `voras_bow` y `voras_tombstone_shield`.
- `data/c/tags/item/unique.json`: Tag convencional `#c:unique`.
- `data/rpg-perfection/tags/item/special.json`: Tag `#rpg-perfection:special` con `pitchfork` y `wooden_wheel`.
- `data/c/tags/item/special.json`: Tag convencional `#c:special`.
- `assets/rpg-perfection/lang/en_us.json` y `es_es.json`: Localizaciones de rareza y textos compactos de perks.

---

## 3. Especificación de Armas

### A. Arco de Voras (`VorasBowItem`)
- **Rareza:** `unique` (Dorado).
- **Tag:** `#rpg-perfection:unique`, `#c:unique`.
- **Badge Gráfico:** `unique_tag.png` (39x9 px).
- **Durabilidad:** 600 usos, encantable y compatible con yunques.
- **Mecánica Única (Disparo Sedoso):**
  - Toda flecha disparada desde el Arco de Voras detecta el arma emisora mediante `AbstractArrow.getWeaponItem()`.
  - Al impactar sobre cualquier entidad viva (`LivingEntity`), le aplica el efecto **Enredado II** (`ModEffects.WEBBED`, amplificador 1) durante **4 segundos** (80 ticks) y reproduce el sonido de telaraña (`ModSoundEvents.WEB_LAND`).

### B. Escudo Lápida de Voras (`VorasTombstoneShieldItem`)
- **Rareza:** `unique` (Dorado).
- **Tag:** `#rpg-perfection:unique`, `#c:unique`.
- **Badge Gráfico:** `unique_tag.png` (39x9 px).
- **Durabilidad:** 650 usos, reparable con materiales de madera.
- **Mecánica Única (Represalia Funeraria):**
  - Al bloquear un ataque directo cuerpo a cuerpo mediante `Player.blockUsingItem`:
    1. El atacante sufre un potente retroceso direccional hacia atrás (`attacker.knockback(0.85, dx, dz, source, 1.0F)`).
    2. Se le inflige **Debilidad I** (`MobEffects.WEAKNESS`) durante **3 segundos** (60 ticks).
    3. Reproduce el sonido de almas liberadas (`SoundEvents.SOUL_ESCAPE`) y emite partículas de alma (`ParticleTypes.SOUL`) en torno al atacante.

### C. Horca de Caballero Barril (`PitchforkItem`)
- **Rareza:** `special` (Azul/Aqua).
- **Tag:** `#rpg-perfection:special`, `#c:special`.
- **Badge Gráfico:** `special_tag.png` (45x9 px).
- **Durabilidad:** 550 usos, reparable con materiales de hierro.
- **Tipo de Arma:** Lanza nativa 26.3 (`Item.Properties.spear`), arma cinética (`KineticWeapon`), daño de perforación (`PiercingWeapon`), alcance de estocada (`AttackRange`) y animación de apuñalamiento (`SwingAnimationType.STAB`).
- **Mecánica Especial (Púa Afilada):**
  - Al impactar a un enemigo (`postHurtEnemy`), le inflige **Lentitud II** (`MobEffects.SLOWNESS`) durante **3 segundos** (60 ticks) y emite partículas de golpe crítico (`ParticleTypes.CRIT`).

### D. Escudo de Rueda de Madera (`WoodenWheelItem`)
- **Rareza:** `special` (Azul/Aqua).
- **Tag:** `#rpg-perfection:special`, `#c:special`.
- **Badge Gráfico:** `special_tag.png` (45x9 px).
- **Durabilidad:** 500 usos, reparable con materiales de madera.
- **Modelo:** Modelo 3D de rueda de carreta Blockbench con postura defensiva activa al bloquear (`wooden_wheel_blocking.json`).
- **Mecánica Especial (Inercia Rodante):**
  - Al bloquear un ataque directo mediante `Player.blockUsingItem`:
    1. Otorga al usuario **Resistencia I** (`MobEffects.RESISTANCE`) durante **3 segundos** (60 ticks).
    2. Emite sonido amortiguado de impacto de madera pesada y partículas críticas.
- **Mecánica Única (Inercia Rodante):**
  - Al bloquear un ataque directo mediante `Player.blockUsingItem`:
    1. Otorga al usuario **Resistencia I** (`MobEffects.RESISTANCE`) durante **3 segundos** (60 ticks).
    2. Emite sonido amortiguado de impacto de madera pesada y partículas críticas.
- **Tooltip Vanilla+:**
  ```text
  §6Único
  §9Inercia Rodante: §7Bloquear ataques otorga brevemente Resistencia I.
  ```

---

## 4. Tabla de Recompensas del Cofre de Voras (`VorasCrateEntity`)

Al interactuar con el cofre ceremonial de Voras tras vencer al jefe, la apertura a los 20 ticks (1 segundo) expulsa:

### A. Recompensas Comunes y Recursos Garantizados (100% de victorias):
1. **Lluvia Masiva de Experiencia:** 3,500 XP repartidos en 20 orbes de 175 XP para alimentar la barra de experiencia y la progresión de artefactos (SPEC-09).
2. **Esmeraldas del Banco:** 12 ráfagas de 6 a 10 esmeraldas etiquetadas con `bank_emerald` (~90-100 esmeraldas en total acreditadas a la cuenta virtual del jugador).
3. **Minerales y Lingotes Preciosos:**
   - 2 a 5 Diamantes (`Items.DIAMOND`).
   - 12 a 24 Lingotes de Hierro (`Items.IRON_INGOT`).
   - 8 a 16 Lingotes de Oro (`Items.GOLD_INGOT`).
   - 35% de probabilidad de 1 Fragmento de Netherita (`Items.NETHERITE_SCRAP`).
4. **Libro Encantado de Alto Nivel:**
   - 1 Libro generado dinámicamente con lógica de mesa de encantamiento nivel 30 (`EnchantmentHelper.enchantItem`).
5. **Materiales del Jefe:**
   - 4 a 8 Esquirlas de Alma (`ModItems.SOUL_SHARD`).
   - 3 a 6 Telarañas (`Items.COBWEB`).
   - 2 a 4 Ojos de Araña Fermentados (`Items.FERMENTED_SPIDER_EYE`).

### B. Drop de Arma Única (Probabilidad Calculada: ~12% / 1 en 8-10 runs):
- Se realiza un roll aleatorio `random.nextDouble() < 0.12`:
  - Se selecciona equitativamente (25% cada una) entre el pool de armas únicas:
    - `VORAS_BOW` (Arco de Voras)
    - `VORAS_TOMBSTONE_SHIELD` (Escudo Lápida de Voras)
    - `PITCHFORK` (Horca de Caballero Barril)
    - `WOODEN_WHEEL` (Escudo de Rueda de Madera)
- Al caer un arma única, se activa una celebración audiovisual en el servidor:
  - Sonido triunfal de reto completado: `SoundEvents.UI_TOAST_CHALLENGE_COMPLETE` (volumen 1.2F).
  - Explosión de partículas doradas de Tótem de la Inmortalidad (`ParticleTypes.TOTEM_OF_UNDYING`).

---

## 5. Extensibilidad para Futuros Jefes
Para crear armas únicas para futuros jefes (ej. armas de Cenotaph o jefes futuros):
1. Crear la clase del arma extendiendo el ítem base (`SwordItem`, `AxeItem`, `BowItem`, `MaceItem`, etc.).
2. Asignarle el componente `ModDataComponents.RARITY, ArtifactRarity.UNIQUE`.
3. Agregarla a las tags `unique.json` (`#rpg-perfection:unique` y `#c:unique`).
4. Añadir su perk compacto en `appendHoverText` con `ChatFormatting.DARK_AQUA`.
5. Configurar el roll probabilístico (~10-15%) en la entidad o cofre del jefe.
