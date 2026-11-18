package com.rpg.item;

import com.rpg.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public class ExperienceTomeItem extends Item {

    public static final int MAX_XP = 1395; // 30 niveles exactos

    public ExperienceTomeItem(Properties properties) {
        super(properties);
    }

    public static int getStoredXp(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORED_XP, 0);
    }

    public static void setStoredXp(ItemStack stack, int xp) {
        stack.set(ModDataComponents.STORED_XP, Math.clamp(xp, 0, MAX_XP));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int storedXp = getStoredXp(stack);
        int playerXp = getPlayerTotalXp(player);

        if (player.isShiftKeyDown()) {
            // RETIRAR NIVELES (Shift + Clic Derecho)
            if (storedXp <= 0) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal("§cTomo de Experiencia vacío."), true);
                }
                return InteractionResult.FAIL;
            }

            int neededForNext = getXpNeededForNextLevel(player.experienceLevel);
            int pointsToNextLevel = Math.max(1, (int) Math.ceil((1.0f - player.experienceProgress) * neededForNext));
            int toWithdraw = Math.min(storedXp, pointsToNextLevel);

            if (!level.isClientSide()) {
                int newStored = storedXp - toWithdraw;
                setStoredXp(stack, newStored);
                setPlayerTotalXp(player, playerXp + toWithdraw);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.2F);
                player.getCooldowns().addCooldown(stack, 4);

                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal("§aXP: §e" + newStored + " §7/ §e" + MAX_XP), true);
                }
            }
            return InteractionResult.SUCCESS;
        } else {
            // GUARDAR NIVELES (Clic Derecho)
            int space = MAX_XP - storedXp;
            if (space <= 0) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal("§cTomo de Experiencia lleno."), true);
                }
                return InteractionResult.FAIL;
            }

            if (playerXp <= 0) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal("§cSin experiencia para almacenar."), true);
                }
                return InteractionResult.FAIL;
            }

            int toDeposit;
            if (player.experienceProgress > 0.0f) {
                int currentBarPoints = Math.max(1, Math.round(player.experienceProgress * getXpNeededForNextLevel(player.experienceLevel)));
                toDeposit = Math.min(space, Math.min(playerXp, currentBarPoints));
            } else if (player.experienceLevel > 0) {
                int prevLevelCost = getXpNeededForNextLevel(player.experienceLevel - 1);
                toDeposit = Math.min(space, Math.min(playerXp, prevLevelCost));
            } else {
                toDeposit = Math.min(space, playerXp);
            }

            if (!level.isClientSide()) {
                int newStored = storedXp + toDeposit;
                setStoredXp(stack, newStored);
                setPlayerTotalXp(player, playerXp - toDeposit);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
                player.getCooldowns().addCooldown(stack, 4);

                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.sendSystemMessage(Component.literal("§aXP: §e" + newStored + " §7/ §e" + MAX_XP), true);
                }
            }
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredXp(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.clamp(Math.round(13.0f * (float) getStoredXp(stack) / (float) MAX_XP), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x80FF20; // Verde brillante de orbe de experiencia
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
        int stored = getStoredXp(stack);
        tooltip.accept(Component.literal("§7XP: §e" + stored + " §7/ §e" + MAX_XP));
    }

    public static int getPlayerTotalXp(Player player) {
        int level = player.experienceLevel;
        int baseXp = getXpForLevel(level);
        int needed = getXpNeededForNextLevel(level);
        int progressXp = Math.round(player.experienceProgress * needed);
        return Math.max(0, baseXp + progressXp);
    }

    public static void setPlayerTotalXp(Player player, int totalXp) {
        totalXp = Math.max(0, totalXp);
        player.totalExperience = totalXp;
        int level = getLevelFromXp(totalXp);
        player.experienceLevel = level;
        int xpForLevel = getXpForLevel(level);
        int needed = getXpNeededForNextLevel(level);
        player.experienceProgress = (needed > 0 && totalXp >= xpForLevel)
            ? (float) (totalXp - xpForLevel) / (float) needed
            : 0.0f;
    }

    public static int getXpNeededForNextLevel(int currentLevel) {
        if (currentLevel >= 30) {
            return 112 + (currentLevel - 30) * 9;
        }
        if (currentLevel >= 15) {
            return 37 + (currentLevel - 15) * 5;
        }
        return 7 + currentLevel * 2;
    }

    public static int getXpForLevel(int level) {
        if (level <= 0) return 0;
        if (level <= 16) {
            return level * level + 6 * level;
        }
        if (level <= 31) {
            return (int) Math.round(2.5 * level * level - 40.5 * level + 360);
        }
        return (int) Math.round(4.5 * level * level - 162.5 * level + 2220);
    }

    public static int getLevelFromXp(int xp) {
        if (xp <= 0) return 0;
        int level = 0;
        while (getXpForLevel(level + 1) <= xp && level < 100) {
            level++;
        }
        return level;
    }
}
