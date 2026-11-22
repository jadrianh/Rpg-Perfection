package com.rpg.client.render.marine;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.marine.JellyfishEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class JellyfishRenderer extends MobRenderer<JellyfishEntity, JellyfishRenderState, JellyfishModel> {

    private static final Identifier[] TEXTURES = new Identifier[] {
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jellyfish/jellyfish_0.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jellyfish/jellyfish_1.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jellyfish/jellyfish_2.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jellyfish/jellyfish_3.png"),
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/entity/jellyfish/jellyfish_4.png")
    };

    public JellyfishRenderer(EntityRendererProvider.Context context) {
        super(context, new JellyfishModel(), 0.35F);
    }

    @Override
    public JellyfishRenderState createRenderState() {
        return new JellyfishRenderState();
    }

    @Override
    public void extractRenderState(JellyfishEntity entity, JellyfishRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.entityId = entity.getId();
        state.variant = entity.getVariant();
    }

    @Override
    public Identifier getTextureLocation(JellyfishRenderState state) {
        int v = Math.max(0, Math.min(TEXTURES.length - 1, state.variant));
        return TEXTURES[v];
    }

    @Override
    protected net.minecraft.client.renderer.rendertype.RenderType getRenderType(JellyfishRenderState state, boolean bodyVisible, boolean translucent, boolean appearsGlowing) {
        return net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(this.getTextureLocation(state));
    }
}
