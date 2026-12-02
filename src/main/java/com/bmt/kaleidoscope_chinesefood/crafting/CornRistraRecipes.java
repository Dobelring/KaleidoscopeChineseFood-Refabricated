package com.bmt.kaleidoscope_chinesefood.crafting;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public final class CornRistraRecipes {
    private static final TagKey<Item> CORN = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "crops/corn"));

    private CornRistraRecipes() {
    }

    public static List<RecipeHolder<?>> findMissing(RecipeMap recipes) {
        HolderSet.Named<Item> corn = BuiltInRegistries.ITEM.get(CORN).orElse(null);
        if (corn == null) {
            return List.of();
        }
        Item ristra = ModItems.CORN_RISTRA;
        List<RecipeHolder<?>> additions = new ArrayList<>();
        Set<ResourceKey<Recipe<?>>> generated = new HashSet<>();
        for (Holder<Item> holder : corn) {
            Item item = holder.value();
            if (item == ristra) {
                continue;
            }
            Identifier id = holder.unwrapKey().orElseThrow().identifier();
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE,
                    KaleidoscopeChineseFood.id("corn_ristra_to_" + id.getNamespace() + "_" + id.getPath()));
            if (recipes.byKey(key) != null || !generated.add(key)) {
                continue;
            }
            ShapelessRecipe recipe = new ShapelessRecipe(new Recipe.CommonInfo(false),
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                    new ItemStackTemplate(item, 6), List.of(Ingredient.of(ristra)));
            additions.add(new RecipeHolder<>(key, recipe));
        }
        return additions;
    }
}
