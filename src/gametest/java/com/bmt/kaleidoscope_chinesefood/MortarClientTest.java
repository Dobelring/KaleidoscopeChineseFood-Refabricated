package com.bmt.kaleidoscope_chinesefood;

import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.effect.SpicyEffect;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModEffects;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class MortarClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (var world = context.worldBuilder().create()) {
            var connection = world.getConnection();
            var server = world.getServer();
            server.runCommand("fill -6 199 -6 6 199 6 minecraft:spruce_planks");
            server.runCommand("tp @p 1.24 200 -0.95 27 37");
            server.runCommand("time set noon");
            connection.waitForChunksDownload();
            var pos = new BlockPos(0, 200, 0);
            server.runOnServer(s -> {
                var level = connection.getServerLevel();
                level.setBlockAndUpdate(pos, ModBlocks.MORTAR.defaultBlockState());
            });
            context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity);
            context.runOnClient(mc -> mc.options.fov().set(43));
            context.getInput().pressKey(options -> options.keyToggleGui);
            context.waitTicks(15);
            context.takeScreenshot("mortar-empty");
            Item[] items = {ModItems.ROASTED_GREEN_CHILI, ModItems.CENTURY_EGG, ModItems.STEAMED_EGGPLANT, ModItems.SALT};
            for (int i = 0; i < items.length; i++) {
                Item item = items[i];
                int count = i + 1;
                server.runOnServer(s -> {
                    var level = connection.getServerLevel();
                    var player = connection.getServerPlayer();
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                    ((MortarBlockEntity)level.getBlockEntity(pos)).interact(level, player);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                });
                context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && be.ingredients().size() == count);
                context.waitTicks(5);
                context.takeScreenshot("mortar-inputs-" + count);
            }
            server.runCommand("tp @p 0.58 201 0.34 27 85");
            context.waitTicks(15);
            context.takeScreenshot("mortar-inputs-top");
            server.runCommand("tp @p 1.24 200 -0.95 27 37");
            context.waitTicks(10);
            server.runOnServer(s -> {
                var level = connection.getServerLevel();
                var player = connection.getServerPlayer();
                player.setShiftKeyDown(true);
                ((MortarBlockEntity)level.getBlockEntity(pos)).interact(level, player);
                player.setShiftKeyDown(false);
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            });
            context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && be.ingredients().size() == 3);
            context.getInput().holdKey(options -> options.keyUse);
            try {
                context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && be.ready(), 100);
            } finally {
                context.getInput().releaseKey(options -> options.keyUse);
            }
            context.waitTicks(30);
            context.takeScreenshot("mortar-ready");
            server.runOnServer(s -> {
                var level = connection.getServerLevel();
                var player = connection.getServerPlayer();
                player.setItemInHand(InteractionHand.MAIN_HAND,
                        new ItemStack(com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.COOKED_RICE));
                ((MortarBlockEntity)level.getBlockEntity(pos)).interact(level, player);
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            });
            context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && !be.rice().isEmpty());
            context.waitTicks(12);
            context.takeScreenshot("mortar-rice");
            context.getInput().pressKey(options -> options.keyUse);
            context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && be.hits() == 1);
            context.waitTicks(30);
            context.takeScreenshot("mortar-mixed");
            context.getInput().pressKey(options -> options.keyUse);
            context.waitFor(mc -> mc.level.getBlockEntity(pos) instanceof MortarBlockEntity be && be.ingredients().isEmpty());
            context.getInput().pressKey(options -> options.keyToggleGui);
            context.restoreDefaultGameOptions();
            server.runCommand("gamemode survival @p");
            server.runOnServer(s -> new ItemStack(ModItems.POUNDED_CHILI_EGGPLANT_RICE)
                    .finishUsingItem(connection.getServerLevel(), connection.getServerPlayer()));
            context.waitFor(mc -> mc.player.hasEffect(ModEffects.SPICY) && mc.player.hasEffect(ModEffects.HARVEST), 100);
            context.waitTicks(30);
            context.takeScreenshot("spicy-idle");
            server.runCommand("damage @p 1 minecraft:generic");
            context.waitFor(mc -> SpicyEffect.isActive(mc.player)
                    && Math.abs(mc.player.getAttributeValue(Attributes.BLOCK_BREAK_SPEED) - 3.0) < 0.0001
                    && Hud.getMobEffectSprite(ModEffects.SPICY).getPath().equals("mob_effect/spicy_active"), 100);
            context.waitTicks(3);
            context.takeScreenshot("spicy-active");
            server.runCommand("effect clear @p kaleidoscope_chinesefood:spicy");
            context.waitFor(mc -> !SpicyEffect.isActive(mc.player)
                    && mc.player.getAttributeValue(Attributes.BLOCK_BREAK_SPEED) == 1
                    && mc.player.hasEffect(ModEffects.HARVEST), 100);
            context.runOnClient(mc -> {
                var jei = mezz.jei.common.Internal.getJeiRuntime();
                var type = jei.getRecipeManager().getRecipeType(KaleidoscopeChineseFood.id("mortar")).orElseThrow();
                jei.getGuiRuntime().getRecipesGui().showTypes(java.util.List.of(type));
            });
            context.waitTicks(12);
            context.takeScreenshot("mortar-recipes");
            for (var dish : new Item[]{ModItems.POUNDED_CHILI_EGGPLANT, ModItems.POUNDED_CHILI_EGGPLANT_RICE}) {
                context.runOnClient(mc -> {
                    var jei = mezz.jei.common.Internal.getJeiRuntime();
                    var focus = jei.getJeiHelpers().getFocusFactory().createFocus(
                            mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, mezz.jei.api.constants.VanillaTypes.ITEM_STACK,
                            new ItemStack(dish));
                    jei.getGuiRuntime().getRecipesGui().show(focus);
                });
                context.waitTicks(8);
                context.takeScreenshot(dish == ModItems.POUNDED_CHILI_EGGPLANT ? "mortar-bowl" : "mortar-rice-recipe");
            }
        }
    }
}
