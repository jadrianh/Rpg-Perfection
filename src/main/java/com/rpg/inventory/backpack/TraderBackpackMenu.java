package com.rpg.inventory.backpack;

import com.rpg.system.backpack.TraderPickpocketManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.phys.Vec3;

public class TraderBackpackMenu extends ChestMenu {

    private final WanderingTrader trader;
    private final ITraderBackpackHolder holder;

    public TraderBackpackMenu(int containerId, Inventory playerInventory, Container container, WanderingTrader trader, ITraderBackpackHolder holder) {
        super(MenuType.GENERIC_9x1, containerId, playerInventory, container, 1);
        this.trader = trader;
        this.holder = holder;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!this.trader.isAlive() || player.distanceToSqr(this.trader) > 12.25D) {
            return false;
        }

        // Si el jugador se pone de pie, hace ruido y es descubierto
        if (!player.isCrouching()) {
            if (player instanceof ServerPlayer sp) {
                TraderPickpocketManager.triggerCaught(sp, this.trader, this.holder);
            }
            return false;
        }

        // Si el comerciante se gira y el jugador entra en su campo de vision
        Vec3 diff = this.trader.position().subtract(player.position());
        float angle = (float) Math.toDegrees(Mth.atan2(diff.z, diff.x)) - 90.0F;
        float diffAngle = Mth.degreesDifferenceAbs(this.trader.yHeadRot + 180.0F, angle);
        boolean isBehind = diffAngle > 90.0F;

        if (!isBehind) {
            if (player instanceof ServerPlayer sp) {
                TraderPickpocketManager.triggerCaught(sp, this.trader, this.holder);
            }
            return false;
        }

        return true;
    }
}
