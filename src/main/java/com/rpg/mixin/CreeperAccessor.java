package com.rpg.mixin;

import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Creeper.class)
public interface CreeperAccessor {
    @Accessor("explosionRadius")
    void rpg$setExplosionRadius(int radius);

    @Accessor("explosionRadius")
    int rpg$getExplosionRadius();
}
