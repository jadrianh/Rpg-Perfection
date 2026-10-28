package com.rpg.client.ui.editor;

import com.rpg.client.sound.NpcClientSoundHelper;
import com.rpg.client.ui.util.TextColorOption;
import com.rpg.entity.npc.registry.NpcModelRegistry;
import com.rpg.entity.npc.registry.NpcSoundRegistry;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class NpcSpawnScreen extends Screen {

    public enum Tab {
        GENERAL("General"),
        APPEARANCE("Apariencia 3D"),
        BEHAVIOR("Comportamiento");

        private final String label;
        Tab(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private final double targetX;
    private final double targetY;
    private final double targetZ;
    private final String dimension;

    private String selectedModel = NpcModelRegistry.FALLBACK_ID.toString();
    private String selectedTexture = "rpg-perfection:textures/entity/npc/steve_npc.png";
    private String currentName = "NPC";
    private String currentTitle = "";
    private String currentId = "";
    private String dialogueTreeId = "dialogue_default";
    private float scale = 1.0f;
    private float yaw;
    private boolean lookAtPlayer = true;
    private String selectedGroup = "default";
    private String selectedSound = "default";

    private Tab currentTab = Tab.GENERAL;
    private TextColorOption nameColorOption;
    private TextColorOption titleColorOption;

    public NpcSpawnScreen(Payloads.OpenNpcSpawnerPayload payload) {
        super(Component.literal("Colocar NPC"));
        this.targetX = payload.x();
        this.targetY = payload.y();
        this.targetZ = payload.z();
        this.yaw = payload.yaw();
        this.dimension = payload.dimension();
        this.nameColorOption = TextColorOption.fromText(this.currentName);
        this.titleColorOption = TextColorOption.fromText(this.currentTitle);
    }

    public NpcSpawnScreen() {
        super(Component.literal("Colocar NPC"));
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            this.targetX = mc.player.getX();
            this.targetY = mc.player.getY();
            this.targetZ = mc.player.getZ();
            this.yaw = mc.player.getYRot();
            this.dimension = mc.player.level().dimension().identifier().toString();
        } else {
            this.targetX = 0;
            this.targetY = 64;
            this.targetZ = 0;
            this.yaw = 0;
            this.dimension = "minecraft:overworld";
        }
        this.nameColorOption = TextColorOption.fromText(this.currentName);
        this.titleColorOption = TextColorOption.fromText(this.currentTitle);
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        if (this.currentId.isEmpty()) {
            this.currentId = "npc_" + (System.currentTimeMillis() % 100000);
        }
        if (this.nameColorOption == null) {
            this.nameColorOption = TextColorOption.fromText(this.currentName);
        }
        if (this.titleColorOption == null) {
            this.titleColorOption = TextColorOption.fromText(this.currentTitle);
        }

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
        int spawnBtnWidth = 120;
        int cancelBtnWidth = 80;
        int actionGap = 8;
        int totalActionWidth = spawnBtnWidth + cancelBtnWidth + actionGap;
        int actionStartX = centerX - (totalActionWidth / 2);

        this.addRenderableWidget(Button.builder(Component.literal("Colocar NPC"), btn -> spawnAndClose())
            .bounds(actionStartX, actionY, spawnBtnWidth, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Cancelar"), btn -> this.onClose())
            .bounds(actionStartX + spawnBtnWidth + actionGap, actionY, cancelBtnWidth, 20).build());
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
        nameBox.setValue(this.currentName);
        nameBox.setMaxLength(64);
        nameBox.setResponder(val -> {
            this.currentName = val;
            this.nameColorOption = TextColorOption.fromText(val);
        });
        this.addRenderableWidget(nameBox);

        Button nameColorBtn = Button.builder(Component.literal(this.nameColorOption.code() + this.nameColorOption.name()), btn -> {
            this.nameColorOption = TextColorOption.next(this.nameColorOption);
            btn.setMessage(Component.literal(this.nameColorOption.code() + this.nameColorOption.name()));
            String updated = TextColorOption.applyTo(nameBox.getValue(), this.nameColorOption);
            nameBox.setValue(updated);
            this.currentName = updated;
        }).bounds(x + inputWidth + 5, startY + 11, colorBtnWidth, rowHeight).build();
        this.addRenderableWidget(nameColorBtn);

        // 2. Title Tag input + Lateral Color Picker Button
        EditBox titleBox = new EditBox(this.font, x, startY + spacing + 11, inputWidth, rowHeight, Component.literal("Subtítulo"));
        titleBox.setValue(this.currentTitle);
        titleBox.setMaxLength(64);
        titleBox.setResponder(val -> {
            this.currentTitle = val;
            this.titleColorOption = TextColorOption.fromText(val);
        });
        this.addRenderableWidget(titleBox);

        Button titleColorBtn = Button.builder(Component.literal(this.titleColorOption.code() + this.titleColorOption.name()), btn -> {
            this.titleColorOption = TextColorOption.next(this.titleColorOption);
            btn.setMessage(Component.literal(this.titleColorOption.code() + this.titleColorOption.name()));
            String updated = TextColorOption.applyTo(titleBox.getValue(), this.titleColorOption);
            titleBox.setValue(updated);
            this.currentTitle = updated;
        }).bounds(x + inputWidth + 5, startY + spacing + 11, colorBtnWidth, rowHeight).build();
        this.addRenderableWidget(titleColorBtn);

        // 3. ID input + Dialogue Tree Button
        int idInputWidth = width - 75;
        EditBox idBox = new EditBox(this.font, x, startY + spacing * 2 + 11, idInputWidth, rowHeight, Component.literal("ID"));
        idBox.setValue(this.currentId);
        idBox.setMaxLength(32);
        idBox.setResponder(val -> this.currentId = val);
        this.addRenderableWidget(idBox);

        Button treeBtn = Button.builder(Component.literal("§e✏ Árbol"), btn -> {
            String effectiveId = (this.currentId != null && !this.currentId.isBlank())
                ? this.currentId.trim().toLowerCase()
                : ("npc_" + (System.currentTimeMillis() % 10000));
            if (this.currentId == null || this.currentId.isBlank()) {
                this.currentId = effectiveId;
                idBox.setValue(effectiveId);
            }
            String treeId = effectiveId + "_tree";
            this.dialogueTreeId = treeId;
            ClientPlayNetworking.send(new Payloads.RequestDialogueEditorPayload(treeId));
        }).bounds(x + idInputWidth + 5, startY + spacing * 2 + 11, 70, rowHeight).build();
        this.addRenderableWidget(treeBtn);
    }

    private void initAppearanceTab(int x, int startY, int spacing, int width) {
        int rowHeight = 20;

        // 1. Selector de Modelo 3D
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
                updateTextures();
                this.rebuildWidgets();
            });
        this.addRenderableWidget(modelBtn);

        // 2. Selector de Textura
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

        // 3. Selector de Tamaño / Escala (0.50x - 3.00x)
        List<Float> scaleOptions = new ArrayList<>(List.of(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f));
        if (!scaleOptions.contains(this.scale)) {
            scaleOptions.add(this.scale);
            scaleOptions.sort(Float::compareTo);
        }
        CycleButton<Float> scaleBtn = CycleButton.<Float>builder(s -> Component.literal(String.format(java.util.Locale.US, "%.2fx", s)), this.scale)
            .withValues(scaleOptions)
            .create(x, startY + spacing * 2 + 11, width, rowHeight, Component.literal("Tamaño"), (btn, val) -> this.scale = val);
        this.addRenderableWidget(scaleBtn);

        // 4. Input Yaw + Botón de paso rápido +45°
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

        // 1. Modo Mirada
        CycleButton<Boolean> lookModeBtn = CycleButton.<Boolean>builder(b -> Component.literal(b ? "Mirar al jugador" : "Estático"), this.lookAtPlayer)
            .withValues(List.of(true, false))
            .create(x, startY + 11, width, rowHeight, Component.literal("Modo Mirada"), (btn, val) -> this.lookAtPlayer = val);
        this.addRenderableWidget(lookModeBtn);

        // 2. Grupo de Reposo (Smart Sleep)
        List<String> groups = List.of("default", "indoor", "outdoor", "plaza");
        CycleButton<String> groupBtn = CycleButton.<String>builder(g -> Component.literal(g.toUpperCase()), this.selectedGroup)
            .withValues(groups)
            .create(x, startY + spacing + 11, width, rowHeight, Component.literal("Grupo Reposo"), (btn, val) -> this.selectedGroup = val);
        this.addRenderableWidget(groupBtn);

        // 3. Sonido al interactuar + Botón Preview
        int soundBtnWidth = width - 32;
        int previewBtnWidth = 28;
        NpcSoundRegistry.SoundEntry currentSound = NpcSoundRegistry.getById(this.selectedSound);

        CycleButton<NpcSoundRegistry.SoundEntry> soundBtn = CycleButton.<NpcSoundRegistry.SoundEntry>builder(
                entry -> Component.literal(entry.label()), currentSound)
            .withValues(NpcSoundRegistry.PRESETS)
            .create(x, startY + spacing * 2 + 11, soundBtnWidth, rowHeight, Component.literal("Sonido"), (btn, val) -> {
                this.selectedSound = val.id();
                NpcClientSoundHelper.playPreview(val);
            });
        this.addRenderableWidget(soundBtn);

        this.addRenderableWidget(Button.builder(Component.literal("🔊"), btn -> {
            NpcSoundRegistry.SoundEntry entry = NpcSoundRegistry.getById(this.selectedSound);
            NpcClientSoundHelper.playPreview(entry);
        }).bounds(x + soundBtnWidth + 4, startY + spacing * 2 + 11, previewBtnWidth, rowHeight).build());
    }

    private void updateTextures() {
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

    private void spawnAndClose() {
        String effectiveId = (this.currentId != null && !this.currentId.isBlank()) 
            ? this.currentId.trim() 
            : ("npc_" + (System.currentTimeMillis() % 100000));

        String effectiveTree = (this.dialogueTreeId != null && !this.dialogueTreeId.isBlank())
            ? this.dialogueTreeId.trim()
            : "dialogue_default";

        Payloads.SpawnNpcAtTargetPayload spawnPayload = new Payloads.SpawnNpcAtTargetPayload(
            effectiveId,
            this.currentName.trim(),
            this.currentTitle.trim(),
            effectiveTree,
            this.selectedModel,
            this.selectedTexture,
            this.targetX,
            this.targetY,
            this.targetZ,
            this.yaw,
            this.dimension,
            this.scale,
            this.lookAtPlayer,
            this.selectedGroup,
            this.selectedSound
        );

        ClientPlayNetworking.send(spawnPayload);
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        // Fondo oscuro traslúcido
        extractor.fill(0, 0, this.width, this.height, 0xD8101010);

        int centerX = this.width / 2;
        int contentStartY = 54;
        int spacing = 36;
        int fieldWidth = 220;
        int labelX = centerX - (fieldWidth / 2);

        // Título sobrio centrado
        extractor.centeredText(this.font, Component.literal("§f§lColocar NPC"), centerX, 7, 0xFFFFFFFF);

        // Subtítulo con destino y pestaña activa
        extractor.centeredText(this.font, Component.literal(String.format(java.util.Locale.US, "§7Destino: §f%.1f, %.1f, %.1f §8| §7Pestaña: §f%s", targetX, targetY, targetZ, this.currentTab.getLabel())), centerX, 16, 0xFFAAAAAA);

        switch (this.currentTab) {
            case GENERAL -> {
                extractor.text(this.font, Component.literal("§7Nombre visible:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Subtítulo / Rol (Opcional):"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7ID único y Árbol de Diálogo:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);

                // Recuadro informativo inferior
                int infoY = contentStartY + spacing * 3 + 4;
                extractor.fill(labelX, infoY, labelX + fieldWidth, infoY + 28, 0x55000000);
                extractor.text(this.font, Component.literal(String.format(java.util.Locale.US, "§7Bloque: §fX: %.1f  Y: %.1f  Z: %.1f", targetX, targetY, targetZ)), labelX + 6, infoY + 5, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Dimensión: §7" + dimension), labelX + 6, infoY + 16, 0xFFAAAAAA);
            }
            case APPEARANCE -> {
                extractor.text(this.font, Component.literal("§7Modelo 3D (AzureLib):"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Textura:"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Tamaño / Escala:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Rotación inicial (Yaw °):"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
            }
            case BEHAVIOR -> {
                extractor.text(this.font, Component.literal("§7Modo de seguimiento de mirada:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Grupo de reposo (Smart Sleep):"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Sonido al interactuar:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.centeredText(this.font, Component.literal("§8Sonido emitido al interactuar con el NPC en el mundo"), centerX, contentStartY + spacing * 2 + 34, 0xFF888888);
            }
        }

        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
