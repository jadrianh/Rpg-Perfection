package com.rpg.cosmetics.backpack;

import com.rpg.inventory.artifact.IArtifactHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public final class BackpackUnlockTracker {

    private BackpackUnlockTracker() {}

    public static final int TARGET_CARDBOARD_BOX = 100;
    public static final int TARGET_SHEEP_PLUSH = 10;
    public static final int TARGET_TRASH_CAN = 10;
    public static final int TARGET_PIGLIN_PACK = 5;
    public static final int TARGET_COGWHEEL = 10;
    public static final int TARGET_ROCKET = 1000;

    public static int getTarget(Identifier cosmetic) {
        Identifier norm = BackpackCosmetics.normalize(cosmetic);
        String path = norm.getPath();
        return switch (path) {
            case "cardboard_box" -> TARGET_CARDBOARD_BOX;
            case "sheep_plush" -> TARGET_SHEEP_PLUSH;
            case "trash_can" -> TARGET_TRASH_CAN;
            case "piglin_pack" -> TARGET_PIGLIN_PACK;
            case "cogwheel" -> TARGET_COGWHEEL;
            case "rocket" -> TARGET_ROCKET;
            default -> 1;
        };
    }

    public static boolean hasProgress(Identifier cosmetic) {
        return getTarget(cosmetic) > 1;
    }

    public static double getProgressRatio(Identifier cosmetic, int currentProgress) {
        int target = getTarget(cosmetic);
        if (target <= 0) {
            return 1.0;
        }
        return Math.min(1.0, (double) currentProgress / target);
    }

    public static Component getFormattedProgress(Identifier cosmetic, int currentProgress) {
        Identifier norm = BackpackCosmetics.normalize(cosmetic);
        String path = norm.getPath();
        int target = getTarget(norm);
        int percentage = (int) Math.round(getProgressRatio(norm, currentProgress) * 100.0);
        int cappedProgress = Math.min(target, currentProgress);

        if (target <= 1) {
            return cappedProgress >= 1
                ? Component.translatable("backpack.rpg-perfection.unlocked")
                : Component.translatable("backpack.rpg-perfection.progress.incomplete");
        }

        return Component.translatable("backpack.rpg-perfection.progress." + path, cappedProgress, target, percentage);
    }

    public static void addProgress(Player player, Identifier cosmetic, int amount) {
        if (player == null || cosmetic == null || amount <= 0) {
            return;
        }
        Identifier norm = BackpackCosmetics.normalize(cosmetic);
        if (player instanceof IArtifactHolder holder) {
            if (holder.rpg$isCosmeticUnlocked(norm)) {
                return;
            }
            int target = getTarget(norm);
            int current = holder.rpg$getCosmeticProgress(norm);
            int updated = Math.min(target, current + amount);
            holder.rpg$setCosmeticProgress(norm, updated);
            if (updated >= target) {
                BackpackCosmetics.unlock(player, norm);
            }
        }
    }
}
