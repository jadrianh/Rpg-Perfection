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
    private int statusTimer = 0;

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
        this.statusMessage = success ? "§a✔ " + message : "§c✖ " + message;
        this.statusTimer = 80;
    }

    private boolean isOverInspector(double mx, double my) {
        return this.selectedNodeId != null && mx >= this.width - INSPECTOR_WIDTH && my >= 28;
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
        list.add(new DropdownItem("§7[Ninguno] §8(Vaciar)", "", "Sin comando ni acción"));
        list.add(new DropdownItem("§e§lscreen:gravestones §8(Tumbas)", "screen:gravestones", "Abrir interfaz de Tumbas Activas"));
        list.add(new DropdownItem("§6screen:blacksmith §8(Forja)", "screen:blacksmith", "Abrir la Forja del Herrero"));
        list.add(new DropdownItem("§bscreen:salvage §8(Reciclaje)", "screen:salvage", "Abrir Reciclaje de ítems"));
        list.add(new DropdownItem("§dcmd:say ¡Hola aventurero!", "cmd:say ¡Hola aventurero!", "Ejecutar comando del servidor"));
        list.add(new DropdownItem("§dcmd:give @p emerald 5", "cmd:give @p emerald 5", "Ejemplo de recompensa /give"));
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
        if (wy >= 48 && wy + wh <= this.height) {
            this.addRenderableWidget(widget);
        } else {
            widget.visible = false;
            widget.active = false;
            this.addRenderableWidget(widget);
        }
    }

    public void rebuildWidgets() {
        this.clearWidgets();

        // Barra Superior de Control
        this.addRenderableWidget(Button.builder(Component.literal("§a+ Nodo"), btn -> {
            int spawnX = (int) (-camX + (this.width - (selectedNodeId != null ? INSPECTOR_WIDTH : 0)) / 2 - NODE_WIDTH / 2);
            int spawnY = (int) (-camY + this.height / 2 - 40);

            int count = tree.getNodes().size() + 1;
            String newId = "node_" + count;
            while (tree.hasNode(newId)) {
                count++;
                newId = "node_" + count;
            }

            DialogueNodeData newNode = new DialogueNodeData(newId, "Texto de la conversación...", spawnX, spawnY);
            newNode.addResponse(new DialogueOption("opt_exit", "Salir.", "[EXIT]"));
            tree.addNode(newNode);
            this.selectedNodeId = newId;
            this.inspectorScrollY = 0;
            closeDropdown();
            this.statusMessage = "§aCreado nodo: " + newId;
            this.statusTimer = 60;
            rebuildWidgets();
        }).bounds(8, 4, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§e💾 Guardar"), btn -> {
            this.statusMessage = "§eGuardando...";
            this.statusTimer = 100;
            String json = DialogueTreeManager.toJson(tree);
            ClientPlayNetworking.send(new Payloads.SaveDialogueTreePayload(tree.getId(), json));
        }).bounds(77, 4, 75, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("§b▶ Probar"), btn -> {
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

        this.addRenderableWidget(Button.builder(Component.literal("§c✕ Salir"), btn -> {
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

            this.addRenderableWidget(Button.builder(Component.literal("✕"), btn -> {
                this.selectedNodeId = null;
                this.inspectorScrollY = 0;
                closeDropdown();
                rebuildWidgets();
            }).bounds(this.width - 24, 32, 16, 16).build());

            int curY = 52 - inspectorScrollY;

            boolean isRoot = node.getId().equalsIgnoreCase(tree.getRootNodeId());
            curY += 12;
            EditBox idBox = new EditBox(this.font, inspX, curY, inspW, 15, Component.literal("ID"));
            idBox.setValue(node.getId());
            idBox.setEditable(!isRoot);
            if (!isRoot) {
                idBox.setResponder(val -> {
                    String clean = val.trim().toLowerCase().replaceAll("[^a-z0-9_]", "");
                    if (!clean.isEmpty() && !clean.equals(node.getId()) && !tree.hasNode(clean)) {
                        String oldId = node.getId();
                        tree.getNodes().remove(oldId);
                        node.setId(clean);
                        tree.getNodes().put(clean, node);
                        this.selectedNodeId = clean;
                        for (DialogueNodeData other : tree.getNodes().values()) {
                            for (DialogueOption opt : other.getResponses()) {
                                if (oldId.equals(opt.getTargetNodeId())) {
                                    opt.setTargetNodeId(clean);
                                }
                            }
                        }
                    }
                });
            }
            addInspectorWidget(idBox, curY, 15);
            curY += 27;

            curY += 12;
            EditBox textBox = new EditBox(this.font, inspX, curY, inspW, 16, Component.literal("Texto NPC"));
            textBox.setMaxLength(512);
            textBox.setValue(node.getNpcText());
            textBox.setResponder(node::setNpcText);
            addInspectorWidget(textBox, curY, 16);
            curY += 28;

            curY += 12;
            EditBox actionBox = new EditBox(this.font, inspX, curY, inspW - 22, 15, Component.literal("Acción"));
            actionBox.setMaxLength(128);
            actionBox.setValue(node.getActionId() != null ? node.getActionId() : "");
            actionBox.setResponder(node::setActionId);
            addInspectorWidget(actionBox, curY, 15);

            Button nodePresetBtn = Button.builder(Component.literal("▼"), btn -> {
                openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getActionPresets(), val -> {
                    actionBox.setValue(val);
                    node.setActionId(val);
                    rebuildWidgets();
                });
            }).bounds(inspX + inspW - 20, curY, 20, 15).build();
            addInspectorWidget(nodePresetBtn, curY, 15);
            curY += 28;

            curY += 14;
            List<DialogueOption> responses = node.getResponses();
            for (int i = 0; i < responses.size(); i++) {
                final int optIdx = i;
                DialogueOption opt = responses.get(i);

                EditBox optTextBox = new EditBox(this.font, inspX, curY, inspW - 22, 14, Component.literal("Opción " + (i + 1)));
                optTextBox.setMaxLength(128);
                optTextBox.setValue(opt.getPlayerText());
                optTextBox.setResponder(opt::setPlayerText);
                addInspectorWidget(optTextBox, curY, 14);

                Button delBtn = Button.builder(Component.literal("§c✕"), btn -> {
                    node.removeResponse(optIdx);
                    rebuildWidgets();
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(delBtn, curY, 14);
                curY += 16;

                EditBox targetBox = new EditBox(this.font, inspX + 38, curY, inspW - 38 - 22, 14, Component.literal("Destino"));
                targetBox.setMaxLength(64);
                targetBox.setValue(opt.getTargetNodeId());
                targetBox.setResponder(val -> {
                    String clean = val.trim();
                    if (clean.startsWith("screen:") || clean.startsWith("cmd:") || clean.startsWith("/")) {
                        opt.setActionId(clean);
                        opt.setTargetNodeId("[EXIT]");
                    } else {
                        opt.setTargetNodeId(clean);
                    }
                });
                addInspectorWidget(targetBox, curY, 14);

                Button targetPresetBtn = Button.builder(Component.literal("▼"), btn -> {
                    openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getTargetPresets(), val -> {
                        opt.setTargetNodeId(val);
                        rebuildWidgets();
                    });
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(targetPresetBtn, curY, 14);
                curY += 16;

                EditBox optActionBox = new EditBox(this.font, inspX + 38, curY, inspW - 38 - 22, 14, Component.literal("Comando"));
                optActionBox.setMaxLength(128);
                optActionBox.setValue(opt.getActionId() != null ? opt.getActionId() : "");
                optActionBox.setResponder(opt::setActionId);
                addInspectorWidget(optActionBox, curY, 14);

                Button optActionBtn = Button.builder(Component.literal("▼"), btn -> {
                    openDropdown(btn.getX() - 140, btn.getY() + 16, 160, getActionPresets(), val -> {
                        opt.setActionId(val);
                        rebuildWidgets();
                    });
                }).bounds(inspX + inspW - 20, curY, 20, 14).build();
                addInspectorWidget(optActionBtn, curY, 14);
                curY += 20;
            }

            Button addOptBtn = Button.builder(Component.literal("§a+ Respuesta"), btn -> {
                int nextIdx = node.getResponses().size() + 1;
                node.addResponse(new DialogueOption("opt_" + nextIdx, "Nueva opción...", "[EXIT]"));
                rebuildWidgets();
            }).bounds(inspX, curY, inspW, 16).build();
            addInspectorWidget(addOptBtn, curY, 16);
            curY += 20;

            if (!isRoot) {
                Button delNodeBtn = Button.builder(Component.literal("§c🗑 Eliminar Nodo"), btn -> {
                    tree.removeNode(node.getId());
                    this.selectedNodeId = null;
                    closeDropdown();
                    rebuildWidgets();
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
        int btn = event.button();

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

        // Panning explícito con Botón Central (2) o Botón Secundario / Derecho (3)
        if (btn == 2 || btn == 3) {
            startPanning(mx, my);
            return true;
        }

        // Interacciones con Clic Principal (Izquierdo)
        // 1. Comprobar Pines de Salida (arrastrar cable de conexión)
        for (DialogueNodeData node : tree.getNodes().values()) {
            int nx = (int) (camX + node.getEditorX());
            int ny = (int) (camY + node.getEditorY());
            boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
            int optStartY = ny + 18 + 22 + (hasAct ? 14 : 0);
            List<DialogueOption> opts = node.getResponses();

            for (int i = 0; i < opts.size(); i++) {
                int oy = optStartY + i * 18;
                int pinX = nx + NODE_WIDTH;
                int pinY = oy + 8;
                if (mx >= pinX - 16 && mx <= pinX + 12 && my >= pinY - 9 && my <= pinY + 9) {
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
                this.inspectorScrollY = 0;
                closeDropdown();
                rebuildWidgets();
            }
            return true;
        }

        // 3. Clic en espacio vacío del canvas -> Iniciar desplazamiento (panning)
        startPanning(mx, my);
        return true;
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
            double dx = mx - this.mouseDragStartX;
            double dy = my - this.mouseDragStartY;
            node.setEditorX((int) (this.nodeDragStartX + dx));
            node.setEditorY((int) (this.nodeDragStartY + dy));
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
            DialogueNodeData target = getNodeAt(mx, my);

            // Si el cursor no está sobre el cuerpo principal del nodo, verificar si está cerca del pin de entrada (inPin)
            if (target == null) {
                for (DialogueNodeData node : tree.getNodes().values()) {
                    if (node.getId().equals(this.draggingPinNodeId)) continue;
                    int inPinX = (int) (camX + node.getEditorX());
                    int inPinY = (int) (camY + node.getEditorY() + 9);
                    if (Math.hypot(mx - inPinX, my - inPinY) <= 24) {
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
                    this.statusMessage = "§a✔ Conectado a: §e" + target.getId();
                    this.statusTimer = 80;
                    rebuildWidgets();
                } else if (target == null) {
                    int srcX = (int) (camX + src.getEditorX() + NODE_WIDTH);
                    boolean hasAct = src.getActionId() != null && !src.getActionId().isEmpty();
                    int srcY = (int) (camY + src.getEditorY() + 40 + (hasAct ? 14 : 0) + this.draggingPinOptionIndex * 18 + 8);
                    if (Math.hypot(mx - srcX, my - srcY) > 25) {
                        opt.setTargetNodeId("[EXIT]");
                        this.statusMessage = "§7Desconectado -> §a[EXIT]";
                        this.statusTimer = 60;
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
            if (dist < 4.0 && !isOverInspector(mx, my) && my >= 28) {
                if (this.selectedNodeId != null) {
                    this.selectedNodeId = null;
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
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256) {
            if (this.isDropdownOpen) {
                closeDropdown();
                return true;
            }
        }
        return super.keyPressed(event);
    }

    private DialogueNodeData getNodeAt(double mx, double my) {
        if (isOverInspector(mx, my) || my < 28) {
            return null;
        }

        if (selectedNodeId != null && tree.hasNode(selectedNodeId)) {
            DialogueNodeData sel = tree.getNode(selectedNodeId);
            if (isInsideNode(sel, mx, my)) {
                return sel;
            }
        }

        for (DialogueNodeData node : tree.getNodes().values()) {
            if (selectedNodeId != null && node.getId().equals(selectedNodeId)) continue;
            if (isInsideNode(node, mx, my)) {
                return node;
            }
        }
        return null;
    }

    private boolean isInsideNode(DialogueNodeData node, double mx, double my) {
        int nx = (int) (camX + node.getEditorX());
        int ny = (int) (camY + node.getEditorY());
        int nh = getNodeHeight(node);
        return mx >= nx && mx <= nx + NODE_WIDTH && my >= ny && my <= ny + nh;
    }

    private int getNodeHeight(DialogueNodeData node) {
        boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
        return 18 + 22 + (hasAct ? 14 : 0) + node.getResponses().size() * 18 + 6;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        extractor.fill(0, 0, this.width, this.height, 0xFF10131A);

        int gridStep = 32;
        int startGridX = (int) (camX % gridStep);
        int startGridY = (int) (camY % gridStep);
        for (int x = startGridX; x < this.width; x += gridStep) {
            extractor.fill(x, 28, x + 1, this.height, 0xFF161C26);
        }
        for (int y = startGridY; y < this.height; y += gridStep) {
            if (y >= 28) {
                extractor.fill(0, y, this.width, y + 1, 0xFF161C26);
            }
        }

        // Cables Bézier entre conexiones
        for (DialogueNodeData node : tree.getNodes().values()) {
            int nx = (int) (camX + node.getEditorX());
            int ny = (int) (camY + node.getEditorY());
            boolean hasAct = node.getActionId() != null && !node.getActionId().isEmpty();
            List<DialogueOption> opts = node.getResponses();

            for (int i = 0; i < opts.size(); i++) {
                DialogueOption opt = opts.get(i);
                int pinX = nx + NODE_WIDTH;
                int pinY = ny + 18 + 22 + (hasAct ? 14 : 0) + i * 18 + 8;

                if (!opt.isExit() && tree.hasNode(opt.getTargetNodeId())) {
                    DialogueNodeData target = tree.getNode(opt.getTargetNodeId());
                    int targetPinX = (int) (camX + target.getEditorX());
                    int targetPinY = (int) (camY + target.getEditorY() + 9);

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
            int pinX = (int) (camX + src.getEditorX() + NODE_WIDTH);
            int pinY = (int) (camY + src.getEditorY() + 18 + 22 + (hasAct ? 14 : 0) + this.draggingPinOptionIndex * 18 + 8);
            drawBezierCurve(extractor, pinX, pinY, mouseX, mouseY, 0xFFFFD700);
            extractor.fill(mouseX - 3, mouseY - 3, mouseX + 4, mouseY + 4, 0xFFFFD700);
        }

        // Dibujar nodos
        DialogueNodeData selectedNode = (selectedNodeId != null) ? tree.getNode(selectedNodeId) : null;
        for (DialogueNodeData node : tree.getNodes().values()) {
            if (node != selectedNode) {
                drawNode(extractor, node, mouseX, mouseY);
            }
        }
        if (selectedNode != null) {
            drawNode(extractor, selectedNode, mouseX, mouseY);
        }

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
        int nx = (int) (camX + node.getEditorX());
        int ny = (int) (camY + node.getEditorY());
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

        String nodeTitle = (isRoot ? "★ " : "✦ ") + node.getId();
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
            extractor.fill(nx + 4, optStartY, nx + NODE_WIDTH - 4, optStartY + 12, 0x66331144);
            String actText = "⚡ " + node.getActionId();
            if (actText.length() > 18) actText = actText.substring(0, 16) + "..";
            extractor.text(this.font, Component.literal("§d" + actText), nx + 7, optStartY + 2, 0xFFDDAAEE, false);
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
                extractor.text(this.font, Component.literal("§e⚡"), pinX - 14, oy + 4, 0xFFFFFF55, false);
            } else {
                extractor.fill(pinX - 3, pinY - 3, pinX + 4, pinY + 4, pinColor);
            }

            if (isExit && !pinHovered) {
                extractor.text(this.font, Component.literal("§a[X]"), nx + NODE_WIDTH - 22, oy + 4, 0xFF55FF55, false);
            }

            if (opt.getActionId() != null && !opt.getActionId().isBlank()) {
                int badgeX = isExit ? (nx + NODE_WIDTH - 34) : (nx + NODE_WIDTH - 22);
                extractor.text(this.font, Component.literal("§d⚡"), badgeX, oy + 4, 0xFFFF77FF, false);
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
            if (x == x1 && y == y1) break;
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
        curY += 12 + 27;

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
            extractor.text(this.font, Component.literal("§dCmd:"), inspX + 2, curY + 3, 0xFFCC88DD, false);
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

        String title = "§6✦ Diálogo: §f" + tree.getDisplayName() + " §8(" + tree.getId() + ")";
        extractor.text(this.font, Component.literal(title), 232, 9, 0xFFFFFFFF, false);

        if (statusTimer > 0 && !statusMessage.isEmpty()) {
            statusTimer--;
            extractor.text(this.font, Component.literal(statusMessage), this.width - 240, 9, 0xFFFFFF55, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
