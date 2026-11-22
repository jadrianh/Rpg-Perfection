package com.rpg.item.bucket;

import com.rpg.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class GoldBucketItem extends Item {

    public static final double BONUS_REACH = 1.5D;

    public GoldBucketItem(Properties properties) {
        super(properties);
    }

    public static GoldBucketContents getContents(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.GOLD_BUCKET_CONTENTS, GoldBucketContents.EMPTY);
    }

    public static void setContents(ItemStack stack, GoldBucketContents contents) {
        if (contents == null || contents.isEmpty()) {
            stack.remove(ModDataComponents.GOLD_BUCKET_CONTENTS);
        } else {
            stack.set(ModDataComponents.GOLD_BUCKET_CONTENTS, contents);
        }
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof AbstractCow cow && !cow.isBaby()) {
            GoldBucketContents contents = getContents(stack);
            if ((contents.isEmpty() || contents.fluid() == GoldBucketContents.FluidType.MILK) && !contents.isFull()) {
                player.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
                if (!player.level().isClientSide()) {
                    int nextCharges = contents.isEmpty() ? 1 : contents.charges() + 1;
                    setContents(stack, new GoldBucketContents(GoldBucketContents.FluidType.MILK, nextCharges));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        GoldBucketContents contents = getContents(stack);

        // Si contiene leche y el jugador quiere beber
        if (contents.fluid() == GoldBucketContents.FluidType.MILK && contents.charges() > 0) {
            if (!level.isClientSide()) {
                player.removeAllEffects();
            }
            int remaining = contents.charges() - 1;
            setContents(stack, remaining <= 0 ? GoldBucketContents.EMPTY : new GoldBucketContents(GoldBucketContents.FluidType.MILK, remaining));
            player.playSound(SoundEvents.GENERIC_DRINK.value(), 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }

        ClipContext.Fluid fluidMode = (!contents.isFull() && !player.isShiftKeyDown())
            ? ClipContext.Fluid.SOURCE_ONLY
            : ClipContext.Fluid.NONE;

        BlockHitResult hitResult = getPlayerPOVHitResultWithBonusReach(level, player, fluidMode, BONUS_REACH);

        if (hitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        }

        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hitResult.getBlockPos();
        Direction direction = hitResult.getDirection();

        if (!level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }

        BlockState state = level.getBlockState(pos);

        // 1. RECOLECCIÓN DE FLUIDO / NIEVE EN POLVO
        if (!player.isShiftKeyDown() && (contents.isEmpty() || (!contents.isFull() && canPickupMatching(state, contents.fluid())))) {
            if (player.mayUseItemAt(pos, direction, stack) && state.getBlock() instanceof BucketPickup bucketPickup) {
                GoldBucketContents.FluidType pickedType = detectFluidType(state);
                if (pickedType != GoldBucketContents.FluidType.EMPTY && (contents.isEmpty() || contents.fluid() == pickedType)) {
                    ItemStack pickedStack = bucketPickup.pickupBlock(player, level, pos, state);
                    if (!pickedStack.isEmpty()) {
                        SoundEvent sound = bucketPickup.getPickupSound().orElse(getDefaultPickupSound(pickedType));
                        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                        int newCharges = contents.isEmpty() ? 1 : contents.charges() + 1;
                        setContents(stack, new GoldBucketContents(pickedType, newCharges));
                        return InteractionResult.SUCCESS;
                    }
                }
            }
        }

        // 2. COLOCACIÓN DE FLUIDO / NIEVE EN POLVO
        if (!contents.isEmpty() && contents.fluid() != GoldBucketContents.FluidType.MILK) {
            boolean placed = placeFluidOrBlock(level, player, pos, hitResult, contents.fluid(), stack);
            if (placed) {
                int remaining = contents.charges() - 1;
                setContents(stack, remaining <= 0 ? GoldBucketContents.EMPTY : new GoldBucketContents(contents.fluid(), remaining));
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.FAIL;
    }

    private boolean canPickupMatching(BlockState state, GoldBucketContents.FluidType type) {
        return detectFluidType(state) == type;
    }

    private GoldBucketContents.FluidType detectFluidType(BlockState state) {
        if (state.is(Blocks.POWDER_SNOW)) {
            return GoldBucketContents.FluidType.POWDER_SNOW;
        }
        if (state.getFluidState().is(FluidTags.WATER) && state.getFluidState().isSource()) {
            return GoldBucketContents.FluidType.WATER;
        }
        if (state.getBlock() instanceof LiquidBlockContainer && state.getFluidState().is(FluidTags.WATER)) {
            return GoldBucketContents.FluidType.WATER;
        }
        if (state.getFluidState().is(FluidTags.LAVA) && state.getFluidState().isSource()) {
            return GoldBucketContents.FluidType.LAVA;
        }
        return GoldBucketContents.FluidType.EMPTY;
    }

    private SoundEvent getDefaultPickupSound(GoldBucketContents.FluidType type) {
        return switch (type) {
            case LAVA -> SoundEvents.BUCKET_FILL_LAVA;
            case POWDER_SNOW -> SoundEvents.BUCKET_FILL_POWDER_SNOW;
            default -> SoundEvents.BUCKET_FILL;
        };
    }

    private boolean placeFluidOrBlock(Level level, Player player, BlockPos clickedPos, BlockHitResult hitResult, GoldBucketContents.FluidType type, ItemStack stack) {
        BlockState clickedState = level.getBlockState(clickedPos);
        BlockPos targetPos;

        if (type == GoldBucketContents.FluidType.WATER && clickedState.getBlock() instanceof LiquidBlockContainer container) {
            if (container.canPlaceLiquid(player, level, clickedPos, clickedState, Fluids.WATER)) {
                if (!player.mayUseItemAt(clickedPos, hitResult.getDirection(), stack)) {
                    return false;
                }
                if (!level.isClientSide()) {
                    container.placeLiquid(level, clickedPos, clickedState, Fluids.WATER.getSource(false));
                }
                level.playSound(player, clickedPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                return true;
            }
        }

        Fluid fluidToPlace = (type == GoldBucketContents.FluidType.WATER) ? Fluids.WATER : (type == GoldBucketContents.FluidType.LAVA ? Fluids.LAVA : Fluids.EMPTY);

        if (clickedState.canBeReplaced(fluidToPlace)) {
            targetPos = clickedPos;
        } else {
            targetPos = clickedPos.relative(hitResult.getDirection());
        }

        if (!player.mayUseItemAt(targetPos, hitResult.getDirection(), stack)) {
            return false;
        }

        BlockState targetState = level.getBlockState(targetPos);
        if (!targetState.canBeReplaced(fluidToPlace) && !targetState.isAir()) {
            return false;
        }

        if (type == GoldBucketContents.FluidType.WATER) {
            boolean evaporates = Boolean.TRUE.equals(level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, targetPos));
            if (evaporates) {
                int x = targetPos.getX();
                int y = targetPos.getY();
                int z = targetPos.getZ();
                level.playSound(player, targetPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
                for (int i = 0; i < 8; i++) {
                    level.addParticle(ParticleTypes.LARGE_SMOKE, (double) x + Math.random(), (double) y + Math.random(), (double) z + Math.random(), 0.0, 0.0, 0.0);
                }
                return true;
            }

            if (!level.isClientSide()) {
                if (!targetState.isAir() && !targetState.liquid()) {
                    level.destroyBlock(targetPos, true);
                }
                level.setBlock(targetPos, Blocks.WATER.defaultBlockState(), 11);
            }
            level.playSound(player, targetPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else if (type == GoldBucketContents.FluidType.LAVA) {
            if (!level.isClientSide()) {
                if (!targetState.isAir() && !targetState.liquid()) {
                    level.destroyBlock(targetPos, true);
                }
                level.setBlock(targetPos, Blocks.LAVA.defaultBlockState(), 11);
            }
            level.playSound(player, targetPos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else if (type == GoldBucketContents.FluidType.POWDER_SNOW) {
            if (!level.isClientSide()) {
                if (!targetState.isAir() && !targetState.liquid()) {
                    level.destroyBlock(targetPos, true);
                }
                level.setBlock(targetPos, Blocks.POWDER_SNOW.defaultBlockState(), 11);
            }
            level.playSound(player, targetPos, SoundEvents.BUCKET_EMPTY_POWDER_SNOW, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        }

        return false;
    }

    protected static BlockHitResult getPlayerPOVHitResultWithBonusReach(Level level, Player player, ClipContext.Fluid fluidMode, double bonusReach) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 viewVec = player.calculateViewVector(player.getXRot(), player.getYRot());
        double reach = player.blockInteractionRange() + bonusReach;
        Vec3 endPos = eyePos.add(viewVec.scale(reach));
        return level.clip(new ClipContext(eyePos, endPos, ClipContext.Block.OUTLINE, fluidMode, player));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getContents(stack).charges() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        GoldBucketContents contents = getContents(stack);
        return Math.clamp(Math.round(13.0F * (float) contents.charges() / 3.0F), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        GoldBucketContents contents = getContents(stack);
        return switch (contents.fluid()) {
            case WATER -> 0x3F76E4;      // Azul agua
            case LAVA -> 0xFF6600;       // Naranja lava
            case MILK -> 0xFFFFFF;       // Blanco leche
            case POWDER_SNOW -> 0xDDFFFF;// Blanco azulado nieve
            default -> 0xFFD700;         // Oro por defecto
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        GoldBucketContents contents = getContents(stack);
        if (contents.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.rpg-perfection.gold_bucket.empty"));
        } else {
            String fluidKey = "tooltip.rpg-perfection.gold_bucket." + contents.fluid().getSerializedName();
            tooltip.accept(Component.translatable("tooltip.rpg-perfection.gold_bucket.filled",
                Component.translatable(fluidKey), contents.charges(), 3));
        }
    }
}
