# Especificación Técnica: Presets de Equipamiento y Perfiles de Carga

Subsistema modular para la gestión de 3 perfiles de equipamiento independientes (Armadura Vanilla + Artefactos) para Fabric 26.x (Java 25) sin alterar la interfaz vanilla ni el diseño interno de la barra lateral construida en la SPEC-07.

---

## 1. Reglas de Negocio y Mecánicas

* **Estructura de Cada Perfil:**
* El sistema maneja de forma persistente 3 perfiles independientes indexados del 0 al 2 (`I`, `II`, `III`).
* Cada perfil almacena un banco de datos aislado compuesto por:
* 4 ranuras de Armadura Vanilla (`HEAD`, `CHEST`, `LEGS`, `FEET`).
* $N$ ranuras de Artefactos (definidas dinámicamente por `RpgConfig.COMMON.artifactSlots`, base 4).

* **Comportamiento sin Botón de Guardado (Auto-Save Reactivo):**
* La manipulación de armaduras en las casillas vanilla del inventario o de artefactos en la columna lateral impacta directamente y en tiempo real al perfil activo.
* Cambiar de pestaña no requiere confirmación ni botones de "Guardar/Aplicar".


* **Transición Atómica entre Perfiles:**
* Al conmutar de perfil (por ejemplo, de `I` a `II`):
1. Se ejecutan los métodos `onUnequip` de los artefactos del perfil saliente y se eliminan sus `AttributeModifiers` transitorios.
2. Se desequipa la armadura vanilla saliente removiendo sus atributos nativos.
3. Se transfieren al inventario vanilla las 4 piezas de armadura del perfil entrante y se aplican sus atributos.
4. Se refrescan los slots de la columna lateral con los artefactos del perfil entrante, ejecutando sus métodos `onEquip`.




* **Reglas de Combate y Cooldown Anti-Exploit:**
* Cooldown de conmutación: **2.5 segundos** (50 ticks) entre cambios de perfil para evitar el cambio rápido de armaduras durante intercambios de golpes.
* Bloqueo por daño reciente: Si el jugador recibió daño en los últimos **3.0 segundos** (60 ticks), el cambio de perfil se rechaza con un sonido de advertencia (`SoundEvents.UI_BUTTON_CLICK.value()`, pitch bajo) y un mensaje en el action bar.


* **Integración con Tumbas (SPEC-05):**
* Al morir, la tumba del jugador debe extraer los ítems de los 3 perfiles completos:

$$\text{Contenido de Tumba} = \text{Inventario Base} + \sum_{p=0}^{2} (\text{Armadura}_p + \text{Artefactos}_p)$$


* Al recuperar la tumba, cada perfil recupera sus respectivos ítems y se reactiva el perfil que estaba en uso al morir.



---

## 2. Integración Visual y Ubicación de Controles

* **Ubicación Externa de los Botones (Fuera y Arriba):**
* La barra lateral existente permanece en su posición fija (`leftPos - 32`), manteniendo inalterada la cuadrícula vertical de slots de artefactos.
* Los 3 botones de selección (`PresetButton`) se ubican **por encima del techo de la barra lateral**, flotando como pestañas superiores exteriores.
* Coordenadas de renderizado:
* Eje Y: `topPos - 12` (12 píxeles por encima del inicio del contenedor).
* Eje X: Comienza en `leftPos - 32`, distribuyendo los botones horizontalmente en paso de 10 píxeles.


* Dimensiones de cada botón: **9x10 píxeles**.


* **Estados Visuales:**
* **Activo / Seleccionado:** Botón hundido con reborde dorado y texto de numeral romano en color amarillo brillante (`#FFFF55`).
* **Inactivo / Disponible:** Botón plano con textura de botón vanilla oscuro y texto en gris claro (`#AAAAAA`).
* **Hover:** Iluminación estándar vanilla al pasar el cursor.
* **En Cooldown / Bloqueado:** Tinte rojizo semitransparente con tooltip indicando el tiempo restante o el estado de combate.


* **Control de Visibilidad:**
* Si la barra lateral de artefactos está colapsada (oculta), los 3 botones superiores también se ocultan y desactivan su colisión de ratón.



---

## 3. Arquitectura de Datos y Clases a Implementar

```text
[ ServerPlayer ]
       │
       └──> [ IEquipmentPresetHolder ] (Duck Interface)
                   │
                   └──> [ EquipmentPresetManager ]
                               │
                               ├──> activePreset: int (0..2)
                               ├──> combatLockTicks: int
                               ├──> switchCooldownTicks: int
                               │
                               └──> presets: PresetData[3]
                                           │
                                           ├──> armorItems: NonNullList<ItemStack> (tamaño 4)
                                           └──> artifactInventory: ArtifactInventory (tamaño N)

```

