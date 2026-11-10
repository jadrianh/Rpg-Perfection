package com.rpg.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "dropCustomDeathLoot", at = @At("TAIL"))
    private void rpg$dropIllusionerEmeralds(ServerLevel level, DamageSource damageSource, boolean recentlyHit, CallbackInfo ci) {
        if ((Object) this instanceof Illusioner illusioner) {
            int emeralds = 6 + illusioner.getRandom().nextInt(25); // 6 ~ 30 esmeraldas
            illusioner.spawnAtLocation(level, new ItemStack(Items.EMERALD, emeralds));
        }
    }
}
