package com.rpg.system.backpack;

import com.rpg.inventory.backpack.ITraderBackpackHolder;
import com.rpg.inventory.backpack.TraderBackpackMenu;
import com.rpg.registry.ModItems;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TraderPickpocketManager {

    private TraderPickpocketManager() {}

    public static void init() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (hand != InteractionHand.MAIN_HAND) {
                return InteractionResult.PASS;
            }

            if (!(entity instanceof WanderingTrader trader)) {
                return InteractionResult.PASS;
            }

            if (!(trader instanceof ITraderBackpackHolder holder)) {
                return InteractionResult.PASS;
            }

            // 1. Si el jugador ya ha sido marcado como ladron por este comerciante, se niega a comerciar
            if (holder.rpg$isDisliked(player.getUUID())) {
                if (!level.isClientSide()) {
                    trader.setUnhappyCounter(20);
                    level.playSound(null, trader.getX(), trader.getY(), trader.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);
                    if (player instanceof ServerPlayer sp) {
                        sp.sendSystemMessage(Component.translatable("backpack.rpg-perfection.trader_disliked").withStyle(ChatFormatting.RED), true);
                    }
                }
                return InteractionResult.SUCCESS;
            }

            // 2. Si el jugador esta agachado (intento de hurto / pickpocketing)
            if (player.isCrouching()) {
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                    Vec3 diff = trader.position().subtract(player.position());
                    float angle = (float) Math.toDegrees(Mth.atan2(diff.z, diff.x)) - 90.0F;
                    float diffAngle = Mth.degreesDifferenceAbs(trader.yHeadRot + 180.0F, angle);
                    boolean isBehind = diffAngle > 90.0F;
                    double distSq = player.distanceToSqr(trader);

                    if (isBehind && distSq <= 9.0D) {
                        // Exito de sigilo: abre la bolsa del comerciante
                        openTraderBackpack(serverPlayer, trader, holder);
                    } else {
                        // Fallo: descubierto in fraganti
                        triggerCaught(serverPlayer, trader, holder);
                    }
                }
                return InteractionResult.SUCCESS;
            }

            // Si no esta agachado y no es un ladron fichado, permite el comercio ordinario
            return InteractionResult.PASS;
        });
    }

    private static void openTraderBackpack(ServerPlayer player, WanderingTrader trader, ITraderBackpackHolder holder) {
        SimpleContainer container = holder.rpg$getBackpackInventory();
        if (!holder.rpg$isLootGenerated()) {
            generateLoot(trader, container);
            holder.rpg$setLootGenerated(true);
        }

        player.openMenu(new SimpleMenuProvider(
            (containerId, playerInventory, p) -> new TraderBackpackMenu(containerId, playerInventory, container, trader, holder),
            Component.translatable("backpack.rpg-perfection.wandering_bag")
        ));

        player.level().playSound(null, trader.getX(), trader.getY(), trader.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.3F, 1.0F);
        player.sendSystemMessage(Component.translatable("backpack.rpg-perfection.pickpocket_stealth").withStyle(ChatFormatting.GREEN), true);

        // Desbloquear cosmetico 'Bolsa de Trotamundos'
        com.rpg.cosmetics.backpack.BackpackCosmetics.unlock(player, com.rpg.cosmetics.backpack.BackpackCosmetics.WANDERING_BAG);
    }

    public static void triggerCaught(ServerPlayer player, WanderingTrader trader, ITraderBackpackHolder holder) {
        holder.rpg$addDisliked(player.getUUID());

        trader.setUnhappyCounter(40);
        trader.getLookControl().setLookAt(player);
        trader.level().playSound(null, trader.getX(), trader.getY(), trader.getZ(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);

        player.sendSystemMessage(Component.translatable("backpack.rpg-perfection.pickpocket_caught").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);

        // Hostilidad defensiva de las Llamas del comerciante ambulante
        List<TraderLlama> llamas = trader.level().getEntitiesOfClass(
            TraderLlama.class,
            trader.getBoundingBox().inflate(16.0D)
        );
        for (TraderLlama llama : llamas) {
            llama.setTarget(player);
            llama.getLookControl().setLookAt(player);
        }
    }

    private static void generateLoot(WanderingTrader trader, SimpleContainer container) {
        RandomSource random = trader.getRandom();
        container.clearContent();

        // 1. Esmeraldas garantizadas (2 a 6 esmeraldas)
        container.setItem(0, new ItemStack(Items.EMERALD, random.nextInt(2, 7)));

        // 2. Articulos tomados de sus ofertas actuales
        MerchantOffers offers = trader.getOffers();
        int slot = 1;
        if (offers != null && !offers.isEmpty()) {
            List<MerchantOffer> offerList = new ArrayList<>(offers);
            Collections.shuffle(offerList);
            for (int i = 0; i < Math.min(3, offerList.size()); i++) {
                ItemStack result = offerList.get(i).getResult();
                if (!result.isEmpty()) {
                    ItemStack lootStack = result.copyWithCount(Math.min(result.getCount(), 4));
                    container.setItem(slot++, lootStack);
                }
            }
        }

        // 3. Objetos tipicos del trotamundos
        if (random.nextFloat() < 0.60F && slot < 9) {
            container.setItem(slot++, new ItemStack(Items.LEAD, 1));
        }

        if (random.nextFloat() < 0.35F && slot < 9) {
            container.setItem(slot++, PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY));
        }

        // 4. Recompensa rara: Runa de Casilla (10% de probabilidad)
        if (random.nextFloat() < 0.10F && slot < 9) {
            container.setItem(slot++, new ItemStack(ModItems.SLOT_RUNE, 1));
        }
    }
}
