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
import java.util.UUID;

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
    private String dialogueTreeId = "";
    private float scale = 1.0f;
    private float yaw;
    private float pitch = 0.0f;
    private int activationRange = 6;
    private boolean lookAtPlayer = true;
    private int nameplateMode = 0; // 0: Siempre visible, 1: Al apuntar (Hover), 2: Oculta
    private boolean noGravity = false;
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
        this.pitch = payload.pitch();
        this.dimension = payload.dimension();
        this.currentId = UUID.randomUUID().toString();
        this.dialogueTreeId = this.currentId + "_tree";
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
            this.pitch = mc.player.getXRot();
            this.dimension = mc.player.level().dimension().identifier().toString();
        } else {
            this.targetX = 0;
            this.targetY = 64;
            this.targetZ = 0;
            this.yaw = 0;
            this.pitch = 0;
            this.dimension = "minecraft:overworld";
        }
        this.currentId = UUID.randomUUID().toString();
        this.dialogueTreeId = this.currentId + "_tree";
        this.nameColorOption = TextColorOption.fromText(this.currentName);
        this.titleColorOption = TextColorOption.fromText(this.currentTitle);
    }

    @Override
    protected void init() {
        NpcModelRegistry.ensureLoaded();
        int centerX = this.width / 2;

        if (this.currentId.isEmpty()) {
            this.currentId = UUID.randomUUID().toString();
        }
        if (this.dialogueTreeId.isEmpty() || "dialogue_default".equals(this.dialogueTreeId)) {
            this.dialogueTreeId = this.currentId + "_tree";
        }
        if (this.nameColorOption == null) {
            this.nameColorOption = TextColorOption.fromText(this.currentName);
        }
        if (this.titleColorOption == null) {
            this.titleColorOption = TextColorOption.fromText(this.currentTitle);
        }

        // ==================== Pestañas Superiores ====================
        int tabWidth = 104;
        int tabGap = 6;
        int totalTabsWidth = (tabWidth * 3) + (tabGap * 2);
        int tabStartX = centerX - (totalTabsWidth / 2);
        int tabY = 22;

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

        // ==================== Contenido de la Pestaña ====================
        int contentStartY = 48;
        int spacing = 34;
        int fieldWidth = 240;
        int fieldX = centerX - (fieldWidth / 2);

        switch (this.currentTab) {
            case GENERAL -> initGeneralTab(fieldX, contentStartY, spacing, fieldWidth);
            case APPEARANCE -> initAppearanceTab(fieldX, contentStartY, spacing, fieldWidth);
            case BEHAVIOR -> initBehaviorTab(fieldX, contentStartY, spacing, fieldWidth);
        }

        // ==================== Barra Global Inferior ====================
        int actionY = this.height - 26;
        int spawnBtnWidth = 130;
        int cancelBtnWidth = 80;
        int actionGap = 8;
        int totalActionWidth = spawnBtnWidth + cancelBtnWidth + actionGap;
        int actionStartX = centerX - (totalActionWidth / 2);

        this.addRenderableWidget(Button.builder(Component.literal("§aColocar NPC"), btn -> spawnAndClose())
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

        // 1. Nombre visible + Selector lateral de color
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

        // 2. Subtítulo / Rol + Selector lateral de color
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

        // 3. ID Único (UUID) + Botón Regenerar UUID
        int uuidBtnWidth = 50;
        int uuidBoxWidth = width - uuidBtnWidth - 5;
        EditBox idBox = new EditBox(this.font, x, startY + spacing * 2 + 11, uuidBoxWidth, rowHeight, Component.literal("UUID"));
        idBox.setValue(this.currentId);
        idBox.setMaxLength(64);
        idBox.setResponder(val -> {
            this.currentId = val;
            if (this.dialogueTreeId == null || this.dialogueTreeId.isBlank() || this.dialogueTreeId.endsWith("_tree")) {
                this.dialogueTreeId = val.trim() + "_tree";
            }
        });
        this.addRenderableWidget(idBox);

        this.addRenderableWidget(Button.builder(Component.literal("UUID"), btn -> {
            String freshUuid = UUID.randomUUID().toString();
            this.currentId = freshUuid;
            idBox.setValue(freshUuid);
            this.dialogueTreeId = freshUuid + "_tree";
            this.rebuildWidgets();
        }).bounds(x + uuidBoxWidth + 5, startY + spacing * 2 + 11, uuidBtnWidth, rowHeight).build());

        // 4. Árbol de Diálogo + Botón [✏ Árbol]
        int treeBtnWidth = 70;
        int treeBoxWidth = width - treeBtnWidth - 5;
        EditBox treeBox = new EditBox(this.font, x, startY + spacing * 3 + 11, treeBoxWidth, rowHeight, Component.literal("Árbol"));
        treeBox.setValue(this.dialogueTreeId);
        treeBox.setMaxLength(128);
        treeBox.setResponder(val -> this.dialogueTreeId = val);
        this.addRenderableWidget(treeBox);

        Button treeBtn = Button.builder(Component.literal("§e✏ Árbol"), btn -> {
            String effectiveId = (this.currentId != null && !this.currentId.isBlank())
                ? this.currentId.trim()
                : UUID.randomUUID().toString();
            if (this.currentId == null || this.currentId.isBlank()) {
                this.currentId = effectiveId;
                idBox.setValue(effectiveId);
            }
            String treeId = (this.dialogueTreeId != null && !this.dialogueTreeId.isBlank())
                ? this.dialogueTreeId.trim()
                : (effectiveId + "_tree");
            this.dialogueTreeId = treeId;
            treeBox.setValue(treeId);
            ClientPlayNetworking.send(new Payloads.RequestDialogueEditorPayload(treeId));
        }).bounds(x + treeBoxWidth + 5, startY + spacing * 3 + 11, treeBtnWidth, rowHeight).build();
        this.addRenderableWidget(treeBtn);

        // 5. Grupo / Etiqueta organizativa
        List<String> groups = List.of("default", "plaza", "interior", "exterior", "guardias", "comercio", "taberna");
        CycleButton<String> groupBtn = CycleButton.<String>builder(g -> Component.literal(g.toUpperCase()), this.selectedGroup)
            .withValues(groups)
            .create(x, startY + spacing * 4 + 11, width, rowHeight, Component.literal("Grupo"), (btn, val) -> this.selectedGroup = val);
        this.addRenderableWidget(groupBtn);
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
            textures.add(tex.id().toString());
        }
        if (textures.isEmpty() || !textures.contains(this.selectedTexture)) {
            if (!textures.contains(this.selectedTexture)) {
                textures.add(this.selectedTexture);
            }
        }

        CycleButton<String> textureBtn = CycleButton.<String>builder(t -> Component.literal(modelDef.getTextureDisplayName(t)), this.selectedTexture)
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

        // 4. Rotación Yaw (Horizontal) + Botón [+45°] + Botón [Mirar a mí]
        int yawBoxWidth = 75;
        int stepBtnWidth = 45;
        int lookAtMeBtnWidth = width - yawBoxWidth - stepBtnWidth - 8;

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
        }).bounds(x + yawBoxWidth + 4, startY + spacing * 3 + 11, stepBtnWidth, rowHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Mirar a mí"), btn -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                double dx = mc.player.getX() - this.targetX;
                double dz = mc.player.getZ() - this.targetZ;
                float angle = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
                angle = (angle % 360.0f + 360.0f) % 360.0f;
                this.yaw = angle;
                yawBox.setValue(String.valueOf(Math.round(angle)));
            }
        }).bounds(x + yawBoxWidth + stepBtnWidth + 8, startY + spacing * 3 + 11, lookAtMeBtnWidth, rowHeight).build());

        // 5. Inclinación Pitch (Vertical) + Botones rápidos [-15°], [0°], [+15°]
        int pitchBoxWidth = 75;
        int pitchBtnWidth = (width - pitchBoxWidth - 12) / 3;

        EditBox pitchBox = new EditBox(this.font, x, startY + spacing * 4 + 11, pitchBoxWidth, rowHeight, Component.literal("Pitch"));
        pitchBox.setValue(String.valueOf(Math.round(this.pitch)));
        pitchBox.setMaxLength(6);
        pitchBox.setResponder(val -> {
            try { this.pitch = Float.parseFloat(val.trim()); } catch (Exception ignored) {}
        });
        this.addRenderableWidget(pitchBox);

        this.addRenderableWidget(Button.builder(Component.literal("-15°"), btn -> {
            this.pitch = Math.max(-45.0f, this.pitch - 15.0f);
            pitchBox.setValue(String.valueOf(Math.round(this.pitch)));
        }).bounds(x + pitchBoxWidth + 4, startY + spacing * 4 + 11, pitchBtnWidth, rowHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("0°"), btn -> {
            this.pitch = 0.0f;
            pitchBox.setValue("0");
        }).bounds(x + pitchBoxWidth + 4 + pitchBtnWidth + 4, startY + spacing * 4 + 11, pitchBtnWidth, rowHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("+15°"), btn -> {
            this.pitch = Math.min(45.0f, this.pitch + 15.0f);
            pitchBox.setValue(String.valueOf(Math.round(this.pitch)));
        }).bounds(x + pitchBoxWidth + 4 + (pitchBtnWidth + 4) * 2, startY + spacing * 4 + 11, pitchBtnWidth, rowHeight).build());
    }

    private void initBehaviorTab(int x, int startY, int spacing, int width) {
        int rowHeight = 20;

        // 1. Modo Mirada
        CycleButton<Boolean> lookModeBtn = CycleButton.<Boolean>builder(b -> Component.literal(b ? "Seguir al jugador" : "Estático (Fijo)"), this.lookAtPlayer)
            .withValues(List.of(true, false))
            .create(x, startY + 11, width, rowHeight, Component.literal("Modo Mirada"), (btn, val) -> this.lookAtPlayer = val);
        this.addRenderableWidget(lookModeBtn);

        // 2. Rango de Activación / Detección (Bloques)
        List<Integer> rangeOptions = List.of(2, 4, 6, 8, 12, 16);
        CycleButton<Integer> rangeBtn = CycleButton.<Integer>builder(r -> Component.literal(r + " bloques"), this.activationRange)
            .withValues(rangeOptions)
            .create(x, startY + spacing + 11, width, rowHeight, Component.literal("Rango"), (btn, val) -> this.activationRange = val);
        this.addRenderableWidget(rangeBtn);

        // 3. Visibilidad de Placa de Nombre
        List<Integer> nameplateOptions = List.of(0, 1, 2);
        CycleButton<Integer> nameplateBtn = CycleButton.<Integer>builder(m -> {
            return switch (m) {
                case 1 -> Component.literal("Al Apuntar (Hover)");
                case 2 -> Component.literal("Oculta");
                default -> Component.literal("Siempre Visible");
            };
        }, this.nameplateMode)
            .withValues(nameplateOptions)
            .create(x, startY + spacing * 2 + 11, width, rowHeight, Component.literal("Placa"), (btn, val) -> this.nameplateMode = val);
        this.addRenderableWidget(nameplateBtn);

        // 4. Estado de Gravedad
        CycleButton<Boolean> gravityBtn = CycleButton.<Boolean>builder(g -> Component.literal(g ? "Sin Gravedad (Flotante)" : "Con Gravedad"), this.noGravity)
            .withValues(List.of(false, true))
            .create(x, startY + spacing * 3 + 11, width, rowHeight, Component.literal("Gravedad"), (btn, val) -> this.noGravity = val);
        this.addRenderableWidget(gravityBtn);

        // 5. Sonido al interactuar + Botón Preview
        int previewBtnWidth = 32;
        int soundBtnWidth = width - previewBtnWidth - 4;
        NpcSoundRegistry.SoundEntry currentSound = NpcSoundRegistry.getById(this.selectedSound);

        CycleButton<NpcSoundRegistry.SoundEntry> soundBtn = CycleButton.<NpcSoundRegistry.SoundEntry>builder(
                entry -> Component.literal(entry.label()), currentSound)
            .withValues(NpcSoundRegistry.PRESETS)
            .create(x, startY + spacing * 4 + 11, soundBtnWidth, rowHeight, Component.literal("Sonido"), (btn, val) -> {
                this.selectedSound = val.id();
                NpcClientSoundHelper.playPreview(val);
            });
        this.addRenderableWidget(soundBtn);

        this.addRenderableWidget(Button.builder(Component.literal("Play"), btn -> {
            NpcSoundRegistry.SoundEntry entry = NpcSoundRegistry.getById(this.selectedSound);
            NpcClientSoundHelper.playPreview(entry);
        }).bounds(x + soundBtnWidth + 4, startY + spacing * 4 + 11, previewBtnWidth, rowHeight).build());
    }

    private void updateTextures() {
        var modelDef = NpcModelRegistry.getModel(this.selectedModel);
        var textures = modelDef.availableTextures();
        if (!textures.isEmpty()) {
            this.selectedTexture = textures.get(0).id().toString();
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
            : UUID.randomUUID().toString();

        String effectiveTree = (this.dialogueTreeId != null && !this.dialogueTreeId.isBlank())
            ? this.dialogueTreeId.trim()
            : (effectiveId + "_tree");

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
            this.pitch,
            this.dimension,
            this.scale,
            this.lookAtPlayer,
            this.selectedGroup,
            this.activationRange,
            this.nameplateMode,
            this.noGravity,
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
        int contentStartY = 48;
        int spacing = 34;
        int fieldWidth = 240;
        int labelX = centerX - (fieldWidth / 2);

        // Título sobrio centrado
        extractor.centeredText(this.font, Component.literal("§f§lColocar NPC"), centerX, 7, 0xFFFFFFFF);

        // Subtítulo con destino y pestaña activa
        extractor.centeredText(this.font, Component.literal(String.format(java.util.Locale.US, "§7Destino: §f%.1f, %.1f, %.1f §8| §7Pestaña: §f%s", targetX, targetY, targetZ, this.currentTab.getLabel())), centerX, 15, 0xFFAAAAAA);

        switch (this.currentTab) {
            case GENERAL -> {
                extractor.text(this.font, Component.literal("§7Nombre visible:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Subtítulo / Rol (Opcional):"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Identificador único (UUID):"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Árbol de Diálogo desacoplado:"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Grupo / Categoría:"), labelX, contentStartY + spacing * 4, 0xFFFFFFFF);

                // Tarjeta de Vista Previa de Placa Flotante (2 Líneas)
                int previewBoxY = contentStartY + spacing * 5 + 4;
                if (previewBoxY + 34 < this.height - 28) {
                    int pBoxW = fieldWidth;
                    int pBoxX = centerX - (pBoxW / 2);
                    extractor.fill(pBoxX, previewBoxY, pBoxX + pBoxW, previewBoxY + 32, 0x80000000);
                    extractor.outline(pBoxX, previewBoxY, pBoxW, 32, 0x40FFFFFF);
                    extractor.text(this.font, Component.literal("§8[Vista previa de Placa 3D]"), pBoxX + 4, previewBoxY + 3, 0xFF888888, false);

                    String nameText = (this.currentName != null && !this.currentName.isBlank()) ? this.currentName : "NPC";
                    extractor.centeredText(this.font, Component.literal(nameText), centerX, previewBoxY + 11, 0xFFFFFFFF);

                    String titleText = (this.currentTitle != null && !this.currentTitle.isBlank())
                        ? (this.currentTitle.startsWith("§") ? this.currentTitle : ("§7[" + this.currentTitle + "]"))
                        : "§8(Sin subtítulo)";
                    extractor.centeredText(this.font, Component.literal(titleText), centerX, previewBoxY + 21, 0xFFAAAAAA);
                }
            }
            case APPEARANCE -> {
                extractor.text(this.font, Component.literal("§7Modelo 3D (AzureLib):"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Textura del modelo:"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Tamaño / Escala del NPC:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Rotación Horizontal (Yaw °):"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Inclinación Vertical (Pitch °):"), labelX, contentStartY + spacing * 4, 0xFFFFFFFF);
            }
            case BEHAVIOR -> {
                extractor.text(this.font, Component.literal("§7Modo de seguimiento de mirada:"), labelX, contentStartY, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Rango de detección / activación:"), labelX, contentStartY + spacing, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Visibilidad de la placa de nombre:"), labelX, contentStartY + spacing * 2, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Física / Gravedad:"), labelX, contentStartY + spacing * 3, 0xFFFFFFFF);
                extractor.text(this.font, Component.literal("§7Sonido al interactuar con el NPC:"), labelX, contentStartY + spacing * 4, 0xFFFFFFFF);
            }
        }

        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
