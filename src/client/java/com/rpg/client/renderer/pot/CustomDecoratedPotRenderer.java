package com.rpg.client.renderer.pot;

import com.rpg.RpgPerfection;
import com.rpg.block.GlazedDecoratedPotBlock;
import com.rpg.block.MaterialDecoratedPotBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.client.renderer.blockentity.state.DecoratedPotRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class CustomDecoratedPotRenderer extends DecoratedPotRenderer {

    public record SideSprite(RenderType renderType, TextureAtlasSprite sprite) {
        public static SideSprite create(SpriteGetter sprites, SpriteId id) {
            RenderType renderType = id.renderType(RenderTypes::entitySolid);
            TextureAtlasSprite sprite = sprites.get(id);
            return new SideSprite(renderType, sprite);
        }
    }

    private final SpriteGetter sprites;
    private final ModelPart neck;
    private final ModelPart top;
    private final ModelPart bottom;
    private final ModelPart frontSide;
    private final ModelPart backSide;
    private final ModelPart leftSide;
    private final ModelPart rightSide;
    private final Map<Identifier, SideSprite> sideCache = new HashMap<>();

    public CustomDecoratedPotRenderer(BlockEntityRendererProvider.Context context) {
        this(context.entityModelSet(), context.sprites());
    }

    public CustomDecoratedPotRenderer(SpecialModelRenderer.BakingContext context) {
        this(context.entityModelSet(), context.sprites());
    }

    public CustomDecoratedPotRenderer(EntityModelSet entityModelSet, SpriteGetter sprites) {
        super(entityModelSet, sprites);
        this.sprites = sprites;

        ModelPart base = entityModelSet.bakeLayer(ModelLayers.DECORATED_POT_BASE);
        this.neck = base.getChild("neck");
        this.top = base.getChild("top");
        this.bottom = base.getChild("bottom");

        ModelPart sides = entityModelSet.bakeLayer(ModelLayers.DECORATED_POT_SIDES);
        this.frontSide = sides.getChild("front");
        this.backSide = sides.getChild("back");
        this.leftSide = sides.getChild("left");
        this.rightSide = sides.getChild("right");
    }

    @Override
    public DecoratedPotRenderState createRenderState() {
        return new CustomDecoratedPotRenderState();
    }

    @Override
    public void extractRenderState(DecoratedPotBlockEntity entity, DecoratedPotRenderState state, float tickDelta, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
        super.extractRenderState(entity, state, tickDelta, cameraPos, crumbling);
        if (state instanceof CustomDecoratedPotRenderState customState) {
            customState.block = entity.getBlockState().getBlock();
        }
    }

    @Override
    public void submit(DecoratedPotRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        Direction direction = state.direction;
        poseStack.mulPose(modelTransformation(direction));
        if (state.wobbleProgress >= 0.0F && state.wobbleProgress <= 1.0F) {
            if (state.wobbleStyle == DecoratedPotBlockEntity.WobbleStyle.POSITIVE) {
                float g = state.wobbleProgress * ((float) Math.PI * 2.0F);
                float h = -1.5F * (Mth.cos((double) g) + 0.5F) * Mth.sin((double) (g / 2.0F));
                poseStack.rotateAround(Axis.XP.rotation(h * 0.015625F), 0.5F, 0.0F, 0.5F);
                float i = Mth.sin((double) g);
                poseStack.rotateAround(Axis.ZP.rotation(i * 0.015625F), 0.5F, 0.0F, 0.5F);
            } else {
                float f = -state.wobbleProgress * 3.0F * (float) Math.PI;
                float j = Mth.sin((double) f) * 0.125F;
                float k = 1.0F - state.wobbleProgress;
                poseStack.rotateAround(Axis.YP.rotation(j * k), 0.5F, 0.0F, 0.5F);
            }
        }

        Block block = Blocks.DECORATED_POT;
        if (state instanceof CustomDecoratedPotRenderState customState && customState.block != null) {
            block = customState.block;
        }

        renderPot(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.decorations, block, 0);
        poseStack.popPose();
    }

    public void renderPot(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, PotDecorations decorations, Block block, int color) {
        SpriteId baseSprite = getBaseSprite(block);
        RenderType baseRenderType = baseSprite.renderType(RenderTypes::entitySolid);
        TextureAtlasSprite baseTexture = this.sprites.get(baseSprite);

        collector.submitModelPart(this.neck, poseStack, baseRenderType, light, overlay, baseTexture, -1, color);
        collector.submitModelPart(this.top, poseStack, baseRenderType, light, overlay, baseTexture, -1, color);
        collector.submitModelPart(this.bottom, poseStack, baseRenderType, light, overlay, baseTexture, -1, color);

        SideSprite blankSide = getBlankSide(block);

        SideSprite front = getSideSprite(decorations.front(), blankSide);
        if (front != null) {
            collector.submitModelPart(this.frontSide, poseStack, front.renderType(), light, overlay, front.sprite(), -1, color);
        }

        SideSprite back = getSideSprite(decorations.back(), blankSide);
        if (back != null) {
            collector.submitModelPart(this.backSide, poseStack, back.renderType(), light, overlay, back.sprite(), -1, color);
        }

        SideSprite left = getSideSprite(decorations.left(), blankSide);
        if (left != null) {
            collector.submitModelPart(this.leftSide, poseStack, left.renderType(), light, overlay, left.sprite(), -1, color);
        }

        SideSprite right = getSideSprite(decorations.right(), blankSide);
        if (right != null) {
            collector.submitModelPart(this.rightSide, poseStack, right.renderType(), light, overlay, right.sprite(), -1, color);
        }
    }

    public SideSprite getSideSprite(Optional<ItemStackTemplate> face, SideSprite blankSide) {
        if (face.isPresent()) {
            Holder<DecoratedPotPattern> pattern = face.get().get(DataComponents.PROVIDES_POTTERY_PATTERN);
            if (pattern != null) {
                return this.sideCache.computeIfAbsent(pattern.value().assetId(), id -> {
                    SpriteId spriteId = Sheets.DECORATED_POT_MAPPER.apply(id);
                    return SideSprite.create(this.sprites, spriteId);
                });
            }
        }
        return blankSide;
    }

    public static SpriteId getBaseSprite(Block block) {
        if (block instanceof MaterialDecoratedPotBlock mat) {
            return Sheets.DECORATED_POT_MAPPER.apply(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, mat.getPotMaterial().getName() + "/base"));
        } else if (block instanceof GlazedDecoratedPotBlock glazed) {
            return Sheets.DECORATED_POT_MAPPER.apply(Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "glazed_terracotta/" + glazed.getColor().getSerializedName() + "/base"));
        }
        return Sheets.DECORATED_POT_BASE;
    }

    public SideSprite getBlankSide(Block block) {
        if (block instanceof MaterialDecoratedPotBlock mat) {
            Identifier id = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, mat.getPotMaterial().getName() + "/blank");
            return this.sideCache.computeIfAbsent(id, k -> SideSprite.create(this.sprites, Sheets.DECORATED_POT_MAPPER.apply(k)));
        } else if (block instanceof GlazedDecoratedPotBlock glazed) {
            Identifier id = Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "glazed_terracotta/" + glazed.getColor().getSerializedName() + "/blank");
            return this.sideCache.computeIfAbsent(id, k -> SideSprite.create(this.sprites, Sheets.DECORATED_POT_MAPPER.apply(k)));
        }
        return this.sideCache.computeIfAbsent(Identifier.withDefaultNamespace("decorated_pot_side"), k -> SideSprite.create(this.sprites, Sheets.DECORATED_POT_SIDE));
    }
}
