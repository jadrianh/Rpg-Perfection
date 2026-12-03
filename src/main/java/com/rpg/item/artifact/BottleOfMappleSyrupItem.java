package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.registry.ModAttributes;
import com.rpg.registry.ModDataComponents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BottleOfMappleSyrupItem extends Item implements ArtifactItem {

    public BottleOfMappleSyrupItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canBeUpgradedInForge() {
        return false;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        return switch (stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON)) {
            case COMMON -> 15 * 60 * 20;
            case RARE -> 12 * 60 * 20;
            case SPECIAL -> 9 * 60 * 20;
            case UNIQUE -> 6 * 60 * 20;
        };
    }

    @Override
    public void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {
        if (!(player instanceof IArtifactHolder holder)) {
            return;
        }

        ArtifactInventory inventory = holder.rpg$getArtifactInventory();
        if (inventory == null || inventory.isCoolingDown(slotIndex)) {
            return;
        }

        List<Holder<MobEffect>> harmfulEffects = new ArrayList<>();
        for (MobEffectInstance activeEffect : player.getActiveEffects()) {
            Holder<MobEffect> effect = activeEffect.getEffect();
            if (effect.value().getCategory() == MobEffectCategory.HARMFUL) {
                harmfulEffects.add(effect);
            }
        }
        if (harmfulEffects.isEmpty()) {
            return;
        }

        int effectLimit = getEffectLimit(stack);
        int removedEffects = 0;
        while (!harmfulEffects.isEmpty() && removedEffects < effectLimit) {
            int index = player.getRandom().nextInt(harmfulEffects.size());
            if (player.removeEffect(harmfulEffects.remove(index))) {
                removedEffects++;
            }
        }
        if (removedEffects == 0) {
            return;
        }

        double reduction = Math.min(0.75, player.getAttributeValue(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
        int cooldownTicks = (int) Math.round(getBaseCooldownTicks(stack) * (1.0 - reduction));
        inventory.setCooldown(slotIndex, cooldownTicks);
        ServerPlayNetworking.send(player, new ArtifactCooldownSyncS2CPayload(slotIndex, cooldownTicks));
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
        String effectCount = rarity == ArtifactRarity.UNIQUE
            ? Component.translatable("rpg.property.all_harmful_effects").getString()
            : Integer.toString(getEffectLimit(stack));
        String propertyText = Component.translatable("rpg.property.bottle_of_mapple_syrup", effectCount).getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            getBaseCooldownTicks(stack) / 20,
            level,
            xp,
            xpNeeded
        ));
    }

    public static int getEffectLimit(ItemStack stack) {
        return switch (stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON)) {
            case COMMON -> 1;
            case RARE -> 2;
            case SPECIAL -> 3;
            case UNIQUE -> Integer.MAX_VALUE;
        };
    }
}
