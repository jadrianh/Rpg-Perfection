package com.rpg.item.artifact;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public final class DecoyDummyManager {

    public static final int ATTRACTION_RADIUS = 32;

    private static final Map<ServerLevel, Map<UUID, ActiveDecoy>> ACTIVE_DECOYS = new WeakHashMap<>();
    private static final Map<UUID, Map<Integer, Integer>> PENDING_COOLDOWNS = new HashMap<>();

    private DecoyDummyManager() {}

    public static void init() {
        ServerTickEvents.END_LEVEL_TICK.register(DecoyDummyManager::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> applyPendingCooldowns(handler.getPlayer()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ACTIVE_DECOYS.clear();
            PENDING_COOLDOWNS.clear();
        });
    }

    public static boolean isActive(UUID ownerId) {
        for (Map<UUID, ActiveDecoy> decoys : ACTIVE_DECOYS.values()) {
            for (ActiveDecoy decoy : decoys.values()) {
                if (decoy.ownerId.equals(ownerId) && decoy.stand.isAlive()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static ArmorStand spawnAt(
        ServerLevel level,
        double x,
        double y,
        double z,
        float yaw,
        int durationTicks,
        UUID ownerId,
        int slotIndex,
        int cooldownTicks
    ) {
        if (durationTicks <= 0 || isActive(ownerId)) {
            return null;
        }

        long expiry = level.getGameTime() + durationTicks;
        ArmorStand stand = new InvulnerableArmorStand(level, x, y, z);
        stand.setPos(x, y, z);
        stand.setYRot(yaw);
        stand.setNoGravity(true);
        stand.setShowArms(true);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        stand.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        stand.startUsingItem(InteractionHand.OFF_HAND);
        stand.addEffect(new MobEffectInstance(MobEffects.GLOWING, durationTicks, 0, false, false, false));

        if (!level.addFreshEntity(stand)) {
            return null;
        }
        playSummonEffects(level, stand);
        activeDecoys(level).put(stand.getUUID(), new ActiveDecoy(stand, expiry, ownerId, slotIndex, cooldownTicks));
        return stand;
    }

    public static void tick(ServerLevel level) {
        Map<UUID, ActiveDecoy> decoys = ACTIVE_DECOYS.get(level);
        if (decoys == null || decoys.isEmpty()) {
            return;
        }

        Iterator<Map.Entry<UUID, ActiveDecoy>> iterator = decoys.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ActiveDecoy> entry = iterator.next();
            ActiveDecoy decoy = entry.getValue();
            ArmorStand stand = decoy.stand;
            if (!stand.isAlive()) {
                clearTargets(stand, decoy.attractedMobs);
                applyCooldown(level, decoy);
                iterator.remove();
                continue;
            }

            if (level.getGameTime() >= decoy.expiresAt) {
                clearTargets(stand, decoy.attractedMobs);
                playBreakEffects(level, stand);
                stand.discard();
                applyCooldown(level, decoy);
                iterator.remove();
                continue;
            }

            tickAmbientEffects(level, decoy);
            AABB area = stand.getBoundingBox().inflate(ATTRACTION_RADIUS);
            for (Mob mob : level.getEntitiesOfClass(
                Mob.class,
                area,
                candidate -> candidate.isAlive() && candidate.distanceToSqr(stand) <= (double) ATTRACTION_RADIUS * ATTRACTION_RADIUS
            )) {
                if (mob.getTarget() != stand) {
                    mob.setTarget(stand);
                }
                decoy.attractedMobs.add(mob);
            }
        }
    }

    private static void clearTargets(ArmorStand stand, Set<Mob> mobs) {
        for (Mob mob : mobs) {
            if (mob.isAlive() && mob.getTarget() == stand) {
                mob.setTarget(null);
            }
        }
    }

    private static void applyCooldown(ServerLevel level, ActiveDecoy decoy) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(decoy.ownerId);
        if (player == null) {
            PENDING_COOLDOWNS.computeIfAbsent(decoy.ownerId, ignored -> new HashMap<>())
                .merge(decoy.slotIndex, decoy.cooldownTicks, Math::max);
            return;
        }

        applyCooldown(player, decoy.slotIndex, decoy.cooldownTicks);
    }

    private static void applyPendingCooldowns(ServerPlayer player) {
        Map<Integer, Integer> cooldowns = PENDING_COOLDOWNS.remove(player.getUUID());
        if (cooldowns == null) {
            return;
        }
        cooldowns.forEach((slotIndex, cooldownTicks) -> applyCooldown(player, slotIndex, cooldownTicks));
    }

    private static void applyCooldown(ServerPlayer player, int slotIndex, int cooldownTicks) {
        if (!(player instanceof IArtifactHolder holder)) {
            return;
        }

        ArtifactInventory inventory = holder.rpg$getArtifactInventory();
        if (inventory == null || slotIndex < 0 || slotIndex >= inventory.getContainerSize()) {
            return;
        }

        inventory.setCooldown(slotIndex, cooldownTicks);
        ServerPlayNetworking.send(player, new ArtifactCooldownSyncS2CPayload(slotIndex, cooldownTicks));
    }

    private static void playSummonEffects(ServerLevel level, ArmorStand stand) {
        level.playSound(null, stand.getX(), stand.getY(), stand.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8F, 1.15F);
        level.playSound(null, stand.getX(), stand.getY(), stand.getZ(), SoundEvents.ARMOR_STAND_PLACE, SoundSource.BLOCKS, 0.8F, 0.75F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, stand.getX(), stand.getY() + 1.0, stand.getZ(), 16, 0.35, 0.55, 0.35, 0.03);
        level.sendParticles(ParticleTypes.END_ROD, stand.getX(), stand.getY() + 1.0, stand.getZ(), 10, 0.35, 0.55, 0.35, 0.04);
        level.sendParticles(ParticleTypes.SMOKE, stand.getX(), stand.getY() + 0.5, stand.getZ(), 8, 0.25, 0.2, 0.25, 0.02);
    }

    private static void tickAmbientEffects(ServerLevel level, ActiveDecoy decoy) {
        decoy.ticksActive++;
        ArmorStand stand = decoy.stand;
        if (decoy.ticksActive % 10 == 0) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, stand.getX(), stand.getY() + 1.0, stand.getZ(), 2, 0.2, 0.35, 0.2, 0.015);
            level.sendParticles(ParticleTypes.END_ROD, stand.getX(), stand.getY() + 1.0, stand.getZ(), 1, 0.25, 0.45, 0.25, 0.02);
        }
        if (decoy.ticksActive % 40 == 0) {
            level.playSound(null, stand.getX(), stand.getY(), stand.getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.AMBIENT, 0.22F, 0.7F);
        }
    }

    private static void playBreakEffects(ServerLevel level, ArmorStand stand) {
        level.playSound(null, stand.getX(), stand.getY(), stand.getZ(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
        level.playSound(null, stand.getX(), stand.getY(), stand.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.7F, 0.65F);
        level.sendParticles(ParticleTypes.EXPLOSION, stand.getX(), stand.getY() + 1.0, stand.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.SOUL, stand.getX(), stand.getY() + 1.0, stand.getZ(), 16, 0.35, 0.5, 0.35, 0.08);
        level.sendParticles(ParticleTypes.POOF, stand.getX(), stand.getY() + 0.7, stand.getZ(), 14, 0.3, 0.35, 0.3, 0.04);
    }

    private static Map<UUID, ActiveDecoy> activeDecoys(ServerLevel level) {
        return ACTIVE_DECOYS.computeIfAbsent(level, ignored -> new HashMap<>());
    }

    private static final class ActiveDecoy {
        private final ArmorStand stand;
        private final long expiresAt;
        private final UUID ownerId;
        private final int slotIndex;
        private final int cooldownTicks;
        private final Set<Mob> attractedMobs = new HashSet<>();
        private int ticksActive;

        private ActiveDecoy(ArmorStand stand, long expiresAt, UUID ownerId, int slotIndex, int cooldownTicks) {
            this.stand = stand;
            this.expiresAt = expiresAt;
            this.ownerId = ownerId;
            this.slotIndex = slotIndex;
            this.cooldownTicks = cooldownTicks;
        }
    }

    private static final class InvulnerableArmorStand extends ArmorStand {
        private InvulnerableArmorStand(ServerLevel level, double x, double y, double z) {
            super(level, x, y, z);
        }

        @Override
        public boolean isInvulnerableTo(ServerLevel level, DamageSource damageSource) {
            return true;
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource damageSource, float damage) {
            return false;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }
}
