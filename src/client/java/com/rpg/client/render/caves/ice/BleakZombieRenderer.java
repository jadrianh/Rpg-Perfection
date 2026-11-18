package com.rpg.client.render.caves.ice;

import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BleakZombieRenderer extends ZombieRenderer {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/caves/ice/bleak_zombie.png"
    );

    public BleakZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.addLayer(new BleakZombieOuterLayer(this, context.getModelSet()));
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
}
