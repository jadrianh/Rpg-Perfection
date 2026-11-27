package com.rpg.system.dialogue;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class DialogueTree {
    private String id;
    private String displayName;
    private String rootNodeId = "start";
    private Map<String, DialogueNodeData> nodes = new LinkedHashMap<>();

    public DialogueTree() {
        this.id = "dialogue_" + UUID.randomUUID().toString();
        this.displayName = "Nuevo Diálogo";
        this.rootNodeId = "start";
        this.nodes = new LinkedHashMap<>();
    }

    public DialogueTree(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
        this.rootNodeId = "start";
        this.nodes = new LinkedHashMap<>();
    }

    public String getId() {
        return id != null ? id : "";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : id;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getRootNodeId() {
        return rootNodeId != null ? rootNodeId : "start";
    }

    public void setRootNodeId(String rootNodeId) {
        this.rootNodeId = rootNodeId;
    }

    public Map<String, DialogueNodeData> getNodes() {
        if (nodes == null) nodes = new LinkedHashMap<>();
        return nodes;
    }

    public void setNodes(Map<String, DialogueNodeData> nodes) {
        this.nodes = nodes != null ? nodes : new LinkedHashMap<>();
    }

    public DialogueNodeData getNode(String nodeId) {
        if (nodes == null || nodeId == null) return null;
        return nodes.get(nodeId);
    }

    public void addNode(DialogueNodeData node) {
        if (nodes == null) nodes = new LinkedHashMap<>();
        if (node != null && node.getId() != null) {
            nodes.put(node.getId(), node);
        }
    }

    public void removeNode(String nodeId) {
        if (nodes != null && nodeId != null) {
            nodes.remove(nodeId);
            for (DialogueNodeData other : nodes.values()) {
                if (other.getResponses() != null) {
                    for (DialogueOption opt : other.getResponses()) {
                        if (nodeId.equals(opt.getTargetNodeId())) {
                            opt.setTargetNodeId("[EXIT]");
                        }
                    }
                }
            }
        }
    }

    public boolean hasNode(String nodeId) {
        return nodes != null && nodeId != null && nodes.containsKey(nodeId);
    }
}
