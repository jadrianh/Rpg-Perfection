package com.rpg.client.state;

public final class ArtifactClientState {

    private static boolean expanded = false;
    private static boolean armorHidden = false;
    private static int activePresetIndex = 0;
    private static int switchCooldownTicks = 0;
    private static int combatLockTicks = 0;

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
        activePresetIndex = index;
    }

    public static int getSwitchCooldownTicks() {
        return switchCooldownTicks;
    }

    public static void setSwitchCooldownTicks(int ticks) {
        switchCooldownTicks = ticks;
    }

    public static int getCombatLockTicks() {
        return combatLockTicks;
    }

    public static void setCombatLockTicks(int ticks) {
        combatLockTicks = ticks;
    }

    public static void clientTick() {
        if (switchCooldownTicks > 0) {
            switchCooldownTicks--;
        }
        if (combatLockTicks > 0) {
            combatLockTicks--;
        }
    }
}
