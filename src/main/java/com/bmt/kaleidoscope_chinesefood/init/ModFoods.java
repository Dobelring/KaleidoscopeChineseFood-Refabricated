package com.bmt.kaleidoscope_chinesefood.init;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import java.util.List;


public class ModFoods {
   public static final FoodProperties MORTAR_VEGETABLE = new Builder().nutrition(4).saturationModifier(0.4F).build();
   public static final FoodProperties POUNDED_CHILI = new Builder().nutrition(6).saturationModifier(0.5F).build();
   public static final FoodProperties MORTAR_SIDE = new Builder().nutrition(9).saturationModifier(0.5F).build();
   public static final FoodProperties POUNDED_CHILI_POTATO = new Builder().nutrition(10).saturationModifier(0.55F).build();
   public static final FoodProperties POUNDED_CHILI_BEEF = new Builder().nutrition(13).saturationModifier(0.65F).alwaysEdible().build();
   public static final FoodProperties MORTAR_MEAL = new Builder().nutrition(13).saturationModifier(0.55F).alwaysEdible().build();
   public static final FoodProperties MORTAR_RICE = new Builder().nutrition(19).saturationModifier(0.5F).alwaysEdible().build();
   public static final Consumable POUNDED_CHILI_C = mortarFood(new MobEffectInstance(ModEffects.SPICY, 3 * 1200));
   public static final Consumable MORTAR_SIDE_C = mortarFood(new MobEffectInstance(ModEffects.SPICY, 5 * 1200));
   public static final Consumable POUNDED_CHILI_POTATO_C = mortarFood(new MobEffectInstance(ModEffects.HARVEST, 6 * 1200));
   public static final Consumable POUNDED_CHILI_BEEF_C = mortarFood(
      new MobEffectInstance(ModEffects.SPICY, 6 * 1200, 1), new MobEffectInstance(ModEffects.HARVEST, 6 * 1200));
   public static final Consumable MORTAR_MEAL_C = mortarFood(new MobEffectInstance(ModEffects.SPICY, 8 * 1200, 1));
   public static final Consumable MORTAR_RICE_C = mortarFood(
      new MobEffectInstance(ModEffects.SPICY, 8 * 1200, 1), new MobEffectInstance(ModEffects.HARVEST, 8 * 1200));

