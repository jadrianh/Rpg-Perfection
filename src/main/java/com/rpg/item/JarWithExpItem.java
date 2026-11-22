package com.rpg.item;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class JarWithExpItem extends Item {

    public JarWithExpItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.GLASS_BREAK,
            SoundSource.PLAYERS,
            0.9f,
            1.0f
        );

        if (!level.isClientSide()) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, Items.GLASS),
                    player.getX(),
                    player.getY() + 1.1,
                    player.getZ(),
                    14,
                    0.2,
                    0.2,
                    0.2,
                    0.05
                );
            }

            int xp = player.getRandom().nextIntBetweenInclusive(30, 50);
            player.giveExperiencePoints(xp);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
