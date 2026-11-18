package com.rpg.item;

import com.rpg.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;

public class BloodyTearItem extends Item {

    public BloodyTearItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 16; // 16 ticks (~0.8s)
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player) {
            ServerLevel serverLevel = (ServerLevel) level;

            // 1. Elimina de inmediato los efectos soulsick y bleeding
            player.removeEffect(ModEffects.SOULSICK);
            player.removeEffect(ModEffects.BLEEDING);

            // 2. Aplica 4.0f de daño directo mágico sin matarlo (dejando mínimo 1.0f de vida)
            float currentHealth = player.getHealth();
            float safeDamage = Math.max(0.0f, currentHealth - 1.0f);
            float damageToDeal = Math.min(4.0f, safeDamage);

            if (damageToDeal > 0.0f) {
                player.hurtServer(serverLevel, player.damageSources().magic(), damageToDeal);
            }

            // Efectos audiovisuales
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.8F, 1.2F);
            serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.2, 0.2, 0.2, 0.05);

            // Consumir el ítem
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}
