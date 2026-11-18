package com.rpg.client.render.architecture;

import com.rpg.architecture.block.entity.BookPileBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class BookPileRenderState extends BlockEntityRenderState {
    public boolean horizontal = false;
    public Direction facing = Direction.NORTH;
    public int bookCount = 1;
    public BlockPos pos = BlockPos.ZERO;
    public int lightCoordinates = 0;
    public final BookPileBlockEntity.BookVisualData[] books = new BookPileBlockEntity.BookVisualData[4];
}
