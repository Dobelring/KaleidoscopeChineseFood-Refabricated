package com.bmt.kaleidoscope_chinesefood.compat.rrv;

import cc.cassian.rrv.api.client.RecipeScreenContext;
import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition;
import cc.cassian.rrv.common.recipe.inventory.SlotContent;
import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.compat.MortarDisplay;
import com.bmt.kaleidoscope_chinesefood.compat.MortarLayout;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class MortarViewRecipe implements ReliableClientRecipe {
    private static final ReliableClientRecipeType TYPE = new ReliableClientRecipeType() {
        @Override public Component getDisplayName() { return MortarDisplay.TITLE; }
        @Override public int getDisplayWidth() { return MortarLayout.WIDTH; }
        @Override public int getDisplayHeight() { return MortarLayout.HEIGHT; }
        @Override public Identifier getGuiTexture() { return null; }
        @Override public Identifier getId() { return KaleidoscopeChineseFood.id("mortar"); }
        @Override public ItemStack getIcon() { return new ItemStack(ModBlocks.MORTAR); }
        @Override public List<ItemStack> getCraftReferences() { return List.of(getIcon()); }
    };

    private final MortarDisplay display;
    private final List<SlotContent> inputs;
    private final SlotContent result;

    public MortarViewRecipe(MortarDisplay display) {
        this.display = display;
        inputs = display.inputs().stream().map(SlotContent::of).toList();
        result = SlotContent.of(display.output());
    }

    @Override public Identifier getId() { return display.id(); }
    @Override public ReliableClientRecipeType getType() { return TYPE; }
    @Override public List<SlotContent> getIngredients() { return inputs; }
    @Override public List<SlotContent> getResults() { return List.of(result); }

    @Override
    public void addSlots(SlotPlacementDefinition slots) {
        for (int i = 0; i < inputs.size(); i++) {
            slots.addItemSlot(inputs.get(i), MortarLayout.x(i, display.ingredientCount()), MortarLayout.y(i, display.ingredientCount()));
        }
        slots.addItemSlot(result, MortarLayout.OUTPUT_X, MortarLayout.OUTPUT_Y);
    }

    @Override
    public void renderRecipe(RecipeScreenContext context) {
        MortarLayout.draw(context.guiGraphics(), display.steps());
    }
}
