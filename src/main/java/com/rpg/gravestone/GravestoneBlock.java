package com.rpg.gravestone;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.BiConsumer;

public class GravestoneBlock extends Block implements EntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, 2);

    private static final VoxelShape SHAPE_NORTH = Block.box(0.5, 0.0, 5.0, 15.5, 18.0, 12.0);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0.5, 0.0, 4.0, 15.5, 18.0, 11.0);
    private static final VoxelShape SHAPE_EAST = Block.box(4.0, 0.0, 0.5, 11.0, 18.0, 15.5);
    private static final VoxelShape SHAPE_WEST = Block.box(5.0, 0.0, 0.5, 12.0, 18.0, 15.5);

    public GravestoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(VARIANT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, VARIANT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (facing) {
            case SOUTH -> SHAPE_SOUTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GravestoneBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        return useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (level.getBlockEntity(pos) instanceof GravestoneBlockEntity grave && player instanceof ServerPlayer serverPlayer) {
            if (grave.getOwnerUuid() != null && !player.getUUID().equals(grave.getOwnerUuid())) {
                player.sendSystemMessage(Component.literal("§cEsta lápida pertenece a §f" + grave.getOwnerName() + "§c."));
                return InteractionResult.SUCCESS;
            }

            // Reclamar las pertenencias
            grave.reclaim(serverPlayer, pos);
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);

            // Eliminar del registro de tumbas activas
            GravestoneManager.removeGrave(player.getUUID(), level.dimension().identifier().toString(), pos);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GravestoneBlockEntity grave && player instanceof ServerPlayer serverPlayer) {
            if (grave.getOwnerUuid() != null && player.getUUID().equals(grave.getOwnerUuid())) {
                grave.reclaim(serverPlayer, pos);
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
                GravestoneManager.removeGrave(player.getUUID(), level.dimension().identifier().toString(), pos);
            }
        }
        super.attack(state, level, pos, player);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof GravestoneBlockEntity grave) {
            if (player instanceof ServerPlayer serverPlayer && (grave.getOwnerUuid() == null || player.getUUID().equals(grave.getOwnerUuid()))) {
                grave.reclaim(serverPlayer, pos);
                GravestoneManager.removeGrave(player.getUUID(), level.dimension().identifier().toString(), pos);
            } else if (level instanceof ServerLevel serverLevel) {
                grave.dropAllToWorld(serverLevel, pos);
                if (grave.getOwnerUuid() != null) {
                    GravestoneManager.removeGrave(grave.getOwnerUuid(), level.dimension().identifier().toString(), pos);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
        // Inmune a destrucción por explosiones (evita que un creeper, TNT o cristal destruya la tumba al morir)
        if (level.getBlockState(pos.below()).isAir() || level.getBlockState(pos.below()).canBeReplaced()) {
            level.setBlockAndUpdate(pos.below(), Blocks.COBBLESTONE.defaultBlockState());
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }
}
