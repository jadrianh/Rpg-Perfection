package com.rpg.claim;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;

public class ClaimSpawnProtectionGameTests {
    @GameTest
    public void blocksHostileSpawnsButAllowsPassiveMobs(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        ClaimSavedData claims = ClaimSavedData.get(level);
        helper.assertTrue(
            claims.addClaim(pos.getX() >> 4, pos.getZ() >> 4, "spawn-protection-test", null),
            "Could not claim the test chunk"
        );

        Mob zombie = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
        Mob skeleton = EntityTypes.SKELETON.create(level, EntitySpawnReason.TRIGGERED);
        Mob cow = EntityTypes.COW.create(level, EntitySpawnReason.TRIGGERED);
        helper.assertTrue(zombie != null && skeleton != null && cow != null, "Could not create test mobs");
        zombie.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        skeleton.setPos(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
        cow.setPos(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5);

        helper.assertTrue(!level.addFreshEntity(zombie), "A hostile mob spawned through addFreshEntity in a claimed chunk");
        helper.assertTrue(
            !level.tryAddFreshEntityWithPassengers(skeleton),
            "A hostile mob spawned through the passenger-aware path in a claimed chunk"
        );
        helper.assertTrue(level.addFreshEntity(cow), "A passive mob was blocked in a claimed chunk");

        claims.removeClaim(pos.getX() >> 4, pos.getZ() >> 4);
        helper.succeed();
    }
}
