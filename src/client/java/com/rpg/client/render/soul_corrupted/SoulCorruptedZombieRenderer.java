package com.rpg.client.render.soul_corrupted;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class SoulCorruptedZombieRenderer extends ZombieRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/soul_corrupted/soul_corrupted_zombie.png"
    );
    private static final RenderType GLOW_TYPE = RenderTypes.eyes(TEXTURE);

    public SoulCorruptedZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new EyesLayer<ZombieRenderState, ZombieModel<ZombieRenderState>>(this) {
            @Override
            public RenderType renderType() {
                return GLOW_TYPE;
            }
        });
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
}
