package com.rpg.mixin;

import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.RpgItems;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class LostShaftChiselMiningMixin {

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void rpg$applyLostShaftChiselBonus(BlockState state, CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        if (!player.isCrouching() || !player.getMainHandItem().is(ItemTags.PICKAXES)
            || !(player instanceof IArtifactHolder holder)) {
            return;
        }

        ArtifactInventory inventory = holder.rpg$getArtifactInventory();
        for (int slot = 0; slot < ArtifactInventory.ARTIFACT_SLOTS; slot++) {
            ItemStack artifact = inventory.getItem(slot);
            if (artifact.is(RpgItems.LOST_SHAFT_CHISEL)) {
                cir.setReturnValue(cir.getReturnValue() * 1.15F);
                return;
            }
        }
    }
}
