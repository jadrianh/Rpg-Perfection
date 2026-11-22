package com.rpg.client.renderer.pot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.joml.Vector3fc;

import java.util.Objects;
import java.util.function.Consumer;

public class CustomDecoratedPotSpecialRenderer implements SpecialModelRenderer<PotDecorations> {

    public record Unbaked(Block pot) implements SpecialModelRenderer.Unbaked<PotDecorations> {
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(inst ->
            inst.group(
                Identifier.CODEC.xmap(BuiltInRegistries.BLOCK::getValue, BuiltInRegistries.BLOCK::getKey)
                    .fieldOf("pot").forGetter(Unbaked::pot)
            ).apply(inst, Unbaked::new)
        );

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public CustomDecoratedPotSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new CustomDecoratedPotSpecialRenderer(new CustomDecoratedPotRenderer(context), this.pot);
        }
    }

    private final CustomDecoratedPotRenderer renderer;
    private final Block potBlock;

    public CustomDecoratedPotSpecialRenderer(CustomDecoratedPotRenderer renderer, Block potBlock) {
        this.renderer = renderer;
        this.potBlock = potBlock;
    }

    @Override
    public PotDecorations extractArgument(ItemStack stack) {
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
    }

    @Override
    public void submit(PotDecorations decorations, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int color) {
        this.renderer.renderPot(poseStack, collector, light, overlay, Objects.requireNonNullElse(decorations, PotDecorations.EMPTY), this.potBlock, color);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        this.renderer.getExtents(consumer);
    }
}
