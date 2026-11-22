package com.rpg.client.mixin;

import com.rpg.client.key.BackpackKeyBinding;
import com.rpg.client.key.SatchelKeyBinding;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void rpg$handleContainerKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player instanceof IArtifactHolder holder) {
                ArtifactInventory inv = holder.rpg$getArtifactInventory();
                if (inv != null) {
                    if (inv.hasSatchel()) {
                        if (SatchelKeyBinding.TOGGLE_SATCHEL != null && SatchelKeyBinding.TOGGLE_SATCHEL.matches(event)) {
                            com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(mc.player);
                            if (data != null && data.canAccess()) {
                                boolean next = !data.isActive();
                                data.setActive(next, true);
                                ClientPlayNetworking.send(new com.rpg.network.payload.ToggleSatchelC2SPayload(next));
                                cir.setReturnValue(true);
                                return;
                            }
                        }
                    }
                    if (inv.hasBackpack()) {
                        if (BackpackKeyBinding.OPEN_BACKPACK != null && BackpackKeyBinding.OPEN_BACKPACK.matches(event)) {
                            ClientPlayNetworking.send(new Payloads.OpenEquippedBackpackPayload());
                            cir.setReturnValue(true);
                            return;
                        }
                    }
                }
            }
        }
    }
}
