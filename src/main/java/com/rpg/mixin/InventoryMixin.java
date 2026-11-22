package com.rpg.mixin;

import com.rpg.inventory.satchel.SatchelData;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(Inventory.class)
public abstract class InventoryMixin implements Container {

    @Shadow
    @Final
    public Player player;

    @Shadow
    private int selected;

    @Shadow
    @Final
    private NonNullList<ItemStack> items;

    @Shadow
    public abstract int getSuitableHotbarSlot();

    @Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
    private void rpg$getSatchelItem(int slot, CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(slot)) {
            int satchelIndex = data.convertToSatchelIndex(slot);
            cir.setReturnValue(data.getSatchelInventory().getItem(satchelIndex));
        }
    }

    @Inject(method = "setItem", at = @At("HEAD"), cancellable = true)
    private void rpg$setSatchelItem(int slot, ItemStack stack, CallbackInfo ci) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(slot)) {
            int satchelIndex = data.convertToSatchelIndex(slot);
            data.getSatchelInventory().setItem(satchelIndex, stack);
            ci.cancel();
        }
    }

    @Inject(method = "removeItem(II)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private void rpg$removeSatchelItem(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(slot)) {
            int satchelIndex = data.convertToSatchelIndex(slot);
            cir.setReturnValue(data.getSatchelInventory().removeItem(satchelIndex, amount));
        }
    }

    @Inject(method = "removeItemNoUpdate", at = @At("HEAD"), cancellable = true)
    private void rpg$removeSatchelItemNoUpdate(int slot, CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(slot)) {
            int satchelIndex = data.convertToSatchelIndex(slot);
            cir.setReturnValue(data.getSatchelInventory().removeItemNoUpdate(satchelIndex));
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(slot)) {
            if (stack.getItem() instanceof com.rpg.item.SatchelItem || stack.getItem() instanceof com.rpg.item.BackpackItem || !stack.getItem().canFitInsideContainerItems()) {
                return false;
            }
        }
        return true;
    }

    @Inject(method = "getSelectedItem", at = @At("RETURN"), cancellable = true)
    private void rpg$getSelectedItem(CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(this.selected)) {
            int satchelIndex = data.convertToSatchelIndex(this.selected);
            cir.setReturnValue(data.getSatchelInventory().getItem(satchelIndex));
        }
    }

    @Inject(method = "setSelectedItem", at = @At("HEAD"), cancellable = true)
    private void rpg$setSelectedItem(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(this.selected)) {
            int satchelIndex = data.convertToSatchelIndex(this.selected);
            ItemStack previous = data.getSatchelInventory().getItem(satchelIndex);
            data.getSatchelInventory().setItem(satchelIndex, stack);
            cir.setReturnValue(previous);
        }
    }

    @Inject(method = "placeItemBackInInventory(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)V", at = @At("HEAD"), cancellable = true)
    private void rpg$placeItemBackInInventory(ItemStack stack, boolean update, net.minecraft.util.Prediction prediction, CallbackInfo ci) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.canAccess()) {
            if (data.isActive() || !update) {
                boolean added = data.getSatchelInventory().placeItemBackInInventory(stack);
                if (added) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "removeFromSelected", at = @At("HEAD"), cancellable = true)
    private void rpg$removeFromSelected(boolean fullStack, CallbackInfoReturnable<ItemStack> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive() && data.isSlotInSatchel(this.selected)) {
            int satchelIndex = data.convertToSatchelIndex(this.selected);
            ItemStack satchelItem = data.getSatchelInventory().getItem(satchelIndex);
            if (satchelItem.isEmpty()) {
                cir.setReturnValue(ItemStack.EMPTY);
            } else {
                cir.setReturnValue(data.getSatchelInventory().removeItem(satchelIndex, fullStack ? satchelItem.getCount() : 1));
            }
        }
    }

    @Inject(method = "clearOrCountMatchingItems", at = @At("RETURN"), cancellable = true)
    private void rpg$clearOrCountMatchingItems(Predicate<ItemStack> predicate, boolean dryRun, int maxCount, Container container, CallbackInfoReturnable<Integer> cir) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.canAccess()) {
            int currentCount = cir.getReturnValue();
            int remaining = maxCount - currentCount;
            if (remaining > 0 || maxCount == 0) {
                int satchelCount = ContainerHelper.clearOrCountMatchingItems(data.getSatchelInventory(), predicate, remaining, dryRun);
                cir.setReturnValue(currentCount + satchelCount);
            }
        }
    }

    @Inject(method = "removeItem(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void rpg$removeItem(ItemStack stack, CallbackInfo ci) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.canAccess()) {
            data.getSatchelInventory().removeItem(stack);
        }
    }

    @Inject(method = "pickSlot", at = @At("HEAD"), cancellable = true)
    private void rpg$putIntoSatchelIfActive(int slot, CallbackInfo ci) {
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive()) {
            var satchelInventory = data.getSatchelInventory();
            int inventorySuitable = this.getSuitableHotbarSlot();
            int satchelSuitable = satchelInventory.getFreeSlot();
            if (!data.isSlotInSatchel(inventorySuitable)) {
                if (satchelSuitable != -1 && inventorySuitable >= (satchelSuitable + data.getHotbarOffset())) {
                    return;
                }
            }
            if (satchelSuitable == -1 && inventorySuitable != -1 && !data.isSlotInSatchel(inventorySuitable)) {
                return;
            }
            if (satchelSuitable != -1) {
                this.selected = satchelSuitable + data.getHotbarOffset();
            }
            int satchelIndex = data.convertToSatchelIndex(this.selected);
            ItemStack held = satchelInventory.getItem(satchelIndex);
            satchelInventory.setItem(satchelIndex, this.items.get(slot));
            this.items.set(slot, held);
            ci.cancel();
        }
    }
}
