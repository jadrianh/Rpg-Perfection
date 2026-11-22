package com.rpg.client.mixin;

import com.rpg.handler.GoldAffinityHandler;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {

    public AnvilScreenMixin(AnvilMenu menu, Inventory playerInventory, Component title, Identifier menuResource) {
        super(menu, playerInventory, title, menuResource);
    }

    @Redirect(
        method = "extractLabels",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasInfiniteMaterials()Z")
    )
    private boolean rpg$bypassTooExpensiveClient(LocalPlayer player) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        ItemStack input = this.menu.getSlot(0).getItem();
        ItemStack second = this.menu.getSlot(1).getItem();
        return GoldAffinityHandler.isGoldEquipment(input) || GoldAffinityHandler.isGoldEquipment(second);
    }
}
