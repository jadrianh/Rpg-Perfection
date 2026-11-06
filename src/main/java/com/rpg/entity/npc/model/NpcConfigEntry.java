package com.rpg.entity.npc.model;

public class NpcConfigEntry {
    private String id;
    private String name;
    private String title = "";
    private String dialogueTreeId = "dialogue_default";
    private String dimension = "minecraft:overworld";
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private boolean lookAtPlayer = true;
    private String model = "player";
    private String texture = "rpg_core:textures/entity/npc/steve_npc.png";
    private String group = "default";
    private int activationRange = 0;
    private float scale = 1.0f;
    private String interactionSound = "default";
    private int nameplateMode = 0;
    private boolean noGravity = false;

    public NpcConfigEntry() {}

    public NpcConfigEntry(String id, String name, String dialogueTreeId, String dimension, double x, double y, double z, float yaw, float pitch) {
        this.id = id;
        this.name = name;
        this.dialogueTreeId = dialogueTreeId;
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name != null ? name : "NPC"; }
    public void setName(String name) { this.name = name; }

    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }

    public String getDialogueTreeId() { return dialogueTreeId != null ? dialogueTreeId : "dialogue_default"; }
    public void setDialogueTreeId(String dialogueTreeId) { this.dialogueTreeId = dialogueTreeId; }

    public String getDimension() { return dimension != null ? dimension : "minecraft:overworld"; }
    public void setDimension(String dimension) { this.dimension = dimension; }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    public float getYaw() { return yaw; }
    public void setYaw(float yaw) { this.yaw = yaw; }

    public float getPitch() { return pitch; }
    public void setPitch(float pitch) { this.pitch = pitch; }

    public boolean isLookAtPlayer() { return lookAtPlayer; }
    public void setLookAtPlayer(boolean lookAtPlayer) { this.lookAtPlayer = lookAtPlayer; }

    public String getModel() { return model != null ? model : "player"; }
    public void setModel(String model) { this.model = model; }

    public String getTexture() { return texture != null ? texture : "rpg_core:textures/entity/npc/steve_npc.png"; }
    public void setTexture(String texture) { this.texture = texture; }

    public String getGroup() { return group != null ? group : "default"; }
    public void setGroup(String group) { this.group = group; }

    public int getActivationRange() { return activationRange; }
    public void setActivationRange(int activationRange) { this.activationRange = activationRange; }

    public float getScale() { return scale > 0.05f ? scale : 1.0f; }
    public void setScale(float scale) { this.scale = scale; }

    public String getInteractionSound() { return interactionSound != null ? interactionSound : "default"; }
    public void setInteractionSound(String interactionSound) { this.interactionSound = interactionSound; }

    public int getNameplateMode() { return nameplateMode; }
    public void setNameplateMode(int nameplateMode) { this.nameplateMode = nameplateMode; }

    public boolean isNoGravity() { return noGravity; }
    public void setNoGravity(boolean noGravity) { this.noGravity = noGravity; }
}
