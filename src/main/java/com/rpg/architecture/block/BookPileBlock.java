package com.rpg.architecture.block;

import com.rpg.architecture.block.entity.BookPileBlockEntity;
import com.rpg.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BookPileBlock extends Block implements SimpleWaterloggedBlock, EntityBlock {
    public static final IntegerProperty BOOKS = IntegerProperty.create("books", 1, 4);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape SHAPE_1 = Block.box(3.0, 0.0, 3.0, 13.0, 4.0, 13.0);
    protected static final VoxelShape SHAPE_2 = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);
    protected static final VoxelShape SHAPE_3 = Block.box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0);
    protected static final VoxelShape SHAPE_4 = Block.box(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    public BookPileBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(BOOKS, 1)
            .setValue(WATERLOGGED, false));
    }

    public static boolean isBook(ItemStack stack) {
        return stack.is(Items.BOOK)
            || stack.is(Items.ENCHANTED_BOOK)
            || stack.is(Items.WRITABLE_BOOK)
            || stack.is(Items.WRITTEN_BOOK)
            || stack.is(ModItems.BOOK_PILE);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BOOKS, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(BOOKS)) {
            case 2 -> SHAPE_2;
            case 3 -> SHAPE_3;
            case 4 -> SHAPE_4;
            default -> SHAPE_1;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        BlockState current = level.getBlockState(pos);
        if (current.is(this)) {
            return current.setValue(BOOKS, Math.min(4, current.getValue(BOOKS) + 1));
        }
        FluidState fluidState = level.getFluidState(pos);
        return this.defaultBlockState()
            .setValue(BOOKS, 1)
            .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof BookPileBlockEntity tile) {
            int count = state.getValue(BOOKS);
            if (tile.getItem(0).isEmpty()) {
                if (stack.is(ModItems.BOOK_PILE)) {
                    for (int i = 0; i < count; i++) {
                        tile.setItem(i, new ItemStack(Items.BOOK));
                    }
                } else {
                    tile.setItem(0, stack.copyWithCount(1));
                }
            }
        }
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.isSecondaryUseActive() && isBook(context.getItemInHand()) && state.getValue(BOOKS) < 4) {
            return true;
        }
        return super.canBeReplaced(state, context);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BookPileBlockEntity(pos, state);
    }

    protected int getBookIndex(BlockState state, BlockPos pos, Vec3 location) {
        double f = 5.0 * (location.y - pos.getY()) / SHAPE_4.bounds().getYsize();
        return Mth.clamp((int) f, 0, state.getValue(BOOKS) - 1);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (isBook(stack)) {
            int current = state.getValue(BOOKS);
            if (current < 4) {
                if (!level.isClientSide()) {
                    ItemStack toInsert = player.isCreative() ? stack.copyWithCount(1) : stack.split(1);
                    if (toInsert.is(ModItems.BOOK_PILE)) {
                        toInsert = new ItemStack(Items.BOOK);
                    }
                    if (level.getBlockEntity(pos) instanceof BookPileBlockEntity tile) {
                        tile.setItem(current, toInsert);
                    }
                    level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_INSERT, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.setBlock(pos, state.setValue(BOOKS, current + 1), Block.UPDATE_ALL);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            int current = state.getValue(BOOKS);
            int index = getBookIndex(state, pos, hitResult.getLocation());
            if (level.getBlockEntity(pos) instanceof BookPileBlockEntity tile) {
                ItemStack dropped = tile.removeItem(index, 1);
                if (dropped.isEmpty()) {
                    dropped = new ItemStack(Items.BOOK);
                }
                tile.consolidate();
                level.playSound(null, pos, SoundEvents.CHISELED_BOOKSHELF_PICKUP, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!player.getInventory().add(dropped)) {
                    popResource(level, pos, dropped);
                }
                if (current > 1) {
                    level.setBlock(pos, state.setValue(BOOKS, current - 1), Block.UPDATE_ALL);
                } else {
                    level.removeBlock(pos, false);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof BookPileBlockEntity tile) {
            Containers.dropContents(level, pos, tile);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (random.nextInt(16) == 0 && level.getBlockState(pos.offset(offset)).is(Blocks.ENCHANTING_TABLE)) {
                level.addParticle(
                    ParticleTypes.ENCHANT,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5 + (state.getValue(BOOKS) * 0.2),
                    pos.getZ() + 0.5,
                    offset.getX() + random.nextFloat() - 0.5,
                    offset.getY() - random.nextFloat() - 1.0,
                    offset.getZ() + random.nextFloat() - 0.5
                );
            }
        }
    }
}
