package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;

public final class NewYearFireworkStarRecipe extends CustomRecipe {
    public static final RecipeSerializer<NewYearFireworkStarRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(NewYearFireworkStarRecipe::new);

    // Preserve the shape through vanilla rocket and fade recipes without extending the shape enum.
    public static final int MARKER = 0x5A000000;

    public NewYearFireworkStarRecipe(CraftingBookCategory category) {
        super(category);
    }
    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 3;
    }

    @Override
    public RecipeSerializer<NewYearFireworkStarRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return parse(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, net.minecraft.core.HolderLookup.Provider registries) {
        Ingredients parts = parse(input);
        return parts == null ? ItemStack.EMPTY : create(false, parts.colors(), parts.trail(), parts.flicker());
    }

    private record Ingredients(IntList colors, boolean trail, boolean flicker) {}

    private static Ingredients parse(CraftingInput input) {
        boolean fu = false, powder = false, trail = false, flicker = false;
        IntList colors = new IntArrayList();
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) continue;
            if (!fu && stack.is(ModBlocks.FU_CHARACTER.asItem())) fu = true;
            else if (!powder && stack.is(Items.GUNPOWDER)) powder = true;
            else if (!trail && stack.is(Items.DIAMOND)) trail = true;
            else if (!flicker && stack.is(Items.GLOWSTONE_DUST)) flicker = true;
            else if (stack.getItem() instanceof DyeItem dye) {
                colors.add(dye.getDyeColor().getFireworkColor());
            } else return null;
        }
        if (!fu || !powder || colors.isEmpty()) return null;
        return new Ingredients(colors, trail, flicker);
    }

    public static ItemStack gift() {
        return create(true, new IntArrayList(new int[]{DyeColor.RED.getFireworkColor()}), false, false);
    }

    private static ItemStack create(boolean gift, IntList colors, boolean trail, boolean flicker) {
        colors.set(0, MARKER | (colors.getInt(0) & 0xFFFFFF));
        ItemStack result = gift ? new ItemStack(Items.FIREWORK_ROCKET, 8) : new ItemStack(Items.FIREWORK_STAR);
        FireworkExplosion explosion = new FireworkExplosion(FireworkExplosion.Shape.BURST, colors, IntList.of(), trail, flicker);
        if (gift) result.set(DataComponents.FIREWORKS, new Fireworks(1, java.util.List.of(explosion)));
        else result.set(DataComponents.FIREWORK_EXPLOSION, explosion);
        return result;
    }
}
