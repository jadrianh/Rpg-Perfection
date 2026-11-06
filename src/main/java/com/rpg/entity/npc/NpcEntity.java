package com.rpg.entity.npc;

import mod.azure.azurelib.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.animation.dispatch.command.sequence.AzSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Set;

public class NpcEntity extends PathfinderMob {
    public static final EntityDataAccessor<String> MODEL_ID = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> TEXTURE_ID = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> NPC_NAME = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> NPC_TITLE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> DIALOGUE_TREE_ID = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Float> NPC_SCALE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> LOOK_AT_PLAYER = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> NAMEPLATE_MODE = SynchedEntityData.defineId(NpcEntity.class, EntityDataSerializers.INT);

    private String npcConfigId = "";
    private String npcGroup = "default";
    private int customActivationRange = 0;
    private String interactionSound = "default";

    public NpcEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.SCALE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MODEL_ID, "player");
        builder.define(TEXTURE_ID, "rpg-perfection:textures/entity/npc/steve_npc.png");
        builder.define(NPC_NAME, "NPC");
        builder.define(NPC_TITLE, "");
        builder.define(DIALOGUE_TREE_ID, "");
        builder.define(NPC_SCALE, 1.0f);
        builder.define(LOOK_AT_PLAYER, true);
        builder.define(NAMEPLATE_MODE, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (NPC_SCALE.equals(key)) {
            var scaleAttr = this.getAttribute(Attributes.SCALE);
            if (scaleAttr != null) {
                scaleAttr.setBaseValue((double) getNpcScale());
            }
            this.refreshDimensions();
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0f) {
            @Override
            public boolean canUse() {
                return NpcEntity.this.isLookAtPlayer() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                if (!NpcEntity.this.isLookAtPlayer()) return false;
                int r = NpcEntity.this.getCustomActivationRange();
                if (r > 0 && this.lookAt != null) {
                    return this.mob.distanceToSqr(this.lookAt) <= (double) (r * r);
                }
                return super.canContinueToUse();
            }
        });
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        super.remove(reason);
        if (!this.level().isClientSide() && this.npcConfigId != null && !this.npcConfigId.isBlank()) {
            NpcManager.unregisterLiveEntity(this.npcConfigId, this);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;

        if (player instanceof ServerPlayer serverPlayer) {
            // Animacion reactiva en AzureLib
            AzCommand.controllerBuilder()
                .cancel("base_controller")
                .playSequence("base_controller", AzSequence.create().play("wave").loop("idle"))
                .build()
                .sendForEntity(this);

            // Interaccion de Administrador (Hacha / Codice)
            if (NpcManager.isNpcAdminTool(serverPlayer.getMainHandItem())) {
                if (serverPlayer.isShiftKeyDown()) {
                    this.discard();
                    if (this.npcConfigId != null && !this.npcConfigId.isBlank()) {
                        NpcManager.removeNpc(this.npcConfigId);
                    }
                    serverPlayer.sendSystemMessage(Component.literal("§8[§c✦ Administrador§8] §cEliminado NPC: §f" + this.getNpcName()));
                    return InteractionResult.SUCCESS;
                }

                if (this.npcConfigId == null || this.npcConfigId.isBlank()) {
                    this.npcConfigId = java.util.UUID.randomUUID().toString();
                }
                var entry = NpcManager.getNpcs().get(this.npcConfigId);
                if (entry == null) {
                    entry = new com.rpg.entity.npc.model.NpcConfigEntry();
                    entry.setId(this.npcConfigId);
                    entry.setName(this.getNpcName());
                    entry.setTitle(this.getNpcTitle());
                    String treeId = this.getDialogueTreeId();
                    if (treeId == null || treeId.isBlank() || "dialogue_default".equals(treeId)) {
                        treeId = this.npcConfigId + "_tree";
                        this.setDialogueTreeId(treeId);
                    }
                    entry.setDialogueTreeId(treeId);
                    entry.setModel(this.getModelId());
                    entry.setTexture(this.getTextureId());
                    entry.setGroup(this.getNpcGroup());
                    entry.setActivationRange(this.getCustomActivationRange());
                    entry.setScale(this.getNpcScale());
                    entry.setYaw(this.getYRot());
                    entry.setPitch(this.getXRot());
                    entry.setLookAtPlayer(this.isLookAtPlayer());
                    entry.setInteractionSound(this.getInteractionSound());
                    entry.setNameplateMode(this.getNameplateMode());
                    entry.setNoGravity(this.isNoGravity());
                    entry.setDimension(this.level().dimension().identifier().toString());
                    entry.setX(this.getX());
                    entry.setY(this.getY());
                    entry.setZ(this.getZ());
                    NpcManager.addNpc(entry);
                }

                NpcManager.openEditorForPlayer(serverPlayer, this.npcConfigId);
                return InteractionResult.SUCCESS;
            }

            // Despacho del dialogo puro
            NpcManager.handleNpcInteraction(serverPlayer, this.npcConfigId, this.getId());
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("npc_config_id", this.npcConfigId);
        output.putString("model_id", getModelId());
        output.putString("texture_id", getTextureId());
        output.putString("npc_name", getNpcName());
        output.putString("npc_title", getNpcTitle());
        output.putString("dialogue_tree_id", getDialogueTreeId());
        output.putString("npc_group", this.npcGroup);
        output.putInt("activation_range", this.customActivationRange);
        output.putFloat("npc_scale", getNpcScale());
        output.putBoolean("look_at_player", isLookAtPlayer());
        output.putString("interaction_sound", this.interactionSound);
        output.putFloat("npc_pitch", this.getXRot());
        output.putInt("nameplate_mode", getNameplateMode());
        output.putBoolean("no_gravity", this.isNoGravity());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.npcConfigId = input.getStringOr("npc_config_id", "");
        
        if (!level().isClientSide() && !this.npcConfigId.isBlank()) {
            var entry = NpcManager.getNpcs().get(this.npcConfigId);
            if (entry != null) {
                // Sincronización prioritaria desde la fuente oficial maestra (rpg_npcs.json)
                setModelId(entry.getModel());
                setTextureId(entry.getTexture());
                entityData.set(NPC_NAME, entry.getName());
                entityData.set(NPC_TITLE, entry.getTitle());
                entityData.set(DIALOGUE_TREE_ID, entry.getDialogueTreeId());
                setNameplateMode(entry.getNameplateMode());
                this.npcGroup = entry.getGroup();
                this.customActivationRange = entry.getActivationRange();
                setNpcScale(entry.getScale());
                setLookAtPlayer(entry.isLookAtPlayer());
                this.interactionSound = entry.getInteractionSound();
                this.setNoGravity(entry.isNoGravity());
                this.setNpcYaw(entry.getYaw());
                this.setNpcPitch(entry.getPitch());
                NpcManager.registerLiveEntity(this.npcConfigId, this);
                return;
            } else {
                // Si la entidad tiene npcConfigId pero ya no existe en NpcManager, fue eliminada mientras el chunk estaba descargado:
                this.discard();
                return;
            }
        }

        setModelId(input.getStringOr("model_id", "player"));
        setTextureId(input.getStringOr("texture_id", "rpg-perfection:textures/entity/npc/steve_npc.png"));
        entityData.set(NPC_NAME, input.getStringOr("npc_name", "NPC"));
        entityData.set(NPC_TITLE, input.getStringOr("npc_title", ""));
        entityData.set(DIALOGUE_TREE_ID, input.getStringOr("dialogue_tree_id", ""));
        setNameplateMode(input.getIntOr("nameplate_mode", 0));
        this.npcGroup = input.getStringOr("npc_group", "default");
        this.customActivationRange = input.getIntOr("activation_range", 6);
        setNpcScale(input.getFloatOr("npc_scale", 1.0f));
        setLookAtPlayer(input.getBooleanOr("look_at_player", true));
        this.interactionSound = input.getStringOr("interaction_sound", "default");
        this.setNoGravity(input.getBooleanOr("no_gravity", false));
        this.setNpcPitch(input.getFloatOr("npc_pitch", 0.0f));
    }

    public String getModelId() { return entityData.get(MODEL_ID); }
    public void setModelId(String modelId) { entityData.set(MODEL_ID, modelId); }

    public String getTextureId() { return entityData.get(TEXTURE_ID); }
    public void setTextureId(String textureId) { entityData.set(TEXTURE_ID, textureId); }

    public String getNpcName() { return entityData.get(NPC_NAME); }
    public void setNpcName(String name) {
        entityData.set(NPC_NAME, name);
        updateDisplayName();
    }

    public String getNpcTitle() { return entityData.get(NPC_TITLE); }
    public void setNpcTitle(String title) {
        entityData.set(NPC_TITLE, title);
        updateDisplayName();
    }

    public String getDialogueTreeId() { return entityData.get(DIALOGUE_TREE_ID); }
    public void setDialogueTreeId(String id) { entityData.set(DIALOGUE_TREE_ID, id); }

    public void updateDisplayName() {
        int mode = getNameplateMode();
        if (mode == 2) {
            this.setCustomName(null);
            this.setCustomNameVisible(false);
            return;
        }
        String name = entityData.get(NPC_NAME);
        String title = entityData.get(NPC_TITLE);
        String display = (name != null && !name.isBlank()) ? name : "NPC";
        if (title != null && !title.isBlank()) {
            display = display + " §7[" + title + "]";
        }
        this.setCustomName(Component.literal(display));
        this.setCustomNameVisible(mode == 0);
    }

    public int getNameplateMode() { return entityData.get(NAMEPLATE_MODE); }
    public void setNameplateMode(int mode) {
        entityData.set(NAMEPLATE_MODE, mode);
        updateDisplayName();
    }

    public String getNpcConfigId() { return npcConfigId; }
    public void setNpcConfigId(String id) {
        this.npcConfigId = id;
        if (!level().isClientSide() && id != null && !id.isBlank()) {
            NpcManager.registerLiveEntity(id, this);
        }
    }

    public String getNpcGroup() { return npcGroup; }
    public void setNpcGroup(String group) { this.npcGroup = group; }

    public int getCustomActivationRange() { return customActivationRange; }
    public void setCustomActivationRange(int range) { this.customActivationRange = range; }

    public float getNpcScale() { return entityData.get(NPC_SCALE); }
    public void setNpcScale(float scale) {
        if (scale <= 0.05f) scale = 1.0f;
        entityData.set(NPC_SCALE, scale);
        var scaleAttr = this.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue((double) scale);
        }
        this.refreshDimensions();
    }

    public boolean isLookAtPlayer() { return entityData.get(LOOK_AT_PLAYER); }
    public void setLookAtPlayer(boolean look) { entityData.set(LOOK_AT_PLAYER, look); }

    public String getInteractionSound() { return interactionSound != null ? interactionSound : "default"; }
    public void setInteractionSound(String interactionSound) { this.interactionSound = interactionSound; }

    public void setNpcYaw(float yaw) {
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.setYBodyRot(yaw);
        this.yRotO = yaw;
        this.yHeadRotO = yaw;
        this.yBodyRotO = yaw;
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.getChunkSource().sendToTrackingPlayers(this, new ClientboundRotateHeadPacket(this, (byte) (int) (yaw * 256.0f / 360.0f)));
            serverLevel.getChunkSource().sendToTrackingPlayers(this, ClientboundTeleportEntityPacket.teleport(this.getId(), PositionMoveRotation.of(this), Set.of(), this.onGround()));
        }
    }

    public void setNpcPitch(float pitch) {
        this.setXRot(pitch);
        this.xRotO = pitch;
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.getChunkSource().sendToTrackingPlayers(this, ClientboundTeleportEntityPacket.teleport(this.getId(), PositionMoveRotation.of(this), Set.of(), this.onGround()));
        }
    }

    public float getNpcPitch() {
        return this.getXRot();
    }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
