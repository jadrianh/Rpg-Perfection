# Especificación Técnica: Sistema de Nivelación de Artefactos por Experiencia Compartida (SPEC-09)

Implementación del sistema de progresión pasiva para artefactos equipados en Fabric 26.3 (Java 25). Los artefactos en el perfil activo acumulan experiencia de forma paralela a la barra vanilla del jugador mediante componentes de datos persistentes (`DataComponentType`), con un tope de 3 niveles y recompensas mecánicas directas sin menús invasivos.

---

## 1. Contratos y Componentes de Datos (Data Components)

En lugar de utilizar NBT tradicional, la persistencia se gestiona con el sistema nativo de componentes de datos de Mojang.

### A. Registro de Componentes

1. **`rpg:artifact_level`**:
2. **`rpg:artifact_xp`**:

### B. Umbrales de Experiencia y Progresión

La experiencia requerida para subir de nivel es fija y exponencial segun la rareza:

* **Nivel 1 -> Nivel 2:**
- common: 1,500 XP acumulados.
- rare: 2,500 XP acumulados.
- special: 3,500 XP acumulados.
- unique: 5,000 xp acumulados.

* **Nivel 2 -> Nivel 3 (Maestría Máxima):**
- common: 7,500 XP acumulados.
- rare: 8,500 XP acumulados.
- special: 9,500 XP acumulados.
- unique: 10,000 XP acumulados.

* **Nivel 3:** Estado `MAX`. Todo XP entrante posterior se descarta para no desbordar enteros.

---

## 2. Interceptación de Experiencia y Flujo de Reparto

### Reglas de Distribución:

* **Cero Impuesto:** El jugador recibe el 100% del valor del orbe de experiencia en su barra de experiencia / progresion vanilla.
* **Espejo a Perfil Activo:** Cada artefacto alojado en el `ArtifactInventory` del perfil actualmente seleccionado en `EquipmentPresetManager` recibe una copia idéntica del valor del orbe.
* **Aislamiento de Perfiles Inactivos e Inventario:** Los artefactos guardados en los perfiles inactivos (`II` o `III`, por ejemplo si `I` esta activo), en la mochila o en el inventario general no reciben experiencia.

```text
               [ ExperienceOrbEntity toca al Jugador (Valor: +N XP) ]
                                         │
                                         ▼
            [ Interceptación en ExperienceOrbEntity / Player.giveExperiencePoints ]
                                         │
         ┌───────────────────────────────┴───────────────────────────────┐
         ▼                                                               ▼
[ Barra Vanilla del Jugador ]                           [ EquipmentPresetManager ]
   player.giveExperiencePoints(N)                                        │
                                                        Obtener activePresetIndex
                                                                         │
                                                        [ ArtifactInventory Activo ]
                                                        Iterar slots 0 a 3:
                                                        ┌────────────────────────┐
                                                        │ Para cada ItemStack:   │
                                                        │ ¿Es ArtifactItem?      │
                                                        │   SÍ: addArtifactXp(N) │
                                                        │   NO: Ignorar          │
                                                        └────────────────────────┘

```

### Inyección de Código (Mixin)

* **Destino:** posiblemente en: `net.minecraft.world.entity.ExperienceOrb.playerTouch(Player player)` o inyección en `net.minecraft.world.entity.player.Player.giveExperiencePoints(int xp)`.
* **Lógica:**
```java
if (player instanceof ServerPlayer serverPlayer && xp > 0) {
    ArtifactProgressionManager.distributeXpToActiveArtifacts(serverPlayer, xp);
}

```

---

## 3. Gestor de Progresión (`ArtifactProgressionManager.java`)

Clase de utilidad en `com.rpg.equipment.progression`:

1. **`distributeXpToActiveArtifacts(ServerPlayer player, int xp)`**:
* Obtiene el `EquipmentPresetManager` vía la duck interface `IEquipmentPresetHolder`.
* Extrae el `PresetData` activo.
* Recorre las ranuras del `ArtifactInventory`.
* Si el `ItemStack` tiene componentes de artefacto y su nivel es menor a 3:
* Suma `xp` a `rpg:artifact_xp`.
* Evalúa si alcanza el umbral de nivel superior.
* Si sube de nivel: actualiza `rpg:artifact_level`, reproduce sonido de campana de nivel: levelup.ogg (esta dentro de resources/sfx) y despacha partículas `HAPPY_VILLAGER` sobre el jugador.
* Sincroniza el cambio al cliente mediante `SyncArtifactInventoryPayload`.

---

## 4. Recompensas Mecánicas por Nivel

Cada artefacto consulta dinámicamente su componente `rpg:artifact_level` al calcular sus estadísticas:

### 1. Botas de Celeridad (`BootsOfSwiftnessItem`)

* **Nivel 1:** Cooldown base de 5.0 segundos (100 ticks). (Duración base según rareza.)
* **Nivel 2:** Cooldown base reducido a 4.0 segundos (80 ticks).
* **Nivel 3:** Añade +5.0 segundos (20 ticks) de duración a la aceleración activa en todas sus rarezas.

### 2. Linterna de Almas

* **Nivel 1:** Radio de iluminación base. (No tiene progresion)

### 3. Catalejo de Oro

* **Nivel 1:** Zoom estándar. (No tiene progresion)

---

## 5. Visualización e Interfaz de Usuario (Tooltips)

En el cliente (`src/client`), al pasar el cursor sobre cualquier artefacto:

* **Encabezado de Nivel:**
* Muestra la progresion en forma de barra de xp:
* Nivel 1: `■■■■■□` Lv. 1
* Nivel 2: `■■■□□□` Lv. 2
* Nivel 3: `■■■■■■` Lv. 3 (Máx)


* **Barra de Progreso Textual:**
* Si es menor a Nivel 3:
`■■■□□□`
* Si es Nivel 3:
`■■■■■■`


* **Barra de progresion:**
* Copie la textura del blaze, que se usa para la estacion de alquimia / mesa de pociones, la puedes encontrar dentro de resources/gui/tooltip, trata de replicar su misma funcionalidad, pero esta vez para la xp.

---

## 6. Casos Límite y Blindaje

1. **Persistencia en Tumbas y Presets:**
Al serializar y deserializar perfiles durante la muerte (SPEC-05 / SPEC-07b), los componentes `rpg:artifact_level` y `rpg:artifact_xp` viajan intactos dentro del `ItemStack` nativo, impidiendo reseteos de nivel tras morir.
2. **Intercambio entre Slots:**
Mover un artefacto entre las casillas 0, 1, 2 o 3 no altera sus puntos de experiencia ni reinicia su progreso.
3. **Desconexión y Reconexión:**
Los datos se conservan en el archivo de jugador `.dat` sin requerir tablas de base de datos externas.
4. **Compartir y regalar**
Compartir o darle un artefacto a otro jugador, no altera, ni reinicia sus puntos de xp, si el artefacto no esta a nivel maximo, el nuevo jugador de poder seguir subiendolo justo donde se quedo el anterior, sin afectar en nada.