package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.*;
import net.minecraft.world.inventory.CraftingContainer;

public final class NewYearFireworkStarRecipe extends CustomRecipe {
    public static final RecipeSerializer<NewYearFireworkStarRecipe> SERIALIZER =
            new SimpleCraftingRecipeSerializer<>(NewYearFireworkStarRecipe::new);

    // Preserve the shape through vanilla rocket and fade recipes without extending the shape enum.
    public static final int MARKER = 0x5A000000;

    public NewYearFireworkStarRecipe(net.minecraft.resources.ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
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
    public boolean matches(CraftingContainer input, Level level) {
        return parse(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, net.minecraft.core.RegistryAccess registries) {
        Ingredients parts = parse(input);
        return parts == null ? ItemStack.EMPTY : create(false, parts.colors(), parts.trail(), parts.flicker());
    }

    private record Ingredients(IntList colors, boolean trail, boolean flicker) {}

    private static Ingredients parse(CraftingContainer input) {
        boolean fu = false, powder = false, trail = false, flicker = false;
        IntList colors = new IntArrayList();
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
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
        CompoundTag explosion = new CompoundTag();
        explosion.putByte("Type", (byte) FireworkRocketItem.Shape.BURST.getId());
        explosion.putIntArray("Colors", colors.toIntArray());
        explosion.putBoolean("Trail", trail);
        explosion.putBoolean("Flicker", flicker);
        if (gift) {
            CompoundTag fireworks = result.getOrCreateTagElement("Fireworks");
            ListTag list = new ListTag();
            list.add(explosion);
            fireworks.put("Explosions", list);
            fireworks.putByte("Flight", (byte) 1);
        } else result.getOrCreateTag().put("Explosion", explosion);
        return result;
    }
}
