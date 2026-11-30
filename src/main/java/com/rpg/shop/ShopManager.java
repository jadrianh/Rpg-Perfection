package com.rpg.shop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.netcode.Payloads;
import com.rpg.shop.menu.ShopMenu;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor modular y desacoplado de comercios y transacciones económicas de tiendas.
 * Los comercios se almacenan por mundo en &lt;world&gt;/rpg_data/shops/&lt;shop_id&gt;.json.
 * config/shops se usa únicamente como plantilla opcional al crear un mundo nuevo.
 * Los desbloqueos de ranuras bloqueadas se almacenan individualmente por jugador en player_unlocks.json.
 * <p>
 * La inicialización debe ocurrir en ServerLifecycleEvents.SERVER_STARTING (via setStorageDir),
 * nunca durante onInitialize: crear ItemStack antes de que los componentes de datos estén
 * enlazados provoca "NullPointerException: Components not bound yet" en Minecraft 26.3.
 */
public final class ShopManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-shop");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path shopsDir = FabricLoader.getInstance().getConfigDir().resolve("shops");
    private static Path unlocksFile = shopsDir.resolve("player_unlocks.json");

    private static final Map<String, ShopConfig> SHOPS = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Set<Integer>>> PLAYER_UNLOCKS = new ConcurrentHashMap<>();
    private static final Object UNLOCKS_LOCK = new Object();

    private ShopManager() {}

    public static void setStorageDir(Path worldDataDir) {
        if (worldDataDir == null) return;
        shopsDir = worldDataDir.resolve("shops");
        unlocksFile = shopsDir.resolve("player_unlocks.json");
        try {
            if (!Files.exists(shopsDir)) {
                Files.createDirectories(shopsDir);
            }
            // Auto-migración o copia de plantillas default desde config/shops si el directorio del mundo está vacío
            Path templateDir = FabricLoader.getInstance().getConfigDir().resolve("shops");
            if (Files.exists(templateDir) && Files.isDirectory(templateDir)) {
                try (var stream = Files.list(shopsDir)) {
                    if (stream.findAny().isEmpty()) {
                        int copied = 0;
                        try (var templateStream = Files.list(templateDir)) {
                            for (Path template : templateStream.toList()) {
                                if (template.getFileName().toString().endsWith(".json")) {
                                    try {
                                        Files.copy(template, shopsDir.resolve(template.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                                        copied++;
                                    } catch (Exception ex) {
                                        LOGGER.error("Error al copiar plantilla de tienda: {}", template, ex);
                                    }
                                }
                            }
                        }
                        if (copied > 0) {
                            LOGGER.info("Copiadas {} plantilla(s) de tiendas al mundo desde: {}", copied, templateDir);
                        }
                    }
                }
            }
            loadPlayerUnlocks();
            loadAllShops();

            if (!SHOPS.containsKey("default")) {
                ShopConfig defaultShop = createDefaultShopConfig();
                saveShop(defaultShop);
                SHOPS.put("default", defaultShop);
            }
            LOGGER.info("ShopManager inicializado correctamente con {} tiendas en {}.", SHOPS.size(), shopsDir);
        } catch (Exception e) {
            LOGGER.error("Error al inicializar las tiendas del mundo", e);
        }
    }

    public static void reset() {
        savePlayerUnlocks();
        SHOPS.clear();
        PLAYER_UNLOCKS.clear();
    }

    private static void loadAllShops() {
        SHOPS.clear();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(shopsDir, "*.json")) {
            for (Path entry : stream) {
                String filename = entry.getFileName().toString();
                if ("player_unlocks.json".equalsIgnoreCase(filename)) {
                    continue;
                }
                String id = filename.substring(0, filename.length() - 5);
                ShopConfig config = loadShopFromFile(entry, id);
                if (config != null) {
                    SHOPS.put(config.getId(), config);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error cargando archivos de comercios desde {}", shopsDir, e);
        }
    }

    public static ShopConfig getShop(String shopId) {
        String cleanId = (shopId == null || shopId.isBlank()) ? "default" : shopId.trim();
        ShopConfig config = SHOPS.get(cleanId);
        if (config == null) {
            Path file = shopsDir.resolve(cleanId + ".json");
            if (Files.exists(file)) {
                config = loadShopFromFile(file, cleanId);
            }
            if (config == null) {
                config = new ShopConfig(cleanId, "Tienda");
                saveShop(config);
            }
            SHOPS.put(cleanId, config);
        }
        return config;
    }

    public static List<String> getAllShopIds() {
        List<String> list = new ArrayList<>(SHOPS.keySet());
        Collections.sort(list);
        return list;
    }

    public static boolean saveShop(ShopConfig config) {
        if (config == null || config.getId() == null) return false;
        SHOPS.put(config.getId(), config);
        Path file = shopsDir.resolve(config.getId() + ".json");

        try {
            JsonObject root = new JsonObject();
            root.addProperty("id", config.getId());
            root.addProperty("title", config.getTitle());

            JsonArray tradesArray = new JsonArray();
            for (ShopItemTrade trade : config.getTradesList()) {
                if (trade == null || trade.getItem().isEmpty()) continue;
                JsonObject tObj = new JsonObject();
                tObj.addProperty("slot", trade.getSlotIndex());

                // Serialización del ItemStack mediante el Codec nativo o fallback a id/count
                JsonElement itemElement = ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, trade.getItem()).result().orElse(null);
                if (itemElement != null && itemElement.isJsonObject()) {
                    tObj.add("item", itemElement);
                } else {
                    JsonObject fallback = new JsonObject();
                    fallback.addProperty("id", BuiltInRegistries.ITEM.getKey(trade.getItem().getItem()).toString());
                    fallback.addProperty("count", trade.getItem().getCount());
                    tObj.add("item", fallback);
                }

                tObj.addProperty("buy_price", trade.getBuyPrice());
                tObj.addProperty("sell_price", trade.getSellPrice());
                tObj.addProperty("locked", trade.isLocked());
                tObj.addProperty("unlock_emeralds", trade.getUnlockEmeralds());
                tObj.addProperty("unlock_xp_levels", trade.getUnlockXpLevels());

                tradesArray.add(tObj);
            }
            root.add("trades", tradesArray);

            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(root, writer);
            }
            return true;
        } catch (Exception e) {
            LOGGER.error("Error guardando comercio en {}", file, e);
            return false;
        }
    }

    private static ShopConfig loadShopFromFile(Path file, String fallbackId) {
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) return null;

            String id = root.has("id") ? root.get("id").getAsString() : fallbackId;
            String title = root.has("title") ? root.get("title").getAsString() : "Tienda";
            ShopConfig config = new ShopConfig(id, title);

            if (root.has("trades") && root.get("trades").isJsonArray()) {
                JsonArray arr = root.getAsJsonArray("trades");
                for (JsonElement el : arr) {
                    if (!el.isJsonObject()) continue;
                    JsonObject tObj = el.getAsJsonObject();
                    int slot = tObj.has("slot") ? tObj.get("slot").getAsInt() : 0;
                    if (slot < 0 || slot >= ShopConfig.MAX_SLOTS) continue;

                    ItemStack stack = ItemStack.EMPTY;
                    if (tObj.has("item")) {
                        JsonElement itemElem = tObj.get("item");
                        if (itemElem.isJsonObject()) {
                            stack = ItemStack.CODEC.parse(JsonOps.INSTANCE, itemElem).result().orElse(ItemStack.EMPTY);
                        } else if (itemElem.isJsonPrimitive()) {
                            Identifier itemId = Identifier.tryParse(itemElem.getAsString());
                            if (itemId != null && BuiltInRegistries.ITEM.containsKey(itemId)) {
                                stack = new ItemStack(BuiltInRegistries.ITEM.getValue(itemId), 1);
                            }
                        }
                    }

                    int buyPrice = tObj.has("buy_price") ? tObj.get("buy_price").getAsInt() : 0;
                    int sellPrice = tObj.has("sell_price") ? tObj.get("sell_price").getAsInt() : 0;
                    boolean locked = tObj.has("locked") && tObj.get("locked").getAsBoolean();
                    int unlockEm = tObj.has("unlock_emeralds") ? tObj.get("unlock_emeralds").getAsInt() : 0;
                    int unlockXp = tObj.has("unlock_xp_levels") ? tObj.get("unlock_xp_levels").getAsInt() : 0;

                    if (!stack.isEmpty()) {
                        config.setTrade(slot, new ShopItemTrade(slot, stack, buyPrice, sellPrice, locked, unlockEm, unlockXp));
                    }
                }
            }
            return config;
        } catch (Exception e) {
            LOGGER.error("Error leyendo archivo de tienda {}", file, e);
            return null;
        }
    }

    private static ShopConfig createDefaultShopConfig() {
        ShopConfig cfg = new ShopConfig("default", "Mercado del Reino");
        cfg.setTrade(0, new ShopItemTrade(0, new ItemStack(Items.BREAD, 4), 2, 1, false, 0, 0));
        cfg.setTrade(1, new ShopItemTrade(1, new ItemStack(Items.COOKED_BEEF, 4), 3, 1, false, 0, 0));
        cfg.setTrade(2, new ShopItemTrade(2, new ItemStack(Items.GOLDEN_APPLE, 1), 15, 5, false, 0, 0));
        cfg.setTrade(3, new ShopItemTrade(3, new ItemStack(Items.IRON_SWORD, 1), 12, 4, false, 0, 0));
        cfg.setTrade(4, new ShopItemTrade(4, new ItemStack(Items.SHIELD, 1), 16, 5, false, 0, 0));
        cfg.setTrade(5, new ShopItemTrade(5, new ItemStack(Items.BOW, 1), 14, 4, false, 0, 0));
        cfg.setTrade(6, new ShopItemTrade(6, new ItemStack(Items.ARROW, 16), 4, 1, false, 0, 0));
        cfg.setTrade(7, new ShopItemTrade(7, new ItemStack(Items.DIAMOND_SWORD, 1), 60, 20, true, 50, 5));
        cfg.setTrade(8, new ShopItemTrade(8, new ItemStack(Items.ENDER_PEARL, 4), 32, 8, true, 30, 3));
        cfg.setTrade(9, new ShopItemTrade(9, new ItemStack(Items.TOTEM_OF_UNDYING, 1), 150, 50, true, 100, 10));
        return cfg;
    }

    // --- Persistencia y Consulta de Desbloqueos de Jugador ---

    private static void loadPlayerUnlocks() {
        if (!Files.exists(unlocksFile)) {
            // Migrar desde legacy config si existe
            Path legacyUnlocks = FabricLoader.getInstance().getConfigDir().resolve("shops").resolve("player_unlocks.json");
            if (Files.exists(legacyUnlocks)) {
                try {
                    Files.copy(legacyUnlocks, unlocksFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    LOGGER.info("Desbloqueos legacy de tiendas migrados exitosamente a: {}", unlocksFile);
                } catch (Exception ex) {
                    LOGGER.error("Error al migrar player_unlocks.json legacy", ex);
                }
            }
        }
        if (!Files.exists(unlocksFile)) return;
        try (Reader reader = Files.newBufferedReader(unlocksFile)) {
            JsonObject root = GSON.fromJson(reader, JsonObject.class);
            if (root == null) return;

            PLAYER_UNLOCKS.clear();
            for (Map.Entry<String, JsonElement> playerEntry : root.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(playerEntry.getKey());
                    if (playerEntry.getValue().isJsonObject()) {
                        JsonObject shopMapObj = playerEntry.getValue().getAsJsonObject();
                        Map<String, Set<Integer>> shopMap = new HashMap<>();
                        for (Map.Entry<String, JsonElement> sEntry : shopMapObj.entrySet()) {
                            Set<Integer> slotSet = new HashSet<>();
                            if (sEntry.getValue().isJsonArray()) {
                                for (JsonElement slotElem : sEntry.getValue().getAsJsonArray()) {
                                    slotSet.add(slotElem.getAsInt());
                                }
                            }
                            shopMap.put(sEntry.getKey(), slotSet);
                        }
                        PLAYER_UNLOCKS.put(uuid, shopMap);
                    }
                } catch (Exception ex) {
                    LOGGER.warn("UUID invalido en player_unlocks.json: {}", playerEntry.getKey());
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar {}", unlocksFile, e);
        }
    }

    private static void savePlayerUnlocks() {
        synchronized (UNLOCKS_LOCK) {
            try {
                if (unlocksFile.getParent() != null && !Files.exists(unlocksFile.getParent())) {
                    Files.createDirectories(unlocksFile.getParent());
                }
                JsonObject root = new JsonObject();
                for (Map.Entry<UUID, Map<String, Set<Integer>>> pEntry : PLAYER_UNLOCKS.entrySet()) {
                    JsonObject shopsObj = new JsonObject();
                    for (Map.Entry<String, Set<Integer>> sEntry : pEntry.getValue().entrySet()) {
                        JsonArray slotArr = new JsonArray();
                        for (Integer slot : sEntry.getValue()) {
                            slotArr.add(slot);
                        }
                        shopsObj.add(sEntry.getKey(), slotArr);
                    }
                    root.add(pEntry.getKey().toString(), shopsObj);
                }

                try (Writer writer = Files.newBufferedWriter(unlocksFile)) {
                    GSON.toJson(root, writer);
                }
            } catch (Exception e) {
                LOGGER.error("Error al guardar {}", unlocksFile, e);
            }
        }
    }

    public static Set<Integer> getUnlockedSlots(UUID playerUuid, String shopId) {
        if (playerUuid == null || shopId == null) return Collections.emptySet();
        Map<String, Set<Integer>> playerShops = PLAYER_UNLOCKS.get(playerUuid);
        if (playerShops == null) return Collections.emptySet();
        Set<Integer> slots = playerShops.get(shopId);
        return slots != null ? Collections.unmodifiableSet(slots) : Collections.emptySet();
    }

    public static boolean isUnlocked(UUID playerUuid, String shopId, int slotIndex) {
        ShopConfig config = getShop(shopId);
        ShopItemTrade trade = config.getTrade(slotIndex);
        if (trade == null) return false;
        if (!trade.isLocked()) return true;

        Map<String, Set<Integer>> playerShops = PLAYER_UNLOCKS.get(playerUuid);
        if (playerShops == null) return false;
        Set<Integer> slots = playerShops.get(shopId);
        return slots != null && slots.contains(slotIndex);
    }

    public static void addPlayerUnlock(UUID playerUuid, String shopId, int slotIndex) {
        if (playerUuid == null || shopId == null) return;
        synchronized (UNLOCKS_LOCK) {
            PLAYER_UNLOCKS
                .computeIfAbsent(playerUuid, u -> new ConcurrentHashMap<>())
                .computeIfAbsent(shopId, s -> ConcurrentHashMap.newKeySet())
                .add(slotIndex);
            savePlayerUnlocks();
        }
    }

    // --- Apertura y Transacciones en el Servidor ---

    private static boolean hasShopOpen(ServerPlayer player, String shopId) {
        return player.containerMenu instanceof ShopMenu menu && menu.getShopId() != null && menu.getShopId().equals(shopId);
    }

    public static void openShop(ServerPlayer player, String shopId) {
        ShopConfig config = getShop(shopId);
        Set<Integer> unlocked = getUnlockedSlots(player.getUUID(), config.getId());

        player.openMenu(new SimpleMenuProvider(
            (containerId, playerInv, p) -> new ShopMenu(containerId, playerInv, config, unlocked),
            Component.literal(config.getTitle())
        ));

        // Sincronizar catálogo de comercios y desbloqueos actuales al cliente
        ServerPlayNetworking.send(player, new Payloads.SyncShopDataPayload(
            config.getId(),
            config.getTitle(),
            config.getTradesList(),
            unlocked
        ));

        // Sincronizar saldo de esmeraldas
        EmeraldBankManager.syncBalance(player);
    }

    /**
     * Ejecuta la compra de 1 unidad/lote del comercio solicitado.
     * Entrega el ítem directamente al ratón (carried stack) del jugador, estilo creativo.
     * Prioriza saldo virtual del banco; consume esmeraldas físicas del inventario si no alcanza.
     */
    public static void buy(ServerPlayer player, String shopId, int slotIndex) {
        if (player == null || !player.isAlive()) return;
        if (!hasShopOpen(player, shopId)) return;
        ShopConfig config = getShop(shopId);
        ShopItemTrade trade = config.getTrade(slotIndex);
        if (trade == null || trade.getItem().isEmpty() || !trade.canBuy() || trade.getBuyPrice() <= 0) return;

        // Validar desbloqueo si el slot requiere autorización
        if (trade.isLocked() && !isUnlocked(player.getUUID(), shopId, slotIndex)) {
            return;
        }

        // Validar si el cursor puede recibir el ítem antes de deducir fondos
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(carried, trade.getItem())) {
                return; // Cursor tiene otro ítem
            }
            if (carried.getCount() + trade.getItem().getCount() > carried.getMaxStackSize()) {
                return; // Cursor lleno
            }
        }

        int cost = trade.getBuyPrice();
        long bank = EmeraldBankManager.getBalance(player.getUUID());
        int physical = EmeraldBankManager.countPhysicalEmeralds(player);

        if (bank + physical < cost) {
            return; // Fondos insuficientes
        }

        // Deducción con prioridad: primero banco virtual, luego inventario físico
        if (bank >= cost) {
            EmeraldBankManager.removeBalance(player.getUUID(), cost);
        } else {
            int fromBank = (int) bank;
            EmeraldBankManager.setBalance(player.getUUID(), 0L);
            int remainder = cost - fromBank;
            EmeraldBankManager.consumePhysicalEmeralds(player, remainder);
        }

        // Entregar el ítem al ratón (carried stack) estilo creativo
        ItemStack purchased = trade.getItem().copy();
        if (carried.isEmpty()) {
            player.containerMenu.setCarried(purchased);
        } else {
            carried.grow(purchased.getCount());
            player.containerMenu.setCarried(carried);
        }
        player.containerMenu.broadcastChanges();

        EmeraldBankManager.syncBalance(player);

        // Feedback sonoro
        player.level().playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.ITEM_PICKUP,
            SoundSource.PLAYERS,
            0.6f, 1.4f
        );
    }

    /**
     * Ejecuta la venta de un ítem correspondiente al comercio solicitado.
     * Prioriza vender desde el ítem seleccionado en el ratón (carried stack), o en su defecto desde el inventario.
     * Las esmeraldas ganadas se depositan DIRECTAMENTE a la cuenta de banco del jugador.
     * Si el ítem está dañado, el precio se reduce proporcionalmente a su durabilidad restante.
     */
    public static void sell(ServerPlayer player, String shopId, int slotIndex, boolean sellAll) {
        if (player == null || !player.isAlive()) return;
        if (!hasShopOpen(player, shopId)) return;
        ShopConfig config = getShop(shopId);
        ShopItemTrade trade = config.getTrade(slotIndex);
        if (trade == null || trade.getItem().isEmpty() || !trade.canSell()) return;

        if (trade.isLocked() && !isUnlocked(player.getUUID(), shopId, slotIndex)) {
            return;
        }

        int baseSellPrice = trade.getSellPrice();
        var targetItem = trade.getItem().getItem();

        // 1. Prioridad: Vender desde el ratón (carried stack) si el jugador tiene el ítem en la mano
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && carried.is(targetItem)) {
            if (!sellAll) {
                int price = calculateDurabilitySellPrice(carried, baseSellPrice);
                carried.shrink(1);
                player.containerMenu.setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                player.containerMenu.broadcastChanges();

                EmeraldBankManager.addBalance(player.getUUID(), price);
                EmeraldBankManager.syncBalance(player);

                player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.6f, 1.2f
                );
                return;
            } else {
                int totalEarned = 0;
                int count = carried.getCount();
                for (int c = 0; c < count; c++) {
                    totalEarned += calculateDurabilitySellPrice(carried, baseSellPrice);
                }
                player.containerMenu.setCarried(ItemStack.EMPTY);
                player.containerMenu.broadcastChanges();

                if (totalEarned > 0) {
                    EmeraldBankManager.addBalance(player.getUUID(), totalEarned);
                    EmeraldBankManager.syncBalance(player);

                    player.level().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS,
                        0.6f, 1.2f
                    );
                }
                return;
            }
        }

        // 2. Si el ratón no tiene el ítem, vender desde las casillas del inventario
        var inv = player.getInventory();
        if (!sellAll) {
            // Vender 1 sola unidad o lote individual
            for (int i = 0; i < 36; i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.is(targetItem)) {
                    int price = calculateDurabilitySellPrice(stack, baseSellPrice);
                    stack.shrink(1);

                    EmeraldBankManager.addBalance(player.getUUID(), price);
                    EmeraldBankManager.syncBalance(player);

                    player.level().playSound(
                        null,
                        player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS,
                        0.6f, 1.2f
                    );
                    break;
                }
            }
        } else {
            // Shift + Clic derecho: Vender todo
            int totalEarned = 0;
            int countSold = 0;

            for (int i = 0; i < 36; i++) {
                ItemStack stack = inv.getItem(i);
                if (stack.is(targetItem)) {
                    int count = stack.getCount();
                    for (int c = 0; c < count; c++) {
                        totalEarned += calculateDurabilitySellPrice(stack, baseSellPrice);
                    }
                    stack.setCount(0);
                    countSold += count;
                }
            }

            if (countSold > 0 && totalEarned > 0) {
                EmeraldBankManager.addBalance(player.getUUID(), totalEarned);
                EmeraldBankManager.syncBalance(player);

                player.level().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS,
                    0.7f, 1.2f
                );
            }
        }
    }

    /**
     * Desbloquea un comercio bloqueado pagando la cantidad requerida de Esmeraldas y/o Niveles de XP.
     */
    public static void unlock(ServerPlayer player, String shopId, int slotIndex) {
        if (player == null || !player.isAlive()) return;
        if (!hasShopOpen(player, shopId)) return;
        ShopConfig config = getShop(shopId);
        ShopItemTrade trade = config.getTrade(slotIndex);
        if (trade == null || !trade.isLocked()) return;

        if (isUnlocked(player.getUUID(), shopId, slotIndex)) {
            return; // Ya desbloqueado previamente
        }

        int reqEmeralds = trade.getUnlockEmeralds();
        int reqXp = trade.getUnlockXpLevels();

        // 1. Validar fondos de esmeraldas
        if (reqEmeralds > 0) {
            long bank = EmeraldBankManager.getBalance(player.getUUID());
            int physical = EmeraldBankManager.countPhysicalEmeralds(player);
            if (bank + physical < reqEmeralds) {
                return;
            }
        }

        // 2. Validar niveles de experiencia del jugador
        if (reqXp > 0) {
            if (player.experienceLevel < reqXp) {
                return;
            }
        }

        // 3. Cobrar esmeraldas
        if (reqEmeralds > 0) {
            long bank = EmeraldBankManager.getBalance(player.getUUID());
            if (bank >= reqEmeralds) {
                EmeraldBankManager.removeBalance(player.getUUID(), reqEmeralds);
            } else {
                int fromBank = (int) bank;
                EmeraldBankManager.setBalance(player.getUUID(), 0L);
                int remainder = reqEmeralds - fromBank;
                EmeraldBankManager.consumePhysicalEmeralds(player, remainder);
            }
            EmeraldBankManager.syncBalance(player);
        }

        // 4. Cobrar niveles de experiencia
        if (reqXp > 0) {
            player.setExperienceLevels(player.experienceLevel - reqXp);
        }

        // 5. Registrar desbloqueo persistente
        addPlayerUnlock(player.getUUID(), shopId, slotIndex);

        // 6. Sincronizar desbloqueo al cliente y reproducir sonido de recompensa
        ServerPlayNetworking.send(player, new Payloads.ShopSyncUnlocksPayload(
            shopId,
            getUnlockedSlots(player.getUUID(), shopId)
        ));

        player.level().playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.PLAYERS,
            0.8f, 1.1f
        );
    }

    private static int calculateDurabilitySellPrice(ItemStack stack, int basePrice) {
        if (stack.isDamageableItem() && stack.isDamaged()) {
            int maxDmg = stack.getMaxDamage();
            int dmg = stack.getDamageValue();
            double ratio = Math.max(0.0, 1.0 - ((double) dmg / maxDmg));
            return Math.max(1, (int) Math.round(basePrice * ratio));
        }
        return basePrice;
    }
}
