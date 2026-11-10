package com.rpg.equipment.artifact.rage;

import com.rpg.RpgPerfection;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.artifact.RageGloveItem;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.network.payload.RageSyncS2CPayload;
import com.rpg.registry.ModAttributes;
import com.rpg.registry.ModDataComponents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor del sistema de Furia (Warrior Rage) activado mediante el Guante de Furia.
 * Controla la acumulación de bajas, transiciones de fases, modificadores de daño,
 * efectos al jugador y enfriamiento (cooldown) tras finalizar la racha.
 */
public final class RageCombatManager {

    public static final int BASE_RAGE_DURATION = 160; // 8 segundos (160 ticks)
    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rage_glove_attack_bonus");

    public static final class PlayerRageState {
        public int killCount = 0;
        public int remainingTicks = 0;
        public int phase = 0;
        public int artifactLevel = 1;
        public int slotIndex = -1;
    }

    private static final Map<UUID, PlayerRageState> ACTIVE_RAGES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_COOLDOWNS = new ConcurrentHashMap<>();

    private RageCombatManager() {}

    public static int getPhase1Threshold(int level) {
        return switch (level) {
            case 3 -> 3;
            case 2 -> 4;
            default -> 5; // Nivel 1
        };
    }

    public static int getPhase2Threshold(int level) {
        return switch (level) {
            case 3 -> 6;
            case 2 -> 7;
            default -> 8; // Nivel 1
        };
    }

    public static int getPhase3Threshold(int level) {
        return switch (level) {
            case 3 -> 12;
            case 2 -> 14;
            default -> 16; // Nivel 1
        };
    }

    public static double getDamageBonusForPhase(int phase) {
        return switch (phase) {
            case 1 -> 0.15; // +15%
            case 2 -> 0.30; // +30%
            case 3 -> 0.50; // +50%
            default -> 0.0;
        };
    }

