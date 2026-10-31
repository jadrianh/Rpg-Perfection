package com.rpg.item;

import com.rpg.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TigerFurItem extends Item {
    public TigerFurItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(stack, 200);

        if (!level.isClientSide()) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, false, true, true));
            player.addEffect(new MobEffectInstance(ModEffects.TIGERS_BLESSING, 600, 0, false, true, true));

            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.WOOL_BREAK,
                SoundSource.PLAYERS,
                1.0F,
                0.8F
            );

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    player.getX(),
                    player.getY() + 0.5,
                    player.getZ(),
                    15,
                    0.3,
                    0.5,
                    0.3,
                    0.02
                );
            }
        }

        return InteractionResult.SUCCESS;
    }
}
