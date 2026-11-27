package com.rpg.entity.spider;

import com.rpg.registry.ModEffects;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class SpiderWebProjectileEntity extends AbstractArrow {

    public SpiderWebProjectileEntity(EntityType<? extends SpiderWebProjectileEntity> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public SpiderWebProjectileEntity(Level level, LivingEntity owner) {
        super(ModEntities.SPIDER_WEB_PROJECTILE, owner, level, ItemStack.EMPTY, null);
        this.pickup = Pickup.DISALLOWED;
        this.setPos(owner.getX(), owner.getEyeY() - 0.2, owner.getZ());
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.EMPTY;
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        Level level = this.level();

        level.playSound(
            null,
            this.getX(),
            this.getY(),
            this.getZ(),
            ModSoundEvents.WEB_LAND,
            SoundSource.HOSTILE,
            0.8F,
            1.0F
        );

        if (!level.isClientSide()) {
            BlockPos targetPos = hitResult.getBlockPos().relative(hitResult.getDirection());
            if (level.getBlockState(targetPos).canBeReplaced()) {
                SpiderWebEntity web = new SpiderWebEntity(level, targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5);
                web.setOwner(this.getOwner());
                level.addFreshEntity(web);
            }
        }

        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Level level = this.level();

        level.playSound(
            null,
            this.getX(),
            this.getY(),
            this.getZ(),
            ModSoundEvents.WEB_LAND,
            SoundSource.HOSTILE,
            0.8F,
            1.0F
        );

        if (!level.isClientSide() && hitResult.getEntity() instanceof LivingEntity living && !(living instanceof Spider)) {
            living.addEffect(new MobEffectInstance(ModEffects.WEBBED, 100, 0));
            SpiderWebEntity web = new SpiderWebEntity(level, living.getX(), living.getY(), living.getZ());
            web.setOwner(this.getOwner());
            level.addFreshEntity(web);
        }

        this.discard();
    }
}
