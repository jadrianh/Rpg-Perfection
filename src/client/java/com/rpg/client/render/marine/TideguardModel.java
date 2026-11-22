package com.rpg.client.render.marine;

import static com.rpg.client.render.marine.CustomModelCube.UV;
import static com.rpg.client.render.marine.CustomModelCube.createBox;
import static com.rpg.client.render.marine.CustomModelCube.createQuad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class TideguardModel extends EntityModel<TideguardRenderState> {

    public final ModelPart body;
    public final ModelPart head;
    public final ModelPart torso;
    public final ModelPart lowerSwirl;
    public final ModelPart shield1;
    public final ModelPart shield2;
    public final ModelPart shield3;
    public final ModelPart shield4;

    public TideguardModel() {
        this(createCustomRoot());
    }

    public TideguardModel(ModelPart root) {
        super(root.hasChild("root") ? root.getChild("root") : root);
        ModelPart r = root.hasChild("root") ? root.getChild("root") : root;
        this.body = r.hasChild("body") ? r.getChild("body") : r;
        this.head = this.body.hasChild("head") ? this.body.getChild("head") : this.body;
        this.torso = this.body.hasChild("torso") ? this.body.getChild("torso") : this.body;
        this.lowerSwirl = this.body.hasChild("lower_swirl") ? this.body.getChild("lower_swirl") : this.body;
        this.shield1 = this.body.hasChild("shield1") ? this.body.getChild("shield1") : this.body;
        this.shield2 = this.body.hasChild("shield2") ? this.body.getChild("shield2") : this.body;
        this.shield3 = this.body.hasChild("shield3") ? this.body.getChild("shield3") : this.body;
        this.shield4 = this.body.hasChild("shield4") ? this.body.getChild("shield4") : this.body;
    }

    private static ModelPart createCustomRoot() {
        float tw = 16.0F;
        float th = 16.0F;

        // --- Head Cubes ---
        List<ModelPart.Cube> headCubes = new ArrayList<>();

        // Cabeza: [4, 20, 4] a [12, 28, 12]
        headCubes.add(createBox(
            -4.0F, -28.0F, -4.0F,
            8.0F, 8.0F, 8.0F,
            new UV(2.0F, 2.0F, 4.0F, 4.0F),
            new UV(0.0F, 2.0F, 2.0F, 4.0F),
            new UV(6.0F, 2.0F, 8.0F, 4.0F),
            new UV(4.0F, 2.0F, 6.0F, 4.0F),
            new UV(4.0F, 2.0F, 2.0F, 0.0F),
            new UV(6.0F, 0.0F, 4.0F, 2.0F),
            tw, th
        ));

        // Cuerno / Cresta superior: [7, 28, 4] a [9, 30, 6]
        headCubes.add(createBox(
            -1.0F, -30.0F, -4.0F,
            2.0F, 2.0F, 2.0F,
            new UV(14.5F, 8.25F, 15.0F, 8.75F),
            new UV(14.0F, 8.25F, 14.5F, 8.75F),
            new UV(15.5F, 8.25F, 16.0F, 8.75F),
            new UV(15.0F, 8.25F, 15.5F, 8.75F),
            new UV(15.0F, 8.25F, 14.5F, 7.75F),
            new UV(15.5F, 7.75F, 15.0F, 8.25F),
            tw, th
        ));

        // Capa de energía marina alrededor de la cabeza: [3.7, 19.7, 3.7] a [12.3, 28.3, 12.3]
        headCubes.add(createBox(
            -4.3F, -28.3F, -4.3F,
            8.6F, 8.6F, 8.6F,
            new UV(10.0F, 2.0F, 12.0F, 4.0F),
            new UV(8.0F, 2.0F, 10.0F, 4.0F),
            new UV(14.0F, 2.0F, 16.0F, 4.0F),
            new UV(12.0F, 2.0F, 14.0F, 4.0F),
            new UV(12.0F, 2.0F, 10.0F, 0.0F),
            new UV(14.0F, 0.0F, 12.0F, 2.0F),
            tw, th
        ));

        ModelPart headPart = new ModelPart(headCubes, Map.of());
        headPart.setPos(0.0F, 0.0F, 0.0F);

        // --- Torso / Cuerpo ---
        List<ModelPart.Cube> torsoCubes = new ArrayList<>();
        // Torso: [4, 13, 4] a [12, 19, 12] rotado 45 deg Y
        torsoCubes.add(createBox(
            -4.0F, -19.0F, -4.0F,
            8.0F, 6.0F, 8.0F,
            new UV(10.0F, 6.25F, 12.0F, 7.75F),
            new UV(8.0F, 6.25F, 10.0F, 7.75F),
            new UV(14.0F, 6.25F, 16.0F, 7.75F),
            new UV(12.0F, 6.25F, 14.0F, 7.75F),
            new UV(12.0F, 6.25F, 10.0F, 4.25F),
            new UV(14.0F, 4.25F, 12.0F, 6.25F),
            tw, th
        ));
        ModelPart torsoPart = new ModelPart(torsoCubes, Map.of());
        torsoPart.setPos(0.0F, 0.0F, 0.0F);
        torsoPart.yRot = 0.785398F; // 45 deg

        // --- Espiral inferior (Seagrass Swirl) ---
        List<ModelPart.Cube> swirlCubes = new ArrayList<>();
        // Seagrass está en (3..13, 48..59) de la textura 64x64
        UV swirlUV = new UV(3.0F, 48.0F, 13.0F, 59.0F);
        swirlCubes.add(createQuad(-5.0F, -13.0F, 0.0F, 5.0F, -13.0F, 0.0F, 5.0F, -2.0F, 0.0F, -5.0F, -2.0F, 0.0F, swirlUV, 64.0F, 64.0F, Direction.NORTH, true));
        swirlCubes.add(createQuad(0.0F, -13.0F, -5.0F, 0.0F, -13.0F, 5.0F, 0.0F, -2.0F, 5.0F, 0.0F, -2.0F, -5.0F, swirlUV, 64.0F, 64.0F, Direction.WEST, true));
        ModelPart swirlPart = new ModelPart(swirlCubes, Map.of());
        swirlPart.setPos(0.0F, 0.0F, 0.0F);

        // --- 4 Escudos orbitales de Tideguard ---
        ModelPart s1 = makeShield(tw, th);
        ModelPart s2 = makeShield(tw, th);
        ModelPart s3 = makeShield(tw, th);
        ModelPart s4 = makeShield(tw, th);

        Map<String, ModelPart> bodyChildren = new HashMap<>();
        bodyChildren.put("head", headPart);
        bodyChildren.put("torso", torsoPart);
        bodyChildren.put("lower_swirl", swirlPart);
        bodyChildren.put("shield1", s1);
        bodyChildren.put("shield2", s2);
        bodyChildren.put("shield3", s3);
        bodyChildren.put("shield4", s4);

        ModelPart bodyPart = new ModelPart(List.of(), bodyChildren);
        bodyPart.setPos(0.0F, 0.0F, 0.0F);

        ModelPart rootPart = new ModelPart(List.of(), Map.of("body", bodyPart));
        rootPart.setInitialPose(PartPose.offset(0.0F, 24.0F, 0.0F));
        rootPart.resetPose();
        return rootPart;
    }

    private static ModelPart makeShield(float tw, float th) {
        List<ModelPart.Cube> cubes = List.of(createBox(
            -4.0F, -8.0F, -1.0F,
            8.0F, 16.0F, 2.0F,
            new UV(3.0F, 4.5F, 5.0F, 8.5F),
            new UV(2.5F, 4.5F, 3.0F, 8.5F),
            new UV(0.5F, 4.5F, 2.5F, 8.5F),
            new UV(0.0F, 4.5F, 0.5F, 8.5F),
            new UV(2.5F, 4.5F, 0.5F, 4.0F),
            new UV(4.5F, 4.0F, 2.5F, 4.5F),
            tw, th
        ));
        return new ModelPart(cubes, Map.of());
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(TideguardRenderState state) {
        super.setupAnim(state);
        this.root.resetPose();

        // Flotación y levitación marina
        this.body.y = Mth.sin(state.ageInTicks * 0.08F) * 2.0F;

        // Rotación de espiral marina inferior y torso
        this.lowerSwirl.yRot = state.ageInTicks * 0.06F;
        this.torso.yRot = 0.785398F - state.ageInTicks * 0.03F;

        // Visibilidad y órbita de los 4 escudos
        this.shield1.visible = state.shields >= 1;
        this.shield2.visible = state.shields >= 2;
        this.shield3.visible = state.shields >= 3;
        this.shield4.visible = state.shields >= 4;

        float baseRot = state.ageInTicks * 0.06F;
        float radius = 15.0F;
        float height = -15.0F + Mth.sin(state.ageInTicks * 0.1F) * 1.5F;

        if (this.shield1.visible) {
            this.shield1.x = Mth.cos(baseRot) * radius;
            this.shield1.z = Mth.sin(baseRot) * radius;
            this.shield1.y = height;
            this.shield1.yRot = -baseRot + ((float) Math.PI / 2.0F);
        }

        if (this.shield2.visible) {
            float rot = baseRot + ((float) Math.PI / 2.0F);
            this.shield2.x = Mth.cos(rot) * radius;
            this.shield2.z = Mth.sin(rot) * radius;
            this.shield2.y = height;
            this.shield2.yRot = -rot + ((float) Math.PI / 2.0F);
        }

        if (this.shield3.visible) {
            float rot = baseRot + (float) Math.PI;
            this.shield3.x = Mth.cos(rot) * radius;
            this.shield3.z = Mth.sin(rot) * radius;
            this.shield3.y = height;
            this.shield3.yRot = -rot + ((float) Math.PI / 2.0F);
        }

        if (this.shield4.visible) {
            float rot = baseRot + ((float) Math.PI * 1.5F);
            this.shield4.x = Mth.cos(rot) * radius;
            this.shield4.z = Mth.sin(rot) * radius;
            this.shield4.y = height;
            this.shield4.yRot = -rot + ((float) Math.PI / 2.0F);
        }
    }
}
