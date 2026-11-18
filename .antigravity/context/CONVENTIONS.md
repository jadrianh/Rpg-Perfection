# Reglas Técnicas y Restricciones de Código - Fabric 0.20.1 (Noviembre 2026)

## 1. Entorno de Ejecución
- **Plataforma:** Fabric Loader (v0.20.1+)
- **Versión de Minecraft:** 1.21.3 
- **Java:** 25
- **Mapeos:** Mojang Mappings Oficiales
- **Librería de Animación:** AzureLib 4.1.1

## 2. Registro de Bloques e Ítems
- **Registro con `setId` Obligatorio:** Toda propiedad de ítem o bloque debe asociar su identificador en el builder:
  ```java
  new Item.Properties().setId(ITEM_KEY).stacksTo(1);
  BlockBehaviour.Properties.of().setId(BLOCK_KEY).destroyTime(2.0f);
  ```
- **Hitboxes Rotacionales (VoxelShapes):** Todo bloque con propiedad `FACING` debe evaluar la dirección en `getShape` devolviendo las constantes cardinales calculadas (`SHAPE_NORTH`, etc.). Prohibido usar formas fijas que no roten con el modelo.
- **Reacción a Pistones:** Usar la constante oficial moderna `PushReaction.IMMOVEABLE`.

## 3. Interfaces de Usuario (Screens) y Gráficos
- **Método de Renderizado:** Las pantallas (`Screen`) deben seguir utilizando el sistema estándar de renderizado mediante `GuiGraphics`. Prohibido inventar abstracciones como extractores de estado para la UI.
  ```java
  @Override
  public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      // 1. Renderizar fondo (si aplica)
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
      // 2. Operaciones nativas
      guiGraphics.fill(x0, y0, x1, y1, color);
      guiGraphics.drawString(this.font, textComponent, x, y, color, false);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
  }
  ```
- **Apertura de Pantallas:** Usar `Minecraft.getInstance().setScreen(Screen)`.

## 4. Directiva de Tooltips e Interfaces (Cero Emojis y Colores Estandarizados)
- **Prohibición de Emojis / Caracteres Especiales:** Prohibido usar caracteres Unicode como `▶`, `✦`, `⚔` para simular botones o adornos en tooltips.
- **Iconos Visuales Nativos:** Toda iconografía de interacción debe renderizarse desde texturas PNG reales (`textures/gui/tooltip/`) implementando la interfaz `ClientTooltipComponent` y utilizando el método oficial `guiGraphics.renderTooltip`.
- **Estandarización de Colores según Tipo de Clic:** El texto explicativo de las acciones de ratón debe coincidir estrictamente con el color del icono nativo asociado:
  - Clic Derecho (`r-click.png`): Verde (`&a` / `§a`).
  - Clic Izquierdo (`l-click.png`): Aqua (`&b` / `§b`).
  - Clic + Shift (`l-click_shift.png`, `r-click_shift.png`): Oro / Naranja (`&6` / `§6`).
- **Excepcion:** La unica excepcion es cuando el tooltip, stat o descripcion requiera o pueda necesitar de la iconografia oficial del mod, en cuyo caso siempre es mejor que preguntes.

## 5. Manejo de Eventos de Entrada (Mouse & Keyboard)
- **Eventos Estándar de GLFW:** Se deben respetar los índices nativos de ratón. El Clic Izquierdo SIEMPRE es el botón `0`. El Clic Derecho es el botón `1`.
- **Firmas Obligatorias:**
  ```java
  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) { // Clic Izquierdo nativo
          // Lógica
          return true;
      }
      return super.mouseClicked(mouseX, mouseY, button);
  }
  ```

## 6. Persistencia y Transmisión de Datos (Data Components)
- **Ítems (Cero NBT Legacy):** No utilizar `stack.getTag()`. Toda la persistencia en ítems utiliza Data Components:
  ```java
  stack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
  ```
- **BlockEntities (NBT con Registros):** Las entidades de bloque siguen usando NBT, pero requieren obligatoriamente el parámetro `HolderLookup.Provider` en las snapshots de finales de 2026:
  ```java
  @Override
  protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.miDato = tag.getInt("mi_dato");
  }

  @Override
  protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putInt("mi_dato", this.miDato);
  }
  ```

## 7. Networking en Fabric
- **Definición de Payloads:** Implementar `CustomPacketPayload` con su correspondiente `Type<T>` y `StreamCodec<RegistryFriendlyByteBuf, T>`.
- **Hilos de Ejecución:** Los paquetes que llegan al cliente o servidor deben delegarse inmediatamente al hilo principal del juego:
  ```java
  ClientPlayNetworking.registerGlobalReceiver(MiPayload.TYPE, (payload, context) -> {
      context.client().execute(() -> { /* Lógica en hilo principal */ });
  });
  ```

## 8. Separación Estricta de Entornos (Client vs Common)
- Ninguna clase dentro del entorno común (`src/main/`) puede importar paquetes de `net.minecraft.client.*`. Toda interacción visual del cliente debe estar estrictamente aislada en el punto de entrada de Cliente (`src/client/`).

## 9. Política de Documentación
- Código autoexplicativo con nombres semánticos.
- Comentarios limitados estrictamente a explicar el **"porqué"** de una decisión técnica o lógicas de negocio complejas. Cero emojis en el código fuente.
