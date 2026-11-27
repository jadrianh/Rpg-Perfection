package com.rpg.client.ui.editor;

import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class NpcDirectoryScreen extends Screen {
    private static final int ITEMS_PER_PAGE = 4;

    private final List<Payloads.NpcSummary> allNpcs;
    private final List<Payloads.NpcSummary> filteredNpcs = new ArrayList<>();
    private int currentPage = 0;
    private String filterQuery = "";
    private EditBox searchBox;

    public NpcDirectoryScreen(List<Payloads.NpcSummary> npcs) {
        super(Component.literal("Directorio de NPCs"));
        this.allNpcs = new ArrayList<>(npcs);
        applyFilter();
    }

    private void applyFilter() {
        this.filteredNpcs.clear();
        String q = this.filterQuery.trim().toLowerCase();
        for (Payloads.NpcSummary summary : this.allNpcs) {
            if (q.isEmpty()
                || (summary.name() != null && summary.name().toLowerCase().contains(q))
                || (summary.id() != null && summary.id().toLowerCase().contains(q))
                || (summary.dialogueTreeId() != null && summary.dialogueTreeId().toLowerCase().contains(q))
                || (summary.model() != null && summary.model().toLowerCase().contains(q))) {
                this.filteredNpcs.add(summary);
            }
        }
        int maxPages = Math.max(1, (int) Math.ceil((double) this.filteredNpcs.size() / ITEMS_PER_PAGE));
        if (this.currentPage >= maxPages) {
            this.currentPage = Math.max(0, maxPages - 1);
        }
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int listWidth = 330;
        int leftX = centerX - listWidth / 2;

        // 1. Buscador y botón [💬 Diálogos]
        int searchWidth = 175;
        int searchX = leftX + 50;
        this.searchBox = new EditBox(this.font, searchX, 30, searchWidth, 18, Component.literal("Buscar"));
        this.searchBox.setValue(this.filterQuery);
        this.searchBox.setMaxLength(32);
        this.searchBox.setResponder(query -> {
            this.filterQuery = query;
            applyFilter();
            this.rebuildWidgets();
        });
        this.addRenderableWidget(this.searchBox);

        // Botón [💬 Diálogos]
        this.addRenderableWidget(Button.builder(Component.literal("§e💬 Diálogos"), btn -> {
            ClientPlayNetworking.send(new Payloads.RequestDialogueListPayload());
        }).bounds(leftX + listWidth - 95, 29, 95, 20).build());

        // 2. Fila de acciones por cada NPC en la página actual
        int startIndex = this.currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, this.filteredNpcs.size());
        int startY = 56;
        int rowHeight = 30;

        for (int i = startIndex; i < endIndex; i++) {
            final Payloads.NpcSummary npc = this.filteredNpcs.get(i);
            int rowY = startY + (i - startIndex) * rowHeight;
            int btnY = rowY + 3;

            // Teleport Button
            this.addRenderableWidget(Button.builder(Component.literal("TP"), btn -> {
                ClientPlayNetworking.send(new Payloads.TeleportToNpcPayload(npc.id()));
                this.onClose();
            }).bounds(leftX + listWidth - 124, btnY, 30, 18).build());

            // Edit Button
            this.addRenderableWidget(Button.builder(Component.literal("Editar"), btn -> {
                ClientPlayNetworking.send(new Payloads.RequestNpcEditorPayload(npc.id()));
            }).bounds(leftX + listWidth - 90, btnY, 42, 18).build());

            // Delete Button
            this.addRenderableWidget(Button.builder(Component.literal("§cBorrar"), btn -> {
                ClientPlayNetworking.send(new Payloads.DeleteNpcPayload(npc.id()));
                this.allNpcs.removeIf(n -> n.id().equals(npc.id()));
                applyFilter();
                this.rebuildWidgets();
            }).bounds(leftX + listWidth - 44, btnY, 42, 18).build());
        }

        // 3. Paginación y navegación inferior
        int navY = 186;
        int maxPages = Math.max(1, (int) Math.ceil((double) this.filteredNpcs.size() / ITEMS_PER_PAGE));

        Button prevBtn = Button.builder(Component.literal("Anterior"), btn -> {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.rebuildWidgets();
            }
        }).bounds(centerX - 130, navY, 65, 20).build();
        prevBtn.active = (this.currentPage > 0);
        this.addRenderableWidget(prevBtn);

        this.addRenderableWidget(Button.builder(Component.literal("Cerrar"), btn -> this.onClose())
            .bounds(centerX - 40, navY, 80, 20).build());

        Button nextBtn = Button.builder(Component.literal("Siguiente"), btn -> {
            if (this.currentPage < maxPages - 1) {
                this.currentPage++;
                this.rebuildWidgets();
            }
        }).bounds(centerX + 65, navY, 65, 20).build();
        nextBtn.active = (this.currentPage < maxPages - 1);
        this.addRenderableWidget(nextBtn);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float delta) {
        // Fondo semi-transparente oscuro
        extractor.fill(0, 0, this.width, this.height, 0xD8101010);

        int centerX = this.width / 2;
        int listWidth = 330;
        int leftX = centerX - listWidth / 2;

        // Título del encabezado
        extractor.centeredText(this.font, Component.literal("§f§lDirectorio de NPCs"), centerX, 12, 0xFFFFFFFF);

        // Etiqueta de búsqueda
        extractor.text(this.font, Component.literal("§7Buscar:"), leftX + 10, 35, 0xFFAAAAAA);

        int startIndex = this.currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, this.filteredNpcs.size());
        int startY = 56;
        int rowHeight = 30;

        if (this.filteredNpcs.isEmpty()) {
            extractor.centeredText(this.font, Component.literal("§7No se encontraron NPCs registrados."), centerX, 95, 0xFFAAAAAA);
            extractor.centeredText(this.font, Component.literal("§8Haz clic derecho con el hacha en un bloque para colocar uno."), centerX, 110, 0xFF888888);
        } else {
            for (int i = startIndex; i < endIndex; i++) {
                Payloads.NpcSummary npc = this.filteredNpcs.get(i);
                int rowY = startY + (i - startIndex) * rowHeight;

                // Fondo de tarjeta
                extractor.fill(leftX, rowY, leftX + listWidth, rowY + 26, 0x30FFFFFF);
                extractor.fill(leftX, rowY, leftX + 2, rowY + 26, 0xFF5A6268); // Barra de acento

                // Líneas de información
                String treeStr = (npc.dialogueTreeId() != null && !npc.dialogueTreeId().isBlank()) ? npc.dialogueTreeId() : "Sin árbol";
                String titleLine = String.format("§f%s §7(%s) §8• §7Árbol: §e%s", npc.name(), npc.id(), treeStr);
                extractor.text(this.font, Component.literal(titleLine), leftX + 6, rowY + 3, 0xFFFFFFFF);

                String details = String.format("§7Pos: §f%.1f, %.1f, %.1f §8(§b%s§8) §7• Mod: §a%s",
                    npc.x(), npc.y(), npc.z(), cleanDim(npc.dimension()), npc.model());
                extractor.text(this.font, Component.literal(details), leftX + 6, rowY + 14, 0xFFAAAAAA);
            }
        }

        // Información de paginación
        int maxPages = Math.max(1, (int) Math.ceil((double) this.filteredNpcs.size() / ITEMS_PER_PAGE));
        String pageInfo = String.format("§8Total: §f%d NPCs §8| §7Página §e%d§7 de §e%d",
            this.filteredNpcs.size(), (this.filteredNpcs.isEmpty() ? 1 : this.currentPage + 1), maxPages);
        extractor.centeredText(this.font, Component.literal(pageInfo), centerX, 172, 0xFF888888);

        super.extractRenderState(extractor, mouseX, mouseY, delta);
    }

    private String cleanDim(String dim) {
        if (dim == null) return "world";
        int colon = dim.indexOf(':');
        return colon >= 0 ? dim.substring(colon + 1) : dim;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
