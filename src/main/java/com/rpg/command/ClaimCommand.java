package com.rpg.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.rpg.claim.ClaimSavedData;
import com.rpg.claim.ChunkClaimData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Comparator;
import java.util.List;

public final class ClaimCommand {

    private static final List<String> FLAG_SUGGESTIONS = List.of(
        "allowNpcInteract",
        "allowContainerInteract",
        "allowBlockInteract",
        "allowPvp"
    );

    private ClaimCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> claimNode = buildClaimCommand("claim");
        dispatcher.register(claimNode);

        // Subcomando bajo el nodo principal 'rpg' (/rpg claim ...)
        dispatcher.register(
            Commands.literal("rpg")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(buildClaimCommand("claim"))
        );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildClaimCommand(String name) {
        return Commands.literal(name)
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            // /claim add [nombre]
            .then(Commands.literal("add")
                .executes(ctx -> addClaim(ctx.getSource(), "Spawn Principal"))
                .then(Commands.argument("nombre", StringArgumentType.greedyString())
                    .executes(ctx -> addClaim(ctx.getSource(), StringArgumentType.getString(ctx, "nombre")))))
            // /claim radius <radio> [nombre]
            .then(Commands.literal("radius")
                .then(Commands.argument("radio", IntegerArgumentType.integer(0, 32))
                    .executes(ctx -> addClaimRadius(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "radio"), "Zona Protegida"))
                    .then(Commands.argument("nombre", StringArgumentType.greedyString())
                        .executes(ctx -> addClaimRadius(
                            ctx.getSource(),
                            IntegerArgumentType.getInteger(ctx, "radio"),
                            StringArgumentType.getString(ctx, "nombre")
                        )))))
            // /claim remove
            .then(Commands.literal("remove")
                .executes(ctx -> removeClaim(ctx.getSource()))
                .then(Commands.argument("chunkX", IntegerArgumentType.integer())
                    .then(Commands.argument("chunkZ", IntegerArgumentType.integer())
                        .executes(ctx -> removeClaim(
                            ctx.getSource(),
                            IntegerArgumentType.getInteger(ctx, "chunkX"),
                            IntegerArgumentType.getInteger(ctx, "chunkZ")
                        )))))
            // /claim flag <flag> <valor>
            .then(Commands.literal("flag")
                .then(Commands.argument("flag", StringArgumentType.word())
                    .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(FLAG_SUGGESTIONS, builder))
                    .then(Commands.argument("valor", BoolArgumentType.bool())
                        .executes(ctx -> setFlag(
                            ctx.getSource(),
                            StringArgumentType.getString(ctx, "flag"),
                            BoolArgumentType.getBool(ctx, "valor")
                        )))))
            // /claim info
            .then(Commands.literal("info")
                .executes(ctx -> showInfo(ctx.getSource())))
            // /claim list [pagina]
            .then(Commands.literal("list")
                .executes(ctx -> listClaims(ctx.getSource(), 1))
                .then(Commands.argument("pagina", IntegerArgumentType.integer(1))
                    .executes(ctx -> listClaims(
                        ctx.getSource(),
                        IntegerArgumentType.getInteger(ctx, "pagina")
                    ))));
    }

    private static int addClaim(CommandSourceStack source, String claimName) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int chunkX = player.chunkPosition().x();
            int chunkZ = player.chunkPosition().z();

            ClaimSavedData data = ClaimSavedData.get(player.level());
            if (data == null) {
                source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
                return 0;
            }

            if (!data.addClaim(chunkX, chunkZ, claimName, null)) {
                source.sendFailure(Component.literal(
                    String.format("§cEl chunk [%d, %d] ya está claimeado; no se modificó el claim existente.", chunkX, chunkZ)
                ));
                return 0;
            }
            source.sendSuccess(() -> Component.literal(
                String.format("§aChunk [%d, %d] claimeado exitosamente como '§e%s§a'.", chunkX, chunkZ, claimName)
            ), true);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cEste comando solo puede ser ejecutado por un jugador."));
            return 0;
        }
    }

    private static int addClaimRadius(CommandSourceStack source, int radius, String claimName) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int centerChunkX = player.chunkPosition().x();
            int centerChunkZ = player.chunkPosition().z();

            ClaimSavedData data = ClaimSavedData.get(player.level());
            if (data == null) {
                source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
                return 0;
            }

            int added = 0;
            int skipped = 0;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (data.addClaim(centerChunkX + dx, centerChunkZ + dz, claimName, null)) {
                        added++;
                    } else {
                        skipped++;
                    }
                }
            }

            int diameter = 2 * radius + 1;
            int totalAdded = added;
            int totalSkipped = skipped;
            source.sendSuccess(() -> Component.literal(
                String.format(
                    "§aSe añadieron §e%d§a claims; se omitieron §e%d§a ya existentes (área solicitada: §e%dx%d§a chunks) como '§e%s§a'.",
                    totalAdded, totalSkipped, diameter, diameter, claimName
                )
            ), true);
            return added;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cEste comando solo puede ser ejecutado por un jugador."));
            return 0;
        }
    }

    private static int removeClaim(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int chunkX = player.chunkPosition().x();
            int chunkZ = player.chunkPosition().z();

            ClaimSavedData data = ClaimSavedData.get(player.level());
            if (data == null) {
                source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
                return 0;
            }

            boolean removed = data.removeClaim(chunkX, chunkZ);
            if (removed) {
                source.sendSuccess(() -> Component.literal(
                    String.format("§aEl claim del chunk [%d, %d] ha sido eliminado.", chunkX, chunkZ)
                ), true);
                return 1;
            } else {
                source.sendFailure(Component.literal(
                    String.format("§cEl chunk [%d, %d] no tiene ningún claim activo.", chunkX, chunkZ)
                ));
                return 0;
            }
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cEste comando solo puede ser ejecutado por un jugador."));
            return 0;
        }
    }

    private static int removeClaim(CommandSourceStack source, int chunkX, int chunkZ) {
        ServerLevel level = getClaimLevel(source);
        ClaimSavedData data = ClaimSavedData.get(level);
        if (data == null) {
            source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
            return 0;
        }

        if (data.removeClaim(chunkX, chunkZ)) {
            source.sendSuccess(() -> Component.literal(
                String.format("§aEl claim del chunk [%d, %d] ha sido eliminado.", chunkX, chunkZ)
            ), true);
            return 1;
        }

        source.sendFailure(Component.literal(
            String.format("§cEl chunk [%d, %d] no tiene ningún claim activo.", chunkX, chunkZ)
        ));
        return 0;
    }

    private static int setFlag(CommandSourceStack source, String flag, boolean value) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int chunkX = player.chunkPosition().x();
            int chunkZ = player.chunkPosition().z();

            ClaimSavedData data = ClaimSavedData.get(player.level());
            if (data == null) {
                source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
                return 0;
            }

            boolean updated = data.setFlag(chunkX, chunkZ, flag, value);
            if (updated) {
                source.sendSuccess(() -> Component.literal(
                    String.format("§aBandera '§e%s§a' establecida a '§e%s§a' en el chunk [%d, %d].", flag, value, chunkX, chunkZ)
                ), true);
                return 1;
            } else {
                source.sendFailure(Component.literal(
                    String.format("§cEl chunk [%d, %d] no está claimeado. Usa §e/claim add [nombre]§c primero.", chunkX, chunkZ)
                ));
                return 0;
            }
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cEste comando solo puede ser ejecutado por un jugador."));
            return 0;
        }
    }

    private static int showInfo(CommandSourceStack source) {
        try {
            ServerPlayer player = source.getPlayerOrException();
            int chunkX = player.chunkPosition().x();
            int chunkZ = player.chunkPosition().z();

            ChunkClaimData claim = ClaimSavedData.getClaim(player.level(), chunkX, chunkZ);
            if (claim == null) {
                source.sendSuccess(() -> Component.literal(
                    String.format("§7El chunk [%d, %d] §cNO §7está protegido.", chunkX, chunkZ)
                ), false);
                return 1;
            }

            String ownerStr = claim.getOwnerUuid() == null ? "Servidor / Admin" : claim.getOwnerUuid().toString();
            var flags = claim.getFlags();

            source.sendSuccess(() -> Component.literal(
                String.format(
                    "§6=== INFORMACIÓN DEL CLAIM ===\n" +
                    "§eNombre: §f%s\n" +
                    "§eChunk: §7[%d, %d]\n" +
                    "§ePropietario: §b%s\n" +
                    "§eBanderas de permisos:\n" +
                    "  §7- allowNpcInteract: %s\n" +
                    "  §7- allowContainerInteract: %s\n" +
                    "  §7- allowBlockInteract: %s\n" +
                    "  §7- allowPvp: %s\n" +
                    "§6=============================",
                    claim.getClaimName(),
                    chunkX,
                    chunkZ,
                    ownerStr,
                    flags.allowNpcInteract() ? "§aactivada" : "§cdesactivada",
                    flags.allowContainerInteract() ? "§aactivada" : "§cdesactivada",
                    flags.allowBlockInteract() ? "§aactivada" : "§cdesactivada",
                    flags.allowPvp() ? "§aactivada" : "§cdesactivada"
                )
            ), false);
            return 1;
        } catch (Exception e) {
            source.sendFailure(Component.literal("§cEste comando solo puede ser ejecutado por un jugador."));
            return 0;
        }
    }

    private static int listClaims(CommandSourceStack source, int page) {
        ServerLevel level = getClaimLevel(source);
        ClaimSavedData data = ClaimSavedData.get(level);
        if (data == null) {
            source.sendFailure(Component.literal("§cNo se pudo acceder al almacenamiento de claims en este mundo."));
            return 0;
        }

        List<ChunkClaimData> claims = data.getClaimsList();
        claims.sort(Comparator
            .comparingInt((ChunkClaimData claim) -> claim.getChunkPos().x())
            .thenComparingInt(claim -> claim.getChunkPos().z()));

        int pageSize = 10;
        int pageCount = Math.max(1, (claims.size() + pageSize - 1) / pageSize);
        if (page > pageCount) {
            source.sendFailure(Component.literal(
                String.format("§cLa página debe estar entre 1 y %d.", pageCount)
            ));
            return 0;
        }

        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, claims.size());
        source.sendSuccess(() -> Component.literal(
            String.format("§6Claims de esta dimensión - página %d/%d, %d en total:", page, pageCount, claims.size())
        ), false);
        for (int i = start; i < end; i++) {
            ChunkClaimData claim = claims.get(i);
            var chunk = claim.getChunkPos();
            String owner = claim.getOwnerUuid() == null ? "Servidor/Admin" : claim.getOwnerUuid().toString();
            source.sendSuccess(() -> Component.literal(
                String.format(
                    "§e[%d, %d] §f%s §7- §b%s",
                    chunk.x(), chunk.z(), claim.getClaimName(), owner
                )
            ), false);
        }
        return end - start;
    }

    private static ServerLevel getClaimLevel(CommandSourceStack source) {
        if (source.getEntity() instanceof ServerPlayer player) {
            return player.level();
        }
        return source.getServer().overworld();
    }
}
