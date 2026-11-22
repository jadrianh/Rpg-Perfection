package com.rpg.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class StructureVaultMigrator {

    public static void main(String[] args) throws IOException {
        String targetFolder = args.length > 0 ? args[0] : "strongholds";
        Path structureDir = Paths.get("src/main/resources/data/" + targetFolder + "/structure");
        if (!Files.exists(structureDir)) {
            structureDir = Paths.get("rpg-perfection/src/main/resources/data/" + targetFolder + "/structure");
        }

        if (!Files.exists(structureDir)) {
            System.err.println("Structure directory not found at: " + structureDir.toAbsolutePath());
            return;
        }

        System.out.println("Scanning structure directory: " + structureDir.toAbsolutePath());
        int updatedFiles = 0;
        int totalVaults = 0;

        try (Stream<Path> stream = Files.walk(structureDir)) {
            for (Path path : (Iterable<Path>) stream.filter(p -> p.toString().endsWith(".nbt"))::iterator) {
                boolean fileModified = false;
                CompoundTag root = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
                ListTag blocks = root.getListOrEmpty("blocks");

                for (int i = 0; i < blocks.size(); i++) {
                    CompoundTag block = blocks.getCompoundOrEmpty(i);
                    if (block.contains("nbt")) {
                        CompoundTag blockNbt = block.getCompoundOrEmpty("nbt");
                        if ("minecraft:vault".equals(blockNbt.getStringOr("id", ""))) {
                            totalVaults++;
                            CompoundTag config = blockNbt.getCompoundOrEmpty("config");
                            if (config.contains("key_item")) {
                                CompoundTag keyItem = config.getCompoundOrEmpty("key_item");
                                String currentId = keyItem.getStringOr("id", "");
                                CompoundTag components = keyItem.getCompoundOrEmpty("components");
                                String itemName = components.getStringOr("minecraft:item_name", "");

                                if (itemName.contains("Mansion")) {
                                    keyItem.putString("id", "rpg-perfection:mansion_key");
                                    keyItem.putInt("count", 1);
                                    keyItem.remove("components");
                                    fileModified = true;
                                    System.out.println("  [" + path.getFileName() + "] Updated vault to rpg-perfection:mansion_key");
                                } else if (itemName.contains("Ravager")) {
                                    keyItem.putString("id", "rpg-perfection:ravager_key");
                                    keyItem.putInt("count", 1);
                                    keyItem.remove("components");
                                    fileModified = true;
                                    System.out.println("  [" + path.getFileName() + "] Updated vault to rpg-perfection:ravager_key");
                                } else if (itemName.contains("Dragon") || currentId.contains("ominous_trial_key")) {
                                    keyItem.putString("id", "rpg-perfection:dragon_key");
                                    keyItem.putInt("count", 1);
                                    keyItem.remove("components");
                                    fileModified = true;
                                    System.out.println("  [" + path.getFileName() + "] Updated vault to rpg-perfection:dragon_key");
                                } else if (itemName.contains("Stronghold") || currentId.contains("trial_key")) {
                                    keyItem.putString("id", "rpg-perfection:stronghold_key");
                                    keyItem.putInt("count", 1);
                                    keyItem.remove("components");
                                    fileModified = true;
                                    System.out.println("  [" + path.getFileName() + "] Updated vault to rpg-perfection:stronghold_key");
                                }
                            }
                        }
                    }
                }

                if (fileModified) {
                    NbtIo.writeCompressed(root, path);
                    updatedFiles++;
                }
            }
        }

        System.out.println("Migration complete for " + targetFolder + "!");
        System.out.println("Total vaults processed: " + totalVaults);
        System.out.println("Total files updated: " + updatedFiles);
    }
}
