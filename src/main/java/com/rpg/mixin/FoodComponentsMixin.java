package com.rpg.mixin;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Foods.class)
public class FoodComponentsMixin {
    @Shadow @Mutable public static FoodProperties BEEF;
    @Shadow @Mutable public static FoodProperties PORKCHOP;
    @Shadow @Mutable public static FoodProperties CHICKEN;
    @Shadow @Mutable public static FoodProperties MUTTON;
    @Shadow @Mutable public static FoodProperties RABBIT;
    @Shadow @Mutable public static FoodProperties COD;
    @Shadow @Mutable public static FoodProperties SALMON;
    @Shadow @Mutable public static FoodProperties POTATO;
    @Shadow @Mutable public static FoodProperties CARROT;
    @Shadow @Mutable public static FoodProperties BEETROOT;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void modifyRawFoods(CallbackInfo ci) {
        BEEF = reduce(BEEF);
        PORKCHOP = reduce(PORKCHOP);
        CHICKEN = reduce(CHICKEN);
        MUTTON = reduce(MUTTON);
        RABBIT = reduce(RABBIT);
        COD = reduce(COD);
        SALMON = reduce(SALMON);
        POTATO = reduce(POTATO);
        CARROT = reduce(CARROT);
        BEETROOT = reduce(BEETROOT);
    }

    private static FoodProperties reduce(FoodProperties original) {
        if (original == null) {
            return null;
        }
        int newNutrition = Math.max(1, Math.round(original.nutrition() * 0.75f));
        float newSaturation = original.saturation() * 0.5f;
        return new FoodProperties(newNutrition, newSaturation, original.canAlwaysEat());
    }
}
