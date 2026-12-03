package com.rpg.netcode;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import com.rpg.RpgPerfection;
import com.rpg.network.payload.ArtifactCooldownSyncS2CPayload;
import com.rpg.network.payload.PresetRecoveryResultS2CPayload;
import com.rpg.network.payload.PresetSwitchResultS2CPayload;
import com.rpg.network.payload.RecoverPresetsC2SPayload;
import com.rpg.network.payload.SwitchPresetC2SPayload;
import com.rpg.network.payload.SyncPresetDataS2CPayload;
import com.rpg.network.payload.TriggerArtifactC2SPayload;
import com.rpg.shop.ShopItemTrade;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Payloads {

    // --- S2C Payloads ---

    public record OpenDialoguePlayPayload(
        int entityId,
        String speakerName,
        String speakerTitle,
        String treeId,
        String treeJson,
        String startNodeId
    ) implements CustomPacketPayload {
        public static final Type<OpenDialoguePlayPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_dialogue_play"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenDialoguePlayPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeInt(payload.entityId());
                buf.writeUtf(payload.speakerName());
                buf.writeUtf(payload.speakerTitle() != null ? payload.speakerTitle() : "");
                buf.writeUtf(payload.treeId());
                buf.writeUtf(payload.treeJson(), 262144);
                buf.writeUtf(payload.startNodeId());
            },
            buf -> new OpenDialoguePlayPayload(
                buf.readInt(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(262144),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenDialogueEditorPayload(String treeId, String treeJson) implements CustomPacketPayload {
        public static final Type<OpenDialogueEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_dialogue_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenDialogueEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.treeId());
                buf.writeUtf(payload.treeJson(), 262144);
            },
            buf -> new OpenDialogueEditorPayload(buf.readUtf(), buf.readUtf(262144))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record DialogueTreeSavedPayload(boolean success, String message) implements CustomPacketPayload {
        public static final Type<DialogueTreeSavedPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dialogue_tree_saved"));
        public static final StreamCodec<RegistryFriendlyByteBuf, DialogueTreeSavedPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeBoolean(payload.success());
                buf.writeUtf(payload.message());
            },
            buf -> new DialogueTreeSavedPayload(buf.readBoolean(), buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SendDialogueListPayload(List<String> treeIds, List<String> displayNames) implements CustomPacketPayload {
        public static final Type<SendDialogueListPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "send_dialogue_list"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SendDialogueListPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeInt(payload.treeIds().size());
                for (int i = 0; i < payload.treeIds().size(); i++) {
                    buf.writeUtf(payload.treeIds().get(i));
                    buf.writeUtf(payload.displayNames().get(i));
                }
            },
            buf -> {
                int count = buf.readInt();
                List<String> ids = new ArrayList<>(count);
                List<String> names = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    ids.add(buf.readUtf());
                    names.add(buf.readUtf());
                }
                return new SendDialogueListPayload(ids, names);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenNpcEditorPayload(
        String npcId,
        String name,
        String title,
        String dialogueTreeId,
        String model,
        String texture,
        String group,
        int activationRange,
        float scale,
        float yaw,
        float pitch,
        boolean lookAtPlayer,
        int nameplateMode,
        boolean noGravity,
        String interactionSound
    ) implements CustomPacketPayload {
        public static final Type<OpenNpcEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_npc_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenNpcEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.npcId());
                buf.writeUtf(payload.name());
                buf.writeUtf(payload.title());
                buf.writeUtf(payload.dialogueTreeId());
                buf.writeUtf(payload.model());
                buf.writeUtf(payload.texture());
                buf.writeUtf(payload.group());
                buf.writeInt(payload.activationRange());
                buf.writeFloat(payload.scale());
                buf.writeFloat(payload.yaw());
                buf.writeFloat(payload.pitch());
                buf.writeBoolean(payload.lookAtPlayer());
                buf.writeInt(payload.nameplateMode());
                buf.writeBoolean(payload.noGravity());
                buf.writeUtf(payload.interactionSound() != null ? payload.interactionSound() : "default");
            },
            buf -> new OpenNpcEditorPayload(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenNpcSpawnerPayload(
        double x,
        double y,
        double z,
        float yaw,
        float pitch,
        String dimension
    ) implements CustomPacketPayload {
        public static final Type<OpenNpcSpawnerPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_npc_spawner"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenNpcSpawnerPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeDouble(payload.x());
                buf.writeDouble(payload.y());
                buf.writeDouble(payload.z());
                buf.writeFloat(payload.yaw());
                buf.writeFloat(payload.pitch());
                buf.writeUtf(payload.dimension());
            },
            buf -> new OpenNpcSpawnerPayload(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record NpcSummary(
        String id,
        String name,
        String dialogueTreeId,
        String model,
        String dimension,
        double x,
        double y,
        double z
    ) {}

    public record OpenNpcDirectoryPayload(List<NpcSummary> npcs) implements CustomPacketPayload {
        public static final Type<OpenNpcDirectoryPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_npc_directory"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenNpcDirectoryPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeInt(payload.npcs().size());
                for (NpcSummary s : payload.npcs()) {
                    buf.writeUtf(s.id());
                    buf.writeUtf(s.name());
                    buf.writeUtf(s.dialogueTreeId());
                    buf.writeUtf(s.model());
                    buf.writeUtf(s.dimension());
                    buf.writeDouble(s.x());
                    buf.writeDouble(s.y());
                    buf.writeDouble(s.z());
                }
            },
            buf -> {
                int count = buf.readInt();
                List<NpcSummary> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(new NpcSummary(
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readUtf(),
                        buf.readDouble(),
                        buf.readDouble(),
                        buf.readDouble()
                    ));
                }
                return new OpenNpcDirectoryPayload(list);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenScreenPayload(String screenId) implements CustomPacketPayload {
        public static final Type<OpenScreenPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_screen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenScreenPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.screenId()),
            buf -> new OpenScreenPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SyncBalancePayload(long balance) implements CustomPacketPayload {
        public static final Type<SyncBalancePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sync_balance"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncBalancePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeLong(payload.balance()),
            buf -> new SyncBalancePayload(buf.readLong())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- C2S Payloads ---

    public record ExecuteDialogueActionPayload(
        int entityId,
        String treeId,
        String nodeId,
        String optionId,
        String actionId
    ) implements CustomPacketPayload {
        public static final Type<ExecuteDialogueActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "execute_dialogue_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ExecuteDialogueActionPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeInt(payload.entityId());
                buf.writeUtf(payload.treeId());
                buf.writeUtf(payload.nodeId());
                buf.writeUtf(payload.optionId());
                buf.writeUtf(payload.actionId() != null ? payload.actionId() : "");
            },
            buf -> new ExecuteDialogueActionPayload(
                buf.readInt(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestDialogueEditorPayload(String treeId) implements CustomPacketPayload {
        public static final Type<RequestDialogueEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_dialogue_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestDialogueEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.treeId()),
            buf -> new RequestDialogueEditorPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SaveDialogueTreePayload(String treeId, String treeJson) implements CustomPacketPayload {
        public static final Type<SaveDialogueTreePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "save_dialogue_tree"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SaveDialogueTreePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.treeId());
                buf.writeUtf(payload.treeJson(), 262144);
            },
            buf -> new SaveDialogueTreePayload(buf.readUtf(), buf.readUtf(262144))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record DeleteDialogueTreePayload(String treeId) implements CustomPacketPayload {
        public static final Type<DeleteDialogueTreePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "delete_dialogue_tree"));
        public static final StreamCodec<RegistryFriendlyByteBuf, DeleteDialogueTreePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.treeId()),
            buf -> new DeleteDialogueTreePayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestDialogueListPayload() implements CustomPacketPayload {
        public static final Type<RequestDialogueListPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_dialogue_list"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestDialogueListPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new RequestDialogueListPayload()
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SaveNpcEditorPayload(
        String npcId,
        String name,
        String title,
        String dialogueTreeId,
        String model,
        String texture,
        String group,
        int activationRange,
        float scale,
        float yaw,
        float pitch,
        boolean lookAtPlayer,
        int nameplateMode,
        boolean noGravity,
        String interactionSound
    ) implements CustomPacketPayload {
        public static final Type<SaveNpcEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "save_npc_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SaveNpcEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.npcId());
                buf.writeUtf(payload.name());
                buf.writeUtf(payload.title());
                buf.writeUtf(payload.dialogueTreeId());
                buf.writeUtf(payload.model());
                buf.writeUtf(payload.texture());
                buf.writeUtf(payload.group());
                buf.writeInt(payload.activationRange());
                buf.writeFloat(payload.scale());
                buf.writeFloat(payload.yaw());
                buf.writeFloat(payload.pitch());
                buf.writeBoolean(payload.lookAtPlayer());
                buf.writeInt(payload.nameplateMode());
                buf.writeBoolean(payload.noGravity());
                buf.writeUtf(payload.interactionSound() != null ? payload.interactionSound() : "default");
            },
            buf -> new SaveNpcEditorPayload(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readInt(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record DeleteNpcPayload(String npcId) implements CustomPacketPayload {
        public static final Type<DeleteNpcPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "delete_npc"));
        public static final StreamCodec<RegistryFriendlyByteBuf, DeleteNpcPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.npcId()),
            buf -> new DeleteNpcPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenEquippedBackpackPayload() implements CustomPacketPayload {
        public static final Type<OpenEquippedBackpackPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_equipped_backpack"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenEquippedBackpackPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new OpenEquippedBackpackPayload()
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenEquippedSatchelPayload() implements CustomPacketPayload {
        public static final Type<OpenEquippedSatchelPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_equipped_satchel"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenEquippedSatchelPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new OpenEquippedSatchelPayload()
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenBackpackCustomisePayload(
        Identifier currentCosmetic,
        List<Identifier> unlockedCosmetics,
        java.util.Map<Identifier, Integer> progressMap
    ) implements CustomPacketPayload {
        public static final Type<OpenBackpackCustomisePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_backpack_customise"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenBackpackCustomisePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.currentCosmetic().toString());
                buf.writeInt(payload.unlockedCosmetics().size());
                for (Identifier id : payload.unlockedCosmetics()) {
                    buf.writeUtf(id.toString());
                }
                buf.writeInt(payload.progressMap().size());
                for (java.util.Map.Entry<Identifier, Integer> entry : payload.progressMap().entrySet()) {
                    buf.writeUtf(entry.getKey().toString());
                    buf.writeInt(entry.getValue());
                }
            },
            buf -> {
                Identifier current = Identifier.parse(buf.readUtf());
                int count = buf.readInt();
                List<Identifier> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(Identifier.parse(buf.readUtf()));
                }
                int progressCount = buf.readInt();
                java.util.Map<Identifier, Integer> progress = new java.util.HashMap<>(progressCount);
                for (int i = 0; i < progressCount; i++) {
                    progress.put(Identifier.parse(buf.readUtf()), buf.readInt());
                }
                return new OpenBackpackCustomisePayload(current, list, progress);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SelectBackpackCosmeticPayload(Identifier cosmetic) implements CustomPacketPayload {
        public static final Type<SelectBackpackCosmeticPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "select_backpack_cosmetic"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectBackpackCosmeticPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.cosmetic().toString()),
            buf -> new SelectBackpackCosmeticPayload(Identifier.parse(buf.readUtf()))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SpawnNpcAtTargetPayload(
        String customId,
        String name,
        String title,
        String dialogueTreeId,
        String model,
        String texture,
        double x,
        double y,
        double z,
        float yaw,
        float pitch,
        String dimension,
        float scale,
        boolean lookAtPlayer,
        String group,
        int activationRange,
        int nameplateMode,
        boolean noGravity,
        String interactionSound
    ) implements CustomPacketPayload {
        public static final Type<SpawnNpcAtTargetPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "spawn_npc_at_target"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SpawnNpcAtTargetPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.customId());
                buf.writeUtf(payload.name());
                buf.writeUtf(payload.title() != null ? payload.title() : "");
                buf.writeUtf(payload.dialogueTreeId());
                buf.writeUtf(payload.model());
                buf.writeUtf(payload.texture());
                buf.writeDouble(payload.x());
                buf.writeDouble(payload.y());
                buf.writeDouble(payload.z());
                buf.writeFloat(payload.yaw());
                buf.writeFloat(payload.pitch());
                buf.writeUtf(payload.dimension());
                buf.writeFloat(payload.scale());
                buf.writeBoolean(payload.lookAtPlayer());
                buf.writeUtf(payload.group() != null ? payload.group() : "default");
                buf.writeInt(payload.activationRange());
                buf.writeInt(payload.nameplateMode());
                buf.writeBoolean(payload.noGravity());
                buf.writeUtf(payload.interactionSound() != null ? payload.interactionSound() : "default");
            },
            buf -> new SpawnNpcAtTargetPayload(
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readUtf(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readUtf(),
                buf.readFloat(),
                buf.readBoolean(),
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readUtf()
            )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestNpcEditorPayload(String npcId) implements CustomPacketPayload {
        public static final Type<RequestNpcEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_npc_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestNpcEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.npcId()),
            buf -> new RequestNpcEditorPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record TeleportToNpcPayload(String npcId) implements CustomPacketPayload {
        public static final Type<TeleportToNpcPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "teleport_to_npc"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TeleportToNpcPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.npcId()),
            buf -> new TeleportToNpcPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestBalancePayload() implements CustomPacketPayload {
        public static final Type<RequestBalancePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_balance"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestBalancePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new RequestBalancePayload()
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record GraveSummary(int index, String dimension, int x, int y, int z, long timestamp) {
        public void write(RegistryFriendlyByteBuf buf) {
            buf.writeInt(index);
            buf.writeUtf(dimension);
            buf.writeInt(x);
            buf.writeInt(y);
            buf.writeInt(z);
            buf.writeLong(timestamp);
        }

        public static GraveSummary read(RegistryFriendlyByteBuf buf) {
            return new GraveSummary(
                buf.readInt(),
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readLong()
            );
        }
    }

    public record OpenGravestonesScreenPayload(List<GraveSummary> graves) implements CustomPacketPayload {
        public static final Type<OpenGravestonesScreenPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_gravestones_screen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenGravestonesScreenPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeInt(payload.graves().size());
                for (GraveSummary g : payload.graves()) {
                    g.write(buf);
                }
            },
            buf -> {
                int count = buf.readInt();
                List<GraveSummary> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(GraveSummary.read(buf));
                }
                return new OpenGravestonesScreenPayload(list);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestGraveTeleportPayload(int graveIndex) implements CustomPacketPayload {
        public static final Type<RequestGraveTeleportPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_grave_teleport"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestGraveTeleportPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeInt(payload.graveIndex()),
            buf -> new RequestGraveTeleportPayload(buf.readInt())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SyncArtifactInventoryPayload(List<ItemStack> items) implements CustomPacketPayload {
        public static final Type<SyncArtifactInventoryPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sync_artifact_inventory"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncArtifactInventoryPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeVarInt(payload.items().size());
                for (ItemStack stack : payload.items()) {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
                }
            },
            buf -> {
                int count = buf.readVarInt();
                List<ItemStack> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
                }
                return new SyncArtifactInventoryPayload(list);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SwitchBlacksmithTabPayload(int tabIndex) implements CustomPacketPayload {
        public static final Type<SwitchBlacksmithTabPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "switch_blacksmith_tab"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SwitchBlacksmithTabPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeInt(payload.tabIndex()),
            buf -> new SwitchBlacksmithTabPayload(buf.readInt())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ExecuteSalvagePayload() implements CustomPacketPayload {
        public static final Type<ExecuteSalvagePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "execute_salvage"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ExecuteSalvagePayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {},
            buf -> new ExecuteSalvagePayload()
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- Shop Payloads ---

    public record SyncShopDataPayload(
        String shopId,
        String title,
        List<ShopItemTrade> trades,
        Set<Integer> unlockedSlots
    ) implements CustomPacketPayload {
        public static final Type<SyncShopDataPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "sync_shop_data"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncShopDataPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeUtf(payload.title());
                buf.writeVarInt(payload.trades().size());
                for (ShopItemTrade trade : payload.trades()) {
                    ShopItemTrade.STREAM_CODEC.encode(buf, trade);
                }
                buf.writeVarInt(payload.unlockedSlots().size());
                for (int slot : payload.unlockedSlots()) {
                    buf.writeVarInt(slot);
                }
            },
            buf -> {
                String shopId = buf.readUtf();
                String title = buf.readUtf();
                int tradeCount = buf.readVarInt();
                List<ShopItemTrade> trades = new ArrayList<>(tradeCount);
                for (int i = 0; i < tradeCount; i++) {
                    trades.add(ShopItemTrade.STREAM_CODEC.decode(buf));
                }
                int unlockCount = buf.readVarInt();
                Set<Integer> unlocked = new HashSet<>(unlockCount);
                for (int i = 0; i < unlockCount; i++) {
                    unlocked.add(buf.readVarInt());
                }
                return new SyncShopDataPayload(shopId, title, trades, unlocked);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ShopSyncUnlocksPayload(String shopId, Set<Integer> unlockedSlots) implements CustomPacketPayload {
        public static final Type<ShopSyncUnlocksPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "shop_sync_unlocks"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShopSyncUnlocksPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeVarInt(payload.unlockedSlots().size());
                for (int slot : payload.unlockedSlots()) {
                    buf.writeVarInt(slot);
                }
            },
            buf -> {
                String shopId = buf.readUtf();
                int count = buf.readVarInt();
                Set<Integer> unlocked = new HashSet<>(count);
                for (int i = 0; i < count; i++) {
                    unlocked.add(buf.readVarInt());
                }
                return new ShopSyncUnlocksPayload(shopId, unlocked);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenShopEditorPayload(String shopId, String title, List<ShopItemTrade> trades) implements CustomPacketPayload {
        public static final Type<OpenShopEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "open_shop_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenShopEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeUtf(payload.title());
                buf.writeVarInt(payload.trades().size());
                for (ShopItemTrade trade : payload.trades()) {
                    ShopItemTrade.STREAM_CODEC.encode(buf, trade);
                }
            },
            buf -> {
                String shopId = buf.readUtf();
                String title = buf.readUtf();
                int count = buf.readVarInt();
                List<ShopItemTrade> trades = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    trades.add(ShopItemTrade.STREAM_CODEC.decode(buf));
                }
                return new OpenShopEditorPayload(shopId, title, trades);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ShopBuyPayload(String shopId, int slotIndex) implements CustomPacketPayload {
        public static final Type<ShopBuyPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "shop_buy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShopBuyPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeVarInt(payload.slotIndex());
            },
            buf -> new ShopBuyPayload(buf.readUtf(), buf.readVarInt())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ShopSellPayload(String shopId, int slotIndex, boolean sellAll) implements CustomPacketPayload {
        public static final Type<ShopSellPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "shop_sell"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShopSellPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeVarInt(payload.slotIndex());
                buf.writeBoolean(payload.sellAll());
            },
            buf -> new ShopSellPayload(buf.readUtf(), buf.readVarInt(), buf.readBoolean())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ShopUnlockPayload(String shopId, int slotIndex) implements CustomPacketPayload {
        public static final Type<ShopUnlockPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "shop_unlock"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShopUnlockPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeVarInt(payload.slotIndex());
            },
            buf -> new ShopUnlockPayload(buf.readUtf(), buf.readVarInt())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RequestOpenShopEditorPayload(String shopId) implements CustomPacketPayload {
        public static final Type<RequestOpenShopEditorPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "request_open_shop_editor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RequestOpenShopEditorPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeUtf(payload.shopId()),
            buf -> new RequestOpenShopEditorPayload(buf.readUtf())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SaveShopConfigPayload(String shopId, String title, List<ShopItemTrade> trades) implements CustomPacketPayload {
        public static final Type<SaveShopConfigPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "save_shop_config"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SaveShopConfigPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> {
                buf.writeUtf(payload.shopId());
                buf.writeUtf(payload.title());
                buf.writeVarInt(payload.trades().size());
                for (ShopItemTrade trade : payload.trades()) {
                    ShopItemTrade.STREAM_CODEC.encode(buf, trade);
                }
            },
            buf -> {
                String shopId = buf.readUtf();
                String title = buf.readUtf();
                int count = buf.readVarInt();
                List<ShopItemTrade> trades = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    trades.add(ShopItemTrade.STREAM_CODEC.decode(buf));
                }
                return new SaveShopConfigPayload(shopId, title, trades);
            }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record ExtractFishtrapBaitPayload(BlockPos pos) implements CustomPacketPayload {
        public static final Type<ExtractFishtrapBaitPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "extract_fishtrap_bait"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ExtractFishtrapBaitPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeBlockPos(payload.pos()),
            buf -> new ExtractFishtrapBaitPayload(buf.readBlockPos())
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registerCommon() {
        // S2C
        PayloadTypeRegistry.clientboundPlay().register(SyncPresetDataS2CPayload.TYPE, SyncPresetDataS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PresetSwitchResultS2CPayload.TYPE, PresetSwitchResultS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PresetRecoveryResultS2CPayload.TYPE, PresetRecoveryResultS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncArtifactInventoryPayload.TYPE, SyncArtifactInventoryPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenDialoguePlayPayload.TYPE, OpenDialoguePlayPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenDialogueEditorPayload.TYPE, OpenDialogueEditorPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DialogueTreeSavedPayload.TYPE, DialogueTreeSavedPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SendDialogueListPayload.TYPE, SendDialogueListPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenNpcEditorPayload.TYPE, OpenNpcEditorPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenNpcSpawnerPayload.TYPE, OpenNpcSpawnerPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenNpcDirectoryPayload.TYPE, OpenNpcDirectoryPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenScreenPayload.TYPE, OpenScreenPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncBalancePayload.TYPE, SyncBalancePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenGravestonesScreenPayload.TYPE, OpenGravestonesScreenPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ArtifactCooldownSyncS2CPayload.TYPE, ArtifactCooldownSyncS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncShopDataPayload.TYPE, SyncShopDataPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ShopSyncUnlocksPayload.TYPE, ShopSyncUnlocksPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenShopEditorPayload.TYPE, OpenShopEditorPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenBackpackCustomisePayload.TYPE, OpenBackpackCustomisePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.dungeon.network.OpenDungeonTerminalS2CPayload.TYPE, com.rpg.dungeon.network.OpenDungeonTerminalS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.network.payload.RageSyncS2CPayload.TYPE, com.rpg.network.payload.RageSyncS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.network.payload.SatchelStatusS2CPayload.TYPE, com.rpg.network.payload.SatchelStatusS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.network.payload.BloodMoonSyncPayload.TYPE, com.rpg.network.payload.BloodMoonSyncPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.network.payload.TemperatureSyncPayload.TYPE, com.rpg.network.payload.TemperatureSyncPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.treasure.network.TreasureChestOpenPayload.TYPE, com.rpg.treasure.network.TreasureChestOpenPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(com.rpg.cooking.recipe.GrillRecipeSyncPayload.TYPE, com.rpg.cooking.recipe.GrillRecipeSyncPayload.CODEC);

        // C2S
        PayloadTypeRegistry.serverboundPlay().register(com.rpg.network.payload.ToggleSatchelC2SPayload.TYPE, com.rpg.network.payload.ToggleSatchelC2SPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(com.rpg.network.payload.SatchelOffsetUpdateC2SPayload.TYPE, com.rpg.network.payload.SatchelOffsetUpdateC2SPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SwitchPresetC2SPayload.TYPE, SwitchPresetC2SPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RecoverPresetsC2SPayload.TYPE, RecoverPresetsC2SPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TriggerArtifactC2SPayload.TYPE, TriggerArtifactC2SPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExecuteDialogueActionPayload.TYPE, ExecuteDialogueActionPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestDialogueEditorPayload.TYPE, RequestDialogueEditorPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveDialogueTreePayload.TYPE, SaveDialogueTreePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DeleteDialogueTreePayload.TYPE, DeleteDialogueTreePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestDialogueListPayload.TYPE, RequestDialogueListPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveNpcEditorPayload.TYPE, SaveNpcEditorPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DeleteNpcPayload.TYPE, DeleteNpcPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SpawnNpcAtTargetPayload.TYPE, SpawnNpcAtTargetPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestNpcEditorPayload.TYPE, RequestNpcEditorPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TeleportToNpcPayload.TYPE, TeleportToNpcPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestBalancePayload.TYPE, RequestBalancePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestGraveTeleportPayload.TYPE, RequestGraveTeleportPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SwitchBlacksmithTabPayload.TYPE, SwitchBlacksmithTabPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExecuteSalvagePayload.TYPE, ExecuteSalvagePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShopBuyPayload.TYPE, ShopBuyPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShopSellPayload.TYPE, ShopSellPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShopUnlockPayload.TYPE, ShopUnlockPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestOpenShopEditorPayload.TYPE, RequestOpenShopEditorPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveShopConfigPayload.TYPE, SaveShopConfigPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenEquippedBackpackPayload.TYPE, OpenEquippedBackpackPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenEquippedSatchelPayload.TYPE, OpenEquippedSatchelPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SelectBackpackCosmeticPayload.TYPE, SelectBackpackCosmeticPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExtractFishtrapBaitPayload.TYPE, ExtractFishtrapBaitPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(com.rpg.dungeon.network.StartDungeonC2SPayload.TYPE, com.rpg.dungeon.network.StartDungeonC2SPayload.CODEC);
    }
}
