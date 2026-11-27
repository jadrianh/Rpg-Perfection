package com.rpg.client.render.treasure;

import com.rpg.RpgPerfection;
import com.rpg.treasure.TreasureChestVariant;
import com.rpg.treasure.block.TreasureChestBlock;
import com.rpg.treasure.block.entity.TreasureChestBlockEntity;
import mod.azure.azurelib.render.block.AzBlockEntityRenderer;
import mod.azure.azurelib.render.block.AzBlockEntityRendererConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.Identifier;

/**
 * Renderizador AzureLib 4.1.1 para el cofre de tesoro con selección dinámica de textura por variante y escala 0.73F.
 */
@Environment(EnvType.CLIENT)
public class TreasureChestRenderer extends AzBlockEntityRenderer<TreasureChestBlockEntity> {

    private static final double CENTERING_OFFSET = (1.0D - TreasureChestBlock.MODEL_SCALE)
        / (2.0D * TreasureChestBlock.MODEL_SCALE);

    public static final Identifier GEO = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "geo/block/treasure_chest.geo.json"
    );

    public TreasureChestRenderer(BlockEntityRendererProvider.Context context) {
        super(
            AzBlockEntityRendererConfig.<TreasureChestBlockEntity>builder(
                be -> GEO,
                TreasureChestRenderer::getTextureForBlockEntity
            )
                .setAnimatorProvider(TreasureChestAnimator::new)
                .setScale(TreasureChestBlock.MODEL_SCALE)
                .setPrerenderEntry(renderContext -> {
                    renderContext.poseStack().translate(CENTERING_OFFSET, 0.0D, CENTERING_OFFSET);
                    return renderContext;
                })
                .build()
        );
    }

    private static Identifier getTextureForBlockEntity(TreasureChestBlockEntity blockEntity) {
        if (blockEntity.getBlockState().hasProperty(TreasureChestBlock.VARIANT)) {
            return blockEntity.getBlockState().getValue(TreasureChestBlock.VARIANT).getTextureLocation();
        }
        return TreasureChestVariant.WOODEN.getTextureLocation();
    }
}
