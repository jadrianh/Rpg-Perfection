package com.rpg.client.state;

import com.rpg.equipment.preset.EquipmentPresetManager;
import net.minecraft.network.chat.Component;

public final class ArtifactClientState {

    private static boolean expanded = false;
    private static boolean armorHidden = false;
    private static int activePresetIndex = 0;
    private static int switchCooldownTicks = 0;
    private static int combatLockTicks = 0;
    private static Component presetFeedback = null;
    private static int presetFeedbackTicks = 0;

    private ArtifactClientState() {}

    public static boolean isExpanded() {
        return expanded;
    }

    public static void setExpanded(boolean value) {
        expanded = value;
    }

    public static boolean isArmorHidden() {
        return armorHidden;
    }

    public static void setArmorHidden(boolean value) {
        armorHidden = value;
    }

    public static void toggleArmorHidden() {
        armorHidden = !armorHidden;
    }

    public static int getActivePresetIndex() {
        return activePresetIndex;
    }

    public static void setActivePresetIndex(int index) {
        activePresetIndex = Math.clamp(index, 0, EquipmentPresetManager.PRESET_COUNT - 1);
    }

    public static int getSwitchCooldownTicks() {
        return switchCooldownTicks;
    }

    public static void setSwitchCooldownTicks(int ticks) {
        switchCooldownTicks = Math.clamp(ticks, 0, EquipmentPresetManager.SWITCH_COOLDOWN_DEFAULT);
    }

    public static int getCombatLockTicks() {
        return combatLockTicks;
    }

    public static void setCombatLockTicks(int ticks) {
        combatLockTicks = Math.clamp(ticks, 0, EquipmentPresetManager.COMBAT_LOCK_DEFAULT);
    }

    public static void showPresetFeedback(Component message, int ticks) {
        presetFeedback = message;
        presetFeedbackTicks = Math.max(0, ticks);
    }

    public static Component getPresetFeedback() {
        return presetFeedbackTicks > 0 ? presetFeedback : null;
    }

    public static void clearPresetFeedback() {
        presetFeedback = null;
        presetFeedbackTicks = 0;
    }

    public static void resetPresetSyncState() {
        activePresetIndex = 0;
        switchCooldownTicks = 0;
        combatLockTicks = 0;
        clearPresetFeedback();
    }

    public static void clientTick() {
        if (switchCooldownTicks > 0) {
            switchCooldownTicks--;
        }
        if (combatLockTicks > 0) {
            combatLockTicks--;
        }
        if (presetFeedbackTicks > 0) {
            presetFeedbackTicks--;
            if (presetFeedbackTicks == 0) {
                presetFeedback = null;
            }
        }
    }
}
