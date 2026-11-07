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
import com.rpg.registry.ModSoundEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BootsOfSwiftnessItem extends Item implements ArtifactItem {

    private static final Map<UUID, Integer> ACTIVE_BUFF_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> ACTIVE_BUFF_SLOT = new ConcurrentHashMap<>();

    public BootsOfSwiftnessItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasActiveAbility(ItemStack stack) {
        return true;
    }

    @Override
    public int getBaseCooldownTicks(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int base = switch (rarity) {
            case COMMON -> 120; // 6.0s
            case RARE -> 100;   // 5.0s
            case SPECIAL, UNIQUE -> 80; // 4.0s
        };
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        if (level >= 2) {
            base -= 20; // Nivel 2: reducción de cooldown en 1.0s (20 ticks)
        }
        return Math.max(20, base);
    }

    @Override
    public void onEquip(ItemStack stack, Player player, int slotIndex) {
        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSoundEvents.BOOTS_OF_SWIFTNESS_EQUIP, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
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

        // Si ya hay un buff activo de las botas, no reiniciar
        if (ACTIVE_BUFF_TICKS.getOrDefault(player.getUUID(), 0) > 0) {
            return;
        }

        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int durationTicks = switch (rarity) {
            case COMMON -> 120;  // 6.0s
            case RARE -> 160;    // 8.0s
            case SPECIAL, UNIQUE -> 200; // 10.0s
        };
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        if (level >= 3) {
            durationTicks += 100; // Nivel 3: +5.0s (100 ticks) de aceleración
        }
        int amplifier = switch (rarity) {
            case COMMON -> 1;    // Velocidad II
            case RARE -> 2;      // Velocidad III
            case SPECIAL, UNIQUE -> 3;   // Velocidad IV
        };

        // Desgaste activo: menor desgaste en rarezas superiores
        boolean takeWear = switch (rarity) {
            case SPECIAL -> player.getRandom().nextFloat() < 0.60f;
            case RARE -> player.getRandom().nextFloat() < 0.80f;
            default -> true;
        };
        if (takeWear) {
            stack.hurtAndBreak(1, player, EquipmentSlot.FEET);
            if (stack.isEmpty()) {
                inv.setItem(slotIndex, ItemStack.EMPTY);
            }
        }

        // Sonido de activación
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSoundEvents.BOOTS_OF_SWIFTNESS_USE, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Aplicación del buff
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, durationTicks, amplifier, false, false, true));

        // Registro del tiempo para recarga diferida
        ACTIVE_BUFF_TICKS.put(player.getUUID(), durationTicks);
        ACTIVE_BUFF_SLOT.put(player.getUUID(), slotIndex);
    }

    @Override
    public void artifactTick(ItemStack stack, Player player, int slotIndex) {
        if (player.level().isClientSide()) {
            return;
        }

        UUID uuid = player.getUUID();
        Integer remainingTicks = ACTIVE_BUFF_TICKS.get(uuid);
        if (remainingTicks != null && remainingTicks > 0) {
            remainingTicks--;

            if (remainingTicks <= 0) {
                ACTIVE_BUFF_TICKS.remove(uuid);
                int targetSlot = ACTIVE_BUFF_SLOT.getOrDefault(uuid, slotIndex);
                ACTIVE_BUFF_SLOT.remove(uuid);

                // Cálculo del cooldown efectivo
                if (player instanceof ServerPlayer serverPlayer && player instanceof IArtifactHolder holder) {
                    ArtifactInventory inv = holder.rpg$getArtifactInventory();
                    double reduction = Math.min(0.75, player.getAttributeValue(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
                    int cooldownTicks = (int) Math.round(getBaseCooldownTicks(stack) * (1.0 - reduction));
                    inv.setCooldown(targetSlot, cooldownTicks);
                    ServerPlayNetworking.send(serverPlayer, new ArtifactCooldownSyncS2CPayload(targetSlot, cooldownTicks));
                }
            } else {
                ACTIVE_BUFF_TICKS.put(uuid, remainingTicks);
            }
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        return Component.translatable(this.getDescriptionId()).withColor(rarity.getColor());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ArtifactRarity rarity = stack.getOrDefault(ModDataComponents.RARITY, ArtifactRarity.RARE);
        int level = stack.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        int xp = stack.getOrDefault(ModDataComponents.ARTIFACT_XP, 0);
        int xpNeeded = ArtifactProgressionManager.getXpRequiredForNextLevel(level, rarity);

        int durationSec = switch (rarity) {
            case COMMON -> 6;
            case RARE -> 8;
            case SPECIAL, UNIQUE -> 10;
        };
        if (level >= 3) {
            durationSec += 5;
        }

        String speedName = switch (rarity) {
            case COMMON -> "Velocidad II";
            case RARE -> "Velocidad III";
            case SPECIAL, UNIQUE -> "Velocidad IV";
        };
        String propText = speedName + " " + durationSec + "s";

        int cdSec = switch (rarity) {
            case COMMON -> 6;
            case RARE -> 5;
            case SPECIAL, UNIQUE -> 4;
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
