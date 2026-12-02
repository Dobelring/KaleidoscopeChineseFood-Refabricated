package com.bmt.kaleidoscope_chinesefood.compat.kubejs;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;

public final class ModPlugin extends KubeJSPlugin {
    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.register(KaleidoscopeChineseFood.id("pickle_jar"), new RecipeSchema(
                ItemComponents.OUTPUT.key("result"),
                ItemComponents.INPUT_ARRAY.key("ingredients"),
                NumberComponent.INT.key("ferment_time").optional(200)));
        for (String type : new String[]{"freezing", "refrigerating"}) {
            event.register(KaleidoscopeChineseFood.id(type), new RecipeSchema(
                    ItemComponents.INPUT.key("input"),
                    ItemComponents.OUTPUT.key("output"),
                    NumberComponent.INT.key("base_time").optional(100)));
        }
    }
}
