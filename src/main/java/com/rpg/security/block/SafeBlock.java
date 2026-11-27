package com.rpg.security.block;

import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import com.rpg.security.block.entity.SafeBlockEntity;
import com.rpg.security.item.KeyItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SafeBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty LOCKED = BooleanProperty.create("locked");

    protected static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public SafeBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(LOCKED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, LOCKED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack itemInHand = context.getItemInHand();
        String savedCode = itemInHand.get(ModDataComponents.KEY_CODE);
        boolean isLocked = (savedCode != null && !savedCode.isBlank());
        return this.defaultBlockState()
            .setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(OPEN, false)
            .setValue(LOCKED, isLocked);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SafeBlockEntity safeEntity) {
            String savedCode = stack.get(ModDataComponents.KEY_CODE);
            if (savedCode != null && !savedCode.isBlank()) {
                safeEntity.setKeyCode(savedCode);
                if (placer instanceof Player player) {
                    safeEntity.setOwnerUuid(player.getUUID());
                }
                level.setBlock(pos, state.setValue(LOCKED, true), Block.UPDATE_ALL);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SafeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SafeBlockEntity safeEntity)) {
            return InteractionResult.PASS;
        }

        if (stack.is(ModItems.KEY)) {
            if (!safeEntity.isLocked()) {
                // Lock safe to this key
                if (!level.isClientSide()) {
                    String password = KeyItem.getPassword(stack);
                    if (!KeyItem.isAssigned(stack)) {
                        password = KeyItem.generateUniqueCode();
                        KeyItem.setPassword(stack, password);
                    }
                    safeEntity.setKeyCode(password);
                    safeEntity.setOwnerUuid(player.getUUID());
                    level.setBlock(pos, state.setValue(LOCKED, true), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.2F);
                    player.sendOverlayMessage(Component.translatable("message.rpg-perfection.safe.bound", password).withStyle(ChatFormatting.GREEN));
                }
                return InteractionResult.SUCCESS;
            } else if (player.isShiftKeyDown() && safeEntity.hasMatchingKey(player)) {
                // Shift + click with matching key clears ownership
                if (!level.isClientSide()) {
                    safeEntity.setKeyCode(null);
                    safeEntity.setOwnerUuid(null);
                    level.setBlock(pos, state.setValue(LOCKED, false), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, 1.4F);
                    player.sendOverlayMessage(Component.translatable("message.rpg-perfection.safe.unbound").withStyle(ChatFormatting.YELLOW));
                }
                return InteractionResult.SUCCESS;
            }
        }

        return this.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SafeBlockEntity safeEntity)) {
            return InteractionResult.PASS;
        }

        if (safeEntity.isLocked() && !safeEntity.hasMatchingKey(player)) {
            if (level.isClientSide()) {
                level.playSound(player, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 0.8F);
            } else {
                player.sendOverlayMessage(Component.translatable("message.rpg-perfection.safe.locked").withStyle(ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }

        if (!level.isClientSide()) {
            player.openMenu(safeEntity);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(LOCKED)) {
            // Indestructible once bound to a key
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SafeBlockEntity safeEntity) {
            if (state.getValue(LOCKED) && !player.isCreative()) {
                return state;
            }
            if (!level.isClientSide() && !player.isCreative() && player.hasCorrectToolForDrops(state)) {
                ItemStack drop = new ItemStack(this);
                drop.applyComponents(be.collectComponents());
                safeEntity.clearContent();
                ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
