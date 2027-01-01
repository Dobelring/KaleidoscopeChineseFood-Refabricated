package com.bmt.kaleidoscope_chinesefood.crafting;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record MortarInput(List<ItemStack> items) implements RecipeInput {
    @Override public int size() { return items.size(); }
    @Override public ItemStack getItem(int index) { return items.get(index); }
}
