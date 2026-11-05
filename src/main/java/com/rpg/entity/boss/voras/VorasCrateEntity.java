package com.rpg.entity.boss.voras;

import com.rpg.registry.ModItems;
import com.rpg.registry.ModSoundEvents;
import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class VorasCrateEntity extends PathfinderMob {

    public static final String CONTROLLER_NAME = "crate_controller";
    private static final EntityDataAccessor<Boolean> OPENED = SynchedEntityData.defineId(VorasCrateEntity.class, EntityDataSerializers.BOOLEAN);

    private int openProgress = -1; // -1: cerrado, >=0: en secuencia de apertura

    public VorasCrateEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OPENED, false);
    }

    public boolean isOpened() {
        return this.entityData.get(OPENED);
    }

    public void setOpened(boolean opened) {
        this.entityData.set(OPENED, opened);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isOpened() && !this.level().isClientSide()) {
            this.triggerOpen();
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public void triggerOpen() {
        if (this.isOpened()) return;
        this.setOpened(true);
        this.openProgress = 0;

        // Reproducir animación 'open' vía AzCommand en el servidor hacia todos los clientes
        AzCommand.create(CONTROLLER_NAME, "open", AzPlayBehaviors.PLAY_ONCE).sendForEntity(this);

        this.level().playSound(
            null,
            this.getX(),
            this.getY(),
            this.getZ(),
            SoundEvents.CHEST_OPEN,
            SoundSource.BLOCKS,
            1.0F,
            0.8F
        );
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.openProgress >= 0) {
            this.openProgress++;

            // A los 20 ticks (1 segundo): Lluvia masiva de XP y expulsión de ítems
            if (this.openProgress == 20) {
                if (this.level() instanceof ServerLevel serverLevel) {
                    // Lluvia masiva de experiencia para alimentar SPEC-09 (3,500 XP en múltiples orbes)
                    Vec3 pos = new Vec3(this.getX(), this.getY() + 0.8, this.getZ());
                    for (int i = 0; i < 20; i++) {
                        ExperienceOrb.award(serverLevel, pos, 175);
                    }

                    // Expulsión del Voras Bow
                    ItemEntity bowDrop = this.spawnAtLocation(serverLevel, new ItemStack(ModItems.VORAS_BOW), 0.8F);
                    if (bowDrop != null) {
                        bowDrop.setDeltaMovement(
                            (this.random.nextDouble() - 0.5) * 0.3,
                            0.45,
                            (this.random.nextDouble() - 0.5) * 0.3
                        );
                    }

                    // Expulsión del Voras Tombstone Shield
                    ItemEntity shieldDrop = this.spawnAtLocation(serverLevel, new ItemStack(ModItems.VORAS_TOMBSTONE_SHIELD), 0.8F);
                    if (shieldDrop != null) {
                        shieldDrop.setDeltaMovement(
                            (this.random.nextDouble() - 0.5) * 0.3,
                            0.45,
                            (this.random.nextDouble() - 0.5) * 0.3
                        );
                    }

                    // Expulsión de esmeraldas de banco (se depositan directamente en la cuenta virtual del jugador)
                    int emeraldBursts = 12;
                    for (int i = 0; i < emeraldBursts; i++) {
                        int emeraldCount = 6 + this.random.nextInt(5); // 6 a 10 esmeraldas por drop (~90-100 esmeraldas total)
                        ItemEntity emeraldDrop = this.spawnAtLocation(serverLevel, new ItemStack(Items.EMERALD, emeraldCount), 0.8F);
                        if (emeraldDrop != null) {
                            emeraldDrop.addTag("bank_emerald");
                            emeraldDrop.setPickUpDelay(10);
                            double angle = (2.0 * Math.PI * i / emeraldBursts) + (this.random.nextDouble() - 0.5) * 0.4;
                            double speed = 0.22 + this.random.nextDouble() * 0.18;
                            emeraldDrop.setDeltaMovement(
                                Math.cos(angle) * speed,
                                0.40 + this.random.nextDouble() * 0.22,
                                Math.sin(angle) * speed
                            );
                        }
                    }

                    // Destello de partículas de esmeralda / villager happy
                    serverLevel.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        this.getX(),
                        this.getY() + 0.8,
                        this.getZ(),
                        35,
                        0.5,
                        0.4,
                        0.5,
                        0.1
                    );

                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.PLAYER_LEVELUP,
                        SoundSource.PLAYERS,
                        1.0F,
                        1.2F
                    );
                }
            }

            // A los 80 ticks (4 segundos tras abrirse): Poof ceremonial y desaparición limpia
            if (this.openProgress >= 80) {
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        ModSoundEvents.VORAS_MAGIC_POOF_LARGE,
                        SoundSource.BLOCKS,
                        1.0F,
                        1.0F
                    );

                    serverLevel.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 0xFFFFFF), this.getX(), this.getY() + 0.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                    serverLevel.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), this.getX(), this.getY() + 0.5, this.getZ(), 30, 0.5, 0.5, 0.5, 0.02);
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 50, 0.6, 0.6, 0.6, 0.05);
                }
                this.discard();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Opened", this.isOpened());
        output.putInt("OpenProgress", this.openProgress);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setOpened(input.getBooleanOr("Opened", false));
        this.openProgress = input.getIntOr("OpenProgress", -1);
    }
}
