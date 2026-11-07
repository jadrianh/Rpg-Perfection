package com.rpg.client.ui.editor;

import com.rpg.client.ui.dialogue.DialoguePlayScreen;
import com.rpg.netcode.Payloads;
import com.rpg.system.dialogue.DialogueNodeData;
import com.rpg.system.dialogue.DialogueOption;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class DialogueEditorScreen extends Screen {

    private final DialogueTree tree;
    private final Screen parentScreen;

    private static final int INSPECTOR_WIDTH = 220;
    private static final int NODE_WIDTH = 150;

    private double camX = 40;
    private double camY = 40;
    private boolean isPanning = false;
    private double panStartX = 0;
    private double panStartY = 0;
    private double camStartX = 0;
    private double camStartY = 0;

    private String draggingNodeId = null;
    private int nodeDragStartX = 0;
    private int nodeDragStartY = 0;
    private double mouseDragStartX = 0;
    private double mouseDragStartY = 0;

    private String draggingPinNodeId = null;
    private int draggingPinOptionIndex = -1;

    private String selectedNodeId = null;
    private String confirmingDeleteNodeId = null;
    private String pendingNodeIdInput = null;

    private double zoom = 1.0;
    private boolean isDirty = false;
    private boolean exitConfirmed = false;

    private int inspectorScrollY = 0;
    private int maxInspectorScroll = 0;

    public static class DropdownItem {
        public final String label;
        public final String value;
        public final String tooltip;

        public DropdownItem(String label, String value, String tooltip) {
            this.label = label;
            this.value = value;
            this.tooltip = tooltip;
        }
    }

    private boolean isDropdownOpen = false;
    private int dropdownX = 0;
    private int dropdownY = 0;
    private int dropdownW = 160;
    private List<DropdownItem> dropdownItems = new ArrayList<>();
    private java.util.function.Consumer<String> dropdownCallback = null;

    private String statusMessage = "";
    private long statusEndTime = 0;

    public static boolean isLeftClick(MouseButtonEvent event) {
        if (event == null) return false;
        int btn = event.button();
        return btn == 1 || (event.buttonInfo() != null && event.buttonInfo().button() == 1);
    }

    public static boolean isRightClick(MouseButtonEvent event) {
        if (event == null) return false;
        int btn = event.button();
        return btn == 3 || (event.buttonInfo() != null && event.buttonInfo().button() == 3);
    }

    public static boolean isMiddleClick(MouseButtonEvent event) {
        if (event == null) return false;
        int btn = event.button();
        return btn == 2 || (event.buttonInfo() != null && event.buttonInfo().button() == 2);
    }

    private void setStatus(String message, long durationMs) {
        this.statusMessage = message;
        this.statusEndTime = System.currentTimeMillis() + durationMs;
    }

    public DialogueEditorScreen(DialogueTree tree) {
        this(tree, null);
    }

    public DialogueEditorScreen(DialogueTree tree, Screen parentScreen) {
        super(Component.literal("Editor de Árbol de Diálogo"));
        this.tree = tree != null ? tree : new DialogueTree("nuevo_dialogo", "Nuevo Diálogo");
        this.parentScreen = parentScreen;
        if (this.tree.hasNode(this.tree.getRootNodeId())) {
            this.selectedNodeId = this.tree.getRootNodeId();
        }
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    public void onSaveResult(boolean success, String message) {
        if (success) {
            this.isDirty = false;
            this.exitConfirmed = false;
            setStatus("§a[OK] " + message, 4000L);
        } else {
            setStatus("§c[ERROR] " + message, 5000L);
        }
    }

    private boolean isOverInspector(double mx, double my) {
        return this.selectedNodeId != null && this.tree.hasNode(this.selectedNodeId) && mx >= this.width - INSPECTOR_WIDTH && my >= 28;
    }

    private void openDropdown(int x, int y, int width, List<DropdownItem> items, java.util.function.Consumer<String> onSelect) {
        this.dropdownW = width;
        this.dropdownX = Math.max(10, Math.min(x, this.width - width - 8));
        int totalH = items.size() * 16 + 4;
        if (y + totalH > this.height - 8) {
            this.dropdownY = Math.max(30, y - totalH - 16);
        } else {
            this.dropdownY = y;
        }
        this.dropdownItems = items;
        this.dropdownCallback = onSelect;
        this.isDropdownOpen = true;
    }

    private void closeDropdown() {
        this.isDropdownOpen = false;
        this.dropdownItems = new ArrayList<>();
        this.dropdownCallback = null;
    }

    private List<DropdownItem> getActionPresets() {
        List<DropdownItem> list = new ArrayList<>();
        list.add(new DropdownItem("§7[Ninguno] §8(Vaciar)", "", "Sin acción"));
        list.add(new DropdownItem("§a§lscreen:shop:default §8(Tienda)", "screen:shop:default", "Abrir comercio de tienda"));
        list.add(new DropdownItem("§6screen:blacksmith §8(Forja)", "screen:blacksmith", "Abrir la Forja del Herrero"));
        list.add(new DropdownItem("§bscreen:salvage §8(Reciclaje)", "screen:salvage", "Abrir Reciclaje de ítems"));
        list.add(new DropdownItem("§3§lscreen:backpack_customise §8(Guardarropa)", "screen:backpack_customise", "Abrir el probador y guardarropa de mochilas"));
        list.add(new DropdownItem("§escreen:gravestones §8(Tumbas)", "screen:gravestones", "Abrir interfaz de Tumbas Activas"));
        return list;
    }

    private List<DropdownItem> getTargetPresets() {
        List<DropdownItem> list = new ArrayList<>();
        list.add(new DropdownItem("§c[EXIT] §7(Finalizar diálogo)", "[EXIT]", "Cierra el diálogo"));
        for (DialogueNodeData n : tree.getNodes().values()) {
            boolean isRoot = n.getId().equalsIgnoreCase(tree.getRootNodeId());
            String tag = isRoot ? " §8(Inicio)" : "";
            list.add(new DropdownItem("§e" + n.getId() + tag, n.getId(), "Saltar a " + n.getId()));
        }
        return list;
    }

    private void addInspectorWidget(AbstractWidget widget, int wy, int wh) {
        if (wy >= 49 && wy + wh <= this.height) {
            widget.visible = true;
            widget.active = true;
        } else {
            widget.visible = false;
            widget.active = false;
        }
        this.addRenderableWidget(widget);
    }

    private void applyNodeRename(DialogueNodeData node, String newRawId) {
        if (node == null) return;
        String clean = newRawId != null ? newRawId.trim().toLowerCase().replaceAll("[^a-z0-9_]", "") : "";
        if (clean.isEmpty()) {
            setStatus("§cEl ID no puede estar vacío", 3000L);
            return;
        }
        if (clean.equals(node.getId())) {
            return;
        }
        if (tree.hasNode(clean)) {
            setStatus("§cEl ID '" + clean + "' ya existe", 3500L);
            return;
        }

        boolean wasRoot = node.getId().equalsIgnoreCase(tree.getRootNodeId());
        String oldId = node.getId();
        tree.getNodes().remove(oldId);
        node.setId(clean);
        tree.getNodes().put(clean, node);
        if (wasRoot) {
            tree.setRootNodeId(clean);
        }
        this.selectedNodeId = clean;
        this.pendingNodeIdInput = clean;
        this.isDirty = true;
        this.exitConfirmed = false;

        // Actualizar referencias en todos los nodos del árbol
        int updated = 0;
        for (DialogueNodeData other : tree.getNodes().values()) {
            for (DialogueOption opt : other.getResponses()) {
                if (oldId.equalsIgnoreCase(opt.getTargetNodeId())) {
                    opt.setTargetNodeId(clean);
                    updated++;
                }
            }
        }
        setStatus("§aID actualizado a: §e" + clean + (updated > 0 ? " §7(" + updated + " cables)" : ""), 4000L);
        rebuildWidgets();
    }

    private void saveTree() {
        // Consolidar renombrado de ID pendiente antes de serializar
        if (this.selectedNodeId != null && this.pendingNodeIdInput != null && this.tree.hasNode(this.selectedNodeId)) {
            DialogueNodeData node = this.tree.getNode(this.selectedNodeId);
            String clean = this.pendingNodeIdInput.trim().toLowerCase().replaceAll("[^a-z0-9_]", "");
            if (!clean.isEmpty() && !clean.equals(node.getId()) && !this.tree.hasNode(clean)) {
                applyNodeRename(node, clean);
            }
        }

        setStatus("§eGuardando...", 3000L);
        this.isDirty = false;
        this.exitConfirmed = false;
        String json = DialogueTreeManager.toJson(tree);
        ClientPlayNetworking.send(new Payloads.SaveDialogueTreePayload(tree.getId(), json));
    }

    private void centerCameraOnNode(DialogueNodeData node) {
        if (node == null) return;
        int canvasW = (this.selectedNodeId != null && tree.hasNode(this.selectedNodeId)) ? (this.width - INSPECTOR_WIDTH) : this.width;
        int canvasH = this.height - 28;
        int centerX = node.getEditorX() + NODE_WIDTH / 2;
        int centerY = node.getEditorY() + getNodeHeight(node) / 2;
        this.camX = (canvasW / 2.0) - centerX * zoom;
        this.camY = 28 + (canvasH / 2.0) - centerY * zoom;
        setStatus("§bCámara centrada en: §f" + node.getId(), 2500L);
    }

    private void deleteNode(String delId) {
        if (delId == null || delId.equalsIgnoreCase(tree.getRootNodeId())) return;
        tree.removeNode(delId);
        int cleaned = 0;
        for (DialogueNodeData other : tree.getNodes().values()) {
            for (DialogueOption opt : other.getResponses()) {
                if (delId.equalsIgnoreCase(opt.getTargetNodeId())) {
                    opt.setTargetNodeId("[EXIT]");
                    cleaned++;
                }
            }
        }
        this.selectedNodeId = null;
        this.confirmingDeleteNodeId = null;
        this.isDirty = true;
        this.exitConfirmed = false;
        closeDropdown();
        setStatus("§cEliminado: " + delId + (cleaned > 0 ? " §7(" + cleaned + " cables a [EXIT])" : ""), 4000L);
        rebuildWidgets();
    }

    public void rebuildWidgets() {
        this.clearWidgets();

        // Barra Superior de Control
        this.addRenderableWidget(Button.builder(Component.literal("§a+ Nodo"), btn -> {
            int canvasW = (selectedNodeId != null && tree.hasNode(selectedNodeId)) ? (this.width - INSPECTOR_WIDTH) : this.width;
            int spawnX = (int) ((-camX + canvasW / 2.0) / zoom - NODE_WIDTH / 2.0);
            int spawnY = (int) ((-camY + (this.height - 28) / 2.0 + 28) / zoom - 40);

            int count = tree.getNodes().size() + 1;
            String newId = "node_" + count;
            while (tree.hasNode(newId)) {
                count++;
                newId = "node_" + count;
            }

            DialogueNodeData newNode = new DialogueNodeData(newId, "Texto de la conversación...", spawnX, spawnY);
            newNode.addResponse(new DialogueOption(DialogueOption.generateId(), "Salir.", "[EXIT]"));
            tree.addNode(newNode);
            this.selectedNodeId = newId;
            this.inspectorScrollY = 0;
            this.isDirty = true;
            this.exitConfirmed = false;
            closeDropdown();
            setStatus("§aCreado nodo: " + newId, 3000L);
            rebuildWidgets();
        }).bounds(8, 4, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§e[Guardar]"), btn -> saveTree())
            .bounds(77, 4, 75, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§b[Probar]"), btn -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null) {
                mc.gui.setScreen(new DialoguePlayScreen(
                    -1,
                    this.tree.getDisplayName(),
                    "Previsualización (Admin)",
                    this.tree,
                    this.tree.getRootNodeId()
                ));
            }
        }).bounds(156, 4, 68, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§c[X] Salir"), btn -> {
            if (this.isDirty && !this.exitConfirmed) {
                this.exitConfirmed = true;
                setStatus("§c¡Hay cambios sin guardar! Pulsa Salir de nuevo o Ctrl+S.", 4000L);
                return;
            }
            if (this.parentScreen != null && this.minecraft != null) {
                this.minecraft.gui.setScreen(this.parentScreen);
            } else {
                this.onClose();
            }
        }).bounds(this.width - 65, 4, 58, 20).build());

        // Panel Inspector
        if (selectedNodeId != null && tree.hasNode(selectedNodeId)) {
            DialogueNodeData node = tree.getNode(selectedNodeId);
            int inspX = this.width - INSPECTOR_WIDTH + 8;
            int inspW = INSPECTOR_WIDTH - 16;

            this.addRenderableWidget(Button.builder(Component.literal("[X]"), btn -> {
                this.selectedNodeId = null;
                this.inspectorScrollY = 0;
                closeDropdown();
                rebuildWidgets();
            }).bounds(this.width - 24, 32, 16, 16).build());

            int curY = 52 - inspectorScrollY;

            boolean isRoot = node.getId().equalsIgnoreCase(tree.getRootNodeId());
            curY += 12;
            int idBoxW = inspW - 24;
            EditBox idBox = new EditBox(this.font, inspX, curY, idBoxW, 15, Component.literal("ID"));
            idBox.setValue(node.getId());
            this.pendingNodeIdInput = node.getId();
            idBox.setResponder(val -> this.pendingNodeIdInput = val);
            addInspectorWidget(idBox, curY, 15);

            Button applyIdBtn = Button.builder(Component.literal("[OK]"), btn -> {
                if (this.pendingNodeIdInput != null) {
                    applyNodeRename(node, this.pendingNodeIdInput);
                }
            }).bounds(inspX + idBoxW + 2, curY, 22, 15).build();
            addInspectorWidget(applyIdBtn, curY, 15);
            curY += 18;

            if (isRoot) {
                Button rootBadge = Button.builder(Component.literal("[*] Nodo Raíz"), btn -> {})
                    .bounds(inspX, curY, inspW, 15).build();
                rootBadge.active = false;
                addInspectorWidget(rootBadge, curY, 15);
            } else {
                Button setRootBtn = Button.builder(Component.literal("Hacer Nodo Inicial"), btn -> {
                    tree.setRootNodeId(node.getId());
                    setStatus("§aNodo inicial actualizado a: §e" + node.getId(), 3500L);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                    rebuildWidgets();
                }).bounds(inspX, curY, inspW, 15).build();
                addInspectorWidget(setRootBtn, curY, 15);
            }
            curY += 20;

            curY += 12;
            EditBox textBox = new EditBox(this.font, inspX, curY, inspW, 16, Component.literal("Texto NPC"));
            textBox.setMaxLength(512);
            textBox.setValue(node.getNpcText());
            textBox.setResponder(val -> {
                node.setNpcText(val);
                this.isDirty = true;
                this.exitConfirmed = false;
            });
            addInspectorWidget(textBox, curY, 16);
            curY += 28;

            curY += 12;
            EditBox actionBox = new EditBox(this.font, inspX, curY, inspW - 22, 15, Component.literal("Acción"));
            actionBox.setMaxLength(128);
            actionBox.setValue(node.getActionId() != null ? node.getActionId() : "");
            actionBox.setResponder(val -> {
                node.setActionId(val);
                this.isDirty = true;
                this.exitConfirmed = false;
            });
            addInspectorWidget(actionBox, curY, 15);

            Button nodePresetBtn = Button.builder(Component.literal("v"), btn -> {
                openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getActionPresets(), val -> {
                    actionBox.setValue(val);
                    node.setActionId(val);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                    rebuildWidgets();
                });
            }).bounds(inspX + inspW - 20, curY, 20, 15).build();
            addInspectorWidget(nodePresetBtn, curY, 15);
            curY += 20;

            String nodeAct = node.getActionId() != null ? node.getActionId().trim() : "";
            if (nodeAct.startsWith("screen:shop:") || nodeAct.startsWith("shop:") || "screen:shop".equalsIgnoreCase(nodeAct) || "shop".equalsIgnoreCase(nodeAct)) {
                String shopId = "default";
                if (nodeAct.startsWith("screen:shop:")) {
                    shopId = nodeAct.substring(12).trim();
                } else if (nodeAct.startsWith("shop:")) {
                    shopId = nodeAct.substring(5).trim();
                }
                if (shopId.isEmpty()) shopId = "default";
                final String finalShopId = shopId;
                Button configShopBtn = Button.builder(Component.literal("§6[Configurar tienda]"), btn -> {
                    ClientPlayNetworking.send(new Payloads.RequestOpenShopEditorPayload(finalShopId));
                }).bounds(inspX, curY, inspW, 16).build();
                addInspectorWidget(configShopBtn, curY, 16);
                curY += 18;
            }
            curY += 8;

            curY += 14;
            List<DialogueOption> responses = node.getResponses();
            for (int i = 0; i < responses.size(); i++) {
                final int optIdx = i;
                DialogueOption opt = responses.get(i);

                EditBox optTextBox = new EditBox(this.font, inspX, curY, inspW - 22, 14, Component.literal("Opción " + (i + 1)));
                optTextBox.setMaxLength(128);
                optTextBox.setValue(opt.getPlayerText());
                optTextBox.setResponder(val -> {
                    opt.setPlayerText(val);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                });
                addInspectorWidget(optTextBox, curY, 14);

                Button delBtn = Button.builder(Component.literal("§c[X]"), btn -> {
                    node.removeResponse(optIdx);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                    rebuildWidgets();
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(delBtn, curY, 14);
                curY += 16;

                EditBox targetBox = new EditBox(this.font, inspX + 38, curY, inspW - 38 - 22, 14, Component.literal("Destino"));
                targetBox.setMaxLength(64);
                targetBox.setValue(opt.getTargetNodeId());
                targetBox.setResponder(val -> {
                    String clean = val.trim();
                    if (clean.startsWith("screen:")) {
                        opt.setActionId(clean);
                        opt.setTargetNodeId("[EXIT]");
                    } else {
                        opt.setTargetNodeId(clean);
                    }
                    this.isDirty = true;
                    this.exitConfirmed = false;
                });
                addInspectorWidget(targetBox, curY, 14);

                Button targetPresetBtn = Button.builder(Component.literal("v"), btn -> {
                    openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getTargetPresets(), val -> {
                        opt.setTargetNodeId(val);
                        this.isDirty = true;
                        this.exitConfirmed = false;
                        rebuildWidgets();
                    });
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(targetPresetBtn, curY, 14);
                curY += 16;

                EditBox optActionBox = new EditBox(this.font, inspX + 38, curY, inspW - 38 - 22, 14, Component.literal("Acción"));
                optActionBox.setMaxLength(128);
                optActionBox.setValue(opt.getActionId() != null ? opt.getActionId() : "");
                optActionBox.setResponder(val -> {
                    opt.setActionId(val);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                });
                addInspectorWidget(optActionBox, curY, 14);

                Button optActionBtn = Button.builder(Component.literal("v"), btn -> {
                    openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getActionPresets(), val -> {
                        opt.setActionId(val);
                        this.isDirty = true;
                        this.exitConfirmed = false;
                        rebuildWidgets();
                    });
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(optActionBtn, curY, 14);
                curY += 20;

                String act = opt.getActionId() != null ? opt.getActionId().trim() : "";
                if (act.startsWith("screen:shop:") || act.startsWith("shop:") || "screen:shop".equalsIgnoreCase(act) || "shop".equalsIgnoreCase(act)) {
                    String shopId = "default";
                    if (act.startsWith("screen:shop:")) {
                        shopId = act.substring(12).trim();
                    } else if (act.startsWith("shop:")) {
                        shopId = act.substring(5).trim();
                    }
                    if (shopId.isEmpty()) shopId = "default";
                    final String finalShopId = shopId;
                    Button configShopBtn = Button.builder(Component.literal("§6[Configurar tienda]"), btn -> {
                        ClientPlayNetworking.send(new Payloads.RequestOpenShopEditorPayload(finalShopId));
                    }).bounds(inspX, curY, inspW, 16).build();
                    addInspectorWidget(configShopBtn, curY, 16);
                    curY += 18;
                }
            }

            Button addOptBtn = Button.builder(Component.literal("§a+ Respuesta"), btn -> {
                node.addResponse(new DialogueOption(DialogueOption.generateId(), "Nueva opción...", "[EXIT]"));
                this.isDirty = true;
                this.exitConfirmed = false;
                rebuildWidgets();
            }).bounds(inspX, curY, inspW, 16).build();
            addInspectorWidget(addOptBtn, curY, 16);
            curY += 20;

            if (!isRoot) {
                boolean isConfirming = node.getId().equals(this.confirmingDeleteNodeId);
                String delLabel = isConfirming ? "§c§l¿Confirmar borrado?" : "§cEliminar Nodo";
                Button delNodeBtn = Button.builder(Component.literal(delLabel), btn -> {
                    if (isConfirming) {
                        deleteNode(node.getId());
                    } else {
                        this.confirmingDeleteNodeId = node.getId();
                        rebuildWidgets();
                    }
                }).bounds(inspX, curY, inspW, 16).build();
                addInspectorWidget(delNodeBtn, curY, 16);
                curY += 20;
            }

            int contentBottom = curY + inspectorScrollY;
            int visibleBottom = this.height - 10;
            this.maxInspectorScroll = Math.max(0, contentBottom - visibleBottom);
        }
    }

    private void startPanning(double mx, double my) {
        this.isPanning = true;
        this.panStartX = mx;
        this.panStartY = my;
        this.camStartX = camX;
        this.camStartY = camY;
        this.draggingNodeId = null;
        this.draggingPinNodeId = null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        if (this.isDropdownOpen) {
            int totalH = dropdownItems.size() * 16 + 4;
            if (mx >= dropdownX && mx <= dropdownX + dropdownW && my >= dropdownY && my <= dropdownY + totalH) {
                int index = (int) ((my - dropdownY - 2) / 16);
                if (index >= 0 && index < dropdownItems.size()) {
                    DropdownItem item = dropdownItems.get(index);
                    if (dropdownCallback != null) {
                        dropdownCallback.accept(item.value);
                    }
                }
            }
            closeDropdown();
            return true;
        }

        if (my < 28) {
            return super.mouseClicked(event, doubleClick);
        }

        if (isOverInspector(mx, my)) {
            super.mouseClicked(event, doubleClick);
            return true;
        }

        // Panning explícito con Botón Secundario / Derecho o Botón Central
        if (isRightClick(event) || isMiddleClick(event)) {
            if (this.draggingPinNodeId != null) {
                this.draggingPinNodeId = null;
                this.draggingPinOptionIndex = -1;
                setStatus("§7Conexión cancelada", 2000L);
                return true;
            }
            startPanning(mx, my);
            return true;
        }

        // Interacciones con Clic Principal (Izquierdo) en coordenadas de mundo
        if (isLeftClick(event)) {
            double wx = (mx - camX) / zoom;
            double wy = (my - camY) / zoom;

            // 1. Comprobar Pines de Salida (arrastrar cable de conexión)
            for (DialogueNodeData node : tree.getNodes().values()) {
                int nx = node.getEditorX();
                int ny = node.getEditorY();
                boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
                int optStartY = ny + 18 + 22 + (hasAct ? 14 : 0);
                List<DialogueOption> opts = node.getResponses();

                for (int i = 0; i < opts.size(); i++) {
                    int oy = optStartY + i * 18;
                    int pinX = nx + NODE_WIDTH;
                    int pinY = oy + 8;
                    if (wx >= pinX - 16 && wx <= pinX + 12 && wy >= pinY - 9 && wy <= pinY + 9) {
                        this.draggingPinNodeId = node.getId();
                        this.draggingPinOptionIndex = i;
                        this.draggingNodeId = null;
                        this.isPanning = false;
                        return true;
                    }
                }
            }

            // 2. Comprobar Cuerpo de Nodo (seleccionar e iniciar arrastre del nodo)
            DialogueNodeData hitNode = getNodeAt(mx, my);
            if (hitNode != null) {
                this.draggingNodeId = hitNode.getId();
                this.nodeDragStartX = hitNode.getEditorX();
                this.nodeDragStartY = hitNode.getEditorY();
                this.mouseDragStartX = mx;
                this.mouseDragStartY = my;
                this.draggingPinNodeId = null;
                this.isPanning = false;

                if (!hitNode.getId().equals(this.selectedNodeId)) {
                    this.selectedNodeId = hitNode.getId();
                    this.confirmingDeleteNodeId = null;
                    this.inspectorScrollY = 0;
                    closeDropdown();
                    rebuildWidgets();
                }
                return true;
            }

            // 3. Clic izquierdo en espacio vacío del canvas -> Iniciar desplazamiento (panning)
            startPanning(mx, my);
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        double mx = event.x();
        double my = event.y();

        if (this.draggingPinNodeId != null) {
            return true;
        }

        if (this.draggingNodeId != null && tree.hasNode(this.draggingNodeId)) {
            DialogueNodeData node = tree.getNode(this.draggingNodeId);
            double dx = (mx - this.mouseDragStartX) / zoom;
            double dy = (my - this.mouseDragStartY) / zoom;
            node.setEditorX((int) (this.nodeDragStartX + dx));
            node.setEditorY((int) (this.nodeDragStartY + dy));
            this.isDirty = true;
            this.exitConfirmed = false;
            return true;
        }

        if (this.isPanning) {
            this.camX = this.camStartX + (mx - this.panStartX);
            this.camY = this.camStartY + (my - this.panStartY);
            return true;
        }

        if (isOverInspector(mx, my)) {
            return super.mouseDragged(event, deltaX, deltaY);
        }

        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        double mx = event.x();
        double my = event.y();

        if (this.draggingPinNodeId != null) {
            double wx = (mx - camX) / zoom;
            double wy = (my - camY) / zoom;
            DialogueNodeData target = getNodeAt(mx, my);

            // Si el cursor no está sobre el cuerpo principal del nodo, verificar si está cerca del pin de entrada (inPin)
            if (target == null) {
                for (DialogueNodeData node : tree.getNodes().values()) {
                    if (node.getId().equals(this.draggingPinNodeId)) continue;
                    int inPinX = node.getEditorX();
                    int inPinY = node.getEditorY() + 9;
                    if (Math.hypot(wx - inPinX, wy - inPinY) <= (24.0 / Math.min(zoom, 1.0))) {
                        target = node;
                        break;
                    }
                }
            }

            DialogueNodeData src = tree.getNode(this.draggingPinNodeId);
            if (src != null && this.draggingPinOptionIndex >= 0 && this.draggingPinOptionIndex < src.getResponses().size()) {
                DialogueOption opt = src.getResponses().get(this.draggingPinOptionIndex);
                if (target != null && !target.getId().equals(this.draggingPinNodeId)) {
                    opt.setTargetNodeId(target.getId());
                    setStatus("§a[OK] Conectado a: §e" + target.getId(), 3500L);
                    this.isDirty = true;
                    this.exitConfirmed = false;
                    rebuildWidgets();
                } else if (target == null) {
                    int srcX = src.getEditorX() + NODE_WIDTH;
                    boolean hasAct = src.getActionId() != null && !src.getActionId().isEmpty();
                    int srcY = src.getEditorY() + 40 + (hasAct ? 14 : 0) + this.draggingPinOptionIndex * 18 + 8;
                    if (Math.hypot(wx - srcX, wy - srcY) > 25) {
                        opt.setTargetNodeId("[EXIT]");
                        setStatus("§7Desconectado -> §a[EXIT]", 3000L);
                        this.isDirty = true;
                        this.exitConfirmed = false;
                        rebuildWidgets();
                    }
                }
            }
            this.draggingPinNodeId = null;
            this.draggingPinOptionIndex = -1;
            return true;
        }

        if (this.draggingNodeId != null) {
            this.draggingNodeId = null;
            return true;
        }

        if (this.isPanning) {
            double dist = Math.hypot(mx - this.panStartX, my - this.panStartY);
            if (isLeftClick(event) && dist < 4.0 && !isOverInspector(mx, my) && my >= 28) {
                if (this.selectedNodeId != null) {
                    this.selectedNodeId = null;
                    this.confirmingDeleteNodeId = null;
                    this.inspectorScrollY = 0;
                    closeDropdown();
                    rebuildWidgets();
                }
            }
            this.isPanning = false;
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isOverInspector(mouseX, mouseY) && maxInspectorScroll > 0) {
            this.inspectorScrollY = Math.max(0, Math.min(this.inspectorScrollY - (int) (verticalAmount * 22), maxInspectorScroll));
            rebuildWidgets();
            return true;
        }

        if (mouseY >= 28 && !isOverInspector(mouseX, mouseY)) {
            double worldX = (mouseX - camX) / zoom;
            double worldY = (mouseY - camY) / zoom;
            double zoomDelta = verticalAmount > 0 ? 1.15 : 0.85;
            double newZoom = Math.max(0.35, Math.min(2.0, zoom * zoomDelta));

            this.camX = mouseX - worldX * newZoom;
            this.camY = mouseY - worldY * newZoom;
            this.zoom = newZoom;
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.isDropdownOpen) {
            if (event.isEscape()) {
                closeDropdown();
                return true;
            }
        }

        if (this.draggingPinNodeId != null && event.isEscape()) {
            this.draggingPinNodeId = null;
            this.draggingPinOptionIndex = -1;
            setStatus("§7Conexión cancelada", 2000L);
            return true;
        }

        // Ctrl + S: Guardar directamente
        if (event.hasControlDown() && (event.key() == 83 || event.key() == 115)) {
            saveTree();
            return true;
        }

        // Dar prioridad a widgets con foco (cajas de texto EditBox)
        if (super.keyPressed(event)) {
            return true;
        }

        // Enter (257) o Keypad Enter (335): Aplicar renombrado de ID pendiente
        if (event.key() == 257 || event.key() == 335) {
            if (selectedNodeId != null && pendingNodeIdInput != null && tree.hasNode(selectedNodeId)) {
                DialogueNodeData node = tree.getNode(selectedNodeId);
                String clean = pendingNodeIdInput.trim().toLowerCase().replaceAll("[^a-z0-9_]", "");
                if (!clean.isEmpty() && !clean.equals(node.getId())) {
                    applyNodeRename(node, clean);
                    return true;
                }
            }
        }

        // F (70) o Home (268): Centrar cámara en nodo seleccionado o nodo raíz
        if (event.key() == 70 || event.key() == 268) {
            DialogueNodeData target = null;
            if (selectedNodeId != null && tree.hasNode(selectedNodeId)) {
                target = tree.getNode(selectedNodeId);
            } else if (tree.hasNode(tree.getRootNodeId())) {
                target = tree.getNode(tree.getRootNodeId());
            }
            if (target != null) {
                centerCameraOnNode(target);
                return true;
            }
        }

        // Supr / Delete (261): Eliminar nodo seleccionado (con doble confirmación)
        if (event.key() == 261) {
            if (selectedNodeId != null && tree.hasNode(selectedNodeId) && !selectedNodeId.equalsIgnoreCase(tree.getRootNodeId())) {
                if (selectedNodeId.equals(this.confirmingDeleteNodeId)) {
                    deleteNode(selectedNodeId);
                } else {
                    this.confirmingDeleteNodeId = selectedNodeId;
                    setStatus("§c¿Confirmar borrado de " + selectedNodeId + "? Pulsa Supr de nuevo.", 4000L);
                    rebuildWidgets();
                }
                return true;
            }
        }

        // Escape: Comprobar cambios sin guardar antes de salir
        if (event.isEscape()) {
            if (this.isDirty && !this.exitConfirmed) {
                this.exitConfirmed = true;
                setStatus("§c¡Hay cambios sin guardar! Pulsa Esc de nuevo o Ctrl+S.", 4000L);
                return true;
            }
            if (this.parentScreen != null && this.minecraft != null) {
                this.minecraft.gui.setScreen(this.parentScreen);
            } else {
                this.onClose();
            }
            return true;
        }

        return false;
    }

    private DialogueNodeData getNodeAt(double mx, double my) {
        if (isOverInspector(mx, my) || my < 28) {
            return null;
        }

        double wx = (mx - camX) / zoom;
        double wy = (my - camY) / zoom;

        if (selectedNodeId != null && tree.hasNode(selectedNodeId)) {
            DialogueNodeData sel = tree.getNode(selectedNodeId);
            if (isInsideNode(sel, wx, wy)) {
                return sel;
            }
        }

        for (DialogueNodeData node : tree.getNodes().values()) {
            if (selectedNodeId != null && node.getId().equals(selectedNodeId)) continue;
            if (isInsideNode(node, wx, wy)) {
                return node;
            }
        }
        return null;
    }

    private boolean isInsideNode(DialogueNodeData node, double wx, double wy) {
        int nx = node.getEditorX();
        int ny = node.getEditorY();
        int nh = getNodeHeight(node);
        return wx >= nx && wx <= nx + NODE_WIDTH && wy >= ny && wy <= ny + nh;
    }

    private int getNodeHeight(DialogueNodeData node) {
        boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
        return 18 + 22 + (hasAct ? 14 : 0) + node.getResponses().size() * 18 + 6;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        extractor.fill(0, 0, this.width, this.height, 0xFF10131A);

        int canvasRight = (this.selectedNodeId != null && tree.hasNode(this.selectedNodeId)) ? (this.width - INSPECTOR_WIDTH) : this.width;

        // Renderizar Canvas dentro de Scissor y Matriz de Cámara/Zoom
        extractor.enableScissor(0, 28, canvasRight, this.height);
        extractor.pose().pushMatrix();
        extractor.pose().translate((float) camX, (float) camY);
        extractor.pose().scale((float) zoom, (float) zoom);

        int wmx = (int) Math.round((mouseX - camX) / zoom);
        int wmy = (int) Math.round((mouseY - camY) / zoom);

        // Cuadrícula en espacio de mundo visible
        double minWX = -camX / zoom;
        double minWY = (28.0 - camY) / zoom;
        double maxWX = (canvasRight - camX) / zoom;
        double maxWY = (this.height - camY) / zoom;

        int gridStep = 32;
        int startGridX = (int) Math.floor(minWX / gridStep) * gridStep;
        int endGridX = (int) Math.ceil(maxWX / gridStep) * gridStep;
        int startGridY = (int) Math.floor(minWY / gridStep) * gridStep;
        int endGridY = (int) Math.ceil(maxWY / gridStep) * gridStep;

        for (int x = startGridX; x <= endGridX; x += gridStep) {
            extractor.fill(x, (int) minWY, x + 1, (int) maxWY, 0xFF161C26);
        }
        for (int y = startGridY; y <= endGridY; y += gridStep) {
            extractor.fill((int) minWX, y, (int) maxWX, y + 1, 0xFF161C26);
        }

        // Cables Bézier entre conexiones
        for (DialogueNodeData node : tree.getNodes().values()) {
            int nx = node.getEditorX();
            int ny = node.getEditorY();
            boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
            List<DialogueOption> opts = node.getResponses();

            for (int i = 0; i < opts.size(); i++) {
                DialogueOption opt = opts.get(i);
                int pinX = nx + NODE_WIDTH;
                int pinY = ny + 18 + 22 + (hasAct ? 14 : 0) + i * 18 + 8;

                if (!opt.isExit() && tree.hasNode(opt.getTargetNodeId())) {
                    DialogueNodeData target = tree.getNode(opt.getTargetNodeId());
                    int targetPinX = target.getEditorX();
                    int targetPinY = target.getEditorY() + 9;

                    boolean isSelected = node.getId().equals(this.selectedNodeId) || target.getId().equals(this.selectedNodeId);
                    int cableColor = isSelected ? 0xFFFFBE37 : 0xFF3399FF;
                    drawBezierCurve(extractor, pinX, pinY, targetPinX, targetPinY, cableColor);
                }
            }
        }

        // Cable activo en arrastre hacia el cursor
        if (this.draggingPinNodeId != null && tree.hasNode(this.draggingPinNodeId)) {
            DialogueNodeData src = tree.getNode(this.draggingPinNodeId);
            boolean hasAct = src.getActionId() != null && !src.getActionId().isEmpty();
            int pinX = src.getEditorX() + NODE_WIDTH;
            int pinY = src.getEditorY() + 18 + 22 + (hasAct ? 14 : 0) + this.draggingPinOptionIndex * 18 + 8;
            drawBezierCurve(extractor, pinX, pinY, wmx, wmy, 0xFFFFD700);
            extractor.fill(wmx - 3, wmy - 3, wmx + 4, wmy + 4, 0xFFFFD700);
        }

        // Dibujar nodos
        DialogueNodeData selectedNode = (selectedNodeId != null) ? tree.getNode(selectedNodeId) : null;
        for (DialogueNodeData node : tree.getNodes().values()) {
            if (node != selectedNode) {
                drawNode(extractor, node, wmx, wmy);
            }
        }
        if (selectedNode != null) {
            drawNode(extractor, selectedNode, wmx, wmy);
        }

        extractor.pose().popMatrix();
        extractor.disableScissor();

        // Panel Inspector lateral
        if (selectedNodeId != null && tree.hasNode(selectedNodeId)) {
            drawInspector(extractor);
        }

        // Barra superior de herramientas
        drawTopBar(extractor);

        super.extractRenderState(extractor, mouseX, mouseY, delta);

        // Menú emergente Dropdown
        if (this.isDropdownOpen && !dropdownItems.isEmpty()) {
            int totalH = dropdownItems.size() * 16 + 4;
            extractor.fill(dropdownX - 2, dropdownY - 2, dropdownX + dropdownW + 2, dropdownY + totalH + 2, 0x88000000);
            extractor.fill(dropdownX - 1, dropdownY - 1, dropdownX + dropdownW + 1, dropdownY + totalH + 1, 0xFF4A5C6E);
            extractor.fill(dropdownX, dropdownY, dropdownX + dropdownW, dropdownY + totalH, 0xF8101520);

            for (int i = 0; i < dropdownItems.size(); i++) {
                DropdownItem item = dropdownItems.get(i);
                int iy = dropdownY + 2 + i * 16;
                boolean hovered = (mouseX >= dropdownX && mouseX <= dropdownX + dropdownW && mouseY >= iy && mouseY < iy + 16);

                if (hovered) {
                    extractor.fill(dropdownX + 1, iy, dropdownX + dropdownW - 1, iy + 15, 0x80336699);
                }

                extractor.text(this.font, Component.literal(item.label), dropdownX + 6, iy + 4, hovered ? 0xFFFFFF55 : 0xFFDDDDDD, false);
            }
        }
    }

    private void drawNode(GuiGraphicsExtractor extractor, DialogueNodeData node, int mouseX, int mouseY) {
        int nx = node.getEditorX();
        int ny = node.getEditorY();
        int nh = getNodeHeight(node);
        boolean isSelected = node.getId().equals(this.selectedNodeId);
        boolean isRoot = node.getId().equalsIgnoreCase(tree.getRootNodeId());

        extractor.fill(nx + 2, ny + 2, nx + NODE_WIDTH + 2, ny + nh + 2, 0x66000000);
        extractor.fill(nx, ny, nx + NODE_WIDTH, ny + nh, 0xFA141923);

        int borderColor = isSelected ? 0xFFFFBE37 : (isRoot ? 0xFF44AA44 : 0xFF2A3645);
        extractor.outline(nx, ny, NODE_WIDTH, nh, borderColor);
        if (isSelected) {
            extractor.outline(nx + 1, ny + 1, NODE_WIDTH - 2, nh - 2, 0x66FFBE37);
        }

        int headerColor = isRoot ? 0xFF1E3A24 : (isSelected ? 0xFF352B16 : 0xFF1C2430);
        extractor.fill(nx + 1, ny + 1, nx + NODE_WIDTH - 1, ny + 18, headerColor);
        extractor.fill(nx + 1, ny + 18, nx + NODE_WIDTH - 1, ny + 19, borderColor);

        String nodeTitle = (isRoot ? "[*] " : "") + node.getId();
        if (nodeTitle.length() > 18) nodeTitle = nodeTitle.substring(0, 16) + "..";
        extractor.text(this.font, Component.literal(nodeTitle), nx + 6, ny + 5, isRoot ? 0xFF88FF88 : 0xFFFFBE37, false);

        int inPinX = nx;
        int inPinY = ny + 9;
        extractor.fill(inPinX - 3, inPinY - 3, inPinX + 3, inPinY + 3, isRoot ? 0xFF55FF55 : 0xFF3399FF);

        String text = node.getNpcText() != null ? node.getNpcText().replace("\n", " ") : "";
        if (text.length() > 24) text = text.substring(0, 22) + "..";
        extractor.text(this.font, Component.literal(text), nx + 6, ny + 22, 0xFFAAAAAA, false);

        int optStartY = ny + 18 + 22;

        boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
        if (hasAct) {
            extractor.fill(nx + 4, optStartY, nx + NODE_WIDTH - 4, optStartY + 12, 0x66332211);
            String actText = "[ACT] " + node.getActionId();
            if (actText.length() > 18) actText = actText.substring(0, 16) + "..";
            extractor.text(this.font, Component.literal("§6" + actText), nx + 7, optStartY + 2, 0xFFFFBE37, false);
            optStartY += 14;
        }

        List<DialogueOption> responses = node.getResponses();
        for (int i = 0; i < responses.size(); i++) {
            DialogueOption opt = responses.get(i);
            int oy = optStartY + i * 18;

            extractor.fill(nx + 4, oy, nx + NODE_WIDTH - 4, oy + 16, 0x44222E40);

            String pText = (i + 1) + ". " + opt.getPlayerText();
            if (pText.length() > 14) pText = pText.substring(0, 12) + "..";
            extractor.text(this.font, Component.literal("§f" + pText), nx + 6, oy + 4, 0xFFDDDDDD, false);

            int pinX = nx + NODE_WIDTH;
            int pinY = oy + 8;
            boolean isExit = opt.isExit();
            int pinColor = isExit ? 0xFF55FF55 : 0xFFFFBE37;

            boolean pinHovered = (mouseX >= pinX - 16 && mouseX <= pinX + 12 && mouseY >= pinY - 9 && mouseY <= pinY + 9);
            if (pinHovered) {
                extractor.fill(pinX - 5, pinY - 5, pinX + 6, pinY + 6, 0x66FFFFFF);
                extractor.fill(pinX - 3, pinY - 3, pinX + 4, pinY + 4, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§e->"), pinX - 14, oy + 4, 0xFFFFFF55, false);
            } else {
                extractor.fill(pinX - 3, pinY - 3, pinX + 4, pinY + 4, pinColor);
            }

            if (isExit && !pinHovered) {
                extractor.text(this.font, Component.literal("§a[X]"), nx + NODE_WIDTH - 22, oy + 4, 0xFF55FF55, false);
            }

            if (opt.getActionId() != null && !opt.getActionId().isBlank()) {
                int badgeX = isExit ? (nx + NODE_WIDTH - 38) : (nx + NODE_WIDTH - 26);
                extractor.text(this.font, Component.literal("§6[A]"), badgeX, oy + 4, 0xFFFFBE37, false);
            }
        }
    }

    private void drawBezierCurve(GuiGraphicsExtractor extractor, int x0, int y0, int x1, int y1, int color) {
        int deltaX = Math.max(30, Math.abs(x1 - x0) / 2);
        int prevX = x0;
        int prevY = y0;
        int segments = 22;

        for (int i = 1; i <= segments; i++) {
            float t = (float) i / (float) segments;
            float it = 1.0f - t;

            float px = it * it * it * x0
                    + 3 * it * it * t * (x0 + deltaX)
                    + 3 * it * t * t * (x1 - deltaX)
                    + t * t * t * x1;
            float py = it * it * it * y0
                    + 3 * it * it * t * y0
                    + 3 * it * t * t * y1
                    + t * t * t * y1;

            int currX = (int) px;
            int currY = (int) py;

            drawLine2D(extractor, prevX, prevY, currX, currY, color);
            prevX = currX;
            prevY = currY;
        }
    }

    private void drawLine2D(GuiGraphicsExtractor extractor, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        int x = x0;
        int y = y0;

        while (true) {
            extractor.fill(x, y, x + 2, y + 2, color);
            if ((x == x1 && y == y1) || (Math.abs(x - x1) <= 1 && Math.abs(y - y1) <= 1)) break;
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x += sx;
            }
            if (e2 < dx) {
                err += dx;
                y += sy;
            }
        }
    }

    private void drawInspector(GuiGraphicsExtractor extractor) {
        int ix = this.width - INSPECTOR_WIDTH;
        extractor.fill(ix, 28, this.width, this.height, 0xF80E121B);
        extractor.fill(ix, 28, ix + 1, this.height, 0xFF354455);

        extractor.fill(ix, 28, this.width, 48, 0xF0121722);
        extractor.fill(ix, 48, this.width, 49, 0xFF354455);
        extractor.text(this.font, Component.literal("§6§lINSPECTOR DE NODO"), ix + 10, 36, 0xFFFFBE37, false);

        DialogueNodeData node = tree.getNode(selectedNodeId);
        if (node == null) return;

        extractor.enableScissor(ix, 49, this.width, this.height);

        int inspX = ix + 8;
        int curY = 52 - inspectorScrollY;

        extractor.text(this.font, Component.literal("§7ID del Nodo:"), inspX, curY, 0xFFAAAAAA, false);
        curY += 12 + 38;

        extractor.text(this.font, Component.literal("§7Texto que dice el NPC:"), inspX, curY, 0xFFAAAAAA, false);
        curY += 12 + 28;

        extractor.text(this.font, Component.literal("§7Acción al entrar (opcional):"), inspX, curY, 0xFFAAAAAA, false);
        curY += 12 + 28;

        List<DialogueOption> responses = node.getResponses();
        extractor.text(this.font, Component.literal("§6Respuestas / Opciones (" + responses.size() + "):"), inspX, curY, 0xFFFFBE37, false);
        curY += 14;

        for (int i = 0; i < responses.size(); i++) {
            curY += 16;
            extractor.text(this.font, Component.literal("§7Dest:"), inspX + 2, curY + 3, 0xFF888888, false);
            curY += 16;
            extractor.text(this.font, Component.literal("§7Acc:"), inspX + 2, curY + 3, 0xFF888888, false);
            curY += 20;
        }

        extractor.disableScissor();

        if (maxInspectorScroll > 0) {
            int trackH = this.height - 52;
            int thumbH = Math.max(16, (int) ((float) trackH * trackH / (trackH + maxInspectorScroll)));
            int thumbY = 50 + (int) ((float) inspectorScrollY / maxInspectorScroll * (trackH - thumbH));
            extractor.fill(this.width - 3, 50, this.width - 1, this.height - 2, 0x44FFFFFF);
            extractor.fill(this.width - 4, thumbY, this.width - 1, thumbY + thumbH, 0xAAFFBE37);
        }
    }

    private void drawTopBar(GuiGraphicsExtractor extractor) {
        extractor.fill(0, 0, this.width, 28, 0xF0121722);
        extractor.fill(0, 28, this.width, 29, 0xFF354455);

        String dirtyMark = this.isDirty ? "§c* " : "";
        String title = dirtyMark + "§6Diálogo: §f" + tree.getDisplayName() + " §8(" + tree.getId() + ")";
        extractor.text(this.font, Component.literal(title), 232, 9, 0xFFFFFFFF, false);

        int zoomPct = (int) Math.round(this.zoom * 100);
        String zoomInfo = "§7Zoom: §b" + zoomPct + "% §8[Scroll/F]";
        int zoomX = Math.max(400, this.width - (selectedNodeId != null && tree.hasNode(selectedNodeId) ? INSPECTOR_WIDTH : 0) - 130);
        extractor.text(this.font, Component.literal(zoomInfo), zoomX, 9, 0xFFDDDDDD, false);

        long now = System.currentTimeMillis();
        if (now < this.statusEndTime && !this.statusMessage.isEmpty()) {
            int statX = zoomX - this.font.width(this.statusMessage) - 12;
            if (statX > 320) {
                extractor.text(this.font, Component.literal(this.statusMessage), statX, 9, 0xFFFFFF55, false);
            } else {
                extractor.text(this.font, Component.literal(this.statusMessage), 232, 19, 0xFFFFFF55, false);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