    public static ItemStack findEquippedRageGlove(Player player) {
        if (!(player instanceof IArtifactHolder holder)) {
            return ItemStack.EMPTY;
        }
        ArtifactInventory inv = holder.rpg$getArtifactInventory();
        if (inv == null) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof RageGloveItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static int findEquippedRageGloveSlot(Player player) {
        if (!(player instanceof IArtifactHolder holder)) {
            return -1;
        }
        ArtifactInventory inv = holder.rpg$getArtifactInventory();
        if (inv == null) {
            return -1;
        }
        for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof RageGloveItem) {
                return i;
            }
        }
        return -1;
    }

    public static boolean isCoolingDown(Player player, int slotIndex) {
        UUID uuid = player.getUUID();
        Long expiry = PLAYER_COOLDOWNS.get(uuid);
        if (expiry != null) {
            if (System.currentTimeMillis() < expiry) {
                return true;
            } else {
                PLAYER_COOLDOWNS.remove(uuid);
            }
        }
        if (player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null && slotIndex >= 0 && slotIndex < inv.getContainerSize()) {
                return inv.isCoolingDown(slotIndex);
            }
        }
        return false;
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (entity == player) {
            return;
        }

        // Únicamente hostiles / enemigos suman a la racha de combate
        if (!(entity instanceof Enemy) && entity.getType().getCategory() != net.minecraft.world.entity.MobCategory.MONSTER) {
            return;
        }

        int slotIndex = findEquippedRageGloveSlot(player);
        if (slotIndex < 0) {
            return;
        }

        if (isCoolingDown(player, slotIndex)) {
            return;
        }

        ItemStack glove = findEquippedRageGlove(player);
        if (glove.isEmpty()) {
            return;
        }

        int level = glove.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1);
        addKill(player, level, slotIndex);
    }

    public static void addKill(ServerPlayer player, int artifactLevel, int slotIndex) {
        UUID uuid = player.getUUID();
        PlayerRageState state = ACTIVE_RAGES.computeIfAbsent(uuid, id -> new PlayerRageState());

        state.slotIndex = slotIndex;
        state.artifactLevel = artifactLevel;
        state.killCount++;
        state.remainingTicks = BASE_RAGE_DURATION;

        int oldPhase = state.phase;
        int newPhase;
        if (state.killCount >= getPhase3Threshold(artifactLevel)) {
            newPhase = 3;
        } else if (state.killCount >= getPhase2Threshold(artifactLevel)) {
            newPhase = 2;
        } else if (state.killCount >= getPhase1Threshold(artifactLevel)) {
            newPhase = 1;
        } else {
            newPhase = 0;
        }
        state.phase = newPhase;

        // Sonido de elevación de furia al cambiar de fase
        if (newPhase > oldPhase) {
            ServerLevel sLevel = (ServerLevel) player.level();
            float pitch = switch (newPhase) {
                case 2 -> 1.0f;
                case 3 -> 0.8f;
                default -> 1.2f;
            };
            sLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                (newPhase == 3) ? SoundEvents.FIRECHARGE_USE : SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS, 0.9f, pitch);
        }

        applyPhaseModifiers(player, newPhase);
        applyPhaseBuffs(player, newPhase);

        // Notificar al cliente
        ServerPlayNetworking.send(player, new RageSyncS2CPayload(
            state.killCount,
            state.remainingTicks,
            BASE_RAGE_DURATION,
            state.phase,
            true
        ));
    }

    public static void onArtifactTick(Player player, ItemStack stack, int slotIndex) {
        if (player.level().isClientSide()) {
            return;
        }

        UUID uuid = player.getUUID();

        // Si el jugador está en enfriamiento (cooldown), asegurar sincronización al slot actual
        Long expiry = PLAYER_COOLDOWNS.get(uuid);
        if (expiry != null) {
            long remainingMs = expiry - System.currentTimeMillis();
            if (remainingMs > 0) {
                int remainingTicks = (int) (remainingMs / 50L);
                if (player instanceof IArtifactHolder holder) {
                    ArtifactInventory inv = holder.rpg$getArtifactInventory();
                    if (inv != null && inv.getCooldown(slotIndex) <= 0) {
                        inv.setCooldown(slotIndex, remainingTicks);
                        if (player instanceof ServerPlayer sp) {
                            ServerPlayNetworking.send(sp, new ArtifactCooldownSyncS2CPayload(slotIndex, remainingTicks));
                        }
                    }
                }
            } else {
                PLAYER_COOLDOWNS.remove(uuid);
            }
        }

        PlayerRageState state = ACTIVE_RAGES.get(uuid);
        if (state == null) {
            return;
        }

        if (state.remainingTicks > 0) {
            state.remainingTicks--;

            // Si hay furia activa, refrescar buffs y emitir partículas periódicas
            if (state.phase > 0) {
                if (state.remainingTicks % 20 == 0) {
                    applyPhaseBuffs(player, state.phase);
                }
                if (state.remainingTicks % 6 == 0 && player.level() instanceof ServerLevel serverLevel) {
                    spawnRageParticles(serverLevel, player, state.phase);
                }
            }

            // Sincronización periódica al cliente para un medidor suave
            if (state.remainingTicks % 10 == 0 && player instanceof ServerPlayer serverPlayer) {
                ServerPlayNetworking.send(serverPlayer, new RageSyncS2CPayload(
                    state.killCount,
                    state.remainingTicks,
                    BASE_RAGE_DURATION,
                    state.phase,
                    true
                ));
            }

            // Cuando expira el tiempo de furia (se apaga el efecto), activar el cooldown de 2 minutos
            if (state.remainingTicks <= 0) {
                endRageWithCooldown(player, slotIndex, stack);
            }
        }
    }

    public static void onUnequip(Player player, int slotIndex) {
        UUID uuid = player.getUUID();
        PlayerRageState state = ACTIVE_RAGES.get(uuid);
        if (state != null && state.killCount > 0) {
            endRageWithCooldown(player, slotIndex, null);
        } else {
            resetRage(player);
        }
    }

    /**
     * Finaliza la racha de furia y activa el enfriamiento (cooldown) de 2 minutos
     * en el inventario del artefacto para evitar su reactivación inmediata.
     */
    public static void endRageWithCooldown(Player player, int slotIndex, ItemStack stack) {
        resetRage(player);

        int targetSlot = slotIndex >= 0 ? slotIndex : findEquippedRageGloveSlot(player);
        ItemStack glove = (stack != null && !stack.isEmpty()) ? stack : findEquippedRageGlove(player);

        double reduction = 0.0;
        if (player.getAttributes().hasAttribute(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION)) {
            reduction = Math.min(0.75, player.getAttributeValue(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
        }

        int baseCooldown = (glove.getItem() instanceof RageGloveItem rageItem)
            ? rageItem.getBaseCooldownTicks(glove)
            : RageGloveItem.COOLDOWN_TICKS;
        int cooldownTicks = Math.max(20, (int) Math.round(baseCooldown * (1.0 - reduction)));

        UUID uuid = player.getUUID();
        PLAYER_COOLDOWNS.put(uuid, System.currentTimeMillis() + (cooldownTicks * 50L));

        if (targetSlot >= 0 && player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                inv.setCooldown(targetSlot, cooldownTicks);
                if (player instanceof ServerPlayer serverPlayer) {
                    ServerPlayNetworking.send(serverPlayer, new ArtifactCooldownSyncS2CPayload(targetSlot, cooldownTicks));
                }
            }
        }
    }

    public static void resetRage(Player player) {
        UUID uuid = player.getUUID();
        PlayerRageState removed = ACTIVE_RAGES.remove(uuid);

        // Remover modificador de ataque
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr != null && attr.hasModifier(MODIFIER_ID)) {
            attr.removeModifier(MODIFIER_ID);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            ServerPlayNetworking.send(serverPlayer, new RageSyncS2CPayload(
                0,
                0,
                BASE_RAGE_DURATION,
                0,
                false
            ));
            if (removed != null && removed.phase > 0) {
                ((ServerLevel) serverPlayer.level()).playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.2f);
            }
        }
    }

    private static void applyPhaseModifiers(Player player, int phase) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) return;

        if (attr.hasModifier(MODIFIER_ID)) {
            attr.removeModifier(MODIFIER_ID);
        }

        double bonus = getDamageBonusForPhase(phase);
        if (bonus > 0.0) {
            attr.addTransientModifier(new AttributeModifier(
                MODIFIER_ID,
                bonus,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }
    }

    private static void applyPhaseBuffs(Player player, int phase) {
        int duration = 30; // 1.5s para refresco continuo y limpio
        switch (phase) {
            case 1 -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 0, true, false, false));
            }
            case 2 -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 0, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 0, true, false, false));
            }
            case 3 -> {
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, duration, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 1, true, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, 0, true, false, false));
            }
        }
    }

    private static void spawnRageParticles(ServerLevel level, Player player, int phase) {
        double px = player.getX();
        double py = player.getY() + (player.getBbHeight() * 0.5);
        double pz = player.getZ();

        switch (phase) {
            case 1 -> level.sendParticles(ParticleTypes.FLAME, px, py, pz, 2, 0.25, 0.35, 0.25, 0.02);
            case 2 -> level.sendParticles(ParticleTypes.FLAME, px, py, pz, 5, 0.30, 0.45, 0.30, 0.03);
            case 3 -> {
                level.sendParticles(ParticleTypes.FLAME, px, py, pz, 8, 0.35, 0.55, 0.35, 0.04);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 4, 0.25, 0.45, 0.25, 0.03);
            }
        }
    }
}
