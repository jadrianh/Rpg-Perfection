package com.rpg.mixin;

import com.rpg.handler.GoldAffinityHandler;
import com.rpg.item.artifact.BootsOfSwiftnessItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    public AnvilMenuMixin(MenuType<?> menuType, int containerId, Inventory playerInventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slotDefinition) {
        super(menuType, containerId, playerInventory, access, slotDefinition);
    }

    @Redirect(
        method = "createResult",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V")
    )
    private void rpg$applyGoldDiscountOnCost(DataSlot slot, int value) {
        ItemStack input = this.inputSlots.getItem(0);
        ItemStack second = this.inputSlots.getItem(1);
        if (value > 0 && (GoldAffinityHandler.isGoldEquipment(input) || GoldAffinityHandler.isGoldEquipment(second))) {
            value = GoldAffinityHandler.applyAnvilGoldCost(input.isEmpty() ? second : input, value);
        }
        slot.set(value);
    }

    @Redirect(
        method = "createResult",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z", ordinal = 1)
    )
    private boolean rpg$bypassTooExpensiveForGold(Player player) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        ItemStack input = this.inputSlots.getItem(0);
        ItemStack second = this.inputSlots.getItem(1);
        return GoldAffinityHandler.isGoldEquipment(input) || GoldAffinityHandler.isGoldEquipment(second);
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void rpg$preventMendingOnBootsOfSwiftness(CallbackInfo ci) {
        ItemStack input = this.inputSlots.getItem(0);
        if (!input.isEmpty() && input.getItem() instanceof BootsOfSwiftnessItem) {
            ItemStack result = this.resultSlots.getItem(0);
            if (!result.isEmpty()) {
                ItemEnchantments enchantments = result.get(DataComponents.ENCHANTMENTS);
                if (enchantments != null) {
                    for (var entry : enchantments.entrySet()) {
                        if (entry.getKey().is(Enchantments.MENDING)) {
                            this.resultSlots.setItem(0, ItemStack.EMPTY);
                            this.broadcastChanges();
                            break;
                        }
                    }
                }
            }
        }
    }
}
