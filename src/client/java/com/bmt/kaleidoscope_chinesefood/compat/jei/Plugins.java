package com.bmt.kaleidoscope_chinesefood.compat.jei;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

/**
 * JEI 插件。
 * 服务端通过 RecipeSynchronization 同步配方序列化器，
 * 客户端通过 level.recipeAccess().getSynchronizedRecipes() 读取完整配方列表。
 */
@JeiPlugin
public class Plugins implements IModPlugin {
   private static final Identifier ID = KaleidoscopeChineseFood.id("jei_plugin");

   @Override
   public @NotNull Identifier getPluginUid() {
      return ID;
   }

   @Override
   public void registerCategories(@NonNull IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(new MortarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
      registration.addRecipeCategories(new PicklingJarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
      registration.addRecipeCategories(new FreezingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
      registration.addRecipeCategories(new RefrigeratingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
      registration.addRecipeCategories(new MooncakeMoldRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
   }

   @Override
   public void registerRecipes(@NonNull IRecipeRegistration registration) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         SynchronizedRecipes recipes = level.recipeAccess().getSynchronizedRecipes();
         registration.addRecipes(MortarRecipeCategory.TYPE, recipes.getAllOfType(ModRecipes.MORTAR_TYPE).stream()
                 .flatMap(com.bmt.kaleidoscope_chinesefood.compat.MortarDisplay::of).toList());
         registration.addRecipes(PicklingJarRecipeCategory.TYPE, List.copyOf(recipes.getAllOfType(ModRecipes.PICKLE_JAR_TYPE)));
         registration.addRecipes(FreezingRecipeCategory.TYPE, List.copyOf(recipes.getAllOfType(ModRecipes.FREEZING_TYPE)));
         registration.addRecipes(RefrigeratingRecipeCategory.TYPE, List.copyOf(recipes.getAllOfType(ModRecipes.REFRIGERATING_TYPE)));
      }

      // 月饼模具是纯代码交互（非配方系统），提供静态虚拟展示条目，不依赖世界加载
      registration.addRecipes(MooncakeMoldRecipeCategory.TYPE, List.of(MooncakeMoldRecipeCategory.createDisplay()));

      // 官方 1.1.16：黄花鱼 JEI 信息页（猫交互说明）
      registration.addIngredientInfo(
         List.of(new ItemStack(ModItems.YELLOW_CROAKER)),
         VanillaTypes.ITEM_STACK,
         Component.translatable("jei.kaleidoscope_chinesefood.yellow_croaker.info")
      );
   }

   @Override
   public void registerRecipeCatalysts(@NonNull IRecipeCatalystRegistration registration) {
      registration.addCraftingStation(MortarRecipeCategory.TYPE, new ItemStack(ModBlocks.MORTAR));
      registration.addCraftingStation(PicklingJarRecipeCategory.TYPE, new ItemStack(ModBlocks.PICKLE_JAR));
      registration.addCraftingStation(MooncakeMoldRecipeCategory.TYPE, new ItemStack(ModItems.MOONCAKE_MOLD));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_GREEN));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_GREEN));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_ORANGE));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_ORANGE));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_PINK));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_PINK));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_LIGHT_BLUE));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_LIGHT_BLUE));
      registration.addCraftingStation(FreezingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_YELLOW));
      registration.addCraftingStation(RefrigeratingRecipeCategory.TYPE, new ItemStack(ModBlocks.FREEZER_YELLOW));
   }
}
