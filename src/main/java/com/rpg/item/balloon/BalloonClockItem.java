package com.rpg.item.balloon;

import com.rpg.entity.balloon.BalloonSpawnManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class BalloonClockItem extends Item {

    public BalloonClockItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            BalloonSpawnManager.resetTimer(serverLevel);
            serverPlayer.sendSystemMessage(
                Component.literal("§a[Treasure Balloons] Spawn timer reset! Next check will occur shortly."),
                false
            );
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.SUCCESS;
    }
}
