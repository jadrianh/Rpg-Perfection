package com.rpg.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import com.rpg.handler.GoldAffinityHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "setItemSlot", at = @At("HEAD"), cancellable = true)
    private void rpg$setSatchelSlotIfNeeded(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        if (slot == EquipmentSlot.MAINHAND && (Object) this instanceof Player player) {
            com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(player);
            if (data != null && data.isActive() && data.isSlotInSatchel(player.getInventory().getSelectedSlot())) {
                int satchelIndex = data.convertToSatchelIndex(player.getInventory().getSelectedSlot());
                ItemStack previous = data.getSatchelInventory().getItem(satchelIndex);
                data.getSatchelInventory().setItem(satchelIndex, stack);
                player.onEquipItem(slot, previous, stack);
                ci.cancel();
            }
        }
    }

    @Inject(method = "dropCustomDeathLoot", at = @At("TAIL"))
    private void rpg$dropIllusionerEmeralds(ServerLevel level, DamageSource damageSource, boolean recentlyHit, CallbackInfo ci) {
        if (recentlyHit && (Object) this instanceof Illusioner illusioner) {
            int emeralds = 6 + illusioner.getRandom().nextInt(25); // 6 ~ 30 esmeraldas
            illusioner.spawnAtLocation(level, new ItemStack(Items.EMERALD, emeralds));
        }
    }

    @Inject(method = "getJumpPower()F", at = @At("RETURN"), cancellable = true)
    private void rpg$reduceHoneyedJumpPower(CallbackInfoReturnable<Float> cir) {
        if (((LivingEntity) (Object) this).hasEffect(com.rpg.registry.ModEffects.HONEYED)) {
            cir.setReturnValue(cir.getReturnValue() * 0.5F);
        }
    }

    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void rpg$preventHoneyedSprint(boolean sprinting, CallbackInfo ci) {
        if (sprinting && ((LivingEntity) (Object) this).hasEffect(com.rpg.registry.ModEffects.HONEYED)) {
            ci.cancel();
        }
    }

    @Inject(method = "travel", at = @At("TAIL"))
    private void rpg$handleGoldenLadderMovement(Vec3 travelVector, CallbackInfo ci) {
        GoldAffinityHandler.handleGoldenLadderMovement((LivingEntity) (Object) this);
    }

    @Inject(method = "shouldDropLoot", at = @At("RETURN"), cancellable = true)
    private void rpg$requirePlayerInterventionForMobLoot(ServerLevel level, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Mob mob
                && mob.getLastHurtByPlayerMemoryTime() <= 0
                && !(mob instanceof WitherBoss)
                && !(mob instanceof EnderDragon)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
    private void rpg$dropPreservedMobItems(ServerLevel level, DamageSource damageSource, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Mob mob
                && !mob.isBaby()
                && mob.getLastHurtByPlayerMemoryTime() <= 0
                && !(mob instanceof WitherBoss)
                && !(mob instanceof EnderDragon)
                && Boolean.TRUE.equals(level.getGameRules().get(GameRules.MOB_DROPS))) {
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                ItemStack stack = mob.getItemBySlot(slot);
                if (!stack.isEmpty() && mob.getDropChances().isPreserved(slot)) {
                    mob.spawnAtLocation(level, stack);
                    mob.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }
    }
}
