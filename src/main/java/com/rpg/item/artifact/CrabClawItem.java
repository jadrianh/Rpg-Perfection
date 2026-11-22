package com.rpg.item.artifact;

import com.rpg.RpgPerfection;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.BiConsumer;

public class CrabClawItem extends Item implements ArtifactItem {

    private static final Identifier BLOCK_RANGE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab_claw_block_range");
    private static final Identifier ENTITY_RANGE_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab_claw_entity_range");

    public CrabClawItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return false;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        return 0;
    }

    public static double getReachBonus(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = Math.max(1, stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1));

        double base = switch (rarity) {
            case COMMON -> 1.0;
            case RARE -> 1.5;
            case SPECIAL -> 2.0;
            case UNIQUE -> 3.0;
        };

        if (level >= 2) {
            base += (level - 1) * 0.5;
        }
        return base;
    }

    @Override
    public void addAttributeModifiers(ItemStack stack, BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        double reach = getReachBonus(stack);
        consumer.accept(
            Attributes.BLOCK_INTERACTION_RANGE,
            new AttributeModifier(BLOCK_RANGE_ID, reach, AttributeModifier.Operation.ADD_VALUE)
        );
        consumer.accept(
            Attributes.ENTITY_INTERACTION_RANGE,
            new AttributeModifier(ENTITY_RANGE_ID, reach, AttributeModifier.Operation.ADD_VALUE)
        );
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        return Component.translatable(this.getDescriptionId()).withStyle(rarity.getFormatting());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);

        String propertyText = Component.translatable("rpg.property.crab_claw").getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            0,
            level,
            xp,
            xpNeeded
        ));
    }
}
