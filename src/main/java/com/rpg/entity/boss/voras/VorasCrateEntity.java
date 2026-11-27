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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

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

                    // 1. Recompensas Comunes y Minerales Garantizados
                    // Diamantes (2 a 5)
                    this.spawnLootItem(serverLevel, new ItemStack(Items.DIAMOND, 2 + this.random.nextInt(4)));
                    // Lingotes de Oro (8 a 16)
                    this.spawnLootItem(serverLevel, new ItemStack(Items.GOLD_INGOT, 8 + this.random.nextInt(9)));
                    // Lingotes de Hierro (12 a 24)
                    this.spawnLootItem(serverLevel, new ItemStack(Items.IRON_INGOT, 12 + this.random.nextInt(13)));
                    // Fragmento de Netherita (35% de probabilidad)
                    if (this.random.nextFloat() < 0.35F) {
                        this.spawnLootItem(serverLevel, new ItemStack(Items.NETHERITE_SCRAP, 1));
                    }

                    // Libro Encantado de alto nivel (Nivel 30)
                    ItemStack enchantedBook = EnchantmentHelper.enchantItem(
                        this.random,
                        new ItemStack(Items.BOOK),
                        30,
                        serverLevel.registryAccess(),
                        Optional.empty()
                    );
                    this.spawnLootItem(serverLevel, enchantedBook);

                    // Materiales temáticos de Voras
                    this.spawnLootItem(serverLevel, new ItemStack(ModItems.SOUL_SHARD, 4 + this.random.nextInt(5)));
                    this.spawnLootItem(serverLevel, new ItemStack(Items.COBWEB, 3 + this.random.nextInt(4)));
                    this.spawnLootItem(serverLevel, new ItemStack(Items.FERMENTED_SPIDER_EYE, 2 + this.random.nextInt(3)));

                    // 2. Armas Únicas de Voras y Set Caballero Barril (Filosofía Elden Ring: ~12% de probabilidad total / 1 en 8-10 mazmorras)
                    double uniqueRoll = this.random.nextDouble();
                    if (uniqueRoll < 0.12) {
                        Item[] uniquePool = new Item[]{
                            ModItems.VORAS_BOW,
                            ModItems.VORAS_TOMBSTONE_SHIELD,
                            ModItems.PITCHFORK,
                            ModItems.WOODEN_WHEEL
                        };
                        Item chosenUnique = uniquePool[this.random.nextInt(uniquePool.length)];
                        ItemStack uniqueWeapon = new ItemStack(chosenUnique);

                        ItemEntity weaponDrop = this.spawnAtLocation(serverLevel, uniqueWeapon, 0.8F);
                        if (weaponDrop != null) {
                            weaponDrop.setDeltaMovement(
                                (this.random.nextDouble() - 0.5) * 0.22,
                                0.55,
                                (this.random.nextDouble() - 0.5) * 0.22
                            );
                        }
                        // Feedback audiovisual épico para el drop único
                        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.2F, 1.0F);
                        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.0, this.getZ(), 45, 0.5, 0.6, 0.5, 0.15);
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

    private void spawnLootItem(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemEntity drop = this.spawnAtLocation(level, stack, 0.8F);
        if (drop != null) {
            drop.setDeltaMovement(
                (this.random.nextDouble() - 0.5) * 0.32,
                0.40 + this.random.nextDouble() * 0.18,
                (this.random.nextDouble() - 0.5) * 0.32
            );
        }
    }
}