### A. Capa de Dominio y Servidor (src/main/)

* **`com.rpg.equipment.preset.PresetData`:**
* Estructura que encapsula una instancia de `ArtifactInventory` y una lista de 4 `ItemStack` para armaduras.
* Métodos de serialización compatibles con `ValueInput` y `ValueOutput` usando codecs de Mojang.


* **`com.rpg.equipment.preset.EquipmentPresetManager`:**
* Maneja el índice del perfil activo (`activePresetIndex`).
* Implementa `switchPreset(ServerPlayer player, int targetIndex)`:
* Valida cooldowns y estados de combate.
* Sincroniza la armadura física del jugador con `player.getInventory().armor`.
* Actualiza los `AttributeModifiers` transitorios.


* Tick de gestión: decrementa `combatLockTicks` y `switchCooldownTicks`.


* **`com.rpg.equipment.preset.IEquipmentPresetHolder`:**
* Interfaz inyectada a `Player` mediante Mixin para exponer `rpg$getPresetManager()`.


* **`com.rpg.mixin.PlayerEntityPresetMixin`:**
* Inyecta `EquipmentPresetManager` en la clase base `Player`.
* Engancha la persistencia en `addAdditionalSaveData` y `readAdditionalSaveData`.
* Detecta impactos en `hurtServer` para inicializar el contador `combatLockTicks = 60`.



---

### B. Capa de Red (src/main/)

* **`com.rpg.network.payload.c2s.SwitchPresetC2SPayload`:**
* Carga útil C2S transmitida al pulsar uno de los 3 botones en el cliente.
* Registro nativo con `CustomPacketPayload.Type<SwitchPresetC2SPayload>`.
* Campo único: `int targetIndex`.


* **`com.rpg.network.payload.s2c.SyncPresetDataS2CPayload`:**
* Notifica al cliente el perfil actualmente activo y los contenidos de los perfiles para mantener la coherencia gráfica.



---

### C. Capa de Cliente e Interfaz (src/client/)

* **`com.rpg.client.gui.widget.PresetTabButton`:**
* Widget de botón de 9x10 píxeles.
* Dibuja los numerales `I`, `II` o `III` centrados usando `GuiGraphicsExtractor.text`.
* Maneja la interacción mediante `onPress` despachando `SwitchPresetC2SPayload`.


* **`com.rpg.mixin.client.InventoryScreenPresetMixin`:**
* En `init()`, instancia los 3 botones en `leftPos - 32 + (index * 10)` y `topPos - 12`.
* Condiciona la visibilidad de los botones a la bandera `isArtifactExpanded` de la SPEC-07.
* Modifica `hasClickedOutside` para incluir el área rectangular de los 3 botones superiores (`x: leftPos - 32 a leftPos - 2`, `y: topPos - 12 a topPos`), evitando soltar ítems al hacer clic entre las pestañas.



---

## 4. Estructura de Archivos del Proyecto

```text
rpg-perfection/
├── src/main/java/com/rpg/
│   ├── equipment/preset/
│   │   ├── PresetData.java
│   │   ├── EquipmentPresetManager.java
│   │   └── IEquipmentPresetHolder.java
│   ├── mixin/
│   │   └── PlayerEntityPresetMixin.java
│   └── network/payload/
│       ├── SwitchPresetC2SPayload.java
│       └── SyncPresetDataS2CPayload.java
└── src/client/java/com/rpg/client/
    ├── gui/widget/
    │   └── PresetTabButton.java
    └── mixin/
        └── InventoryScreenPresetMixin.java

```

---

## 5. Criterios de Aceptación y Validación

1. **Ubicación Externa Estricta:** Los 3 botones se renderizan en el espacio libre por encima de la barra lateral sin desplazar ni solapar ningún slot de artefactos ni alterar el inventario vanilla.
2. **Independencia Total de Armaduras:** Colocar un casco de hierro en el Perfil I y uno de diamante en el Perfil II debe reflejarse en el jugador y en los slots vanilla al alternar los botones `[I]` y `[II]`.
3. **Respeto al Cooldown:** Intentar cambiar rápidamente entre perfiles bloquea la acción hasta que transcurran los 50 ticks de recarga.
4. **Protección en Combate:** Si un mob golpea al jugador, las pestañas se tornan temporalmente rojas y bloquean el cambio durante 3 segundos.
5. **Cero Impacto en la Tumba:** Al morir con armaduras y artefactos distribuidos en los 3 perfiles, ninguno se pierde; todos se concentran en el bloque de la tumba.