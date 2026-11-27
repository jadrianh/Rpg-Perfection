package com.rpg.mixin;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.registry.ModDataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void rpg$getArtifactTooltipImage(CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        ArtifactItem artifact = ArtifactItem.of(stack);
        if (artifact != null) {
            Optional<TooltipComponent> tooltip = artifact.getTooltipImage(stack);
            if (tooltip.isPresent()) {
                cir.setReturnValue(tooltip);
            }
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void rpg$preventPlacingArtifact(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (stack.getOrDefault(ModDataComponents.IS_ARTIFACT, false)) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
