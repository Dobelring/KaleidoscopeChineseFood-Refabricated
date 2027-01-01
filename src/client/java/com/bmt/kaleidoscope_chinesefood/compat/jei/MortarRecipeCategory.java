package com.bmt.kaleidoscope_chinesefood.compat.jei;

import com.bmt.kaleidoscope_chinesefood.compat.MortarDisplay;
import com.bmt.kaleidoscope_chinesefood.compat.MortarLayout;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class MortarRecipeCategory implements IRecipeCategory<MortarDisplay> {
    static final RecipeType<MortarDisplay> TYPE = RecipeType.create("kaleidoscope_chinesefood", "mortar", MortarDisplay.class);
    private final IDrawable icon;

    public MortarRecipeCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemStack(new ItemStack(ModBlocks.MORTAR));
    }

    @Override public RecipeType<MortarDisplay> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return MortarDisplay.TITLE; }
    @Override public int getWidth() { return MortarLayout.WIDTH; }
    @Override public int getHeight() { return MortarLayout.HEIGHT; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MortarDisplay display, IFocusGroup focuses) {
        for (int i = 0; i < display.inputs().size(); i++) {
            builder.addSlot(RecipeIngredientRole.INPUT, MortarLayout.x(i, display.ingredientCount()), MortarLayout.y(i, display.ingredientCount()))
                    .addIngredients(display.inputs().get(i));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, MortarLayout.OUTPUT_X, MortarLayout.OUTPUT_Y).addItemStack(display.output());
    }

    @Override
    public void draw(MortarDisplay display, IRecipeSlotsView slots, GuiGraphics gui, double x, double y) {
        MortarLayout.draw(gui, display.steps());
    }
}
