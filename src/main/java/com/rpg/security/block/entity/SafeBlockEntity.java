package com.rpg.security.block.entity;

import com.rpg.registry.ModBlockEntities;
import com.rpg.registry.ModDataComponents;
import com.rpg.registry.ModItems;
import com.rpg.security.block.SafeBlock;
import com.rpg.security.item.KeyItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class SafeBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
    public static final int CONTAINER_SIZE = 27;
    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);

    private @Nullable String keyCode = null;
    private @Nullable UUID ownerUuid = null;

    private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.7F, level.getRandom().nextFloat() * 0.1F + 0.9F);
            level.setBlock(pos, state.setValue(SafeBlock.OPEN, true), Block.UPDATE_ALL);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7F, level.getRandom().nextFloat() * 0.1F + 0.9F);
            level.setBlock(pos, state.setValue(SafeBlock.OPEN, false), Block.UPDATE_ALL);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int count, int openCount) {
        }

        @Override
        public boolean isOwnContainer(Player player) {
            if (player.containerMenu instanceof ChestMenu menu) {
                return menu.getContainer() == SafeBlockEntity.this;
            }
            return false;
        }
    };

    public SafeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAFE_BLOCK_ENTITY, pos, state);
    }

    public boolean isLocked() {
        return this.keyCode != null && !this.keyCode.isBlank();
    }

    public @Nullable String getKeyCode() {
        return this.keyCode;
    }

    public void setKeyCode(@Nullable String code) {
        this.keyCode = code;
        this.setChanged();
    }

    public @Nullable UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
        this.setChanged();
    }

    public boolean hasMatchingKey(Player player) {
        if (player.isCreative()) {
            return true;
        }
        if (!this.isLocked()) {
            return true;
        }
        String required = this.keyCode;
        if (required == null || required.isBlank()) {
            return true;
        }
        boolean hasInMainInv = player.getInventory().contains(stack -> stack.is(ModItems.KEY) && required.equals(KeyItem.getPassword(stack)));
        if (hasInMainInv) {
            return true;
        }
        ItemStack offhand = player.getOffhandItem();
        return offhand.is(ModItems.KEY) && required.equals(KeyItem.getPassword(offhand));
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.remove || this.getLevel() == null || this.getLevel().getBlockEntity(this.getBlockPos()) != this) {
            return false;
        }
        if (player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) > 64.0) {
            return false;
        }
        // Critical Anti-Exploit: If the safe is locked, verify the player still has the key in inventory.
        if (this.isLocked() && !this.hasMatchingKey(player)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        // Prevent accidentally storing the only key inside the locked safe
        if (this.isLocked() && stack.is(ModItems.KEY)) {
            String pass = KeyItem.getPassword(stack);
            if (this.keyCode != null && this.keyCode.equals(pass)) {
                return false;
            }
        }
        return super.canPlaceItem(slot, stack);
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rpg-perfection.safe");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return ChestMenu.threeRows(containerId, playerInventory, this);
    }

    @Override
    public void startOpen(ContainerUser user) {
        if (!this.remove && !user.getLivingEntity().isSpectator()) {
            this.openersCounter.incrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState(), user.getContainerInteractionRange());
        }
    }

    @Override
    public void stopOpen(ContainerUser user) {
        if (!this.remove && !user.getLivingEntity().isSpectator()) {
            this.openersCounter.decrementOpeners(user.getLivingEntity(), this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    public void recheckOpen() {
        if (!this.remove) {
            this.openersCounter.recheckOpeners(this.getLevel(), this.getBlockPos(), this.getBlockState());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.items);
        }
        this.keyCode = input.getString("key_code").orElse(null);
        String uuidStr = input.getString("owner_uuid").orElse(null);
        if (uuidStr != null && !uuidStr.isBlank()) {
            try {
                this.ownerUuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.items);
        }
        if (this.keyCode != null && !this.keyCode.isBlank()) {
            output.putString("key_code", this.keyCode);
        }
        if (this.ownerUuid != null) {
            output.putString("owner_uuid", this.ownerUuid.toString());
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        String savedCode = components.get(ModDataComponents.KEY_CODE);
        if (savedCode != null && !savedCode.isBlank()) {
            this.keyCode = savedCode;
        }
        ItemContainerContents container = components.get(DataComponents.CONTAINER);
        if (container != null) {
            container.copyInto(this.getItems());
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (this.isLocked()) {
            builder.set(ModDataComponents.KEY_CODE, this.keyCode);
        }
        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
    }

    // WorldlyContainer prevents hoppers from extracting when locked
    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (this.isLocked()) {
            return new int[0];
        }
        int[] slots = new int[CONTAINER_SIZE];
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return !this.isLocked();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return !this.isLocked();
    }
}
