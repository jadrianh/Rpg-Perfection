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
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Optional;

public class GoblinNoseItem extends Item implements ArtifactItem {

    private static final java.util.Map<net.minecraft.world.entity.decoration.ArmorStand, Integer> glowingMarkers = new java.util.HashMap<>();
    private static volatile boolean tickRegistered = false;

    public GoblinNoseItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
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

        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);

        int radius = switch (rarity) {
            case COMMON -> 16;
            case RARE -> 32;
            case SPECIAL, UNIQUE -> 64;
        };
        if (level >= 2) {
            radius += 8;
        }

        ServerLevel serverLevel = (ServerLevel) player.level();
        AABB area = player.getBoundingBox().inflate(radius);
        int durationTicks = (rarity == ArtifactRarity.COMMON ? 10 : rarity == ArtifactRarity.RARE ? 20 : 40) * 20;
        if (level >= 2) {
            durationTicks += 200;
        }
        if (level >= 3) {
            durationTicks += 200;
        }

        if (!tickRegistered) {
            tickRegistered = true;
            net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
                java.util.Iterator<java.util.Map.Entry<net.minecraft.world.entity.decoration.ArmorStand, Integer>> it = glowingMarkers.entrySet().iterator();
                while (it.hasNext()) {
                    java.util.Map.Entry<net.minecraft.world.entity.decoration.ArmorStand, Integer> e = it.next();
                    int t = e.getValue() - 1;
                    if (t <= 0) {
                        net.minecraft.world.entity.decoration.ArmorStand as = e.getKey();
                        if (as.isAlive()) as.discard();
                        it.remove();
                    } else {
                        e.setValue(t);
                    }
                }
            });
        }

        for (BlockPos pos : BlockPos.betweenClosed(
            (int) Math.floor(area.minX), (int) Math.floor(area.minY), (int) Math.floor(area.minZ),
            (int) Math.floor(area.maxX), (int) Math.floor(area.maxY), (int) Math.floor(area.maxZ))) {
            BlockEntity be = serverLevel.getBlockEntity(pos);
            if (be instanceof ChestBlockEntity) {
                net.minecraft.world.entity.decoration.ArmorStand stand = new net.minecraft.world.entity.decoration.ArmorStand(serverLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                stand.setInvisible(true);
                stand.setNoGravity(true);

                stand.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, durationTicks, 0, false, false, false));
                serverLevel.addFreshEntity(stand);
                glowingMarkers.put(stand, durationTicks);
            }
        }

        int cooldown = getBaseCooldownTicks(stack);
        inv.setCooldown(slotIndex, cooldown);
        ServerPlayNetworking.send(player, new ArtifactCooldownSyncS2CPayload(slotIndex, cooldown));
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int base = switch (rarity) {
            case COMMON -> 200;
            case RARE -> 160;
            case SPECIAL, UNIQUE -> 120;
        };
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        if (level >= 2) {
            base -= 20;
        }
        return Math.max(20, base);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.getDescriptionId()).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);

        int radius = switch (rarity) {
            case COMMON -> 16;
            case RARE -> 32;
            case SPECIAL, UNIQUE -> 64;
        };
        int durationSec = switch (rarity) {
            case COMMON -> 10;
            case RARE -> 20;
            case SPECIAL, UNIQUE -> 40;
        };
        if (level >= 2) {
            radius += 8;
        }
        if (level >= 3) {
            durationSec += 10;
        }

        String propText = "Revela cofres";

        int cdSec = switch (rarity) {
            case COMMON -> 10;
            case RARE -> 8;
            case SPECIAL, UNIQUE -> 6;
        };
        if (level >= 2) {
            cdSec -= 1;
        }

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propText,
            cdSec,
            level,
            xp,
            xpNeeded
        ));
    }
}