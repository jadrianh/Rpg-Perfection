package com.rpg.gravestone;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.rpg.RpgPerfection;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import com.rpg.equipment.preset.PresetData;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class GravestoneManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("rpg-gravestones");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configPath = FabricLoader.getInstance().getConfigDir().resolve("rpg_gravestones.json");

    public record GraveRecord(
        UUID ownerUuid,
        String dimension,
        int x,
        int y,
        int z,
        long timestamp
    ) {}

    private static final Map<UUID, List<GraveRecord>> PLAYER_GRAVES = new ConcurrentHashMap<>();

    private GravestoneManager() {}

    public static void init() {
        load();
        LOGGER.info("GravestoneManager inicializado correctamente.");
    }

    public static void setStorageDir(Path worldDataDir) {
        if (worldDataDir == null) return;
        configPath = worldDataDir.resolve("gravestones.json");
        try {
            if (!Files.exists(configPath)) {
                Path legacyFile = FabricLoader.getInstance().getConfigDir().resolve("rpg_gravestones.json");
                if (Files.exists(legacyFile)) {
                    if (configPath.getParent() != null && !Files.exists(configPath.getParent())) {
                        Files.createDirectories(configPath.getParent());
                    }
                    Files.copy(legacyFile, configPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    LOGGER.info("Datos legacy de tumbas migrados exitosamente a: {}", configPath);
                }
            }
            load();
        } catch (Exception e) {
            LOGGER.error("Error al inicializar la ruta de almacenamiento de tumbas del mundo", e);
        }
    }

    public static void reset() {
        save();
        PLAYER_GRAVES.clear();
    }

    public static synchronized void load() {
        PLAYER_GRAVES.clear();
        if (!Files.exists(configPath)) return;

        try (Reader reader = Files.newBufferedReader(configPath)) {
            Type mapType = new TypeToken<Map<String, List<GraveRecord>>>(){}.getType();
            Map<String, List<GraveRecord>> loaded = GSON.fromJson(reader, mapType);
            if (loaded != null) {
                for (var entry : loaded.entrySet()) {
                    try {
                        UUID uuid = UUID.fromString(entry.getKey());
                        PLAYER_GRAVES.put(uuid, new CopyOnWriteArrayList<>(entry.getValue()));
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            LOGGER.error("Error al cargar {}", configPath, e);
        }
    }

    public static synchronized void save() {
        try {
            if (configPath.getParent() != null) {
                Files.createDirectories(configPath.getParent());
            }
            Map<String, List<GraveRecord>> serialized = new HashMap<>();
            for (var entry : PLAYER_GRAVES.entrySet()) {
                serialized.put(entry.getKey().toString(), new ArrayList<>(entry.getValue()));
            }
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(serialized, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Error al guardar {}", configPath, e);
        }
    }

    public static void handlePlayerDeath(ServerPlayer player) {
        EquipmentPresetManager presetManager = null;
        if (player instanceof IEquipmentPresetHolder holder) {
            presetManager = holder.rpg$getPresetManager();
        }
        ArtifactInventory activeArtifacts = null;
        if (player instanceof IArtifactHolder artifactHolder) {
            activeArtifacts = artifactHolder.rpg$getArtifactInventory();
        }

        int activeIndex = 0;
        if (presetManager != null) {
            activeIndex = presetManager.getActivePresetIndex();
            PresetData activePreset = presetManager.getPreset(activeIndex);
            // Sincronizar armadura viva y artefactos activos en el perfil activo
            activePreset.setArmor(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD));
            activePreset.setArmor(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST));
            activePreset.setArmor(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS));
            activePreset.setArmor(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET));
            if (activeArtifacts != null) {
                // Si hay un morral activo, persistir sus ítems en el componente antes de guardarlo en el preset
                if (player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
                    var satchelData = satchelHolder.rpg$getSatchelData();
                    if (satchelData != null) {
                        ItemStack back = activeArtifacts.getItem(ArtifactInventory.BACK_SLOT);
                        if (!back.isEmpty() && back.getItem() instanceof com.rpg.item.SatchelItem) {
                            satchelData.getSatchelInventory().saveToSatchelStack(back);
                        }
                        satchelData.setActive(false, false);
                    }
                }
                activePreset.getArtifacts().copyFrom(activeArtifacts);
            }
        }

        ServerLevel level = player.level();
        BlockPos deathPos = player.blockPosition();

        // 1. Manejo de caída al vacío
        if (deathPos.getY() < level.getMinY()) {
            deathPos = new BlockPos(deathPos.getX(), level.getMinY() + 2, deathPos.getZ());
            level.setBlockAndUpdate(deathPos.below(), Blocks.STONE.defaultBlockState());
        } else {
            // Asegurar que la tumba no quede enterrada dentro de un bloque sólido del suelo (ej. dirt path, losa, o impacto)
            if (!level.getBlockState(deathPos).isAir() && !level.getBlockState(deathPos).canBeReplaced()) {
                if (level.getBlockState(deathPos.above()).isAir() || level.getBlockState(deathPos.above()).canBeReplaced()) {
                    deathPos = deathPos.above();
                }
            }

            // 2. Manejo de fluidos: lava (obsidiana) y agua (coral azul)
            if (level.getFluidState(deathPos).is(FluidTags.LAVA) || level.getFluidState(deathPos.below()).is(FluidTags.LAVA)) {
                level.setBlockAndUpdate(deathPos.below(), Blocks.OBSIDIAN.defaultBlockState());
            } else if (level.getFluidState(deathPos).is(FluidTags.WATER) || level.getFluidState(deathPos.below()).is(FluidTags.WATER)) {
                level.setBlockAndUpdate(deathPos.below(), Blocks.TUBE_CORAL_BLOCK.defaultBlockState());
            } else if (level.getBlockState(deathPos.below()).isAir() || level.getBlockState(deathPos.below()).canBeReplaced()) {
                level.setBlockAndUpdate(deathPos.below(), Blocks.COBBLESTONE.defaultBlockState());
            }
        }

        // 3. Colocar bloque con variante aleatoria (0..2)
        int variant = player.getRandom().nextInt(3);
        Direction facing = player.getDirection().getOpposite();
        BlockState state = RpgPerfection.GRAVESTONE_BLOCK.defaultBlockState()
            .setValue(GravestoneBlock.FACING, facing)
            .setValue(GravestoneBlock.VARIANT, variant);

        boolean placed = level.setBlockAndUpdate(deathPos, state);
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(deathPos);

        // Si falló colocarlo en deathPos, intentar en deathPos.above() antes del fallback
        if (!placed || !(be instanceof GravestoneBlockEntity)) {
            deathPos = deathPos.above();
            if (level.getBlockState(deathPos.below()).isAir() || level.getBlockState(deathPos.below()).canBeReplaced()) {
                level.setBlockAndUpdate(deathPos.below(), Blocks.COBBLESTONE.defaultBlockState());
            }
            placed = level.setBlockAndUpdate(deathPos, state);
            be = level.getBlockEntity(deathPos);
        }

        // Fallback contra pérdida si no se pudo colocar físicamente la tumba
        if (!placed || !(be instanceof GravestoneBlockEntity grave)) {
            player.getInventory().dropAll();

            if (presetManager != null) {
                for (int p = 0; p < EquipmentPresetManager.PRESET_COUNT; p++) {
                    PresetData pData = presetManager.getPreset(p);
                    for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                        ItemStack armor = pData.getArmor(slot);
                        if (!armor.isEmpty()) {
                            player.drop(armor.copy(), true, Prediction.SERVER_ONLY);
                        }
                    }
                    var arts = pData.getArtifacts();
                    for (int a = 0; a < arts.getContainerSize(); a++) {
                        ItemStack art = arts.getItem(a);
                        if (!art.isEmpty()) {
                            player.drop(art.copy(), true, Prediction.SERVER_ONLY);
                        }
                    }
                }
            }

            if (activeArtifacts != null) {
                activeArtifacts.removeAllModifiers();
                activeArtifacts.clearContent();
            }
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                player.setItemSlot(slot, ItemStack.EMPTY);
            }
            if (presetManager != null) {
                presetManager.clearAllPresets();
            }
            if (player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
                var satchelData = satchelHolder.rpg$getSatchelData();
                if (satchelData != null) {
                    satchelData.getSatchelInventory().clearContent();
                    satchelData.setActive(false, false);
                }
            }
            return;
        }

        // 4. Poblar BlockEntity con inventario general, presets y 75% EXP
        grave.populateFromPlayer(player, presetManager, activeIndex);

        // 5. Desconexión de modificadores y purga en el jugador
        if (activeArtifacts != null) {
            activeArtifacts.removeAllModifiers();
            activeArtifacts.clearContent();
        }
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }
        player.getInventory().clearContent();
        player.totalExperience = 0;
        player.experienceLevel = 0;
        player.experienceProgress = 0.0f;

        if (presetManager != null) {
            presetManager.clearAllPresets();
        }
        if (player instanceof com.rpg.inventory.satchel.IHaveSatchelData satchelHolder) {
            var satchelData = satchelHolder.rpg$getSatchelData();
            if (satchelData != null) {
                satchelData.getSatchelInventory().clearContent();
                satchelData.setActive(false, false);
            }
        }

        // 6. Registrar en la cola de tumbas
        addGrave(player.level().getServer(), player.getUUID(), level.dimension().identifier().toString(), deathPos);
    }

    public static void addGrave(MinecraftServer server, UUID owner, String dimension, BlockPos pos) {
        List<GraveRecord> list = PLAYER_GRAVES.computeIfAbsent(owner, k -> new CopyOnWriteArrayList<>());

        // Límite estricto de 3 tumbas activas por jugador
        if (list.size() >= 3) {
            GraveRecord oldest = list.remove(0); // Descartar la 1ª (más antigua)
            if (server != null) {
                try {
                    ServerLevel oldLevel = server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(oldest.dimension())));
                    if (oldLevel != null) {
                        BlockPos oldPos = new BlockPos(oldest.x(), oldest.y(), oldest.z());
                        if (oldLevel.getBlockState(oldPos).is(RpgPerfection.GRAVESTONE_BLOCK)) {
                            if (oldLevel.getBlockEntity(oldPos) instanceof GravestoneBlockEntity oldGrave) {
                                oldGrave.dropAllToWorld(oldLevel, oldPos);
                            }
                            oldLevel.removeBlock(oldPos, false);
                        }
                    }
                } catch (Exception e) {
                    LOGGER.warn("No se pudo desocupar la tumba descartada en {}", oldest, e);
                }
            }
        }

        list.add(new GraveRecord(owner, dimension, pos.getX(), pos.getY(), pos.getZ(), System.currentTimeMillis()));
        save();
    }

    public static void removeGrave(UUID owner, String dimension, BlockPos pos) {
        List<GraveRecord> list = PLAYER_GRAVES.get(owner);
        if (list != null) {
            list.removeIf(r -> r.dimension().equalsIgnoreCase(dimension) && r.x() == pos.getX() && r.y() == pos.getY() && r.z() == pos.getZ());
            save();
        }
    }

    public static List<GraveRecord> getGraves(UUID owner) {
        return PLAYER_GRAVES.getOrDefault(owner, Collections.emptyList());
    }

    public static boolean teleportToGrave(ServerPlayer player, int graveIndex) {
        List<GraveRecord> list = getGraves(player.getUUID());
        if (graveIndex < 0 || graveIndex >= list.size()) {
            player.sendSystemMessage(Component.literal("§cLa tumba seleccionada no existe o ya ha sido reclamada."));
            return false;
        }

        GraveRecord grave = list.get(graveIndex);
        int cost = 250;
        MinecraftServer preServer = player.level().getServer();
        if (preServer == null || preServer.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(grave.dimension()))) == null) {
            player.sendSystemMessage(Component.literal("§cLa dimensión de la tumba no está disponible."));
            return false;
        }

        // 1. Validar fondos: banco virtual primero
        boolean paid = EmeraldBankManager.removeBalance(player.getUUID(), cost);
        if (paid) {
            EmeraldBankManager.syncBalance(player);
        } else {
            // 2. Si no alcanza en el banco, validar esmeraldas físicas en inventario
            int physical = countPhysicalEmeralds(player);
            if (physical < cost) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0f, 1.0f);
                player.sendSystemMessage(Component.literal("§8[§c✦ Teletransporte§8] §cNo dispones de fondos suficientes (250 esmeraldas requeridas en banco o inventario)."));
                return false;
            }
            deductPhysicalEmeralds(player, cost);
        }

        // 3. Localizar nivel de destino
        MinecraftServer server = player.level().getServer();
        if (server == null) return false;

        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, Identifier.parse(grave.dimension()));
        ServerLevel targetLevel = server.getLevel(dimKey);
        if (targetLevel == null) targetLevel = player.level();

        // 4. Calcular posición segura en radio de 30 a 50 bloques
        BlockPos safePos = findSafePosition(targetLevel, grave.x(), grave.y(), grave.z());

        player.teleportTo(targetLevel, safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot(), true);
        targetLevel.playSound(null, safePos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);
        player.sendSystemMessage(Component.literal("§8[§a✦ Teletransporte§8] §7Has sido teletransportado cerca de tu tumba por §a250 esmeraldas§7."));
        return true;
    }

    public static BlockPos findSafePosition(ServerLevel level, int centerX, int centerY, int centerZ) {
        Random rand = new Random();

        // Intenta 30 veces encontrar un punto seguro en un radio de 30 a 50 bloques
        for (int i = 0; i < 30; i++) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = 30.0 + (rand.nextDouble() * 20.0); // 30 ~ 50 bloques
            int targetX = centerX + (int) (Math.cos(angle) * distance);
            int targetZ = centerZ + (int) (Math.sin(angle) * distance);

            // Escanea verticalmente en la columna seleccionada
            int minY = Math.max(level.getMinY() + 1, centerY - 25);
            int maxY = Math.min(level.getMaxY() - 2, centerY + 25);

            for (int y = maxY; y >= minY; y--) {
                BlockPos feetPos = new BlockPos(targetX, y, targetZ);
                BlockPos groundPos = feetPos.below();
                BlockPos headPos = feetPos.above();

                BlockState ground = level.getBlockState(groundPos);
                BlockState feet = level.getBlockState(feetPos);
                BlockState head = level.getBlockState(headPos);

                // Exige bloque sólido abajo, sin lava ni fuego
                if (ground.getCollisionShape(level, groundPos).isEmpty() || ground.is(Blocks.LAVA) || ground.is(Blocks.MAGMA_BLOCK) || ground.is(Blocks.FIRE)) {
                    continue;
                }

                // Exige 2 bloques libres sin colisión sólida, lava ni fuego
                if (!feet.getCollisionShape(level, feetPos).isEmpty() || feet.is(Blocks.LAVA) || feet.is(Blocks.FIRE)) continue;
                if (!head.getCollisionShape(level, headPos).isEmpty() || head.is(Blocks.LAVA) || head.is(Blocks.FIRE)) continue;
                if (!level.getFluidState(feetPos).isEmpty()) continue;

                return feetPos;
            }
        }

        // Posición de respaldo si no se encontró punto ideal en los intentos aleatorios
        return new BlockPos(centerX, Math.max(level.getMinY() + 2, centerY), centerZ);
    }

    private static int countPhysicalEmeralds(ServerPlayer player) {
        Inventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                total += stack.getCount();
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                total += stack.getCount() * 9;
            }
        }
        return total;
    }

    private static void deductPhysicalEmeralds(ServerPlayer player, int amount) {
        Inventory inv = player.getInventory();
        int remaining = amount;

        for (int i = 0; i < 36 && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(Items.EMERALD)) {
                int count = stack.getCount();
                int take = Math.min(count, remaining);
                stack.shrink(take);
                remaining -= take;
            } else if (stack.is(Items.EMERALD_BLOCK)) {
                int count = stack.getCount();
                int blockValue = count * 9;
                if (blockValue <= remaining) {
                    stack.shrink(count);
                    remaining -= blockValue;
                } else {
                    int blocksToTake = remaining / 9;
                    int leftover = remaining % 9;
                    stack.shrink(blocksToTake);
                    remaining -= (blocksToTake * 9);

                    if (leftover > 0 && stack.getCount() > 0) {
                        stack.shrink(1);
                        int returnEmeralds = 9 - leftover;
                        ItemStack change = new ItemStack(Items.EMERALD, returnEmeralds);
                        if (!inv.add(change)) {
                            player.drop(change, false, Prediction.SERVER_ONLY);
                        }
                        remaining = 0;
                    }
                }
            }
        }
    }
}
