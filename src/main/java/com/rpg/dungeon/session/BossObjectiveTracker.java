package com.rpg.dungeon.session;

import com.rpg.dungeon.data.BossUnlockRequirementGroup;
import com.rpg.dungeon.data.DungeonRequirement;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BossObjectiveTracker {

    private final DungeonSession session;
    private final BossUnlockRequirementGroup group;

    private final Set<String> killedTargets = new HashSet<>();
    private final Set<String> reachedCheckpoints = new HashSet<>();
    private final Set<String> clearedRooms = new HashSet<>();
    private boolean unlocked = false;

    public BossObjectiveTracker(DungeonSession session, BossUnlockRequirementGroup group) {
        this.session = session;
        this.group = group != null ? group : BossUnlockRequirementGroup.EMPTY;
    }

    public boolean isUnlocked() {
        return this.unlocked;
    }

    public void onTargetKilled(String targetKey) {
        if (targetKey == null || targetKey.isBlank() || this.unlocked) {
            return;
        }

        if (this.killedTargets.add(targetKey)) {
            session.broadcastActionBar(Component.literal("§6[Objetivo] §fGuardian derrotado: §e" + targetKey));
            checkUnlockConditions();
        }
    }

    public void onCheckpointReached(String markerTag) {
        if (markerTag == null || markerTag.isBlank() || this.unlocked) {
            return;
        }

        if (this.reachedCheckpoints.add(markerTag)) {
            session.broadcastActionBar(Component.literal("§6[Objetivo] §fPunto de control alcanzado: §a" + markerTag));
            checkUnlockConditions();
        }
    }

    public void onRoomCleared(String roomId) {
        if (roomId == null || roomId.isBlank() || this.unlocked) {
            return;
        }

        if (this.clearedRooms.add(roomId)) {
            session.broadcastActionBar(Component.literal("§6[Objetivo] §fZona purificada: §e" + roomId));
            checkUnlockConditions();
        }
    }

    public void tickInventoryCheck() {
        if (this.unlocked || this.group.requirements().isEmpty()) {
            return;
        }

        boolean hasItemReq = this.group.requirements().stream()
            .anyMatch(r -> "collect_items".equalsIgnoreCase(r.type()));

        if (hasItemReq) {
            checkUnlockConditions();
        }
    }

    public boolean checkUnlockConditions() {
        if (this.unlocked) {
            return true;
        }

        List<DungeonRequirement> reqs = this.group.requirements();
        if (reqs.isEmpty()) {
            unlock();
            return true;
        }

        boolean satisfied;
        if (this.group.mode() == BossUnlockRequirementGroup.Mode.ANY) {
            satisfied = reqs.stream().anyMatch(this::isRequirementMet);
        } else {
            satisfied = reqs.stream().allMatch(this::isRequirementMet);
        }

        if (satisfied) {
            unlock();
            return true;
        }

        return false;
    }

    private boolean isRequirementMet(DungeonRequirement req) {
        if (req == null) return true;

        String type = req.type();
        if ("kill_named_targets".equalsIgnoreCase(type)) {
            if (req.targetKeys() == null || req.targetKeys().isEmpty()) return true;
            return this.killedTargets.containsAll(req.targetKeys());
        } else if ("reach_checkpoint".equalsIgnoreCase(type)) {
            if (req.markerTag() == null || req.markerTag().isBlank()) return true;
            return this.reachedCheckpoints.contains(req.markerTag());
        } else if ("clear_specific_rooms".equalsIgnoreCase(type)) {
            if (req.roomIds() == null || req.roomIds().isEmpty()) return true;
            return this.clearedRooms.containsAll(req.roomIds());
        } else if ("collect_items".equalsIgnoreCase(type)) {
            if (req.itemId() == null) return true;
            int countInParty = session.countItemInParty(req.itemId());
            return countInParty >= req.count();
        }

        return false;
    }

    private void unlock() {
        this.unlocked = true;
        session.onBossDoorUnlocked();
    }
}
