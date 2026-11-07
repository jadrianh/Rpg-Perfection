package com.rpg.client.mixin;

import com.rpg.client.state.ArtifactClientState;
import com.rpg.config.RpgConfig;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class AbstractRecipeBookScreenArtifactMixin {

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void rpg$handleArtifactPanelClick(double mouseX, double mouseY, int leftPos, int topPos, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen) {
            if (ArtifactClientState.isExpanded()) {
                int slotCount = com.rpg.inventory.artifact.ArtifactInventory.TOTAL_SLOTS;
                int panelHeight = Math.max(76, 8 + (slotCount * 18) + 8);
                // Protege el área combinada del panel lateral (topPos a topPos + panelHeight) y pestañas (topPos - 12 a topPos)
                if (mouseX >= (leftPos - 32) && mouseX < leftPos && mouseY >= (topPos - 12) && mouseY < (topPos + panelHeight)) {
                    cir.setReturnValue(false);
                }
            }
        }
    }
}
