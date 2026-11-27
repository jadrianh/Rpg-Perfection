package com.rpg.client.render.dragullager;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.predator.dragullager.DragullagerEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class DragullagerRenderer extends MobRenderer<DragullagerEntity, DragullagerRenderState, DragullagerModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/dragullager/dragullager.png"
    );

    public DragullagerRenderer(EntityRendererProvider.Context context) {
        super(context, new DragullagerModel(context.bakeLayer(ModModelLayers.DRAGULLAGER)), 0.5F);
    }

    @Override
    public DragullagerRenderState createRenderState() {
        return new DragullagerRenderState();
    }

    @Override
    public void extractRenderState(DragullagerEntity entity, DragullagerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isAttacking = entity.getTarget() != null;
    }

    @Override
    public Identifier getTextureLocation(DragullagerRenderState state) {
        return TEXTURE;
    }
}
