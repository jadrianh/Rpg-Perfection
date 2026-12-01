package com.rpg.entity.goblin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Goblin bodyguard: melee sword, two skins, uses the dedicated attack animation. */
public class GoblinEntity extends AbstractGoblinEntity {

    public GoblinEntity(EntityType<? extends GoblinEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractGoblinEntity.createAttributes()
            .add(Attributes.MAX_HEALTH, 18.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D)
            .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public boolean canBeLeader() {
        return false;
    }

    @Override
    protected ItemStack createWeaponStack() {
        return new ItemStack(Items.IRON_SWORD);
    }
}
