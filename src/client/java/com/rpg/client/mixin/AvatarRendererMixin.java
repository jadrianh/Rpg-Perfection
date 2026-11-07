package com.rpg.client.mixin;

import com.rpg.client.render.artifact.ArtifactRenderData;
import com.rpg.client.render.artifact.ArtifactRenderLayer;
import com.rpg.client.render.backpack.BackpackRenderData;
import com.rpg.client.render.backpack.BackpackRenderLayer;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.BackpackItem;
import com.rpg.item.artifact.SoulLanternItem;
import com.rpg.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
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
        // 1. Linterna de Almas
        ItemStackRenderState lanternRenderState = null;
        if (avatar instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    ItemStack stack = inv.getItem(i);
                    if (!stack.isEmpty() && stack.getItem() instanceof SoulLanternItem) {
                        lanternRenderState = new ItemStackRenderState();
                        Minecraft.getInstance().getItemModelResolver().updateForLiving(
                            lanternRenderState,
                            stack,
                            ItemDisplayContext.NONE,
                            avatar instanceof LivingEntity living ? living : null
                        );
                        break;
                    }
                }
            }
        }
        state.setData(ArtifactRenderLayer.ARTIFACT_DATA_KEY, new ArtifactRenderData(lanternRenderState));

        // 2. Mochila y correas
        ItemStack backpackStack = ItemStack.EMPTY;
        if (avatar instanceof IArtifactHolder holder) {
            backpackStack = holder.rpg$getEquippedBackpack();
        }

        Identifier overrideCosmetic = null;
        boolean forceShowBackpack = false;
        Minecraft mc = Minecraft.getInstance();
        if (avatar == mc.player && mc.gui != null && mc.gui.screen() instanceof com.rpg.client.ui.backpack.BackpackCustomiseScreen customiseScreen) {
            overrideCosmetic = customiseScreen.getSelectedCosmetic();
            forceShowBackpack = true;
        }

        if (forceShowBackpack || (!backpackStack.isEmpty() && backpackStack.getItem() instanceof BackpackItem)) {
            Identifier cosmetic = overrideCosmetic != null ? overrideCosmetic : backpackStack.get(ModDataComponents.BACKPACK_COSMETIC);
            double horizDelta = avatar.getDeltaMovement().horizontalDistance();
            state.setData(BackpackRenderLayer.BACKPACK_DATA_KEY, new BackpackRenderData(
                cosmetic,
                horizDelta,
                state.walkAnimationPos,
                state.ageInTicks,
                true
            ));
            state.showCape = false;
        } else {
            state.setData(BackpackRenderLayer.BACKPACK_DATA_KEY, BackpackRenderData.EMPTY);
        }

        // 3. Ocultar capa con pechera de barril
        if (state.chestEquipment != null && state.chestEquipment.is(com.rpg.registry.ModItems.BARREL_CHESTPLATE)) {
            state.showCape = false;
        }
    }
}
