package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.cooking.menu.GrillMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static final MenuType<GrillMenu> GRILL_MENU = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill"),
        new MenuType<>(GrillMenu::new, FeatureFlagSet.of())
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModMenuTypes inicializado.");
    }
}
