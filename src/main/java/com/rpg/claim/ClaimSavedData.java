package com.rpg.claim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.rpg.RpgPerfection;
import com.rpg.entity.npc.NpcEntity;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClaimSavedData extends SavedData {

    public static final Codec<ClaimSavedData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.list(ChunkClaimData.CODEC).fieldOf("claims").forGetter(ClaimSavedData::getClaimsList)
        ).apply(instance, ClaimSavedData::new)
    );

    public static final SavedDataType<ClaimSavedData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "claims"),
        ClaimSavedData::new,
        CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private final Long2ObjectMap<ChunkClaimData> claims = new Long2ObjectOpenHashMap<>();

    public ClaimSavedData() {
    }

    public ClaimSavedData(List<ChunkClaimData> claimList) {
        if (claimList != null) {
            for (ChunkClaimData data : claimList) {
                claims.put(data.getChunkPosLong(), data);
            }
        }
    }

    public List<ChunkClaimData> getClaimsList() {
        return new ArrayList<>(claims.values());
    }

    private static final java.util.Map<ServerLevel, ClaimSavedData> CACHE = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    public static ClaimSavedData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return CACHE.computeIfAbsent(serverLevel, l -> l.getDataStorage().computeIfAbsent(TYPE));
        }
        return null;
    }

    public static boolean isOpAndCreative(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return serverPlayer.isCreative() && Commands.LEVEL_GAMEMASTERS.check(serverPlayer.permissions());
        }
        return false;
    }

    public static long getChunkKey(BlockPos pos) {
        return ChunkPos.pack(pos);
    }

    public static long getChunkKey(int chunkX, int chunkZ) {
        return ChunkPos.pack(chunkX, chunkZ);
    }

    public static boolean isClaimed(Level level, BlockPos pos) {
        ClaimSavedData data = get(level);
        return data != null && data.isClaimed(pos);
    }

    public static boolean isClaimed(Level level, int chunkX, int chunkZ) {
        ClaimSavedData data = get(level);
        return data != null && data.isClaimed(chunkX, chunkZ);
    }

    public static ChunkClaimData getClaim(Level level, BlockPos pos) {
        ClaimSavedData data = get(level);
        return data == null ? null : data.getClaim(pos);
    }

    public static ChunkClaimData getClaim(Level level, int chunkX, int chunkZ) {
        ClaimSavedData data = get(level);
        return data == null ? null : data.getClaim(chunkX, chunkZ);
    }

    public static boolean isSameClaim(Level level, BlockPos posA, BlockPos posB) {
        ClaimSavedData data = get(level);
        return data == null || data.isSameClaim(posA, posB);
    }

    public boolean isClaimed(BlockPos pos) {
        return this.claims.containsKey(getChunkKey(pos));
    }

    public boolean isClaimed(int chunkX, int chunkZ) {
        return this.claims.containsKey(getChunkKey(chunkX, chunkZ));
    }

    public ChunkClaimData getClaim(BlockPos pos) {
        return this.claims.get(getChunkKey(pos));
    }

    public ChunkClaimData getClaim(int chunkX, int chunkZ) {
        return this.claims.get(getChunkKey(chunkX, chunkZ));
    }

    public boolean isSameClaim(BlockPos posA, BlockPos posB) {
        ChunkClaimData claimA = this.getClaim(posA);
        ChunkClaimData claimB = this.getClaim(posB);
        if (claimA == null && claimB == null) return true;
        if (claimA == null || claimB == null) return false;
        if (claimA == claimB) return true;
        UUID ownerA = claimA.getOwnerUuid();
        UUID ownerB = claimB.getOwnerUuid();
        if (ownerA == null && ownerB == null) return true;
        return ownerA != null && ownerA.equals(ownerB);
    }

    public static boolean canBuild(ServerPlayer player, BlockPos pos) {
        ChunkClaimData claim = getClaim(player.level(), pos);
        if (claim == null || isOpAndCreative(player)) {
            return true;
        }
        UUID playerUuid = player.getUUID();
        if (claim.getOwnerUuid() != null && claim.getOwnerUuid().equals(playerUuid)) {
            return true;
        }
        return claim.isTrusted(playerUuid);
    }

    public static boolean canInteract(ServerPlayer player, BlockPos pos, InteractionType type) {
        ChunkClaimData claim = getClaim(player.level(), pos);
        if (claim == null || isOpAndCreative(player)) {
            return true;
        }
        UUID playerUuid = player.getUUID();
        if (claim.getOwnerUuid() != null && claim.getOwnerUuid().equals(playerUuid)) {
            return true;
        }
        if (claim.isTrusted(playerUuid)) {
            return true;
        }

        ClaimFlags flags = claim.getFlags();
        return switch (type) {
            case NPC -> flags.allowNpcInteract();
            case CONTAINER -> flags.allowContainerInteract();
            case BLOCK -> flags.allowBlockInteract();
            case PVP -> flags.allowPvp();
        };
    }

    public static boolean isProtectedEntity(Entity entity) {
        if (entity instanceof NpcEntity) return true;
        if (entity instanceof AbstractVillager) return true;
        if (entity instanceof HangingEntity) return true;
        if (entity instanceof ArmorStand) return true;
        if (entity instanceof Animal) return true;
        return false;
    }

    public static boolean isEntityProtectedFromExplosion(Level level, Entity entity) {
        ClaimSavedData data = get(level);
        ChunkClaimData claim = data == null ? null : data.getClaim(entity.blockPosition());
        if (claim == null) {
            return false;
        }
        if (entity instanceof Player player) {
            return !claim.getFlags().allowPvp();
        }
        return isProtectedEntity(entity);
    }

    public static boolean isProtectedHangingOrStand(Level level, Entity entity) {
        ClaimSavedData data = get(level);
        return data != null
            && data.isClaimed(entity.blockPosition())
            && (entity instanceof HangingEntity || entity instanceof ArmorStand);
    }

    public boolean addClaim(int chunkX, int chunkZ, String name, UUID ownerUuid) {
        long key = getChunkKey(chunkX, chunkZ);
        if (claims.containsKey(key)) {
            return false;
        }
        ChunkClaimData claimData = new ChunkClaimData(key, name, ownerUuid, null, ClaimFlags.DEFAULT);
        claims.put(key, claimData);
        setDirty();
        return true;
    }

    public boolean removeClaim(int chunkX, int chunkZ) {
        long key = getChunkKey(chunkX, chunkZ);
        if (claims.remove(key) != null) {
            setDirty();
            return true;
        }
        return false;
    }

    public boolean setFlag(int chunkX, int chunkZ, String flagName, boolean value) {
        long key = getChunkKey(chunkX, chunkZ);
        ChunkClaimData claim = claims.get(key);
        if (claim != null) {
            claim.setFlags(claim.getFlags().with(flagName, value));
            setDirty();
            return true;
        }
        return false;
    }
}
