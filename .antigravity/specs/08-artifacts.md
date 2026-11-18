# Especificación Técnica: Implementación de Artefactos Base y Mecánicas Activas (SPEC-08)

Implementación del lote inicial de 4 artefactos sobre el sistema nativo de slots (SPEC-06) y perfiles (SPEC-07) en Fabric 26.x (Java 25). Integra activación por teclas de ranura (`Z`, `X`, `C`, `V`), iluminación dinámica sin bloques, etc...

---

## 1. Contratos Base y Extensiones de API

### A. Interfaz `ArtifactItem`

Se amplía el contrato `com.rpg.api.artifact.ArtifactItem` para soportar artefactos activos, estados de recarga y enlaces a teclas:

* **`default void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex)`**:
* Ejecuta la habilidad activa del artefacto asignado a la ranura presionada.
* Valida cooldowns antes de aplicar efectos o consumir durabilidad.


* **`default boolean hasActiveAbility(ItemStack stack)`**:
* Indica al cliente si la ranura reacciona a pulsaciones de tecla. Evita enviar paquetes de red innecesarios si la casilla contiene un artefacto pasivo (como la linterna).


* **`default int getBaseCooldownTicks(ItemStack stack)`**:
* Retorna el tiempo base de reutilización en ticks tras terminar el efecto (5.0s = 100 ticks).


* **`default void onKeyReleased(ItemStack stack, ServerPlayer player, int slotIndex)`**:
* Maneja la liberación de la tecla para artefactos continuos (zoom del catalejo).



### B. Atributo Nativo de Reducción de Recarga

* Identificador: `rpg:artifact_cooldown_reduction`.
* Valor base: `0.0`.
* Rango: `0.0` a `0.75` (Tres niveles de encantamiento, con un límite máximo del 75% al III).
* Cálculo del cooldown efectivo:

$$\text{CooldownTicks} = \text{round}\left(\text{BaseCooldownTicks} \times (1.0 - \min(0.75, \text{player.getAttributeValue(COOLDOWN\_REDUCTION)}))\right)$$



---

## 2. Definición y Comportamiento de los Artefactos

### 1. Botas de Celeridad (`BootsOfSwiftnessItem`)

* **Identificador:** `rpg:boots_of_swiftness`.
* **Tipo:** Activo (con durabilidad)
* **Descripcion:** Boots blessed with ancient enchantments, granting the wearer swift movement. (Botas bendecidas con antiguos encantamientos, que otorgan al portador un movimiento ligero.)
* **Mecánica de Cooldown:** El contador de recarga se inicia **estrictamente al expirar el efecto de velocidad**, no al presionar la tecla.
* **Reglas de Desgaste:** Consume 1 punto de durabilidad por activación. Si tiene el encantamiento *Unbreaking*, calcula el descarte de daño mediante la probabilidad nativa.
* **Restricción de Encantamientos:** Anula la aplicación de *Mending*, u otros encantamientos en mesa y yunque. Admite *Unbreaking* y *Cooldown Reduction*.
* **Variantes por Rareza (Data Component: `rpg:rarity`):**
* `common`: 32 de durabilidad máxima. Otorga efecto `Speed I` por 60 ticks (3.0s). Cooldown base: 100 ticks (5.0s).
* `rare`: 59 de durabilidad máxima. Otorga efecto `Speed I` por 70 ticks (3.5s). Cooldown base: 100 ticks (5.0s).
* `special`: 131 de durabilidad máxima. Otorga efecto `Speed II` por 90 ticks (4.5s) y emite partículas `ENTITY_EFFECT` de tono azul eléctrico en los pies del jugador mientras dure el efecto. Cooldown base: 100 ticks (5.0s).

(Modelo 3D y SFX dentro de resources/models/artifacts/...)


### 2. Linterna de Almas (`SoulLanternItem`)

* **Identificador:** `rpg:soul_lantern`.
* **Tipo:** Pasivo permanente (sin cooldown).
* **Descripcion:** This lantern, still covered in the sands of a forgotten trail, holds the warmth of imprisoned souls ready to obey their bearer. (Esta linterna, cubierta aún por la arena de algun lugar olvidado, guarda el calor de almas prisioneras listas para obedecer a su portador.)
* **Mecánica de Iluminación:**
* Cero alteraciones en bloques del mundo o recálculos de iluminación de chunks en el servidor.
* Inyección de luz dinámica exclusivamente en el renderizador del cliente (`LevelRenderer.getLightColor`).
* Sincronización multijugador: `Player` expone la bandera `rpg$hasDynamicLight()` mediante `SynchedEntityData`. El gestor del cliente evalúa a todos los jugadores visibles dentro de la escena (`client.level.players()`).


