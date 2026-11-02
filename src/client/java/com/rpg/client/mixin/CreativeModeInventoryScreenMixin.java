package com.rpg.client.mixin;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.ArtifactSlot;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {

    @Inject(method = "selectTab", at = @At("RETURN"))
    private void rpg$removeArtifactSlotsFromCreative(CreativeModeTab tab, CallbackInfo ci) {
        if (tab.getType() == CreativeModeTab.Type.INVENTORY) {
            CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen) (Object) this;
            screen.getMenu().slots.removeIf(slot ->
                slot.container instanceof ArtifactInventory || slot instanceof ArtifactSlot
            );
        }
    }
}
