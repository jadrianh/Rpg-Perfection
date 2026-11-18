# SPEC-05: Fase 2 - Estaciones de Cocina, Parrilla (Grill), Rebalanceo y Banquetes

## 1. Objetivo
Implementar las estaciones de cocina avanzadas y el catálogo gastronómico completo. Bloquea la cocción de alimentos en el horno convencional, expande la fogata para soportar hasta 16 ítems en total (4 por cuadrante), introduce el bloque interactivo de parrilla (`GrillBlock`) con recetas data-driven de 3 ingredientes, factor multiplicador (x2 a x4) y probabilidad del 15% de variantes especiales/doradas. Añade banquetes comunales colocables (`StuffedPumpkinBlock`, `CheesecakeBlock`) y rebalancea los alimentos crudos con una reducción fija del 25% en puntos de hambre.

---

## 2. Archivos Afectados

### Bloques y Entidades de Bloque:
- `src/main/java/com/rpg/cooking/block/GrillBlock.java` (Bloque orientable con propiedad lit, estados visuales y apertura de menú)
- `src/main/java/com/rpg/cooking/block/entity/GrillBlockEntity.java` (Lógica de inventario: 3 slots de entrada, combustible rápido, cocción en lote, multiplicador aleatorio x2-x4 y tirada del 15%)
- `src/main/java/com/rpg/cooking/block/StuffedPumpkinBlock.java` (Banquete colocable de 4 raciones con consumo vía cuenco vacío)
- `src/main/java/com/rpg/cooking/block/CheesecakeBlock.java` (Pastel colocable de 4 porciones consumible al clic o divisible con espada)
- `src/main/java/com/rpg/registry/ModBlocks.java` (Registro de la parrilla y banquetes)
- `src/main/java/com/rpg/registry/ModBlockEntities.java` (Registro de `BlockEntityType` para la parrilla)

### Recetas y Lógica Data-Driven:
- `src/main/java/com/rpg/cooking/recipe/GrillRecipe.java` (Record/Clase inmutable de receta con 3 ingredientes, salida estándar y salida especial)
- `src/main/java/com/rpg/cooking/recipe/GrillRecipeSerializer.java` (Serializador de paquetes de red y JSON para Fabric Recipe API)
- `src/main/java/com/rpg/registry/ModRecipeTypes.java` (Registro del tipo de receta `rpg:grill`)

### Consumibles y Platos:
- `src/main/java/com/rpg/cooking/item/PreparedFoodItem.java` (Clase base con stack de 16, tiempos de consumo configurables y retorno automático de platos/botellas vacías)
- `src/main/java/com/rpg/registry/ModItems.java` (Registro de todos los platos preparados, variantes especiales y porciones de pastel)

### Modificación de Mecánicas Vanilla (Mixins):
- `src/main/java/com/rpg/mixin/CampfireBlockEntityMixin.java` (Extiende la capacidad a stacks de 4 ítems por cuadrante, total 16 ítems)
- `src/main/java/com/rpg/mixin/AbstractFurnaceBlockEntityMixin.java` (Intercepta recetas de fundición y rechaza ítems categorizados como comida cruda)
- `src/main/java/com/rpg/mixin/FoodComponentsMixin.java` (Aplica el multiplicador de 0.75f en nutrición y 0.5f en saturación a carnes/cultivos crudos vanilla)

### Cliente, UI y Red:
- `src/main/java/com/rpg/cooking/menu/GrillMenu.java` (Contenedor de inventario sincronizado con el cliente)
- `src/client/java/com/rpg/client/ui/cooking/GrillScreen.java` (Pantalla interactiva con Two-Phase Rendering usando `GuiGraphicsExtractor`)
- `src/client/java/com/rpg/client/RpgPerfectionClient.java` (Vinculación de `GrillScreen` mediante `MenuScreens`)

---

## 3. Especificación Funcional

### A. Modificaciones a Estaciones Vanilla

1. **Horno Convencional (Bloqueo de Alimentos):**
   - Se intercepta la validación de recetas en `AbstractFurnaceBlockEntityMixin`.
   - Si el resultado de la fundición es un alimento (`stack.has(DataComponents.FOOD)`), la receta se declara inválida y el horno se apaga/no inicia.
   - El horno queda reservado exclusivamente para metales, minerales, arcilla y bloques de construcción.

2. **Fogata Ampliada (Campfire):**
   - En lugar de admitir solo 1 ítem por cada uno de sus 4 cuadrantes, cada cuadrante almacena una pila de hasta 4 unidades del mismo ítem (máximo 16 ítems simultáneos).
   - El temporizador de cocinado procesa cada ítem individualmente (30 segundos por unidad), soltando el resultado al piso conforme cada pieza finaliza su ciclo.

### B. El Grill / Parrilla (`GrillBlock`)

1. **Crafteo:**
   - Fila superior: `Smooth Stone`, `Smooth Stone`, `Smooth Stone`.
   - Fila media: `Bricks`, `Smoker`, `Bricks`.
   - Fila inferior: `Bricks`, `Magma Cream`, `Bricks`.

2. **Funcionamiento e Inventario:**
   - 3 ranuras de entrada (`slot_in_0`, `slot_in_1`, `slot_in_2`).
   - 1 ranura para combustible térmico. Quema carbón, lava o madera, pero rinde **un 50% menos de tiempo** que en un horno común.
   - 1 ranura de salida en lote (`slot_out`).

