package com.rpg.mixin;

import com.rpg.inventory.backpack.ITraderBackpackHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mixin(WanderingTrader.class)
public class WanderingTraderMixin implements ITraderBackpackHolder {

    @Unique
    private final SimpleContainer rpg$backpackInventory = new SimpleContainer(9);

    @Unique
    private boolean rpg$lootGenerated = false;

    @Unique
    private final Set<UUID> rpg$dislikedPlayers = new HashSet<>();

    @Override
    public SimpleContainer rpg$getBackpackInventory() {
        return this.rpg$backpackInventory;
    }

    @Override
    public boolean rpg$isLootGenerated() {
        return this.rpg$lootGenerated;
    }

    @Override
    public void rpg$setLootGenerated(boolean generated) {
        this.rpg$lootGenerated = generated;
    }

    @Override
    public boolean rpg$isDisliked(UUID playerUuid) {
        return this.rpg$dislikedPlayers.contains(playerUuid);
    }

    @Override
    public void rpg$addDisliked(UUID playerUuid) {
        this.rpg$dislikedPlayers.add(playerUuid);
    }
}
