package com.rpg.claim;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.ChunkPos;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class ChunkClaimData {
    private final long chunkPosLong;
    private String claimName;
    private UUID ownerUuid;
    private final Set<UUID> trustedPlayers;
    private ClaimFlags flags;

    public ChunkClaimData(long chunkPosLong, String claimName, UUID ownerUuid, Set<UUID> trustedPlayers, ClaimFlags flags) {
        this.chunkPosLong = chunkPosLong;
        this.claimName = (claimName != null && !claimName.isBlank()) ? claimName : "Territorio Protegido";
        this.ownerUuid = ownerUuid;
        this.trustedPlayers = trustedPlayers != null ? new HashSet<>(trustedPlayers) : new HashSet<>();
        this.flags = flags != null ? flags : ClaimFlags.DEFAULT;
    }

    public static final Codec<ChunkClaimData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.LONG.fieldOf("chunkPos").forGetter(ChunkClaimData::getChunkPosLong),
            Codec.STRING.optionalFieldOf("claimName", "Territorio Protegido").forGetter(ChunkClaimData::getClaimName),
            UUIDUtil.STRING_CODEC.optionalFieldOf("ownerUuid").forGetter(c -> Optional.ofNullable(c.getOwnerUuid())),
            Codec.list(UUIDUtil.STRING_CODEC).optionalFieldOf("trustedPlayers", List.of()).forGetter(c -> List.copyOf(c.getTrustedPlayers())),
            ClaimFlags.CODEC.optionalFieldOf("flags", ClaimFlags.DEFAULT).forGetter(ChunkClaimData::getFlags)
        ).apply(instance, (chunkPos, name, optOwner, trustedList, flags) ->
            new ChunkClaimData(chunkPos, name, optOwner.orElse(null), new HashSet<>(trustedList), flags)
        )
    );

    public long getChunkPosLong() {
        return chunkPosLong;
    }

    public ChunkPos getChunkPos() {
        return ChunkPos.unpack(chunkPosLong);
    }

    public String getClaimName() {
        return claimName;
    }

    public void setClaimName(String claimName) {
        this.claimName = claimName;
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public Set<UUID> getTrustedPlayers() {
        return trustedPlayers;
    }

    public boolean isTrusted(UUID playerUuid) {
        return trustedPlayers.contains(playerUuid);
    }

    public void addTrusted(UUID playerUuid) {
        trustedPlayers.add(playerUuid);
    }

    public void removeTrusted(UUID playerUuid) {
        trustedPlayers.remove(playerUuid);
    }

    public ClaimFlags getFlags() {
        return flags;
    }

    public void setFlags(ClaimFlags flags) {
        this.flags = flags != null ? flags : ClaimFlags.DEFAULT;
    }
}
