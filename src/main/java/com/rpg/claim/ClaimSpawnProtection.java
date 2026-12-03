package com.rpg.claim;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;

public final class ClaimSpawnProtection {
    private ClaimSpawnProtection() {}

    public static boolean shouldBlockHostileSpawn(ServerLevel level, Entity entity) {
        return entity.getSelfAndPassengers().anyMatch(spawnedEntity ->
            isHostile(spawnedEntity) && ClaimSavedData.isClaimed(level, spawnedEntity.blockPosition())
        );
    }

    private static boolean isHostile(Entity entity) {
        return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
    }
}
