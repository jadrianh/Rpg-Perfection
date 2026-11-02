package com.rpg.mixin;

import com.mojang.authlib.GameProfile;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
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
        if (cir.getReturnValue() && amount > 0.0f) {
            if (this.rpg$presetManager != null) {
                this.rpg$presetManager.setCombatLockTicks(EquipmentPresetManager.COMBAT_LOCK_DEFAULT);
                Player player = (Player) (Object) this;
                if (player instanceof ServerPlayer serverPlayer) {
                    this.rpg$presetManager.syncToClient(serverPlayer);
                }
            }
        }
    }
}
