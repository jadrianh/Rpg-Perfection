package com.rpg.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityInvulnerableAccessor {
    @Accessor("invulnerableTime")
    void rpg$setInvulnerableTime(int ticks);
}
