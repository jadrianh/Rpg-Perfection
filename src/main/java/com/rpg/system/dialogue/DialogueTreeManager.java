package com.rpg.system.dialogue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DialogueTreeManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-dialogue-manager");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson GSON_COMPACT = new Gson();
    private static Path dialoguesDir = FabricLoader.getInstance().getConfigDir().resolve("dialogues");

    private static final Map<String, DialogueTree> LOADED_TREES = new ConcurrentHashMap<>();
    private static final Map<String, String> COMPACT_JSON_CACHE = new ConcurrentHashMap<>();

    public static void init() {
        try {
            if (!Files.exists(dialoguesDir)) {
                Files.createDirectories(dialoguesDir);
            }
            loadAll();

            if (LOADED_TREES.isEmpty()) {
                createDefaultDialogue();
            }
        } catch (Exception e) {
            LOGGER.error("Error al inicializar DialogueTreeManager", e);
        }
    }

    public static void setStorageDir(Path worldDataDir) {
        if (worldDataDir == null) return;
        dialoguesDir = worldDataDir.resolve("dialogues");
        try {
            if (!Files.exists(dialoguesDir)) {
                Files.createDirectories(dialoguesDir);
            }
            // Auto-migración o copia de plantillas desde config/dialogues si está vacío
            Path templateDir = FabricLoader.getInstance().getConfigDir().resolve("dialogues");
            if (Files.exists(templateDir) && Files.isDirectory(templateDir)) {
                try (var stream = Files.list(dialoguesDir)) {
                    if (stream.findAny().isEmpty()) {
                        try (var templateStream = Files.list(templateDir)) {
                            templateStream.forEach(f -> {
                                if (f.getFileName().toString().endsWith(".json")) {
                                    try {
                                        Files.copy(f, dialoguesDir.resolve(f.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                                    } catch (Exception ex) {
                                        LOGGER.error("Error al copiar plantilla de diálogo: {}", f, ex);
                                    }
                                }
                            });
                        }
                        LOGGER.info("Plantillas de diálogos copiadas al mundo desde: {}", templateDir);
                    }
                }
            }
            loadAll();
            if (LOADED_TREES.isEmpty()) {
                createDefaultDialogue();
            }
        } catch (Exception e) {
            LOGGER.error("Error al inicializar los diálogos del mundo", e);
        }
    }

    public static void reset() {
        LOADED_TREES.clear();
        COMPACT_JSON_CACHE.clear();
    }

    public static synchronized void loadAll() {
        LOADED_TREES.clear();
        COMPACT_JSON_CACHE.clear();
        File dir = dialoguesDir.toFile();
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null) return;

        for (File f : files) {
            try (Reader reader = Files.newBufferedReader(f.toPath(), StandardCharsets.UTF_8)) {
                DialogueTree tree = GSON.fromJson(reader, DialogueTree.class);
                if (tree != null && tree.getId() != null && !tree.getId().isBlank()) {
                    validateAndClean(tree);
                    LOADED_TREES.put(tree.getId(), tree);
                    LOGGER.info("Cargado arbol de dialogo: {} ({})", tree.getDisplayName(), tree.getId());
                }
            } catch (Exception e) {
                LOGGER.error("Error al cargar arbol de dialogo desde: {}", f.getName(), e);
            }
        }
    }

    public static DialogueTree getTree(String id) {
        if (id == null || id.isBlank()) return null;
        return LOADED_TREES.get(id);
    }

    public static List<DialogueTree> getAllTrees() {
        return new ArrayList<>(LOADED_TREES.values());
    }

    public static List<String> getAllTreeIds() {
        return new ArrayList<>(LOADED_TREES.keySet());
    }

    public static synchronized boolean saveTree(DialogueTree tree) {
        if (tree == null || tree.getId() == null || tree.getId().isBlank()) {
            return false;
        }
        validateAndClean(tree);
        try {
            if (!Files.exists(dialoguesDir)) {
                Files.createDirectories(dialoguesDir);
            }
            Path filePath = dialoguesDir.resolve(tree.getId() + ".json");
            try (Writer writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                GSON.toJson(tree, writer);
            }
            LOADED_TREES.put(tree.getId(), tree);
            COMPACT_JSON_CACHE.remove(tree.getId());
            LOGGER.info("Guardado con exito arbol de dialogo: {}", tree.getId());
            return true;
        } catch (Exception e) {
            LOGGER.error("Error al guardar arbol de dialogo: {}", tree.getId(), e);
            return false;
        }
    }

    public static synchronized boolean deleteTree(String id) {
        if (id == null || id.isBlank()) return false;
        LOADED_TREES.remove(id);
        COMPACT_JSON_CACHE.remove(id);
        Path filePath = dialoguesDir.resolve(id + ".json");
        try {
            return Files.deleteIfExists(filePath);
        } catch (Exception e) {
            LOGGER.error("Error al eliminar arbol de dialogo: {}", id, e);
            return false;
        }
    }

    public static void validateAndClean(DialogueTree tree) {
        if (tree.getRootNodeId() == null || tree.getRootNodeId().isBlank()) {
            tree.setRootNodeId("start");
        }

        Map<String, DialogueNodeData> nodes = tree.getNodes();
        if (nodes.isEmpty() || !nodes.containsKey(tree.getRootNodeId())) {
            DialogueNodeData root = new DialogueNodeData(tree.getRootNodeId(), "¡Hola, aventurero!", 100, 100);
            root.addResponse(new DialogueOption("opt_exit", "Adios.", "[EXIT]"));
            nodes.put(tree.getRootNodeId(), root);
        }

        for (DialogueNodeData node : nodes.values()) {
            for (DialogueOption opt : node.getResponses()) {
                String target = opt.getTargetNodeId();
                if (target == null || target.isBlank() || (!"[EXIT]".equalsIgnoreCase(target) && !nodes.containsKey(target))) {
                    opt.setTargetNodeId("[EXIT]");
                }
            }
        }
    }

    public static String toJson(DialogueTree tree) {
        return GSON.toJson(tree);
    }

    public static String toCompactJson(DialogueTree tree) {
        if (tree == null) return "{}";
        String id = tree.getId();
        if (id != null && !id.isBlank()) {
            return COMPACT_JSON_CACHE.computeIfAbsent(id, k -> GSON_COMPACT.toJson(tree));
        }
        return GSON_COMPACT.toJson(tree);
    }

    public static DialogueTree fromJson(String json) {
        try {
            DialogueTree tree = GSON_COMPACT.fromJson(json, DialogueTree.class);
            if (tree != null) {
                validateAndClean(tree);
            }
            return tree;
        } catch (Exception e) {
            LOGGER.error("Error deserializando DialogueTree desde JSON", e);
            return null;
        }
    }

    private static void createDefaultDialogue() {
        DialogueTree tree = new DialogueTree("dialogue_default", "Aventurero Errante");
        tree.setRootNodeId("start");

        DialogueNodeData start = new DialogueNodeData("start", "¡Saludos! El camino es largo y peligroso. ¿Necesitas ayuda?", 100, 100);
        start.addResponse(new DialogueOption("opt_who", "¿Quien eres?", "node_who"));
        start.addResponse(new DialogueOption("opt_exit", "Solo pasaba por aqui. Adios.", "[EXIT]"));
        tree.addNode(start);

        DialogueNodeData who = new DialogueNodeData("node_who", "Soy un humilde viajero explorando estas tierras.", 280, 100);
        who.addResponse(new DialogueOption("opt_back", "Entiendo. Volvamos al inicio.", "start"));
        who.addResponse(new DialogueOption("opt_bye", "Hasta luego.", "[EXIT]"));
        tree.addNode(who);

        saveTree(tree);
    }
}
