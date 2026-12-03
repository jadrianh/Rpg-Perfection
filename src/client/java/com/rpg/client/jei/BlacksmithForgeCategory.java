package com.rpg.client.jei;

import com.rpg.RpgPerfection;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class BlacksmithForgeCategory implements IRecipeCategory<ForgeDisplayRecipe> {
    public static final IRecipeType<ForgeDisplayRecipe> RECIPE_TYPE = IRecipeType.create(
        Identifier.fromNamespaceAndPath(RpgPerfection.MOD_ID, "blacksmith_forge"),
        ForgeDisplayRecipe.class
    );

    private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(
        RpgPerfection.MOD_ID,
        "textures/gui/blacksmith/menu_forge.png"
    );

    private final IDrawableStatic background;
    private final IDrawable icon;

    public BlacksmithForgeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(BACKGROUND_TEXTURE, 0, 0, 176, 186);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.ANVIL));
    }

    @Override
    public IRecipeType<ForgeDisplayRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.rpg-perfection.blacksmith_forge");
    }

    @Override
    public int getWidth() {
        return 176;
    }

    @Override
    public int getHeight() {
        return 186;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ForgeDisplayRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(25, 44)
            .setStandardSlotBackground()
            .add(recipe.firstInput().copy());
        builder.addInputSlot(79, 44)
            .setStandardSlotBackground()
            .add(recipe.secondInput().copy());
        builder.addOutputSlot(133, 44)
            .setOutputSlotBackground()
            .add(recipe.output().copy())
            .addRichTooltipCallback((slot, tooltip) -> {
                if (recipe.bankCost() > 0) {
                    tooltip.add(Component.translatable("jei.rpg-perfection.bank_cost", recipe.bankCost()));
                }
            });
    }

    @Override
    public void draw(
        ForgeDisplayRecipe recipe,
        IRecipeSlotsView recipeSlotsView,
        net.minecraft.client.gui.GuiGraphicsExtractor graphics,
        double mouseX,
        double mouseY
    ) {
        this.background.draw(graphics, 0, 0);
    }

    @Override
    public Identifier getIdentifier(ForgeDisplayRecipe recipe) {
        return recipe.id();
    }
}
