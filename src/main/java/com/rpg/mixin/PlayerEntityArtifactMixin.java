package com.rpg.mixin;

import com.mojang.authlib.GameProfile;
import com.rpg.api.artifact.ArtifactItem;
import com.rpg.api.artifact.IDynamicLightHolder;
import com.rpg.equipment.artifact.ArtifactRarity;
import com.rpg.equipment.progression.ArtifactProgressionManager;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.item.artifact.SoulLanternItem;
import com.rpg.registry.ModAttributes;
import com.rpg.registry.ModDataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntityArtifactMixin implements IArtifactHolder, IDynamicLightHolder {

    @Unique
    private static final EntityDataAccessor<Integer> RPG_DYNAMIC_LIGHT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);

    @Unique
    private ArtifactInventory rpg$artifactInventory;

    @Inject(method = "defineSynchedData", at = @At("RETURN"))
    private void rpg$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(RPG_DYNAMIC_LIGHT, 0);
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
                if (!stack.isEmpty() && stack.getItem() instanceof SoulLanternItem) {
                    int itemLight = 15;
                    if (itemLight > localLight) {
                        localLight = itemLight;
                    }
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
    }

    @Override
    public ArtifactInventory rpg$getArtifactInventory() {
        if (this.rpg$artifactInventory == null) {
            this.rpg$artifactInventory = new ArtifactInventory((Player) (Object) this);
        }
        return this.rpg$artifactInventory;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void rpg$saveArtifacts(ValueOutput output, CallbackInfo ci) {
        if (this.rpg$artifactInventory != null) {
            this.rpg$artifactInventory.saveToOutput(output);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void rpg$loadArtifacts(ValueInput input, CallbackInfo ci) {
        if (this.rpg$artifactInventory != null) {
            this.rpg$artifactInventory.loadFromInput(input);
            this.rpg$artifactInventory.reapplyModifiers();
        }
    }

    @Inject(method = "giveExperiencePoints", at = @At("HEAD"))
    private void rpg$onGiveExperiencePoints(int xp, CallbackInfo ci) {
        if (xp > 0 && (Object) this instanceof ServerPlayer serverPlayer) {
            ArtifactProgressionManager.distributeXpToActiveArtifacts(serverPlayer, xp);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void rpg$tickArtifacts(CallbackInfo ci) {
        if (this.rpg$artifactInventory != null) {
            Player player = (Player) (Object) this;
            this.rpg$artifactInventory.tickCooldowns();
            for (int i = 0; i < this.rpg$artifactInventory.getContainerSize(); i++) {
                ItemStack stack = this.rpg$artifactInventory.getItem(i);
                if (!stack.isEmpty() && stack.getItem() instanceof ArtifactItem artifact) {
                    artifact.artifactTick(stack, player, i);
                }
            }
        }
    }
}
