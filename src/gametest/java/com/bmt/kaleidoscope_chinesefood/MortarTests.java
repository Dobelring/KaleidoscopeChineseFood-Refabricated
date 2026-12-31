package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

public final class MortarTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest
    public void rejectUnusedIngredients(GameTestHelper h) {
        var p = prepare(h);
        for (Item item : new Item[]{ModItems.SALTED_EGG, com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.RED_CHILI}) {
            use(h, p, item);
            h.assertTrue(p.getMainHandItem().is(item) && mortar(h).ingredients().isEmpty(), "不应消耗无配方的原料 " + item);
        }
        h.succeed();
    }

    @GameTest
    public void mortarAdvancements(GameTestHelper h) {
        var advancements = h.getLevel().getServer().getAdvancements();
        h.assertTrue(advancements.get(KaleidoscopeChineseFood.id("mortar")) != null, "陶擂钵进度未加载");
        h.assertTrue(advancements.get(KaleidoscopeChineseFood.id("recipes/misc/mortar")) != null, "陶擂钵合成解锁进度未加载");
        h.succeed();
    }

    @GameTest(maxTicks = 50)
    public void allRecipes(GameTestHelper h) {
        var recipes = h.getLevel().recipeAccess().getAllOfType(com.bmt.kaleidoscope_chinesefood.init.ModRecipes.MORTAR_TYPE);
        h.assertTrue(recipes.size() >= 6, "Missing built-in mortar recipes");
        for (var holder : recipes) {
            var recipe = holder.value();
            var stacks = recipe.ingredients().stream()
                    .map(i -> i.items().findFirst().orElseThrow().value().getDefaultInstance()).toList();
            var reverse = new com.bmt.kaleidoscope_chinesefood.crafting.MortarInput(stacks.reversed());
            h.assertTrue(recipe.matches(reverse, h.getLevel()), "Order matters for " + holder.id());
            h.assertTrue(!recipe.assemble(reverse).isEmpty(), "Missing output for " + holder.id());
        }
        h.succeed();
    }

    @GameTest(maxTicks = 50)
    public void foodBalance(GameTestHelper h) {
        Item chili = ModItems.ROASTED_GREEN_CHILI;
        Item eggplant = ModItems.STEAMED_EGGPLANT;
        Item dish = ModItems.POUNDED_CHILI_EGGPLANT;
        checkFood(h, chili, com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.GREEN_CHILI);
        checkFood(h, eggplant, ModItems.EGGPLANT);
        checkFood(h, ModItems.POUNDED_CHILI, chili);
        checkFood(h, ModItems.POUNDED_CHILI_EGG, chili, ModItems.CENTURY_EGG);
        checkFood(h, ModItems.POUNDED_CHILI_AND_EGGPLANT, chili, eggplant);
        checkFood(h, ModItems.POUNDED_CHILI_POTATO, chili, Items.BAKED_POTATO);
        checkFood(h, ModItems.POUNDED_CHILI_BEEF, chili, Items.COOKED_BEEF);
        checkFood(h, dish, chili, ModItems.CENTURY_EGG, eggplant);
        checkFood(h, ModItems.POUNDED_CHILI_EGGPLANT_RICE, dish, com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.COOKED_RICE);
        h.succeed();
    }

    private static void checkFood(GameTestHelper h, Item output, Item... ingredients) {
        int nutrition = 0;
        float saturation = 0;
        for (Item ingredient : ingredients) {
            FoodProperties food = ingredient.getDefaultInstance().get(DataComponents.FOOD);
            h.assertTrue(food != null, "缺少食物属性 " + ingredient);
            nutrition += food.nutrition();
            saturation += food.saturation();
        }
        FoodProperties result = output.getDefaultInstance().get(DataComponents.FOOD);
        h.assertTrue(result != null, "缺少食物属性 " + output);
        h.assertTrue(result.nutrition() >= nutrition, output + " 的饥饿值低于原料合计 " + nutrition);
        h.assertTrue(result.saturation() >= saturation, output + " 的饱和度低于原料合计 " + saturation);
    }

    @GameTest(maxTicks = 50)
    public void fullInventory(GameTestHelper h) {
        var p = prepare(h, ModItems.ROASTED_GREEN_CHILI, ModItems.SALT);
        pound(h, p, 4);
        h.runAtTickTime(23, () -> {
            for (int i = 0; i < 36; i++) p.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL, 2));
            var pos = h.absolutePos(POS);
            p.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            h.useBlock(POS, p);
            h.assertTrue(p.getMainHandItem().getCount() == 1, "Expected one bowl to be consumed");
            h.assertItemEntityCountIs(ModItems.POUNDED_CHILI, POS, 3, 1);
            h.assertTrue(mortar(h).ingredients().isEmpty(), "Must not serve the same dish twice");
            h.succeed();
        });
    }

    private static Player prepare(GameTestHelper helper, Item... ingredients) {
        helper.setBlock(POS, ModBlocks.MORTAR);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item ingredient : ingredients) use(helper, player, ingredient);
        return player;
    }

    private static void use(GameTestHelper helper, Player player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item));
        helper.useBlock(POS, player);
    }

    private static MortarBlockEntity mortar(GameTestHelper helper) {
        return helper.getBlockEntity(POS, MortarBlockEntity.class);
    }

    private static void pound(GameTestHelper h, Player p, int count) {
        for (int i = 0; i < count; i++) {
            h.runAtTickTime(2 + i * 6, () -> use(h, p, Items.AIR));
        }
    }

    @GameTest(maxTicks = 70)
    public void rice(GameTestHelper h) {
        var p = prepare(h, ModItems.CENTURY_EGG, ModItems.ROASTED_GREEN_CHILI, ModItems.STEAMED_EGGPLANT);
        pound(h, p, 6);
        h.runAtTickTime(3, () -> {
            use(h, p, Items.AIR);
            h.assertTrue(mortar(h).hits() == 1 && mortar(h).target() == 6, "Recipe or cooldown");
        });
        h.runAtTickTime(34, () -> {
            h.assertTrue(mortar(h).ready(), "Should be ready");
            use(h, p, com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.COOKED_RICE);
            h.assertTrue(!mortar(h).rice().isEmpty() && p.getMainHandItem().isEmpty(), "Rice not consumed");
        });
        h.runAtTickTime(38, () -> use(h, p, Items.AIR));
        h.runAtTickTime(39, () -> {
            var be = mortar(h);
            var registry = h.getLevel().registryAccess();
            var tag = be.saveCustomOnly(registry);
            var copy = new MortarBlockEntity(be.getBlockPos(), be.getBlockState());
            copy.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, registry, tag));
            h.assertTrue(copy.hits() == 1 && copy.target() == 6 && copy.ingredients().size() == 3, "Lost progress");
            h.assertTrue(!copy.rice().isEmpty() && copy.preview().is(ModItems.POUNDED_CHILI_EGGPLANT), "Lost rice or preview");
        });
        h.runAtTickTime(44, () -> {
            use(h, p, Items.AIR);
            h.assertTrue(mortar(h).ingredients().isEmpty(), "Batch not cleared");
            h.assertTrue(p.getInventory().countItem(ModItems.POUNDED_CHILI_EGGPLANT_RICE) == 1, "Rice output");
            h.assertTrue(p.getInventory().countItem(Items.BOWL) == 0, "Duplicate bowl");
            h.succeed();
        });
    }

    @GameTest(maxTicks = 70)
    public void serveOnce(GameTestHelper h) {
        var p = prepare(h, ModItems.CENTURY_EGG, ModItems.ROASTED_GREEN_CHILI);
        var other = h.makeMockPlayer(GameType.SURVIVAL);
        pound(h, p, 4);
        h.runAtTickTime(22, () -> {
            use(h, p, Items.AIR);
            h.assertTrue(mortar(h).ready(), "Empty hand must not serve bowl food");
            use(h, p, Items.BOWL);
            use(h, other, Items.BOWL);
            h.assertTrue(p.getInventory().countItem(ModItems.POUNDED_CHILI_EGG) == 1, "Missing dish");
            h.assertTrue(other.getMainHandItem().is(Items.BOWL), "Second bowl consumed");
            h.assertTrue(other.getInventory().countItem(ModItems.POUNDED_CHILI_EGG) == 0, "Duplicate dish");
            h.succeed();
        });
    }

    @GameTest(maxTicks = 70)
    public void undoAndBreak(GameTestHelper h) {
        var p = prepare(h, ModItems.CENTURY_EGG);
        use(h, p, Items.AIR);
        h.assertTrue(mortar(h).hits() == 0, "Incomplete recipe");
        use(h, p, ModItems.ROASTED_GREEN_CHILI);
        use(h, p, Items.AIR);
        p.setShiftKeyDown(true);
        use(h, p, Items.AIR);
        h.assertTrue(mortar(h).target() == 0 && mortar(h).ingredients().size() == 2, "Cancel");
        use(h, p, Items.AIR);
        h.assertTrue(p.getInventory().countItem(ModItems.ROASTED_GREEN_CHILI) == 1, "Undo last input");
        h.destroyBlock(POS);
        h.assertItemEntityCountIs(ModItems.CENTURY_EGG, POS, 2, 1);
        h.assertItemEntityNotPresent(ModItems.POUNDED_CHILI_EGG, POS, 2);
        h.succeed();
    }
}
