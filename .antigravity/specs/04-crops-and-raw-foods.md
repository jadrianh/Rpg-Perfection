# SPEC-04: Fase 1 - Sistema de Cultivos, Agricultura y Alimentos Base

## 1. Objetivo
Implementar los 9 cultivos base inspirados en Blossom Studios (Tomate, Piña, Maíz, Chile, Lechuga, Banana, Berenjena, Naranja y Cebolla). Cada cultivo debe poseer ciclos de crecimiento progresivo (`BlockStateProperties.AGE_7`), permitir la obtención de semillas mediante crafteo directo, integrarse a la generación procedural del mundo en estado maduro y registrar sus frutos como consumibles listos para el consumo crudo.

---

## 2. Archivos Afectados

### Bloques y Agricultura:
- `src/main/java/com/rpg/cooking/block/BaseCropBlock.java` (Clase base de cultivo que extiende `CropBlock` con control de recolección y ciclo)
- `src/main/java/com/rpg/cooking/block/TallCropBlock.java` (Variante de dos bloques de altura para el maíz con estados superior/inferior)
- `src/main/java/com/rpg/cooking/block/FruitLeavesBlock.java` (Hojas/arbustos con estados de maduración y recolección para naranja y banana)
- `src/main/java/com/rpg/registry/ModBlocks.java` (Registro central de bloques de cultivo y hojas frutales)

### Ítems y Consumibles:
- `src/main/java/com/rpg/cooking/item/CropSeedItem.java` (Ítem de semilla vinculado a su bloque correspondiente)
- `src/main/java/com/rpg/cooking/item/RawFoodItem.java` (Frutas y verduras crudas con sus componentes nutricionales)
- `src/main/java/com/rpg/registry/ModItems.java` (Registro central de semillas, verduras y frutas)
- `src/main/java/com/rpg/registry/ModItemGroups.java` (Inyección en la pestaña de alimentos e ingredientes en creativo)

### Generación de Mundo (Worldgen):
- `src/main/java/com/rpg/worldgen/CropGeneration.java` (Configuración de parches de cultivos silvestres maduros en biomas Vanilla)

### Recursos (Data y Assets):
- Modelos de bloque y blockstates: `src/main/resources/assets/rpg/blockstates/` y `models/block/`
- Texturas de ítems y cultivos: mapeo directo desde `./.resources/` (Farming Expansion)
- Recetas data-driven de semillas: `src/main/resources/data/rpg/recipe/seeds/`

---

## 3. Especificación Funcional

### A. Catálogo de Cultivos y Clasificación Técnica

1. **Cultivos de Suelo Estándar (Farmland):**
   - **Tomate (`tomato`):** Requiere tierra arada (*Farmland*).
   - **Chile (`chili`):** Requiere tierra arada.
   - **Lechuga (`lettuce`):** Requiere tierra arada; Crecimiento rápido.
   - **Berenjena (`eggplant`):** Requiere tierra arada.
   - **Cebolla (`onion`):** Requiere tierra arada.
   - **Piña (`pineapple`):** Crecimiento más lento, requiere niveles de luz altos.

2. **Cultivo Alto (Tall Crop):**
   - **Maíz (`corn`):** Crece en tierra arada hasta alcanzar su altura maxima al llegar a sus fases finales de maduración.

3. **Frutos de Árbol / Arbusto:**
   - **Naranja (`orange`) y Banana (`banana`):** Plantas de hojas frutales o arbustos silvestres que pueden cosecharse con clic derecho sin destruir el bloque una vez maduran, o mediante corte directo, el bloque puede producir tres o cuatro veces mas, hasta marchitarse en su ultima cosecha y destruirse.

### B. Ciclo de Semillas y Cosecha Renovable
- **Extracción de Semillas:** Colocar cualquier fruta o verdura en una mesa de crafteo o en la rejilla de 2x2 del inventario entrega 1x semilla correspondiente (ej. `tomato -> tomato_seeds`).
- **Cosecha por Clic Derecho:** Al alcanzar la fase máxima (`AGE == MAX_AGE`), hacer clic derecho sobre la planta entrega el fruto cosechado y reinicia el bloque a la fase 1 o 2 sin necesidad de replantar. Si se destruye manualmente con la mano o azadón, arroja entre 1 y 3 frutos más 1 semilla.

