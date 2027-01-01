package com.bmt.kaleidoscope_chinesefood.init;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.crafting.FreezingRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.MortarRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.PickleJarRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.RefrigeratingBrewLevelRecipe;
import com.bmt.kaleidoscope_chinesefood.crafting.RefrigeratingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class ModRecipes {
    public static RecipeType<MortarRecipe> MORTAR_TYPE;
    public static RecipeType<PickleJarRecipe> PICKLE_JAR_TYPE;
    public static RecipeSerializer<MortarRecipe> MORTAR_SERIALIZER;
    public static RecipeSerializer<PickleJarRecipe> PICKLE_JAR_SERIALIZER;
    public static RecipeType<RefrigeratingRecipe> REFRIGERATING_TYPE;
    public static RecipeSerializer<RefrigeratingRecipe> REFRIGERATING_SERIALIZER;
    public static RecipeType<FreezingRecipe> FREEZING_TYPE;
    public static RecipeSerializer<RefrigeratingBrewLevelRecipe> REFRIGERATING_BREW_LEVEL_SERIALIZER;
    public static RecipeSerializer<FreezingRecipe> FREEZING_SERIALIZER;

    public static void register() {
        registerSerializer("new_year_firework_star", com.bmt.kaleidoscope_chinesefood.crafting.NewYearFireworkStarRecipe.SERIALIZER);
        MORTAR_TYPE = registerType("mortar");
        PICKLE_JAR_TYPE = registerType("pickle_jar");
        MORTAR_SERIALIZER = registerSerializer("mortar", new MortarRecipe.Serializer());
        PICKLE_JAR_SERIALIZER = registerSerializer("pickle_jar", new PickleJarRecipe.Serializer());
        REFRIGERATING_TYPE = registerType("refrigerating");
        REFRIGERATING_SERIALIZER = registerSerializer("refrigerating", new RefrigeratingRecipe.Serializer());
        REFRIGERATING_BREW_LEVEL_SERIALIZER = registerSerializer("refrigerating_brew_level", new RefrigeratingBrewLevelRecipe.Serializer());
        FREEZING_TYPE = registerType("freezing");
        FREEZING_SERIALIZER = registerSerializer("freezing", new FreezingRecipe.Serializer());
    }

    private static <T extends Recipe<?>> RecipeType<T> registerType(String name) {
        ResourceLocation id = KaleidoscopeChineseFood.id(name);
        return Registry.register(BuiltInRegistries.RECIPE_TYPE, id, new RecipeType<T>() {
            @Override
            public String toString() {
                return id.toString();
            }
        });
    }

    private static <T extends Recipe<?>> RecipeSerializer<T> registerSerializer(String name, RecipeSerializer<T> serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, KaleidoscopeChineseFood.id(name), serializer);
    }
}
