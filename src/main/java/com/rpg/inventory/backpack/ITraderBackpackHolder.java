package com.rpg.inventory.backpack;

import net.minecraft.world.SimpleContainer;
import java.util.UUID;

public interface ITraderBackpackHolder {
    SimpleContainer rpg$getBackpackInventory();
    boolean rpg$isLootGenerated();
    void rpg$setLootGenerated(boolean generated);
    boolean rpg$isDisliked(UUID playerUuid);
    void rpg$addDisliked(UUID playerUuid);
}
