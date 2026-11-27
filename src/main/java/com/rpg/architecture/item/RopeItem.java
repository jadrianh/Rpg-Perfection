package com.rpg.architecture.item;

import com.rpg.architecture.block.PostType;
import com.rpg.architecture.block.RopeKnotBlock;
import com.rpg.architecture.block.entity.RopeKnotBlockEntity;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class RopeItem extends BlockItem {
    public RopeItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(pos);
        Player player = context.getPlayer();

        // If player is not sneaking, check if we can tie the rope to a fence or wall
        if (player == null || !player.isShiftKeyDown()) {
            PostType postType = PostType.get(clickedState);
            if (postType != null && !(clickedState.getBlock() instanceof RopeKnotBlock)) {
                if (!level.isClientSide()) {
                    boolean waterlogged = clickedState.getFluidState().getType() == Fluids.WATER;
                    BlockState knotState = ModBlocks.ROPE_KNOT.defaultBlockState()
                        .setValue(RopeKnotBlock.POST_TYPE, postType)
                        .setValue(RopeKnotBlock.WATERLOGGED, waterlogged);

                    knotState = ModBlocks.ROPE_KNOT.makeConnections(knotState, level, pos);
                    level.setBlock(pos, knotState, Block.UPDATE_ALL);

                    if (level.getBlockEntity(pos) instanceof RopeKnotBlockEntity knotBE) {
                        knotBE.setHeldBlock(clickedState);
                    }

                    level.updateNeighborsAt(pos, ModBlocks.ROPE_KNOT);
                    level.playSound(null, pos, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

                    if (player != null && !player.isCreative()) {
                        context.getItemInHand().shrink(1);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }

        return super.useOn(context);
    }
}
