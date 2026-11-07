package com.rpg.client.ui.dialogue;

import com.rpg.netcode.Payloads;
import com.rpg.system.dialogue.DialogueNodeData;
import com.rpg.system.dialogue.DialogueOption;
import com.rpg.system.dialogue.DialogueTree;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class DialoguePlayScreen extends Screen {

    private static final Component DIAMOND_COMPONENT = Component.literal("◆");
    private static final Quaternionf IDENTITY_CAMERA_QUAT = new Quaternionf();
    private static final Quaternionf BASE_BUST_ROT = new Quaternionf().rotateZ((float) Math.PI).rotateX(-0.05f);

    private final int entityId;
    private final String speakerName;
    private final String speakerTitle;
    private final DialogueTree tree;
    private DialogueNodeData currentNode;
    private LivingEntity cachedEntity;

    // Typewriter effect & pagination state
    private static final int MAX_LINES_PER_PAGE = 4;
    private static final int CHARS_PER_SECOND = 40;
    private long pageStartTime = 0;
    private long lastActionTime = 0;
    private static final long DEBOUNCE_DELAY_MS = 250L;
    private boolean instantReveal = false;
    private int lastSoundCharIndex = 0;

    private int currentPage = 0;
    private int totalPages = 1;
    private List<List<FormattedCharSequence>> dialoguePages = List.of();
    private int cachedTextW = -1;

    // Keyboard option navigation state
    private int selectedOptionIndex = 0;

    // Buffer warmup counter to ensure pristine GPU texture setup before 3D bust blit
    private int renderTicks = 0;

    // Zero-allocation caches
    private Component cachedSpeakerComponent;
    private Component cachedSpeakerTitleComponent;
    private final Vector3f reusableTranslation = new Vector3f();

    // Option render cache (avoids String/Component allocations per frame)
    private record OptionRenderEntry(
        DialogueOption option,
        Component normalText,
        Component hoveredText
    ) {}

    private List<OptionRenderEntry> cachedOptionEntries = List.of();
    private int cachedOptionsMaxWidth = 140;
    private int cachedOptionsTotalHeight = 0;

    public DialoguePlayScreen(int entityId, String speakerName, String speakerTitle, DialogueTree tree, String startNodeId) {
        super(Component.literal(speakerName != null ? speakerName : "Diálogo"));
        this.entityId = entityId;
        this.speakerName = (speakerName != null && !speakerName.isBlank()) ? speakerName : (tree != null ? tree.getDisplayName() : "NPC");
        this.speakerTitle = speakerTitle != null ? speakerTitle : "";
        this.tree = tree;

        if (this.tree != null) {
            String initial = (startNodeId != null && !startNodeId.isBlank()) ? startNodeId : this.tree.getRootNodeId();
            this.currentNode = this.tree.getNode(initial);
            if (this.currentNode == null && !this.tree.getNodes().isEmpty()) {
                this.currentNode = this.tree.getNodes().values().iterator().next();
            }
        }
        this.pageStartTime = System.currentTimeMillis();
        this.lastActionTime = System.currentTimeMillis();
        this.instantReveal = false;
        this.lastSoundCharIndex = 0;
        this.renderTicks = 0;

        rebuildSpeakerComponent();
    }

    private void rebuildSpeakerComponent() {
        this.cachedSpeakerComponent = Component.literal(this.speakerName).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
        if (this.speakerTitle != null && !this.speakerTitle.isBlank()) {
            this.cachedSpeakerTitleComponent = Component.literal(this.speakerTitle).withStyle(ChatFormatting.GRAY);
        } else {
            this.cachedSpeakerTitleComponent = null;
        }
    }

    private static FormattedCharSequence trimSequence(FormattedCharSequence sequence, int maxChars) {
        if (maxChars <= 0) return FormattedCharSequence.EMPTY;
        return sink -> {
            int[] counter = new int[]{0};
            return sequence.accept((index, style, cp) -> {
                if (counter[0] < maxChars) {
                    counter[0]++;
                    return sink.accept(index, style, cp);
                }
                return false;
            });
        };
    }

    private static int countChars(FormattedCharSequence sequence) {
        if (sequence == null) return 0;
        int[] counter = new int[]{0};
        sequence.accept((index, style, cp) -> {
            counter[0]++;
            return true;
        });
        return counter[0];
    }

    private int getCurrentPageTotalChars() {
        if (this.dialoguePages.isEmpty() || this.currentPage >= this.dialoguePages.size()) return 0;
        List<FormattedCharSequence> lines = this.dialoguePages.get(this.currentPage);
        int total = 0;
        for (FormattedCharSequence l : lines) {
            total += countChars(l);
        }
        return total;
    }

    private boolean isCurrentPageRevealed() {
        if (this.instantReveal) return true;
        int pageTotal = getCurrentPageTotalChars();
        if (pageTotal <= 0) return true;
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - this.pageStartTime);
        long chars = (elapsedMs * CHARS_PER_SECOND) / 1000L;
        return chars >= pageTotal;
    }

    private int getCurrentPageVisibleCharCount() {
        int pageTotal = getCurrentPageTotalChars();
        if (this.instantReveal) return pageTotal;
        if (pageTotal <= 0) return 0;
        long elapsedMs = Math.max(0L, System.currentTimeMillis() - this.pageStartTime);
        long chars = (elapsedMs * CHARS_PER_SECOND) / 1000L;
        return (int) Math.min(pageTotal, Math.max(0L, chars));
    }

    private void rebuildPages(int textW) {
        if (this.font == null || textW <= 20) return;
        this.cachedTextW = textW;
        String fullText = (this.currentNode != null && this.currentNode.getNpcText() != null) ? this.currentNode.getNpcText() : "";
        if (fullText.isEmpty()) {
            this.dialoguePages = List.of(List.of());
            this.totalPages = 1;
            this.currentPage = 0;
            return;
        }

        List<FormattedCharSequence> allLines = this.font.split(Component.literal(fullText), textW);
        List<List<FormattedCharSequence>> pages = new ArrayList<>();
        List<FormattedCharSequence> curPage = new ArrayList<>();

        for (FormattedCharSequence line : allLines) {
            curPage.add(line);
            if (curPage.size() >= MAX_LINES_PER_PAGE) {
                pages.add(curPage);
                curPage = new ArrayList<>();
            }
        }
        if (!curPage.isEmpty() || pages.isEmpty()) {
            pages.add(curPage);
        }

        this.dialoguePages = pages;
        this.totalPages = pages.size();
        if (this.currentPage >= this.totalPages) {
            this.currentPage = 0;
        }
    }

    private void advancePage() {
        if (this.currentPage < this.totalPages - 1) {
            this.currentPage++;
            this.pageStartTime = System.currentTimeMillis();
            this.lastActionTime = System.currentTimeMillis();
            this.instantReveal = false;
            this.lastSoundCharIndex = 0;
            playClickSound();
        }
    }

    private void rebuildOptionCache() {
        if (this.font == null) return;
        List<DialogueOption> options = (this.currentNode != null) ? this.currentNode.getResponses() : List.of();
        int optCount = options.size();
        if (optCount == 0) {
            this.cachedOptionEntries = List.of();
            this.cachedOptionsMaxWidth = 140;
            this.cachedOptionsTotalHeight = 0;
            this.selectedOptionIndex = 0;
            return;
        }

        List<OptionRenderEntry> entries = new ArrayList<>(optCount);
        int maxW = 140;
        int optH = 18;
        int optGap = 4;

        for (int i = 0; i < optCount; i++) {
            DialogueOption opt = options.get(i);
            String keyBadge = (i < 9) ? "§6[" + (i + 1) + "] " : "§8[-] ";
            String optText = opt.getPlayerText();
            Component normal = Component.literal(keyBadge + "§7" + optText);
            Component hovered = Component.literal("§e▶ " + keyBadge + "§f§l" + optText);

            int w = this.font.width("§e▶ " + keyBadge + optText) + 20;
            if (w > maxW) {
                maxW = w;
            }
            entries.add(new OptionRenderEntry(opt, normal, hovered));
        }

        this.cachedOptionEntries = entries;
        this.cachedOptionsMaxWidth = maxW;
        this.cachedOptionsTotalHeight = optCount * (optH + optGap);
        if (this.selectedOptionIndex >= optCount) {
            this.selectedOptionIndex = 0;
        }
    }

    private void updateNode(DialogueNodeData node) {
        this.currentNode = node;
        this.currentPage = 0;
        this.pageStartTime = System.currentTimeMillis();
        this.lastActionTime = System.currentTimeMillis();
        this.instantReveal = false;
        this.lastSoundCharIndex = 0;
        this.selectedOptionIndex = 0;
        this.cachedTextW = -1;
        int bannerW = Math.min((int) (this.width * 0.82), 480);
        int bustW = 68;
        int textW = bannerW - (bustW + 24);
        rebuildPages(textW);
        rebuildOptionCache();
    }

    @Override
    protected void init() {
        super.init();
        this.renderTicks = 0;
        resolveEntity();
        rebuildSpeakerComponent();
        int bannerW = Math.min((int) (this.width * 0.82), 480);
        int bustW = 68;
        int textW = bannerW - (bustW + 24);
        rebuildPages(textW);
        rebuildOptionCache();
    }

    private void resolveEntity() {
        if (this.minecraft != null && this.minecraft.level != null) {
            if (this.entityId >= 0) {
                Entity ent = this.minecraft.level.getEntity(this.entityId);
                if (ent instanceof LivingEntity living) {
                    this.cachedEntity = living;
                    return;
                }
            }
            // Fallback al jugador local si no hay entidad viva asignada (ej. en previsualización)
            if (this.cachedEntity == null) {
                this.cachedEntity = this.minecraft.player;
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        this.renderTicks++;
        if (this.cachedEntity == null) {
            resolveEntity();
        }

        // Dimensiones del banner principal centrado abajo
        int bannerW = Math.min((int) (this.width * 0.82), 480);
        int bannerH = 78;
        int bannerX = (this.width - bannerW) / 2;
        int bannerY = this.height - bannerH - 12;

        // 1. Fondo del banner de diálogo: Carbón profundo translúcido (85% opacidad)
        extractor.fill(bannerX, bannerY, bannerX + bannerW, bannerY + bannerH, 0xD8101014);

        // 2. Marco exterior sutil en gris piedra/pizarra
        extractor.outline(bannerX, bannerY, bannerW, bannerH, 0xFF383840);

        // Bisel interno suave (luz superior/izquierda y sombra tenue inferior/derecha)
        extractor.fill(bannerX + 1, bannerY + 1, bannerX + bannerW - 1, bannerY + 2, 0x2860606E);
        extractor.fill(bannerX + 1, bannerY + 1, bannerX + 2, bannerY + bannerH - 1, 0x2860606E);
        extractor.fill(bannerX + 1, bannerY + bannerH - 2, bannerX + bannerW - 1, bannerY + bannerH - 1, 0x4008080C);

        // 3. Casilla del retrato 3D (Izquierda, estilo Slot Vanilla con hendidura)
        int bustX = bannerX + 5;
        int bustY = bannerY + 5;
        int bustW = 68;
        int bustH = 68;

        extractor.fill(bustX, bustY, bustX + bustW, bustY + bustH, 0xF00D0D10);
        extractor.outline(bustX, bustY, bustW, bustH, 0xFF2A2A32);
        // Hendidura de sombra interior superior/izquierda
        extractor.fill(bustX + 1, bustY + 1, bustX + bustW - 1, bustY + 2, 0xFF141418);
        extractor.fill(bustX + 1, bustY + 1, bustX + 2, bustY + bustH - 1, 0xFF141418);
        // Resalte tenue inferior/derecha
        extractor.fill(bustX + 1, bustY + bustH - 2, bustX + bustW - 1, bustY + bustH - 1, 0xFF3C3C46);
        extractor.fill(bustX + bustW - 2, bustY + 1, bustX + bustW - 1, bustY + bustH - 1, 0xFF3C3C46);

        // 4. Renderizado del modelo 3D con Two-Phase Rendering nativo (tras 1 frame de inicialización de texturas PiP)
        if (this.renderTicks > 1) {
            renderNpcBust(extractor, bustX, bustY, bustW, bustH, mouseX, mouseY);
        }

        // 5. Nombre del interlocutor, título/rol debajo, línea separadora y texto
        int textX = bustX + bustW + 12;
        int textY = bannerY + 6;
        int textW = bannerW - (bustW + 24);

        if (this.cachedSpeakerComponent != null) {
            extractor.text(this.font, this.cachedSpeakerComponent, textX, textY, 0xFFFFFFFF, false);
        }

        boolean hasTitle = this.cachedSpeakerTitleComponent != null;
        if (hasTitle) {
            extractor.text(this.font, this.cachedSpeakerTitleComponent, textX, textY + 10, 0xFFAAAAAA, false);
        }

        int dividerY = textY + (hasTitle ? 20 : 11);
        // Línea divisoria horizontal tenue
        extractor.fill(textX, dividerY, textX + textW, dividerY + 1, 0x24FFFFFF);

        if (textW != this.cachedTextW) {
            rebuildPages(textW);
        }

        // Renderizado del texto por páginas con efecto máquina de escribir
        boolean isLastPage = (this.currentPage == this.totalPages - 1);
        boolean pageDone = isCurrentPageRevealed();

        if (!this.dialoguePages.isEmpty() && this.currentPage < this.dialoguePages.size()) {
            List<FormattedCharSequence> pageLines = this.dialoguePages.get(this.currentPage);
            int visibleBudget = getCurrentPageVisibleCharCount();

            // Audio sutil de máquina de escribir cada 2 caracteres
            if (!pageDone && visibleBudget > this.lastSoundCharIndex) {
                if (visibleBudget - this.lastSoundCharIndex >= 2) {
                    playTypewriterSound(visibleBudget);
                    this.lastSoundCharIndex = visibleBudget;
                }
            }

            int lineY = dividerY + 5;
            for (FormattedCharSequence line : pageLines) {
                if (pageDone) {
                    extractor.text(this.font, line, textX, lineY, 0xFFFFFFFF, false);
                } else {
                    int lineLen = countChars(line);
                    if (visibleBudget >= lineLen) {
                        extractor.text(this.font, line, textX, lineY, 0xFFFFFFFF, false);
                        visibleBudget -= lineLen;
                    } else if (visibleBudget > 0) {
                        extractor.text(this.font, trimSequence(line, visibleBudget), textX, lineY, 0xFFFFFFFF, false);
                        visibleBudget = 0;
                    }
                }
                lineY += 11;
            }

            // Indicador de paginación o diamante final
            if (!isLastPage) {
                if (pageDone) {
                    int blinkAlpha = (int) (180 + 75 * Math.sin(System.currentTimeMillis() * 0.006));
                    int pageColor = (blinkAlpha << 24) | 0xE0E0E8;
                    String pageIndicator = "§7[" + (this.currentPage + 1) + "/" + this.totalPages + "] §fContinuar §e▶ §8(Espacio / Clic)";
                    extractor.text(this.font, Component.literal(pageIndicator), bannerX + bannerW - this.font.width(pageIndicator) - 14, bannerY + bannerH - 12, pageColor, false);
                }
            } else {
                if (pageDone) {
                    int blinkAlpha = (int) (160 + 80 * Math.sin(System.currentTimeMillis() * 0.006));
                    int dotColor = (blinkAlpha << 24) | 0xFFA834;
                    extractor.text(this.font, DIAMOND_COMPONENT, bannerX + bannerW - 14, bannerY + bannerH - 12, dotColor, false);
                }
            }
        }

        // 6. Opciones de respuesta: Se muestran únicamente en la última página una vez finalizado el texto
        if (isLastPage && pageDone) {
            int optCount = this.cachedOptionEntries.size();
            if (optCount > 0) {
                int optH = 18;
                int optGap = 4;
                int optStartY = bannerY - this.cachedOptionsTotalHeight - 6;
                int maxW = Math.min(this.cachedOptionsMaxWidth, bannerW - 40);
                int optX = bannerX + bannerW - maxW;

                for (int i = 0; i < optCount; i++) {
                    OptionRenderEntry entry = this.cachedOptionEntries.get(i);
                    int oy = optStartY + i * (optH + optGap);
                    boolean hovered = (mouseX >= optX && mouseX <= optX + maxW && mouseY >= oy && mouseY <= oy + optH);
                    if (hovered) {
                        this.selectedOptionIndex = i;
                    }
                    boolean isSelected = (this.selectedOptionIndex == i);

                    int bg = isSelected ? 0xF022222A : 0xC8141418;
                    int border = isSelected ? 0xFFFFFFFF : 0x88484854;

                    extractor.fill(optX, oy, optX + maxW, oy + optH, bg);
                    extractor.outline(optX, oy, maxW, optH, border);

                    if (isSelected) {
                        extractor.fill(optX + 1, oy + 1, optX + maxW - 1, oy + 2, 0x30FFFFFF);
                    }

                    int textIndent = isSelected ? 6 : 8;
                    extractor.text(this.font, isSelected ? entry.hoveredText() : entry.normalText(), optX + textIndent, oy + 5, 0xFFFFFFFF, false);
                }
            }
        }

        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        boolean isLastPage = (this.currentPage == this.totalPages - 1);
        boolean pageDone = isCurrentPageRevealed();

        // 1. Si la página actual aún se está escribiendo: revelar instantáneamente
        if (!pageDone) {
            this.instantReveal = true;
            this.lastActionTime = System.currentTimeMillis();
            playClickSound();
            return true;
        }

        // 2. Si no es la última página y ya terminó: avanzar de página
        if (!isLastPage) {
            advancePage();
            return true;
        }

        // 3. Última página revelada: comprobar clics en opciones
        // Cooldown para evitar que el clic que reveló el texto o un doble clic rápido active una opción por accidente
        if (System.currentTimeMillis() - this.lastActionTime < DEBOUNCE_DELAY_MS) {
            return true;
        }

        int optCount = this.cachedOptionEntries.size();
        if (optCount > 0) {
            int bannerW = Math.min((int) (this.width * 0.82), 480);
            int bannerH = 78;
            int bannerX = (this.width - bannerW) / 2;
            int bannerY = this.height - bannerH - 12;

            int optH = 18;
            int optGap = 4;
            int optStartY = bannerY - this.cachedOptionsTotalHeight - 6;
            int maxW = Math.min(this.cachedOptionsMaxWidth, bannerW - 40);
            int optX = bannerX + bannerW - maxW;

            for (int i = 0; i < optCount; i++) {
                int oy = optStartY + i * (optH + optGap);
                if (mx >= optX && mx <= optX + maxW && my >= oy && my <= oy + optH) {
                    this.selectedOptionIndex = i;
                    selectOption(this.cachedOptionEntries.get(i).option());
                    return true;
                }
            }
        }

        // Si NO hay opciones disponibles en absoluto, hacer clic en cualquier lugar cierra la conversación
        if (optCount == 0) {
            this.onClose();
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        boolean isLastPage = (this.currentPage == this.totalPages - 1);
        boolean pageDone = isCurrentPageRevealed();
        int optCount = this.cachedOptionEntries.size();

        // 1. Teclas 1 al 9 para selección inmediata en la última página
        if (isLastPage && pageDone && key >= 49 && key <= 57) { // 49 = '1', 57 = '9'
            if (System.currentTimeMillis() - this.lastActionTime < DEBOUNCE_DELAY_MS) {
                return true;
            }
            int idx = key - 49;
            if (idx < optCount) {
                this.selectedOptionIndex = idx;
                selectOption(this.cachedOptionEntries.get(idx).option());
                return true;
            }
        }

        // 2. Navegación con teclado: Flechas (Arriba 265 / Abajo 264) y Tab (258)
        if (isLastPage && pageDone && optCount > 0) {
            if (key == 265) { // Flecha Arriba
                this.selectedOptionIndex = (this.selectedOptionIndex - 1 + optCount) % optCount;
                playNavSound();
                return true;
            }
            if (key == 264) { // Flecha Abajo
                this.selectedOptionIndex = (this.selectedOptionIndex + 1) % optCount;
                playNavSound();
                return true;
            }
            if (key == 258) { // Tab
                boolean shift = event.hasShiftDown();
                this.selectedOptionIndex = shift
                    ? (this.selectedOptionIndex - 1 + optCount) % optCount
                    : (this.selectedOptionIndex + 1) % optCount;
                playNavSound();
                return true;
            }
        }

        // 3. Tecla Espacio (32) o Enter (257 / 335)
        if (key == 32 || key == 257 || key == 335) {
            if (!pageDone) {
                this.instantReveal = true;
                this.lastActionTime = System.currentTimeMillis();
                playClickSound();
                return true;
            }

            if (!isLastPage) {
                advancePage();
                return true;
            }

            if (System.currentTimeMillis() - this.lastActionTime < DEBOUNCE_DELAY_MS) {
                return true;
            }

            if (optCount > 0 && this.selectedOptionIndex >= 0 && this.selectedOptionIndex < optCount) {
                selectOption(this.cachedOptionEntries.get(this.selectedOptionIndex).option());
                return true;
            } else if (optCount == 0) {
                this.onClose();
                return true;
            }
        }

        // 4. Tecla Escape (256)
        if (key == 256) {
            this.onClose();
            return true;
        }

        return super.keyPressed(event);
    }

    private void selectOption(DialogueOption opt) {
        playClickSound();

        // 1. Ejecutar acción de la opción si existe
        if (opt.getActionId() != null && !opt.getActionId().isBlank()) {
            ClientPlayNetworking.send(new Payloads.ExecuteDialogueActionPayload(
                this.entityId,
                this.tree != null ? this.tree.getId() : "",
                this.currentNode != null ? this.currentNode.getId() : "",
                opt.getId(),
                opt.getActionId()
            ));
        }

        // 2. Avanzar al nodo objetivo o cerrar si es salida
        String target = opt.getTargetNodeId();
        if (opt.isExit() || "[EXIT]".equalsIgnoreCase(target) || target == null || target.isBlank()) {
            this.onClose();
            return;
        }

        if (this.tree != null && this.tree.hasNode(target)) {
            DialogueNodeData nextNode = this.tree.getNode(target);
            updateNode(nextNode);

            // Ejecutar acción de entrada del nodo si existe
            if (this.currentNode.getActionId() != null && !this.currentNode.getActionId().isBlank()) {
                ClientPlayNetworking.send(new Payloads.ExecuteDialogueActionPayload(
                    this.entityId,
                    this.tree.getId(),
                    this.currentNode.getId(),
                    "",
                    this.currentNode.getActionId()
                ));
            }
        } else {
            this.onClose();
        }
    }

    private void renderNpcBust(GuiGraphicsExtractor extractor, int bustX, int bustY, int bustW, int bustH, int mouseX, int mouseY) {
        if (this.cachedEntity == null || this.minecraft == null) return;

        LivingEntity entity = this.cachedEntity;

        // 1. Guardar orientación, pose y rotación real
        float prevYRot = entity.getYRot();
        float prevYRotO = entity.yRotO;
        float prevXRot = entity.getXRot();
        float prevXRotO = entity.xRotO;
        float prevBodyRot = entity.yBodyRot;
        float prevBodyRotO = entity.yBodyRotO;
        float prevHeadRot = entity.yHeadRot;
        float prevHeadRotO = entity.yHeadRotO;
        Pose prevPose = entity.getPose();

        // 2. Ángulos canónicos de retrato estilo RPG (165° torso, 175° cabeza hacia el texto)
        float baseBodyYaw = 165.0f;
        float baseHeadYaw = 175.0f;

        // Mirada interactiva sutil acotada a +/- 12°
        float bustCenterX = bustX + bustW / 2.0f;
        float bustCenterY = bustY + bustH / 2.0f;
        float dx = (mouseX - bustCenterX) / (float) Math.max(1, this.width);
        float dy = (mouseY - bustCenterY) / (float) Math.max(1, this.height);
        float mouseHeadYawOffset = Math.max(-12.0f, Math.min(12.0f, dx * 24.0f));
        float mousePitch = Math.max(-10.0f, Math.min(10.0f, dy * 20.0f));

        float targetBodyYaw = baseBodyYaw;
        float targetHeadYaw = baseHeadYaw + mouseHeadYawOffset;

        try {
            entity.setPose(Pose.STANDING);
            entity.setYRot(targetBodyYaw);
            entity.yRotO = targetBodyYaw;
            entity.setXRot(mousePitch);
            entity.xRotO = mousePitch;
            entity.yBodyRot = targetBodyYaw;
            entity.yBodyRotO = targetBodyYaw;
            entity.yHeadRot = targetHeadYaw;
            entity.yHeadRotO = targetHeadYaw;

            // 3. Extraer el estado gráfico usando el despachador de renderizado nativo
            EntityRenderDispatcher dispatcher = this.minecraft.getEntityRenderDispatcher();
            EntityRenderer<? super LivingEntity, ?> renderer = dispatcher.getRenderer(entity);
            if (renderer == null) return;

            EntityRenderState state = renderer.createRenderState(entity, 1.0f);
            if (state == null) return;

            // 4. Suprimir nametags, etiquetas, outlines y sombras en la GUI
            state.shadowPieces.clear();
            state.outlineColor = 0;
            state.nameTag = null;
            state.scoreText = null;

            // 5. Normalizar mobs estándar / fallback de jugador y adaptar escala
            float npcScale = 1.0f;
            if (entity instanceof com.rpg.entity.npc.NpcEntity npc) {
                float s = npc.getNpcScale();
                if (s > 0.05f) npcScale = s;
            } else if (entity.getScale() > 0.05f) {
                npcScale = entity.getScale();
            }

            if (state instanceof LivingEntityRenderState livingState) {
                livingState.bodyRot = targetBodyYaw;
                livingState.yRot = targetHeadYaw - targetBodyYaw;
                livingState.xRot = mousePitch;
                livingState.pose = Pose.STANDING;
                livingState.walkAnimationPos = 0.0f;
                livingState.walkAnimationSpeed = 0.0f;
                livingState.boundingBoxWidth /= livingState.scale;
                livingState.boundingBoxHeight /= livingState.scale;
                livingState.scale = 1.0f;
            }

            // 6. Geometría y centrado de retrato RPG con técnica "Frame Break" y escalado normalizado
            float boundedNpcScale = Math.max(0.4f, Math.min(3.0f, npcScale));
            int scale = Math.round(58.0f / boundedNpcScale);
            float entHeight = Math.max(1.2f, state.boundingBoxHeight);
            float headMargin = 28.0f;

            int topExtend = 36;
            int rightExtend = 32;

            int x0 = bustX;
            int y0 = Math.max(0, bustY - topExtend);
            int actualTopExtend = bustY - y0;
            int x1 = bustX + bustW + rightExtend;
            int y1 = bustY + bustH;

            float transX = - ((float) rightExtend / 2.0f) / (float) scale;
            float transY = entHeight - (headMargin / (float) scale) + ((float) actualTopExtend / 2.0f) / (float) scale;

            this.reusableTranslation.set(transX, transY, 0.0f);

            extractor.entity(
                state,
                scale,
                this.reusableTranslation,
                BASE_BUST_ROT,
                IDENTITY_CAMERA_QUAT,
                x0, y0, x1, y1
            );
        } catch (Throwable ignored) {
            // Protección contra estados de animación no sincronizados en frame 0
        } finally {
            entity.setPose(prevPose);
            entity.setYRot(prevYRot);
            entity.yRotO = prevYRotO;
            entity.setXRot(prevXRot);
            entity.xRotO = prevXRotO;
            entity.yBodyRot = prevBodyRot;
            entity.yBodyRotO = prevBodyRotO;
            entity.yHeadRot = prevHeadRot;
            entity.yHeadRotO = prevHeadRotO;
        }
    }

    private void playTypewriterSound(int visibleChars) {
        if (this.minecraft != null && this.minecraft.player != null) {
            float pitch = 1.7f + (visibleChars % 4) * 0.08f;
            this.minecraft.player.playSound(SoundEvents.CHICKEN_STEP.value(), 0.15f, pitch);
        }
    }

    private void playNavSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.25f, 1.4f);
        }
    }

    private void playClickSound() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4f, 1.0f);
        }
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        // No-op: elimina cualquier desenfoque (blur), degradado o atenuado del fondo
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
