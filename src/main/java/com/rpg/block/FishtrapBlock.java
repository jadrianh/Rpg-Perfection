package com.rpg.block;

import com.rpg.block.entity.FishtrapBlockEntity;
import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class FishtrapBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape SHAPE = Block.box(1.5, 0.0, 0.5, 14.5, 12.0, 15.5);

    public FishtrapBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(STAGE, 0)
            .setValue(WATERLOGGED, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishtrapBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) {
            return null;
        }
        return blockEntityType == ModBlockEntities.FISHTRAP_BLOCK_ENTITY
            ? (lvl, pos, st, be) -> ((FishtrapBlockEntity) be).serverTick((ServerLevel) lvl, pos, st)
            : null;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FishtrapBlockEntity fishtrap)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }

        // Si el jugador pulsa Shift o Ctrl (sprint) y la trampa tiene cebo, extraer el cebo
        if ((player.isSecondaryUseActive() || player.isSprinting()) && !fishtrap.getItem(FishtrapBlockEntity.BAIT_SLOT).isEmpty()) {
            if (!level.isClientSide()) {
                extractBait(fishtrap, level, pos, player);
            }
            return InteractionResult.SUCCESS;
        }

        // Si el jugador hace clic con un Cebo
        if (FishtrapBlockEntity.isBait(stack)) {
            if (!level.isClientSide()) {
                ItemStack currentBait = fishtrap.getItem(FishtrapBlockEntity.BAIT_SLOT);
                if (currentBait.isEmpty() || ItemStack.isSameItemSameComponents(currentBait, stack)) {
                    int maxInsert = stack.getMaxStackSize() - currentBait.getCount();
                    if (maxInsert > 0) {
                        int amountToInsert = player.isSecondaryUseActive() ? 1 : Math.min(stack.getCount(), maxInsert);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(amountToInsert);
                        }
                        if (currentBait.isEmpty()) {
                            ItemStack newBait = stack.copyWithCount(amountToInsert);
                            fishtrap.setItem(FishtrapBlockEntity.BAIT_SLOT, newBait);
                        } else {
                            currentBait.grow(amountToInsert);
                        }
                        fishtrap.sync();

                        level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0F, 1.1F);
                        if (level instanceof ServerLevel sLevel) {
                            sLevel.sendParticles(ParticleTypes.BUBBLE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.05);
                        }

                        ItemStack updatedBait = fishtrap.getItem(FishtrapBlockEntity.BAIT_SLOT);
                        sendActionBarMessage(
                            player,
                            Component.translatable("message.rpg-perfection.fishtrap.action_bar.baited", updatedBait.getCount(), updatedBait.getHoverName())
                        );
                        return InteractionResult.SUCCESS;
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }

        // Si tiene capturas acumuladas y hace clic con cualquier ítem en mano, permite recogerlas
        if (fishtrap.hasCatches()) {
            if (!level.isClientSide()) {
                collectCatches(fishtrap, level, pos, player);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof FishtrapBlockEntity fishtrap)) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }

        if (!level.isClientSide()) {
            // Shift o Ctrl (sprint) con mano vacía: retirar cebo
            if (player.isSecondaryUseActive() || player.isSprinting()) {
                if (extractBait(fishtrap, level, pos, player)) {
                    return InteractionResult.SUCCESS;
                }
            }

            // Clic normal con mano vacía
            if (fishtrap.hasCatches()) {
                collectCatches(fishtrap, level, pos, player);
                return InteractionResult.SUCCESS;
            }

            // Si no hay capturas pero tiene cebo: feedback de pesca activa
            ItemStack bait = fishtrap.getItem(FishtrapBlockEntity.BAIT_SLOT);
            if (!bait.isEmpty()) {
                level.playSound(null, pos, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.8F, 1.2F);
                if (level instanceof ServerLevel sLevel) {
                    sLevel.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 4, 0.15, 0.15, 0.15, 0.05);
                }
                sendActionBarMessage(
                    player,
                    Component.translatable("message.rpg-perfection.fishtrap.action_bar.fishing", bait.getCount(), bait.getHoverName())
                );
                return InteractionResult.SUCCESS;
            }

            // Vacía sin cebo
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7F, 0.9F);
            sendActionBarMessage(
                player,
                Component.translatable("message.rpg-perfection.fishtrap.action_bar.empty")
            );
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.SUCCESS;
    }

    private void collectCatches(FishtrapBlockEntity fishtrap, Level level, BlockPos pos, Player player) {
        List<ItemStack> harvested = new ArrayList<>();
        int totalItems = 0;

        for (int i = FishtrapBlockEntity.CATCH_SLOTS_START; i < FishtrapBlockEntity.TOTAL_SLOTS; i++) {
            ItemStack stack = fishtrap.getItem(i);
            if (!stack.isEmpty()) {
                harvested.add(stack.copy());
                totalItems += stack.getCount();
                fishtrap.setItem(i, ItemStack.EMPTY);
            }
        }

        for (ItemStack item : harvested) {
            if (!player.getInventory().add(item)) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, item);
            }
        }

        fishtrap.sync();

        level.playSound(null, pos, SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.BLOCKS, 1.0F, 0.9F);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8F, 1.1F);
        if (level instanceof ServerLevel sLevel) {
            sLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.3, 0.2, 0.3, 0.1);
        }

        sendActionBarMessage(
            player,
            Component.translatable("message.rpg-perfection.fishtrap.action_bar.collected", totalItems)
        );
    }

    public static boolean extractBait(FishtrapBlockEntity fishtrap, Level level, BlockPos pos, Player player) {
        ItemStack bait = fishtrap.getItem(FishtrapBlockEntity.BAIT_SLOT);
        if (!bait.isEmpty()) {
            ItemStack extracted = bait.copy();
            fishtrap.setItem(FishtrapBlockEntity.BAIT_SLOT, ItemStack.EMPTY);
            fishtrap.sync();

            if (!player.getInventory().add(extracted)) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, extracted);
            }
            level.playSound(null, pos, SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.BLOCKS, 1.0F, 1.0F);
            sendActionBarMessage(
                player,
                Component.translatable("message.rpg-perfection.fishtrap.action_bar.bait_retrieved")
            );
            return true;
        }
        return false;
    }

    public static void sendActionBarMessage(Player player, Component component) {
        if (player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(component, true);
        } else {
            player.sendSystemMessage(component);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof FishtrapBlockEntity fishtrap) {
            Containers.dropContents(level, pos, fishtrap);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    // --- Redstone Comparator ---

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof FishtrapBlockEntity) {
            return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(be);
        }
        return 0;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
