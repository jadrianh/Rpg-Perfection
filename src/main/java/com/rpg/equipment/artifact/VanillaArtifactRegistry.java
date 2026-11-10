package com.rpg.equipment.artifact;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.api.artifact.IDynamicLightHolder;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

public final class VanillaArtifactRegistry {

    private static final Map<Item, ArtifactItem> ADAPTERS = new IdentityHashMap<>();

    static {
        register(Items.LANTERN, new VanillaLanternArtifact());
        register(Items.SPYGLASS, new VanillaSpyglassArtifact());
    }

    public static void register(Item item, ArtifactItem adapter) {
        ADAPTERS.put(item, adapter);
    }

    public static ArtifactItem get(Item item) {
        return ADAPTERS.get(item);
    }

    public static boolean isSupportedVanillaItem(Item item) {
        return ADAPTERS.containsKey(item);
    }

    /**
     * Evalúa si los ítems colocados en la forja corresponden a una transformación de ítem vanilla
     * usando un Soul Shard para convertirlo en artefacto.
     */
    public static ItemStack getTransformationResult(ItemStack input1, ItemStack input2) {
        if (input1.isEmpty() || input2.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack base = ItemStack.EMPTY;
        ItemStack shard = ItemStack.EMPTY;

        if (isSupportedVanillaItem(input1.getItem()) && input2.is(ModItems.SOUL_SHARD)) {
            base = input1;
            shard = input2;
        } else if (isSupportedVanillaItem(input2.getItem()) && input1.is(ModItems.SOUL_SHARD)) {
            base = input2;
            shard = input1;
        }

        if (!base.isEmpty() && !shard.isEmpty()) {
            // Si ya es un artefacto, no requiere reconversión
            if (base.getOrDefault(ModDataComponents.IS_ARTIFACT, false)) {
                return ItemStack.EMPTY;
            }

            ItemStack result = base.copyWithCount(1);
            result.set(ModDataComponents.IS_ARTIFACT, true);
            result.set(ModDataComponents.RARITY, ArtifactRarity.COMMON);
            return result;
        }

        return ItemStack.EMPTY;
    }

    /**
     * Adaptador para la Linterna Vanilla transformada en artefacto.
     */
    public static class VanillaLanternArtifact implements ArtifactItem {

        @Override
        public void onEquip(ItemStack stack, Player player, int slotIndex) {
            if (!player.level().isClientSide()) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LANTERN_PLACE, SoundSource.PLAYERS, 1.0f, 1.0f);
                if (player instanceof IDynamicLightHolder holder) {
                    holder.rpg$setDynamicLightLevel(15);
                }
            }
        }

        @Override
        public void onUnequip(ItemStack stack, Player player, int slotIndex) {
            if (!player.level().isClientSide() && player instanceof IDynamicLightHolder holder) {
                int remainingLight = 0;
                if (player instanceof IArtifactHolder artifactHolder) {
                    ArtifactInventory inv = artifactHolder.rpg$getArtifactInventory();
                    if (inv != null) {
                        for (int i = 0; i < inv.getContainerSize(); i++) {
                            if (i == slotIndex) continue;
                            ItemStack other = inv.getItem(i);
                            if (!other.isEmpty() && other.getOrDefault(ModDataComponents.IS_ARTIFACT, false) && other.is(Items.LANTERN)) {
                                remainingLight = 15;
                                break;
                            }
                        }
                    }
                }
                holder.rpg$setDynamicLightLevel(remainingLight);
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LANTERN_BREAK, SoundSource.PLAYERS, 0.8f, 1.2f);
            }
        }

        @Override
        public void artifactTick(ItemStack stack, Player player, int slotIndex) {
            if (!player.level().isClientSide() && player instanceof IDynamicLightHolder holder) {
                if (holder.rpg$getDynamicLightLevel() < 15) {
                    holder.rpg$setDynamicLightLevel(15);
                }
            }
        }

        @Override
        public boolean canEquip(ItemStack stack, Player player, int targetSlotIndex) {
            if (targetSlotIndex == ArtifactInventory.BACK_SLOT) {
                return false;
            }
            if (!stack.getOrDefault(ModDataComponents.IS_ARTIFACT, false)) {
                return false;
            }
            if (player instanceof IArtifactHolder holder) {
                ArtifactInventory inv = holder.rpg$getArtifactInventory();
                if (inv != null) {
                    for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
                        if (i == targetSlotIndex) continue;
                        ItemStack inSlot = inv.getItem(i);
                        if (!inSlot.isEmpty() && inSlot.is(Items.LANTERN)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        @Override
        public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
            return Optional.of(new ArtifactTooltipData(
                ArtifactRarity.COMMON,
                "Iluminación Dinámica",
                0,
                0,
                0,
                0
            ));
        }
    }

    /**
     * Adaptador para el Catalejo Vanilla transformado en artefacto.
     */
    public static class VanillaSpyglassArtifact implements ArtifactItem {

        @Override
        public boolean hasActiveAbility(ItemStack stack) {
            return true;
        }

        @Override
        public int getBaseCooldownTicks(ItemStack stack) {
            return 0;
        }

        @Override
        public void onKeyTriggered(ItemStack stack, ServerPlayer player, int slotIndex) {
            if (player != null) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }

        @Override
        public void onKeyReleased(ItemStack stack, ServerPlayer player, int slotIndex) {
            if (player != null) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SPYGLASS_STOP_USING, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }

        @Override
        public boolean canEquip(ItemStack stack, Player player, int targetSlotIndex) {
            if (targetSlotIndex == ArtifactInventory.BACK_SLOT) {
                return false;
            }
            if (!stack.getOrDefault(ModDataComponents.IS_ARTIFACT, false)) {
                return false;
            }
            if (player instanceof IArtifactHolder holder) {
                ArtifactInventory inv = holder.rpg$getArtifactInventory();
                if (inv != null) {
                    for (int i = 0; i < ArtifactInventory.ARTIFACT_SLOTS; i++) {
                        if (i == targetSlotIndex) continue;
                        ItemStack inSlot = inv.getItem(i);
                        if (!inSlot.isEmpty() && inSlot.is(Items.SPYGLASS)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        @Override
        public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
            return Optional.of(new ArtifactTooltipData(
                ArtifactRarity.COMMON,
                "Zoom Telescópico",
                0,
                0,
                0,
                0
            ));
        }
    }
}
