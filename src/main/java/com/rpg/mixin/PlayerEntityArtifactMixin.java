package com.rpg.mixin;

import com.mojang.authlib.GameProfile;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.api.artifact.IDynamicLightHolder;
import com.rpg.equipment.armorset.ArmorSetManager;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.registry.ModAttributes;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntityArtifactMixin implements IArtifactHolder, IDynamicLightHolder, com.rpg.inventory.satchel.IHaveSatchelData {

    @Unique
    private static final EntityDataAccessor<Integer> RPG_DYNAMIC_LIGHT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);

    @Unique
    private static final EntityDataAccessor<ItemStack> RPG_BACKPACK_STACK = SynchedEntityData.defineId(Player.class, EntityDataSerializers.ITEM_STACK);

    @Unique
    private ArtifactInventory rpg$artifactInventory;

    @Unique
    private com.rpg.inventory.satchel.SatchelData rpg$satchelData;

    @Unique
    private final java.util.Set<net.minecraft.resources.Identifier> rpg$unlockedCosmetics = new java.util.HashSet<>();

    @Unique
    private final java.util.Map<net.minecraft.resources.Identifier, Integer> rpg$cosmeticProgress = new java.util.HashMap<>();

    @Override
    public java.util.Set<net.minecraft.resources.Identifier> rpg$getUnlockedCosmetics() {
        if (this.rpg$unlockedCosmetics.isEmpty()) {
            this.rpg$unlockedCosmetics.addAll(com.rpg.cosmetics.backpack.BackpackCosmetics.DEFAULT_UNLOCKED);
        }
        return java.util.Collections.unmodifiableSet(this.rpg$unlockedCosmetics);
    }

    @Override
    public boolean rpg$isCosmeticUnlocked(net.minecraft.resources.Identifier cosmetic) {
        Player player = (Player) (Object) this;
        if (player.isCreative()) {
            return true;
        }
        net.minecraft.resources.Identifier norm = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(cosmetic);
        if (com.rpg.cosmetics.backpack.BackpackCosmetics.isDefaultUnlocked(norm)) {
            return true;
        }
        return this.rpg$unlockedCosmetics.contains(norm);
    }

    @Override
    public void rpg$unlockCosmetic(net.minecraft.resources.Identifier cosmetic) {
        net.minecraft.resources.Identifier norm = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(cosmetic);
        this.rpg$unlockedCosmetics.add(norm);
    }

    @Override
    public int rpg$getCosmeticProgress(net.minecraft.resources.Identifier cosmetic) {
        net.minecraft.resources.Identifier norm = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(cosmetic);
        return this.rpg$cosmeticProgress.getOrDefault(norm, 0);
    }

    @Override
    public void rpg$setCosmeticProgress(net.minecraft.resources.Identifier cosmetic, int value) {
        net.minecraft.resources.Identifier norm = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(cosmetic);
        this.rpg$cosmeticProgress.put(norm, Math.max(0, value));
    }

    @Override
    public void rpg$addCosmeticProgress(net.minecraft.resources.Identifier cosmetic, int amount) {
        if (amount <= 0) return;
        net.minecraft.resources.Identifier norm = com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(cosmetic);
        int current = this.rpg$cosmeticProgress.getOrDefault(norm, 0);
        this.rpg$cosmeticProgress.put(norm, current + amount);
    }

    @Override
    public java.util.Map<net.minecraft.resources.Identifier, Integer> rpg$getAllCosmeticProgress() {
        return java.util.Collections.unmodifiableMap(this.rpg$cosmeticProgress);
    }

    @Override
    public void rpg$copyCosmeticsFrom(com.rpg.inventory.artifact.IArtifactHolder other) {
        if (other == null) return;
        this.rpg$unlockedCosmetics.clear();
        this.rpg$unlockedCosmetics.addAll(other.rpg$getUnlockedCosmetics());
        this.rpg$cosmeticProgress.clear();
        this.rpg$cosmeticProgress.putAll(other.rpg$getAllCosmeticProgress());
    }

    @Inject(method = "defineSynchedData", at = @At("RETURN"))
    private void rpg$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(RPG_DYNAMIC_LIGHT, 0);
        builder.define(RPG_BACKPACK_STACK, ItemStack.EMPTY);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void rpg$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(ModAttributes.ARTIFACT_COOLDOWN_REDUCTION));
    }

    @Override
    public int rpg$getDynamicLightLevel() {
        Player player = (Player) (Object) this;
        int level = player.getEntityData().get(RPG_DYNAMIC_LIGHT);
        if (player.level().isClientSide() && this.rpg$artifactInventory != null) {
            int localLight = 0;
            for (int i = 0; i < this.rpg$artifactInventory.getContainerSize(); i++) {
                ItemStack stack = this.rpg$artifactInventory.getItem(i);
                if (!stack.isEmpty() && stack.getOrDefault(ModDataComponents.IS_ARTIFACT, false) && stack.is(net.minecraft.world.item.Items.LANTERN)) {
                    localLight = Math.max(localLight, 15);
                }
            }
            if (localLight > 0 || level == 0) {
                return localLight;
            }
        }
        return level;
    }

    @Override
    public void rpg$setDynamicLightLevel(int level) {
        Player player = (Player) (Object) this;
        player.getEntityData().set(RPG_DYNAMIC_LIGHT, level);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rpg$initArtifactInventory(Level level, GameProfile gameProfile, CallbackInfo ci) {
        if (this.rpg$artifactInventory == null) {
            this.rpg$artifactInventory = new ArtifactInventory((Player) (Object) this);
        }
        if (this.rpg$satchelData == null) {
            this.rpg$satchelData = new com.rpg.inventory.satchel.SatchelData((Player) (Object) this);
        }
    }

    @Override
    public com.rpg.inventory.satchel.SatchelData rpg$getSatchelData() {
        if (this.rpg$satchelData == null) {
            this.rpg$satchelData = new com.rpg.inventory.satchel.SatchelData((Player) (Object) this);
        }
        return this.rpg$satchelData;
    }

    @Override
    public ArtifactInventory rpg$getArtifactInventory() {
        if (this.rpg$artifactInventory == null) {
            this.rpg$artifactInventory = new ArtifactInventory((Player) (Object) this);
        }
        return this.rpg$artifactInventory;
    }

    @Override
    public ItemStack rpg$getEquippedBackpack() {
        Player player = (Player) (Object) this;
        if (this.rpg$artifactInventory != null && !player.level().isClientSide()) {
            return this.rpg$artifactInventory.getBackpack();
        }
        ItemStack synced = player.getEntityData().get(RPG_BACKPACK_STACK);
        if (!synced.isEmpty()) {
            return synced;
        }
        if (this.rpg$artifactInventory != null) {
            return this.rpg$artifactInventory.getBackpack();
        }
        return ItemStack.EMPTY;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void rpg$saveArtifacts(ValueOutput output, CallbackInfo ci) {
        if (this.rpg$artifactInventory != null) {
            this.rpg$artifactInventory.saveToOutput(output);
        }
        if (this.rpg$satchelData != null) {
            this.rpg$satchelData.save(output);
        }
        if (!this.rpg$unlockedCosmetics.isEmpty()) {
            ValueOutput.TypedOutputList<String> list = output.list("UnlockedBackpackCosmetics", com.mojang.serialization.Codec.STRING);
            for (net.minecraft.resources.Identifier id : this.rpg$unlockedCosmetics) {
                list.add(id.toString());
            }
        }
        if (!this.rpg$cosmeticProgress.isEmpty()) {
            ValueOutput.TypedOutputList<String> list = output.list("BackpackCosmeticProgress", com.mojang.serialization.Codec.STRING);
            for (java.util.Map.Entry<net.minecraft.resources.Identifier, Integer> entry : this.rpg$cosmeticProgress.entrySet()) {
                list.add(entry.getKey().toString() + "=" + entry.getValue());
            }
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void rpg$loadArtifacts(ValueInput input, CallbackInfo ci) {
        if (this.rpg$artifactInventory != null) {
            this.rpg$artifactInventory.loadFromInput(input);
            this.rpg$artifactInventory.reapplyModifiers();
        }
        if (this.rpg$satchelData != null) {
            this.rpg$satchelData.load(input);
        }
        this.rpg$unlockedCosmetics.clear();
        this.rpg$unlockedCosmetics.addAll(com.rpg.cosmetics.backpack.BackpackCosmetics.DEFAULT_UNLOCKED);
        ValueInput.TypedInputList<String> list = input.listOrEmpty("UnlockedBackpackCosmetics", com.mojang.serialization.Codec.STRING);
        for (String idStr : list) {
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(idStr);
            if (id != null) {
                this.rpg$unlockedCosmetics.add(com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(id));
            }
        }
        this.rpg$cosmeticProgress.clear();
        ValueInput.TypedInputList<String> progressList = input.listOrEmpty("BackpackCosmeticProgress", com.mojang.serialization.Codec.STRING);
        for (String entryStr : progressList) {
            int eq = entryStr.indexOf('=');
            if (eq > 0) {
                net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.tryParse(entryStr.substring(0, eq));
                if (id != null) {
                    try {
                        int val = Integer.parseInt(entryStr.substring(eq + 1));
                        this.rpg$cosmeticProgress.put(com.rpg.cosmetics.backpack.BackpackCosmetics.normalize(id), val);
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
    }

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int rpg$applyGoldXpBonus(int xp) {
        return com.rpg.handler.GoldAffinityHandler.applyGoldXpBonus((Player) (Object) this, xp);
    }

    @Inject(method = "giveExperiencePoints", at = @At("HEAD"))
    private void rpg$onGiveExperiencePoints(int xp, CallbackInfo ci) {
        if (xp > 0 && (Object) this instanceof ServerPlayer serverPlayer) {
            ArtifactProgressionManager.distributeXpToActiveArtifacts(serverPlayer, xp);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void rpg$tickArtifacts(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ArmorSetManager.tickPlayer(player);

        if (!player.level().isClientSide() && player.isFallFlying()) {
            double speed = player.getDeltaMovement().horizontalDistance();
            if (speed > 0.1) {
                com.rpg.cosmetics.backpack.BackpackUnlockTracker.addProgress(player, com.rpg.cosmetics.backpack.BackpackCosmetics.ROCKET, (int) Math.round(speed));
            }
        }

        if (this.rpg$artifactInventory != null) {
            this.rpg$artifactInventory.tickCooldowns();
            for (int i = 0; i < this.rpg$artifactInventory.getContainerSize(); i++) {
                ItemStack stack = this.rpg$artifactInventory.getItem(i);
                ArtifactItem artifact = ArtifactItem.of(stack);
                if (!stack.isEmpty() && artifact != null) {
                    artifact.artifactTick(stack, player, i);
                }
            }

            if (!player.level().isClientSide()) {
                ItemStack currentBackpack = this.rpg$artifactInventory.getBackpack();
                ItemStack syncedBackpack = player.getEntityData().get(RPG_BACKPACK_STACK);
                if (!ItemStack.matches(currentBackpack, syncedBackpack)) {
                    player.getEntityData().set(RPG_BACKPACK_STACK, currentBackpack.copy());
                }
            }
        }
    }

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float rpg$modifyActuallyHurtDamage(float amount, ServerLevel level, DamageSource source) {
        return ArmorSetManager.modifyIncomingDamage((Player) (Object) this, source, amount);
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
        method = "attack",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
        )
    )
    private boolean rpg$onMeleeAttack(Entity target, DamageSource source, float amount) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide() || !(target instanceof LivingEntity livingTarget)) {
            return target.hurtOrSimulate(source, amount);
        }

        // 1. Fang Charm (Artefacto pasivo): +15% daño (+5% adicional por nivel) contra objetivos con Bleeding
        if (livingTarget.hasEffect(com.rpg.registry.ModEffects.BLEEDING) && player instanceof IArtifactHolder holder) {
            ArtifactInventory inv = holder.rpg$getArtifactInventory();
            if (inv != null) {
                for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
                    ItemStack artifactStack = inv.getItem(i);
                    if (!artifactStack.isEmpty() && artifactStack.getItem() instanceof com.rpg.item.artifact.FangCharmItem) {
                        float bonusPercent = com.rpg.item.artifact.FangCharmItem.getDamageBonusPercent(artifactStack);
                        amount *= (1.0f + bonusPercent);

                        // Bonus de rareza 'unique': ignora la armadura del rival (daño directo / mágico perforante)
                        if (com.rpg.item.artifact.FangCharmItem.ignoresArmor(artifactStack)) {
                            source = player.damageSources().indirectMagic(player, player);
                        }
                        break;
                    }
                }
            }
        }

        boolean hit = target.hurtOrSimulate(source, amount);

        if (hit) {
            ServerLevel serverLevel = (ServerLevel) player.level();

            // 2. Arma imbuida en hielo con Runa de Hielo (ICE_IMBUED)
            ItemStack weapon = player.getMainHandItem();
            if (!weapon.isEmpty() && weapon.getOrDefault(ModDataComponents.ICE_IMBUED, false)) {
                // +2.5f de daño elemental de frío
                ((EntityInvulnerableAccessor) livingTarget).rpg$setInvulnerableTime(0);
                livingTarget.hurtServer(serverLevel, player.damageSources().freeze(), 2.5f);
                // 140 ticks de congelamiento
                livingTarget.setTicksFrozen(Math.max(livingTarget.getTicksFrozen(), 140));
                // Lentitud II durante 3 segundos (60 ticks, amplifier 1)
                livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                // Partículas de escarcha y sonido
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, livingTarget.getX(), livingTarget.getY() + livingTarget.getBbHeight() * 0.5, livingTarget.getZ(), 10, 0.2, 0.2, 0.2, 0.05);
                serverLevel.playSound(null, livingTarget.getX(), livingTarget.getY(), livingTarget.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.9F, 1.2F);
            }

            // 3. Máscara del Hambre (Mask of Hunger) buff activo: 60% probabilidad de aplicar Bleeding por 4s (80 ticks)
            com.rpg.item.artifact.MaskOfHungerItem.ActiveBuff buff = com.rpg.item.artifact.MaskOfHungerItem.getActiveBuff(player.getUUID());
            if (buff != null && player.getRandom().nextFloat() < 0.60f) {
                livingTarget.addEffect(new MobEffectInstance(com.rpg.registry.ModEffects.BLEEDING, 80, buff.bleedingAmplifier));
                serverLevel.sendParticles(com.rpg.registry.ModParticleTypes.CRIMSON_ASCENDING, livingTarget.getX(), livingTarget.getY() + livingTarget.getBbHeight() * 0.5, livingTarget.getZ(), 4, 0.15, 0.15, 0.15, 0.02);
                serverLevel.playSound(null, livingTarget.getX(), livingTarget.getY(), livingTarget.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8F, 1.3F);
            }
        }

        return hit;
    }

    @Inject(method = "blockUsingItem", at = @At("RETURN"))
    private void rpg$onBlockWithShield(ServerLevel level, LivingEntity attacker, DamageSource source, float amount, boolean bl, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ItemStack shield = player.getUseItem();
        if (!shield.isEmpty()) {
            if (shield.is(ModItems.VORAS_TOMBSTONE_SHIELD)) {
                if (attacker != null) {
                    double dx = player.getX() - attacker.getX();
                    double dz = player.getZ() - attacker.getZ();
                    attacker.knockback(0.85, dx, dz, source, 1.0F);
                    attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));

                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0F, 0.8F);
                    level.sendParticles(ParticleTypes.SOUL, attacker.getX(), attacker.getY() + 1.0, attacker.getZ(), 12, 0.25, 0.25, 0.25, 0.05);
                }
            } else if (shield.is(ModItems.WOODEN_WHEEL)) {
                player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0));
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.1F, 0.75F);
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.3, 0.3, 0.3, 0.1);
            }
        }
    }

    @Inject(method = "getProjectile", at = @At("HEAD"), cancellable = true)
    private void rpg$prioritizeSatchelProjectiles(ItemStack weaponStack, CallbackInfoReturnable<ItemStack> cir) {
        Player player = (Player) (Object) this;
        com.rpg.inventory.satchel.SatchelData data = com.rpg.inventory.satchel.SatchelData.get(player);
        if (data != null && data.canAccess() && weaponStack.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem weaponItem) {
            java.util.function.Predicate<ItemStack> heldPredicate = weaponItem.getSupportedHeldProjectiles();
            for (ItemStack satchelItem : data.getSatchelInventory().getItems()) {
                if (!satchelItem.isEmpty() && heldPredicate.test(satchelItem)) {
                    cir.setReturnValue(satchelItem);
                    return;
                }
            }
            java.util.function.Predicate<ItemStack> allPredicate = weaponItem.getAllSupportedProjectiles();
            for (ItemStack satchelItem : data.getSatchelInventory().getItems()) {
                if (!satchelItem.isEmpty() && allPredicate.test(satchelItem)) {
                    cir.setReturnValue(satchelItem);
                    return;
                }
            }
        }
    }
}
