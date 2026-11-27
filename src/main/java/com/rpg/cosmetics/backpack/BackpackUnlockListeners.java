package com.rpg.cosmetics.backpack;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BackpackUnlockListeners {

    private BackpackUnlockListeners() {}

    public static void init() {
        // 1. Minado de bloques (100 troncos de madera para cardboard_box)
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (state.is(BlockTags.LOGS)) {
                    BackpackUnlockTracker.addProgress(serverPlayer, BackpackCosmetics.CARDBOARD_BOX, 1);
                }
            }
        });

        // 2. Interacciones con entidades
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }

            ItemStack held = player.getItemInHand(hand);

            // Panda con bambú -> bamboo_basket
            if (entity instanceof Panda && held.is(Items.BAMBOO)) {
                BackpackCosmetics.unlock(serverPlayer, BackpackCosmetics.BAMBOO_BASKET);
            }
            // Oveja con tijeras -> sheep_plush (10 esquiladas)
            else if (entity instanceof Sheep sheep && held.is(Items.SHEARS) && sheep.readyForShearing()) {
                BackpackUnlockTracker.addProgress(serverPlayer, BackpackCosmetics.SHEEP_PLUSH, 1);
            }
            // Tortuga con pasto marino -> turtle_shell
            else if (entity instanceof Turtle && held.is(Items.SEAGRASS)) {
                BackpackCosmetics.unlock(serverPlayer, BackpackCosmetics.TURTLE_SHELL);
            }
            // Piglin con oro -> piglin_pack (5 trueques)
            else if (entity instanceof Piglin piglin && !piglin.isBaby() && held.is(Items.GOLD_INGOT)) {
                BackpackUnlockTracker.addProgress(serverPlayer, BackpackCosmetics.PIGLIN_PACK, 1);
            }
            // Comerciante ambulante -> wandering_bag
            else if (entity instanceof WanderingTrader) {
                BackpackCosmetics.unlock(serverPlayer, BackpackCosmetics.WANDERING_BAG);
            }

            return InteractionResult.PASS;
        });

        // 3. Interacciones con bloques
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }

            BlockPos pos = hitResult.getBlockPos();
            BlockState state = level.getBlockState(pos);
            ItemStack held = player.getItemInHand(hand);

            // Colmena o nido con botella de vidrio al cosechar miel -> honey_jar
            if ((state.is(Blocks.BEE_NEST) || state.is(Blocks.BEEHIVE)) && held.is(Items.GLASS_BOTTLE)) {
                if (state.hasProperty(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL) && state.getValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL) >= 5) {
                    BackpackCosmetics.unlock(serverPlayer, BackpackCosmetics.HONEY_JAR);
                }
            }
            // Compostador al cosechar polvo de hueso -> trash_can (10 compostajes)
            else if (state.is(Blocks.COMPOSTER) && state.hasProperty(ComposterBlock.LEVEL)) {
                int compLevel = state.getValue(ComposterBlock.LEVEL);
                if (compLevel >= 8) {
                    BackpackUnlockTracker.addProgress(serverPlayer, BackpackCosmetics.TRASH_CAN, 1);
                }
            }
            // Cofre de tesoro enterrado -> mini_chest
            else if (state.is(Blocks.CHEST)) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof RandomizableContainerBlockEntity container) {
                    if (container.getLootTable() != null && container.getLootTable().toString().contains("buried_treasure")) {
                        BackpackCosmetics.unlock(serverPlayer, BackpackCosmetics.MINI_CHEST);
                    }
                }
            }

            return InteractionResult.PASS;
        });

        // 4. Muerte de Ender Dragon -> end_crystal
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof EnderDragon) {
                if (damageSource.getEntity() instanceof ServerPlayer player) {
                    BackpackCosmetics.unlock(player, BackpackCosmetics.END_CRYSTAL);
                } else if (entity.level().getServer() != null) {
                    for (ServerPlayer player : entity.level().getServer().getPlayerList().getPlayers()) {
                        if (player.level() == entity.level()) {
                            BackpackCosmetics.unlock(player, BackpackCosmetics.END_CRYSTAL);
                        }
                    }
                }
            }
        });
    }
}
