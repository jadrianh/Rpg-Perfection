package com.rpg.registry;

import com.rpg.RpgPerfection;
import com.rpg.blacksmith.menu.BlacksmithMenu;
import com.rpg.cooking.menu.GrillMenu;
import com.rpg.inventory.backpack.BackpackMenu;
import com.rpg.shop.menu.ShopMenu;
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

    public static final MenuType<BlacksmithMenu> BLACKSMITH_MENU = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blacksmith"),
        new MenuType<>(BlacksmithMenu::new, FeatureFlagSet.of())
    );

    public static final MenuType<ShopMenu> SHOP_MENU = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "shop"),
        new MenuType<>(ShopMenu::new, FeatureFlagSet.of())
    );

    public static final MenuType<BackpackMenu> BACKPACK_MENU = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "backpack"),
        new MenuType<>(BackpackMenu::new, FeatureFlagSet.of())
    );

    public static final MenuType<com.rpg.inventory.satchel.SatchelMenu> SATCHEL_MENU = Registry.register(
        BuiltInRegistries.MENU,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "satchel"),
        new MenuType<>(com.rpg.inventory.satchel.SatchelMenu::new, FeatureFlagSet.of())
    );

    public static void init() {
        RpgPerfection.LOGGER.info("ModMenuTypes inicializado.");
    }
}
