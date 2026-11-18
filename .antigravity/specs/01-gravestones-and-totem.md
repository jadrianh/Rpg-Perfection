# SPEC-01: Módulo de Tumbas (Gravestones) y Totem of Keeping

## 1. Objetivo
Implementar un sistema de preservación de pertenencias tras la muerte mediante bloques de lápida interactivos (`GravestoneBlock`), con capacidad de almacenar inventario completo y el 75% de la experiencia acumulada. Limita a un máximo de 3 tumbas activas por jugador, destruyendo la más antigua y arrojando su contenido si se genera una cuarta. Incluye el ítem `Totem of Keeping` para evitar la pérdida de inventario al morir, y una pantalla de teletransporte accesible mediante diálogo de NPC por 250 esmeraldas (físicas o de la bóveda virtual).

---

## 2. Recursos y Archivos Afectados

### Recursos Gráficos y Modelos:
- Modelos Vanilla JSON: `./.resources/models/` (3 variantes de lápida con sus texturas mapeadas a bloques estándar).
- Interfaces Gráficas: `./.resources/gui/gravestones/` (menu base 256x256 px) y `./.resources/gui/commons/` (botones `exit`, `info`). Referencia visual de la UI final: `menu_example.png`.

### Servidor y Capa Común:
- `src/main/java/com/rpg/gravestone/GravestoneBlock.java` (Bloque con resistencia irrompible e interacción exclusiva por dueño)
- `src/main/java/com/rpg/gravestone/GravestoneBlockEntity.java` (Almacenamiento de ítems con slots exactos, EXP y UUID del propietario)
- `src/main/java/com/rpg/gravestone/GravestoneManager.java` (Cola de hasta 3 tumbas por UUID, descarte de la 4ª tumba y lógica de teletransporte seguro)
- `src/main/java/com/rpg/item/TotemOfKeepingItem.java` (Ítem pasivo que previene la creación de tumba al consumirse del inventario)
- `src/main/java/com/rpg/item/RpgItems.java` (Registro del `totem_of_keeping`)
- `src/main/java/com/rpg/netcode/Payloads.java` (Payloads `OpenGravestonesScreenPayload`, `RequestGraveTeleportPayload`)
- `src/main/java/com/rpg/netcode/ServerDialogueNetcode.java` (Recepción de cobro y despacho del teletransporte seguro)
- `src/main/java/com/rpg/RpgPerfection.java` (Registro de bloques, BlockEntity y eventos de muerte)

### Cliente y GUI:
- `src/client/java/com/rpg/client/ui/gravestone/GravestonesScreen.java` (Pantalla de 3 botones + exit construida según `menu_example`)
- `src/client/java/com/rpg/client/netcode/ClientDialogueNetcode.java` (Apertura de la pantalla al invocar la acción desde un diálogo)

---

## 3. Especificación Funcional

### A. Ítem `Totem of Keeping`
- **Ubicación:** Funciona desde cualquier ranura del inventario del jugador (no requiere estar en la mano principal o secundaria).
- **Activación:** Se intercepta en el evento de muerte antes de procesar drops o tumbas.
- **Efecto:**
  - Se consume por completo (-1 unidad).
  - El jugador muere y reaparece en su punto de reaparición (*spawn point*) con el 100% de su inventario y experiencia intactos.
  - No se genera ninguna lápida ni se altera la cola de tumbas activas.
  - Emite sonido `SoundEvents.TOTEM_USE` y partículas correspondientes.

### B. Generación de Lápida (`GravestoneBlock`)
- **Condición de Bloque Base:**
  - Si el jugador muere dentro de lava o sobre ella: coloca un bloque de obsidiana (`Blocks.OBSIDIAN`) directamente debajo de la lápida.
  - Si muere en agua: coloca un bloque de coral azul (`Blocks.TUBE_CORAL_BLOCK`) debajo de la lápida.
  - Si muere en el vacío (`pos.getY() < minY`): sitúa la tumba en la coordenada segura más baja con soporte.
- **Variante Visual:**
  - Selecciona de forma aleatoria una de las 3 variantes de modelo disponibles en `./.resources/models/` mediante una propiedad de bloque (`BlockStateProperties` o propiedad entera `variant: 0..2`).
- **Resistencia:** Dureza infinita (`destroyTime = -1.0f`), inmune a explosiones y pistones. Solo el propietario puede destruirla o abrirla.

### C. Almacenamiento y Recuperación de Pertenencias
- **Persistencia en `GravestoneBlockEntity`:**
  - Almacena lista de `ItemStack` respetando índices de armadura, mano secundaria e inventario general.
  - Almacena el `75%` de la experiencia total del jugador (`totalExperience * 0.75f`). El 25% restante se destruye permanentemente.
