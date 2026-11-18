# Especificación Técnica: Sistema Nativo de Artefactos y Equipamiento Especial (SPEC-07)

Diseño de arquitectura para un subsistema modular de accesorios e inventario extendido para Fabric 0.20.1, Minecraft 26.3 (Java 25), sin librerías externas (cero Curios, cero Trinkets).

---

## 1. Reglas de Negocio y Mecánicas

* **Ranuras Genéricas (Sin Bloqueo por Tipo):**
* Todos los slots del inventario de artefactos son universales. Aceptan cualquier ítem que implemente la interfaz `ArtifactItem`.
* Se pueden equipar múltiples ítems de la misma categoría conceptual (por ejemplo, tres anillos distintos o dos cinturones distintos).


* **Validación de Unicidad por ID:**
* Queda estrictamente prohibido equipar dos ítems con el mismo identificador de registro (`Identifier`). No se permite acumular dos anillos idénticos para duplicar beneficios pasivos.


* **Configuración Dinámica de Capacidad:**
* La cantidad de ranuras disponibles se define en el archivo de configuración del mod (`rpg_config.json`).
* Valor por defecto: `4` slots.
* Rango configurable: de `1` a `8` slots. Si la configuración cambia, el inventario se ajusta dinámicamente sin corromper datos previamente guardados.


* **Integración Visual con el Inventario Vanilla:**
* Un botón pequeño cuadrado (9x9 o 10x10 px) se ubica en la esquina superior izquierda del área de renderizado del modelo del jugador en `InventoryScreen`.
* Al hacer clic, una columna anexa se despliega en el lateral izquierdo (`leftPos - 28`), revelando las ranuras de artefactos con textura temática.


* **Ciclo de Vida Extensible para Artefactos:**
* Soporte nativo para pasivas por tick (`curioTick`), modificadores de atributos estándar (`AttributeModifier`) aplicados automáticamente, y habilidades activas vinculables a teclas o eventos.


* **Integración con Tumbas (SPEC-05):**
* Al morir, todos los artefactos equipados se extraen y almacenan de forma segura dentro del bloque de la tumba del jugador, evitando la pérdida o dispersión de ítems.



---

## 2. Diagrama de Arquitectura de Datos

```text
[ ServerPlayer ]
       │ (Interface Injection vía Mixin)
       ▼
[ IArtifactHolder ]
       │
       ├──> [ ArtifactInventory ] (SimpleContainer dinámico: 1..8 slots)
       │           │
       │           ├──> Serialización: ValueInput / ValueOutput (NBT del Player)
       │           └──> Validación: CanPlaceItemHandler (No IDs duplicados)
       │
       └──> [ ArtifactEvents ]
                   ├──> onEquip()   -> Aplica AttributeModifiers
                   ├──> onUnequip() -> Remueve AttributeModifiers
                   └──> serverTick()-> Invoca artifactTick() en items activos

```

---

## 3. Componentes Técnicos y Estructura de Clases

### A. Capa de Dominio y Lógica (src/main/)

* **`com.rpg.api.artifact.ArtifactItem` (Interfaz):**
* Contrato que deben implementar todos los accesorios, anillos, capas y mochilas.
* Métodos principales:
* `void onEquip(ItemStack stack, LivingEntity entity, SlotReference slot)`
* `void onUnequip(ItemStack stack, LivingEntity entity, SlotReference slot)`
* `void artifactTick(ItemStack stack, LivingEntity entity, SlotReference slot)`
* `void addAttributeModifiers(ItemStack stack, BiConsumer<Holder<Attribute>, AttributeModifier> consumer)`
* `boolean canEquip(ItemStack stack, LivingEntity entity, ArtifactInventory inventory)` (valida que no exista otro stack con el mismo `BuiltInRegistries.ITEM.getKey(stack.getItem())`).




* **`com.rpg.inventory.artifact.ArtifactInventory`:**
* Contenedor nativo que hereda de `SimpleContainer`.
* Lee el tamaño máximo desde `RpgConfig.COMMON.artifactSlots`.
* Sobrescribe `canPlaceItem(int slot, ItemStack stack)` delegando en `ArtifactItem.canEquip(...)`.


