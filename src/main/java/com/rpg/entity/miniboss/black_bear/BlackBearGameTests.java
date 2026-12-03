package com.rpg.entity.miniboss.black_bear;

import com.rpg.registry.ModEntities;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.gametest.framework.GameTestHelper;

public class BlackBearGameTests {

    @GameTest
    public void headbuttCanStartBeyondPreviousRange(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        BlackBearEntity bear = ModEntities.BLACK_BEAR.create(level, EntitySpawnReason.TRIGGERED);
        Mob target = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.TRIGGERED);
        helper.assertTrue(bear != null && target != null, "Could not create headbutt test entities");

        bear.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        target.setPos(pos.getX() + 8.0, pos.getY(), pos.getZ() + 0.5);
        for (int x = pos.getX() + 3; x <= pos.getX() + 8; x++) {
            for (int y = pos.getY() + 1; y <= pos.getY() + 2; y++) {
                level.setBlockAndUpdate(new BlockPos(x, y, pos.getZ()), Blocks.AIR.defaultBlockState());
            }
        }
        level.addFreshEntity(bear);
        level.addFreshEntity(target);
        bear.setTarget(target);
        bear.getSensing().tick();
        helper.assertTrue(bear.getTarget() == target, "The bear did not retain the target");
        helper.assertTrue(bear.distanceToSqr(target) <= 100.0, "The test target is outside the configured range");
        helper.assertTrue(bear.getSensing().hasLineOfSight(target), "The test target is not visible to the bear");

        BlackBearEntity.BlackBearHeadbuttGoal goal = new BlackBearEntity.BlackBearHeadbuttGoal(bear);
        helper.assertTrue(
            goal.canUse(),
            "The headbutt goal did not start at the extended range"
        );
        goal.start();
        for (int tick = 0; tick < 12; tick++) {
            goal.tick();
        }
        float targetHealth = target.getHealth();
        for (int tick = 0; tick < 8 && target.getHealth() >= targetHealth; tick++) {
            bear.move(MoverType.SELF, bear.getDeltaMovement());
            bear.setDeltaMovement(bear.getDeltaMovement().scale(0.91));
            goal.tick();
        }
        helper.assertTrue(target.getHealth() < targetHealth, "The lunge failed to hit after closing the extended distance");
        helper.succeed();
    }

    @GameTest
    public void headbuttDamagesAndDisablesBlockingShield(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        BlackBearEntity bear = ModEntities.BLACK_BEAR.create(level, EntitySpawnReason.TRIGGERED);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        helper.assertTrue(bear != null, "Could not create the black bear");
        player.setGameMode(GameType.SURVIVAL);

        bear.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.setPos(pos.getX() + 2.0, pos.getY(), pos.getZ() + 0.5);
        level.addFreshEntity(bear);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));

        ItemStack shield = player.getItemInHand(InteractionHand.OFF_HAND);
        helper.assertTrue(shield.is(Items.SHIELD) && shield.isDamageableItem(), "The mock player did not hold a damageable shield");
        bear.disableBlockingShield(player, InteractionHand.OFF_HAND, shield, level);

        helper.assertTrue(
            shield.getDamageValue() >= 48,
            "The headbutt did not inflict the expected shield durability damage"
        );
        helper.assertTrue(
            player.getCooldowns().isOnCooldown(shield),
            "The shield was not put on cooldown"
        );
        helper.succeed();
    }
}
