package com.rpg.inventory.backpack;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.BackpackItem;
import com.rpg.registry.ModMenuTypes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public class BackpackMenu extends AbstractContainerMenu {

    public static final int CONTAINER_SIZE = 27;
    public static final int BACKPACK_SLOT_START = 0;
    public static final int BACKPACK_SLOT_END = 27;
    public static final int INV_SLOT_START = 27;
    public static final int INV_SLOT_END = 54;
    public static final int HOTBAR_SLOT_START = 54;
    public static final int HOTBAR_SLOT_END = 63;

    private final Container backpackContainer;
    private final ContainerData data;
    private final ItemStack backpackStack;
    private final int sourceSlot; // -1 = equipado en BACK_SLOT, >= 0 = ranura en inventario del jugador

    // Constructor del lado cliente (usado por MenuType)
    public BackpackMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CONTAINER_SIZE), new SimpleContainerData(2), ItemStack.EMPTY, -1);
    }

    // Constructor del lado servidor
    public BackpackMenu(int containerId, Inventory playerInventory, ItemStack backpackStack, int sourceSlot) {
        this(
            containerId,
            playerInventory,
            createContainer(backpackStack),
            createContainerData(backpackStack, sourceSlot),
            backpackStack,
            sourceSlot
        );
    }

    public BackpackMenu(
        int containerId,
        Inventory playerInventory,
        Container backpackContainer,
        ContainerData data,
        ItemStack backpackStack,
        int sourceSlot
    ) {
        super(ModMenuTypes.BACKPACK_MENU, containerId);
        this.backpackContainer = backpackContainer;
        this.data = data;
        this.backpackStack = backpackStack;
        this.sourceSlot = sourceSlot;

        this.backpackContainer.startOpen(playerInventory.player);

        // 1. Ranuras de la Mochila (3 filas de 9 en 8, 18)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int slotIndex = col + row * 9;
                this.addSlot(new Slot(this.backpackContainer, slotIndex, 8 + col * 18, 18 + row * 18) {
                    @Override
                    public boolean isActive() {
                        return slotIndex < BackpackMenu.this.getUnlockedSlots();
                    }

                    @Override
                    public boolean isHighlightable() {
                        return slotIndex < BackpackMenu.this.getUnlockedSlots();
                    }

                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        if (slotIndex >= BackpackMenu.this.getUnlockedSlots()) {
                            return false;
                        }
                        if (stack.getItem() instanceof BackpackItem || !stack.getItem().canFitInsideContainerItems()) {
                            return false;
                        }
                        return true;
                    }

                    @Override
                    public boolean mayPickup(Player player) {
                        return slotIndex < BackpackMenu.this.getUnlockedSlots();
                    }
                });
            }
        }

        // 2. Inventario del Jugador (3 filas de 9 en 8, 84)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int invIndex = col + row * 9 + 9;
                this.addSlot(new Slot(playerInventory, invIndex, 8 + col * 18, 84 + row * 18) {
                    @Override
                    public boolean mayPickup(Player player) {
                        return invIndex != BackpackMenu.this.getSourceSlot();
                    }
                });
            }
        }

        // 3. Hotbar del Jugador (9 ranuras en 8, 142)
        for (int col = 0; col < 9; col++) {
            int hotbarIndex = col;
            this.addSlot(new Slot(playerInventory, hotbarIndex, 8 + col * 18, 142) {
                @Override
                public boolean mayPickup(Player player) {
                    return hotbarIndex != BackpackMenu.this.getSourceSlot();
                }
            });
        }

        this.addDataSlots(this.data);
    }

    private static SimpleContainer createContainer(ItemStack backpackStack) {
        SimpleContainer container = new SimpleContainer(CONTAINER_SIZE) {
            @Override
            public void setChanged() {
                super.setChanged();
                if (backpackStack != null && !backpackStack.isEmpty()) {
                    backpackStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
                }
            }
        };
        ItemContainerContents contents = backpackStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        contents.copyInto(container.getItems());
        return container;
    }

    private static ContainerData createContainerData(ItemStack backpackStack, int sourceSlot) {
        SimpleContainerData data = new SimpleContainerData(2);
        int unlocked = BackpackItem.getUnlockedSlots(backpackStack);
        data.set(0, unlocked);
        data.set(1, sourceSlot);
        return data;
    }

    public int getUnlockedSlots() {
        int slots = this.data.get(0);
        return slots > 0 ? slots : BackpackItem.MIN_SLOTS;
    }

    public int getSourceSlot() {
        return this.data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.backpackStack == null || this.backpackStack.isEmpty()) {
            return false;
        }
        if (this.sourceSlot == -1) {
            if (player instanceof IArtifactHolder holder) {
                ArtifactInventory inv = holder.rpg$getArtifactInventory();
                return inv != null && inv.getItem(ArtifactInventory.BACK_SLOT) == this.backpackStack;
            }
            return false;
        } else {
            return player.getInventory().getItem(this.sourceSlot) == this.backpackStack;
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.backpackContainer.stopOpen(player);
        if (player.level() != null && !player.level().isClientSide()) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.85F, 0.9F);
        }
    }

    @Override
    public void clicked(int slotId, int button, net.minecraft.world.inventory.ContainerInput clickType, Player player) {
        if (slotId >= BACKPACK_SLOT_START && slotId < BACKPACK_SLOT_END) {
            int slotIndex = slotId - BACKPACK_SLOT_START;
            if (slotIndex >= this.getUnlockedSlots()) {
                return; // Bloqueo estricto autoritativo en el servidor
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemStack = slotStack.copy();

            // Clic desde las ranuras de la mochila -> al inventario del jugador
            if (index < CONTAINER_SIZE) {
                if (index >= this.getUnlockedSlots()) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, HOTBAR_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
            }
            // Clic desde el inventario del jugador -> a las ranuras desbloqueadas de la mochila
            else {
                int unlocked = this.getUnlockedSlots();
                if (slotStack.getItem() instanceof BackpackItem || !slotStack.getItem().canFitInsideContainerItems()) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(slotStack, BACKPACK_SLOT_START, BACKPACK_SLOT_START + unlocked, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }
        return itemStack;
    }
}
