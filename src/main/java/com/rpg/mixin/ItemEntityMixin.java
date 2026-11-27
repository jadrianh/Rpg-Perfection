package com.rpg.mixin;

import com.rpg.economy.EmeraldBankManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import java.util.UUID;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {

    @Shadow public abstract ItemStack getItem();
    @Shadow public abstract boolean hasPickUpDelay();
    @Shadow private UUID target;

    protected ItemEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void rpg$onBankEmeraldPlayerTouch(Player player, CallbackInfo ci) {
        if (this.level().isClientSide()) return;
        if (this.entityTags().contains(com.rpg.treasure.TreasureChestLootHandler.EXCLUSIVE_DROP_TAG)
            && this.tickCount < com.rpg.treasure.TreasureChestLootHandler.EXCLUSIVE_PICKUP_LOCK_TICKS
            && (!(player instanceof ServerPlayer serverPlayer)
                || !serverPlayer.getUUID().equals(this.target))) {
            ci.cancel();
            return;
        }
        if (this.hasPickUpDelay()) return;

        if (this.entityTags().contains("bank_emerald")) {
            ItemStack stack = this.getItem();
            if (stack.is(Items.EMERALD)) {
                int count = stack.getCount();
                if (player instanceof ServerPlayer serverPlayer) {
                    EmeraldBankManager.addBalance(serverPlayer.getUUID(), count);
                    EmeraldBankManager.syncBalance(serverPlayer);

                    serverPlayer.take(this, count);
                    this.discard();

                    serverPlayer.level().playSound(
                        null,
                        serverPlayer.getX(),
                        serverPlayer.getY(),
                        serverPlayer.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS,
                        0.7F,
                        1.2F + (float) (Math.random() * 0.4)
                    );

                    long newBalance = EmeraldBankManager.getBalance(serverPlayer.getUUID());
                    serverPlayer.sendSystemMessage(
                        Component.literal("§a+" + count + " §2Emeralds §7deposited directly to bank! §8(Vault: §a" + String.format(Locale.US, "%,d", newBalance) + "§8)"),
                        true
                    );
                }
                ci.cancel();
            }
        }
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "playerTouch",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private boolean rpg$playerTouchSatchelPickup(net.minecraft.world.entity.player.Inventory inventory, ItemStack stack) {
        com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(inventory.player);
        if (data != null && data.isActive()) {
            boolean pickedInSatchel = data.getSatchelInventory().pickup(stack);
            if (pickedInSatchel) {
                return true;
            }
            return inventory.add(stack);
        } else {
            boolean added = inventory.add(stack);
            if (!added && data != null && data.canAccess()) {
                return data.getSatchelInventory().pickup(stack);
            }
            return added;
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void rpg$onBankEmeraldTick(CallbackInfo ci) {
        if (!this.level().isClientSide() && this.isAlive() && this.entityTags().contains("treasure_chest_drop")) {
            if (this.tickCount >= com.rpg.treasure.TreasureChestLootHandler.EXCLUSIVE_PICKUP_LOCK_TICKS) {
                ((ItemEntity) (Object) this).setTarget(null);
                this.removeTag("treasure_chest_drop");
            }
        }
        if (!this.level().isClientSide() && this.isAlive() && this.entityTags().contains("bank_emerald")) {
            // Tras los primeros 12 ticks de elevación, atraer suavemente hacia jugadores cercanos
            if (this.tickCount > 12) {
                Player nearest = this.level().getNearestPlayer(this, 8.0);
                if (nearest != null && !nearest.isSpectator()) {
                    Vec3 toPlayer = nearest.position().add(0, 0.8, 0).subtract(this.position());
                    double distSq = toPlayer.lengthSqr();
                    if (distSq > 0.04 && distSq < 64.0) {
                        double speed = 0.14;
                        Vec3 motion = toPlayer.normalize().scale(speed);
                        this.setDeltaMovement(this.getDeltaMovement().scale(0.82).add(motion));
                    }
                }
            }
        }
    }
}
