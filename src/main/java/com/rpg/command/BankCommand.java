package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.rpg.economy.EmeraldBankManager;
import com.rpg.netcode.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public final class BankCommand {

    private BankCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("bank")
                .requires(CommandSourceStack::isPlayer)
                .executes(ctx -> showBalance(ctx.getSource().getPlayer()))
                .then(Commands.literal("balance")
                    .executes(ctx -> showBalance(ctx.getSource().getPlayer())))
                .then(Commands.literal("deposit")
                    .executes(ctx -> deposit(ctx.getSource().getPlayer(), 0))
                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(ctx -> deposit(ctx.getSource().getPlayer(), IntegerArgumentType.getInteger(ctx, "amount")))))
                .then(Commands.literal("withdraw")
                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(ctx -> withdraw(ctx.getSource().getPlayer(), IntegerArgumentType.getInteger(ctx, "amount")))))
                .then(Commands.literal("pay")
                    .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                            .executes(ctx -> pay(
                                ctx.getSource().getPlayer(),
                                EntityArgument.getPlayer(ctx, "target"),
                                IntegerArgumentType.getInteger(ctx, "amount")
                            )))))
        );
    }

    private static int showBalance(ServerPlayer player) {
        long balance = EmeraldBankManager.getBalance(player.getUUID());
        player.sendSystemMessage(Component.literal("§8[§aBank§8] §7Your current account balance: §a" + String.format(Locale.US, "%,d", balance) + " §7emeralds."));
        ServerPlayNetworking.send(player, new Payloads.SyncBalancePayload(balance));
        return 1;
    }

    private static int deposit(ServerPlayer player, int amount) {
        int deposited = EmeraldBankManager.depositPhysicalEmeralds(player, amount);
        if (deposited <= 0) {
            player.sendSystemMessage(Component.literal("§8[§aBank§8] §cYou have no emeralds in your inventory to deposit."));
            return 0;
        }
        long newBalance = EmeraldBankManager.getBalance(player.getUUID());
        ServerPlayNetworking.send(player, new Payloads.SyncBalancePayload(newBalance));
        player.sendSystemMessage(Component.literal("§8[§aBank§8] §7Deposited §a" + String.format(Locale.US, "%,d", deposited) + " §7emeralds. Total vault balance: §a" + String.format(Locale.US, "%,d", newBalance)));
        return 1;
    }

    private static int withdraw(ServerPlayer player, int amount) {
        int withdrawn = EmeraldBankManager.withdrawPhysicalEmeralds(player, amount);
        if (withdrawn == -1) {
            player.sendSystemMessage(Component.literal("§8[§aBank§8] §cInsufficient funds in your bank vault."));
            return 0;
        }
        long newBalance = EmeraldBankManager.getBalance(player.getUUID());
        ServerPlayNetworking.send(player, new Payloads.SyncBalancePayload(newBalance));
        player.sendSystemMessage(Component.literal("§8[§aBank§8] §7Withdrew §a" + String.format(Locale.US, "%,d", withdrawn) + " §7emeralds. Remaining balance: §a" + String.format(Locale.US, "%,d", newBalance)));
        return 1;
    }

    private static int pay(ServerPlayer sender, ServerPlayer recipient, int amount) {
        if (sender.getUUID().equals(recipient.getUUID())) {
            sender.sendSystemMessage(Component.literal("§8[§aBank§8] §cYou cannot transfer emeralds to yourself."));
            return 0;
        }

        if (amount <= 0) {
            sender.sendSystemMessage(Component.literal("§8[§aBank§8] §cInvalid transfer amount."));
            return 0;
        }

        long senderBalance = EmeraldBankManager.getBalance(sender.getUUID());
        if (senderBalance < amount) {
            sender.sendSystemMessage(Component.literal("§8[§aBank§8] §cInsufficient funds for transfer."));
            return 0;
        }

        EmeraldBankManager.removeBalance(sender.getUUID(), amount);
        EmeraldBankManager.addBalance(recipient.getUUID(), amount);

        long newSenderBal = EmeraldBankManager.getBalance(sender.getUUID());
        long newRecipBal = EmeraldBankManager.getBalance(recipient.getUUID());

        ServerPlayNetworking.send(sender, new Payloads.SyncBalancePayload(newSenderBal));
        ServerPlayNetworking.send(recipient, new Payloads.SyncBalancePayload(newRecipBal));

        sender.sendSystemMessage(Component.literal("§8[§aBank§8] §7Successfully transferred §a" + String.format(Locale.US, "%,d", amount) + " §7emeralds to §f" + recipient.getName().getString() + "§7."));
        recipient.sendSystemMessage(Component.literal("§8[§aBank§8] §7Received §a" + String.format(Locale.US, "%,d", amount) + " §7emeralds from §f" + sender.getName().getString() + "§7."));
        return 1;
    }
}
