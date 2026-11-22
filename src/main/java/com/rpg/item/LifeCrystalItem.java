package com.rpg.item;

import com.rpg.RpgPerfection;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class LifeCrystalItem extends Item {
    public static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "life_crystal_health");
    public static final double HEALTH_PER_CRYSTAL = 2.0; // 1 corazón (+2 HP)
    public static final int MAX_CRYSTALS = 10; // +20 HP total
    public static final double MAX_BONUS = HEALTH_PER_CRYSTAL * MAX_CRYSTALS;

    public LifeCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) {
            return InteractionResult.FAIL;
        }

        double currentBonus = 0.0;
        if (attr.hasModifier(MODIFIER_ID)) {
            AttributeModifier existing = attr.getModifier(MODIFIER_ID);
            if (existing != null) {
                currentBonus = existing.amount();
            }
        }

        if (currentBonus >= MAX_BONUS) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(
                    Component.translatable("message.rpg-perfection.life_crystal.max"),
                    true
                );
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            double newBonus = currentBonus + HEALTH_PER_CRYSTAL;
            attr.removeModifier(MODIFIER_ID);
            attr.addPermanentModifier(new AttributeModifier(
                MODIFIER_ID,
                newBonus,
                AttributeModifier.Operation.ADD_VALUE
            ));

            player.heal((float) HEALTH_PER_CRYSTAL);

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    player.getX(),
                    player.getY() + 1.2,
                    player.getZ(),
                    10,
                    0.4,
                    0.4,
                    0.4,
                    0.1
                );
            }

            int usedCount = (int) (newBonus / HEALTH_PER_CRYSTAL);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(
                    Component.translatable("message.rpg-perfection.life_crystal.consumed", usedCount, MAX_CRYSTALS),
                    true
                );
            }

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.EVOKER_CAST_SPELL,
            SoundSource.PLAYERS,
            1.0f,
            1.3f
        );

        return InteractionResult.SUCCESS;
    }
}
