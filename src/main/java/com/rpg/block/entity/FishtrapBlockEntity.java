package com.rpg.block.entity;

import com.rpg.block.FishtrapBlock;
import com.rpg.registry.ModBlockEntities;
import com.rpg.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class FishtrapBlockEntity extends BlockEntity implements WorldlyContainer {
    public static final int BAIT_SLOT = 0;
    public static final int CATCH_SLOTS_START = 1;
    public static final int CATCH_SLOTS_COUNT = 4;
    public static final int TOTAL_SLOTS = 5;

    private static final int[] SLOTS_TOP_SIDES = new int[]{BAIT_SLOT};
    private static final int[] SLOTS_BOTTOM = new int[]{1, 2, 3, 4};

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);

    private int catchProgress = 0;
    private int totalCatchTime = 500;
    private boolean openWater = true;

    public FishtrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FISHTRAP_BLOCK_ENTITY, pos, state);
    }

    public static boolean isBait(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(Items.KELP)
            || stack.is(Items.DRIED_KELP)
            || stack.is(Items.ROTTEN_FLESH)
            || stack.is(Items.BREAD)
            || stack.is(Items.WHEAT_SEEDS)
            || stack.is(Items.SPIDER_EYE)
            || stack.is(Items.GLOW_INK_SAC)
            || stack.is(Items.PORKCHOP)
            || stack.is(Items.BEEF)
            || stack.is(Items.CHICKEN)
            || stack.is(ModItems.FLAX_SEEDS)
            || stack.is(ModItems.ECHINUS)
            || stack.is(ModItems.SEA_URCHIN_SPINES)
            || stack.is(ModItems.CRAB_MEAT);
    }

    public static int getBaitTier(ItemStack stack) {
        if (stack.is(ModItems.CRAB_MEAT) || stack.is(ModItems.SEA_URCHIN_SPINES) || stack.is(Items.GLOW_INK_SAC)) {
            return 3; // Gourmet / Marina especial
        }
        if (stack.is(Items.ROTTEN_FLESH) || stack.is(Items.SPIDER_EYE) || stack.is(ModItems.ECHINUS) || stack.is(Items.PORKCHOP) || stack.is(Items.BEEF) || stack.is(Items.CHICKEN)) {
            return 2; // Carnívoro / Carroñero
        }
        return 1; // Básico vegetal
    }

    public static int getBaitDuration(ItemStack stack) {
        int tier = getBaitTier(stack);
        return switch (tier) {
            case 3 -> 400; // 20 s
            case 2 -> 500; // 25 s
            default -> 600; // 30 s
        };
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        // Validación de sumergido en agua
        boolean isWaterlogged = state.hasProperty(FishtrapBlock.WATERLOGGED) && state.getValue(FishtrapBlock.WATERLOGGED);
        if (!isWaterlogged) {
            return;
        }

        // Chequeo de agua abierta cada 40 ticks (~2 segundos)
        if (level.getGameTime() % 40 == 0) {
            this.openWater = checkOpenWater(level, pos);
        }

        ItemStack bait = this.items.get(BAIT_SLOT);
        boolean hasBait = !bait.isEmpty() && isBait(bait);
        boolean hasCatches = hasCatches();

        // Actualizar visual del bloque según estado si cambió
        int targetStage = hasCatches ? 2 : (hasBait ? 1 : 0);
        if (state.getValue(FishtrapBlock.STAGE) != targetStage) {
            level.setBlock(pos, state.setValue(FishtrapBlock.STAGE, targetStage), Block.UPDATE_ALL);
        }

        if (!hasBait) {
            this.catchProgress = 0;
            return;
        }

        // Si todos los slots de captura están llenos al máximo, la trampa se pausa
        if (!hasCatchSpace()) {
            return;
        }

        // Velocidad de progreso: con lluvia +25%, con agua restringida (pozo 1x1) progreso dividido
        int progressIncrement = 1;
        if (level.isRainingAt(pos)) {
            if (level.getRandom().nextFloat() < 0.25F) {
                progressIncrement++;
            }
        }
        if (!this.openWater) {
            // Penalización por no tener agua abierta
            if (level.getRandom().nextFloat() > 0.40F) {
                progressIncrement = 0;
            }
        }

        this.catchProgress += progressIncrement;

        // Feedback sutil pasivo: pequeñas burbujas que ascienden de la trampa
        if (level.getRandom().nextInt(35) == 0) {
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 2, 0.2, 0.1, 0.2, 0.02);
        }

        this.totalCatchTime = getBaitDuration(bait);
        if (this.catchProgress >= this.totalCatchTime) {
            this.catchProgress = 0;

            // Generar captura según tier del cebo y bioma
            int baitTier = getBaitTier(bait);
            ItemStack catchItem = generateCatch(level, pos, level.getRandom(), baitTier);

            // Consumir 1 unidad de cebo
            bait.shrink(1);
            if (bait.isEmpty()) {
                this.items.set(BAIT_SLOT, ItemStack.EMPTY);
            }

            // Almacenar captura
            insertCatch(catchItem);

            // Audio & partículas de éxito
            level.playSound(null, pos, SoundEvents.FISH_SWIM, SoundSource.BLOCKS, 0.9F, 1.1F);
            level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 0.7F);
            level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.3, 0.2, 0.3, 0.1);
            level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0.05);

            this.sync();
        }
    }

    private boolean checkOpenWater(Level level, BlockPos pos) {
        int waterBlocks = 0;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    mPos.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getFluidState(mPos).getType() == Fluids.WATER) {
                        waterBlocks++;
                    }
                }
            }
        }
        return waterBlocks >= 10;
    }

    public boolean hasCatchSpace() {
        for (int i = CATCH_SLOTS_START; i < TOTAL_SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasCatches() {
        for (int i = CATCH_SLOTS_START; i < TOTAL_SLOTS; i++) {
            if (!this.items.get(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getFirstCatch() {
        for (int i = CATCH_SLOTS_START; i < TOTAL_SLOTS; i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getBait() {
        return this.items.get(BAIT_SLOT);
    }

    public void insertCatch(ItemStack catchItem) {
        if (catchItem.isEmpty()) return;

        // Intentar apilar primero
        for (int i = CATCH_SLOTS_START; i < TOTAL_SLOTS; i++) {
            ItemStack existing = this.items.get(i);
            if (ItemStack.isSameItemSameComponents(existing, catchItem)) {
                int room = existing.getMaxStackSize() - existing.getCount();
                int toAdd = Math.min(room, catchItem.getCount());
                if (toAdd > 0) {
                    existing.grow(toAdd);
                    catchItem.shrink(toAdd);
                    if (catchItem.isEmpty()) {
                        return;
                    }
                }
            }
        }

        // Colocar en ranura vacía
        for (int i = CATCH_SLOTS_START; i < TOTAL_SLOTS; i++) {
            ItemStack existing = this.items.get(i);
            if (existing.isEmpty()) {
                this.items.set(i, catchItem.copy());
                catchItem.setCount(0);
                return;
            }
        }
    }

    private ItemStack generateCatch(ServerLevel level, BlockPos pos, RandomSource random, int baitTier) {
        Holder<Biome> biomeHolder = level.getBiome(pos);
        boolean isBeachOrWarm = biomeHolder.is(BiomeTags.IS_BEACH) || biomeHolder.getRegisteredName().contains("warm_ocean");
        boolean isDeepOcean = biomeHolder.is(BiomeTags.IS_DEEP_OCEAN);
        boolean isRiverOrSwamp = biomeHolder.is(BiomeTags.IS_RIVER) || biomeHolder.getRegisteredName().contains("swamp");

        float roll = random.nextFloat();

        if (baitTier == 3) {
            // Tier 3: Gourmet / Marino - Tesoros oceánicos, peces raros y reliquias
            if (roll < 0.16F) {
                return new ItemStack(ModItems.PEARL, 1);
            } else if (roll < 0.28F) {
                return new ItemStack(ModItems.DARK_PRISMARINE_SHARD, 1 + random.nextInt(2));
            } else if (roll < 0.40F) {
                return new ItemStack(Items.PRISMARINE_SHARD, 1 + random.nextInt(2));
            } else if (roll < 0.50F) {
                return new ItemStack(Items.PRISMARINE_CRYSTALS, 1 + random.nextInt(2));
            } else if (roll < 0.60F) {
                // Pez globo o pez tropical según clima/bioma
                return new ItemStack(isBeachOrWarm || random.nextBoolean() ? Items.PUFFERFISH : Items.TROPICAL_FISH, 1 + random.nextInt(2));
            } else if (roll < 0.68F) {
                return new ItemStack(Items.GLOW_INK_SAC, 1 + random.nextInt(2));
            } else if (roll < 0.76F) {
                return new ItemStack(Items.NAUTILUS_SHELL, 1);
            } else if (roll < 0.84F) {
                return new ItemStack(ModItems.CRAB_MEAT, 2);
            } else if (roll < 0.90F) {
                return new ItemStack(Items.SEA_PICKLE, 1 + random.nextInt(2));
            } else if (roll < 0.94F) {
                // Experiencia Sólida
                return new ItemStack(ModItems.SOLID_EXPERIENCE, 1 + random.nextInt(2));
            } else if (roll < 0.975F) {
                // Libro de Experiencia (Experience Tome)
                return new ItemStack(ModItems.EXPERIENCE_TOME, 1);
            } else if (roll < 0.995F) {
                // Jar with Experience (¡Raro! ~2.0%)
                return new ItemStack(ModItems.JAR_WITH_EXP, 1);
            } else {
                // Mítico del océano: Corazón del Mar (0.5%)
                return new ItemStack(Items.HEART_OF_THE_SEA, 1);
            }
        } else if (baitTier == 2) {
            // Tier 2: Carnívoro / Carroñero
            if (roll < 0.25F) {
                return new ItemStack(ModItems.CRAB_MEAT, 1 + random.nextInt(2));
            } else if (roll < 0.45F) {
                return new ItemStack(isRiverOrSwamp ? Items.SALMON : Items.COD, 1 + random.nextInt(2));
            } else if (roll < 0.55F) {
                return new ItemStack(Items.PUFFERFISH, 1);
            } else if (roll < 0.65F) {
                return new ItemStack(Items.TROPICAL_FISH, 1);
            } else if (roll < 0.74F) {
                return new ItemStack(ModItems.ECHINUS, 1);
            } else if (roll < 0.82F) {
                return new ItemStack(Items.BONE, 1 + random.nextInt(2));
            } else if (roll < 0.89F) {
                return new ItemStack(Items.INK_SAC, 1 + random.nextInt(2));
            } else if (roll < 0.95F) {
                return new ItemStack(ModItems.PEARL, 1);
            } else if (roll < 0.98F) {
                return new ItemStack(Items.NAUTILUS_SHELL, 1);
            } else if (roll < 0.995F) {
                return new ItemStack(ModItems.SOLID_EXPERIENCE, 1);
            } else {
                // Jar with Experience muy raro en Tier 2 (0.5%)
                return new ItemStack(ModItems.JAR_WITH_EXP, 1);
            }
        } else {
            // Tier 1: Vegetal / Básico
            if (roll < 0.35F) {
                return new ItemStack(Items.COD, 1 + random.nextInt(2));
            } else if (roll < 0.60F) {
                return new ItemStack(Items.SALMON, 1 + random.nextInt(2));
            } else if (roll < 0.72F) {
                return new ItemStack(Items.TROPICAL_FISH, 1);
            } else if (roll < 0.80F) {
                return new ItemStack(Items.PUFFERFISH, 1);
            } else if (roll < 0.89F) {
                return new ItemStack(Items.KELP, 2 + random.nextInt(3));
            } else if (roll < 0.94F) {
                return new ItemStack(Items.SEAGRASS, 1 + random.nextInt(2));
            } else if (roll < 0.98F) {
                return new ItemStack(ModItems.CRAB_MEAT, 1);
            } else {
                return new ItemStack(isRiverOrSwamp ? Items.LILY_PAD : Items.SEA_PICKLE, 1);
            }
        }
    }

    public void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    // --- WorldlyContainer (Tolvas / Hoppers) ---

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return SLOTS_BOTTOM;
        }
        return SLOTS_TOP_SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return slot == BAIT_SLOT && isBait(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= CATCH_SLOTS_START && side == Direction.DOWN;
    }

    // --- Container ---

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : this.items) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot >= 0 && slot < TOTAL_SLOTS) {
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
        if (slot >= 0 && slot < TOTAL_SLOTS) {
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

    // --- Persistencia en 26.x ---

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.catchProgress = input.getIntOr("CatchProgress", 0);
        this.totalCatchTime = input.getIntOr("TotalCatchTime", 500);
        this.openWater = input.getBooleanOr("OpenWater", true);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("CatchProgress", this.catchProgress);
        output.putInt("TotalCatchTime", this.totalCatchTime);
        output.putBoolean("OpenWater", this.openWater);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
