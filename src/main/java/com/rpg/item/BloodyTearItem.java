package com.rpg.item;

import com.rpg.world.BloodMoonManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Invoca la Luna Sangrienta al ser usada.
 */
public class BloodyTearItem extends Item {

    private static final int COOLDOWN_TICKS = 200;
    private static final long DAY_LENGTH = 24000L;
    private static final long NIGHT_START = 12500L;
    private static final long NIGHT_END = 22500L;

    public BloodyTearItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }

        if (level.dimension() != Level.OVERWORLD) {
            serverPlayer.sendSystemMessage(
                Component.translatable("bloodmoon.wrong_dimension").withStyle(ChatFormatting.RED),
                true
            );
            return InteractionResult.SUCCESS_SERVER;
        }

        if (BloodMoonManager.isBloodMoonActive(level)) {
            serverPlayer.sendSystemMessage(
                Component.translatable("bloodmoon.already_active").withStyle(ChatFormatting.DARK_RED),
                true
            );
            return InteractionResult.SUCCESS_SERVER;
        }

        ItemStack stack = player.getItemInHand(hand);
        if (serverPlayer.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.SUCCESS_SERVER;
        }

        long timeInDay = Math.floorMod(level.getOverworldClockTime(), DAY_LENGTH);
        if (timeInDay < NIGHT_START || timeInDay > NIGHT_END) {
            serverPlayer.sendSystemMessage(
                Component.translatable("bloodmoon.must_be_night").withStyle(ChatFormatting.RED),
                true
            );
            return InteractionResult.SUCCESS_SERVER;
        }

        BloodMoonManager.activate(serverLevel, true);
        serverPlayer.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);

        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
