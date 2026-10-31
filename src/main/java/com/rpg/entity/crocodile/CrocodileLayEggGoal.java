package com.rpg.entity.crocodile;

import com.rpg.block.CrocodileEggBlock;
import com.rpg.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class CrocodileLayEggGoal extends MoveToBlockGoal {

    private final CrocodileEntity crocodile;

    public CrocodileLayEggGoal(CrocodileEntity crocodile, double speed) {
        super(crocodile, speed, 16);
        this.crocodile = crocodile;
    }

    @Override
    public boolean canUse() {
        return this.crocodile.hasEgg() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && this.crocodile.hasEgg();
    }

    @Override
    public double acceptedDistance() {
        return this.crocodile.getBbWidth() + 0.5;
    }

    @Override
    public void tick() {
        super.tick();
        this.crocodile.setOrderedToSit(false);
        if (!this.crocodile.isInWater() && this.isReachedTarget()) {
            BlockPos targetPos = this.blockPos.above();
            Level level = this.crocodile.level();
            this.crocodile.gameEvent(GameEvent.BLOCK_PLACE);
            level.playSound(null, this.crocodile.blockPosition(), SoundEvents.TURTLE_LAY_EGG, SoundSource.BLOCKS, 0.3F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            
            BlockState eggState = ModBlocks.CROCODILE_EGG.defaultBlockState()
                .setValue(CrocodileEggBlock.EGGS, this.crocodile.getRandom().nextInt(2) + 1);
            level.setBlock(targetPos, eggState, 3);
            
            this.crocodile.setHasEgg(false);
            this.crocodile.setInLoveTime(600);
        }
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        return level.isEmptyBlock(pos.above()) && CrocodileEggBlock.isProperHabitat(level, pos);
    }
}
