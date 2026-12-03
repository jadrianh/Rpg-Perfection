package com.rpg.handler;

import com.rpg.registry.ModItems;
import com.rpg.world.BloodMoonManager;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Restricciones y recompensas jugables de la Luna Sangrienta.
 */
public final class BloodMoonGameplayHandler {

    private BloodMoonGameplayHandler() {
    }

    public static void init() {
        EntitySleepEvents.ALLOW_SLEEPING.register(BloodMoonGameplayHandler::handleSleeping);
        ServerLivingEntityEvents.AFTER_DEATH.register(BloodMoonGameplayHandler::handleDeath);
    }

    private static Player.BedSleepingProblem handleSleeping(Player player, BlockPos pos) {
        if (!BloodMoonManager.isBloodMoonActive(player.level())) {
            return null;
        }

        Component message = Component.translatable("bloodmoon.cannot_sleep")
            .withStyle(ChatFormatting.DARK_RED);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(message, true);
        }
        return new Player.BedSleepingProblem(message);
    }

    private static void handleDeath(LivingEntity entity, DamageSource damageSource) {
        if (!(entity instanceof Monster monster) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (!BloodMoonManager.isBloodMoonActive(level)) {
            return;
        }
        if (entity.getLastHurtByPlayerMemoryTime() <= 0) {
            return;
        }

        int xpReward = monster.getExperienceReward(level, monster.getLastAttacker());
        if (xpReward > 0) {
            ExperienceOrb.award(level, entity.position(), xpReward);
        }

        if (Boolean.TRUE.equals(level.getGameRules().get(GameRules.MOB_DROPS)) && isSurfaceHostile(level, entity)) {
            if (level.getRandom().nextFloat() < 0.15F) {
                entity.spawnAtLocation(level, new ItemStack(ModItems.SOUL_SHARD));
            }
            if (level.getRandom().nextFloat() < 0.04F) {
                entity.spawnAtLocation(level, new ItemStack(ModItems.SOUL_FRAGMENT));
            }
        }
    }

    private static boolean isSurfaceHostile(ServerLevel level, LivingEntity entity) {
        return level.dimension() == Level.OVERWORLD
            && entity.getY() >= 50.0D
            && level.canSeeSky(entity.blockPosition());
    }
}
