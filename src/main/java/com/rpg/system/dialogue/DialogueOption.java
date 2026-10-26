package com.rpg.system.dialogue;

public class DialogueOption {
    private String id;
    private String playerText;
    private String targetNodeId;
    private String actionId;
    private String condition;

    public DialogueOption() {
        this.id = "opt_" + System.currentTimeMillis() % 10000;
        this.playerText = "Respuesta...";
        this.targetNodeId = "[EXIT]";
        this.actionId = "";
        this.condition = "";
    }

    public DialogueOption(String id, String playerText, String targetNodeId) {
        this.id = id;
        this.playerText = playerText;
        this.targetNodeId = targetNodeId != null ? targetNodeId : "[EXIT]";
        this.actionId = "";
        this.condition = "";
    }

    public DialogueOption(String id, String playerText, String targetNodeId, String actionId, String condition) {
        this.id = id;
        this.playerText = playerText;
        this.targetNodeId = targetNodeId != null ? targetNodeId : "[EXIT]";
        this.actionId = actionId != null ? actionId : "";
        this.condition = condition != null ? condition : "";
    }

    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPlayerText() {
        return playerText != null ? playerText : "";
    }

    public void setPlayerText(String playerText) {
        this.playerText = playerText;
    }

    public String getTargetNodeId() {
        return targetNodeId != null ? targetNodeId : "[EXIT]";
    }

    public void setTargetNodeId(String targetNodeId) {
        this.targetNodeId = targetNodeId;
    }

    public String getActionId() {
        return actionId != null ? actionId : "";
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public String getCondition() {
        return condition != null ? condition : "";
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public boolean isExit() {
        return targetNodeId == null || targetNodeId.isBlank() || "[EXIT]".equalsIgnoreCase(targetNodeId.trim());
    }
}