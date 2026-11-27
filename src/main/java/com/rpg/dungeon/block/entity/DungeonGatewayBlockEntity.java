package com.rpg.dungeon.block.entity;

import com.rpg.RpgPerfection;
import com.rpg.dungeon.data.DungeonDefinition;
import com.rpg.dungeon.loader.DungeonRegistry;
import com.rpg.dungeon.network.OpenDungeonTerminalS2CPayload;
import com.rpg.registry.ModBlockEntities;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class DungeonGatewayBlockEntity extends BlockEntity {
    private Identifier dungeonId = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deep_spider_nest");

    public DungeonGatewayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUNGEON_GATEWAY_BLOCK_ENTITY, pos, state);
    }

    public Identifier getDungeonId() {
        return dungeonId;
    }

    public void setDungeonId(Identifier dungeonId) {
        this.dungeonId = dungeonId != null ? dungeonId : Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deep_spider_nest");
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        String idStr = input.getStringOr("DungeonId", "rpg-perfection:deep_spider_nest");
        Identifier parsed = Identifier.tryParse(idStr);
        if (parsed != null) {
            this.dungeonId = parsed;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putString("DungeonId", this.dungeonId.toString());
    }

    public void openTerminalForPlayer(ServerPlayer player) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }

        DungeonDefinition def = DungeonRegistry.get(this.dungeonId).orElse(null);
        if (def == null) {
            // Si el id predeterminado no esta cargado, buscar si hay al menos una mazmorra cargada en el registro
            var all = DungeonRegistry.getAll();
            if (!all.isEmpty()) {
                def = all.iterator().next();
                this.dungeonId = def.id();
                setChanged();
            } else {
                player.sendSystemMessage(Component.literal("Portal desconectado: No hay mazmorras registradas en el DataPack.").withStyle(ChatFormatting.RED));
                return;
            }
        }

        // Deteccion de grupo / party por proximidad (radio de 10 bloques alrededor del gateway)
        List<ServerPlayer> nearbyPlayers = player.level().getEntitiesOfClass(
            ServerPlayer.class,
            new AABB(this.worldPosition).inflate(10.0),
            ServerPlayer::isAlive
        );
        List<String> partyNames = new ArrayList<>();
        for (ServerPlayer p : nearbyPlayers) {
            partyNames.add(p.getName().getString());
        }

        List<String> difficulties = new ArrayList<>(def.difficulties().keySet());
        if (difficulties.isEmpty()) {
            difficulties.add("NORMAL");
        }

        OpenDungeonTerminalS2CPayload payload = new OpenDungeonTerminalS2CPayload(
            this.worldPosition,
            this.dungeonId,
            def.displayName().getString(),
            def.description().getString(),
            def.minPlayers(),
            def.maxPlayers(),
            def.timeLimitSeconds(),
            difficulties,
            def.difficulties(),
            def.lootPreview(),
            partyNames
        );

        ServerPlayNetworking.send(player, payload);
    }
}