### C. GeneraciÃ³n Natural en el Mundo
- Los parches de cultivos silvestres aparecen dispersos en la superficie del Overworld durante la generaciÃ³n de chunks mediante BiomeModifications:
  - **Pantanos (Swamp, Mangrove Swamp):** Cebolla (Exclusiva de pantano).
  - **Taigas (Taiga, Snowy Taiga, Old Growth Taigas):** Berenjena (Exclusiva de taiga).
  - **Bosque de Abedules (Birch Forest, Old Growth Birch Forest):** Lechuga (Exclusiva de abedul).
  - **Sabana (Savanna, Savanna Plateau, Windswept Savanna):** Naranjas y Chile (Naranjas retiradas de planicies para evitar saturaciÃ³n).
  - **Jungla (Jungle, Bamboo Jungle, Sparse Jungle):** Banana y PiÃ±a.
  - **Planicies y Bosques Templados (Plains, Sunflower Plains, Meadow, Forest, Flower Forest, Dark Forest):** Tomate.
  - **Planicies Abiertas (Plains, Sunflower Plains, Meadow):** MaÃ­z.
  - **Tierras CÃ¡lidas (Badlands):** Chile.
- **Tasas y Rareza:**
  - Arbustos frutales (Banana, Naranja): 1 en 16-18 chunks, 12 intentos por parche.
  - Cultivos de suelo: 1 en 14-20 chunks, 18 intentos por parche.
- **Estado de Spawn:** Aparecen colocados en el mundo siempre en su **estado mÃ¡ximo de maduraciÃ³n**, listos para ser recolectados por el jugador explorador.

### D. Estadísticas Nutricionales de los Alimentos Crudos

| Alimento | Puntos de Nutrición | Muslitos | Saturación | Notas de Consumo |
| :--- | :--- | :--- | :--- | :--- |
| **Tomate** | 2 | 1.0 | 0.2f | Hidratación básica |
| **Lechuga** | 1 | 0.5 | 0.2f | Consumo rápido (16 ticks) |
| **Cebolla** | 2 | 1.0 | 0.2f | Sabor acre |
| **Chile** | 1 | 0.5 | 0.1f | Consumo rápido, ligero picor cosmético |
| **Berenjena** | 2 | 1.0 | 0.2f | Digestión densa |
| **Maíz** | 3 | 1.5 | 0.3f | Fibra vegetal |
| **Piña** | 3 | 1.5 | 0.3f | Fruta tropical |
| **Naranja** | 3 | 1.5 | 0.3f | Consumo rápido (24 ticks) |
| **Banana** | 3 | 1.5 | 0.3f | Consumo rápido (24 ticks) |

---

## 4. Restricciones Técnicas

1. **Separación Limpia de Registro:**
   - Todo bloque de cultivo debe registrarse en `RpgBlocks` y su semilla/fruto asociado en `RpgItems`.
   - Utilizar `FoodComponent` o `FoodProperties.Builder` nativo de Minecraft 26.x registrado en `DataComponents.FOOD`.
2. **Generación con Features Vanilla:**
   - Usar `ConfiguredFeature` de tipo `Feature.RANDOM_PATCH` con un `SimpleBlockStateProvider` configurado al estado maduro.
   - Prohibido sobrescribir generadores de biomas enteros; usar `BiomeModifications.addFeature` de Fabric API en la fase `VEGETAL_DECORATION`.
3. **Cero Dependencias Foráneas:**
   - La implementación debe ser 100% nativa Fabric sin requerir Farmer's Delight u otras APIs externas de cocina.

---

## 5. Criterios de Aceptación

- [ ] Todos los 9 cultivos, frutos y sus semillas aparecen registrados y accesibles en la pestaña del modo creativo correspondiente.
- [ ] Colocar un fruto crudo en la rejilla de crafteo del jugador retorna su semilla respectiva.
- [ ] Las semillas pueden plantarse en tierra arada (*Farmland*) y avanzan de fase visual con el tiempo o al aplicarles polvo de hueso (*Bone Meal*).
- [ ] Al llegar al estado maduro, hacer clic derecho sobre la planta recolecta el fruto y preserva la raíz para un nuevo ciclo.
- [ ] Al explorar un mundo nuevo, se generan parches naturales de estos cultivos maduros en sus biomas respectivos.
- [ ] `./gradlew compileJava compileClientJava` finaliza con cero errores y cero advertencias.
