package com.rpg.registry;

import com.rpg.RpgPerfection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;

public class ModDecoratedPotPatterns {

    // --- Nether Brick Patterns (18) ---
    public static final ResourceKey<DecoratedPotPattern> ARMOR = key("armor");
    public static final ResourceKey<DecoratedPotPattern> BEAST = key("beast");
    public static final ResourceKey<DecoratedPotPattern> CORE = key("core");
    public static final ResourceKey<DecoratedPotPattern> CROP = key("crop");
    public static final ResourceKey<DecoratedPotPattern> DETECTION = key("detection");
    public static final ResourceKey<DecoratedPotPattern> ESCAPE = key("escape");
    public static final ResourceKey<DecoratedPotPattern> FLAME = key("flame");
    public static final ResourceKey<DecoratedPotPattern> HORROR = key("horror");
    public static final ResourceKey<DecoratedPotPattern> HUNTER = key("hunter");
    public static final ResourceKey<DecoratedPotPattern> MOLTEN = key("molten");
    public static final ResourceKey<DecoratedPotPattern> MOUNT = key("mount");
    public static final ResourceKey<DecoratedPotPattern> PORTAL = key("portal");
    public static final ResourceKey<DecoratedPotPattern> RANGER = key("ranger");
    public static final ResourceKey<DecoratedPotPattern> RICHES = key("riches");
    public static final ResourceKey<DecoratedPotPattern> SORROW = key("sorrow");
    public static final ResourceKey<DecoratedPotPattern> SPIRIT = key("spirit");
    public static final ResourceKey<DecoratedPotPattern> STAR = key("star");
    public static final ResourceKey<DecoratedPotPattern> SWIRL = key("swirl");

    // --- Prismarine Patterns (10) ---
    public static final ResourceKey<DecoratedPotPattern> ARTIFACT = key("artifact");
    public static final ResourceKey<DecoratedPotPattern> CATCH = key("catch");
    public static final ResourceKey<DecoratedPotPattern> IDOL = key("idol");
    public static final ResourceKey<DecoratedPotPattern> INK = key("ink");
    public static final ResourceKey<DecoratedPotPattern> PICKLE = key("pickle");
    public static final ResourceKey<DecoratedPotPattern> PROTECTOR = key("protector");
    public static final ResourceKey<DecoratedPotPattern> REEF = key("reef");
    public static final ResourceKey<DecoratedPotPattern> SHELL = key("shell");
    public static final ResourceKey<DecoratedPotPattern> TURTLE = key("turtle");
    public static final ResourceKey<DecoratedPotPattern> VOYAGER = key("voyager");

    // --- Resin Brick Patterns (8) ---
    public static final ResourceKey<DecoratedPotPattern> AWAKEN = key("awaken");
    public static final ResourceKey<DecoratedPotPattern> BLIGHT = key("blight");
    public static final ResourceKey<DecoratedPotPattern> LINK = key("link");
    public static final ResourceKey<DecoratedPotPattern> MOON = key("moon");
    public static final ResourceKey<DecoratedPotPattern> SHADE = key("shade");
    public static final ResourceKey<DecoratedPotPattern> SLUMBER = key("slumber");
    public static final ResourceKey<DecoratedPotPattern> STARE = key("stare");
    public static final ResourceKey<DecoratedPotPattern> WATCHER = key("watcher");

    private static ResourceKey<DecoratedPotPattern> key(String name) {
        return ResourceKey.create(Registries.DECORATED_POT_PATTERN, Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, name));
    }

    public static void init() {
        RpgPerfection.LOGGER.info("ModDecoratedPotPatterns inicializado: 36 patrones registrados.");
    }
}
