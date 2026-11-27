package com.rpg.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TableBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty LEG1 = BooleanProperty.create("table_leg1");
    public static final BooleanProperty LEG2 = BooleanProperty.create("table_leg2");
    public static final BooleanProperty LEG3 = BooleanProperty.create("table_leg3");
    public static final BooleanProperty LEG4 = BooleanProperty.create("table_leg4");
    public static final BooleanProperty UPDATE = BooleanProperty.create("update");

    protected static final VoxelShape TOP = Block.box(0, 12, 0, 16, 16, 16);
    protected static final VoxelShape LEG_1 = Block.box(12, 0, 12, 15, 12, 15);
    protected static final VoxelShape LEG_2 = Block.box(1, 0, 12, 4, 12, 15);
    protected static final VoxelShape LEG_3 = Block.box(12, 0, 1, 15, 12, 4);
    protected static final VoxelShape LEG_4 = Block.box(1, 0, 1, 4, 12, 4);
    protected static final VoxelShape[] SHAPES = new VoxelShape[] {
        TOP,
        Shapes.or(TOP, LEG_1), Shapes.or(TOP, LEG_2), Shapes.or(TOP, LEG_3), Shapes.or(TOP, LEG_4),
        Shapes.or(TOP, LEG_1, LEG_2), Shapes.or(TOP, LEG_1, LEG_3), Shapes.or(TOP, LEG_1, LEG_4),
        Shapes.or(TOP, LEG_2, LEG_3), Shapes.or(TOP, LEG_2, LEG_4), Shapes.or(TOP, LEG_3, LEG_4),
        Shapes.or(TOP, LEG_1, LEG_2, LEG_3), Shapes.or(TOP, LEG_1, LEG_2, LEG_4),
        Shapes.or(TOP, LEG_1, LEG_3, LEG_4), Shapes.or(TOP, LEG_2, LEG_3, LEG_4),
        Shapes.or(TOP, LEG_1, LEG_2, LEG_3, LEG_4)
    };

    public TableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
            .setValue(WATERLOGGED, false)
            .setValue(LEG1, true).setValue(LEG2, true).setValue(LEG3, true).setValue(LEG4, true)
            .setValue(UPDATE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WATERLOGGED, LEG1, LEG2, LEG3, LEG4, UPDATE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.getConnections(this.defaultBlockState().setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER), ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return this.getConnections(state, level, pos);
    }

    public BlockState getConnections(BlockState state, LevelReader level, BlockPos pos) {
        boolean north = this.canConnect(level.getBlockState(pos.north()));
        boolean south = this.canConnect(level.getBlockState(pos.south()));
        boolean east = this.canConnect(level.getBlockState(pos.east()));
        boolean west = this.canConnect(level.getBlockState(pos.west()));
        boolean leg1 = !north && !east || (north && east && !this.canConnect(level.getBlockState(pos.north().east())));
        boolean leg2 = !east && !south || (east && south && !this.canConnect(level.getBlockState(pos.south().east())));
        boolean leg3 = !west && !south || (west && south && !this.canConnect(level.getBlockState(pos.south().west())));
        boolean leg4 = !west && !north || (west && north && !this.canConnect(level.getBlockState(pos.north().west())));
        return state.setValue(LEG1, leg1).setValue(LEG2, leg2).setValue(LEG3, leg3).setValue(LEG4, leg4);
    }

    public boolean canConnect(BlockState state) {
        return state.getBlock() instanceof TableBlock;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Boolean l1 = state.getValue(LEG1);
        Boolean l2 = state.getValue(LEG2);
        Boolean l3 = state.getValue(LEG3);
        Boolean l4 = state.getValue(LEG4);
        int shape = 0;
        if (l2) shape = 1;
        if (l3) shape = 2;
        if (l1) shape = 3;
        if (l4) shape = 4;
        if (l2 && l3) shape = 5;
        if (l2 && l1) shape = 6;
        if (l2 && l4) shape = 7;
        if (l3 && l1) shape = 8;
        if (l3 && l4) shape = 9;
        if (l1 && l4) shape = 10;
        if (l2 && l3 && l1) shape = 11;
        if (l2 && l3 && l4) shape = 12;
        if (l2 && l1 && l4) shape = 13;
        if (l3 && l1 && l4) shape = 14;
        if (l2 && l3 && l1 && l4) shape = 15;
        return SHAPES[shape];
    }
}
