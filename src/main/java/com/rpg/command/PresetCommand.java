package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.rpg.RpgPerfection;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import com.rpg.network.payload.PresetRecoveryResultS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Comandos de operador para recuperar el sistema de presets de un jugador.
 * <ul>
 *   <li>{@code /rpg presets recover <jugador>} — soft reset: respeta el combate real.</li>
 *   <li>{@code /rpg presets force <jugador>} — hard reset: limpia el candado aunque haya combate reciente.</li>
 * </ul>
 * Ambos quedan auditados en el log del servidor.
 */
public final class PresetCommand {

    private PresetCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("rpg")
                .then(Commands.literal("presets")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("recover")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> execute(
                                ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "player"),
                                false
                            ))))
                    .then(Commands.literal("force")
                        .then(Commands.argument("player", EntityArgument.player())
                            .executes(ctx -> execute(
                                ctx.getSource(),
                                EntityArgument.getPlayer(ctx, "player"),
                                true
                            ))))
                )
        );
    }

    private static int execute(CommandSourceStack source, ServerPlayer target, boolean force) {
        if (!(target instanceof IEquipmentPresetHolder holder)) {
            source.sendFailure(Component.translatable("rpg.preset.command.unavailable", target.getName().getString()));
            return 0;
        }

        EquipmentPresetManager manager = holder.rpg$getPresetManager();
        // El comando es una acción administrativa: no lo frena el rate limit de la tecla.
        EquipmentPresetManager.RecoveryResult result = manager.recover(target, force, true);

        ServerPlayNetworking.send(target, new PresetRecoveryResultS2CPayload(
            result.cursorMoved(),
            result.cursorBlocked(),
            result.combatCleared(),
            result.combatBlocked(),
            result.cooldownCleared(),
            result.rateLimited()
        ));

        RpgPerfection.LOGGER.info(
            "[Presets] comando origen={} target={} force={} cursorMovido={} cursorBloqueado={} combateLimpiado={} combateBloqueado={} cdLimpiado={} limitado={}",
            source.getTextName(),
            target.getName().getString(),
            force,
            result.cursorMoved(),
            result.cursorBlocked(),
            result.combatCleared(),
            result.combatBlocked(),
            result.cooldownCleared(),
            result.rateLimited()
        );

        net.minecraft.network.chat.MutableComponent feedback = Component.translatable(
            "rpg.preset.command.done",
            target.getName().getString()
        );
        if (result.combatBlocked()) {
            feedback.append(" ").append(Component.translatable("rpg.preset.recover.combat_blocked"));
        }
        if (result.cursorBlocked()) {
            feedback.append(" ").append(Component.translatable("rpg.preset.recover.cursor_blocked"));
        }
        source.sendSuccess(() -> feedback, true);
        return 1;
    }
}
