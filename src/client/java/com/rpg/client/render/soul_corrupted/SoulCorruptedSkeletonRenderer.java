package com.rpg.client.render.soul_corrupted;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class SoulCorruptedSkeletonRenderer extends SkeletonRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/soul_corrupted/soul_corrupted_skeleton.png"
    );
    private static final RenderType GLOW_TYPE = RenderTypes.eyes(TEXTURE);

    public SoulCorruptedSkeletonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new EyesLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>>(this) {
            @Override
            public RenderType renderType() {
                return GLOW_TYPE;
            }
        });
    }

    @Override
    public Identifier getTextureLocation(SkeletonRenderState state) {
        return TEXTURE;
    }
}
