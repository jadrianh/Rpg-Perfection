package com.rpg.mixin;

import com.rpg.inventory.satchel.SatchelData;
import com.rpg.network.payload.SatchelStatusS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "tryPickItem", at = @At("HEAD"), cancellable = true)
    private void rpg$pickFromSatchel(ItemStack itemStack, CallbackInfo ci) {
        if (this.player == null) {
            return;
        }
        SatchelData data = SatchelData.get(this.player);
        if (data == null || !data.canAccess()) {
            return;
        }

        Inventory inventory = this.player.getInventory();
        int invSlot = inventory.findSlotMatchingItem(itemStack);

        if (!this.player.hasInfiniteMaterials()) {
            int satchelSlot = data.getSatchelInventory().findSlotMatchingItem(itemStack);
            if (satchelSlot != -1) {
                if (invSlot != -1 && Inventory.isHotbarSlot(invSlot) && invSlot < (satchelSlot + data.getHotbarOffset())) {
                    return;
                }

                int targetHotbarSlot = satchelSlot + data.getHotbarOffset();
                inventory.setSelectedSlot(targetHotbarSlot);

                if (!data.isActive()) {
                    data.setActive(true, true);
                    ServerPlayNetworking.send(this.player, new SatchelStatusS2CPayload(true, data.getHotbarOffset()));
                }

                this.player.connection.send(new ClientboundSetHeldSlotPacket(inventory.getSelectedSlot()));
                this.player.inventoryMenu.broadcastChanges();
                ci.cancel();
            }
        }
    }

    @Inject(method = "tryPickItem", at = @At("RETURN"))
    private void rpg$deselectSatchelIfNeeded(ItemStack itemStack, CallbackInfo ci) {
        if (this.player == null) {
            return;
        }
        SatchelData data = SatchelData.get(this.player);
        if (data != null && data.isActive()) {
            Inventory inventory = this.player.getInventory();
            if (!data.isSlotInSatchel(inventory.getSelectedSlot())) {
                data.setActive(false, true);
                ServerPlayNetworking.send(this.player, new SatchelStatusS2CPayload(false, data.getHotbarOffset()));
            }
        }
    }
}
