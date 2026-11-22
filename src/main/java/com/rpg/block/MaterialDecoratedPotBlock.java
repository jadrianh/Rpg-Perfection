package com.rpg.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public class MaterialDecoratedPotBlock extends DecoratedPotBlock {

    public enum Material {
        NETHER_BRICK("nether_brick"),
        PRISMARINE("prismarine"),
        RESIN_BRICK("resin_brick");

        private final String name;

        Material(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }

    private final Material potMaterial;

    public MaterialDecoratedPotBlock(Material material, BlockBehaviour.Properties properties) {
        super(properties);
        this.potMaterial = material;
    }

    public Material getPotMaterial() {
        return this.potMaterial;
    }

    public Item getDefaultMaterialItem() {
        return switch (this.potMaterial) {
            case NETHER_BRICK -> Items.NETHER_BRICK;
            case PRISMARINE -> Items.PRISMARINE_SHARD;
            case RESIN_BRICK -> Items.RESIN_BRICK;
        };
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof DecoratedPotBlockEntity pot && state.getValue(CRACKED)) {
            PotDecorations decorations = pot.getDecorations();
            if (decorations.equals(PotDecorations.EMPTY)) {
                Item defaultItem = getDefaultMaterialItem();
                builder.withDynamicDrop(SHERDS_DYNAMIC_DROP_ID, consumer -> {
                    for (int i = 0; i < 4; i++) {
                        consumer.accept(new ItemStack(defaultItem));
                    }
                });
            }
        }
        return super.getDrops(state, builder);
    }
}
