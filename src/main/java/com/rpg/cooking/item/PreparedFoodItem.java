package com.rpg.cooking.item;

import net.minecraft.core.Holder;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class PreparedFoodItem extends Item {
    public record EffectEntry(Holder<MobEffect> effect, int durationTicks, int amplifier) {}

    private final Item returnItem;
    private final List<EffectEntry> effects;

    public PreparedFoodItem(Item.Properties properties) {
        this(properties, null, List.of());
    }

    public PreparedFoodItem(Item.Properties properties, Item returnItem) {
        this(properties, returnItem, List.of());
    }

    public PreparedFoodItem(Item.Properties properties, Item returnItem, List<EffectEntry> effects) {
        super(properties);
        this.returnItem = returnItem;
        this.effects = effects;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide()) {
            for (EffectEntry entry : effects) {
                entity.addEffect(new MobEffectInstance(entry.effect(), entry.durationTicks(), entry.amplifier()));
            }
        }

        if (returnItem != null && entity instanceof Player player && !player.getAbilities().instabuild) {
            ItemStack returnStack = new ItemStack(returnItem);
            if (result.isEmpty()) {
                return returnStack;
            } else {
                if (!player.getInventory().add(returnStack)) {
                    Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), returnStack);
                }
            }
        }

        return result;
    }
}
