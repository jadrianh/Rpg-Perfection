package com.rpg.claim.event;

import com.rpg.claim.ClaimFlags;
import com.rpg.claim.ClaimSavedData;
import com.rpg.claim.ChunkClaimData;
import com.rpg.claim.InteractionType;
import com.rpg.cooking.block.GrillBlock;
import com.rpg.dungeon.block.DungeonGatewayBlock;
import com.rpg.entity.npc.NpcEntity;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ClaimProtectionEvents {

    private ClaimProtectionEvents() {}

    public static void init() {
        // 1. Ruptura de bloques
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (world.isClientSide()) return true;
            if (player instanceof ServerPlayer serverPlayer) {
                if (!ClaimSavedData.canBuild(serverPlayer, pos)) {
                    serverPlayer.sendSystemMessage(Component.literal("§cNo tienes permiso para romper bloques en este territorio."), true);
                    return false;
                }
            }
            return true;
        });

        // 2. Colocación e interacción con bloques
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            if (ClaimSavedData.isOpAndCreative(serverPlayer)) return InteractionResult.PASS;

            BlockPos clickedPos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(clickedPos);
            ItemStack heldItem = player.getItemInHand(hand);

            // Bloquear colocación o modificación de bloques/líquidos
            if (isPlacementOrModificationItem(heldItem)) {
                BlockPos targetPos = clickedPos;
                Item item = heldItem.getItem();
                if (item instanceof BlockItem || item instanceof BucketItem || item instanceof EndCrystalItem) {
                    if (!state.canBeReplaced()) {
                        targetPos = clickedPos.relative(hitResult.getDirection());
                    }
                }
                if (!ClaimSavedData.canBuild(serverPlayer, targetPos)) {
                    serverPlayer.sendSystemMessage(Component.literal("§cNo tienes permiso para construir o modificar este territorio."), true);
                    return InteractionResult.FAIL;
                }
            }

            // Validar interacción con bloques existentes en claim
            if (ClaimSavedData.isClaimed(world, clickedPos)) {
                if (isContainerBlock(world, clickedPos, state)) {
                    if (!ClaimSavedData.canInteract(serverPlayer, clickedPos, InteractionType.CONTAINER)) {
                        serverPlayer.sendSystemMessage(Component.literal("§cLos contenedores están protegidos en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                } else if (isInteractiveBlock(state)) {
                    if (!ClaimSavedData.canInteract(serverPlayer, clickedPos, InteractionType.BLOCK)) {
                        serverPlayer.sendSystemMessage(Component.literal("§cLa interacción con este bloque está protegida en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                }
            }

            return InteractionResult.PASS;
        });

        // 3. Interacción con entidades (clic derecho)
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            if (ClaimSavedData.isOpAndCreative(serverPlayer)) return InteractionResult.PASS;

            BlockPos pos = entity.blockPosition();
            if (ClaimSavedData.isClaimed(world, pos)) {
                if (entity instanceof NpcEntity || entity instanceof AbstractVillager) {
                    if (!ClaimSavedData.canInteract(serverPlayer, pos, InteractionType.NPC)) {
                        serverPlayer.sendSystemMessage(Component.literal("§cNo tienes permiso para interactuar con NPCs en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                } else if (entity instanceof HangingEntity || entity instanceof ArmorStand) {
                    if (!ClaimSavedData.canBuild(serverPlayer, pos)) {
                        serverPlayer.sendSystemMessage(Component.literal("§cNo puedes modificar soportes o marcos de objetos en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                }
            }

            return InteractionResult.PASS;
        });

        // 4. Ataque o daño a entidades
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
            if (ClaimSavedData.isOpAndCreative(serverPlayer)) return InteractionResult.PASS;

            BlockPos pos = entity.blockPosition();
            if (ClaimSavedData.isClaimed(world, pos)) {
                if (entity instanceof Player) {
                    ChunkClaimData claim = ClaimSavedData.getClaim(world, pos);
                    if (claim != null && !claim.getFlags().allowPvp()) {
                        serverPlayer.sendSystemMessage(Component.literal("§cEl PvP está deshabilitado en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                } else if (ClaimSavedData.isProtectedEntity(entity)) {
                    if (!ClaimSavedData.canBuild(serverPlayer, pos)) {
                        serverPlayer.sendSystemMessage(Component.literal("§cNo puedes dañar entidades protegidas en este territorio."), true);
                        return InteractionResult.FAIL;
                    }
                }
            }

            return InteractionResult.PASS;
        });
    }

    private static boolean isPlacementOrModificationItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item instanceof BlockItem
            || item instanceof BucketItem
            || item instanceof FlintAndSteelItem
            || item instanceof FireChargeItem
            || item instanceof EndCrystalItem
            || item instanceof SpawnEggItem
            || item instanceof BoneMealItem
            || stack.is(ItemTags.HOES)
            || stack.is(ItemTags.SHOVELS)
            || stack.is(ItemTags.AXES);
    }

    private static boolean isContainerBlock(Level world, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block instanceof ChestBlock
            || block instanceof BarrelBlock
            || block instanceof AbstractFurnaceBlock
            || block instanceof ShulkerBoxBlock
            || block instanceof HopperBlock
            || block instanceof DispenserBlock
            || block instanceof DropperBlock
            || block instanceof BrewingStandBlock
            || block instanceof ChiseledBookShelfBlock
            || block instanceof EnderChestBlock) {
            return true;
        }
        BlockEntity be = world.getBlockEntity(pos);
        return be instanceof Container;
    }

    private static boolean isInteractiveBlock(BlockState state) {
        Block block = state.getBlock();
        return block instanceof DoorBlock
            || block instanceof TrapDoorBlock
            || block instanceof FenceGateBlock
            || block instanceof ButtonBlock
            || block instanceof LeverBlock
            || block instanceof GrillBlock
            || block instanceof DungeonGatewayBlock
            || block instanceof AnvilBlock
            || block instanceof CraftingTableBlock
            || block instanceof BellBlock
            || block instanceof NoteBlock
            || block instanceof CakeBlock
            || block instanceof RespawnAnchorBlock
            || block instanceof BedBlock;
    }
}
