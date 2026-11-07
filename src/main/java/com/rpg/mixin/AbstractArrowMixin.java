package com.rpg.mixin;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {

    @Shadow public abstract ItemStack getWeaponItem();

    @Inject(method = "doPostHurtEffects", at = @At("RETURN"))
    private void rpg$applyVorasBowWebEffect(LivingEntity target, CallbackInfo ci) {
        ItemStack weapon = this.getWeaponItem();
        if (weapon != null && weapon.is(ModItems.VORAS_BOW)) {
            target.addEffect(new MobEffectInstance(ModEffects.WEBBED, 80, 1));
            if (target.level() != null && !target.level().isClientSide()) {
                target.level().playSound(
                    null,
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    ModSoundEvents.WEB_LAND,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
                );
            }
        }
    }
}
