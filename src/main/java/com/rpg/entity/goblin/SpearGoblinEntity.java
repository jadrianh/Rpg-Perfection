package com.rpg.entity.goblin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Lancer: slower, tougher and with extended melee reach. */
public class SpearGoblinEntity extends AbstractGoblinEntity {

    public SpearGoblinEntity(EntityType<? extends SpearGoblinEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 26.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.23D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    /** El alcance extra se paga con un ciclo de ataque más lento (1.5 s). */
    @Override
    protected int meleeAttackInterval() {
        return 30;
    }

    /** Alcance de lanza: ~3 bloques en lugar de los ~2 del cuerpo a cuerpo vanilla. */
    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return super.isWithinMeleeAttackRange(target) || this.distanceToSqr(target) <= 9.0D;
    }

    @Override
    protected ItemStack createWeaponStack() {
        return new ItemStack(Items.IRON_SPEAR);
    }
}
