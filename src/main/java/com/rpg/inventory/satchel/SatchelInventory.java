package com.rpg.inventory.satchel;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;

public class SatchelInventory extends SimpleContainer {

    public static final int SATCHEL_SIZE = 6;
    private final SatchelData parent;

    public SatchelInventory(SatchelData parent) {
        super(SATCHEL_SIZE);
        this.parent = parent;
    }

    public SatchelData getParent() {
        return this.parent;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.parent != null) {
            ItemStack satchel = this.parent.getSatchelStack();
            if (!satchel.isEmpty()) {
                saveToSatchelStack(satchel);
            }
        }
    }

    public void syncFromSatchelStack(ItemStack satchelStack) {
        if (satchelStack == null || satchelStack.isEmpty()) {
            this.clearContent();
            return;
        }
        ItemContainerContents contents = satchelStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        contents.copyInto(this.getItems());
    }

    public void saveToSatchelStack(ItemStack satchelStack) {
        if (satchelStack != null && !satchelStack.isEmpty()) {
            satchelStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
        }
    }

    public void removeItem(ItemStack stack) {
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            if (this.getItem(i) == stack) {
                this.setItem(i, ItemStack.EMPTY);
                return;
            }
        }
    }

    public boolean placeItemBackInInventory(ItemStack stack) {
        while (!stack.isEmpty()) {
            int slot = getSlotWithRemainingSpace(stack, this.getItems());
            if (slot == -1) {
                slot = getFreeSlot();
            }
            if (slot == -1) {
                break;
            }
            int canAccept = Math.min(stack.getMaxStackSize() - getItem(slot).getCount(), stack.getCount());
            addAt(slot, stack.split(canAccept), this.getItems());
        }
        return stack.isEmpty();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.parent != null && this.parent.canAccess();
    }

    public boolean pickup(ItemStack stack) {
        if (stack.isEmpty() || this.parent == null) {
            return false;
        }
        Player player = this.parent.getPlayer();
        if (player == null) {
            return false;
        }

        int hotbarOffset = this.parent.getHotbarOffset();
        int satchelEnd = hotbarOffset + SATCHEL_SIZE;

        List<ItemStack> virtualHotbar = new ArrayList<>(9);
        for (int i = 0; i < hotbarOffset; i++) {
            virtualHotbar.add(player.getInventory().getItem(i));
        }
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            virtualHotbar.add(this.getItem(i));
        }
        for (int i = satchelEnd; i < 9; i++) {
            virtualHotbar.add(player.getInventory().getItem(i));
        }

        boolean pickedUp = addToInventory(stack, virtualHotbar);

        // Volcar resultados de vuelta
        for (int i = 0; i < hotbarOffset; i++) {
            player.getInventory().setItem(i, virtualHotbar.get(i));
        }
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            this.setItem(i, virtualHotbar.get(hotbarOffset + i));
        }
        for (int i = satchelEnd; i < 9; i++) {
            player.getInventory().setItem(i, virtualHotbar.get(i));
        }

        if (pickedUp) {
            this.setChanged();
        }
        return pickedUp;
    }

    public boolean addToInventory(ItemStack stack, List<ItemStack> targetList) {
        int targetSlot = getSlotWithRemainingSpace(stack, targetList);
        if (targetSlot != -1) {
            addAt(targetSlot, stack, targetList);
        } else {
            for (int i = 0; i < targetList.size(); i++) {
                addAt(i, stack, targetList);
                if (stack.getCount() == 0) {
                    return true;
                }
            }
            return false;
        }

        if (stack.getCount() > 0) {
            return addToInventory(stack, targetList);
        }
        return true;
    }

    public void addAt(int slot, ItemStack incoming, List<ItemStack> targetList) {
        ItemStack existing = targetList.get(slot);
        if (existing.isEmpty()) {
            targetList.set(slot, incoming.copy());
            incoming.setCount(0);
            targetList.get(slot).setPopTime(5);
        } else if (stackCanFitMore(existing, incoming)) {
            int canAccept = Math.min(existing.getMaxStackSize() - existing.getCount(), incoming.getCount());
            incoming.shrink(canAccept);
            existing.grow(canAccept);
            existing.setPopTime(5);
        }
    }

    public int getSlotWithRemainingSpace(ItemStack stack, List<ItemStack> list) {
        int selected = getSelectedSlot();
        if (selected != -1 && selected < list.size() && stackCanFitMore(list.get(selected), stack)) {
            return selected;
        }
        for (int i = 0; i < list.size(); i++) {
            if (stackCanFitMore(list.get(i), stack)) {
                return i;
            }
        }
        return -1;
    }

    public boolean stackCanFitMore(ItemStack existing, ItemStack incoming) {
        return !existing.isEmpty()
            && ItemStack.isSameItemSameComponents(existing, incoming)
            && existing.isStackable()
            && existing.getCount() < this.getMaxStackSize(existing);
    }

    public int getFreeSlot() {
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            if (this.getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private int getSelectedSlot() {
        if (this.parent != null && this.parent.getPlayer() != null) {
            return this.parent.getPlayer().getInventory().getSelectedSlot();
        }
        return -1;
    }

    public int findSlotMatchingUnusedItem(ItemStack target) {
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()
                && ItemStack.isSameItemSameComponents(target, stack)
                && !stack.isDamaged()
                && !stack.isEnchanted()
                && !stack.has(DataComponents.CUSTOM_NAME)) {
                return i;
            }
        }
        return -1;
    }

    public int findSlotMatchingItem(ItemStack target) {
        for (int i = 0; i < SATCHEL_SIZE; i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(target, stack)) {
                return i;
            }
        }
        return -1;
    }
}
