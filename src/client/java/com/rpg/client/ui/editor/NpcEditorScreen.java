package com.rpg.client.ui.editor;

import com.rpg.client.sound.NpcClientSoundHelper;
import com.rpg.client.ui.util.TextColorOption;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import com.rpg.entity.npc.registry.NpcSoundRegistry;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class NpcEditorScreen extends Screen {

    public enum Tab {
        GENERAL("General"),
        APPEARANCE("Apariencia 3D"),
        BEHAVIOR("Comportamiento");

        private final String label;
        Tab(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private final String npcId;
    private String name;
    private String title;
    private String dialogueTreeId;
    private String selectedModel;
    private String selectedTexture;
    private String selectedGroup;
    private int activationRange;
    private float scale;
    private float yaw;
    private boolean lookAtPlayer;
    private String interactionSound;

    private Tab currentTab = Tab.GENERAL;
    private TextColorOption nameColorOption;
    private TextColorOption titleColorOption;

    public NpcEditorScreen(Payloads.OpenNpcEditorPayload payload) {
        super(Component.literal("NPC Editor"));
        this.npcId = payload.npcId();
        this.name = payload.name();
        this.title = payload.title();
        this.dialogueTreeId = payload.dialogueTreeId();
        this.selectedModel = payload.model();
        this.selectedTexture = payload.texture();
        this.selectedGroup = payload.group() != null ? payload.group() : "default";
        this.activationRange = payload.activationRange();
        this.scale = payload.scale() > 0.05f ? payload.scale() : 1.0f;
        this.yaw = payload.yaw();
        this.lookAtPlayer = payload.lookAtPlayer();
        this.interactionSound = payload.interactionSound() != null ? payload.interactionSound() : "default";

        this.nameColorOption = TextColorOption.fromText(this.name);
        this.titleColorOption = TextColorOption.fromText(this.title);
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        // ==================== Navigation Tabs ====================
        int tabWidth = 104;
        int tabGap = 6;
        int totalTabsWidth = (tabWidth * 3) + (tabGap * 2);
        int tabStartX = centerX - (totalTabsWidth / 2);
        int tabY = 24;

        // Tab 1: General
        Component genLabel = Component.literal(this.currentTab == Tab.GENERAL ? "§f§lGeneral" : "§7General");
        this.addRenderableWidget(Button.builder(genLabel, btn -> switchTab(Tab.GENERAL))
            .bounds(tabStartX, tabY, tabWidth, 20).build());

        // Tab 2: Apariencia 3D
        Component appLabel = Component.literal(this.currentTab == Tab.APPEARANCE ? "§f§lApariencia 3D" : "§7Apariencia 3D");
        this.addRenderableWidget(Button.builder(appLabel, btn -> switchTab(Tab.APPEARANCE))
            .bounds(tabStartX + tabWidth + tabGap, tabY, tabWidth, 20).build());

        // Tab 3: Comportamiento
        Component behLabel = Component.literal(this.currentTab == Tab.BEHAVIOR ? "§f§lComportamiento" : "§7Comportamiento");
        this.addRenderableWidget(Button.builder(behLabel, btn -> switchTab(Tab.BEHAVIOR))
            .bounds(tabStartX + (tabWidth + tabGap) * 2, tabY, tabWidth, 20).build());

        // ==================== Tab Contents ====================
        int contentStartY = 54;
        int spacing = 36;
        int fieldWidth = 220;
        int fieldX = centerX - (fieldWidth / 2);

        switch (this.currentTab) {
            case GENERAL -> initGeneralTab(fieldX, contentStartY, spacing, fieldWidth);
            case APPEARANCE -> initAppearanceTab(fieldX, contentStartY, spacing, fieldWidth);
            case BEHAVIOR -> initBehaviorTab(fieldX, contentStartY, spacing, fieldWidth);
        }

        // ==================== Bottom Global Action Bar ====================
        int actionY = this.height - 28;
        int saveBtnWidth = 115;
        int cancelBtnWidth = 75;
        int deleteBtnWidth = 115;
        int actionGap = 6;
        int totalActionWidth = saveBtnWidth + cancelBtnWidth + deleteBtnWidth + (actionGap * 2);
        int actionStartX = centerX - (totalActionWidth / 2);

        // Guardar cambios
        this.addRenderableWidget(Button.builder(Component.literal("Guardar cambios"), btn -> saveAndClose())
            .bounds(actionStartX, actionY, saveBtnWidth, 20).build());

        // Cancelar
        this.addRenderableWidget(Button.builder(Component.literal("Cancelar"), btn -> this.onClose())
            .bounds(actionStartX + saveBtnWidth + actionGap, actionY, cancelBtnWidth, 20).build());

        // Eliminar NPC
        this.addRenderableWidget(Button.builder(Component.literal("§cEliminar NPC"), btn -> deleteNpc())
            .bounds(actionStartX + saveBtnWidth + cancelBtnWidth + (actionGap * 2), actionY, deleteBtnWidth, 20).build());
    }

    private void switchTab(Tab tab) {
        if (this.currentTab != tab) {
            this.currentTab = tab;
            this.rebuildWidgets();
        }
    }

    private void initGeneralTab(int x, int startY, int spacing, int width) {
        int rowHeight = 20;
        int inputWidth = width - 55;
        int colorBtnWidth = 50;

        // 1. Name input + Lateral Color Picker Button
        EditBox nameBox = new EditBox(this.font, x, startY + 11, inputWidth, rowHeight, Component.literal("Nombre"));
        nameBox.setValue(this.name);
        nameBox.setMaxLength(64);
        nameBox.setResponder(val -> {
            this.name = val;
            this.nameColorOption = TextColorOption.fromText(val);
        });
        this.addRenderableWidget(nameBox);

        Button nameColorBtn = Button.builder(Component.literal(this.nameColorOption.code() + this.nameColorOption.name()), btn -> {
            this.nameColorOption = TextColorOption.next(this.nameColorOption);
            btn.setMessage(Component.literal(this.nameColorOption.code() + this.nameColorOption.name()));
            String updated = TextColorOption.applyTo(nameBox.getValue(), this.nameColorOption);
            nameBox.setValue(updated);
            this.name = updated;
        }).bounds(x + inputWidth + 5, startY + 11, colorBtnWidth, rowHeight).build();
        this.addRenderableWidget(nameColorBtn);

        // 2. Title Tag input + Lateral Color Picker Button
        EditBox titleBox = new EditBox(this.font, x, startY + spacing + 11, inputWidth, rowHeight, Component.literal("Subtítulo"));
        titleBox.setValue(this.title);
        titleBox.setMaxLength(64);
        titleBox.setResponder(val -> {
            this.title = val;
            this.titleColorOption = TextColorOption.fromText(val);
        });
        this.addRenderableWidget(titleBox);

        Button titleColorBtn = Button.builder(Component.literal(this.titleColorOption.code() + this.titleColorOption.name()), btn -> {
            this.titleColorOption = TextColorOption.next(this.titleColorOption);
            btn.setMessage(Component.literal(this.titleColorOption.code() + this.titleColorOption.name()));
            String updated = TextColorOption.applyTo(titleBox.getValue(), this.titleColorOption);
            titleBox.setValue(updated);
            this.title = updated;
        }).bounds(x + inputWidth + 5, startY + spacing + 11, colorBtnWidth, rowHeight).build();
        this.addRenderableWidget(titleColorBtn);

        // 3. Dialogue Tree ID + Contextual Dialogue Tree Editor Button
        int treeInputWidth = width - 75;
        EditBox treeBox = new EditBox(this.font, x, startY + spacing * 2 + 11, treeInputWidth, rowHeight, Component.literal("Árbol"));
        treeBox.setValue(this.dialogueTreeId);
        treeBox.setMaxLength(128);
        treeBox.setResponder(val -> this.dialogueTreeId = val);
        this.addRenderableWidget(treeBox);

        Button editTreeBtn = Button.builder(Component.literal("§e✏ Árbol"), btn -> {
            String currentTree = (this.dialogueTreeId != null) ? this.dialogueTreeId.trim() : "";
            if (currentTree.isBlank()) {
                currentTree = (this.npcId != null && !this.npcId.isBlank()) ? this.npcId + "_tree" : "dialogue_default";
                this.dialogueTreeId = currentTree;
                treeBox.setValue(this.dialogueTreeId);
            }
            ClientPlayNetworking.send(new Payloads.RequestDialogueEditorPayload(currentTree));
        }).bounds(x + treeInputWidth + 5, startY + spacing * 2 + 11, 70, rowHeight).build();
        this.addRenderableWidget(editTreeBtn);
    }

    private void initAppearanceTab(int x, int startY, int spacing, int width) {
        int rowHeight = 20;

        // 1. 3D Model Selector
        List<String> modelIds = new ArrayList<>();
        for (var def : NpcModelRegistry.getAllModels()) {
            modelIds.add(def.id().toString());
        }
        if (!modelIds.contains(this.selectedModel)) {
            modelIds.add(this.selectedModel);
        }

        CycleButton<String> modelBtn = CycleButton.<String>builder(m -> Component.literal(NpcModelRegistry.getModel(m).displayName()), this.selectedModel)
            .withValues(modelIds)
            .create(x, startY + 11, width, rowHeight, Component.literal("Modelo 3D"), (btn, val) -> {
                this.selectedModel = val;
                updateTextureValues();
                this.rebuildWidgets();
            });
        this.addRenderableWidget(modelBtn);

        // 2. Texture Selector
        var modelDef = NpcModelRegistry.getModel(this.selectedModel);
        List<String> textures = new ArrayList<>();
        for (var tex : modelDef.availableTextures()) {
            textures.add(tex.toString());
        }
        if (textures.isEmpty() || !textures.contains(this.selectedTexture)) {
            if (!textures.contains(this.selectedTexture)) {
                textures.add(this.selectedTexture);
            }
        }

        CycleButton<String> textureBtn = CycleButton.<String>builder(t -> Component.literal(cleanTextureLabel(t)), this.selectedTexture)
            .withValues(textures)
            .create(x, startY + spacing + 11, width, rowHeight, Component.literal("Textura"), (btn, val) -> this.selectedTexture = val);
        this.addRenderableWidget(textureBtn);

        // 3. Size / Scale Selector (0.50x - 3.00x)
        List<Float> scaleOptions = new ArrayList<>(List.of(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f));
        if (!scaleOptions.contains(this.scale)) {
            scaleOptions.add(this.scale);
            scaleOptions.sort(Float::compareTo);
        }
        CycleButton<Float> scaleBtn = CycleButton.<Float>builder(s -> Component.literal(String.format(java.util.Locale.US, "%.2fx", s)), this.scale)
            .withValues(scaleOptions)
            .create(x, startY + spacing * 2 + 11, width, rowHeight, Component.literal("Tamaño"), (btn, val) -> this.scale = val);
        this.addRenderableWidget(scaleBtn);

        // 4. Rotation / Yaw Input + Quick 45° step button
        int yawBoxWidth = 160;
        int btnStepWidth = width - yawBoxWidth - 5;
        EditBox yawBox = new EditBox(this.font, x, startY + spacing * 3 + 11, yawBoxWidth, rowHeight, Component.literal("Yaw"));
        yawBox.setValue(String.valueOf(Math.round(this.yaw)));
        yawBox.setMaxLength(6);
        yawBox.setResponder(val -> {
            try { this.yaw = Float.parseFloat(val.trim()); } catch (Exception ignored) {}
        });
        this.addRenderableWidget(yawBox);

        this.addRenderableWidget(Button.builder(Component.literal("+45°"), btn -> {
            float next = (this.yaw + 45.0f) % 360.0f;
            if (next < 0) next += 360.0f;
            this.yaw = next;
            yawBox.setValue(String.valueOf(Math.round(next)));
        }).bounds(x + yawBoxWidth + 5, startY + spacing * 3 + 11, btnStepWidth, rowHeight).build());
    }

    private void initBehaviorTab(int x, int startY, int spacing, int width) {
        int rowHeight = 20;

        // 1. Look Mode
        CycleButton<Boolean> lookModeBtn = CycleButton.<Boolean>builder(b -> Component.literal(b ? "Mirar al jugador" : "Estático"), this.lookAtPlayer)
            .withValues(List.of(true, false))
            .create(x, startY + 11, width, rowHeight, Component.literal("Modo Mirada"), (btn, val) -> this.lookAtPlayer = val);
        this.addRenderableWidget(lookModeBtn);

        // 2. Sleep Group Selector
        List<String> groups = List.of("default", "indoor", "outdoor", "plaza");
        CycleButton<String> groupBtn = CycleButton.<String>builder(g -> Component.literal(g.toUpperCase()), this.selectedGroup)
            .withValues(groups)
            .create(x, startY + spacing + 11, width, rowHeight, Component.literal("Grupo Reposo"), (btn, val) -> this.selectedGroup = val);
        this.addRenderableWidget(groupBtn);

        // 3. Custom Activation Range (Blocks)
        EditBox rangeBox = new EditBox(this.font, x, startY + spacing * 2 + 11, width, rowHeight, Component.literal("Rango"));
        rangeBox.setValue(String.valueOf(this.activationRange));
        rangeBox.setMaxLength(4);
        rangeBox.setResponder(val -> {
            try { this.activationRange = Integer.parseInt(val.trim()); } catch (Exception ignored) {}
        });
        this.addRenderableWidget(rangeBox);

        // 4. Interaction Sound Selector + Preview Button
        int soundBtnWidth = width - 32;
        int previewBtnWidth = 28;
        NpcSoundRegistry.SoundEntry currentSound = NpcSoundRegistry.getById(this.interactionSound);

        CycleButton<NpcSoundRegistry.SoundEntry> soundBtn = CycleButton.<NpcSoundRegistry.SoundEntry>builder(
                entry -> Component.literal(entry.label()), currentSound)
            .withValues(NpcSoundRegistry.PRESETS)
            .create(x, startY + spacing * 3 + 11, soundBtnWidth, rowHeight, Component.literal("Sonido"), (btn, val) -> {
                this.interactionSound = val.id();
                NpcClientSoundHelper.playPreview(val);
            });
        this.addRenderableWidget(soundBtn);

        this.addRenderableWidget(Button.builder(Component.literal("🔊"), btn -> {
            NpcSoundRegistry.SoundEntry entry = NpcSoundRegistry.getById(this.interactionSound);
            NpcClientSoundHelper.playPreview(entry);
        }).bounds(x + soundBtnWidth + 4, startY + spacing * 3 + 11, previewBtnWidth, rowHeight).build());
    }

    private void updateTextureValues() {
        var modelDef = NpcModelRegistry.getModel(this.selectedModel);
        var textures = modelDef.availableTextures();
        if (!textures.isEmpty()) {
            this.selectedTexture = textures.get(0).toString();
        }
    }

    private String cleanTextureLabel(String path) {
        if (path == null) return "Default";
        int lastSlash = path.lastIndexOf('/');
        if (lastSlash >= 0) return path.substring(lastSlash + 1);
        return path;
    }

    private void saveAndClose() {
        Payloads.SaveNpcEditorPayload savePayload = new Payloads.SaveNpcEditorPayload(
            this.npcId,
            this.name.trim(),
            this.title.trim(),
            this.dialogueTreeId.trim(),
            this.selectedModel,
            this.selectedTexture,
            this.selectedGroup,
            this.activationRange,
            this.scale,
            this.yaw,
            this.lookAtPlayer,
            this.interactionSound
        );

        ClientPlayNetworking.send(savePayload);
        this.onClose();
    }

    private void deleteNpc() {
        ClientPlayNetworking.send(new Payloads.DeleteNpcPayload(this.npcId));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        // Dark translucent background (ARGB: 0xD8101010)
        extractor.fill(0, 0, this.width, this.height, 0xD8101010);

        int centerX = this.width / 2;
        int contentStartY = 54;
        int spacing = 36;
        int fieldWidth = 220;
        int labelX = centerX - (fieldWidth / 2);

        // Header Title (Sober white bold)
        extractor.centeredText(this.font, Component.literal("§f§lEditor de NPC"), centerX, 7, 0xFFFFFFFF);

        // Subtitle / Entity ID
        extractor.centeredText(this.font, Component.literal("§7ID: §f" + this.npcId + " §8| §7Pestaña: §f" + this.currentTab.getLabel()), centerX, 16, 0xFFAAAAAA);

        // Render Labels for the active tab
        switch (this.currentTab) {
            case GENERAL -> {
                extractor.text(this.font, Component.literal("§7Nombre visible:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Subtítulo / Rango:"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Árbol de Diálogo vinculado:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.centeredText(this.font, Component.literal("§8Vincula un ID de árbol para interacciones, misiones, tiendas o bancos"), centerX, contentStartY + spacing * 2 + 34, 0xFF777777);
            }
            case APPEARANCE -> {
                extractor.text(this.font, Component.literal("§7Modelo 3D (AzureLib):"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Textura:"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Tamaño / Escala:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Rotación (Yaw °):"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
                extractor.centeredText(this.font, Component.literal("§8Ajusta la orientación exacta o gira con el botón +45°"), centerX, contentStartY + spacing * 3 + 34, 0xFF777777);
            }
            case BEHAVIOR -> {
                extractor.text(this.font, Component.literal("§7Modo de seguimiento de mirada:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Grupo de reposo (Smart Sleep):"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Rango de activación (0 = Automático):"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Sonido al interactuar:"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
                extractor.centeredText(this.font, Component.literal("§8Sonido emitido al hablar o interactuar con el NPC."), centerX, contentStartY + spacing * 3 + 34, 0xFF888888);
            }
        }

        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
