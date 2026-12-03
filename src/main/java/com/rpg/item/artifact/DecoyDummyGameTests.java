package com.rpg.item.artifact;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Items;

import java.util.UUID;

public class DecoyDummyGameTests {

    @GameTest
    public void decoyOverridesMobTargetAndExpires(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));

        Mob mob = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
        helper.assertTrue(mob != null, "Could not create a test mob");
        mob.setPos(pos.getX() + 1.0, pos.getY(), pos.getZ() + 1.0);
        level.addFreshEntity(mob);
        Mob previousTarget = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
        helper.assertTrue(previousTarget != null, "Could not create a prior target");
        previousTarget.setPos(pos.getX() + 2.0, pos.getY(), pos.getZ() + 1.0);
        level.addFreshEntity(previousTarget);
        mob.setTarget(previousTarget);

        UUID ownerId = UUID.randomUUID();
        ArmorStand spawnedDecoy = DecoyDummyManager.spawnAt(
            level,
            pos.getX() + 0.5,
            pos.getY(),
            pos.getZ() + 0.5,
            0.0F,
            2,
            ownerId,
            0,
            40
        );
        helper.assertTrue(spawnedDecoy != null, "Could not spawn the decoy");
        DecoyDummyManager.tick(level);
        helper.assertTrue(DecoyDummyManager.isActive(ownerId), "The decoy did not register its active state");
        helper.assertTrue(
            DecoyDummyManager.spawnAt(level, pos.getX(), pos.getY(), pos.getZ(), 0.0F, 2, ownerId, 1, 40) == null,
            "The player spawned a second decoy while the first was active"
        );
        helper.assertTrue(mob.getTarget() == spawnedDecoy, "The decoy did not override the mob's target");
        helper.assertTrue(
            spawnedDecoy.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET),
            "The decoy is missing its diamond helmet"
        );
        helper.assertTrue(
            spawnedDecoy.getItemBySlot(EquipmentSlot.OFFHAND).is(Items.SHIELD)
                && spawnedDecoy.isUsingItem()
                && spawnedDecoy.getUseItem().is(Items.SHIELD),
            "The decoy shield is not equipped and active"
        );
        helper.assertTrue(
            !spawnedDecoy.hurtServer(level, mob.damageSources().mobAttack(mob), 100.0F) && spawnedDecoy.isAlive(),
            "The decoy armor stand should not be damageable"
        );

        helper.runAfterDelay(4, () -> {
            DecoyDummyManager.tick(level);
            helper.assertTrue(!spawnedDecoy.isAlive(), "The decoy did not expire");
            helper.assertTrue(!DecoyDummyManager.isActive(ownerId), "The expired decoy remained active");
            helper.assertTrue(mob.getTarget() != spawnedDecoy, "The mob kept targeting the expired decoy");
            helper.succeed();
        });
    }
}
