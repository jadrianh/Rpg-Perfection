package com.rpg.equipment.armorset;

import com.rpg.RpgPerfection;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.trim.ArmorTrim;

import java.util.*;

public class ArmorSetRegistry {

    private static final Map<Identifier, ArmorSet> SETS_BY_ID = new LinkedHashMap<>();
    private static final Map<Item, ArmorSet> SETS_BY_ITEM = new HashMap<>();
    private static final Map<Item, ArmorSet> SETS_BY_RUNE = new HashMap<>();

    // Set 1: Caballero Barril (Mid-Game Tank)
    public static final ArmorSet BARREL_KNIGHT = register(
        ArmorSet.builder(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "barrel_knight"))
            .titleKey("armorset.rpg-perfection.barrel_knight.title")
            .requiredPieces(2)
            .rune(ModItems.BARREL_RUNE)
            .piece(EquipmentSlot.HEAD, ModItems.WOODEN_BUCKET_HELMET)
            .piece(EquipmentSlot.CHEST, ModItems.BARREL_CHESTPLATE)
            .attributeBonus(
                Attributes.ARMOR_TOUGHNESS,
                Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "set_barrel_knight_toughness"),
                2.0,
                AttributeModifier.Operation.ADD_VALUE,
                "armorset.rpg-perfection.barrel_knight.bonus_toughness"
            )
            .attributeBonus(
                Attributes.KNOCKBACK_RESISTANCE,
                Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "set_barrel_knight_knockback"),
                0.20,
                AttributeModifier.Operation.ADD_VALUE,
                "armorset.rpg-perfection.barrel_knight.bonus_knockback"
            )
            .damageModifier((player, source, amount) -> {
                if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION)) {
                    return amount * 0.85F; // Parapeto: -15% de daño de proyectiles y explosiones
                }
                return amount;
            })
            .perkTooltipKey("armorset.rpg-perfection.barrel_knight.perk_bulwark")
            .build()
    );

    // Set 2: Prismarina (Marine Agility)
    public static final ArmorSet PRISMARINE = register(
        ArmorSet.builder(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "prismarine"))
            .titleKey("armorset.rpg-perfection.prismarine.title")
            .requiredPieces(4)
            .piece(EquipmentSlot.HEAD, ModItems.PRISMARINE_HELMET)
            .piece(EquipmentSlot.CHEST, ModItems.PRISMARINE_CHESTPLATE)
            .piece(EquipmentSlot.LEGS, ModItems.PRISMARINE_LEGGINGS)
            .piece(EquipmentSlot.FEET, ModItems.PRISMARINE_BOOTS)
            .damageModifier((player, source, amount) -> {
                if (player.isInWaterOrRain()) {
                    return amount * 0.85F; // -15% daño en agua o lluvia
                }
                return amount;
            })
            .perkTooltipKey("armorset.rpg-perfection.prismarine.perk")
            .build()
    );

    // Set 3: Prismarina Endurecida (Abyssal Guardian)
    public static final ArmorSet HARDENED_PRISMARINE = register(
        ArmorSet.builder(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "hardened_prismarine"))
            .titleKey("armorset.rpg-perfection.hardened_prismarine.title")
            .requiredPieces(4)
            .piece(EquipmentSlot.HEAD, ModItems.HARDENED_PRISMARINE_HELMET)
            .piece(EquipmentSlot.CHEST, ModItems.HARDENED_PRISMARINE_CHESTPLATE)
            .piece(EquipmentSlot.LEGS, ModItems.HARDENED_PRISMARINE_LEGGINGS)
            .piece(EquipmentSlot.FEET, ModItems.HARDENED_PRISMARINE_BOOTS)
            .attributeBonus(
                Attributes.ARMOR_TOUGHNESS,
                Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "set_hardened_prismarine_toughness"),
                2.0,
                AttributeModifier.Operation.ADD_VALUE,
                "armorset.rpg-perfection.hardened_prismarine.bonus_toughness"
            )
            .damageModifier((player, source, amount) -> {
                if (player.isInWaterOrRain()) {
                    return amount * 0.75F; // -25% daño en agua o lluvia
                }
                return amount;
            })
            .perkTooltipKey("armorset.rpg-perfection.hardened_prismarine.perk")
            .build()
    );

    public static synchronized ArmorSet register(ArmorSet set) {
        SETS_BY_ID.put(set.getId(), set);
        if (set.getRune() != null) {
            SETS_BY_RUNE.put(set.getRune(), set);
        }
        for (Item piece : set.getPieces().values()) {
            SETS_BY_ITEM.put(piece, set);
        }
        return set;
    }

    public static Optional<ArmorSet> getSetById(Identifier id) {
        return Optional.ofNullable(SETS_BY_ID.get(id));
    }

    public static Optional<ArmorSet> getSetByItem(Item item) {
        return Optional.ofNullable(SETS_BY_ITEM.get(item));
    }

    public static Optional<ArmorSet> getSetByRune(Item rune) {
        return Optional.ofNullable(SETS_BY_RUNE.get(rune));
    }

    public static boolean isRune(Item item) {
        return SETS_BY_RUNE.containsKey(item);
    }

    public static Collection<ArmorSet> getAllSets() {
        return Collections.unmodifiableCollection(SETS_BY_ID.values());
    }

    /**
     * Evalúa dos ítems en la forja y, si uno es una runa y el otro es una pieza de armadura compatible,
     * retorna la pieza del set correspondiente con herencia 1:1 de atributos, encantamientos y durabilidad.
     */
    public static ItemStack getTransformationResult(ItemStack stackA, ItemStack stackB) {
        if (stackA.isEmpty() || stackB.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ArmorSet set = null;
        ItemStack runeStack = ItemStack.EMPTY;
        ItemStack armorStack = ItemStack.EMPTY;

        if (isRune(stackA.getItem())) {
            set = getSetByRune(stackA.getItem()).orElse(null);
            runeStack = stackA;
            armorStack = stackB;
        } else if (isRune(stackB.getItem())) {
            set = getSetByRune(stackB.getItem()).orElse(null);
            runeStack = stackB;
            armorStack = stackA;
        }

        if (set == null || armorStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        EquipmentSlot slot = detectArmorSlot(armorStack);
        if (slot == null) {
            return ItemStack.EMPTY;
        }

        Item targetPiece = set.getPieceForSlot(slot);
        if (targetPiece == null) {
            return ItemStack.EMPTY;
        }

        // Prohibido transformar una pieza en sí misma
        if (armorStack.is(targetPiece)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(targetPiece);
        copyArmorComponents(armorStack, result);
        return result;
    }

    /**
     * Detecta la ranura de equipamiento de armadura de un ItemStack.
     */
    public static EquipmentSlot detectArmorSlot(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot().isArmor()) {
            if (!stack.has(DataComponents.GLIDER)) {
                return equippable.slot();
            }
        }

        if (stack.is(ItemTags.HEAD_ARMOR)) return EquipmentSlot.HEAD;
        if (stack.is(ItemTags.CHEST_ARMOR)) return EquipmentSlot.CHEST;
        if (stack.is(ItemTags.LEG_ARMOR)) return EquipmentSlot.LEGS;
        if (stack.is(ItemTags.FOOT_ARMOR)) return EquipmentSlot.FEET;

        return null;
    }

    /**
     * Copia 1:1 todos los datos, estadísticas y componentes de la armadura base a la nueva pieza del set.
     */
    public static void copyArmorComponents(ItemStack source, ItemStack target) {
        DataComponentMap baseComponents = source.getComponents();

        // 1. Durabilidad máxima y daño actual
        Integer maxDamage = baseComponents.get(DataComponents.MAX_DAMAGE);
        if (maxDamage != null) {
            target.set(DataComponents.MAX_DAMAGE, maxDamage);
        }
        Integer damage = baseComponents.get(DataComponents.DAMAGE);
        if (damage != null) {
            target.set(DataComponents.DAMAGE, damage);
        }

        // 2. Modificadores de Atributos (puntos de armadura, dureza, resistencia al empuje de la base)
        ItemAttributeModifiers modifiers = baseComponents.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers != null) {
            target.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
        }

        // 3. Encantamientos
        ItemEnchantments enchantments = baseComponents.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null) {
            target.set(DataComponents.ENCHANTMENTS, enchantments);
        }

        // 4. Material de reparación del yunque
        Repairable repairable = baseComponents.get(DataComponents.REPAIRABLE);
        if (repairable != null) {
            target.set(DataComponents.REPAIRABLE, repairable);
        }

        // 5. Resistencia a daño (Inmunidad al fuego / lava de Netherite)
        DamageResistant damageResistant = baseComponents.get(DataComponents.DAMAGE_RESISTANT);
        if (damageResistant != null) {
            target.set(DataComponents.DAMAGE_RESISTANT, damageResistant);
        }

        // 6. Indestructibilidad
        if (baseComponents.has(DataComponents.UNBREAKABLE)) {
            target.set(DataComponents.UNBREAKABLE, baseComponents.get(DataComponents.UNBREAKABLE));
        }

        // 7. Nombre personalizado en yunque
        Component customName = baseComponents.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            target.set(DataComponents.CUSTOM_NAME, customName);
        }

        // 8. Coste de reparación acumulado
        Integer repairCost = baseComponents.get(DataComponents.REPAIR_COST);
        if (repairCost != null) {
            target.set(DataComponents.REPAIR_COST, repairCost);
        }

        // 9. Ribetes / Armor Trim
        ArmorTrim trim = baseComponents.get(DataComponents.TRIM);
        if (trim != null) {
            target.set(DataComponents.TRIM, trim);
        }

        // 10. Capacidad de encantamiento
        Enchantable enchantable = baseComponents.get(DataComponents.ENCHANTABLE);
        if (enchantable != null) {
            target.set(DataComponents.ENCHANTABLE, enchantable);
        }

        // 11. Color teñido (si procede de armadura teñida)
        DyedItemColor dyedColor = baseComponents.get(DataComponents.DYED_COLOR);
        if (dyedColor != null) {
            target.set(DataComponents.DYED_COLOR, dyedColor);
        }

        // 12. Brillo de encantamiento personalizado
        if (baseComponents.has(DataComponents.ENCHANTMENT_GLINT_OVERRIDE)) {
            target.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, baseComponents.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
        }

        // 13. Lore personalizado
        if (baseComponents.has(DataComponents.LORE)) {
            target.set(DataComponents.LORE, baseComponents.get(DataComponents.LORE));
        }

        // 14. Datos NBT / Custom Data
        CustomData customData = baseComponents.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            target.set(DataComponents.CUSTOM_DATA, customData);
        }

        // 15. Identificador de procedencia (para trazabilidad y tooltip sutil)
        Identifier originalBaseId = source.get(ModDataComponents.BASE_ARMOR_ID);
        if (originalBaseId != null) {
            target.set(ModDataComponents.BASE_ARMOR_ID, originalBaseId);
        } else {
            Identifier baseId = BuiltInRegistries.ITEM.getKey(source.getItem());
            target.set(ModDataComponents.BASE_ARMOR_ID, baseId);
        }
    }

    public static void init() {
        RpgPerfection.LOGGER.info("ArmorSetRegistry inicializado con {} sets registrados.", SETS_BY_ID.size());
    }
}
