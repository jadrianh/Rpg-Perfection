package com.rpg.dungeon.data;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record LootPreviewData(
    List<LootItemEntry> bossLoot,
    List<LootItemEntry> minibossLoot,
    List<LootItemEntry> chestLoot,
    List<LootItemEntry> mobLoot
) {
    public static final LootPreviewData EMPTY = new LootPreviewData(List.of(), List.of(), List.of(), List.of());

    public static final StreamCodec<FriendlyByteBuf, LootPreviewData> STREAM_CODEC = StreamCodec.of(
        (buf, data) -> {
            writeEntryList(buf, data.bossLoot());
            writeEntryList(buf, data.minibossLoot());
            writeEntryList(buf, data.chestLoot());
            writeEntryList(buf, data.mobLoot());
        },
        buf -> new LootPreviewData(
            readEntryList(buf),
            readEntryList(buf),
            readEntryList(buf),
            readEntryList(buf)
        )
    );

    private static void writeEntryList(FriendlyByteBuf buf, List<LootItemEntry> list) {
        buf.writeVarInt(list.size());
        for (LootItemEntry entry : list) {
            LootItemEntry.STREAM_CODEC.encode(buf, entry);
        }
    }

    private static List<LootItemEntry> readEntryList(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<LootItemEntry> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(LootItemEntry.STREAM_CODEC.decode(buf));
        }
        return list;
    }

    public record LootItemEntry(
        Identifier itemId,
        int count,
        String rarity,
        String displayName,
        String dropChance
    ) {
        public static final StreamCodec<FriendlyByteBuf, LootItemEntry> STREAM_CODEC = StreamCodec.of(
            (buf, entry) -> {
                buf.writeUtf(entry.itemId().toString());
                buf.writeVarInt(entry.count());
                buf.writeUtf(entry.rarity() != null ? entry.rarity() : "COMMON");
                buf.writeUtf(entry.displayName() != null ? entry.displayName() : "");
                buf.writeUtf(entry.dropChance() != null ? entry.dropChance() : "100%");
            },
            buf -> new LootItemEntry(
                Identifier.parse(buf.readUtf()),
                buf.readVarInt(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf()
            )
        );
    }
}
