package com.rpg.cooking.menu;

import com.rpg.registry.ModMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GrillMenu extends AbstractContainerMenu {
    public static final int INGREDIENT_SLOT_0 = 0;
    public static final int INGREDIENT_SLOT_1 = 1;
    public static final int INGREDIENT_SLOT_2 = 2;
    public static final int FUEL_SLOT = 3;
    public static final int RESULT_SLOT = 4;

    private static final int INV_SLOT_START = 5;
    private static final int INV_SLOT_END = 32;
    private static final int USE_ROW_SLOT_START = 32;
    private static final int USE_ROW_SLOT_END = 41;

    private final Container container;
    private final ContainerData data;

    public GrillMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(4));
    }

    public GrillMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.GRILL_MENU, containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 4);

        this.container = container;
        this.data = data;
        container.startOpen(playerInventory.player);

        // Inputs: (30, 17), (48, 17), (66, 17)
        this.addSlot(new Slot(container, INGREDIENT_SLOT_0, 30, 17));
        this.addSlot(new Slot(container, INGREDIENT_SLOT_1, 48, 17));
        this.addSlot(new Slot(container, INGREDIENT_SLOT_2, 66, 17));

        // Fuel: (48, 53)
        this.addSlot(new Slot(container, FUEL_SLOT, 48, 53));

        // Output: (126, 35)
        this.addSlot(new Slot(container, RESULT_SLOT, 126, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Player Inventory: 3 rows of 9 at (8, 84)
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Hotbar: 9 slots at (8, 142)
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    public boolean isLit() {
        return this.data.get(0) > 0;
    }

    public float getLitProgress() {
        int litTotal = this.data.get(1);
        if (litTotal == 0) {
            litTotal = 200;
        }
        return (float) this.data.get(0) / (float) litTotal;
    }

    public float getBurnProgress() {
        int cookTime = this.data.get(2);
        int totalCookTime = this.data.get(3);
        if (totalCookTime == 0) {
            totalCookTime = 200;
        }
        return (float) cookTime / (float) totalCookTime;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            itemStack = stackInSlot.copy();

            if (index == RESULT_SLOT) {
                if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stackInSlot, itemStack);
            } else if (index < INV_SLOT_START) {
                if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(stackInSlot, INGREDIENT_SLOT_0, FUEL_SLOT + 1, false)) {
                    if (index >= INV_SLOT_START && index < USE_ROW_SLOT_START) {
                        if (!this.moveItemStackTo(stackInSlot, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (index >= USE_ROW_SLOT_START && index < USE_ROW_SLOT_END) {
                        if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, USE_ROW_SLOT_START, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stackInSlot.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stackInSlot);
        }

        return itemStack;
    }
}
