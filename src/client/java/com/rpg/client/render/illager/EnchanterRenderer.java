package com.rpg.client.render.illager;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.client.render.tiger.ModModelLayers;
import com.rpg.entity.illager.EnchanterEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class EnchanterRenderer extends MobRenderer<EnchanterEntity, EnchanterRenderState, EnchanterModel> {

    private static final Identifier ENCHANTER_LOCATION = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/illager/enchanter.png"
    );
    private static final Identifier BEAM_LOCATION = Identifier.withDefaultNamespace(
        "textures/entity/guardian/guardian_beam.png"
    );
    private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityCutout(BEAM_LOCATION);

    public EnchanterRenderer(EntityRendererProvider.Context context) {
        super(context, new EnchanterModel(context.bakeLayer(ModModelLayers.ENCHANTER)), 0.5F);
    }

    @Override
    public boolean shouldRender(EnchanterEntity entity, Frustum frustum, double camX, double camY, double camZ, float partialTicks) {
        if (super.shouldRender(entity, frustum, camX, camY, camZ, partialTicks)) {
            return true;
        }
        LivingEntity target = entity.getEnchantedTarget();
        if (target != null) {
            Vec3 start = entity.getEyePosition(partialTicks);
            Vec3 end = target.getEyePosition(partialTicks);
            return frustum.isVisible(new AABB(start.x, start.y, start.z, end.x, end.y, end.z));
        }
        return false;
    }

    @Override
    public EnchanterRenderState createRenderState() {
        return new EnchanterRenderState();
    }

    @Override
    public void extractRenderState(EnchanterEntity entity, EnchanterRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.isCasting = entity.isCasting();
        state.castingAnimationState.copyFrom(entity.castingAnimationState);
        state.generalAnimationState.copyFrom(entity.generalAnimationState);
        state.eyePosition = entity.getEyePosition(partialTicks);

        LivingEntity target = entity.getEnchantedTarget();
        if (target != null && target.isAlive()) {
            state.attackScale = 1.0F;
            state.attackTime = (float) entity.tickCount + partialTicks;
            state.attackTargetPosition = target.getPosition(partialTicks).add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        } else {
            state.attackTargetPosition = null;
        }
    }

    @Override
    public Identifier getTextureLocation(EnchanterRenderState state) {
        return ENCHANTER_LOCATION;
    }

    @Override
    public void submit(EnchanterRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);

        Vec3 targetPos = state.attackTargetPosition;
        if (targetPos != null) {
            float animTime = (state.attackTime * 0.5F) % 1.0F;
            poseStack.pushPose();
            poseStack.translate(0.0F, state.eyeHeight - 0.15F, 0.0F);
            Vec3 diff = targetPos.subtract(state.eyePosition);
            renderEnchantBeam(poseStack, collector, diff, state.attackTime, state.attackScale, animTime);
            poseStack.popPose();
        }
    }

    private static void renderEnchantBeam(PoseStack poseStack, SubmitNodeCollector collector, Vec3 diff, float attackTime, float attackScale, float animTime) {
        float length = (float) (diff.length() + 1.0D);
        Vec3 norm = diff.normalize();
        float pitch = (float) Math.acos(norm.y);
        float yaw = (float) (Math.PI / 2.0D - Math.atan2(norm.z, norm.x));

        poseStack.rotateDegrees(Axis.YP, yaw * 57.295776F);
        poseStack.rotateDegrees(Axis.XP, pitch * 57.295776F);

        float animRot = attackTime * 0.05F * -1.5F;
        // Pure electric radiant magenta (Red 255, Green 0..10, Blue 255)
        int red = 255;
        int green = (int) (Mth.sin(attackTime * 0.25F) * 4.0F + 4.0F);
        int blue = 245 + (int) (Mth.cos(attackTime * 0.25F) * 10.0F);

        int coreRed = 255;
        int coreGreen = 55;
        int coreBlue = 255;

        float fCos0 = Mth.cos(animRot + 2.3561945F) * 0.282F;
        float fSin0 = Mth.sin(animRot + 2.3561945F) * 0.282F;
        float fCos1 = Mth.cos(animRot + 0.7853982F) * 0.282F;
        float fSin1 = Mth.sin(animRot + 0.7853982F) * 0.282F;
        float fCos2 = Mth.cos(animRot + 3.926991F) * 0.282F;
        float fSin2 = Mth.sin(animRot + 3.926991F) * 0.282F;
        float fCos3 = Mth.cos(animRot + 5.4977875F) * 0.282F;
        float fSin3 = Mth.sin(animRot + 5.4977875F) * 0.282F;

        float cCos0 = Mth.cos(animRot + (float) Math.PI) * 0.2F;
        float cSin0 = Mth.sin(animRot + (float) Math.PI) * 0.2F;
        float cCos1 = Mth.cos(animRot + 0.0F) * 0.2F;
        float cSin1 = Mth.sin(animRot + 0.0F) * 0.2F;
        float cCos2 = Mth.cos(animRot + 1.5707964F) * 0.2F;
        float cSin2 = Mth.sin(animRot + 1.5707964F) * 0.2F;
        float cCos3 = Mth.cos(animRot + 4.712389F) * 0.2F;
        float cSin3 = Mth.sin(animRot + 4.712389F) * 0.2F;

        float v0 = -1.0F + animTime;
        float v1 = v0 + length * 2.5F;

        collector.submitCustomGeometry(poseStack, BEAM_RENDER_TYPE, (pose, consumer) -> {
            // Side 1 (Electric magenta outer beam)
            vertex(consumer, pose, cCos0, length, cSin0, red, green, blue, 0.4999F, v0);
            vertex(consumer, pose, cCos0, 0.0F, cSin0, red, green, blue, 0.4999F, v1);
            vertex(consumer, pose, cCos1, 0.0F, cSin1, red, green, blue, 0.0F, v1);
            vertex(consumer, pose, cCos1, length, cSin1, red, green, blue, 0.0F, v0);

            // Side 2 (Electric magenta outer beam)
            vertex(consumer, pose, cCos2, length, cSin2, red, green, blue, 0.4999F, v0);
            vertex(consumer, pose, cCos2, 0.0F, cSin2, red, green, blue, 0.4999F, v1);
            vertex(consumer, pose, cCos3, 0.0F, cSin3, red, green, blue, 0.0F, v1);
            vertex(consumer, pose, cCos3, length, cSin3, red, green, blue, 0.0F, v0);

            // Cross quad (Luminous inner core)
            float uvOffset = (Mth.floor(attackTime) % 2 == 0) ? 0.5F : 0.0F;
            vertex(consumer, pose, fCos0, length, fSin0, coreRed, coreGreen, coreBlue, 0.5F, uvOffset + 0.5F);
            vertex(consumer, pose, fCos1, length, fSin1, coreRed, coreGreen, coreBlue, 1.0F, uvOffset + 0.5F);
            vertex(consumer, pose, fCos2, length, fSin2, coreRed, coreGreen, coreBlue, 1.0F, uvOffset);
            vertex(consumer, pose, fCos3, length, fSin3, coreRed, coreGreen, coreBlue, 0.5F, uvOffset);
        });
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, int r, int g, int b, float u, float v) {
        consumer.addVertex(pose, x, y, z)
            .setColor(r, g, b, 255)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(15728880)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
