package com.rpg.equipment.armorset;

import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

public class ArmorSetManager {

    private static ToIntFunction<ArmorSet> clientPieceCounter = set -> 0;

    public static void setClientPieceCounter(ToIntFunction<ArmorSet> counter) {
        clientPieceCounter = counter;
    }

    public static int getClientEquippedPieceCount(ArmorSet set) {
        return clientPieceCounter != null ? clientPieceCounter.applyAsInt(set) : 0;
    }

    /**
     * Evalúa los sets equipados del jugador y actualiza los modificadores transitorios de atributos.
     */
    public static void tickPlayer(Player player) {
        if (player.tickCount % 8 != 0) {
            return;
        }

        for (ArmorSet set : ArmorSetRegistry.getAllSets()) {
            boolean active = isSetFullyEquipped(player, set);

            for (ArmorSetAttributeBonus bonus : set.getAttributeBonuses()) {
                AttributeInstance attr = player.getAttribute(bonus.attribute());
                if (attr == null) continue;

                boolean hasModifier = attr.hasModifier(bonus.modifierId());
                if (active && !hasModifier) {
                    attr.addTransientModifier(new AttributeModifier(
                        bonus.modifierId(),
                        bonus.amount(),
                        bonus.operation()
                    ));
                } else if (!active && hasModifier) {
                    attr.removeModifier(bonus.modifierId());
                }
            }
        }

        // Fisher Hat: +2.5 Suerte al llevar el sombrero puesto
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        AttributeInstance luck = player.getAttribute(Attributes.LUCK);
        if (luck != null) {
            Identifier hatLuckId = Identifier.fromNamespaceAndPath(com.rpg.RpgPerfection.MOD_ID, "fisher_hat_luck");
            boolean wearingHat = !head.isEmpty() && head.is(com.rpg.registry.ModItems.FISHER_HAT);
            boolean hasMod = luck.hasModifier(hatLuckId);
            if (wearingHat && !hasMod) {
                luck.addTransientModifier(new AttributeModifier(hatLuckId, 2.5, AttributeModifier.Operation.ADD_VALUE));
            } else if (!wearingHat && hasMod) {
                luck.removeModifier(hatLuckId);
            }
        }

        // Sets de Prismarina en el agua
        if (isSetFullyEquipped(player, ArmorSetRegistry.HARDENED_PRISMARINE)) {
            if (player.isInWaterOrRain()) {
                player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 40, 0, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, false, false, true));
            }
        } else if (isSetFullyEquipped(player, ArmorSetRegistry.PRISMARINE)) {
            if (player.isInWaterOrRain()) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 40, 0, false, false, true));
            }
        }
    }

    /**
     * Aplica mitigaciones o multiplicadores de daño según los sets activos.
     */
    public static float modifyIncomingDamage(Player player, DamageSource source, float amount) {
        float currentDamage = amount;

        for (ArmorSet set : ArmorSetRegistry.getAllSets()) {
            if (isSetFullyEquipped(player, set)) {
                for (ArmorSetDamageModifier modifier : set.getDamageModifiers()) {
                    currentDamage = modifier.modifyIncomingDamage(player, source, currentDamage);
                }
            }
        }

        return currentDamage;
    }

    /**
     * Cuenta cuántas piezas de este set tiene activamente equipadas el jugador en sus ranuras de armadura.
     * Tener piezas en el inventario o la mano NO cuenta; deben estar colocadas en la armadura.
     */
    public static int countEquippedPieces(Player player, ArmorSet set) {
        if (player == null) return 0;
        int equipped = 0;
        for (EquipmentSlot slot : set.getRequiredSlots()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && set.isSetPiece(stack.getItem())) {
                equipped++;
            }
        }
        return equipped;
    }

    /**
     * Verifica si el jugador tiene equipadas todas las piezas requeridas del set.
     */
    public static boolean isSetFullyEquipped(Player player, ArmorSet set) {
        return countEquippedPieces(player, set) >= set.getRequiredPieces();
    }

    /**
     * Añade la información visual del set a los tooltips:
     * - Título reactivo: e.g. "Caballero Barril (X/2)" donde X refleja las piezas activamente equipadas en el cuerpo.
     * - Sin títulos redundantes de "Bonus de conjunto".
     * - Las bonificaciones se muestran directamente debajo (Aqua/Azul si el set está activo, Gris si está incompleto).
     * - Procedencia de la armadura base (si fue forjada).
     */
    public static void appendSetTooltip(
        ItemStack stack,
        Item.TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltip,
        TooltipFlag flag
    ) {
        Optional<ArmorSet> optionalSet = ArmorSetRegistry.getSetByItem(stack.getItem());
        if (optionalSet.isEmpty()) return;

        ArmorSet set = optionalSet.get();
        int equipped = getClientEquippedPieceCount(set);
        int required = set.getRequiredPieces();
        boolean isActive = equipped >= required;

        // 1. Título reactivo del Set: Nombre del set y cantidad dinámica (X/Total)
        tooltip.accept(Component.empty());
        tooltip.accept(
            Component.translatable(set.getTitleKey(), equipped, required)
                .withStyle(ChatFormatting.GOLD)
        );

        // 2. Bonificaciones directas (sin subtítulo de "Bonus Set (x pieces)")
        // Si el set está activo (todas las piezas equipadas): DARK_AQUA.
        // Si está incompleto: GRAY para indicar que aún no está activo.
        ChatFormatting bonusStyle = isActive ? ChatFormatting.DARK_AQUA : ChatFormatting.GRAY;

        for (ArmorSetAttributeBonus bonus : set.getAttributeBonuses()) {
            tooltip.accept(bonus.getTooltipLine().copy().withStyle(bonusStyle));
        }

        for (String perkKey : set.getPerkTooltipKeys()) {
            tooltip.accept(Component.translatable(perkKey).withStyle(bonusStyle));
        }

        // 3. Procedencia de la armadura base (si fue forjada a partir de una pieza base)
        Identifier baseId = stack.get(ModDataComponents.BASE_ARMOR_ID);
        if (baseId != null) {
            BuiltInRegistries.ITEM.get(baseId).ifPresent(holder -> {
                Item baseItem = holder.value();
                if (baseItem != Items.AIR) {
                    Component baseName = baseItem.getName(baseItem.getDefaultInstance());
                    tooltip.accept(
                        Component.translatable("tooltip.rpg-perfection.forged_from", baseName)
                            .withStyle(ChatFormatting.DARK_GRAY)
                    );
                }
            });
        }
    }
}
