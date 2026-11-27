package com.rpg.client.render.architecture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class BookModelGeometry {

    private static void quad(VertexConsumer c, PoseStack.Pose p, int light, int overlay,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4,
                             float nx, float ny, float nz) {
        c.addVertex(p, x1 / 16.0F, y1 / 16.0F, z1 / 16.0F).setColor(255, 255, 255, 255).setUv(u1 / 32.0F, v1 / 16.0F).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        c.addVertex(p, x2 / 16.0F, y2 / 16.0F, z2 / 16.0F).setColor(255, 255, 255, 255).setUv(u2 / 32.0F, v2 / 16.0F).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        c.addVertex(p, x3 / 16.0F, y3 / 16.0F, z3 / 16.0F).setColor(255, 255, 255, 255).setUv(u3 / 32.0F, v3 / 16.0F).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        c.addVertex(p, x4 / 16.0F, y4 / 16.0F, z4 / 16.0F).setColor(255, 255, 255, 255).setUv(u4 / 32.0F, v4 / 16.0F).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
    }

    public static void renderQuads(VertexConsumer c, PoseStack.Pose pose, int light, int overlay, boolean hasRibbon) {
        // Element 1: Pages / Spine [6, 0, 4] to [10, 10, 11]
        // North (Spine): normal 0, 0, -1, texture pixels [8..12, 6..16]
        quad(c, pose, light, overlay,
            10.0F, 0.0F, 4.0F, 8.0F, 16.0F,
            6.0F, 0.0F, 4.0F, 12.0F, 16.0F,
            6.0F, 10.0F, 4.0F, 12.0F, 6.0F,
            10.0F, 10.0F, 4.0F, 8.0F, 6.0F,
            0.0F, 0.0F, -1.0F);

        // South (Pages edge): normal 0, 0, 1, texture pixels [21..25, 6..16]
        quad(c, pose, light, overlay,
            6.0F, 0.0F, 11.0F, 21.0F, 16.0F,
            10.0F, 0.0F, 11.0F, 25.0F, 16.0F,
            10.0F, 10.0F, 11.0F, 25.0F, 6.0F,
            6.0F, 10.0F, 11.0F, 21.0F, 6.0F,
            0.0F, 0.0F, 1.0F);

        // Element 2: Cover [6, 0, 4] to [10, 10, 12]
        // East (Cover side): normal 1, 0, 0, texture pixels [0..8, 6..16]
        quad(c, pose, light, overlay,
            10.0F, 0.0F, 12.0F, 0.0F, 16.0F,
            10.0F, 0.0F, 4.0F, 8.0F, 16.0F,
            10.0F, 10.0F, 4.0F, 8.0F, 6.0F,
            10.0F, 10.0F, 12.0F, 0.0F, 6.0F,
            1.0F, 0.0F, 0.0F);

        // West (Cover side): normal -1, 0, 0, texture pixels [12..20, 6..16]
        quad(c, pose, light, overlay,
            6.0F, 0.0F, 4.0F, 12.0F, 16.0F,
            6.0F, 0.0F, 12.0F, 20.0F, 16.0F,
            6.0F, 10.0F, 12.0F, 20.0F, 6.0F,
            6.0F, 10.0F, 4.0F, 12.0F, 6.0F,
            -1.0F, 0.0F, 0.0F);

        // Up (Top edge): normal 0, 1, 0, texture pixels [12..20, 2..6]
        quad(c, pose, light, overlay,
            6.0F, 10.0F, 12.0F, 20.0F, 6.0F,
            10.0F, 10.0F, 12.0F, 20.0F, 2.0F,
            10.0F, 10.0F, 4.0F, 12.0F, 2.0F,
            6.0F, 10.0F, 4.0F, 12.0F, 6.0F,
            0.0F, 1.0F, 0.0F);

        // Down (Bottom edge): normal 0, -1, 0, texture pixels [0..8, 2..6]
        quad(c, pose, light, overlay,
            6.0F, 0.0F, 4.0F, 8.0F, 2.0F,
            10.0F, 0.0F, 4.0F, 8.0F, 6.0F,
            10.0F, 0.0F, 12.0F, 0.0F, 6.0F,
            6.0F, 0.0F, 12.0F, 0.0F, 2.0F,
            0.0F, -1.0F, 0.0F);

        // Element 3: Lip 1 [6, 0, 11] to [7, 10, 12]
        // East (Inner): normal 1, 0, 0, texture pixels [20..21, 6..16]
        quad(c, pose, light, overlay,
            7.0F, 0.0F, 12.0F, 20.0F, 16.0F,
            7.0F, 0.0F, 11.0F, 21.0F, 16.0F,
            7.0F, 10.0F, 11.0F, 21.0F, 6.0F,
            7.0F, 10.0F, 12.0F, 20.0F, 6.0F,
            1.0F, 0.0F, 0.0F);

        // South: normal 0, 0, 1, texture pixels [21..22, 6..16]
        quad(c, pose, light, overlay,
            6.0F, 0.0F, 12.0F, 21.0F, 16.0F,
            7.0F, 0.0F, 12.0F, 22.0F, 16.0F,
            7.0F, 10.0F, 12.0F, 22.0F, 6.0F,
            6.0F, 10.0F, 12.0F, 21.0F, 6.0F,
            0.0F, 0.0F, 1.0F);

        // Element 4: Lip 2 [9, 0, 11] to [10, 10, 12]
        // South: normal 0, 0, 1, texture pixels [24..25, 6..16]
        quad(c, pose, light, overlay,
            9.0F, 0.0F, 12.0F, 24.0F, 16.0F,
            10.0F, 0.0F, 12.0F, 25.0F, 16.0F,
            10.0F, 10.0F, 12.0F, 25.0F, 6.0F,
            9.0F, 10.0F, 12.0F, 24.0F, 6.0F,
            0.0F, 0.0F, 1.0F);

        // West (Inner): normal -1, 0, 0, texture pixels [25..26, 6..16]
        quad(c, pose, light, overlay,
            9.0F, 0.0F, 11.0F, 25.0F, 16.0F,
            9.0F, 0.0F, 12.0F, 26.0F, 16.0F,
            9.0F, 10.0F, 12.0F, 26.0F, 6.0F,
            9.0F, 10.0F, 11.0F, 25.0F, 6.0F,
            -1.0F, 0.0F, 0.0F);

        // Element 5: Clasp / Ribbon [7, 4, 11] to [9, 6, 12] (only when hasRibbon)
        if (hasRibbon) {
            // South: normal 0, 0, 1, texture pixels [28..30, 3..5]
            quad(c, pose, light, overlay,
                7.0F, 4.0F, 12.0F, 28.0F, 5.0F,
                9.0F, 4.0F, 12.0F, 30.0F, 5.0F,
                9.0F, 6.0F, 12.0F, 30.0F, 3.0F,
                7.0F, 6.0F, 12.0F, 28.0F, 3.0F,
                0.0F, 0.0F, 1.0F);

            // Up: normal 0, 1, 0, texture pixels [25..27, 2..3]
            quad(c, pose, light, overlay,
                7.0F, 6.0F, 12.0F, 25.0F, 3.0F,
                9.0F, 6.0F, 12.0F, 27.0F, 3.0F,
                9.0F, 6.0F, 11.0F, 27.0F, 2.0F,
                7.0F, 6.0F, 11.0F, 25.0F, 2.0F,
                0.0F, 1.0F, 0.0F);

            // Down: normal 0, -1, 0, texture pixels [27..29, 2..3]
            quad(c, pose, light, overlay,
                7.0F, 4.0F, 11.0F, 27.0F, 2.0F,
                9.0F, 4.0F, 11.0F, 29.0F, 2.0F,
                9.0F, 4.0F, 12.0F, 29.0F, 3.0F,
                7.0F, 4.0F, 12.0F, 27.0F, 3.0F,
                0.0F, -1.0F, 0.0F);
        }
    }
}
