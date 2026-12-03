package com.rpg.treasure;

import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import com.rpg.treasure.network.TreasureChestOpenPayload;
import com.rpg.treasure.world.TreasureChestSpawnManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Handler desacoplado para la apertura instanciada de cofres de tesoro y protección antirobo.
 */
public final class TreasureChestLootHandler {

    public static final String EXCLUSIVE_DROP_TAG = "treasure_chest_drop";
    public static final int EXCLUSIVE_PICKUP_LOCK_TICKS = 100;

    private TreasureChestLootHandler() {
    }

    public static InteractionResult handleOpen(
        ServerLevel level,
        BlockPos pos,
        BlockState state,
        ServerPlayer player,
        TreasureChestBlockEntity chest
    ) {
        long gameTime = level.getGameTime();
        if (chest.isExpired(gameTime)) {
            TreasureChestSpawnManager.expireChestNow(level, pos, state);
            player.sendSystemMessage(
                Component.translatable("message.rpg-perfection.treasure_chest.expired").withStyle(ChatFormatting.GRAY),
                true
            );
            return InteractionResult.CONSUME;
        }

        if (chest.hasPlayerOpened(player.getUUID())) {
            player.sendSystemMessage(
                Component.translatable("message.rpg-perfection.treasure_chest.already_opened").withStyle(ChatFormatting.YELLOW),
                true
            );
            return InteractionResult.CONSUME;
        }

        TreasureChestVariant variant = state.getValue(TreasureChestBlock.VARIANT);
        chest.markPlayerOpened(player.getUUID());
        ServerPlayNetworking.send(player, new TreasureChestOpenPayload(pos, variant));

        ResourceKey<LootTable> lootTableKey = chest.getEffectiveLootTable(variant, level.getBiome(pos));
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(lootTableKey);
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withLuck(player.getLuck())
            .create(LootContextParamSets.CHEST);

        List<ItemStack> generatedItems = lootTable.getRandomItems(params);
        boolean anyOverflow = false;

        for (ItemStack rawStack : generatedItems) {
            if (rawStack.isEmpty()) {
                continue;
            }
            ItemStack toInsert = rawStack.copy();
            boolean fullyAdded = player.getInventory().add(toInsert);
            if (!fullyAdded && !toInsert.isEmpty()) {
                anyOverflow = true;
                spawnExclusiveDrop(level, pos, player, toInsert);
            }
        }

        player.inventoryMenu.broadcastChanges();
        player.awardStat(Stats.CUSTOM.get(Stats.OPEN_CHEST));

        playOpenEffects(level, pos, variant);
        if (anyOverflow) {
            player.sendSystemMessage(
                Component.translatable("message.rpg-perfection.treasure_chest.inventory_full").withStyle(ChatFormatting.GOLD),
                true
            );
        }

        return InteractionResult.CONSUME;
    }

    private static void spawnExclusiveDrop(ServerLevel level, BlockPos pos, ServerPlayer owner, ItemStack stack) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.85;
        double z = pos.getZ() + 0.5;
        ItemEntity drop = new ItemEntity(level, x, y, z, stack);
        double vx = (level.getRandom().nextDouble() - 0.5) * 0.16;
        double vy = 0.24 + level.getRandom().nextDouble() * 0.08;
        double vz = (level.getRandom().nextDouble() - 0.5) * 0.16;
        drop.setDeltaMovement(vx, vy, vz);
        drop.setTarget(owner.getUUID());
        drop.addTag(EXCLUSIVE_DROP_TAG);
        drop.setPickUpDelay(10);
        level.addFreshEntity(drop);
    }

    private static void playOpenEffects(ServerLevel level, BlockPos pos, TreasureChestVariant variant) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.7;
        double cz = pos.getZ() + 0.5;

        level.playSound(null, cx, cy, cz, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.8F, 0.95F + level.getRandom().nextFloat() * 0.15F);

        switch (variant) {
            case WOODEN -> level.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 12, 0.35, 0.25, 0.35, 0.05);
            case FANCY -> {
                level.playSound(null, cx, cy, cz, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.15F);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, cy, cz, 18, 0.45, 0.35, 0.45, 0.04);
                level.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.2, cz, 10, 0.3, 0.3, 0.3, 0.04);
            }
            case OBSIDIAN -> {
                level.playSound(null, cx, cy, cz, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.65F, 1.35F);
                level.sendParticles(ParticleTypes.PORTAL, cx, cy + 0.2, cz, 26, 0.5, 0.4, 0.5, 0.15);
                level.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.25, cz, 14, 0.35, 0.35, 0.35, 0.06);
            }
        }
    }
}
