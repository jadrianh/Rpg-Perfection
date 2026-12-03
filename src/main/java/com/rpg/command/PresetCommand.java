package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.rpg.RpgPerfection;
import com.rpg.equipment.preset.EquipmentPresetManager;
import com.rpg.equipment.preset.IEquipmentPresetHolder;
import com.rpg.network.payload.PresetRecoveryResultS2CPayload;
import com.rpg.network.payload.PresetSwitchResultS2CPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Comandos de operador para recuperar y forzar el sistema de presets.
 * <ul>
 *   <li>{@code /rpg presets recover <jugador>} — soft reset: respeta el combate real.</li>
 *   <li>{@code /rpg presets force <jugador>} — hard reset: limpia el candado aunque haya combate reciente.</li>
 *   <li>{@code /rpg presets force <jugador> <1-3>} — hard reset y cambio forzado de preset, auditado.</li>
 * </ul>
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
                            ))
                            .then(Commands.argument("preset", IntegerArgumentType.integer(1, EquipmentPresetManager.PRESET_COUNT))
                                .executes(ctx -> executeForceSwitch(
                                    ctx.getSource(),
                                    EntityArgument.getPlayer(ctx, "player"),
                                    IntegerArgumentType.getInteger(ctx, "preset")
                                )))))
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

    /**
     * Hard reset + cambio inmediato de preset. Pensado para desatascar a un jugador
     * que está recibiendo daño continuo y no puede esperar los 3 segundos del candado.
     * Queda registrado con origen, destino, preset y resultado.
     */
    private static int executeForceSwitch(CommandSourceStack source, ServerPlayer target, int presetNumber) {
        if (!(target instanceof IEquipmentPresetHolder holder)) {
            source.sendFailure(Component.translatable("rpg.preset.command.unavailable", target.getName().getString()));
            return 0;
        }

        EquipmentPresetManager manager = holder.rpg$getPresetManager();
        EquipmentPresetManager.RecoveryResult recovery = manager.recover(target, true, true);
        int targetIndex = presetNumber - 1;
        EquipmentPresetManager.SwitchResult result = manager.switchPreset(target, targetIndex, true);

        ServerPlayNetworking.send(target, new PresetSwitchResultS2CPayload(result.ordinal(), targetIndex));

        RpgPerfection.LOGGER.info(
            "[Presets] comando forceSwitch origen={} target={} preset={} resultado={} cursorMovido={} cursorBloqueado={} combateLimpiado={} cdLimpiado={} limitado={}",
            source.getTextName(),
            target.getName().getString(),
            presetNumber,
            result,
            recovery.cursorMoved(),
            recovery.cursorBlocked(),
            recovery.combatCleared(),
            recovery.cooldownCleared(),
            recovery.rateLimited()
        );

        Component feedback;
        if (result == EquipmentPresetManager.SwitchResult.SUCCESS) {
            feedback = Component.translatable(
                "rpg.preset.command.force_switch",
                presetNumber,
                target.getName().getString()
            ).withStyle(ChatFormatting.GREEN);
        } else if (result == EquipmentPresetManager.SwitchResult.SAME_INDEX) {
            feedback = Component.translatable("rpg.preset.switch.same_index").withStyle(ChatFormatting.YELLOW);
        } else if (result == EquipmentPresetManager.SwitchResult.INVENTORY_FULL) {
            feedback = Component.translatable("rpg.preset.switch.inventory_full").withStyle(ChatFormatting.RED);
        } else {
            feedback = Component.translatable("rpg.preset.switch.failed").withStyle(ChatFormatting.RED);
        }
        source.sendSuccess(() -> feedback, true);
        return result == EquipmentPresetManager.SwitchResult.SUCCESS ? 1 : 0;
    }
}
