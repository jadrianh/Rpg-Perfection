package com.rpg.inventory.artifact;

import com.rpg.RpgPerfection;
import com.rpg.api.artifact.ArtifactItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ArtifactSlot extends Slot {

    public static final Identifier EMPTY_ARTIFACT_SLOT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "container/slot/artifacts_outline"
    );
    public static final Identifier EMPTY_BACKPACK_SLOT = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "container/slot/empty_backpack_slot"
    );

    private final Player player;
    private boolean visible = false;

    public ArtifactSlot(Container container, Player player, int index, int x, int y) {
        super(container, index, x, y);
        this.player = player;
    }

    @Override
    public Identifier getNoItemIcon() {
        if (this.getContainerSlot() == ArtifactInventory.BACK_SLOT) {
            return EMPTY_BACKPACK_SLOT;
        }
        return EMPTY_ARTIFACT_SLOT;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    @Override
    public boolean isActive() {
        if (this.player != null && this.player.level().isClientSide()) {
            return this.visible;
        }
        return true;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ArtifactItem artifact = ArtifactItem.of(stack);
        if (artifact != null) {
            return artifact.canEquip(stack, this.player, this.getContainerSlot());
        }
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }
}
