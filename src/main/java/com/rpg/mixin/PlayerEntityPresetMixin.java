package com.rpg.mixin;

import com.mojang.authlib.GameProfile;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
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
public abstract class PlayerEntityPresetMixin implements IEquipmentPresetHolder {

    @Unique
    private EquipmentPresetManager rpg$presetManager;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void rpg$initPresetManager(Level level, GameProfile gameProfile, CallbackInfo ci) {
        if (this.rpg$presetManager == null) {
            this.rpg$presetManager = new EquipmentPresetManager((Player) (Object) this);
        }
    }

    @Override
    public EquipmentPresetManager rpg$getPresetManager() {
        if (this.rpg$presetManager == null) {
            this.rpg$presetManager = new EquipmentPresetManager((Player) (Object) this);
        }
        return this.rpg$presetManager;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void rpg$savePresets(ValueOutput output, CallbackInfo ci) {
        if (this.rpg$presetManager != null) {
            this.rpg$presetManager.save(output, (Player) (Object) this);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void rpg$loadPresets(ValueInput input, CallbackInfo ci) {
        if (this.rpg$presetManager != null) {
            this.rpg$presetManager.load(input);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void rpg$tickPresetManager(CallbackInfo ci) {
        if (this.rpg$presetManager != null) {
            this.rpg$presetManager.tick((Player) (Object) this);
        }
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void rpg$onPlayerHurtServer(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || amount <= 0.0f || this.rpg$presetManager == null) {
            return;
        }
        Player player = (Player) (Object) this;
        if (!rpg$isCombatDamage(source, player)) {
            return;
        }
        this.rpg$presetManager.markCombatDamage(player);
        if (player instanceof ServerPlayer serverPlayer) {
            this.rpg$presetManager.syncToClient(serverPlayer);
        }
    }

    /**
     * Solo el daño causado por una criatura viva (cuerpo a cuerpo, proyectil con dueño,
     * explosión de mob, etc.) arma el candado. El daño ambiental (temperatura, sangrado,
     * arena movediza, caída, ahogo, lava...) no tiene atacante vivo y queda excluido.
     */
    @Unique
    private static boolean rpg$isCombatDamage(DamageSource source, Player self) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living && living != self) {
            return true;
        }
        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile projectile) {
            Entity owner = projectile.getOwner();
            return owner instanceof LivingEntity livingOwner && livingOwner != self;
        }
        return false;
    }
}
