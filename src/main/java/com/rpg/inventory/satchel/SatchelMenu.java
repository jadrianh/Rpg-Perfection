package com.rpg.inventory.satchel;

import com.rpg.item.BackpackItem;
import com.rpg.item.SatchelItem;
import com.rpg.registry.ModMenuTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class SatchelMenu extends AbstractContainerMenu {

    public static final int SATCHEL_SIZE = 6;
    public static final int SATCHEL_SLOT_START = 0;
    public static final int SATCHEL_SLOT_END = 6;
    public static final int INV_SLOT_START = 6;
    public static final int INV_SLOT_END = 33;
    public static final int HOTBAR_SLOT_START = 33;
    public static final int HOTBAR_SLOT_END = 42;

    private final Container satchelContainer;
    private final ItemStack satchelStack;
    private final Player player;

    // Constructor del lado cliente (registrado en ModMenuTypes)
    public SatchelMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(SATCHEL_SIZE), ItemStack.EMPTY);
    }

    // Constructor del lado servidor
    public SatchelMenu(int containerId, Inventory playerInventory, Container satchelContainer, ItemStack satchelStack) {
        super(ModMenuTypes.SATCHEL_MENU, containerId);
        this.satchelContainer = satchelContainer;
        this.satchelStack = satchelStack;
        this.player = playerInventory.player;

        this.satchelContainer.startOpen(this.player);

        // 1. Ranuras de la Bolsa (1 fila de 6 casillas centradas en X: 35 + col * 18, Y: 18)
        for (int col = 0; col < SATCHEL_SIZE; col++) {
            this.addSlot(new Slot(this.satchelContainer, col, 35 + col * 18, 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (stack.getItem() instanceof SatchelItem || stack.getItem() instanceof BackpackItem || !stack.getItem().canFitInsideContainerItems()) {
                        return false;
                    }
                    return true;
                }
            });
        }

        // 2. Inventario del Jugador (3 filas de 9 casillas en X: 8 + col * 18, Y: 50 + row * 18)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int invIndex = col + row * 9 + 9;
                this.addSlot(new Slot(playerInventory, invIndex, 8 + col * 18, 50 + row * 18));
            }
        }

        // 3. Barra de acceso rápido (Hotbar) del Jugador (9 casillas en X: 8 + col * 18, Y: 108)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 108));
        }
    }

    public ItemStack getSatchelStack() {
        return this.satchelStack;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!player.isAlive()) {
            return false;
        }
        SatchelData data = SatchelData.get(player);
        return data != null && data.canAccess();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.satchelContainer.stopOpen(player);
        if (!player.level().isClientSide()) {
            if (this.satchelStack != null && !this.satchelStack.isEmpty()) {
                if (this.satchelContainer instanceof SimpleContainer sc) {
                    this.satchelStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(sc.getItems()));
                }
            }
            SatchelData data = SatchelData.get(player);
            if (data != null) {
                data.getSatchelInventory().saveToSatchelStack(data.getSatchelStack());
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            itemStack = stackInSlot.copy();

            if (slotIndex < SATCHEL_SLOT_END) {
                // De la bolsa al inventario del jugador
                if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, HOTBAR_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Del inventario a la bolsa
                if (stackInSlot.getItem() instanceof SatchelItem || stackInSlot.getItem() instanceof BackpackItem || !stackInSlot.getItem().canFitInsideContainerItems()) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(stackInSlot, SATCHEL_SLOT_START, SATCHEL_SLOT_END, false)) {
                    return ItemStack.EMPTY;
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
