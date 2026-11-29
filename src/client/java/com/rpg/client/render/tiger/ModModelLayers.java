package com.rpg.client.render.tiger;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class ModModelLayers {
    public static final ModelLayerLocation TIGER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tiger"),
        "main"
    );

    public static final ModelLayerLocation GRIZZLY_BEAR = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grizzly_bear"),
        "main"
    );

    public static final ModelLayerLocation CROCODILE = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crocodile"),
        "main"
    );

    public static final ModelLayerLocation ENCHANTER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "enchanter"),
        "main"
    );

    public static final ModelLayerLocation ICEOLOGER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "iceologer"),
        "main"
    );

    public static final ModelLayerLocation ICE_CHUNK = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "ice_chunk"),
        "main"
    );

    public static final ModelLayerLocation TREASURE_BALLOON = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "treasure_balloon"),
        "main"
    );

    public static final ModelLayerLocation WEREWOLF = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "werewolf"),
        "main"
    );

    public static final ModelLayerLocation DRAGULLAGER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "dragullager"),
        "main"
    );

    // --- Prisma Craft Marine Mobs ---
    public static final ModelLayerLocation CRAB = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "crab"),
        "main"
    );

    public static final ModelLayerLocation JELLYFISH = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "jellyfish"),
        "main"
    );

    public static final ModelLayerLocation TIDEGUARD = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "tideguard"),
        "main"
    );

    public static final ModelLayerLocation ZOMBEE = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "zombee"),
        "main"
    );

    public static final ModelLayerLocation RAT = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "rat"),
        "main"
    );

    public static final ModelLayerLocation DEEPER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "deeper"),
        "main"
    );

    public static final ModelLayerLocation EVENDEEPER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "evendeeper"),
        "main"
    );

    public static final ModelLayerLocation SNOWY_CREEPER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "snowy_creeper"),
        "main"
    );

    public static final ModelLayerLocation DESERT_CREEPER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "desert_creeper"),
        "main"
    );

    public static final ModelLayerLocation WANDERING_EYE = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "wandering_eye"),
        "main"
    );
}
