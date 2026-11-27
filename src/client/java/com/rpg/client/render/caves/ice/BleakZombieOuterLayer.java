package com.rpg.client.render.caves.ice;

import com.mojang.blaze3d.vertex.PoseStack;
import com.rpg.RpgPerfection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.zombie.BabyDrownedModel;
import net.minecraft.client.model.monster.zombie.DrownedModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class BleakZombieOuterLayer extends RenderLayer<ZombieRenderState, ZombieModel<ZombieRenderState>> {

    private static final Identifier OUTER_LAYER_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/caves/ice/bleak_zombie_outer_layer.png"
    );

    private final DrownedModel model;
    private final DrownedModel babyModel;

    public BleakZombieOuterLayer(RenderLayerParent<ZombieRenderState, ZombieModel<ZombieRenderState>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new DrownedModel(modelSet.bakeLayer(ModelLayers.DROWNED_OUTER_LAYER));
        this.babyModel = new BabyDrownedModel(modelSet.bakeLayer(ModelLayers.DROWNED_BABY_OUTER_LAYER));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, ZombieRenderState state, float yRot, float xRot) {
        DrownedModel currentModel = state.isBaby ? this.babyModel : this.model;
        coloredCutoutModelCopyLayerRender(currentModel, OUTER_LAYER_TEXTURE, poseStack, submitNodeCollector, light, state, -1, 1);
    }
}
