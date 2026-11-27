package com.rpg.architecture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public class CattailBlock extends DoublePlantBlock implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public CattailBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(HALF, DoubleBlockHalf.LOWER)
            .setValue(WATERLOGGED, true));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos)
            || state.is(BlockTags.DIRT)
            || state.is(BlockTags.GRASS_BLOCKS)
            || state.is(BlockTags.SAND)
            || state.is(Blocks.MUD)
            || state.is(Blocks.CLAY);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() < level.getMaxY()) {
            FluidState fluidState = level.getFluidState(pos);
            // La parte inferior DEBE colocarse dentro de un bloque de agua
            if (fluidState.getType() == Fluids.WATER) {
                BlockPos above = pos.above();
                BlockState aboveState = level.getBlockState(above);
                // La parte superior debe ser reemplazable y NO ser agua (profundidad de exactamente 1 bloque)
                if (aboveState.canBeReplaced(context) && level.getFluidState(above).isEmpty()) {
                    return this.defaultBlockState()
                        .setValue(HALF, DoubleBlockHalf.LOWER)
                        .setValue(WATERLOGGED, true);
                }
            }
        }
        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockState below = level.getBlockState(pos.below());
            // La mitad superior solo sobrevive sobre la mitad inferior sumergida y no debe estar bajo agua
            return below.is(this)
                && below.getValue(HALF) == DoubleBlockHalf.LOWER
                && below.getValue(WATERLOGGED)
                && level.getFluidState(pos).isEmpty();
        }

        // Mitad inferior (LOWER)
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!this.mayPlaceOn(belowState, level, below)) {
            return false;
        }

        // Debe estar sumergida en agua (profundidad 1)
        FluidState fluidState = level.getFluidState(pos);
        if (!state.getValue(WATERLOGGED) || fluidState.getType() != Fluids.WATER) {
            return false;
        }

        // La parte superior sobre el agua no debe estar sumergida
        FluidState aboveFluid = level.getFluidState(pos.above());
        return aboveFluid.isEmpty();
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess tickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            tickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, tickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, WATERLOGGED);
    }
}
