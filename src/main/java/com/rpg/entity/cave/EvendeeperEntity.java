package com.rpg.entity.cave;

import com.rpg.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class EvendeeperEntity extends Creeper {

    private boolean playedPrimedSound = false;
    private boolean killedWithSilkTouch = false;

    public EvendeeperEntity(EntityType<? extends Creeper> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 12;
        ((com.rpg.mixin.CreeperAccessor) this).rpg$setExplosionRadius(8);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Creeper.createAttributes()
            .add(Attributes.MAX_HEALTH, 30.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.28D);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // Pasos completamente silenciosos para acecho en oscuridad abisal
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (this.getSwellDir() > 0) {
                if (!this.playedPrimedSound) {
                    this.playSound(ModSoundEvents.EVENDEEPER_PRIMED, 1.2F, 0.65F);
                    this.playedPrimedSound = true;
                }
            } else {
                this.playedPrimedSound = false;
            }
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (damageSource.getEntity() instanceof Player player) {
            ItemStack weapon = player.getMainHandItem();
            var enchantmentRegistry = this.level().registryAccess().lookup(Registries.ENCHANTMENT);
            if (enchantmentRegistry.isPresent()) {
                var silkTouchHolder = enchantmentRegistry.get().get(Enchantments.SILK_TOUCH);
                if (silkTouchHolder.isPresent()) {
                    ItemEnchantments enchants = weapon.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                    if (enchants.getLevel(silkTouchHolder.get()) > 0) {
                        this.killedWithSilkTouch = true;
                        this.setSwellDir(-1); // Cancelar la explosión en curso
                    }
                }
            }
        }
        super.die(damageSource);
    }

    @Override
    protected void dropFromLootTable(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        if (this.killedWithSilkTouch) {
            this.spawnAtLocation(level, Items.DEEPSLATE);
            return;
        }
        super.dropFromLootTable(level, damageSource, recentlyHit);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSoundEvents.EVENDEEPER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.EVENDEEPER_DEATH;
    }

    public static boolean checkEvendeeperSpawnRules(
        EntityType<? extends Creeper> type,
        ServerLevelAccessor level,
        EntitySpawnReason reason,
        BlockPos pos,
        RandomSource random
    ) {
        return pos.getY() < 0 && Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
    }
}
