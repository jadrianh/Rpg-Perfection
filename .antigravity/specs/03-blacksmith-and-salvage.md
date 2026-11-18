# SPEC-03: Módulo de Herrería (Blacksmith: Forja y Desguace)

## 1. Objetivo
Implementar la interfaz unificada de Herrería (`BlacksmithMenu` y `BlacksmithScreen`) para el mod `rpg-perfection`, soportando dos modos de operación en una misma ventana mediante pestañas interactivas: **Forja** (combinación, reparación y subida de nivel de artefactos/equipo) y **Desguace** (reciclaje de equipamiento y artefactos en lingotes, gemas y esmeraldas). El sistema se integra de forma transparente con el árbol de diálogos de NPCs a través de la acción de nodo `screen:blacksmith`, `screen:forge` o `screen:salvage`.

---

## 2. Recursos y Archivos Afectados

### Recursos Gráficos:
- Fondos de Menú (256x256 px): `textures/gui/blacksmith/menu_forge.png`, `textures/gui/blacksmith/menu_salvage.png`.
- Pestañas (34x15 px): `textures/gui/blacksmith/forge.png`, `forge_active.png`, `forge_hover.png`, `salvage.png`, `salvage_active.png`, `salvage_hover.png`.
- Botón de Acción Desguace (17x16 px): `textures/gui/blacksmith/salvage_btn.png`, `salvage_btn_hover.png`.
- Botones Comunes: `textures/gui/common/exit.png`, `exit_hover.png`, `exit_pressed.png` (17x16 px) e `info.png`, `info_hover.png` (8x11 px).
- Iconografía de Tooltip: `textures/gui/tooltip/l-click.png`.

### Servidor y Capa Común:
- `src/main/java/com/rpg/blacksmith/menu/BlacksmithMenu.java`: Contenedor sincronizado con ranuras dinámicas para Forja y Desguace, lógica de reparación y reciclaje.
- `src/main/java/com/rpg/registry/ModMenuTypes.java`: Registro de `BLACKSMITH_MENU` en `BuiltInRegistries.MENU`.
- `src/main/java/com/rpg/netcode/Payloads.java`: Payloads de red `SwitchBlacksmithTabPayload` y `ExecuteSalvagePayload`.
- `src/main/java/com/rpg/netcode/ServerDialogueNetcode.java`: Despacho de apertura desde diálogos de NPCs (`screen:blacksmith`, `screen:forge`, `screen:salvage`) y receptores para cambio de pestaña y ejecución de desguace.

### Cliente y GUI:
- `src/client/java/com/rpg/client/ui/blacksmith/BlacksmithScreen.java`: Pantalla de contenedor (`AbstractContainerScreen<BlacksmithMenu>`) renderizada mediante `GuiGraphicsExtractor`, con soporte de pestañas fluidas, cambio sin parpadeo y tooltips nativos (cero emojis).
- `src/client/java/com/rpg/client/RpgPerfectionClient.java`: Vinculación de `ModMenuTypes.BLACKSMITH_MENU` con `BlacksmithScreen::new`.

---

## 3. Especificación Funcional

### A. Apertura e Integración con NPCs
- En cualquier diálogo de NPC (`DialogueOption` o `DialogueNodeData`), asignar en `actionId`:
  - `screen:blacksmith` o `screen:forge`: Abre la interfaz en la pestaña de Forja.
  - `screen:salvage`: Abre la interfaz directamente en la pestaña de Desguace.
- Al activarse la opción, `ServerDialogueNetcode` abre `BlacksmithMenu` de forma nativa vía `player.openMenu(...)`.

### B. Encabezado Interactivo Común
- **Botón Salir (`exit.png`):** Posicionado en `(8, 8)` (17x16 px). Cierra la pantalla y devuelve los ítems colocados al inventario del jugador.
- **Pestaña Forja (`forge.png`):** Posicionada en `(27, 8)` (34x15 px). Conmuta al modo forja enviando `SwitchBlacksmithTabPayload(0)`.
- **Pestaña Desguace (`salvage.png`):** Posicionada en `(61, 8)` (34x15 px). Conmuta al modo desguace enviando `SwitchBlacksmithTabPayload(1)`.
- **Botón Info (`info.png`):** Posicionado en `(156, 11)` (8x11 px). Muestra descripción de la herrería mediante `ClientTooltipComponent`.

### C. Modo Forja (Tab 0)
- **Ranura Entrada 1:** En `(26, 45)` (16x16 px).
- **Ranura Entrada 2:** En `(80, 45)` (16x16 px).
- **Ranura Resultado:** En `(134, 45)` (marco dorado 18x18 px, slot 16x16 px).
- **Mecánicas:**
  - Forja y transformación por runas activa (ver `SPEC-12`). Permite combinar una Runa de Set con una armadura compatible para crear piezas de armaduras custom con herencia 1:1 de durabilidad, encantamientos y modificadores. Los ítems colocados se devuelven de forma segura al cerrar.

### D. Modo Desguace (Tab 1)
- **Ranura Entrada:** En `(44, 45)` (marco dorado 18x18 px, slot 16x16 px).
- **Ranuras de Previsualización (Solo Lectura):**
  - Previsualización 1 (Superior): En `(116, 27)` (16x16 px). Muestra los materiales físicos que otorgará el desguace.
  - Previsualización 2 (Inferior): En `(116, 63)` (16x16 px). Muestra la cantidad de esmeraldas a acreditar.
  - *Restricción:* Ninguna de estas dos ranuras permite extracción directa por clic o shift-clic.
- **Botón Desguace:** En `(77, 44)` (17x16 px). Al pulsarse, envía `ExecuteSalvagePayload` para concretar la acción:
  1. Las esmeraldas calculadas se acreditan directamente a la cuenta virtual del jugador (`EmeraldBankManager.addBalance`) y se sincronizan.
  2. Los materiales físicos resultantes se entregan directamente al inventario del jugador (o caen al suelo si está lleno).
  3. Se consume 1 unidad del ítem de entrada y se actualiza la previsualización.

### E. Inventario del Jugador
- Ranuras de inventario principal (3 filas de 9) en `(8, 104)`.
- Ranuras de hotbar (1 fila de 9) en `(8, 162)`.
- Soporte completo de Shift-Clic (`quickMoveStack`) en ambas pestañas.
