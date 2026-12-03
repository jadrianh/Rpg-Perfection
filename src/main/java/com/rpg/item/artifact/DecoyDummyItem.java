package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.registry.ModAttributes;
import com.rpg.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class DecoyDummyItem extends Item implements ArtifactItem {

    public DecoyDummyItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        return switch (rarity) {
            case COMMON -> 120 * 20;
            case RARE -> 90 * 20;
            case SPECIAL -> 60 * 20;
            case UNIQUE -> 30 * 20;
        };
    }

    @Override
    public void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {
        if (!(player instanceof IArtifactHolder holder) || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        ArtifactInventory inventory = holder.rpg$getArtifactInventory();
        if (inventory == null || inventory.isCoolingDown(slotIndex)
            || DecoyDummyManager.isActive(player.getUUID())) {
            return;
        }

        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int durationTicks = getDurationTicks(rarity);
        double reduction = Math.min(0.75, player.getAttributeValue(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
        int cooldownTicks = (int) Math.round(getBaseCooldownTicks(stack) * (1.0 - reduction));
        if (DecoyDummyManager.spawnAt(
            serverLevel,
            player.getX(),
            player.getY(),
            player.getZ(),
            player.getYRot(),
            durationTicks,
            player.getUUID(),
            slotIndex,
            cooldownTicks
        ) == null) {
            return;
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId()).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);
        int durationSeconds = getDurationTicks(rarity) / 20;
        String propertyText = Component.translatable(
            "rpg.property.decoy_dummy",
            DecoyDummyManager.ATTRACTION_RADIUS,
            durationSeconds
        ).getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            getBaseCooldownTicks(stack) / 20,
            level,
            xp,
            xpNeeded
        ));
    }

    static int getDurationTicks(ArtifactRarity rarity) {
        return switch (rarity) {
            case COMMON -> 10 * 20;
            case RARE -> 15 * 20;
            case SPECIAL -> 20 * 20;
            case UNIQUE -> 30 * 20;
        };
    }
}
