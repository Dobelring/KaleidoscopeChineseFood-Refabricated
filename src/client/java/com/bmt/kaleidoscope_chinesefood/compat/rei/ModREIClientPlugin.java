package com.bmt.kaleidoscope_chinesefood.compat.rei;

import com.bmt.kaleidoscope_chinesefood.compat.MortarDisplay;
import com.bmt.kaleidoscope_chinesefood.compat.MortarLayout;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModRecipes;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

public final class ModREIClientPlugin implements REIClientPlugin {
    private static final CategoryIdentifier<RecipeDisplay> MORTAR =
            CategoryIdentifier.of("kaleidoscope_chinesefood", "mortar");
    private static final CategoryIdentifier<RecipeDisplay> PICKLE_JAR =
            CategoryIdentifier.of("kaleidoscope_chinesefood", "pickle_jar");
    private static final CategoryIdentifier<RecipeDisplay> FREEZING =
            CategoryIdentifier.of("kaleidoscope_chinesefood", "freezing");
    private static final CategoryIdentifier<RecipeDisplay> REFRIGERATING =
            CategoryIdentifier.of("kaleidoscope_chinesefood", "refrigerating");
    private static final CategoryIdentifier<RecipeDisplay> MOONCAKE_MOLD =
            CategoryIdentifier.of("kaleidoscope_chinesefood", "mooncake_mold");

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new Category(MORTAR, ModBlocks.MORTAR, MortarDisplay.TITLE));
        registry.addWorkstations(MORTAR, EntryStacks.of(ModBlocks.MORTAR));
        registry.add(new Category(PICKLE_JAR, ModBlocks.PICKLE_JAR,
                Component.translatable("jei.kaleidoscope_chinesefood.pickle_jar")));
        registry.add(new Category(FREEZING, ModBlocks.FREEZER,
                Component.translatable("jei.kaleidoscope_chinesefood.freezing")));
        registry.add(new Category(REFRIGERATING, ModBlocks.FREEZER,
                Component.translatable("jei.kaleidoscope_chinesefood.refrigerating")));
        registry.add(new Category(MOONCAKE_MOLD, ModItems.MOONCAKE_MOLD,
                Component.translatable("jei.kaleidoscope_chinesefood.mooncake_mold")));
        registry.addWorkstations(PICKLE_JAR, EntryStacks.of(ModBlocks.PICKLE_JAR));
        registry.addWorkstations(MOONCAKE_MOLD, EntryStacks.of(ModItems.MOONCAKE_MOLD));
        for (var block : List.of(ModBlocks.FREEZER, ModBlocks.FREEZER_GREEN, ModBlocks.FREEZER_ORANGE,
                ModBlocks.FREEZER_PINK, ModBlocks.FREEZER_LIGHT_BLUE, ModBlocks.FREEZER_YELLOW)) {
            registry.addWorkstations(FREEZING, EntryStacks.of(block));
            registry.addWorkstations(REFRIGERATING, EntryStacks.of(block));
        }
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registry.add(new RecipeDisplay(MOONCAKE_MOLD, Identifier.fromNamespaceAndPath("kaleidoscope_chinesefood", "mooncake_mold"),
                List.of(EntryIngredients.of(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.STUFFED_DOUGH_FOOD)),
                EntryIngredients.of(ModItems.RAW_MOONCAKE), null));
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var recipes = level.recipeAccess().getSynchronizedRecipes();
        recipes.getAllOfType(ModRecipes.MORTAR_TYPE).stream()
                .flatMap(MortarDisplay::of)
                .forEach(d -> registry.add(new RecipeDisplay(d)));
        for (var holder : recipes.getAllOfType(ModRecipes.PICKLE_JAR_TYPE)) {
            var recipe = holder.value();
            var inputs = recipe.getIngredients().stream()
                    .filter(ingredient -> !ingredient.isEmpty())
                    .map(ingredient -> EntryIngredients.ofItemStacks(ingredient.items()
                            .map(item -> item.value().getDefaultInstance().copyWithCount(4)).toList()))
                    .toList();
            var output = recipe.getOutput().copy();
            output.setCount(Math.min(output.getCount() * 4, 16));
            registry.add(new RecipeDisplay(PICKLE_JAR, holder.id().identifier(), inputs,
                    EntryIngredients.of(output),
                    Component.translatable("jei.kaleidoscope_chinesefood.ferment_time", recipe.getFermentTime() / 20 + "s")));
        }
        for (var holder : recipes.getAllOfType(ModRecipes.FREEZING_TYPE)) {
            var recipe = holder.value();
            var inputs = EntryIngredients.ofIngredients(recipe.getIngredients());
            registry.add(new RecipeDisplay(FREEZING, holder.id().identifier(), inputs,
                    EntryIngredients.of(recipe.getOutput()),
                    null));
        }
        for (var holder : recipes.getAllOfType(ModRecipes.REFRIGERATING_TYPE)) {
            var recipe = holder.value();
            var inputs = EntryIngredients.ofIngredients(recipe.getIngredients());
            registry.add(new RecipeDisplay(REFRIGERATING, holder.id().identifier(), inputs,
                    EntryIngredients.of(recipe.getOutput()),
                    null));
        }
    }

    private static final class RecipeDisplay extends BasicDisplay {
        private final CategoryIdentifier<RecipeDisplay> category;
        private final Component duration;
        private final int ingredientCount;

        RecipeDisplay(MortarDisplay mortar) {
            super(EntryIngredients.ofIngredients(mortar.inputs()), List.of(EntryIngredients.of(mortar.output())), Optional.of(mortar.id()));
            category = MORTAR;
            duration = mortar.steps();
            ingredientCount = mortar.ingredientCount();
        }

        RecipeDisplay(CategoryIdentifier<RecipeDisplay> category, Identifier id, List<EntryIngredient> inputs,
                      EntryIngredient output, Component duration) {
            super(inputs, List.of(output), Optional.of(id));
            this.category = category;
            this.duration = duration;
            this.ingredientCount = inputs.size();
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return category;
        }

        // 直接使用 Fabric 已同步的配方。
        @Override
        public DisplaySerializer<RecipeDisplay> getSerializer() {
            return null;
        }
    }

    private record Category(CategoryIdentifier<RecipeDisplay> category, ItemLike workstation,
                            Component title) implements DisplayCategory<RecipeDisplay> {
        @Override
        public CategoryIdentifier<RecipeDisplay> getCategoryIdentifier() {
            return category;
        }

        @Override
        public Component getTitle() {
            return title;
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(workstation);
        }

        @Override
        public int getDisplayWidth(RecipeDisplay display) {
            return category == MORTAR ? MortarLayout.WIDTH + 10 : 150;
        }

        @Override
        public int getDisplayHeight() {
            return category == MORTAR ? MortarLayout.HEIGHT + 10 : 70;
        }

        @Override
        public List<Widget> setupDisplay(RecipeDisplay display, Rectangle bounds) {
            var widgets = new ArrayList<Widget>();
            widgets.add(Widgets.createRecipeBase(bounds));
            if (category == MORTAR) {
                int left = bounds.getCenterX() - MortarLayout.WIDTH / 2;
                int top = bounds.getCenterY() - MortarLayout.HEIGHT / 2;
                widgets.add(Widgets.createDrawableWidget((gui, mouseX, mouseY, delta) -> {
                    gui.pose().pushMatrix();
                    gui.pose().translate(left, top);
                    MortarLayout.draw(gui, display.duration);
                    gui.pose().popMatrix();
                }));
                var inputs = display.getInputEntries();
                for (int i = 0; i < inputs.size(); i++) {
                    var point = new Point(left + MortarLayout.x(i, display.ingredientCount), top + MortarLayout.y(i, display.ingredientCount));
                    widgets.add(Widgets.createSlot(point).entries(inputs.get(i)).disableBackground().markInput());
                }
                widgets.add(Widgets.createSlot(new Point(left + MortarLayout.OUTPUT_X, top + MortarLayout.OUTPUT_Y))
                        .entries(display.getOutputEntries().getFirst()).disableBackground().markOutput());
                return widgets;
            }
            int x = bounds.getCenterX();
            int y = bounds.getCenterY() - (display.duration == null ? 8 : 15);
            var inputs = display.getInputEntries();
            int columns = Math.max(1, (inputs.size() + 1) / 2);
            for (int i = 0; i < inputs.size(); i++) {
                int left = x - 35 - (columns - 1) * 9 + i % columns * 18;
                int top = y + (inputs.size() == 1 ? 0 : i / columns * 18 - 9);
                widgets.add(Widgets.createSlot(new Point(left, top)).entries(inputs.get(i)).markInput());
            }
            widgets.add(Widgets.createArrow(new Point(x + 5, y)));
            widgets.add(Widgets.createSlot(new Point(x + 42, y))
                    .entries(display.getOutputEntries().get(0)).markOutput());
            if (display.duration != null) {
                widgets.add(Widgets.createLabel(new Point(x, bounds.getMaxY() - 16), display.duration)
                        .color(0xff555555, 0xffaaaaaa).noShadow());
            }
            return widgets;
        }
    }
}
