package com.rpg.blacksmith.menu;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.equipment.armorset.ArmorSetRegistry;
import com.rpg.item.BackpackItem;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import com.rpg.registry.ModMenuTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.LongSupplier;

public class BlacksmithMenu extends AbstractContainerMenu {

    public static LongSupplier clientBalanceSupplier = () -> 0L;

    public static final int TAB_FORGE = 0;
    public static final int TAB_SALVAGE = 1;

    public static final int SLOT_FORGE_INPUT_1 = 0;
    public static final int SLOT_FORGE_INPUT_2 = 1;
    public static final int SLOT_FORGE_RESULT = 2;

    public static final int SLOT_SALVAGE_INPUT = 3;
    public static final int SLOT_SALVAGE_OUTPUT_1 = 4;
    public static final int SLOT_SALVAGE_OUTPUT_2 = 5;

    public static final int INV_SLOT_START = 6;
    public static final int INV_SLOT_END = 33;
    public static final int HOTBAR_SLOT_START = 33;
    public static final int HOTBAR_SLOT_END = 42;

    public record SalvageReward(ItemStack itemReward, int emeraldCount) {}

    private final Container forgeInput;
    private final ResultContainer forgeResult;
    private final Container salvageInput;
    private final SimpleContainer salvageResult;
    private final ContainerData data;
    private final Player player;

