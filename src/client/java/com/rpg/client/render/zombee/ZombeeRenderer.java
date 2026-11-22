package com.rpg.client.render.zombee;

import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.zombie.ZombeeEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class ZombeeRenderer extends MobRenderer<ZombeeEntity, ZombeeRenderState, ZombeeModel> {
    private static final Identifier TEXTURE_HELMET = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/zombee/zombee.png"
    );
    private static final Identifier TEXTURE_NO_HELMET = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/zombee/zombee_no_helmet.png"
    );

    public ZombeeRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombeeModel(context.bakeLayer(ModModelLayers.ZOMBEE)), 0.5F);
    }

    @Override
    public ZombeeRenderState createRenderState() {
        return new ZombeeRenderState();
    }

    @Override
    public void extractRenderState(ZombeeEntity entity, ZombeeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.hasHiveHelmet = entity.hasHiveHelmet();
        state.ageInTicks = entity.tickCount + partialTicks;
    }

    @Override
    public Identifier getTextureLocation(ZombeeRenderState state) {
        return state.hasHiveHelmet ? TEXTURE_HELMET : TEXTURE_NO_HELMET;
    }
}
