package com.bmt.kaleidoscope_chinesefood.compat.rrv.pickle_jar;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.common.recipe.inventory.RecipeViewMenu;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class PickleJarViewRecipe implements ReliableClientRecipe {
    private final List<Ingredient> ingredients;
    private final ItemStack result;
    private final int duration;

    public PickleJarViewRecipe(PickleJarServerRecipe recipe) {
        this.ingredients = recipe.getIngredients();
        this.duration = recipe.getDuration();
        this.result = recipe.getResult().copyWithCount(recipe.getResult().getCount() * 4);
    }

    @Override
    public ReliableClientRecipeType getType() {
        return PickleJarViewType.INSTANCE;
    }

    @Override
    public void renderRecipe(RecipeScreenContext context) {
        if (duration > 0) {
            String seconds = (duration % 20 == 0 ? Integer.toString(duration / 20) : Float.toString(duration / 20F)) + " s";
            context.guiGraphics().drawCenteredString(context.font(), seconds, 59, 64, 0xFFFFFFFF);
        }
    }

    @Override
    public void bindSlots(RecipeViewMenu.SlotFillContext slotFillContext) {
        for (int i = 0; i < 4 && i < this.ingredients.size(); i++) {
            slotFillContext.bindSlot(i, batch(this.ingredients.get(i)));
        }
        slotFillContext.bindSlot(4, SlotContent.of(this.result));
    }

    private static SlotContent batch(Ingredient ingredient) {
        return SlotContent.of(ingredient.items().map(item -> new ItemStack(item, 4)).toList());
    }

    @Override
    public List<SlotContent> getIngredients() {
        return this.ingredients.stream().map(PickleJarViewRecipe::batch).toList();
    }

    @Override
    public List<SlotContent> getResults() {
        return List.of(SlotContent.of(this.result));
    }
}
