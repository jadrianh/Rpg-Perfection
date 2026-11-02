package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class CopperSpyglassItem extends Item implements ArtifactItem {

    public CopperSpyglassItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId()).withColor(ArtifactRarity.COMMON.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, ArtifactRarity.COMMON);
        return Optional.of(new ArtifactTooltipData(
            ArtifactRarity.COMMON,
            "Zoom Telescópico",
            0,
            level,
            xp,
            xpNeeded
        ));
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        return 0; // Sin cooldown
    }

    @Override
    public void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {
        if (player != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    @Override
    public void onKeyReleased(ItemStack stack, ServerPlayer player, int slotIndex) {
        if (player != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPYGLASS_STOP_USING, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }
}
