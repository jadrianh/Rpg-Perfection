package com.rpg.client.mixin;

import com.rpg.client.render.artifact.ArtifactRenderData;
import com.rpg.client.render.artifact.ArtifactRenderLayer;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.artifact.SoulLanternItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("RETURN"))
    private void rpg$extractArtifactRenderState(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        if (avatar instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                ItemStack lanternStack = ItemStack.EMPTY;
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    ItemStack stack = inv.getItem(i);
                    if (!stack.isEmpty() && stack.getItem() instanceof SoulLanternItem) {
                        lanternStack = stack;
                        break;
                    }
                }
                if (!lanternStack.isEmpty()) {
                    ItemStackRenderState lanternRenderState = new ItemStackRenderState();
                    Minecraft.getInstance().getItemModelResolver().updateForLiving(
                        lanternRenderState,
                        lanternStack,
                        ItemDisplayContext.NONE,
                        avatar instanceof LivingEntity living ? living : null
                    );
                    state.setData(ArtifactRenderLayer.ARTIFACT_DATA_KEY, new ArtifactRenderData(lanternRenderState));
                    return;
                }
            }
        }
        state.setData(ArtifactRenderLayer.ARTIFACT_DATA_KEY, new ArtifactRenderData(null));
    }
}
