package com.rpg.dungeon.network;

import com.rpg.RpgPerfection;
import com.rpg.dungeon.data.DifficultyModifier;
import com.rpg.dungeon.data.LootPreviewData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record OpenDungeonTerminalS2CPayload(
    BlockPos gatewayPos,
    Identifier dungeonId,
    String dungeonName,
    String dungeonDescription,
    int minPlayers,
    int maxPlayers,
    int timeLimitSeconds,
    List<String> availableDifficulties,
    Map<String, DifficultyModifier> difficultyModifiers,
    LootPreviewData lootPreview,
    List<String> nearbyPartyMemberNames
) implements CustomPacketPayload {

    public static final Type<OpenDungeonTerminalS2CPayload> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_dungeon_terminal")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenDungeonTerminalS2CPayload> CODEC = CustomPacketPayload.codec(
        (payload, buf) -> {
            buf.writeBlockPos(payload.gatewayPos());
            buf.writeUtf(payload.dungeonId().toString());
            buf.writeUtf(payload.dungeonName() != null ? payload.dungeonName() : "");
            buf.writeUtf(payload.dungeonDescription() != null ? payload.dungeonDescription() : "");
            buf.writeVarInt(payload.minPlayers());
            buf.writeVarInt(payload.maxPlayers());
            buf.writeVarInt(payload.timeLimitSeconds());

            buf.writeVarInt(payload.availableDifficulties().size());
            for (String diff : payload.availableDifficulties()) {
                buf.writeUtf(diff);
            }

            buf.writeVarInt(payload.difficultyModifiers().size());
            for (Map.Entry<String, DifficultyModifier> entry : payload.difficultyModifiers().entrySet()) {
                buf.writeUtf(entry.getKey());
                DifficultyModifier.STREAM_CODEC.encode(buf, entry.getValue());
            }

            LootPreviewData.STREAM_CODEC.encode(buf, payload.lootPreview() != null ? payload.lootPreview() : LootPreviewData.EMPTY);

            buf.writeVarInt(payload.nearbyPartyMemberNames().size());
            for (String name : payload.nearbyPartyMemberNames()) {
                buf.writeUtf(name);
            }
        },
        buf -> {
            BlockPos pos = buf.readBlockPos();
            Identifier id = Identifier.parse(buf.readUtf());
            String name = buf.readUtf();
            String desc = buf.readUtf();
            int minP = buf.readVarInt();
            int maxP = buf.readVarInt();
            int timeLimit = buf.readVarInt();

            int diffCount = buf.readVarInt();
            List<String> difficulties = new ArrayList<>(diffCount);
            for (int i = 0; i < diffCount; i++) {
                difficulties.add(buf.readUtf());
            }

            int modCount = buf.readVarInt();
            Map<String, DifficultyModifier> modifiers = new HashMap<>(modCount);
            for (int i = 0; i < modCount; i++) {
                String key = buf.readUtf();
                DifficultyModifier mod = DifficultyModifier.STREAM_CODEC.decode(buf);
                modifiers.put(key, mod);
            }

            LootPreviewData loot = LootPreviewData.STREAM_CODEC.decode(buf);

            int partyCount = buf.readVarInt();
            List<String> partyNames = new ArrayList<>(partyCount);
            for (int i = 0; i < partyCount; i++) {
                partyNames.add(buf.readUtf());
            }

            return new OpenDungeonTerminalS2CPayload(
                pos, id, name, desc, minP, maxP, timeLimit, difficulties, modifiers, loot, partyNames
            );
        }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
