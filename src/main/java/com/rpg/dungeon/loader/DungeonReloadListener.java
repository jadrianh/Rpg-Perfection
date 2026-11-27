package com.rpg.dungeon.loader;

import com.google.gson.*;
import com.rpg.RpgPerfection;
import com.rpg.dungeon.data.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DungeonReloadListener extends SimplePreparableReloadListener<Map<Identifier, DungeonDefinition>> {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-dungeon-loader");
    private static final Gson GSON = new Gson();

    @Override
    protected Map<Identifier, DungeonDefinition> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<Identifier, DungeonDefinition> parsed = new HashMap<>();

        resourceManager.listResources("dungeons", path -> path.getPath().endsWith(".json")).forEach((location, resource) -> {
            try (Reader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) return;

                DungeonDefinition def = parseDungeon(location, json);
                if (def != null) {
                    parsed.put(def.id(), def);
                }
            } catch (Exception e) {
                LOGGER.error("Error al procesar definicion de mazmorra en: {}", location, e);
            }
        });

        return parsed;
    }

    @Override
    protected void apply(Map<Identifier, DungeonDefinition> parsedDungeons, ResourceManager resourceManager, ProfilerFiller profiler) {
        DungeonRegistry.clear();
        parsedDungeons.values().forEach(DungeonRegistry::register);
        LOGGER.info("Cargadas {} definiciones de mazmorra exitosamente.", DungeonRegistry.getAll().size());
    }

    private static Identifier parseSafeId(String str, Identifier fallback) {
        if (str == null || str.isBlank()) return fallback;
        Identifier id = Identifier.tryParse(str);
        if (id == null) {
            String[] parts = str.split(":", 2);
            return parts.length == 2
                ? Identifier.fromNamespaceAndPath(parts[0], parts[1])
                : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, str);
        }
        return id;
    }

    public static DungeonDefinition parseDungeon(Identifier fileLocation, JsonObject json) {
        if (json == null) return null;

        Identifier defaultId = Identifier.fromNamespaceAndPath(
            fileLocation.getNamespace(),
            fileLocation.getPath().replace("dungeons/", "").replace(".json", "")
        );
        Identifier id = json.has("id") ? parseSafeId(json.get("id").getAsString(), defaultId) : defaultId;

        Component displayName = json.has("display_name")
            ? Component.literal(json.get("display_name").getAsString())
            : Component.literal(id.getPath());

        Component description = json.has("description")
            ? Component.literal(json.get("description").getAsString())
            : Component.empty();

        Identifier bannerTexture = json.has("banner_texture")
            ? parseSafeId(json.get("banner_texture").getAsString(), Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/dungeon/default_banner.png"))
            : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/gui/dungeon/default_banner.png");

        Identifier iconItem = json.has("icon_item")
            ? parseSafeId(json.get("icon_item").getAsString(), Identifier.fromNamespaceAndPath("minecraft", "iron_sword"))
            : Identifier.fromNamespaceAndPath("minecraft", "iron_sword");

        int minPlayers = json.has("min_players") ? json.get("min_players").getAsInt() : 1;
        int maxPlayers = json.has("max_players") ? json.get("max_players").getAsInt() : 4;
        int timeLimitSeconds = json.has("time_limit_seconds") ? json.get("time_limit_seconds").getAsInt() : 1200;

        Optional<Identifier> entryKeyItem = Optional.empty();
        if (json.has("entry_key_item")) {
            entryKeyItem = Optional.of(parseSafeId(json.get("entry_key_item").getAsString(), null));
        }

        Map<String, DifficultyModifier> difficulties = new LinkedHashMap<>();
        if (json.has("difficulties") && json.get("difficulties").isJsonObject()) {
            JsonObject diffs = json.getAsJsonObject("difficulties");
            for (Map.Entry<String, JsonElement> entry : diffs.entrySet()) {
                if (entry.getValue().isJsonObject()) {
                    JsonObject dObj = entry.getValue().getAsJsonObject();
                    String key = entry.getKey();
                    String name = dObj.has("display_name") ? dObj.get("display_name").getAsString() : key;
                    float hp = dObj.has("health_multiplier") ? dObj.get("health_multiplier").getAsFloat() : 1.0f;
                    float dmg = dObj.has("damage_multiplier") ? dObj.get("damage_multiplier").getAsFloat() : 1.0f;
                    float loot = dObj.has("loot_multiplier") ? dObj.get("loot_multiplier").getAsFloat() : 1.0f;
                    float xp = dObj.has("xp_multiplier") ? dObj.get("xp_multiplier").getAsFloat() : 1.0f;
                    difficulties.put(key, new DifficultyModifier(key, name, hp, dmg, loot, xp));
                }
            }
        }
        if (difficulties.isEmpty()) {
            difficulties.put("normal", DifficultyModifier.DEFAULT);
        }

        LootPreviewData lootPreview = LootPreviewData.EMPTY;
        if (json.has("loot_preview") && json.get("loot_preview").isJsonObject()) {
            JsonObject lObj = json.getAsJsonObject("loot_preview");
            List<LootPreviewData.LootItemEntry> bossLoot = parseLootList(lObj.getAsJsonArray("boss_loot"));
            List<LootPreviewData.LootItemEntry> minibossLoot = parseLootList(lObj.getAsJsonArray("miniboss_loot"));
            List<LootPreviewData.LootItemEntry> chestLoot = parseLootList(lObj.getAsJsonArray("chest_loot"));
            List<LootPreviewData.LootItemEntry> mobLoot = parseLootList(lObj.getAsJsonArray("mob_loot"));
            lootPreview = new LootPreviewData(bossLoot, minibossLoot, chestLoot, mobLoot);
        }

        BossUnlockRequirementGroup bossUnlockConditions = BossUnlockRequirementGroup.EMPTY;
        if (json.has("boss_unlock_conditions") && json.get("boss_unlock_conditions").isJsonObject()) {
            JsonObject bObj = json.getAsJsonObject("boss_unlock_conditions");
            String modeStr = bObj.has("mode") ? bObj.get("mode").getAsString().toUpperCase(Locale.ROOT) : "ALL";
            BossUnlockRequirementGroup.Mode mode = "ANY".equals(modeStr) ? BossUnlockRequirementGroup.Mode.ANY : BossUnlockRequirementGroup.Mode.ALL;

            List<DungeonRequirement> reqs = new ArrayList<>();
            if (bObj.has("requirements") && bObj.get("requirements").isJsonArray()) {
                for (JsonElement rElem : bObj.getAsJsonArray("requirements")) {
                    if (rElem.isJsonObject()) {
                        JsonObject rObj = rElem.getAsJsonObject();
                        String type = rObj.has("type") ? rObj.get("type").getAsString() : "";
                        switch (type) {
                            case "kill_named_targets" -> {
                                List<String> targets = new ArrayList<>();
                                if (rObj.has("target_keys") && rObj.get("target_keys").isJsonArray()) {
                                    rObj.getAsJsonArray("target_keys").forEach(e -> targets.add(e.getAsString()));
                                }
                                reqs.add(DungeonRequirement.killNamedTargets(targets));
                            }
                            case "reach_checkpoint" -> {
                                String tag = rObj.has("marker_tag") ? rObj.get("marker_tag").getAsString() : "";
                                reqs.add(DungeonRequirement.reachCheckpoint(tag));
                            }
                            case "collect_items" -> {
                                Identifier itm = parseSafeId(rObj.has("item_id") ? rObj.get("item_id").getAsString() : "minecraft:air", null);
                                int cnt = rObj.has("count") ? rObj.get("count").getAsInt() : 1;
                                reqs.add(DungeonRequirement.collectItems(itm, cnt));
                            }
                            case "clear_specific_rooms" -> {
                                List<String> rList = new ArrayList<>();
                                if (rObj.has("room_ids") && rObj.get("room_ids").isJsonArray()) {
                                    rObj.getAsJsonArray("room_ids").forEach(e -> rList.add(e.getAsString()));
                                }
                                reqs.add(DungeonRequirement.clearSpecificRooms(rList));
                            }
                        }
                    }
                }
            }
            bossUnlockConditions = new BossUnlockRequirementGroup(mode, reqs);
        }

        List<DungeonLayoutDefinition> layouts = new ArrayList<>();
        if (json.has("layouts") && json.get("layouts").isJsonArray()) {
            for (JsonElement lElem : json.getAsJsonArray("layouts")) {
                if (lElem.isJsonObject()) {
                    JsonObject lObj = lElem.getAsJsonObject();
                    String variantId = lObj.has("variant_id") ? lObj.get("variant_id").getAsString() : "default";
                    String displaySubtitle = lObj.has("display_subtitle") ? lObj.get("display_subtitle").getAsString() : "";
                    int weight = lObj.has("weight") ? lObj.get("weight").getAsInt() : 1;
                    Identifier structure = parseSafeId(lObj.has("structure") ? lObj.get("structure").getAsString() : "", null);
                    Vec3 entryPoint = parseVec3(lObj.get("entry_point"));
                    String bossDoorMarkerTag = lObj.has("boss_door_marker_tag") ? lObj.get("boss_door_marker_tag").getAsString() : "";

                    List<DungeonRoom> rooms = new ArrayList<>();
                    if (lObj.has("rooms") && lObj.get("rooms").isJsonArray()) {
                        for (JsonElement rmElem : lObj.getAsJsonArray("rooms")) {
                            if (rmElem.isJsonObject()) {
                                JsonObject rmObj = rmElem.getAsJsonObject();
                                String rmId = rmObj.has("id") ? rmObj.get("id").getAsString() : "room";
                                String triggerMarker = rmObj.has("trigger_marker") ? rmObj.get("trigger_marker").getAsString() : "";
                                double triggerRadius = rmObj.has("trigger_radius") ? rmObj.get("trigger_radius").getAsDouble() : 10.0;
                                AABB triggerBox = parseAABB(rmObj.get("trigger_box"));
                                boolean isLockedArena = rmObj.has("is_locked_arena") && rmObj.get("is_locked_arena").getAsBoolean();
                                List<DungeonAction> onEnter = parseActions(rmObj.getAsJsonArray("on_enter"));
                                List<DungeonWave> waves = parseWaves(rmObj.getAsJsonArray("waves"));
                                List<DungeonAction> onCleared = parseActions(rmObj.getAsJsonArray("on_cleared"));
                                rooms.add(new DungeonRoom(rmId, triggerMarker, triggerRadius, triggerBox, isLockedArena, onEnter, waves, onCleared));
                            }
                        }
                    }

                    layouts.add(new DungeonLayoutDefinition(variantId, displaySubtitle, weight, structure, entryPoint, bossDoorMarkerTag, rooms));
                }
            }
        }

        return new DungeonDefinition(
            id, displayName, description, bannerTexture, iconItem, minPlayers, maxPlayers,
            timeLimitSeconds, entryKeyItem, difficulties, lootPreview, bossUnlockConditions, layouts
        );
    }

    private static List<LootPreviewData.LootItemEntry> parseLootList(JsonArray arr) {
        if (arr == null) return List.of();
        List<LootPreviewData.LootItemEntry> list = new ArrayList<>();
        for (JsonElement elem : arr) {
            if (elem.isJsonObject()) {
                JsonObject obj = elem.getAsJsonObject();
                Identifier itemId = parseSafeId(obj.has("item_id") ? obj.get("item_id").getAsString() : "minecraft:air", null);
                int count = obj.has("count") ? obj.get("count").getAsInt() : 1;
                String rarity = obj.has("rarity") ? obj.get("rarity").getAsString() : "common";
                String name = obj.has("display_name") ? obj.get("display_name").getAsString() : itemId.getPath();
                String dropChance = obj.has("drop_chance") ? obj.get("drop_chance").getAsString() : "";
                list.add(new LootPreviewData.LootItemEntry(itemId, count, rarity, name, dropChance));
            }
        }
        return list;
    }

    private static Vec3 parseVec3(JsonElement elem) {
        if (elem == null) return new Vec3(0, 0, 0);
        if (elem.isJsonArray()) {
            JsonArray a = elem.getAsJsonArray();
            double x = a.size() > 0 ? a.get(0).getAsDouble() : 0.0;
            double y = a.size() > 1 ? a.get(1).getAsDouble() : 0.0;
            double z = a.size() > 2 ? a.get(2).getAsDouble() : 0.0;
            return new Vec3(x, y, z);
        }
        if (elem.isJsonObject()) {
            JsonObject o = elem.getAsJsonObject();
            double x = o.has("x") ? o.get("x").getAsDouble() : 0.0;
            double y = o.has("y") ? o.get("y").getAsDouble() : 0.0;
            double z = o.has("z") ? o.get("z").getAsDouble() : 0.0;
            return new Vec3(x, y, z);
        }
        return new Vec3(0, 0, 0);
    }

    private static AABB parseAABB(JsonElement elem) {
        if (elem == null) return new AABB(0, 0, 0, 0, 0, 0);
        if (elem.isJsonArray()) {
            JsonArray a = elem.getAsJsonArray();
            if (a.size() >= 6) {
                return new AABB(
                    a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble(),
                    a.get(3).getAsDouble(), a.get(4).getAsDouble(), a.get(5).getAsDouble()
                );
            }
        }
        if (elem.isJsonObject()) {
            JsonObject o = elem.getAsJsonObject();
            double x0 = o.has("min_x") ? o.get("min_x").getAsDouble() : 0.0;
            double y0 = o.has("min_y") ? o.get("min_y").getAsDouble() : 0.0;
            double z0 = o.has("min_z") ? o.get("min_z").getAsDouble() : 0.0;
            double x1 = o.has("max_x") ? o.get("max_x").getAsDouble() : 0.0;
            double y1 = o.has("max_y") ? o.get("max_y").getAsDouble() : 0.0;
            double z1 = o.has("max_z") ? o.get("max_z").getAsDouble() : 0.0;
            return new AABB(x0, y0, z0, x1, y1, z1);
        }
        return new AABB(0, 0, 0, 0, 0, 0);
    }

    private static List<DungeonWave> parseWaves(JsonArray arr) {
        if (arr == null) return List.of();
        List<DungeonWave> waves = new ArrayList<>();
        for (JsonElement elem : arr) {
            if (elem.isJsonObject()) {
                JsonObject wObj = elem.getAsJsonObject();
                int delayTicks = wObj.has("delay_ticks") ? wObj.get("delay_ticks").getAsInt() : 0;
                List<DungeonMobSpawn> spawns = new ArrayList<>();
                if (wObj.has("spawns") && wObj.get("spawns").isJsonArray()) {
                    for (JsonElement sElem : wObj.getAsJsonArray("spawns")) {
                        if (sElem.isJsonObject()) {
                            JsonObject sObj = sElem.getAsJsonObject();
                            String tag = sObj.has("marker_tag") ? sObj.get("marker_tag").getAsString() : "";
                            Identifier entType = parseSafeId(sObj.has("entity_type") ? sObj.get("entity_type").getAsString() : "minecraft:zombie", null);
                            int cnt = sObj.has("count") ? sObj.get("count").getAsInt() : 1;
                            String targetKey = sObj.has("target_key") ? sObj.get("target_key").getAsString() : "";
                            spawns.add(new DungeonMobSpawn(tag, entType, cnt, targetKey));
                        }
                    }
                }
                waves.add(new DungeonWave(delayTicks, spawns));
            }
        }
        return waves;
    }

    private static List<DungeonAction> parseActions(JsonArray arr) {
        if (arr == null) return List.of();
        List<DungeonAction> actions = new ArrayList<>();
        for (JsonElement elem : arr) {
            if (elem.isJsonObject()) {
                JsonObject aObj = elem.getAsJsonObject();
                String type = aObj.has("type") ? aObj.get("type").getAsString() : "";
                String markerTag = aObj.has("marker_tag") ? aObj.get("marker_tag").getAsString() : "";

                switch (type) {
                    case "lock_door" -> {
                        BlockState state = Blocks.BARRIER.defaultBlockState();
                        if (aObj.has("block")) {
                            Identifier bId = parseSafeId(aObj.get("block").getAsString(), null);
                            if (bId != null && BuiltInRegistries.BLOCK.containsKey(bId)) {
                                state = BuiltInRegistries.BLOCK.getValue(bId).defaultBlockState();
                            }
                        }
                        actions.add(DungeonAction.lockDoor(markerTag, state));
                    }
                    case "unlock_door" -> actions.add(DungeonAction.unlockDoor(markerTag));
                    case "spawn_boss" -> {
                        Identifier bType = parseSafeId(aObj.has("boss_type") ? aObj.get("boss_type").getAsString() : "rpg-perfection:voras", null);
                        float hp = aObj.has("base_health") ? aObj.get("base_health").getAsFloat() : 350.0f;
                        actions.add(DungeonAction.spawnBoss(bType, markerTag, hp));
                    }
                    case "spawn_entity" -> {
                        Identifier eType = parseSafeId(aObj.has("entity_type") ? aObj.get("entity_type").getAsString() : "minecraft:zombie", null);
                        int count = aObj.has("count") ? aObj.get("count").getAsInt() : 1;
                        String tKey = aObj.has("target_key") ? aObj.get("target_key").getAsString() : "";
                        actions.add(DungeonAction.spawnEntity(eType, markerTag, count, tKey));
                    }
                    case "send_title" -> {
                        Component title = aObj.has("title") ? Component.literal(aObj.get("title").getAsString()) : Component.empty();
                        Component sub = aObj.has("subtitle") ? Component.literal(aObj.get("subtitle").getAsString()) : Component.empty();
                        actions.add(DungeonAction.sendTitle(title, sub));
                    }
                    case "play_sound" -> {
                        Identifier sound = parseSafeId(aObj.has("sound") ? aObj.get("sound").getAsString() : "minecraft:entity.experience_orb.pickup", null);
                        float vol = aObj.has("volume") ? aObj.get("volume").getAsFloat() : 1.0f;
                        float pitch = aObj.has("pitch") ? aObj.get("pitch").getAsFloat() : 1.0f;
                        actions.add(DungeonAction.playSound(sound, vol, pitch));
                    }
                    case "open_exit_portal" -> actions.add(DungeonAction.openExitPortal(markerTag));
                }
            }
        }
        return actions;
    }
}