* **Variantes por Rareza:**
* `common`: Radio de luz de 9 bloques (nivel 14 central).
* `rare`: Radio de 12 bloques (nivel 15 central).

* **Renderizado:** Capa de renderizado propia vinculada al torso (`body`), posicionando el modelo 3D colgado de la cadera izquierda.

(Modelo 3D y SFX dentro de resources/models/artifacts/...)

### 3. Catalejo de Oro (`GoldSpyglassItem`)

* **Identificador:** `rpg:gold_spyglass`.
* **Tipo:** Activo continuo (sin durabilidad).
* **Mecánica de Zoom:** Al mantener pulsada la tecla asignada a la ranura, se aplica la misma funcionalidad que el spyglass nativo de minecraft.

* **Variantes por Rareza:**
* `common`: Factor de zoom.

* **Renderizado:** Modelo 3D pequeño envainado en la cintura izquierda.

---

## 3. Arquitectura de Red y Teclas Rápidas

```text
[ Cliente: Presiona Tecla Z, X, C o V ]
               │
               ▼
[ Verifica Slot en Perfil Activo ]
               │
      ¿hasActiveAbility()?
      ├── NO ──> Ignora evento (Cero paquetes)
      └── SÍ ──> Envía TriggerArtifactC2SPayload(slotIndex, actionType)
                      │
                      ▼
            [ Servidor Valida ]
               ├── ¿Slot válido en activePreset?
               ├── ¿Cooldown terminado?
               └── Ejecuta onKeyTriggered() / onKeyReleased()

```

### Payloads de Red

1. **`com.rpg.network.payload.c2s.TriggerArtifactC2SPayload`:**
* Campos: `int slotIndex`, `byte actionType` (`0 = PRESS`, `1 = RELEASE`).


2. **`com.rpg.network.payload.s2c.ArtifactCooldownSyncS2CPayload`:**
* Campos: `int slotIndex`, `int durationTicks`.
* Actualiza el temporizador de recarga en el cliente para mostrar el barrido radial oscurecido sobre el icono de la barra lateral.



### Mapeo de Teclas Vanilla (`KeyMapping`)

* Categoría: `key.categories.rpg_artifacts`.
* Tecla 1 (Ranura 0): `key.keyboard.z`
* Tecla 2 (Ranura 1): `key.keyboard.x`
* Tecla 3 (Ranura 2): `key.keyboard.c`
* Tecla 4 (Ranura 3): `key.keyboard.v`

---

## 4. Tooltip

Cada Artifact deberia seguir este template para su descripcion y tooltip:

1. Titulo:
* [Nombre]
2. Tooltip:
* [Rareza] (dentro de resources/gui/tooltip, podras encontrar las tags hechas imagen de cada rareza, usalas en lugar de texto).
* [Propiedades] (Cada artefacto tiene una propiedad custom, velocidad, iluminacion, aplicar efectos, etc... puedes utilizar artifact.png).
* [Cooldown] (Si aplica, puedes utilizar el icono winter.png).
* [Descripcion] (Breve descripcion)

---

## 5. Criterios de Aceptación y Validación

1. **Ciclo de Enfriamiento:** Las Botas de Celeridad no inician su recarga hasta que expira por completo el buff de velocidad.
2. **Restricción de Mending:** Intentar combinar las Botas de Celeridad con un libro de *Mending* en el yunque devuelve resultado nulo.
3. **Iluminación Dinámica Multijugador:** Dos clientes conectados en un servidor ven la luz que emite el otro jugador al llevar la Linterna de Oro equipada. No se modifican bloques de luz en el mundo.
4. **Zoom sin Ralentización:** Mantener la tecla de la ranura del Catalejo aplica zoom fluido a la cámara sin restringir la velocidad de caminata.
5. **Aislamiento de Mochila:** La Mochila conserva sus ítems de forma segura dentro de los presets y en la tumba al morir.