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
import com.rpg.registry.ModParticleTypes;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MaskOfHungerItem extends Item implements ArtifactItem {

    public static final class ActiveBuff {
        public int remainingTicks;
        public final int bleedingAmplifier;
        public final int slotIndex;
        public final ItemStack stack;

        public ActiveBuff(int remainingTicks, int bleedingAmplifier, int slotIndex, ItemStack stack) {
            this.remainingTicks = remainingTicks;
            this.bleedingAmplifier = bleedingAmplifier;
            this.slotIndex = slotIndex;
            this.stack = stack;
        }
    }

    private static final Map<UUID, ActiveBuff> ACTIVE_BUFFS = new ConcurrentHashMap<>();

    public MaskOfHungerItem(Properties properties) {
        super(properties);
    }

    public static ActiveBuff getActiveBuff(UUID playerUuid) {
        return ACTIVE_BUFFS.get(playerUuid);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = Math.max(1, stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1));

        return switch (rarity) {
            case COMMON -> switch (level) {
                case 1 -> 30 * 20; // 30s
                case 2 -> 28 * 20; // 28s
                default -> 26 * 20; // 26s
            };
            case RARE -> switch (level) {
                case 1 -> 26 * 20; // 26s
                case 2 -> 24 * 20; // 24s
                default -> 22 * 20; // 22s
            };
            case SPECIAL, UNIQUE -> switch (level) {
                case 1 -> 22 * 20; // 22s
                case 2 -> 20 * 20; // 20s
                default -> 18 * 20; // 18s
            };
        };
    }

    public static int getDurationTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        int level = Math.max(1, stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1));

        return switch (rarity) {
            case COMMON -> switch (level) {
                case 1 -> 5 * 20; // 5s
                case 2 -> 7 * 20; // 7s
                default -> 9 * 20; // 9s
            };
            case RARE -> switch (level) {
                case 1 -> 6 * 20; // 6s
                case 2 -> 8 * 20; // 8s
                default -> 12 * 20; // 12s
            };
            case SPECIAL, UNIQUE -> switch (level) {
                case 1 -> 7 * 20; // 7s
                case 2 -> 12 * 20; // 12s
                default -> 20 * 20; // 20s
            };
        };
    }

    public static int getBleedingAmplifier(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.COMMON);
        return (rarity == ArtifactRarity.SPECIAL || rarity == ArtifactRarity.UNIQUE) ? 1 : 0; // Bleeding II (amp 1) vs Bleeding I (amp 0)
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

        UUID uuid = player.getUUID();
        if (ACTIVE_BUFFS.containsKey(uuid)) {
            return; // Ya tiene el buff activo
        }

        int duration = getDurationTicks(stack);
        int amplifier = getBleedingAmplifier(stack);

        ACTIVE_BUFFS.put(uuid, new ActiveBuff(duration, amplifier, slotIndex, stack.copy()));

        // Efectos audiovisuales de activación
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.PLAYERS, 1.0F, 0.7F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.25, 0.25, 0.25, 0.02);
        }
    }

    @Override
    public void artifactTick(ItemStack stack, Player player, int slotIndex) {
        if (player.level().isClientSide()) {
            return;
        }

        UUID uuid = player.getUUID();
        ActiveBuff buff = ACTIVE_BUFFS.get(uuid);
        if (buff != null) {
            buff.remainingTicks--;

            // Partículas de alma ascendente carmesí mientras esté activo el buff
            if (player.level().getRandom().nextFloat() < 0.25F && player.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ModParticleTypes.CRIMSON_ASCENDING, player.getX(), player.getY() + 0.8, player.getZ(), 1, 0.15, 0.15, 0.15, 0.01);
            }

            if (buff.remainingTicks <= 0) {
                ACTIVE_BUFFS.remove(uuid);

                if (player instanceof ServerPlayer serverPlayer && player instanceof IArtifactHolder holder) {
                    ArtifactInventory inv = holder.rpg$getArtifactInventory();
                    if (inv != null) {
                        double reduction = Math.min(0.75, player.getAttributeValue(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
                        int cooldownTicks = (int) Math.round(getBaseCooldownTicks(buff.stack) * (1.0 - reduction));
                        inv.setCooldown(buff.slotIndex, cooldownTicks);
                        ServerPlayNetworking.send(serverPlayer, new ArtifactCooldownSyncS2CPayload(buff.slotIndex, cooldownTicks));
                    }
                }
            }
        }
    }

    @Override
    public void onUnequip(ItemStack stack, Player player, int slotIndex) {
        ACTIVE_BUFFS.remove(player.getUUID());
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

        int cooldownSeconds = getBaseCooldownTicks(stack) / 20;
        String propertyText = Component.translatable("rpg.property.mask_of_hunger").getString();

        return Optional.of(new ArtifactTooltipData(
            rarity,
            propertyText,
            cooldownSeconds,
            level,
            xp,
            xpNeeded
        ));
    }
}
