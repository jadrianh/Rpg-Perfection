package com.rpg.client.mixin;

import com.rpg.client.ui.tooltip.ClientArtifactTooltipComponent;
import com.rpg.client.ui.tooltip.ClientRarityTagTooltipComponent;
import com.rpg.equipment.artifact.ArtifactTooltipData;
import com.rpg.equipment.artifact.RarityTagTooltipData;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin {

    @Inject(method = "create(Lnet/minecraft/world/inventory/tooltip/TooltipComponent;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;", at = @At("HEAD"), cancellable = true)
    private static void rpg$createArtifactTooltip(TooltipComponent visualTooltipComponent, CallbackInfoReturnable<ClientTooltipComponent> cir) {
        if (visualTooltipComponent instanceof ArtifactTooltipData data) {
            cir.setReturnValue(new ClientArtifactTooltipComponent(data));
        } else if (visualTooltipComponent instanceof RarityTagTooltipData data) {
            cir.setReturnValue(new ClientRarityTagTooltipComponent(data));
        }
    }
}