    public BlacksmithMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, TAB_FORGE);
    }

    public BlacksmithMenu(int containerId, Inventory playerInventory, int initialTab) {
        this(containerId, playerInventory, new SimpleContainer(2), new ResultContainer(), new SimpleContainer(1), new SimpleContainer(2), new SimpleContainerData(1), initialTab);
    }

    public BlacksmithMenu(
        int containerId,
        Inventory playerInventory,
        Container forgeInput,
        ResultContainer forgeResult,
        Container salvageInput,
        SimpleContainer salvageResult,
        ContainerData data,
        int initialTab
    ) {
        super(ModMenuTypes.BLACKSMITH_MENU, containerId);
        this.player = playerInventory.player;
        this.forgeInput = forgeInput;
        this.forgeResult = forgeResult;
        this.salvageInput = salvageInput;
        this.salvageResult = salvageResult;
        this.data = data;

        this.data.set(0, initialTab == TAB_SALVAGE ? TAB_SALVAGE : TAB_FORGE);

        this.forgeInput.startOpen(playerInventory.player);
        this.salvageInput.startOpen(playerInventory.player);

        // 1. Slots de Forja (Base estructural para futura funcionalidad)
        // Input 1: (26, 45)
        this.addSlot(new Slot(this.forgeInput, 0, 26, 45) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_FORGE;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                BlacksmithMenu.this.slotsChanged(BlacksmithMenu.this.forgeInput);
            }
        });

        // Input 2: (80, 45)
        this.addSlot(new Slot(this.forgeInput, 1, 80, 45) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_FORGE;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                BlacksmithMenu.this.slotsChanged(BlacksmithMenu.this.forgeInput);
            }
        });

        // Result: (134, 45)
        this.addSlot(new Slot(this.forgeResult, 0, 134, 45) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_FORGE;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player p) {
                return BlacksmithMenu.this.canTakeForgeResult(p);
            }

            @Override
            public void onTake(Player p, ItemStack stack) {
                BlacksmithMenu.this.onTakeForgeResult(p, stack);
                super.onTake(p, stack);
            }
        });

        // 2. Slots de Desguace (Modo 1)
        // Input: (44, 45) - Ítem a desguazar
        this.addSlot(new Slot(this.salvageInput, 0, 44, 45) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_SALVAGE;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                BlacksmithMenu.this.slotsChanged(BlacksmithMenu.this.salvageInput);
            }
        });

        // Output 1 (Superior): (116, 27) - Ranura de PREVISUALIZACIÓN de Materiales
        this.addSlot(new Slot(this.salvageResult, 0, 116, 27) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_SALVAGE;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false; // Estrictamente de previsualización
            }
        });

        // Output 2 (Inferior): (116, 63) - Ranura de PREVISUALIZACIÓN de Esmeraldas para el Banco
        this.addSlot(new Slot(this.salvageResult, 1, 116, 63) {
            @Override
            public boolean isActive() {
                return BlacksmithMenu.this.getActiveTab() == TAB_SALVAGE;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false; // Estrictamente de previsualización
            }
        });

        // 3. Inventario del Jugador: 3 filas de 9 en (8, 104)
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 104 + row * 18));
            }
        }

        // 4. Hotbar: 9 ranuras en (8, 162)
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 162));
        }

        this.addDataSlots(this.data);
    }

    public int getActiveTab() {
        return this.data.get(0);
    }

    public void setActiveTab(int tab) {
        int target = (tab == TAB_SALVAGE) ? TAB_SALVAGE : TAB_FORGE;
        this.data.set(0, target);
        this.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.forgeInput) {
            this.updateForgeResult();
        } else if (container == this.salvageInput) {
            this.updateSalvagePreview();
        }
    }

    /**
     * Forja: Evalúa la combinación de runa + armadura base o mochila + slot_rune y previsualiza el resultado.
     */
    private void updateForgeResult() {
        ItemStack input1 = this.forgeInput.getItem(0);
        ItemStack input2 = this.forgeInput.getItem(1);

        // 1. Armaduras de Set (Caballero Barril, etc.)
        ItemStack result = ArmorSetRegistry.getTransformationResult(input1, input2);

        // 2. Mejora de Mochila con Runa de Casilla
        if (result.isEmpty()) {
            ItemStack backpack = ItemStack.EMPTY;
            ItemStack rune = ItemStack.EMPTY;
            if (input1.getItem() instanceof BackpackItem && input2.is(ModItems.SLOT_RUNE)) {
                backpack = input1;
                rune = input2;
            } else if (input2.getItem() instanceof BackpackItem && input1.is(ModItems.SLOT_RUNE)) {
                backpack = input2;
                rune = input1;
            }

            if (!backpack.isEmpty() && !rune.isEmpty()) {
                int currentSlots = BackpackItem.getUnlockedSlots(backpack);
                int nextSlots = BackpackItem.getNextSlotTier(currentSlots);
                if (nextSlots > currentSlots) {
                    result = backpack.copy();
                    result.setCount(1);
                    BackpackItem.setUnlockedSlots(result, nextSlots);
                }
            }
        }

        // 3. Transformación de Ítems Vanilla a Artefactos con Soul Shard
        if (result.isEmpty()) {
            result = com.rpg.equipment.artifact.VanillaArtifactRegistry.getTransformationResult(input1, input2);
        }

        // 3.5. Evolución de Rareza de Artefactos (Common -> Rare -> Special -> Unique)
        if (result.isEmpty()) {
            ItemStack artifact = ItemStack.EMPTY;
            ItemStack soul = ItemStack.EMPTY;
            if (input1.getItem() instanceof com.rpg.api.artifact.ArtifactItem artifactItem
                && artifactItem.canBeUpgradedInForge() && isSoulUpgradeItem(input2)) {
                artifact = input1;
                soul = input2;
            } else if (input2.getItem() instanceof com.rpg.api.artifact.ArtifactItem artifactItem
                && artifactItem.canBeUpgradedInForge() && isSoulUpgradeItem(input1)) {
                artifact = input2;
                soul = input1;
            }

            if (!artifact.isEmpty() && !soul.isEmpty()) {
                com.rpg.equipment.artifact.ArtifactRarity currentRarity = artifact.getOrDefault(ModDataComponents.RARITY, com.rpg.equipment.artifact.ArtifactRarity.COMMON);
                com.rpg.equipment.artifact.ArtifactRarity nextRarity = null;
                if (currentRarity == com.rpg.equipment.artifact.ArtifactRarity.COMMON && soul.is(ModItems.SOUL_SHARD)) {
                    nextRarity = com.rpg.equipment.artifact.ArtifactRarity.RARE;
                } else if (currentRarity == com.rpg.equipment.artifact.ArtifactRarity.RARE && soul.is(ModItems.SOUL_FRAGMENT)) {
                    nextRarity = com.rpg.equipment.artifact.ArtifactRarity.SPECIAL;
                } else if (currentRarity == com.rpg.equipment.artifact.ArtifactRarity.SPECIAL && soul.is(ModItems.SOUL_CRYSTAL)) {
                    nextRarity = com.rpg.equipment.artifact.ArtifactRarity.UNIQUE;
                }

                if (nextRarity != null) {
                    result = artifact.copy();
                    result.setCount(1);
                    result.set(ModDataComponents.RARITY, nextRarity);
                }
            }
        }

        // 3.6. Mejora a tier Rubi: 3 rubies + arma + 1500 esmeraldas
        if (result.isEmpty()) {
            ItemStack weapon = ItemStack.EMPTY;
            ItemStack ruby = ItemStack.EMPTY;
            if (isRubyCapableWeapon(input1) && input2.is(ModItems.RUBY) && input2.getCount() >= 3) {
                weapon = input1;
                ruby = input2;
            } else if (isRubyCapableWeapon(input2) && input1.is(ModItems.RUBY) && input1.getCount() >= 3) {
                weapon = input2;
                ruby = input1;
            }

            if (!weapon.isEmpty()) {
                net.minecraft.world.item.Item rubyItem = getRubyWeapon(weapon.getItem());
                if (rubyItem != null) {
                    result = new ItemStack(rubyItem);
                }
            }
        }

        // 4. Imbuir arma con Runa de Hielo (ice_rune)
        if (result.isEmpty()) {
            ItemStack weapon = ItemStack.EMPTY;
            ItemStack rune = ItemStack.EMPTY;
            if (isWeapon(input1) && input2.is(ModItems.ICE_RUNE)) {
                weapon = input1;
                rune = input2;
            } else if (isWeapon(input2) && input1.is(ModItems.ICE_RUNE)) {
                weapon = input2;
                rune = input1;
            }

            if (!weapon.isEmpty() && !rune.isEmpty()) {
                if (!weapon.getOrDefault(ModDataComponents.ICE_IMBUED, false)) {
                    result = weapon.copy();
                    result.setCount(1);
                    result.set(ModDataComponents.ICE_IMBUED, true);
                }
            }
        }

        this.forgeResult.setItem(0, result);
        this.broadcastChanges();
    }

    public static boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.is(net.minecraft.tags.ItemTags.SWORDS)
            || stack.is(net.minecraft.tags.ItemTags.AXES)
            || stack.is(net.minecraft.tags.ItemTags.SPEARS)
            || stack.is(net.minecraft.tags.ItemTags.BOW_ENCHANTABLE)
            || stack.is(net.minecraft.tags.ItemTags.CROSSBOW_ENCHANTABLE)
            || stack.is(net.minecraft.tags.ItemTags.TRIDENT_ENCHANTABLE)
            || stack.is(net.minecraft.tags.ItemTags.MACE_ENCHANTABLE)
            || stack.getItem() instanceof net.minecraft.world.item.BowItem
            || stack.getItem() instanceof net.minecraft.world.item.CrossbowItem
            || stack.getItem() instanceof net.minecraft.world.item.TridentItem
            || stack.getItem() instanceof net.minecraft.world.item.MaceItem
            || stack.getItem() instanceof com.rpg.item.weapon.PitchforkItem
            || stack.getItem() instanceof com.rpg.item.weapon.ClaymoreItem
            || stack.getItem() instanceof com.rpg.item.weapon.GreatHammerItem
            || stack.getItem() instanceof com.rpg.item.weapon.VorasBowItem;
    }

    public static boolean isSoulUpgradeItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.is(ModItems.SOUL_SHARD) || stack.is(ModItems.SOUL_FRAGMENT) || stack.is(ModItems.SOUL_CRYSTAL);
    }

    public static boolean isRubyCapableWeapon(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        net.minecraft.world.item.Item item = stack.getItem();
        return item == ModItems.IRON_CLAYMORE || item == ModItems.GOLDEN_CLAYMORE
            || item == ModItems.DIAMOND_CLAYMORE || item == ModItems.NETHERITE_CLAYMORE
            || item == ModItems.IRON_GREAT_HAMMER || item == ModItems.GOLDEN_GREAT_HAMMER
            || item == ModItems.DIAMOND_GREAT_HAMMER || item == ModItems.NETHERITE_GREAT_HAMMER
            || item == ModItems.IRON_MACE || item == ModItems.GOLDEN_MACE
            || item == ModItems.DIAMOND_MACE || item == ModItems.NETHERITE_MACE
            || item == net.minecraft.world.item.Items.NETHERITE_PICKAXE;
    }

    public static net.minecraft.world.item.Item getRubyWeapon(net.minecraft.world.item.Item base) {
        if (base == ModItems.IRON_CLAYMORE || base == ModItems.GOLDEN_CLAYMORE
            || base == ModItems.DIAMOND_CLAYMORE || base == ModItems.NETHERITE_CLAYMORE) {
            return ModItems.RUBY_CLAYMORE;
        }
        if (base == ModItems.IRON_GREAT_HAMMER || base == ModItems.GOLDEN_GREAT_HAMMER
            || base == ModItems.DIAMOND_GREAT_HAMMER || base == ModItems.NETHERITE_GREAT_HAMMER) {
            return ModItems.RUBY_GREAT_HAMMER;
        }
        if (base == ModItems.IRON_MACE || base == ModItems.GOLDEN_MACE
            || base == ModItems.DIAMOND_MACE || base == ModItems.NETHERITE_MACE) {
            return ModItems.RUBY_MACE;
        }
        if (base == net.minecraft.world.item.Items.NETHERITE_PICKAXE) {
            return ModItems.RUBY_PICKAXE;
        }
        return null;
    }

    public boolean isRubyUpgrade() {
        ItemStack input1 = this.forgeInput.getItem(0);
        ItemStack input2 = this.forgeInput.getItem(1);
        ItemStack weapon = ItemStack.EMPTY;
        ItemStack ruby = ItemStack.EMPTY;
        if (isRubyCapableWeapon(input1) && input2.is(ModItems.RUBY) && input2.getCount() >= 3) {
            weapon = input1; ruby = input2;
        } else if (isRubyCapableWeapon(input2) && input1.is(ModItems.RUBY) && input1.getCount() >= 3) {
            weapon = input2; ruby = input1;
        }
        return !weapon.isEmpty() && getRubyWeapon(weapon.getItem()) != null;
    }

    public boolean isBackpackUpgrade() {
        return getActiveBackpackUpgradeCost() > 0;
    }

    public int getActiveBackpackUpgradeCost() {
        ItemStack input1 = this.forgeInput.getItem(0);
        ItemStack input2 = this.forgeInput.getItem(1);
        ItemStack backpack = ItemStack.EMPTY;
        ItemStack rune = ItemStack.EMPTY;
        if (input1.getItem() instanceof BackpackItem && input2.is(ModItems.SLOT_RUNE)) {
            backpack = input1;
            rune = input2;
        } else if (input2.getItem() instanceof BackpackItem && input1.is(ModItems.SLOT_RUNE)) {
            backpack = input2;
            rune = input1;
        }

        if (!backpack.isEmpty() && !rune.isEmpty()) {
            int currentSlots = BackpackItem.getUnlockedSlots(backpack);
            return BackpackItem.getUpgradeCost(currentSlots);
        }
        return -1;
    }

    public boolean canTakeForgeResult(Player p) {
        if (this.isBackpackUpgrade()) {
            int cost = this.getActiveBackpackUpgradeCost();
            if (cost <= 0) return false;
            long balance = (p.level().isClientSide()) ? clientBalanceSupplier.getAsLong() : EmeraldBankManager.getBalance(p.getUUID());
            return balance >= cost;
        }
        if (this.isRubyUpgrade()) {
            long balance = (p.level().isClientSide()) ? clientBalanceSupplier.getAsLong() : EmeraldBankManager.getBalance(p.getUUID());
            return balance >= 1500L;
        }
        return true;
    }

    private void onTakeForgeResult(Player p, ItemStack stack) {
        if (this.isBackpackUpgrade()) {
            int cost = this.getActiveBackpackUpgradeCost();
            if (cost > 0) {
                if (!p.level().isClientSide() && p instanceof ServerPlayer serverPlayer) {
                    boolean deducted = EmeraldBankManager.removeBalance(serverPlayer.getUUID(), cost);
                    if (deducted) {
                        EmeraldBankManager.syncBalance(serverPlayer);
                        int newSlots = BackpackItem.getUnlockedSlots(stack);
                        serverPlayer.sendSystemMessage(Component.translatable("blacksmith.rpg-perfection.backpack_upgraded", newSlots, cost).withStyle(ChatFormatting.GREEN));
                        serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.75F, 1.2F);
                    }
                }
            }
        }

        if (this.isRubyUpgrade()) {
            ItemStack in0 = this.forgeInput.getItem(0);
            ItemStack in1 = this.forgeInput.getItem(1);
            if (in0.is(ModItems.RUBY) && in0.getCount() >= 3 && isRubyCapableWeapon(in1)) {
                this.forgeInput.removeItem(0, 3);
                this.forgeInput.removeItem(1, 1);
            } else {
                this.forgeInput.removeItem(0, 1);
                this.forgeInput.removeItem(1, 3);
            }
            if (!p.level().isClientSide() && p instanceof ServerPlayer serverPlayer) {
                boolean deducted = EmeraldBankManager.removeBalance(serverPlayer.getUUID(), 1500L);
                if (deducted) {
                    EmeraldBankManager.syncBalance(serverPlayer);
                    serverPlayer.sendSystemMessage(Component.literal("Mejora a Rubi completada (-1500 esmeraldas).").withStyle(ChatFormatting.GREEN));
                }
            }
        } else {
            this.forgeInput.removeItem(0, 1);
            this.forgeInput.removeItem(1, 1);
        }

        if (p.level() != null && !p.level().isClientSide()) {
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.85F, 1.0F);
        }

        this.updateForgeResult();
    }

    /**
     * Calcula la previsualización del desguace del ítem colocado.
     */
    public void updateSalvagePreview() {
        ItemStack input = this.salvageInput.getItem(0);
        if (input.isEmpty()) {
            this.salvageResult.setItem(0, ItemStack.EMPTY);
            this.salvageResult.setItem(1, ItemStack.EMPTY);
            this.broadcastChanges();
            return;
        }

        SalvageReward reward = calculateSalvageReward(input);
        this.salvageResult.setItem(0, reward.itemReward().copy());
        this.salvageResult.setItem(1, reward.emeraldCount() > 0 ? new ItemStack(Items.EMERALD, reward.emeraldCount()) : ItemStack.EMPTY);
        this.broadcastChanges();
    }

    /**
     * Lógica de recompensa de desguace según categoría, nivel y material.
     */
    public static SalvageReward calculateSalvageReward(ItemStack input) {
        if (input.isEmpty()) {
            return new SalvageReward(ItemStack.EMPTY, 0);
        }

        // Caso 1: Artefactos
        if (ArtifactItem.of(input) != null) {
            int level = Math.max(1, input.getOrDefault(ModDataComponents.ARTIFACT_LEVEL, 1));
            return new SalvageReward(new ItemStack(Items.IRON_INGOT, 2 * level), 12 * level);
        }

        // Caso 2: Objetos con durabilidad (armas, herramientas, armaduras)
        if (input.isDamageableItem()) {
            String id = input.getItem().toString().toLowerCase();
            if (id.contains("netherite")) {
                return new SalvageReward(new ItemStack(Items.NETHERITE_SCRAP, 1), 30);
            } else if (id.contains("diamond")) {
                return new SalvageReward(new ItemStack(Items.DIAMOND, 1), 15);
            } else if (id.contains("gold")) {
                return new SalvageReward(new ItemStack(Items.GOLD_INGOT, 2), 8);
            } else if (id.contains("iron") || id.contains("chainmail")) {
                return new SalvageReward(new ItemStack(Items.IRON_INGOT, 2), 5);
            } else {
                return new SalvageReward(new ItemStack(Items.IRON_NUGGET, 4), 3);
            }
        }

        // Caso 3: Ítems genéricos reciclables
        return new SalvageReward(new ItemStack(Items.IRON_NUGGET, 2), 1);
    }

    /**
     * Concreta la acción de desguace al pulsar el botón central:
     * - Las esmeraldas se depositan directamente en la cuenta de banco del jugador.
     * - Los materiales físicos se añaden al inventario del jugador.
     * - Se consume 1 unidad del ítem de entrada.
     */
    public boolean executeSalvage(Player p) {
        if (this.getActiveTab() != TAB_SALVAGE) return false;

        ItemStack input = this.salvageInput.getItem(0);
        if (input.isEmpty()) return false;

        SalvageReward reward = calculateSalvageReward(input);

        // 1. Acreditar las esmeraldas directamente al banco del jugador en el servidor
        if (reward.emeraldCount() > 0) {
            EmeraldBankManager.addBalance(p.getUUID(), reward.emeraldCount());
            if (p instanceof ServerPlayer serverPlayer) {
                EmeraldBankManager.syncBalance(serverPlayer);
            }
        }

        // 2. Entregar los ítems físicos obtenidos directamente al inventario del jugador
        if (!reward.itemReward().isEmpty()) {
            ItemStack itemReward = reward.itemReward().copy();
            if (!p.getInventory().add(itemReward)) {
                p.drop(itemReward, false, Prediction.SERVER_ONLY);
            }
        }

        // 3. Consumir 1 unidad del ítem colocado
        this.salvageInput.removeItem(0, 1);

        // 4. Sonidos de feedback
        if (p.level() != null && !p.level().isClientSide()) {
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GRINDSTONE_USE, SoundSource.PLAYERS, 0.9f, 1.1f);
            if (reward.emeraldCount() > 0) {
                p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6f, 1.3f);
            }
        }

        // 5. Actualizar la previsualización para el stack restante
        this.updateSalvagePreview();
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Devolver ítems reales colocados en las entradas
        this.clearContainer(player, this.forgeInput);
        this.clearContainer(player, this.salvageInput);
        // Limpiar contenedores de resultado / previsualización sin dropear copias fantasma
        this.forgeResult.clearContent();
        this.salvageResult.clearContent();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            itemStack = slotStack.copy();

            int currentTab = this.getActiveTab();

            // Salidas de desguace: ESTRICTAMENTE de previsualización, prohibido extraer
            if (index == SLOT_SALVAGE_OUTPUT_1 || index == SLOT_SALVAGE_OUTPUT_2) {
                return ItemStack.EMPTY;
            }
            // Clic desde Resultados de Forja
            else if (index == SLOT_FORGE_RESULT) {
                if (!slot.mayPickup(player)) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, HOTBAR_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, itemStack);
            }
            // Clic desde Entradas de Forja o Desguace
            else if (index == SLOT_FORGE_INPUT_1 || index == SLOT_FORGE_INPUT_2 || index == SLOT_SALVAGE_INPUT) {
                if (!this.moveItemStackTo(slotStack, INV_SLOT_START, HOTBAR_SLOT_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
            // Clic desde el Inventario del Jugador o Hotbar
            else if (index >= INV_SLOT_START && index < HOTBAR_SLOT_END) {
                if (currentTab == TAB_FORGE) {
                    if (!this.moveItemStackTo(slotStack, SLOT_FORGE_INPUT_1, SLOT_FORGE_INPUT_2 + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (currentTab == TAB_SALVAGE) {
                    if (!this.moveItemStackTo(slotStack, SLOT_SALVAGE_INPUT, SLOT_SALVAGE_INPUT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }

        return itemStack;
    }
}
