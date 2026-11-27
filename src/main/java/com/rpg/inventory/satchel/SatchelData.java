package com.rpg.inventory.satchel;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.SatchelItem;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SatchelData {

    public static final String KEY_ACTIVE = "SatchelActive";
    public static final String KEY_OFFSET = "SatchelHotbarOffset";

    private final Player player;
    private final SatchelInventory satchelInventory;
    private int hotbarOffset = 0;
    private boolean active = false;

    public SatchelData(Player player) {
        this.player = player;
        this.satchelInventory = new SatchelInventory(this);
    }

    public static SatchelData get(Player player) {
        if (player instanceof IHaveSatchelData holder) {
            return holder.rpg$getSatchelData();
        }
        return null;
    }

    public Player getPlayer() {
        return this.player;
    }

    public SatchelInventory getSatchelInventory() {
        return this.satchelInventory;
    }

    public boolean canAccess() {
        if (this.player == null) {
            return false;
        }
        if (this.player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                ItemStack backStack = inv.getItem(ArtifactInventory.BACK_SLOT);
                return !backStack.isEmpty() && backStack.getItem() instanceof SatchelItem;
            }
        }
        return false;
    }

    public ItemStack getSatchelStack() {
        if (this.player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                ItemStack backStack = inv.getItem(ArtifactInventory.BACK_SLOT);
                if (!backStack.isEmpty() && backStack.getItem() instanceof SatchelItem) {
                    return backStack;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean isActive() {
        return this.active && canAccess();
    }

    public void setActive(boolean active, boolean playSound) {
        if (active && !canAccess()) {
            this.active = false;
            return;
        }
        boolean changed = (this.active != active);
        this.active = active;

        if (playSound && changed && this.player != null && this.player.level() != null) {
            var sound = active ? ModSoundEvents.SATCHEL_OPEN : ModSoundEvents.SATCHEL_CLOSE;
            this.player.level().playSound(
                null,
                this.player.getX(),
                this.player.getY(),
                this.player.getZ(),
                sound,
                SoundSource.PLAYERS,
                1.0F,
                active ? 1.0F : 1.2F
            );
        }
    }

    public int getHotbarOffset() {
        return this.hotbarOffset;
    }

    public void setHotbarOffset(int hotbarOffset) {
        this.hotbarOffset = Math.clamp(hotbarOffset, 0, 3);
    }

    public boolean isSlotInSatchel(int hotbarSlot) {
        return hotbarSlot >= this.hotbarOffset && hotbarSlot < (this.hotbarOffset + SatchelInventory.SATCHEL_SIZE);
    }

    public int convertToSatchelIndex(int hotbarSlot) {
        return hotbarSlot - this.hotbarOffset;
    }

    public void copyFrom(SatchelData other) {
        if (other == null) return;
        this.active = other.active;
        this.hotbarOffset = other.hotbarOffset;
        for (int i = 0; i < this.satchelInventory.getContainerSize(); i++) {
            this.satchelInventory.setItem(i, other.satchelInventory.getItem(i).copy());
        }
    }

    public void save(ValueOutput output) {
        output.putBoolean(KEY_ACTIVE, this.active);
        output.putInt(KEY_OFFSET, this.hotbarOffset);
    }

    public void load(ValueInput input) {
        this.active = input.getBooleanOr(KEY_ACTIVE, false);
        this.hotbarOffset = Math.clamp(input.getIntOr(KEY_OFFSET, 0), 0, 3);
    }
}
