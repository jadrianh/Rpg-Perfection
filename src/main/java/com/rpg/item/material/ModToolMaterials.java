package com.rpg.item.material;

import com.rpg.RpgPerfection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * Define los materiales de herramientas personalizados para RPG Perfection.
 * Cumple con las especificaciones de Data Components y registros de Minecraft 26.3.
 */
public final class ModToolMaterials {

    public static final TagKey<Item> REPAIRS_RUBY = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "repairs_ruby")
    );

    public static final ToolMaterial RUBY = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        2200,
        10.0f,
        5.0f,
        18,
        REPAIRS_RUBY
    );

    public static final TagKey<Item> REPAIRS_PRISMARINE = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "repairs_prismarine")
    );

    private ModToolMaterials() {
    }
}
