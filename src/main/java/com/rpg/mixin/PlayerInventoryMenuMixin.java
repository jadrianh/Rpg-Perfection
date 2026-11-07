package com.rpg.mixin;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.config.RpgConfig;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.ArtifactSlot;
import com.rpg.inventory.artifact.IArtifactHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class PlayerInventoryMenuMixin extends AbstractContainerMenu {

    protected PlayerInventoryMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rpg$injectArtifactSlots(Inventory playerInventory, boolean active, Player player, CallbackInfo ci) {
        if (player instanceof IArtifactHolder holder) {
            ArtifactInventory artifactInventory = holder.rpg$getArtifactInventory();
            int slotCount = ArtifactInventory.TOTAL_SLOTS;
            for (int i = 0; i < slotCount; i++) {
                this.addSlot(new ArtifactSlot(artifactInventory, player, i, -25, 8 + (i * 18)));
            }
        }
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void rpg$handleQuickMoveStack(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        if (slotIndex >= 46 && slotIndex < this.slots.size()) {
            Slot slot = this.slots.get(slotIndex);
            if (slot.hasItem()) {
                ItemStack stack = slot.getItem();
                ItemStack copy = stack.copy();
                if (!this.moveItemStackTo(stack, 9, 45, false)) {
                    cir.setReturnValue(ItemStack.EMPTY);
                    return;
                }
                if (stack.isEmpty()) {
                    slot.setByPlayer(ItemStack.EMPTY, copy);
                } else {
                    slot.setChanged();
                }
                if (stack.getCount() == copy.getCount()) {
                    cir.setReturnValue(ItemStack.EMPTY);
                    return;
                }
                slot.onTake(player, copy);
                cir.setReturnValue(copy);
            }
        } else if (slotIndex >= 9 && slotIndex <= 45) {
            Slot slot = this.slots.get(slotIndex);
            if (slot.hasItem() && slot.getItem().getItem() instanceof ArtifactItem) {
                ItemStack stack = slot.getItem();
                ItemStack copy = stack.copy();
                int artifactStart = 46;
                int artifactEnd = this.slots.size();
                if (artifactEnd > artifactStart && this.moveItemStackTo(stack, artifactStart, artifactEnd, false)) {
                    if (stack.isEmpty()) {
                        slot.setByPlayer(ItemStack.EMPTY, copy);
                    } else {
                        slot.setChanged();
                    }
                    if (stack.getCount() == copy.getCount()) {
                        cir.setReturnValue(ItemStack.EMPTY);
                        return;
                    }
                    slot.onTake(player, copy);
                    cir.setReturnValue(copy);
                }
            }
        }
    }
}
