package com.rpg.architecture.block.entity;

import com.rpg.architecture.block.BookPileBlock;
import com.rpg.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Random;

public class BookPileBlockEntity extends BlockEntity implements Container {
    public static final int MAX_BOOKS = 4;
    private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_BOOKS, ItemStack.EMPTY);

    private static final String[] DYE_COLORS = {
        "book_brown", "book_orange", "book_yellow", "book_red",
        "book_green", "book_lime", "book_cyan", "book_blue", "book_purple"
    };

    public static class BookVisualData {
        public final String textureName;
        public final boolean hasGlint;
        public final boolean hasRibbon;
        public final float angle;

        public BookVisualData(String textureName, boolean hasGlint, boolean hasRibbon, float angle) {
            this.textureName = textureName;
            this.hasGlint = hasGlint;
            this.hasRibbon = hasRibbon;
            this.angle = angle;
        }
    }

    public BookPileBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOOK_PILE_BLOCK_ENTITY, pos, state);
    }

    public void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public int countBooks() {
        int count = 0;
        for (ItemStack s : this.items) {
            if (!s.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public void consolidate() {
        int target = 0;
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                if (i != target) {
                    this.items.set(target, stack);
                    this.items.set(i, ItemStack.EMPTY);
                }
                target++;
            }
        }
        this.sync();
    }

    public float getEnchantPower() {
        float power = 0.0F;
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                if (stack.is(Items.ENCHANTED_BOOK)) {
                    power += 0.375F;
                } else {
                    power += 0.25F;
                }
            }
        }
        return power;
    }

    public BookVisualData getVisualData(int index) {
        if (index < 0 || index >= MAX_BOOKS) {
            return new BookVisualData("book_brown", false, true, 0.0F);
        }

        ItemStack stack = this.items.get(index);
        long seed = this.worldPosition.asLong() ^ ((long) (index + 1) * 31237L);
        Random rand = new Random(seed);
        float angle = (float) (rand.nextInt(32) * Math.PI / 16.0);

        if (stack.isEmpty()) {
            stack = new ItemStack(Items.BOOK);
        }

        if (stack.is(Items.ENCHANTED_BOOK)) {
            return new BookVisualData("book_enchanted", true, true, angle);
        } else if (stack.is(Items.WRITABLE_BOOK)) {
            return new BookVisualData("book_and_quill", false, false, angle);
        } else if (stack.is(Items.WRITTEN_BOOK)) {
            return new BookVisualData("book_written", false, false, angle);
        } else {
            int colorIdx = Math.abs(rand.nextInt()) % DYE_COLORS.length;
            return new BookVisualData(DYE_COLORS[colorIdx], false, true, angle);
        }
    }

    @Override
    public int getContainerSize() {
        return MAX_BOOKS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot >= 0 && slot < MAX_BOOKS) {
            return this.items.get(slot);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) {
            this.sync();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(this.items, slot);
        if (!result.isEmpty()) {
            this.sync();
        }
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < MAX_BOOKS) {
            this.items.set(slot, stack);
            this.sync();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.sync();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
