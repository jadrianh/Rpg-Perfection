package com.rpg.system.dialogue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DialogueNodeData {
    private String id;
    private String npcText;
    private String actionId;
    private int editorX;
    private int editorY;
    private List<DialogueOption> responses = new ArrayList<>();

    public DialogueNodeData() {
        this.id = "node_" + UUID.randomUUID().toString().substring(0, 8);
        this.npcText = "Texto del diálogo...";
        this.actionId = "";
        this.editorX = 100;
        this.editorY = 100;
        this.responses = new ArrayList<>();
    }

    public DialogueNodeData(String id, String npcText, int editorX, int editorY) {
        this.id = id;
        this.npcText = npcText;
        this.actionId = "";
        this.editorX = editorX;
        this.editorY = editorY;
        this.responses = new ArrayList<>();
    }

    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNpcText() {
        return npcText != null ? npcText : "";
    }

    public void setNpcText(String npcText) {
        this.npcText = npcText;
    }

    public String getActionId() {
        return actionId != null ? actionId : "";
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public int getEditorX() {
        return editorX;
    }

    public void setEditorX(int editorX) {
        this.editorX = editorX;
    }

    public int getEditorY() {
        return editorY;
    }

    public void setEditorY(int editorY) {
        this.editorY = editorY;
    }

    public List<DialogueOption> getResponses() {
        if (responses == null) responses = new ArrayList<>();
        return responses;
    }

    public void setResponses(List<DialogueOption> responses) {
        this.responses = responses != null ? responses : new ArrayList<>();
    }

    public void addResponse(DialogueOption option) {
        if (responses == null) responses = new ArrayList<>();
        if (option != null) {
            responses.add(option);
        }
    }

    public void removeResponse(int index) {
        if (responses != null && index >= 0 && index < responses.size()) {
            responses.remove(index);
        }
    }
}
