# SPEC-12: Sistema Modular de Sets de Armaduras y Forja por Runas

## 1. Objetivo
Implementar un sistema modular, escalable y optimizado para Minecraft 1.21.3+ / 26.3 bajo Fabric 0.20.1 que permita crear sets de armaduras de 2 o 4 piezas enfocados en fortalecer facetas del personaje (arquetipos de combate sin mención explícita de clases en la interfaz). 

Estas armaduras no se crean mediante mesas de trabajo convencionales, sino a través de la interfaz de **Forja** del Herrero (`BlacksmithMenu`), combinando una **Runa específica** con una pieza de armadura base compatible (cuero, hierro, oro, malla, diamante, netherita o modded). La armadura resultante **hereda 1:1** todas las estadísticas, encantamientos, durabilidad, moldes y materiales de reparación del yunque de la armadura base, añadiendo además los beneficios del set al estar equipado en el cuerpo del jugador.

---

## 2. Recursos y Archivos Afectados

### Paquetes y Clases Creadas:
- `src/main/java/com/rpg/equipment/armorset/ArmorSet.java`: Registro inmutable con patrón Builder para definir cualquier set, sus ranuras requeridas, runa asociada, bonos de atributos y modificadores de daño.
- `src/main/java/com/rpg/equipment/armorset/ArmorSetAttributeBonus.java`: Registro de bonificaciones de atributos con modificadores transitorios e identificadores únicos.
- `src/main/java/com/rpg/equipment/armorset/ArmorSetDamageModifier.java`: Interfaz funcional para ganchos de daño (perks pasivos de mitigación).
- `src/main/java/com/rpg/equipment/armorset/ArmorSetRegistry.java`: Registro centralizado de sets, piezas y runas, con el motor de transformación y copia 1:1 de Data Components.
- `src/main/java/com/rpg/equipment/armorset/ArmorSetManager.java`: Gestor de ciclo de vida de modificadores de atributos, mitigación de daño y formateo reactivo de tooltips.

### Clases Modificadas:
- `src/main/java/com/rpg/blacksmith/menu/BlacksmithMenu.java`: Integración activa de la pestaña `TAB_FORGE` para calcular resultados en tiempo real (`updateForgeResult`) y consumir materiales con feedback sonoro al retirar (`onTakeForgeResult`).
- `src/main/java/com/rpg/item/BarrelChestplateItem.java`: Limpieza de lore antiguo, preservación de soporte de tintado vanilla y delegación de tooltip al gestor modular.
- `src/main/java/com/rpg/item/WoodenBucketHelmetItem.java`: Limpieza de lore antiguo y delegación de tooltip al gestor modular.
- `src/main/java/com/rpg/registry/ModItems.java`: Registro de `BARREL_RUNE`.
- `src/main/java/com/rpg/registry/ModItemGroups.java`: Inclusión de la runa en la pestaña de ingredientes.
- `src/main/java/com/rpg/registry/ModDataComponents.java`: Registro del componente `BASE_ARMOR_ID` (`DataComponentType<Identifier>`) para trazabilidad de procedencia.
- `src/main/java/com/rpg/mixin/PlayerEntityArtifactMixin.java`: Inyección periódica en `tick` para aplicar/remover atributos del set y `@ModifyVariable` en `actuallyHurt` para mitigación de daño pasivo.
- `src/client/java/com/rpg/client/RpgPerfectionClient.java`: Registro del proveedor reactivo del cliente (`setClientPieceCounter`) que evalúa el inventario corporal de `Minecraft.getInstance().player`.

### Recursos Gráficos y Modelos:
- Textura de Runa: `textures/item/barrel_rune.png` (proveniente de `.resources/item/barrell_rune.png`).
- Modelos de Ítem de Runa: `models/item/barrel_rune.json` y definición moderna `items/barrel_rune.json`.
- Receta de Tintado: `data/rpg-perfection/recipe/barrel_chestplate_dyed.json` (`minecraft:crafting_dye`).

---

## 3. Arquitectura del Sistema Modular (`com.rpg.equipment.armorset`)

