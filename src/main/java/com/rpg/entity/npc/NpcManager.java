package com.rpg.entity.npc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.rpg.entity.npc.model.NpcConfigEntry;
import com.rpg.netcode.Payloads;
import com.rpg.system.dialogue.DialogueTree;
import com.rpg.system.dialogue.DialogueTreeManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class NpcManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-npc-manager");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("rpg_npcs.json");

    private static final Map<String, NpcConfigEntry> NPCS = new ConcurrentHashMap<>();
    private static final Map<String, NpcEntity> LIVE_ENTITIES = new ConcurrentHashMap<>();

    public static void init() {
        loadNpcs();
        LOGGER.info("NpcManager inicializado con sistema desacoplado.");
    }

    public static void registerLiveEntity(String id, NpcEntity entity) {
        if (id != null && !id.isBlank() && entity != null) {
            LIVE_ENTITIES.put(id, entity);
        }
    }

    public static void unregisterLiveEntity(String id, NpcEntity entity) {
        if (id != null) {
            LIVE_ENTITIES.remove(id, entity);
        }
    }

    public static NpcEntity getLiveEntity(String id) {
        if (id == null || id.isBlank()) return null;
        return LIVE_ENTITIES.get(id);
    }

    public static void addNpc(NpcConfigEntry entry) {
        NPCS.put(entry.getId(), entry);
        saveNpcs();
    }

    public static boolean removeNpc(String id) {
        NpcConfigEntry removed = NPCS.remove(id);
        if (removed != null) {
            saveNpcs();
            NpcEntity entity = LIVE_ENTITIES.remove(id);
            if (entity != null && entity.isAlive()) {
                entity.discard();
            }
            return true;
        }
        return false;
    }

    public static Map<String, NpcConfigEntry> getNpcs() {
        return Collections.unmodifiableMap(NPCS);
    }

    public static void openEditorForPlayer(ServerPlayer player, String npcId) {
        NpcConfigEntry entry = NPCS.get(npcId);
        if (entry != null) {
            ServerPlayNetworking.send(player, new Payloads.OpenNpcEditorPayload(
                entry.getId(),
                entry.getName(),
                entry.getTitle(),
                entry.getDialogueTreeId(),
                entry.getModel(),
                entry.getTexture(),
                entry.getGroup(),
                entry.getActivationRange(),
                entry.getScale(),
                entry.getYaw(),
                entry.isLookAtPlayer(),
                entry.getInteractionSound()
            ));
        }
    }

    public static void openSpawnerForPlayer(ServerPlayer player, BlockHitResult hitResult) {
        BlockPos pos = hitResult.getBlockPos();
        Direction face = hitResult.getDirection();

        double targetX = pos.getX() + 0.5;
        double targetY = (face == Direction.UP) ? pos.getY() + 1.0 : pos.getY();
        double targetZ = pos.getZ() + 0.5;

        if (face != Direction.UP && face != Direction.DOWN) {
            targetX += face.getStepX() * 0.5;
            targetZ += face.getStepZ() * 0.5;
        }

        double dx = player.getX() - targetX;
        double dz = player.getZ() - targetZ;
        float yaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
        String dim = player.level().dimension().identifier().toString();

        ServerPlayNetworking.send(player, new Payloads.OpenNpcSpawnerPayload(targetX, targetY, targetZ, yaw, dim));
    }

    public static void openSpawnerAtPlayer(ServerPlayer player) {
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        float yaw = player.getYRot();
        String dim = player.level().dimension().identifier().toString();

        ServerPlayNetworking.send(player, new Payloads.OpenNpcSpawnerPayload(x, y, z, yaw, dim));
    }

    public static void handleNpcInteraction(ServerPlayer player, String npcId, int entityId) {
        NpcConfigEntry entry = NPCS.get(npcId);
        if (entry == null) return;

        String treeId = entry.getDialogueTreeId();
        DialogueTree tree = DialogueTreeManager.getTree(treeId);
        if (tree == null) {
            tree = DialogueTreeManager.getTree("dialogue_default");
        }

        String json = tree != null ? DialogueTreeManager.toCompactJson(tree) : "{}";
        String startNode = tree != null ? tree.getRootNodeId() : "start";

        ServerPlayNetworking.send(player, new Payloads.OpenDialoguePlayPayload(
            entityId,
            entry.getName(),
            entry.getTitle(),
            treeId,
            json,
            startNode
        ));
    }

    public static boolean isNpcAdminTool(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (com.rpg.item.RpgItems.isNpcAxe(stack)) return true;
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && !customData.isEmpty()) {
            CompoundTag tag = customData.copyTag();
            return tag.getBooleanOr("rpg_npc_book", false) 
                || tag.getBooleanOr("rpg_npc_wand", false)
                || tag.getBooleanOr("rpg_npc_axe", false);
        }
        return false;
    }

    public static boolean isNpcBook(ItemStack stack) {
        return isNpcAdminTool(stack);
    }

    public static void loadNpcs() {
        NPCS.clear();
        if (!Files.exists(CONFIG_PATH)) return;

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Type listType = new TypeToken<List<NpcConfigEntry>>(){}.getType();
            List<NpcConfigEntry> list = GSON.fromJson(reader, listType);
            if (list != null) {
                for (NpcConfigEntry entry : list) {
                    NPCS.put(entry.getId(), entry);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar rpg_npcs.json", e);
        }
    }

    public static void saveNpcs() {
        try {
            if (CONFIG_PATH.getParent() != null) {
                Files.createDirectories(CONFIG_PATH.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(new ArrayList<>(NPCS.values()), writer);
            }
        } catch (Exception e) {
            LOGGER.error("Error al guardar rpg_npcs.json", e);
        }
    }

    public static void syncCommands(net.minecraft.server.MinecraftServer server) {
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                server.getCommands().sendCommands(player);
            }
        }
    }

    public static void openDirectoryForPlayer(ServerPlayer player) {
        List<Payloads.NpcSummary> list = new ArrayList<>();
        for (NpcConfigEntry entry : NPCS.values()) {
            list.add(new Payloads.NpcSummary(
                entry.getId(),
                entry.getName(),
                entry.getDialogueTreeId(),
                entry.getModel(),
                entry.getDimension(),
                entry.getX(),
                entry.getY(),
                entry.getZ()
            ));
        }
        ServerPlayNetworking.send(player, new Payloads.OpenNpcDirectoryPayload(list));
    }
}
