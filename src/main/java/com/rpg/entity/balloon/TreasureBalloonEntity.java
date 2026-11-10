package com.rpg.entity.balloon;

import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TreasureBalloonEntity extends PathfinderMob {

    public static final EntityDataAccessor<Integer> DATA_RARITY =
        SynchedEntityData.defineId(TreasureBalloonEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> DATA_POPPED =
        SynchedEntityData.defineId(TreasureBalloonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> DATA_FLY_DIRECTION =
        SynchedEntityData.defineId(TreasureBalloonEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_LIFETIME =
        SynchedEntityData.defineId(TreasureBalloonEntity.class, EntityDataSerializers.INT);

    private static final EntityDimensions FLYING_DIMENSIONS = EntityDimensions.scalable(1.2F, 2.2F).withEyeHeight(1.0F);
    private static final EntityDimensions POPPED_DIMENSIONS = EntityDimensions.scalable(0.7F, 0.7F).withEyeHeight(0.35F);

    public static final int DIR_NORTH = 1;
    public static final int DIR_EAST = 2;
    public static final int DIR_WEST = 3;
    public static final int DIR_SOUTH = 4;

    public final AnimationState idleAnimationState = new AnimationState();

    public TreasureBalloonEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 2.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.0D)
            .add(Attributes.FOLLOW_RANGE, 0.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_RARITY, 1);
        builder.define(DATA_POPPED, false);
        builder.define(DATA_FLY_DIRECTION, 1);
        builder.define(DATA_LIFETIME, 6000); // 5 minutes flight time
    }

    public int getRarityId() {
        return this.entityData.get(DATA_RARITY);
    }

    public void setRarity(TreasureBalloonRarity rarity) {
        this.entityData.set(DATA_RARITY, rarity.getId());
    }

    public void setRarityId(int id) {
        this.entityData.set(DATA_RARITY, id);
    }

    public TreasureBalloonRarity getRarity() {
        return TreasureBalloonRarity.byId(this.getRarityId());
    }

    public boolean isPopped() {
        return this.entityData.get(DATA_POPPED);
    }

    public void setPopped(boolean popped) {
        this.entityData.set(DATA_POPPED, popped);
        this.setNoGravity(!popped);
        this.refreshDimensions();
    }

    public int getFlyDirection() {
        return this.entityData.get(DATA_FLY_DIRECTION);
    }

    public void setFlyDirection(int direction) {
        this.entityData.set(DATA_FLY_DIRECTION, direction);
        float yaw = switch (direction) {
            case DIR_NORTH -> 180.0F;
            case DIR_EAST -> 270.0F;
            case DIR_WEST -> 90.0F;
            case DIR_SOUTH -> 0.0F;
            default -> 0.0F;
        };
        this.setYRot(yaw);
        this.yRotO = yaw;
    }

    public int getLifeTime() {
        return this.entityData.get(DATA_LIFETIME);
    }

    public void setLifeTime(int lifeTime) {
        this.entityData.set(DATA_LIFETIME, lifeTime);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isPopped() ? POPPED_DIMENSIONS : FLYING_DIMENSIONS;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
        // Balloons are not pushed around by entities
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isPopped()) {
            this.pop(level);
            return true;
        }

        // When already popped and on ground or water: hitting it opens the chest!
        if (this.onGround() || this.isInWater()) {
            this.openChest(level, source.getEntity());
            return true;
        }

        return super.hurtServer(level, source, amount);
    }

    public void pop(ServerLevel level) {
        this.setPopped(true);
        this.setLifeTime(1200); // 60 seconds to open the chest on ground before it despawns

        BlockPos pos = BlockPos.containing(this.getX(), this.getY() + 1.8, this.getZ());
        level.levelEvent(2001, pos, Block.getId(this.getRarity().getWoolBlock().defaultBlockState()));
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.8, this.getZ(), 16, 0.4, 0.4, 0.4, 0.05);
        level.playSound(null, this.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.NEUTRAL, 1.2F, 1.1F);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        // Check if player is using balloon configurator
        if (heldItem.is(com.rpg.registry.ModItems.BALLOON_CLOCK)) {
            if (!this.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
                if (player.isShiftKeyDown()) {
                    int nextDir = (this.getFlyDirection() % 4) + 1;
                    this.setFlyDirection(nextDir);
                    String dirName = switch (nextDir) {
                        case DIR_NORTH -> "North (N)";
                        case DIR_EAST -> "East (E)";
                        case DIR_WEST -> "West (W)";
                        case DIR_SOUTH -> "South (S)";
                        default -> "Unknown";
                    };
                    serverPlayer.sendSystemMessage(Component.literal("§eBalloon Direction: §f" + dirName), true);
                } else {
                    int nextRarity = (this.getRarityId() % 5) + 1;
                    this.setRarityId(nextRarity);
                    TreasureBalloonRarity r = TreasureBalloonRarity.byId(nextRarity);
                    serverPlayer.sendSystemMessage(Component.literal("§eBalloon Rarity: " + r.getFormatting() + r.getName().toUpperCase()), true);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (this.isPopped() && (this.onGround() || this.isInWater())) {
            if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
                this.openChest(serverLevel, player);
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    public void openChest(ServerLevel level, @Nullable Entity opener) {
        // 1. Play open sound
        level.playSound(null, this.blockPosition(), ModSoundEvents.BALLOON_CHEST_OPEN, SoundSource.PLAYERS, 1.0F, 1.0F);

        // 2. Play wooden plank particles
        level.levelEvent(2001, this.blockPosition(), Block.getId(Blocks.SPRUCE_PLANKS.defaultBlockState()));
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.3, 0.3, 0.3, 0.05);

        // 3. Drop XP
        ExperienceOrb.award(level, this.position(), this.getRarity().rollXp(this.random));

        // 4. Drop loot from data-driven loot table
        ResourceKey<LootTable> lootKey = ResourceKey.create(Registries.LOOT_TABLE, this.getRarity().getLootTableId());
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(lootKey);
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .create(LootContextParamSets.CHEST);

        List<ItemStack> items = lootTable.getRandomItems(params);
        for (ItemStack stack : items) {
            this.spawnAtLocation(level, stack);
        }

        // 5. Discard entity
        this.discard();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (!this.isPopped()) {
                this.idleAnimationState.startIfStopped(this.tickCount);
            } else {
                this.idleAnimationState.stop();
            }
            return;
        }

        ServerLevel serverLevel = (ServerLevel) this.level();

        // 1. Lifetime decrement and despawn check
        int lifetime = this.getLifeTime() - 1;
        this.setLifeTime(lifetime);
        if (lifetime <= 0) {
            serverLevel.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
            this.discard();
            return;
        }

        // 2. Flight / Falling movement
        if (!this.isPopped()) {
            this.setNoGravity(true);
            double vx = 0.0;
            double vz = 0.0;
            double vy = 0.0;
            double speed = 0.10;

            switch (this.getFlyDirection()) {
                case DIR_NORTH -> vz = -speed;
                case DIR_EAST -> vx = speed;
                case DIR_WEST -> vx = -speed;
                case DIR_SOUTH -> vz = speed;
                default -> vz = -speed;
            }

            // Simple obstacle avoidance: if block ahead is solid, elevate slightly
            BlockPos lookPos1 = BlockPos.containing(this.getX() + vx * 10, this.getY(), this.getZ() + vz * 10);
            BlockPos lookPos2 = BlockPos.containing(this.getX() + vx * 20, this.getY(), this.getZ() + vz * 20);
            if (!serverLevel.getBlockState(lookPos1).isAir() || !serverLevel.getBlockState(lookPos2).isAir()) {
                vy = 0.05;
            }

            this.setDeltaMovement(vx, vy, vz);
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            this.setNoGravity(false);
            if (!this.onGround()) {
                double fallSpeed = this.isInWater() ? -0.15 : -0.60;
                this.setDeltaMovement(new Vec3(0.0, fallSpeed, 0.0));
                this.move(MoverType.SELF, this.getDeltaMovement());
            } else {
                this.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Rarity", this.getRarityId());
        output.putBoolean("Popped", this.isPopped());
        output.putInt("FlyDirection", this.getFlyDirection());
        output.putInt("LifeTime", this.getLifeTime());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setRarityId(input.getIntOr("Rarity", 1));
        this.setPopped(input.getBooleanOr("Popped", false));
        this.setFlyDirection(input.getIntOr("FlyDirection", 1));
        this.setLifeTime(input.getIntOr("LifeTime", 6000));
    }
}