   private static Consumable mortarFood(MobEffectInstance... effects) {
      return Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects), 1.0F)).build();
   }

   public static final FoodProperties SICHUAN_WONTON = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable SICHUAN_WONTON_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties WONTON_NOODLES = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable WONTON_NOODLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties YANGROU_PAOMO = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable YANGROU_PAOMO_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties MAOCAI = new Builder()
      .nutrition(6)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable MAOCAI_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties SEAWEED_EGG_DROP_SOUP = new Builder()
      .nutrition(6)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable SEAWEED_EGG_DROP_SOUP_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties TOMATO_EGG_DROP_SOUP = new Builder()
      .nutrition(6)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable TOMATO_EGG_DROP_SOUP_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties DOUZHI = new Builder()
      .nutrition(6)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable DOUZHI_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.NAUSEA, 100)), 1.0F))
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.WEAKNESS, 100)), 1.0F))
      .build();
   public static final FoodProperties CENTURY_EGG_CONGEE = new Builder()
      .nutrition(12)
      .saturationModifier(0.5F)
      .alwaysEdible()
      .build();
   public static final Consumable CENTURY_EGG_CONGEE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties PUMPKIN_PORRIDGE = new Builder()
      .nutrition(12)
      .saturationModifier(0.5F)
      .alwaysEdible()
      .build();
   public static final Consumable PUMPKIN_PORRIDGE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties SICHUAN_BOILED_PORK_SLICES_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable SICHUAN_BOILED_PORK_SLICES_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties SICHUAN_BOILED_PORK_SLICES_BLOCK = new Builder()
      .nutrition(3)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable SICHUAN_BOILED_PORK_SLICES_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties SICHUAN_BOILED_FISH_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable SICHUAN_BOILED_FISH_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties SICHUAN_BOILED_FISH_BLOCK = new Builder()
      .nutrition(3)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable SICHUAN_BOILED_FISH_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(ModEffects.LAVA_SWIM, 9600)), 1.0F))
      .build();
   public static final FoodProperties TWICE_COOKED_PORK = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable TWICE_COOKED_PORK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties TWICE_COOKED_PORK_RICE = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable TWICE_COOKED_PORK_RICE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties STIR_FRIED_YELLOW_BEEF = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable STIR_FRIED_YELLOW_BEEF_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties STIR_FRIED_YELLOW_BEEF_RICE = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable STIR_FRIED_YELLOW_BEEF_RICE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties BEEF_WITH_SCRAMBLED_EGGS = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable BEEF_WITH_SCRAMBLED_EGGS_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties BEEF_WITH_SCRAMBLED_EGGS_RICE = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable BEEF_WITH_SCRAMBLED_EGGS_RICE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties STIR_FRIED_THREE_FRESH_VEGETABLES = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable STIR_FRIED_THREE_FRESH_VEGETABLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties STIR_FRIED_THREE_FRESH_VEGETABLES_RICE = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable STIR_FRIED_THREE_FRESH_VEGETABLES_RICE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties BIG_PLATE_CHICKEN = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable BIG_PLATE_CHICKEN_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties BIG_PLATE_CHICKEN_NOODLES = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable BIG_PLATE_CHICKEN_NOODLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties TOMATO_EGG_NOODLES = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable TOMATO_EGG_NOODLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties PORK_CHILI_NOODLES = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable PORK_CHILI_NOODLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 3600)), 1.0F))
      .build();
   public static final FoodProperties FOUR_JOY_MEATBALLS_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable FOUR_JOY_MEATBALLS_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties FOUR_JOY_MEATBALLS_BLOCK = new Builder()
      .nutrition(3)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable FOUR_JOY_MEATBALLS_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties STUFFED_EGGPLANT_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable STUFFED_EGGPLANT_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties STUFFED_EGGPLANT_BLOCK = new Builder()
      .nutrition(3)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable STUFFED_EGGPLANT_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties DRY_POT_POTATOES = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable DRY_POT_POTATOES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.HASTE, 6000, 1)), 1.0F))
      .build();
   public static final FoodProperties DRY_POT_CHICKEN = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable DRY_POT_CHICKEN_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.RESISTANCE, 6000, 1)), 1.0F))
      .build();
   public static final FoodProperties DRY_POT_SPARE_RIBS = new Builder()
      .nutrition(9)
      .saturationModifier(0.611F)
      .alwaysEdible()
      .build();
   public static final Consumable DRY_POT_SPARE_RIBS_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.STRENGTH, 6000, 1)), 1.0F))
      .build();
   public static final FoodProperties YANGZHOU_FRIED_RICE = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable YANGZHOU_FRIED_RICE_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 1600)), 1.0F))
      .build();
   public static final FoodProperties LAMB_PILAF = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable LAMB_PILAF_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD, 1600)), 1.0F))
      .build();
   public static final FoodProperties STEAMED_RICE_ROLLS_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable STEAMED_RICE_ROLLS_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties STEAMED_RICE_ROLLS_BLOCK = new Builder()
      .nutrition(6)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable STEAMED_RICE_ROLLS_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties RED_RICE_ROLL_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable RED_RICE_ROLL_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties RED_RICE_ROLL_BLOCK = new Builder()
      .nutrition(4)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable RED_RICE_ROLL_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.VIGOR, 1800)), 1.0F))
      .build();
   public static final FoodProperties SAUERKRAUT_BEEF_NOODLES = new Builder()
      .nutrition(14)
      .saturationModifier(0.643F)
      .alwaysEdible()
      .build();
   public static final Consumable SAUERKRAUT_BEEF_NOODLES_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH, 9600)), 1.0F))
      .build();
   public static final FoodProperties YELLOW_CROAKER_TOFU_SOUP_ITEM = new Builder()
      .nutrition(13)
      .saturationModifier(0.615F)
      .alwaysEdible()
      .build();
   public static final Consumable YELLOW_CROAKER_TOFU_SOUP_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.WATER_BREATHING, 9600)), 1.0F))
      .build();
   public static final FoodProperties YELLOW_CROAKER_TOFU_SOUP_BLOCK = new Builder()
      .nutrition(4)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable YELLOW_CROAKER_TOFU_SOUP_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.WATER_BREATHING, 9600)), 1.0F))
      .build();
   public static final FoodProperties FROZEN_BUN = new Builder()
      .nutrition(6)
      .saturationModifier(0.6F)
      .alwaysEdible()
      .build();
   public static final Consumable FROZEN_BUN_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600)), 1.0F))
      .build();
   public static final FoodProperties YELLOW_CROAKER_SOUP_ITEM = new Builder()
      .nutrition(18)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable YELLOW_CROAKER_SOUP_ITEM_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.WATER_BREATHING, 9600)), 1.0F))
      .build();
   public static final FoodProperties YELLOW_CROAKER_SOUP_BLOCK = new Builder()
      .nutrition(3)
      .saturationModifier(0.667F)
      .alwaysEdible()
      .build();
   public static final Consumable YELLOW_CROAKER_SOUP_BLOCK_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(new MobEffectInstance(MobEffects.WATER_BREATHING, 9600)), 1.0F))
      .build();
   public static final FoodProperties SALTED_EGG = new Builder().nutrition(4).saturationModifier(0.5F).alwaysEdible().build();
   public static final Consumable SALTED_EGG_C = Consumables.defaultFood().build();
   public static final FoodProperties CENTURY_EGG = new Builder().nutrition(4).saturationModifier(0.5F).alwaysEdible().build();
   public static final Consumable CENTURY_EGG_C = Consumables.defaultFood().build();
   public static final FoodProperties CHINESE_SAUERKRAUT = new Builder().nutrition(2).saturationModifier(0.0F).alwaysEdible().build();
   public static final Consumable CHINESE_SAUERKRAUT_C = Consumables.defaultFood().build();
   public static final FoodProperties YELLOW_CROAKER = new Builder().nutrition(2).saturationModifier(0.4F).alwaysEdible().build();
   public static final Consumable YELLOW_CROAKER_C = Consumables.defaultFood().build();
   public static final FoodProperties GOLDEN_APPLE_SKEWER = new Builder()
      .nutrition(8).saturationModifier(0.3F).alwaysEdible()
      .build();
   public static final FoodProperties CANDIED_GOLDEN_APPLE_SKEWER = new Builder()
      .nutrition(16).saturationModifier(0.3F).alwaysEdible()
      .build();
   public static final Consumable GOLDEN_APPLE_SKEWER_C = Consumables.defaultFood()
      .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
         new MobEffectInstance(MobEffects.REGENERATION, 100, 1),
         new MobEffectInstance(MobEffects.ABSORPTION, 2400)
      ), 1.0F))
      .build();

   public static final FoodProperties MOONCAKE = new Builder().nutrition(8).saturationModifier(1.0F).alwaysEdible().build();
   public static final Consumable MOONCAKE_C = Consumables.defaultFood().build();
   public static final FoodProperties BAMBOO_STEAMED_EGG = new Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build();
   public static final Consumable BAMBOO_STEAMED_EGG_C = Consumables.defaultFood().build();
   public static final FoodProperties EGGPLANT = new Builder().nutrition(2).saturationModifier(0.0F).alwaysEdible().build();
   public static final Consumable EGGPLANT_C = Consumables.defaultFood().build();
}
