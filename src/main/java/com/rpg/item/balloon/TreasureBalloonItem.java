package com.rpg.item.balloon;

import com.rpg.entity.balloon.TreasureBalloonEntity;
import com.rpg.entity.balloon.TreasureBalloonRarity;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class TreasureBalloonItem extends Item {

    @Nullable
    private final TreasureBalloonRarity rarity;

    public TreasureBalloonItem(Item.Properties properties, @Nullable TreasureBalloonRarity rarity) {
        super(properties);
        this.rarity = rarity;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);

        BlockPos checkPos = player.blockPosition().above(2);
        if (!level.canSeeSky(checkPos)) {
            if (!level.isClientSide()) {
                player.sendSystemMessage(
                    Component.translatable("item.rpg-perfection.treasure_balloon.need_open_area").withStyle(ChatFormatting.RED)
                );
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            TreasureBalloonRarity spawnRarity = this.rarity != null ? this.rarity : TreasureBalloonRarity.rollRandom(serverLevel.getRandom());

            double spawnX = player.getX();
            double spawnY = player.getY() + 18.0;
            double spawnZ = player.getZ();

            TreasureBalloonEntity balloon = ModEntities.TREASURE_BALLOON.create(serverLevel, EntitySpawnReason.TRIGGERED);
            if (balloon != null) {
                balloon.setPos(spawnX, spawnY, spawnZ);
                balloon.setRarity(spawnRarity);
                balloon.setFlyDirection(serverLevel.getRandom().nextInt(4) + 1);
                serverLevel.addFreshEntity(balloon);

                serverLevel.playSound(null, player.blockPosition(), ModSoundEvents.WIND_BLOW, SoundSource.AMBIENT, 1.0F, 1.0F);
            }

            if (!player.getAbilities().instabuild) {
                heldStack.shrink(1);
            }

            return InteractionResult.SUCCESS_SERVER;
        }

        return InteractionResult.SUCCESS;
    }
}
