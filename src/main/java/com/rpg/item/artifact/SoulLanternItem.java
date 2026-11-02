package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.api.artifact.IDynamicLightHolder;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class SoulLanternItem extends Item implements ArtifactItem {

    public SoulLanternItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return false;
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
            "Iluminación Dinámica",
            0,
            level,
            xp,
            xpNeeded
        ));
    }

    @Override
    public void onEquip(ItemStack stack, Player player, int slotIndex) {
        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSoundEvents.SOUL_LANTERN_EQUIP, SoundSource.PLAYERS, 1.0f, 1.0f);
            updateLight(stack, player);
        }
    }

    @Override
    public void onUnequip(ItemStack stack, Player player, int slotIndex) {
        if (!player.level().isClientSide() && player instanceof IDynamicLightHolder holder) {
            int remainingMax = 0;
            if (player instanceof com.rpg.inventory.artifact.IArtifactHolder artifactHolder) {
                var inv = artifactHolder.rpg$getArtifactInventory();
                if (inv != null) {
                    for (int i = 0; i < inv.getContainerSize(); i++) {
                        if (i == slotIndex) continue;
                        ItemStack other = inv.getItem(i);
                        if (!other.isEmpty() && other.getItem() instanceof SoulLanternItem) {
                            remainingMax = 15;
                        }
                    }
                }
            }
            holder.rpg$setDynamicLightLevel(remainingMax);
        }
    }

    @Override
    public void artifactTick(ItemStack stack, Player player, int slotIndex) {
        if (!player.level().isClientSide()) {
            updateLight(stack, player);
        }
    }

    private void updateLight(ItemStack stack, Player player) {
        if (player instanceof IDynamicLightHolder holder) {
            int lightLevel = 15;
            if (holder.rpg$getDynamicLightLevel() < lightLevel) {
                holder.rpg$setDynamicLightLevel(lightLevel);
            }
        }
    }
}
