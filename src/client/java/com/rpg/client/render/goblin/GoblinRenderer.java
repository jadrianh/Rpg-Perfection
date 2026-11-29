package com.rpg.client.render.goblin;

import com.rpg.RpgPerfection;
import com.rpg.entity.goblin.AbstractGoblinEntity;
import com.rpg.entity.goblin.GoblinEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;

/** Renderer vanilla de las cuatro variantes goblin (modelos y animaciones originales). */
@Environment(EnvType.CLIENT)
public class GoblinRenderer<T extends AbstractGoblinEntity>
    extends MobRenderer<T, GoblinRenderState, GoblinModel> {

    private static final Identifier GOBLIN_SKIN_1 = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/goblin/goblin_1.png"
    );
    private static final Identifier GOBLIN_SKIN_2 = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID, "textures/entity/goblin/goblin_2.png"
    );

    private final Identifier texture;

    public GoblinRenderer(EntityRendererProvider.Context context, GoblinModel.Variant variant,
                          ModelLayerLocationHolder layer, Identifier texture) {
        super(context, new GoblinModel(context.bakeLayer(layer.location()), variant), 0.35F);
        this.texture = texture;
        this.addLayer(new GoblinItemLayer(this));
    }

    /** Pequeño portador para pasar la capa de modelo al constructor. */
    public record ModelLayerLocationHolder(net.minecraft.client.model.geom.ModelLayerLocation location) {
    }

    @Override
    public GoblinRenderState createRenderState() {
        return new GoblinRenderState();
    }

    @Override
    public void extractRenderState(T entity, GoblinRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        // GROUND dejaría la lanza en su modelo plano; THIRD_PERSON_RIGHT_HAND usa el
        // modelo *_in_hand y el transform de display exacto del jugador.
        this.itemModelResolver.updateForLiving(
            state.heldItem,
            entity.getMainHandItem(),
            ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
            entity
        );
        state.isLeader = entity.isPatrolLeader();
        state.skin = entity.getSkin();
        state.isBowAiming = entity.isUsingItem() && entity.getMainHandItem().is(Items.BOW);
        state.attackAnimationState.copyFrom(entity.attackAnimationState);
        state.throwAnimationState.copyFrom(entity.throwAnimationState);
    }

    @Override
    public Identifier getTextureLocation(GoblinRenderState state) {
        if (this.texture.equals(GOBLIN_SKIN_1)) {
            return state.skin == 1 ? GOBLIN_SKIN_2 : GOBLIN_SKIN_1;
        }
        return this.texture;
    }
}
