package com.rpg.client.jei;

import com.rpg.RpgPerfection;
import com.rpg.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class GrillRecipeCategory implements IRecipeCategory<GrillDisplayRecipe> {
    public static final IRecipeType<GrillDisplayRecipe> RECIPE_TYPE = IRecipeType.create(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "grill"),
        GrillDisplayRecipe.class
    );

    private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/grill/grill.png"
    );
    private static final Identifier FUEL_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/grill/fuel_length.png"
    );
    private static final Identifier ARROW_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/grill/grill_overlay.png"
    );
    private static final List<ItemStack> FUELS = findFuelItems();

    private final IDrawableStatic background;
    private final IDrawableStatic flame;
    private final IDrawableStatic arrow;
    private final IDrawable icon;
    private final IGuiHelper guiHelper;

    public GrillRecipeCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.background = guiHelper.createDrawable(BACKGROUND_TEXTURE, 0, 0, 176, 166);
        this.flame = guiHelper.createDrawable(FUEL_TEXTURE, 0, 0, 17, 15);
        this.arrow = guiHelper.createDrawable(ARROW_TEXTURE, 0, 0, 24, 16);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.GRILL));
    }

    @Override
    public IRecipeType<GrillDisplayRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.rpg-perfection.grill");
    }

    @Override
    public int getWidth() {
        return 176;
    }

    @Override
    public int getHeight() {
        return 166;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GrillDisplayRecipe displayRecipe, IFocusGroup focuses) {
        var recipe = displayRecipe.recipe();
        builder.addInputSlot(29, 16)
            .setStandardSlotBackground()
            .add(recipe.ingredients().get(0))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rpg-perfection.grill.permutable")));
        builder.addInputSlot(47, 16)
            .setStandardSlotBackground()
            .add(recipe.ingredients().get(1))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rpg-perfection.grill.permutable")));
        builder.addInputSlot(65, 16)
            .setStandardSlotBackground()
            .add(recipe.ingredients().get(2))
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rpg-perfection.grill.permutable")));
        builder.addInputSlot(47, 52)
            .setStandardSlotBackground()
            .addItemStacks(copyFuels())
            .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rpg-perfection.grill.fuel")));

        List<ItemStack> outputs = new ArrayList<>();
        addOutputCounts(outputs, recipe.result().create());
        recipe.specialResult().ifPresent(special -> addOutputCounts(outputs, special.create()));
        builder.addOutputSlot(125, 34)
            .setOutputSlotBackground()
            .addItemStacks(outputs)
            .addRichTooltipCallback((slot, tooltip) -> {
                tooltip.add(Component.translatable("jei.rpg-perfection.grill.output_range"));
                if (recipe.hasSpecialResult()) {
                    tooltip.add(Component.translatable("jei.rpg-perfection.grill.special_chance"));
                }
            });
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, GrillDisplayRecipe displayRecipe, IFocusGroup focuses) {
        var recipe = displayRecipe.recipe();
        IDrawableAnimated animatedFlame = this.guiHelper.createAnimatedDrawable(
            this.flame,
            200,
            IDrawableAnimated.StartDirection.BOTTOM,
            false
        );
        IDrawableAnimated animatedArrow = this.guiHelper.createAnimatedDrawable(
            this.arrow,
            recipe.cookingTime(),
            IDrawableAnimated.StartDirection.LEFT,
            false
        );
        builder.addDrawableWidget(animatedFlame).setPosition(48, 36);
        builder.addDrawableWidget(animatedArrow).setPosition(89, 35);
    }

    @Override
    public void draw(
        GrillDisplayRecipe recipe,
        IRecipeSlotsView recipeSlotsView,
        net.minecraft.client.gui.GuiGraphicsExtractor graphics,
        double mouseX,
        double mouseY
    ) {
        this.background.draw(graphics, 0, 0);
    }

    @Override
    public Identifier getIdentifier(GrillDisplayRecipe recipe) {
        return recipe.id();
    }

    private static List<ItemStack> findFuelItems() {
        return BuiltInRegistries.ITEM.stream()
            .filter(item -> new ItemStack(item).has(DataComponents.COOKING_FUEL))
            .map(ItemStack::new)
            .toList();
    }

    private static List<ItemStack> copyFuels() {
        List<ItemStack> fuels = FUELS.stream().map(ItemStack::copy).toList();
        return fuels.isEmpty() ? List.of(new ItemStack(Items.COAL)) : fuels;
    }

    private static void addOutputCounts(List<ItemStack> outputs, ItemStack base) {
        for (int count = 2; count <= 4; count++) {
            ItemStack output = base.copy();
            output.setCount(count);
            outputs.add(output);
        }
    }
}