* **`com.rpg.inventory.artifact.IArtifactHolder` (Duck Interface):**
* Interfaz inyectada a la clase `Player` mediante Mixin.
* Métodos: `ArtifactInventory rpg$getArtifactInventory()` y `void rpg$syncArtifacts()`.


* **`com.rpg.mixin.PlayerEntityArtifactMixin`:**
* Inyecta el campo `ArtifactInventory` en la clase base `Player`.
* Conecta la serialización en `addAdditionalSaveData(ValueOutput)` y `readAdditionalSaveData(ValueInput)`.
* En `tick()`, recorre los slots activos e invoca `artifactTick(...)`.


* **`com.rpg.mixin.PlayerInventoryMenuMixin`:**
* Inyecta dinámicamente las ranuras (`ArtifactSlot`) en `InventoryMenu` cuando el jugador abre su inventario.



---

### B. Red y Sincronización (src/main/)

* **`com.rpg.network.packet.c2s.ToggleArtifactViewPayload`:**
* Paquete C2S disparado al presionar el botón de la interfaz para registrar el estado colapsado/expandido preferido por el cliente.


* **`com.rpg.network.packet.s2c.SyncArtifactInventoryPayload`:**
* Paquete S2C transmitido al conectarse o al modificar una ranura, actualizando el contenedor local del cliente y la vista de otros jugadores para futuros `RenderLayers`.



---

### C. Capa de Cliente e Interfaz Gráfica (src/client/)

* **`com.rpg.client.gui.widget.ArtifactExpandButton`:**
* Botón compacto ubicado en `x = leftPos + 74`, `y = topPos + 7` (dentro de la caja visual del personaje).
* Icono de gema/mochila con estados `normal` y `hovered`.


* **`com.rpg.mixin.client.InventoryScreenArtifactMixin`:**
* Modifica `init()` para registrar el `ArtifactExpandButton`.
* En `renderBg(...)`, si la vista está expandida, dibuja un panel de fondo anexo en `leftPos - 32` alineado con la altura del inventario vanilla.
* Administra la visibilidad y accesibilidad de los slots laterales para que solo se puedan interactuar cuando el panel esté desplegado.



---

## 4. Plan de Archivos y Registros

```text
rpg-perfection/
├── src/main/java/com/rpg/
│   ├── api/artifact/
│   │   ├── ArtifactItem.java
│   │   └── SlotReference.java
│   ├── config/
│   │   └── RpgConfig.java (soporte para JSON / Auto-reload)
│   ├── inventory/artifact/
│   │   ├── ArtifactInventory.java
│   │   ├── ArtifactSlot.java
│   │   └── IArtifactHolder.java
│   ├── mixin/
│   │   ├── PlayerEntityArtifactMixin.java
│   │   └── PlayerInventoryMenuMixin.java
│   └── network/payload/
│       ├── ToggleArtifactViewPayload.java
│       └── SyncArtifactsPayload.java
└── src/client/java/com/rpg/client/
    ├── gui/widget/
    │   └── ArtifactExpandButton.java
    └── mixin/
        └── InventoryScreenArtifactMixin.java

```

---

## 5. Criterios de Aceptación y Validación

1. **Persistencia y NBT:** Los ítems colocados en la barra lateral persisten tras cerrar sesión, reiniciar el servidor o cambiar de dimensión.
2. **Restricción de Duplicados:** Intentar equipar un segundo anillo de fuego en cualquiera de las ranuras libres es rechazado automáticamente; un anillo de hielo o un amuleto sí se equipan sin importar la ranura.
3. **Escalabilidad de Configuración:** Cambiar `artifactSlots` de 4 a 6 en `rpg_config.json` expande la columna gráfica y añade 2 slots funcionales de inmediato al reiniciar el cliente.
4. **Manejo de Muerte:** Si el jugador muere, los artefactos equipados son transferidos a la tumba (SPEC-05) y restaurados intactos al reclamarla.