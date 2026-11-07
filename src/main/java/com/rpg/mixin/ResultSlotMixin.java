package com.rpg.mixin;

import com.rpg.cosmetics.backpack.BackpackCosmetics;
import com.rpg.cosmetics.backpack.BackpackUnlockTracker;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {

    @Shadow @Final private Player player;

    @Inject(method = "onTake", at = @At("HEAD"))
    private void rpg$onCraftItem(Player player, ItemStack stack, CallbackInfo ci) {
        Player targetPlayer = player != null ? player : this.player;
        if (targetPlayer != null && !stack.isEmpty()) {
            Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id != null) {
                String path = id.getPath();
                if (path.contains("cogwheel") || path.contains("wheel")) {
                    BackpackUnlockTracker.addProgress(targetPlayer, BackpackCosmetics.COGWHEEL, stack.getCount());
                }
            }
        }
    }
}
