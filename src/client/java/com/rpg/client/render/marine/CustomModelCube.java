package com.rpg.client.render.marine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CustomModelCube extends ModelPart.Cube {

    public record UV(float u1, float v1, float u2, float v2) {}

    private final ModelPart.Polygon[] customPolygons;

    public CustomModelCube(ModelPart.Polygon[] polygons) {
        super(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 1.0F, 1.0F, Set.of());
        this.customPolygons = polygons;
    }

    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
        Matrix4f poseMatrix = pose.pose();
        Vector3f normalVec = new Vector3f();
        Vector3f posVec = new Vector3f();

        for (ModelPart.Polygon polygon : this.customPolygons) {
            Vector3f normal = pose.transformNormal(polygon.normal(), normalVec);
            for (ModelPart.Vertex vertex : polygon.vertices()) {
                poseMatrix.transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), posVec);
                consumer.addVertex(
                    posVec.x(), posVec.y(), posVec.z(),
                    color,
                    vertex.u(), vertex.v(),
                    overlay, light,
                    normal.x(), normal.y(), normal.z()
                );
            }
        }
    }

    /**
     * Creates a 3D box with custom UV mapping for each face.
     * In Minecraft entity model coordinates:
     * - +X is left, -X is right
     * - -Y is UP (sky), +Y is DOWN (ground)
     * - -Z is North (front in Blockbench), +Z is South (back in Blockbench)
     */
    public static CustomModelCube createBox(
        float minX, float minY, float minZ,
        float sizeX, float sizeY, float sizeZ,
        UV north, UV east, UV south, UV west, UV up, UV down,
        float texW, float texH
    ) {
        float maxX = minX + sizeX;
        float maxY = minY + sizeY;
        float maxZ = minZ + sizeZ;

        List<ModelPart.Polygon> list = new ArrayList<>();

        // NORTH face (z = minZ, normal = (0, 0, -1)):
        if (north != null) {
            float u1 = north.u1 / texW;
            float v1 = north.v1 / texH;
            float u2 = north.u2 / texW;
            float v2 = north.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(maxX, minY, minZ, u2, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(minX, minY, minZ, u1, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(minX, maxY, minZ, u1, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(maxX, maxY, minZ, u2, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, Direction.NORTH.getUnitVec3f()));
        }

        // SOUTH face (z = maxZ, normal = (0, 0, 1)):
        if (south != null) {
            float u1 = south.u1 / texW;
            float v1 = south.v1 / texH;
            float u2 = south.u2 / texW;
            float v2 = south.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(minX, minY, maxZ, u2, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(maxX, minY, maxZ, u1, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(maxX, maxY, maxZ, u1, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(minX, maxY, maxZ, u2, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, Direction.SOUTH.getUnitVec3f()));
        }

        // WEST face (x = minX, normal = (-1, 0, 0)):
        if (west != null) {
            float u1 = west.u1 / texW;
            float v1 = west.v1 / texH;
            float u2 = west.u2 / texW;
            float v2 = west.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(minX, minY, minZ, u2, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(minX, minY, maxZ, u1, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(minX, maxY, maxZ, u1, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(minX, maxY, minZ, u2, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, Direction.WEST.getUnitVec3f()));
        }

        // EAST face (x = maxX, normal = (1, 0, 0)):
        if (east != null) {
            float u1 = east.u1 / texW;
            float v1 = east.v1 / texH;
            float u2 = east.u2 / texW;
            float v2 = east.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(maxX, minY, maxZ, u2, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(maxX, minY, minZ, u1, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(maxX, maxY, minZ, u1, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(maxX, maxY, maxZ, u2, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, Direction.EAST.getUnitVec3f()));
        }

        // UP face (Top, y = minY, normal = (0, -1, 0)):
        if (up != null) {
            float u1 = up.u1 / texW;
            float v1 = up.v1 / texH;
            float u2 = up.u2 / texW;
            float v2 = up.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(minX, minY, minZ, u1, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(maxX, minY, minZ, u2, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(maxX, minY, maxZ, u2, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(minX, minY, maxZ, u1, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, new Vector3f(0.0F, -1.0F, 0.0F)));
        }

        // DOWN face (Bottom, y = maxY, normal = (0, 1, 0)):
        if (down != null) {
            float u1 = down.u1 / texW;
            float v1 = down.v1 / texH;
            float u2 = down.u2 / texW;
            float v2 = down.v2 / texH;
            ModelPart.Vertex v0 = new ModelPart.Vertex(maxX, maxY, minZ, u1, v1);
            ModelPart.Vertex v1_ = new ModelPart.Vertex(minX, maxY, minZ, u2, v1);
            ModelPart.Vertex v2_ = new ModelPart.Vertex(minX, maxY, maxZ, u2, v2);
            ModelPart.Vertex v3 = new ModelPart.Vertex(maxX, maxY, maxZ, u1, v2);
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, new Vector3f(0.0F, 1.0F, 0.0F)));
        }

        return new CustomModelCube(list.toArray(new ModelPart.Polygon[0]));
    }

    public static CustomModelCube createQuad(
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float x3, float y3, float z3,
        UV uv, float texW, float texH, Direction dir, boolean doubleSided
    ) {
        float u1 = uv.u1 / texW;
        float v1 = uv.v1 / texH;
        float u2 = uv.u2 / texW;
        float v2 = uv.v2 / texH;

        ModelPart.Vertex v0 = new ModelPart.Vertex(x0, y0, z0, u1, v1);
        ModelPart.Vertex v1_ = new ModelPart.Vertex(x1, y1, z1, u2, v1);
        ModelPart.Vertex v2_ = new ModelPart.Vertex(x2, y2, z2, u2, v2);
        ModelPart.Vertex v3 = new ModelPart.Vertex(x3, y3, z3, u1, v2);

        List<ModelPart.Polygon> list = new ArrayList<>();
        Vector3f normal = new Vector3f(dir.getUnitVec3f());
        list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v0, v1_, v2_, v3 }, normal));
        if (doubleSided) {
            Vector3f oppNormal = new Vector3f(dir.getOpposite().getUnitVec3f());
            list.add(new ModelPart.Polygon(new ModelPart.Vertex[] { v3, v2_, v1_, v0 }, oppNormal));
        }
        return new CustomModelCube(list.toArray(new ModelPart.Polygon[0]));
    }
}