- **Reclamación por Clic Derecho:**
  - Solo reacciona si `player.getUUID()` coincide con el dueño de la tumba.
  - Reequipa de forma automática los objetos en sus ranuras originales (casco, pechera, grebas, botas, offhand).
  - Los ítems restantes van al inventario principal; si este se satura, caen al suelo junto al bloque.
  - La experiencia retenida (75%) cae al suelo en orbes de experiencia (`ExperienceOrb`).
  - La tumba se destruye y se elimina del registro en `GravestoneManager`.

### D. Límite de 3 Tumbas por Jugador
- Cada jugador mantiene una cola estricta de hasta 3 tumbas activas.
- Si un jugador muere y ya tiene 3 tumbas registradas:
  1. Se localiza la 1ª tumba (la más antigua).
  2. Dicho bloque se quiebra en el mundo.
  3. Todo su contenido guardado cae al suelo en sus coordenadas, dándole una última oportunidad de recuperación antes del despawn estándar.
  4. La nueva tumba toma el tercer slot disponible.

### E. Pantalla de Teletransporte (`GravestonesScreen`)
- **Conexión con NPCs:** Los NPCs invocan la apertura mediante una acción dentro de un nodo del árbol de diálogo (`DialogueOption` con acción `open_screen:gravestones`).
- **Layout y Componentes:**
  - Construido según `./.resources/gui/gravestones/menu_example.png`.
  - Botón de salida (`exit`) importado desde `./.resources/gui/commons/`.
  - Tres botones centrales correspondientes a las tumbas activas (Tumba 1, Tumba 2, Tumba 3).
  - Si una tumba no existe, su botón correspondiente se renderiza en estado deshabilitado.
  - Cada entrada muestra la dimensión, coordenadas y tiempo transcurrido.
- **Costo de Teletransporte:** 250 esmeraldas.
  - Valida fondos en dos pasos: primero intenta debitar de `EmeraldBankManager.removeBalance(player, 250)`; si no alcanza, busca y descuenta 250 esmeraldas físicas (o su equivalente en bloques) del inventario del jugador.
  - Si no dispone de fondos en ninguno de los dos depósitos, cancela la acción y emite sonido `SoundEvents.VILLAGER_NO`.
- **Destino del Teletransporte:**
  - Funciona entre cualquier dimensión (`Level.OVERWORLD`, `Level.NETHER`, `Level.END`).
  - Calcula un punto aleatorio en un radio de 30 a 50 bloques respecto a la lápida seleccionada.
  - Ejecuta `findSafePosition`: exige un bloque sólido por debajo y al menos dos bloques de aire libres por encima, libre de lava o fuego.

---

## 4. Restricciones Técnicas

1. **Two-Phase Rendering Obligatorio:**
   - `GravestonesScreen` debe usar exclusivamente `extractRenderState(GuiGraphicsExtractor, int, int, float)`.
   - Manejo de clics de los 4 botones mediante `MouseButtonEvent`.
2. **Modelos Vanilla Estándar:**
   - La tumba es un bloque (`Block`) con variantes estándar de Minecraft (blockstates JSON y texturas asociadas). No requiere `AzEntityRenderer`.
3. **Cálculo Preciso de Experiencia:**
   - El cálculo del 75% debe operar sobre la experiencia total acumulada (`Player.totalExperience`) y generar las entidades `ExperienceOrb` en el servidor al abrir la tumba.
4. **Desacoplamiento de Diálogos:**
   - El NPC no tiene código cableado de tumbas; la orden de apertura viaja como payload estándar (`OpenScreenPayload("gravestones")`) activado por el nodo del diálogo.

---

## 5. Criterios de Aceptación

- [ ] Morir con un `Totem of Keeping` en cualquier ranura del inventario evita el drop, consume el tótem y reaparece al jugador en su cama/spawn con todo su equipo.
- [ ] Morir sin el tótem en lava coloca obsidiana debajo de la lápida; en agua coloca coral azul.
- [ ] La tumba generada es indestructible para otros jugadores y no se puede romper por explosiones.
- [ ] Al hacer clic derecho en la tumba propia, reequipa armadura y mano secundaria, vacía el resto al inventario/suelo y suelta el 75% de la EXP en orbes.
- [ ] Al registrarse una 4ª tumba, la 1ª desaparece del mapa soltando sus ítems al suelo.
- [ ] Desde el menú del NPC, pagar 250 esmeraldas (banco o físicas) teletransporta al jugador de forma segura entre 30 y 50 bloques de la tumba seleccionada, incluso entre distintas dimensiones.
- [ ] `.\gradlew compileJava compileClientJava` compila con cero errores.