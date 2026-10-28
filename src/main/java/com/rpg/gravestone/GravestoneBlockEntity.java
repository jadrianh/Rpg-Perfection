package com.rpg.gravestone;

import com.rpg.RpgPerfection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class GravestoneBlockEntity extends BlockEntity {

    private final NonNullList<ItemStack> items = NonNullList.withSize(41, ItemStack.EMPTY);
    private UUID ownerUuid = null;
    private String ownerName = "Jugador";
    private int storedExp = 0;
    private long deathTime = 0L;
    private String deathDimension = "minecraft:overworld";

    public GravestoneBlockEntity(BlockPos pos, BlockState blockState) {
        super(RpgPerfection.GRAVESTONE_BLOCK_ENTITY, pos, blockState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String uuidStr = input.getStringOr("owner_uuid", "");
        if (!uuidStr.isBlank()) {
            try {
                this.ownerUuid = UUID.fromString(uuidStr);
            } catch (Exception ignored) {}
        }
        this.ownerName = input.getStringOr("owner_name", "Jugador");
        this.storedExp = input.getIntOr("stored_exp", 0);
        this.deathTime = input.getLongOr("death_time", 0L);
        this.deathDimension = input.getStringOr("death_dimension", "minecraft:overworld");
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.ownerUuid != null) {
            output.putString("owner_uuid", this.ownerUuid.toString());
        }
        output.putString("owner_name", this.ownerName);
        output.putInt("stored_exp", this.storedExp);
        output.putLong("death_time", this.deathTime);
        output.putString("death_dimension", this.deathDimension);
        ContainerHelper.saveAllItems(output, this.items);
    }

    public void populateFromPlayer(ServerPlayer player) {
        var inv = player.getInventory();
        for (int i = 0; i < Math.min(this.items.size(), inv.getContainerSize()); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty()) {
                this.items.set(i, stack.copy());
            }
        }

        // Almacena el 75% de la experiencia real calculada desde niveles y progreso
        int totalExp = calculateTotalExperience(player.experienceLevel, player.experienceProgress, player.getXpNeededForNextLevel());
        if (totalExp <= 0 && player.totalExperience > 0) {
            totalExp = player.totalExperience;
        }
        this.storedExp = (int) Math.floor(totalExp * 0.75f);
        this.ownerUuid = player.getUUID();
        this.ownerName = player.getName().getString();
        this.deathTime = System.currentTimeMillis();
        this.deathDimension = player.level().dimension().identifier().toString();

        // Vacía el inventario y la experiencia del jugador para que no caigan al suelo en vanilla
        inv.clearContent();
        player.totalExperience = 0;
        player.experienceLevel = 0;
        player.experienceProgress = 0.0f;

        this.setChanged();
    }

    public static int calculateTotalExperience(int level, float progress, int xpNeededForNext) {
        int pointsAtLevel;
        if (level <= 15) {
            pointsAtLevel = level * level + 6 * level;
        } else if (level <= 30) {
            pointsAtLevel = (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            pointsAtLevel = (int) (4.5 * level * level - 162.5 * level + 2220);
        }
        int currentLevelPoints = Math.round(progress * xpNeededForNext);
        return Math.max(0, pointsAtLevel + currentLevelPoints);
    }

    public void reclaim(ServerPlayer player, BlockPos pos) {
        var inv = player.getInventory();

        // Reequipar respetando slots originales
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (stack.isEmpty()) continue;

            if (i < inv.getContainerSize() && inv.getItem(i).isEmpty()) {
                inv.setItem(i, stack);
            } else {
                if (!inv.add(stack)) {
                    player.drop(stack, false, Prediction.SERVER_ONLY);
                }
            }
        }
        this.items.clear();

        // Restituir directamente el 75% de la experiencia al jugador
        if (this.storedExp > 0) {
            int awarded = this.storedExp;
            player.giveExperiencePoints(awarded);
            player.level().playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            this.storedExp = 0;
        }

        player.level().playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
        player.sendSystemMessage(Component.literal("§7Has recuperado todas tus pertenencias y el 75% de tu experiencia."));
        this.setChanged();
    }

    public void dropAllToWorld(ServerLevel level, BlockPos pos) {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            }
        }
        this.items.clear();

        if (this.storedExp > 0) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), this.storedExp);
            this.storedExp = 0;
        }
        this.setChanged();
    }

    public UUID getOwnerUuid() {
        return ownerUuid;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public int getStoredExp() {
        return storedExp;
    }

    public long getDeathTime() {
        return deathTime;
    }

    public String getDeathDimension() {
        return deathDimension;
    }

    public NonNullList<ItemStack> getItems() {
        return items;
    }
}
