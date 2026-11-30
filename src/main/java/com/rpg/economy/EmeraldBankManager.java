package com.rpg.economy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestor central de economía virtual y bóveda de esmeraldas.
 * Persiste datos en config/rpg_bank_data/<UUID>.json y previene duplicaciones y memory leaks.
 */
public final class EmeraldBankManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-bank");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path storageDir = FabricLoader.getInstance().getConfigDir().resolve("rpg_bank_data");

    // Caché en memoria indexada estrictamente por UUID para no retener instancias de ServerPlayer
    private static final Map<UUID, Long> BALANCES = new ConcurrentHashMap<>();
    private static final Object LOCK = new Object();

    private EmeraldBankManager() {}

    public static void init() {
        try {
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }
        } catch (Exception e) {
            LOGGER.error("Error al inicializar el directorio de almacenamiento de banco", e);
        }
    }

    public static void setStorageDir(Path worldDataDir) {
        if (worldDataDir == null) return;
        storageDir = worldDataDir.resolve("bank");
        try {
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }
            // Auto-migración desde legacy config/rpg_bank_data si la carpeta del mundo está vacía
            Path legacyDir = FabricLoader.getInstance().getConfigDir().resolve("rpg_bank_data");
            if (Files.exists(legacyDir) && Files.isDirectory(legacyDir)) {
                try (var stream = Files.list(storageDir)) {
                    if (stream.findAny().isEmpty()) {
                        try (var legacyStream = Files.list(legacyDir)) {
                            legacyStream.forEach(f -> {
                                if (f.getFileName().toString().endsWith(".json")) {
                                    try {
                                        Files.copy(f, storageDir.resolve(f.getFileName()), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                                    } catch (Exception ex) {
                                        LOGGER.error("Error al migrar archivo de banco legacy: {}", f, ex);
                                    }
                                }
                            });
                        }
                        LOGGER.info("Datos legacy de banco migrados exitosamente a: {}", storageDir);
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error al inicializar el directorio de almacenamiento de banco del mundo", e);
        }
    }

    public static void reset() {
        saveAll();
        BALANCES.clear();
    }

    public static void loadPlayer(UUID uuid) {
        Path playerFile = storageDir.resolve(uuid.toString() + ".json");
        if (!Files.exists(playerFile)) {
            BALANCES.put(uuid, 0L);
            return;
        }

        try (Reader reader = Files.newBufferedReader(playerFile)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json != null && json.has("balance")) {
                BALANCES.put(uuid, Math.max(0L, json.get("balance").getAsLong()));
            } else {
                BALANCES.put(uuid, 0L);
            }
        } catch (Exception e) {
            LOGGER.error("No se pudieron cargar los datos de banco para el jugador UUID: {}", uuid, e);
            try {
                Files.copy(playerFile, playerFile.resolveSibling(playerFile.getFileName() + ".corrupt"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception ignored) {}
            BALANCES.put(uuid, 0L);
        }
    }

    public static void savePlayer(UUID uuid) {
        Long balance = BALANCES.get(uuid);
        if (balance == null) return;

        Path playerFile = storageDir.resolve(uuid.toString() + ".json");
        try {
            JsonObject json = new JsonObject();
            json.addProperty("uuid", uuid.toString());
            json.addProperty("balance", balance);
            json.addProperty("updated_at", System.currentTimeMillis());

            Path tmp = playerFile.resolveSibling(playerFile.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tmp)) {
                GSON.toJson(json, writer);
            }
            try {
                Files.move(tmp, playerFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tmp, playerFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LOGGER.error("No se pudieron guardar los datos de banco para el jugador UUID: {}", uuid, e);
        }
    }

    public static void unloadPlayer(UUID uuid) {
        savePlayer(uuid);
        BALANCES.remove(uuid);
    }

    public static void saveAll() {
        for (UUID uuid : BALANCES.keySet()) {
            savePlayer(uuid);
        }
    }

    public static long getBalance(UUID uuid) {
        return BALANCES.getOrDefault(uuid, 0L);
    }

    public static boolean setBalance(UUID uuid, long amount) {
        if (amount < 0) return false;
        synchronized (LOCK) {
            BALANCES.put(uuid, amount);
            savePlayer(uuid);
            return true;
        }
    }

    public static boolean addBalance(UUID uuid, long amount) {
        if (amount <= 0) return false;
        synchronized (LOCK) {
            long current = getBalance(uuid);
            BALANCES.put(uuid, current + amount);
            savePlayer(uuid);
            return true;
        }
    }

    public static boolean removeBalance(UUID uuid, long amount) {
        if (amount <= 0) return false;
        synchronized (LOCK) {
            long current = getBalance(uuid);
            if (current < amount) return false;
            BALANCES.put(uuid, current - amount);
            savePlayer(uuid);
            return true;
        }
    }

    public static void syncBalance(ServerPlayer player) {
        if (player == null) return;
        long balance = getBalance(player.getUUID());
        ServerPlayNetworking.send(player, new Payloads.SyncBalancePayload(balance));
    }

    /**
     * Deposita esmeraldas físicas (y bloques de esmeralda) del inventario del jugador en su cuenta virtual.
     * @param player Jugador que realiza el depósito.
     * @param maxToDeposit Cantidad máxima a depositar (0 o negativo indica depositar todo).
     * @return Total de esmeraldas depositadas.
     */
    public static int depositPhysicalEmeralds(ServerPlayer player, int maxToDeposit) {
        Inventory inv = player.getInventory();
        int totalFound = 0;

        // 1. Contar esmeraldas y bloques en el inventario principal
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                totalFound += stack.getCount();
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                totalFound += stack.getCount() * 9;
            }
        }

        if (totalFound == 0) {
            return 0;
        }

        int targetDeposit = (maxToDeposit <= 0) ? totalFound : Math.min(totalFound, maxToDeposit);
        int remainingToDeduct = targetDeposit;

        // 2. Consumir del inventario
        for (int i = 0; i < 36 && remainingToDeduct > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                int count = stack.getCount();
                int take = Math.min(count, remainingToDeduct);
                stack.shrink(take);
                remainingToDeduct -= take;
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                int count = stack.getCount();
                int blockValue = count * 9;
                if (blockValue <= remainingToDeduct) {
                    stack.shrink(count);
                    remainingToDeduct -= blockValue;
                } else {
                    int blocksToTake = remainingToDeduct / 9;
                    int leftoverEmeralds = remainingToDeduct % 9;
                    stack.shrink(blocksToTake);
                    remainingToDeduct -= (blocksToTake * 9);

                    if (leftoverEmeralds > 0 && stack.getCount() > 0) {
                        stack.shrink(1);
                        int returnEmeralds = 9 - leftoverEmeralds;
                        ItemStack change = new ItemStack(Items.EMERALD, returnEmeralds);
                        if (!inv.add(change)) {
                            player.drop(change, false, Prediction.SERVER_ONLY);
                        }
                        remainingToDeduct = 0;
                    }
                }
            }
        }

        int actualDeposited = targetDeposit - remainingToDeduct;
        addBalance(player.getUUID(), actualDeposited);

        // Efecto de sonido de depósito exitoso
        player.level().playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.PLAYERS,
            0.8f, 1.2f
        );

        return actualDeposited;
    }

    /**
     * Cuenta el total de esmeraldas físicas en el inventario del jugador (incluyendo bloques x9).
     */
    public static int countPhysicalEmeralds(ServerPlayer player) {
        if (player == null) return 0;
        Inventory inv = player.getInventory();
        int totalFound = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                totalFound += stack.getCount();
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                totalFound += stack.getCount() * 9;
            }
        }
        return totalFound;
    }

    /**
     * Consume una cantidad exacta de esmeraldas físicas del inventario del jugador,
     * descomponiendo bloques y devolviendo el cambio si es necesario.
     * @return true si se consumió la cantidad solicitada con éxito, false si no tenía suficientes.
     */
    public static boolean consumePhysicalEmeralds(ServerPlayer player, int amount) {
        if (amount <= 0) return true;
        if (player == null) return false;

        int available = countPhysicalEmeralds(player);
        if (available < amount) {
            return false;
        }

        Inventory inv = player.getInventory();
        int remainingToDeduct = amount;

        for (int i = 0; i < 36 && remainingToDeduct > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                int count = stack.getCount();
                int take = Math.min(count, remainingToDeduct);
                stack.shrink(take);
                remainingToDeduct -= take;
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                int count = stack.getCount();
                int blockValue = count * 9;
                if (blockValue <= remainingToDeduct) {
                    stack.shrink(count);
                    remainingToDeduct -= blockValue;
                } else {
                    int blocksToTake = remainingToDeduct / 9;
                    int leftoverEmeralds = remainingToDeduct % 9;
                    stack.shrink(blocksToTake);
                    remainingToDeduct -= (blocksToTake * 9);

                    if (leftoverEmeralds > 0 && stack.getCount() > 0) {
                        stack.shrink(1);
                        int returnEmeralds = 9 - leftoverEmeralds;
                        ItemStack change = new ItemStack(Items.EMERALD, returnEmeralds);
                        if (!inv.add(change)) {
                            player.drop(change, false, Prediction.SERVER_ONLY);
                        }
                        remainingToDeduct = 0;
                    }
                }
            }
        }

        return remainingToDeduct == 0;
    }

    /**
     * Retira esmeraldas del banco virtual y las entrega físicamente al inventario (bloques primero).
     * @param player Jugador que realiza el retiro.
     * @param amount Cantidad a retirar.
     * @return Cantidad retirada, o -1 si los fondos son insuficientes.
     */
    public static int withdrawPhysicalEmeralds(ServerPlayer player, int amount) {
        if (amount <= 0) return 0;
        UUID uuid = player.getUUID();
        long balance = getBalance(uuid);

        if (balance < amount) {
            return -1; // Fondos insuficientes
        }

        Inventory inv = player.getInventory();
        int blocks = amount / 9;
        int singles = amount % 9;

        // Entregar bloques primero para ahorrar espacio de inventario
        if (blocks > 0) {
            ItemStack blockStack = new ItemStack(Items.EMERALD_BLOCK, blocks);
            if (!inv.add(blockStack)) {
                player.drop(blockStack, false, Prediction.SERVER_ONLY);
            }
        }

        // Entregar esmeraldas sueltas restantes
        if (singles > 0) {
            ItemStack singleStack = new ItemStack(Items.EMERALD, singles);
            if (!inv.add(singleStack)) {
                player.drop(singleStack, false, Prediction.SERVER_ONLY);
            }
        }

        removeBalance(uuid, amount);

        // Efecto de sonido de retiro exitoso
        player.level().playSound(
            null,
            player.getX(), player.getY(), player.getZ(),
            SoundEvents.EXPERIENCE_ORB_PICKUP,
            SoundSource.PLAYERS,
            0.8f, 1.0f
        );

        return amount;
    }
}