3. **Ciclo de Cocción por Lotes:**
   - Requiere tener los 3 ingredientes definidos en la receta JSON.
   - Cocina todo el lote junto en un ciclo de 10 segundos (200 ticks).
   - Al terminar el ciclo, consume 1 unidad de cada una de las 3 entradas.

4. **Multiplicador y Tirada Especial (15%):**
   - Multiplicador de cantidad: arroja un multiplicador entero aleatorio entre **x2, x3 y x4** raciones por lote cocinado.
   - Tirada dorada: ejecuta una tirada del **15%**. Si tiene éxito, todo el lote resultante se convierte en su variante especial con efectos aumentados. Si falla (85%), arroja la versión estándar.


## 4. Catálogo de Recetas del Grill (Data-Driven JSON)

Cada receta reside en `data/rpg/recipe/grill/<nombre>.json` con la siguiente estructura:

```json
{
  "type": "rpg:grill",
  "ingredients": [
    { "item": "minecraft:beef" },
    { "item": "minecraft:potato" },
    { "item": "rpg:onion" }
  ],
  "result": { "id": "rpg:steak_and_potatoes" },
  "special_result": { "id": "rpg:special_steak_and_potatoes" },
  "cooking_time": 200
}

```

### Tabla de Entradas y Salidas:

| Receta | Entradas (3 Slots) | Salida Estándar (85%) | Salida Especial (15%) | Beneficio Principal |
| --- | --- | --- | --- | --- |
| **Fired Egg** | Huevo | `fried_egg` | No es exclusivo de grill, se puede cocinar en campfire, furnace, y smoker |
| **Apple Pie** | Manzana (2) + Huevo + Azucar | `apple_pie` | Suerte | 3:00 | Mesa de Crafteo |
| **Chocolate Pie** | Cacao + Huevo + Azucar (2) | `chocolate_pie` | Velocidad III | 3:00 | Mesa de Crafteo |
| **Sweet Berry Cheesecake** | Bayas dulces (2) + Huevo (2) + Azucar + Leche | `sweet_berry_cheesecake` | Haste | 3:00 | Mesa de Crafteo |
| **Onion Soup** | Cebolla + Lechuga + Patata | `onion_soup` | Saturacion |  1:00 |
| **Nether Salad** | Hongo carmesí + Hongo distorsionado + Cerdo Crudo | `nethehr_salad` Fire Resistance I | 1:00 |
| **Steak & Potatoes** | Ternera Cruda + Patata + Cebolla | `steak_and_potatoes` | Fuerza I | 1:00 |
| **Roasted Mutton Chops** | Cordero Crudo + Berenjena + Tomate | `roasted_mutton_chops` | Regeneración I | 1:00 |
| **Squid Ink Pasta** | Tinta de Calamar + Trigo + Tomate | `squid_ink_pasta` | Visión Nocturna + Gracia de Delfín | 1:00 |
| **Roast Chicken** | HAS_SPECIAL | Pollo Crudo + Naranja + Lechuga | `roast_chicken` | `roast_chicken_special` | Firmeza / Anti-retroceso |
| **Grilled Salmon** | Salmón Crudo + Tomate + Lechuga | `grilled_salmon` | Nado Veloz + Respiración Acuática | 1:00 |
| **Honey Glazed Ham** | HAS_SPECIAL | Cerdo Crudo + Frasco de Miel + Piña | `honey_glazed_ham` | `honey_glazed_ham_special` | Resistencia II + Saturación sostenida |
| **Gleaming Salad** | HAS_SPECIAL | Lechuga + Glow Berries + Tomate | `gleaming_salad` | `gleaming_salad_special` | Absorción II (Corazones Dorados) |
| **Stuffed Pumpkin** | HAS_SPECIAL | Calabaza vacía + Maíz + Ternera/Cerdo | `stuffed_pumpkin` | `stuffed_pumpkin_special` | Saturacion II |

---

## 5. Restricciones Técnicas

1. **Two-Phase Rendering en `GrillScreen`:**
* La pantalla debe usar exclusivamente `extractRenderState(GuiGraphicsExtractor, int, int, float)`.
* Prohibido invocar llamadas directas de renderizado legacy.


2. **Ciclo de Vajilla:**
* Todos los platos consumibles que se craftearon en cuencos o vasos deben devolver `Items.BOWL` o `Items.GLASS_BOTTLE` al jugador tras terminar la animación de comer/beber.


3. **Persistencia NBT:**
* El bloque `GrillBlockEntity` debe guardar el combustible restante, tiempo de cocción actual y los ítems de las 5 ranuras usando `ValueOutput` y `ValueInput`.



---

## 6. Criterios de Aceptación

* [ ] Intentar cocinar carne, pollo, pescado o patatas en un horno regular falla o no inicia el proceso.
* [ ] La fogata permite cargar hasta 4 unidades por ranura (16 carnes en total) y las va cocinando progresivamente.
* [ ] El Grill se craftea con la receta de piedras lisas, ladrillos, smoker y crema de magma.
* [ ] Colocar los 3 ingredientes válidos en el Grill junto con combustible procesa el lote completo y multiplica el resultado por x2, x3 o x4.
* [ ] El 15% de las cocciones en el Grill entrega la variante dorada/especial con efectos ampliados.
* [ ] El bloque de calabaza rellena y el cheesecake se pueden colocar en el mundo e interactuar en 4 porciones.
* [ ] `./gradlew compileJava compileClientJava` finaliza sin errores.
