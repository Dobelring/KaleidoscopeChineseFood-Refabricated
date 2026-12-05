package com.bmt.kaleidoscope_chinesefood.mixins;

import com.bmt.kaleidoscope_chinesefood.crafting.CornRistraRecipes;
import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow @Final @Mutable private RecipeMap recipes;
    @Shadow @Final @Mutable private Collection<RecipeHolder<?>> learnableRecipes;

    // 静态物品标签在这个阶段已经绑定，生成的配方随后进入配方书。
    @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
    private void kaleidoscope_chinesefood$addCornRecipes(FeatureFlagSet features, CallbackInfo ci) {
        List<RecipeHolder<?>> additions = CornRistraRecipes.findMissing(this.recipes);
        if (additions.isEmpty()) {
            return;
        }
        // RecipeMap.create initializes Fabric's recipe synchronization index.
        var combined = new MappedRegistry<Recipe<?>>(Registries.RECIPE, Lifecycle.stable());
        this.recipes.values().forEach(recipe -> Registry.register(combined, recipe.id(), recipe.value()));
        additions.forEach(recipe -> Registry.register(combined, recipe.id(), recipe.value()));
        this.recipes = RecipeMap.create(combined.freeze());
        List<RecipeHolder<?>> learnable = new ArrayList<>(this.learnableRecipes);
        additions.forEach(recipe -> learnable.add(this.recipes.byKey(recipe.id())));
        this.learnableRecipes = List.copyOf(learnable);
    }
}
