package com.rpg;

import net.fabricmc.loader.api.FabricLoader;

public final class ModVersion {
    private ModVersion() {
    }

    public static String getInstalledVersion() {
        return FabricLoader.getInstance()
            .getModContainer(RpgPerfection.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("desconocida");
    }
}
