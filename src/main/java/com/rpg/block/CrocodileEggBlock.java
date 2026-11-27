package com.rpg.block;

import com.rpg.entity.crocodile.CrocodileEntity;
import com.rpg.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class CrocodileEggBlock extends Block implements BonemealableBlock {

    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    public static final IntegerProperty EGGS = BlockStateProperties.EGGS;

    private static final VoxelShape ONE_EGG_SHAPE = Block.box(3.0, 0.0, 3.0, 12.0, 7.0, 12.0);
    private static final VoxelShape MULTI_EGG_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);

    public CrocodileEggBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0).setValue(EGGS, 1));
    }

    public static boolean isProperHabitat(BlockGetter reader, BlockPos pos) {
        BlockState belowState = reader.getBlockState(pos);
        return belowState.is(BlockTags.SAND) 
            || belowState.is(BlockTags.MUD) 
            || belowState.is(BlockTags.DIRT) 
            || belowState.is(BlockTags.TERRACOTTA)
            || belowState.is(Blocks.CLAY)
            || belowState.is(Blocks.GRAVEL);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        this.tryTrample(level, pos, entity, 100);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (!(entity instanceof Zombie)) {
            this.tryTrample(level, pos, entity, 3);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    private void tryTrample(Level level, BlockPos pos, Entity trampler, int chance) {
        if (this.canTrample(trampler) && !level.isClientSide() && level.getRandom().nextInt(chance) == 0) {
            AABB alertArea = new AABB(pos).inflate(25.0);
            if (trampler instanceof LivingEntity livingTrampler) {
                for (CrocodileEntity croc : level.getEntitiesOfClass(CrocodileEntity.class, alertArea, c -> c.isAlive())) {
                    if (!croc.isTame() || !croc.isOwnedBy(livingTrampler)) {
                        croc.setTarget(livingTrampler);
                    }
                }
            }
            this.removeOneEgg(level, pos, level.getBlockState(pos));
        }
    }

    private void removeOneEgg(Level level, BlockPos pos, BlockState state) {
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F);
        int currentEggs = state.getValue(EGGS);
        if (currentEggs <= 1) {
            level.destroyBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(EGGS, currentEggs - 1), 2);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            level.levelEvent(2001, pos, Block.getId(state));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (isProperHabitat(level, pos.below()) && random.nextInt(3) == 0) {
            this.advanceHatchOrSpawn(state, level, pos, random);
        }
    }

    public void advanceHatchOrSpawn(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int currentHatch = state.getValue(HATCH);
        if (currentHatch < 2) {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            level.setBlock(pos, state.setValue(HATCH, currentHatch + 1), 2);
        } else {
            level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            level.removeBlock(pos, false);

            int eggCount = state.getValue(EGGS);
            Holder<Biome> biome = level.getBiome(pos);
            boolean isDesertBiome = biome.is(BiomeTags.HAS_DESERT_PYRAMID) || biome.getRegisteredName().contains("desert");

            for (int i = 0; i < eggCount; i++) {
                level.levelEvent(2001, pos, Block.getId(state));
                CrocodileEntity baby = ModEntities.CROCODILE.create(level, EntitySpawnReason.BREEDING);
                if (baby != null) {
                    baby.setAge(-24000);
                    baby.setDesert(isDesertBiome);
                    baby.snapTo(pos.getX() + 0.3 + i * 0.2, pos.getY(), pos.getZ() + 0.3, 0.0F, 0.0F);
                    level.addFreshEntity(baby);
                }
            }
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return isProperHabitat(level, pos.below());
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        this.advanceHatchOrSpawn(state, level, pos, random);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        this.removeOneEgg(level, pos, state);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().getItem() == this.asItem() && state.getValue(EGGS) < 4 || super.canBeReplaced(state, context);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState currentState = context.getLevel().getBlockState(context.getClickedPos());
        if (currentState.is(this)) {
            return currentState.setValue(EGGS, Math.min(4, currentState.getValue(EGGS) + 1));
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(EGGS) > 1 ? MULTI_EGG_SHAPE : ONE_EGG_SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH, EGGS);
    }

    private boolean canTrample(Entity trampler) {
        if (trampler instanceof CrocodileEntity || trampler instanceof Bat) {
            return false;
        }
        return trampler instanceof LivingEntity;
    }
}