### A. Definición Declarativa (`ArmorSet`)
Cada set se construye de forma completamente declarativa y desacoplada mediante su `Builder`:
```java
ArmorSet set = ArmorSet.builder(Identifier.fromNamespaceAndPath("rpg-perfection", "barrel_knight"))
    .titleKey("armorset.rpg-perfection.barrel_knight.title")
    .requiredPieces(2) // 2 para sets de 2 piezas, 4 para sets completos
    .rune(ModItems.BARREL_RUNE)
    .piece(EquipmentSlot.HEAD, ModItems.WOODEN_BUCKET_HELMET)
    .piece(EquipmentSlot.CHEST, ModItems.BARREL_CHESTPLATE)
    .attributeBonus(
        Attributes.ARMOR_TOUGHNESS,
        Identifier.fromNamespaceAndPath("rpg-perfection", "set_barrel_knight_toughness"),
        2.0,
        AttributeModifier.Operation.ADD_VALUE,
        "armorset.rpg-perfection.barrel_knight.bonus_toughness"
    )
    .attributeBonus(
        Attributes.KNOCKBACK_RESISTANCE,
        Identifier.fromNamespaceAndPath("rpg-perfection", "set_barrel_knight_knockback"),
        0.20,
        AttributeModifier.Operation.ADD_VALUE,
        "armorset.rpg-perfection.barrel_knight.bonus_knockback"
    )
    .damageModifier((player, source, amount) -> {
        if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
            return amount * 0.85F; // -15% daño
        }
        return amount;
    })
    .perkTooltipKey("armorset.rpg-perfection.barrel_knight.perk_bulwark")
    .build();
```

### B. Herencia 1:1 en Forja (`ArmorSetRegistry.copyArmorComponents`)
Al combinar la runa con la armadura base en `BlacksmithMenu`, el motor transfiere exactamente los siguientes `DataComponents` de la pieza original a la nueva:
1. **Durabilidad:** `DataComponents.MAX_DAMAGE` y el daño actual `DataComponents.DAMAGE`.
2. **Atributos de Armadura:** `DataComponents.ATTRIBUTE_MODIFIERS` (conservando armadura, dureza y empuje nativos del material base: cuero, hierro, diamante, netherita, etc.).
3. **Encantamientos:** `DataComponents.ENCHANTMENTS` (transfiere Protecciones, Irrompibilidad, Reparación, etc.).
4. **Reparabilidad en Yunque:** `DataComponents.REPAIRABLE` (la pieza transformada sigue aceptando lingotes de netherita, diamantes, lingotes de hierro o escamas según la base original).
5. **Inmunidades:** `DataComponents.DAMAGE_RESISTANT` (preserva la inmunidad al fuego/lava de Netherite).
6. **Cosméticos y Nombres:** `DataComponents.CUSTOM_NAME`, `DataComponents.TRIM`, `DataComponents.DYED_COLOR`, `DataComponents.REPAIR_COST` e `UNBREAKABLE`.
7. **Trazabilidad:** Almacena el `Identifier` base en `ModDataComponents.BASE_ARMOR_ID`.

---

## 4. Set Caballero Barril (`barrel_knight`)

Diseñado como un set de **Tanque Mid-Game** (equilibrado, accesible tras conseguir armadura de hierro/diamante y la runa, sin anular los peligros del end-game):

* **Composición:** 2 piezas (`wooden_bucket_helmet` y `barrel_chestplate`).
* **Runa de Creación:** `barrel_rune`.
* **Bonificaciones activas al equipar (2/2):**
  * `+2 Dureza de Armadura` (`ARMOR_TOUGHNESS` +2.0).
  * `+20% Resistencia al Empuje` (`KNOCKBACK_RESISTANCE` +0.20).
  * `Parapeto (-15% daño de proyectil y explosión)`: Reduce en un 15% todo daño procedente de flechas, tridentes, fuego y detonaciones de creepers o dinamita.
* **Capa Dinámica y Supresión:**
  * La pechera cuenta con capa 3D modelada e integrada con físicas de jugador (`capeFlap`, `capeLean`, agacharse, nadar y volar con élitros).
  * Suprime automáticamente la capa vanilla del jugador (`CapeLayerMixin` y `AvatarRendererMixin`) mientras la pechera esté puesta para evitar superposiciones gráficas.
  * Permite tintado con cualquier tinte en mesa de trabajo (`barrel_chestplate_dyed.json`).

---

## 5. Tooltips Reactivos en Tiempo Real (Visión Vanilla)

El tooltip sigue un diseño estrictamente vanilla y conciso (cero lore innecesario, sin títulos redundantes):
1. **Título Reactivo:** Muestra el nombre del set y la cantidad exacta de piezas colocadas en el cuerpo:
   `Caballero Barril (X/Total)`
