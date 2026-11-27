package com.rpg.cooking.block.entity;

import com.rpg.cooking.block.GrillBlock;
import com.rpg.cooking.menu.GrillMenu;
import com.rpg.cooking.recipe.GrillRecipe;
import com.rpg.cooking.recipe.GrillRecipeInput;
import com.rpg.registry.ModBlockEntities;
import com.rpg.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import java.util.Optional;

public class GrillBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int SLOT_INPUT_0 = 0;
    public static final int SLOT_INPUT_1 = 1;
    public static final int SLOT_INPUT_2 = 2;
    public static final int SLOT_FUEL = 3;
    public static final int SLOT_OUTPUT = 4;
    public static final int CONTAINER_SIZE = 5;

    private static final int[] SLOTS_FOR_UP = new int[]{SLOT_INPUT_0, SLOT_INPUT_1, SLOT_INPUT_2};
    private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_OUTPUT, SLOT_FUEL};
    private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_FUEL};

    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private int litTimeRemaining;
    private int litTotalTime;
    private int cookingTimer;
    private int cookingTotalTime = 200;

    private final RecipeManager.CachedCheck<GrillRecipeInput, GrillRecipe> quickCheck;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> GrillBlockEntity.this.litTimeRemaining;
                case 1 -> GrillBlockEntity.this.litTotalTime;
                case 2 -> GrillBlockEntity.this.cookingTimer;
                case 3 -> GrillBlockEntity.this.cookingTotalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> GrillBlockEntity.this.litTimeRemaining = value;
                case 1 -> GrillBlockEntity.this.litTotalTime = value;
                case 2 -> GrillBlockEntity.this.cookingTimer = value;
                case 3 -> GrillBlockEntity.this.cookingTotalTime = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public GrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRILL_BLOCK_ENTITY, pos, state);
        this.quickCheck = RecipeManager.createCheck(ModRecipeTypes.GRILL_TYPE);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.rpg-perfection.grill");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInventory) {
        return new GrillMenu(id, playerInventory, this, this.dataAccess);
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
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cookingTimer = input.getIntOr("cooking_time_spent", 0);
        this.cookingTotalTime = input.getIntOr("cooking_total_time", 200);
        this.litTimeRemaining = input.getIntOr("lit_time_remaining", 0);
        this.litTotalTime = input.getIntOr("lit_total_time", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("cooking_time_spent", this.cookingTimer);
        output.putInt("cooking_total_time", this.cookingTotalTime);
        output.putInt("lit_time_remaining", this.litTimeRemaining);
        output.putInt("lit_total_time", this.litTotalTime);
        ContainerHelper.saveAllItems(output, this.items);
    }

    protected int getBurnDuration(ServerLevel serverLevel, ItemStack fuel) {
        if (fuel.isEmpty()) {
            return 0;
        }
        int burn = ResolvableInt.getFromItem(
            fuel,
            DataComponents.COOKING_FUEL,
            CookingFuel::burnTime,
            this.getLootContext(serverLevel),
            0
        );
        // Quema carbón, lava o madera, pero rinde un 50% menos de tiempo que en un horno común
        return burn / 2;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity blockEntity) {
        // Client-side ticking handled by animateTick in GrillBlock
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GrillBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean wasLit = blockEntity.litTimeRemaining > 0;
        boolean changed = false;

        if (blockEntity.litTimeRemaining > 0) {
            blockEntity.litTimeRemaining--;
        }

        ItemStack item0 = blockEntity.items.get(SLOT_INPUT_0);
        ItemStack item1 = blockEntity.items.get(SLOT_INPUT_1);
        ItemStack item2 = blockEntity.items.get(SLOT_INPUT_2);
        ItemStack fuelStack = blockEntity.items.get(SLOT_FUEL);

        GrillRecipeInput recipeInput = new GrillRecipeInput(item0, item1, item2);
        Optional<RecipeHolder<GrillRecipe>> recipeOpt = blockEntity.quickCheck.getRecipeFor(recipeInput, serverLevel);

        boolean canCraft = false;
        GrillRecipe activeRecipe = null;
        if (recipeOpt.isPresent()) {
            activeRecipe = recipeOpt.get().value();
            blockEntity.cookingTotalTime = activeRecipe.cookingTime();
            canCraft = blockEntity.canOutputResult(activeRecipe);
        }

        if (canCraft) {
            if (blockEntity.litTimeRemaining <= 0) {
                int burn = blockEntity.getBurnDuration(serverLevel, fuelStack);
                if (burn > 0) {
                    blockEntity.litTimeRemaining = burn;
                    blockEntity.litTotalTime = burn;
                    ItemStackTemplate remainder = fuelStack.getItem().getCraftingRemainder();
                    fuelStack.shrink(1);
                    if (fuelStack.isEmpty()) {
                        blockEntity.items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
                    }
                    changed = true;
                }
            }

            if (blockEntity.litTimeRemaining > 0) {
                blockEntity.cookingTimer++;
                if (blockEntity.cookingTimer >= blockEntity.cookingTotalTime) {
                    blockEntity.cookingTimer = 0;
                    blockEntity.completeCooking(serverLevel, activeRecipe);
                    changed = true;
                }
            } else {
                if (blockEntity.cookingTimer > 0) {
                    blockEntity.cookingTimer = Math.max(0, blockEntity.cookingTimer - 2);
                }
            }
        } else {
            if (blockEntity.cookingTimer > 0) {
                blockEntity.cookingTimer = Math.max(0, blockEntity.cookingTimer - 2);
            }
        }

        boolean isLit = blockEntity.litTimeRemaining > 0;
        if (wasLit != isLit) {
            state = state.setValue(GrillBlock.LIT, isLit);
            serverLevel.setBlock(pos, state, 3);
            changed = true;
        }

        if (changed) {
            setChanged(serverLevel, pos, state);
        }
    }

    private boolean canOutputResult(GrillRecipe recipe) {
        ItemStack out = this.items.get(SLOT_OUTPUT);
        if (out.isEmpty()) {
            return true;
        }
        ItemStack stdResult = recipe.result().create();
        if (!ItemStack.isSameItemSameComponents(out, stdResult)) {
            if (recipe.hasSpecialResult()) {
                ItemStack specResult = recipe.specialResult().get().create();
                if (!ItemStack.isSameItemSameComponents(out, specResult)) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return out.getCount() + 4 <= out.getMaxStackSize();
    }

    private void completeCooking(ServerLevel serverLevel, GrillRecipe recipe) {
        // Factor multiplicador aleatorio entre x2, x3 y x4
        int multiplier = serverLevel.getRandom().nextInt(3) + 2;

        // Tirada dorada del 25%
        boolean isSpecial = recipe.hasSpecialResult() && (serverLevel.getRandom().nextFloat() < 0.25f);

        ItemStack result = isSpecial ? recipe.specialResult().get().create() : recipe.result().create();
        result.setCount(multiplier);

        ItemStack currentOut = this.items.get(SLOT_OUTPUT);
        if (currentOut.isEmpty()) {
            this.items.set(SLOT_OUTPUT, result);
        } else if (ItemStack.isSameItemSameComponents(currentOut, result)) {
            currentOut.grow(multiplier);
        }

        // Consume 1 de cada ranura de entrada
        this.items.get(SLOT_INPUT_0).shrink(1);
        this.items.get(SLOT_INPUT_1).shrink(1);
        this.items.get(SLOT_INPUT_2).shrink(1);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return SLOTS_FOR_UP;
        } else if (side == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        } else {
            return SLOTS_FOR_SIDES;
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (slot == SLOT_OUTPUT) {
            return false;
        }
        if (slot == SLOT_FUEL) {
            if (this.level instanceof ServerLevel sl) {
                return this.getBurnDuration(sl, stack) > 0 || stack.is(Items.BUCKET);
            }
            return stack.has(DataComponents.COOKING_FUEL) || stack.is(Items.BUCKET);
        }
        return true;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side == Direction.DOWN && slot == SLOT_FUEL) {
            return stack.is(Items.BUCKET);
        }
        return slot == SLOT_OUTPUT;
    }
}
