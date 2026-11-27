package com.rpg.client.render.architecture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rpg.RpgPerfection;
import com.rpg.architecture.block.BookPileBlock;
import com.rpg.architecture.block.BookPileHorizontalBlock;
import com.rpg.architecture.block.entity.BookPileBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BookPileBlockEntityRenderer implements BlockEntityRenderer<BookPileBlockEntity, BookPileRenderState> {

    public BookPileBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public BookPileRenderState createRenderState() {
        return new BookPileRenderState();
    }

    @Override
    public void extractRenderState(BookPileBlockEntity blockEntity, BookPileRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(blockEntity, state, crumblingOverlay);
        BlockState blockState = blockEntity.getBlockState();
        state.horizontal = blockState.getBlock() instanceof BookPileHorizontalBlock;
        state.facing = state.horizontal && blockState.hasProperty(BookPileHorizontalBlock.FACING)
            ? blockState.getValue(BookPileHorizontalBlock.FACING)
            : Direction.NORTH;
        state.bookCount = blockState.hasProperty(BookPileBlock.BOOKS)
            ? blockState.getValue(BookPileBlock.BOOKS)
            : 1;

        for (int i = 0; i < state.bookCount; i++) {
            state.books[i] = blockEntity.getVisualData(i);
        }
    }

    @Override
    public void submit(BookPileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        int maxBooks = Math.min(state.bookCount, 4);
        if (state.horizontal) {
            renderHorizontal(state, poseStack, collector, maxBooks);
        } else {
            renderVertical(state, poseStack, collector, maxBooks);
        }
    }

    private void renderVertical(BookPileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, int maxBooks) {
        for (int i = 0; i < maxBooks; i++) {
            BookPileBlockEntity.BookVisualData b = state.books[i];
            if (b == null) continue;

            poseStack.pushPose();
            // Center Y of book i (thickness is 4 pixels = 0.25 block, bottom of book 0 is at Y = 0.0)
            float centerY = (2.0F + i * 4.0F) / 16.0F;
            poseStack.translate(0.5F, centerY, 0.5F);

            // Subtle random yaw rotation per book
            if (b.angle != 0.0F) {
                poseStack.rotate(Axis.YP, b.angle);
            }

            // Lay the standing book flat horizontally
            poseStack.rotate(Axis.ZP, (float) (-Math.PI / 2.0));

            // Shift by unrotated book center (centered at 8, 5, 8)
            poseStack.translate(-0.5F, -0.3125F, -0.5F);

            renderBook(poseStack, collector, b, state.lightCoords);
            poseStack.popPose();
        }
    }

    private void renderHorizontal(BookPileRenderState state, PoseStack poseStack, SubmitNodeCollector collector, int maxBooks) {
        Direction dir = state.facing;
        float rotY = 180.0F - dir.toYRot();

        poseStack.pushPose();
        // Rotate around block vertical center to match facing
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.rotate(Axis.YP, (float) Math.toRadians(rotY));
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        float[] offsetsX;
        float[] leans;

        switch (maxBooks) {
            case 1 -> {
                offsetsX = new float[]{0.0F};
                leans = new float[]{0.0F};
            }
            case 2 -> {
                offsetsX = new float[]{-0.15625F, 0.15625F};
                leans = new float[]{0.0F, (float) Math.toRadians(10.0)};
            }
            case 3 -> {
                offsetsX = new float[]{-0.28125F, -0.03125F, 0.25F};
                leans = new float[]{0.0F, 0.0F, (float) Math.toRadians(10.0)};
            }
            default -> {
                offsetsX = new float[]{-0.375F, -0.125F, 0.125F, 0.36F};
                leans = new float[]{0.0F, 0.0F, 0.0F, (float) Math.toRadians(8.0)};
            }
        }

        for (int i = 0; i < maxBooks; i++) {
            BookPileBlockEntity.BookVisualData b = state.books[i];
            if (b == null) continue;

            poseStack.pushPose();
            poseStack.translate(offsetsX[i], 0.0F, 0.0F);

            if (leans[i] != 0.0F) {
                // Lean around bottom center of book (8/16, 0, 8/16)
                poseStack.translate(0.5F, 0.0F, 0.5F);
                poseStack.rotate(Axis.ZP, leans[i]);
                poseStack.translate(-0.5F, 0.0F, -0.5F);
            }

            renderBook(poseStack, collector, b, state.lightCoords);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private void renderBook(PoseStack poseStack, SubmitNodeCollector collector, BookPileBlockEntity.BookVisualData b, int light) {
        if (b == null) return;
        Identifier texture = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "textures/block/books/" + b.textureName + ".png");
        // Disable culling (false) so every face is fully visible without holes
        RenderType cutoutType = RenderTypes.entityCutout(texture, false);

        collector.submitCustomGeometry(poseStack, cutoutType, (pose, consumer) -> {
            BookModelGeometry.renderQuads(consumer, pose, light, OverlayTexture.NO_OVERLAY, b.hasRibbon);
        });

        if (b.hasGlint) {
            RenderType glintType = RenderTypes.entitySolidGlint(texture);
            collector.submitCustomGeometry(poseStack, glintType, (pose, consumer) -> {
                BookModelGeometry.renderQuads(consumer, pose, light, OverlayTexture.NO_OVERLAY, b.hasRibbon);
            });
        }
    }
}
