package com.rpg.item.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.registry.ModDataComponents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Optional;

public class LampOfLifeItem extends Item implements ArtifactItem {

    public LampOfLifeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int base = switch (rarity) {
            case COMMON -> 600; // 30s
            case RARE -> 500;   // 25s
            case SPECIAL -> 400;// 20s
            case UNIQUE -> 300; // 15s
        };
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        if (level >= 2) {
            base -= 60; // Nivel 2: -3s de cooldown
        }
        return Math.max(100, base);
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

        String propertyText = Component.translatable("rpg.property.lamp_of_life").getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            0,
            level,
            xp,
            xpNeeded
        ));
    }

    @Override
    public void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {
        if (player == null || !(player instanceof IArtifactHolder holder)) {
            return;
        }
        ArtifactInventory inv = holder.rpg$getArtifactInventory();
        if (inv == null || inv.isCoolingDown(slotIndex)) {
            return;
        }

        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);

        int regenDuration = switch (rarity) {
            case COMMON -> 100; // 5s
            case RARE -> 120;   // 6s
            case SPECIAL, UNIQUE -> 160; // 8s
        };
        if (level >= 3) {
            regenDuration += 60; // Nivel 3: +3s de regeneración
        }
        int regenAmplifier = (rarity == ArtifactRarity.UNIQUE || rarity == ArtifactRarity.SPECIAL) ? 1 : 0;

        player.heal(4.0F); // 2 corazones instantáneos
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenDuration, regenAmplifier, false, true, true));

        ServerLevel serverLevel = (ServerLevel) player.level();
        AABB aura = player.getBoundingBox().inflate(5.0);
        List<Player> nearbyAllies = serverLevel.getEntitiesOfClass(Player.class, aura, p -> p != player && p.isAlive());
        for (Player ally : nearbyAllies) {
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, true, true));
        }

        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.8F);
        serverLevel.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 10, 0.4, 0.4, 0.4, 0.1);
        serverLevel.sendParticles(ParticleTypes.NAUTILUS, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.8, 0.8, 0.8, 0.2);

        int cooldown = getBaseCooldownTicks(stack);
        inv.setCooldown(slotIndex, cooldown);
        ServerPlayNetworking.send(player, new ArtifactCooldownSyncS2CPayload(slotIndex, cooldown));
    }
}