2. **Criterio Estricto de Detección:**
   * La función `ArmorSetManager.countEquippedPieces` inspecciona exclusivamente las 4 ranuras corporales de armadura (`HEAD`, `CHEST`, `LEGS`, `FEET`).
   * Tener piezas en la mochila, hotbar, mano secundaria o cofres **no cuenta**.
3. **Estado Visual de Bonificaciones:**
   * **Incompleto `(0/2)` o `(1/2)`:** El título muestra el progreso actual y las líneas de estadísticas se renderizan en **Gris (`ChatFormatting.GRAY`)**, indicando visualmente que los beneficios aún no están activos.
   * **Completo `(2/2)`:** Las bonificaciones se iluminan en **Aqua Oscuro (`ChatFormatting.DARK_AQUA`)**, confirmando que el bono está activo.
4. **Procedencia Base:** Si la pieza proviene de una forja, se agrega una línea discreta en gris oscuro: `Forjado con: Pechera de diamante`.
5. **Indicador de Tintado:** Si la capa fue teñida, Minecraft muestra de forma nativa la etiqueta `Teñido` (`item.dyed`) en cursiva gris.

```text
Caballero Barril (1/2)
 +2 Dureza de armadura
 +20% Resistencia al empuje
 Parapeto (-15% daño de proyectil y explosión)
Forjado con: Pechera de netherita
```

---

## 6. Guía de Extensibilidad para Nuevos Sets (Futuros Desarrolladores / Modelos IA)

Para agregar un nuevo set al juego (por ejemplo, un set de 4 piezas de DPS o un set de 2 piezas de utilidad):

1. **Crear o registrar la Runa:**
   Registrar el ítem de la runa en `ModItems.java` (ej. `CENOTAPH_RUNE`).
2. **Crear o registrar las Piezas de Armadura:**
   Registrar las piezas requeridas (Casco, Pechera, Pantalones, Botas) usando la convención habitual de AzureLib/Item.
3. **Registrar el Set en `ArmorSetRegistry.java`:**
   ```java
   public static final ArmorSet CENOTAPH_KNIGHT = register(
       ArmorSet.builder(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "cenotaph_knight"))
           .titleKey("armorset.rpg-perfection.cenotaph_knight.title")
           .requiredPieces(4)
           .rune(ModItems.CENOTAPH_RUNE)
           .piece(EquipmentSlot.HEAD, ModItems.CENOTAPH_HELMET)
           .piece(EquipmentSlot.CHEST, ModItems.CENOTAPH_CHESTPLATE)
           .piece(EquipmentSlot.LEGS, ModItems.CENOTAPH_LEGGINGS)
           .piece(EquipmentSlot.FEET, ModItems.CENOTAPH_BOOTS)
           .attributeBonus(Attributes.ATTACK_DAMAGE, id("cenotaph_damage"), 3.0, AttributeModifier.Operation.ADD_VALUE, "armorset.rpg-perfection.cenotaph.bonus_damage")
           .build()
   );
   ```
4. **Agregar traducciones en `en_us.json` y `es_es.json`:**
   ```json
   "armorset.rpg-perfection.cenotaph_knight.title": "Cenotaph Knight (%s/%s)",
   "armorset.rpg-perfection.cenotaph.bonus_damage": " +3 Attack Damage"
   ```
5. **Listo:** La forja del herrero, la herencia 1:1 de componentes de datos, el cálculo de reactividad y la aplicación de modificadores transitorios funcionarán de manera inmediata y automática sin tocar ninguna otra clase del mod.

---

## 7. Buenas Prácticas Técnicas y Restricciones
- **Aislamiento Cliente/Servidor:** `ArmorSetManager` se encuentra en el entorno común (`src/main/`). Para consultar al jugador local en los tooltips sin provocar `NoClassDefFoundError` en servidores dedicados, se utiliza un hook desacoplado `ToIntFunction<ArmorSet> clientPieceCounter` inyectado en `RpgPerfectionClient.onInitializeClient`.
- **Modificadores Transitorios:** Se emplean exclusivamente modificadores transitorios (`addTransientModifier` y `removeModifier`) con `Identifier` fijos. Esto garantiza que nunca se corrompa ni contamine el NBT persistente del jugador al guardar la partida.
- **DataComponents Nativos:** El sistema hace uso estricto del estándar de componentes de Minecraft 1.21.3+ / 26.3, eliminando cualquier manipulación arcaica de NBT (`stack.getTag()`).
- **Política de Cero Emojis:** Todo texto de interfaz y tooltip respeta estrictamente la política libre de emojis y caracteres especiales no estándar.
