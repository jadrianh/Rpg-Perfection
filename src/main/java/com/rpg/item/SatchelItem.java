package com.rpg.item;

import com.rpg.api.artifact.ArtifactItem;
import com.rpg.inventory.artifact.ArtifactInventory;
import com.rpg.inventory.artifact.IArtifactHolder;
import com.rpg.inventory.satchel.IHaveSatchelData;
import com.rpg.inventory.satchel.SatchelData;
import com.rpg.registry.ModSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SatchelItem extends Item implements ArtifactItem {

    public static final int DEFAULT_COLOR = 0xAF552E;

    public static int getColor(ItemStack stack) {
        if (stack != null && stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR)) {
            return stack.get(net.minecraft.core.component.DataComponents.DYED_COLOR).rgb();
        }
        return DEFAULT_COLOR;
    }

    public SatchelItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public boolean canEquip(ItemStack stack, Player player, int targetSlotIndex) {
        return targetSlotIndex == ArtifactInventory.BACK_SLOT;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack heldStack = player.getItemInHand(hand);
        if (player instanceof IArtifactHolder holder) {
            ArtifactInventory artifactInventory = holder.rpg$getArtifactInventory();
            if (artifactInventory != null) {
                if (!level.isClientSide()) {
                    ItemStack currentlyEquipped = artifactInventory.getItem(ArtifactInventory.BACK_SLOT);
                    artifactInventory.setItem(ArtifactInventory.BACK_SLOT, heldStack.copy());
                    player.setItemInHand(hand, currentlyEquipped.copy());
                    playEquipSound(player);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    public static void playEquipSound(Player player) {
        if (player != null && player.level() != null) {
            float pitch = 0.9F + (player.getRandom().nextFloat() / 5.0F);
            player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSoundEvents.SATCHEL_EQUIP,
                SoundSource.PLAYERS,
                0.8F,
                pitch
            );
        }
    }

    @Override
    public void onEquip(ItemStack stack, Player player, int slotIndex) {
        if (player instanceof IHaveSatchelData holder) {
            SatchelData data = holder.rpg$getSatchelData();
            if (data != null) {
                data.getSatchelInventory().syncFromSatchelStack(stack);
            }
        }
    }

    @Override
    public void onUnequip(ItemStack stack, Player player, int slotIndex) {
        if (player instanceof IHaveSatchelData holder) {
            SatchelData data = holder.rpg$getSatchelData();
            if (data != null) {
                data.getSatchelInventory().saveToSatchelStack(stack);
                data.setActive(false, false);
            }
        }
    }

    @Override
    public void artifactTick(ItemStack stack, Player player, int slotIndex) {
        if (!player.level().isClientSide() && player instanceof IHaveSatchelData holder) {
            SatchelData data = holder.rpg$getSatchelData();
            if (data != null) {
                data.getSatchelInventory().saveToSatchelStack(stack);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.rpg-perfection.satchel.desc").withStyle(ChatFormatting.GRAY));
    }
}
