package com.rpg.block;

import com.rpg.entity.boss.voras.VorasBossEntity;
import com.rpg.registry.ModEntities;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VorasCocoonBlock extends Block {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public VorasCocoonBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource random) {
        super.tick(state, serverLevel, pos, random);

        // Detectar si hay jugadores en supervivencia en un radio de 12 bloques (lógica nativa de voras_spawner)
        Player nearbyPlayer = serverLevel.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12.0, p -> !p.isSpectator());

        if (nearbyPlayer != null) {
            triggerSummon(serverLevel, pos);
        } else {
            // Re-programar el escaneo en 20 ticks (1 segundo)
            serverLevel.scheduleTick(pos, this, 20);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            triggerSummon(serverLevel, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }

    private void triggerSummon(ServerLevel serverLevel, BlockPos pos) {
        // 1. Escanear el techo para situar a Voras en altura (hasta 24 bloques arriba)
        int targetY = pos.getY() + 16;
        for (int dy = 2; dy <= 24; dy++) {
            BlockPos checkPos = pos.above(dy);
            if (!serverLevel.getBlockState(checkPos).isAir()) {
                targetY = Math.max(pos.getY() + 3, checkPos.getY() - 1);
                break;
            }
            targetY = checkPos.getY();
        }

        // 2. Invocar a Voras Boss en el techo con su cinemática nativa de caída
        VorasBossEntity voras = new VorasBossEntity(ModEntities.VORAS_BOSS, serverLevel);
        voras.snapTo(pos.getX() + 0.5, targetY, pos.getZ() + 0.5, serverLevel.getRandom().nextFloat() * 360.0F, 0.0F);
        voras.setCinematicSpawning(true);
        serverLevel.addFreshEntity(voras);

        // 3. Sonidos de eclosión y grito inicial
        serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSoundEvents.VORAS_WEBS, SoundSource.HOSTILE, 1.0F, 1.0F);
        serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSoundEvents.VORAS_SCREAM, SoundSource.HOSTILE, 1.0F, 1.0F);

        // 4. Partículas masivas de telaraña y lágrimas de obsidiana
        serverLevel.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()),
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
            120, 0.5, 0.5, 0.5, 0.15
        );
        serverLevel.sendParticles(
            ParticleTypes.FALLING_OBSIDIAN_TEAR,
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
            30, 0.4, 0.4, 0.4, 0.05
        );

        // 5. Reemplazar el capullo consumido por telarañas
        serverLevel.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
    }
}
