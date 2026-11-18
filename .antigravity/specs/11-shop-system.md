# Especificación Técnica: Sistema de Tienda y Comercio (Shop System)

## 1. Visión General
El Sistema de Tienda (`Shop System`) implementa una interfaz gráfica de comercio basada en `menu.png` (176x196 px) y `shop_example.png`. Soporta transacciones continuas por pulsación sostenida del ratón, venta en lote con Shift, desbloqueo dinámico por esmeraldas y/o niveles de experiencia, y configuración modular desacoplada mediante archivos JSON y un editor en el juego.

## 2. Arquitectura de Datos y Persistencia
- **Comercios Modulares:** Guardados en `config/shops/<shop_id>.json`.
  - Cada tienda posee `id`, `title` y una lista de intercambios (`ShopItemTrade`) para un grid de 8x4 (hasta 32 ranuras).
  - Cada ranura define:
    - `slot`: Índice de ranura (0..31).
    - `item`: Representación serializada del `ItemStack` (compatible con Data Components, encantamientos, rareza y nombres personalizados).
    - `buy_price`: Costo en esmeraldas para comprar (> 0).
    - `sell_price`: Recompensa en esmeraldas al vender (> 0).
    - `locked`: Booleano que indica si requiere desbloqueo previo.
    - `unlock_emeralds`: Cantidad de esmeraldas para desbloquear.
    - `unlock_xp_levels`: Niveles de experiencia vanilla (levels, no points) requeridos.
- **Desbloqueos de Jugador:** Guardados de manera permanente e individual en `config/shops/player_unlocks.json` bajo la estructura:
  ```json
  {
    "<UUID-del-jugador>": {
      "<shop_id>": [slotIndex1, slotIndex2]
    }
  }
  ```

## 3. Lógica Económica y Transaccional
- **Prioridad de Compra:**
  1. Se debita primero el saldo virtual de la cuenta del banco (`EmeraldBankManager`).
  2. Si el saldo del banco es insuficiente para cubrir la totalidad, se consume la diferencia en esmeraldas físicas (y bloques x9) del inventario del jugador.
- **Venta de Ítems:**
  1. Las esmeraldas obtenidas se depositan **directamente a la cuenta de banco virtual** del jugador.
  2. Ítems con durabilidad: El precio se calcula proporcionalmente al desgaste:
     $$\text{precio} = \max\left(1, \text{round}\left(\text{baseSellPrice} \times \left(1.0 - \frac{\text{daño}}{\text{maxDaño}}\right)\right)\right)$$
- **Desbloqueo de Ranuras:**
  - Si el comercio está bloqueado, el jugador debe abonar las esmeraldas y/o niveles de experiencia requeridos.
  - El desbloqueo es individual y persistente.

## 4. Controles y Cadencia de Entrada
- **Clic Izquierdo:** Comprar 1 unidad / lote.
- **Mantener Clic Izquierdo:** Compra continua (retardo inicial de 8 ticks, repetición cada 4 ticks).
- **Clic Derecho:** Vender 1 unidad / lote.
- **Mantener Clic Derecho:** Venta continua (retardo inicial de 8 ticks, repetición cada 4 ticks).
- **Shift + Clic Derecho:** Vender todo el inventario que coincida con el ítem seleccionado.
- **Clic en Ranura Bloqueada:** Solicita desbloqueo al servidor.

## 5. Estados Visuales de Ranura
- **Habilitado / Normal:** Textura `button.png` (hover: `button_hover.png`).
- **Deshabilitado:** Textura `button_disabled.png` (fondos insuficientes para comprar).
- **Bloqueado:** Textura `button_blocked.png` con superposición del icono nativo `lock.png` en el centro.

## 6. Estandarización de Tooltips y Colores
- Sin emojis ni caracteres no oficiales en tooltips ni código.
- Colores estandarizados según acción de ratón:
  - Clic Derecho: Verde (`§a`)
  - Clic Izquierdo: Aqua (`§b`)
  - Clic + Shift: Oro / Naranja (`§6`)

## 7. Integración con NPCs y Comandos
- Acción en árbol de diálogos: `screen:shop:<shopId>` o `shop:<shopId>`.
- Botón interactivo `[Configurar tienda]` en el inspector de `DialogueEditorScreen`.
- Comandos Brigadier:
  - `/npc shop [shopId]`: Abre la tienda indicada.
  - `/npc shopedit [shopId]`: Abre el editor visual `ShopEditorScreen`.

## 8. Pantalla de Configuración y Edición de Tienda (ShopEditorScreen)
- **Diseño en Dos Columnas (inspirado en `shop_edit_example.jpg`):**
  - **Columna Izquierda:**
    - Encabezado: `Configuración de Tienda: <id>`.
    - Grid de tienda (8 columnas x 4 filas = 32 ranuras): ranura seleccionada con marco cian (`0xFF55FFFF`) y ranuras bloqueadas con candado.
    - Etiqueta `Inventory` y Grid del Inventario del Jugador (3 filas de 9 ranuras de inventario + 1 fila de 9 ranuras de hotbar = 36 ranuras).
      - Clic sobre cualquier ranura del inventario: asigna directamente ese ítem al slot de la tienda seleccionado.
    - Botones inferiores: `Guardar Tienda` (verde) y `Volver` (blanco).
  - **Columna Derecha (Inspector de Ranura):**
    - Encabezado: `Inspector de Ranura (Slot #<index>)`.
    - Buscador tipo `select` con icono de catalejo (`Spyglass`):
      - Indexa dinámicamente todo `BuiltInRegistries.ITEM` (vanilla y mods).
      - Desplegable flotante con renderizado de icono, nombre localizado e ID del mod.
      - Desplazamiento con rueda de ratón en lista de sugerencias.
    - Previsualización amplia en caja de 40x40 px.
    - Controles de Precio Compra, Precio Venta y Cantidad con botones `[-]` y `[+]`:
      - Clic normal: ±1.
      - Shift + Clic: ±10.
      - Ctrl + Clic: ±50.
    - Botón de alternancia `Bloqueado: NO / SI` con icono de candado.
    - Campos de requisitos de desbloqueo (Esmeraldas y Niveles XP) cuando el estado es bloqueado.
    - Botón `Vaciar Ranura` para limpiar el ítem y sus parámetros.
