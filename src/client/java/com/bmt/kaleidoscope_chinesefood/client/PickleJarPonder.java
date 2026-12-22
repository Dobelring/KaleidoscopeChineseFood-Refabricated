package com.bmt.kaleidoscope_chinesefood.client;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.PickleJarBlock;
import com.bmt.kaleidoscope_chinesefood.block.entity.PickleJarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModItems;
import com.zurrtum.create.catnip.math.Pointing;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.scene.SceneBuilder;
import com.zurrtum.create.client.ponder.api.scene.SceneBuildingUtil;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import static com.github.ysbbbbbb.kaleidoscopecookery.init.ModItems.LETTUCE;

final class PickleJarPonder implements PonderPlugin {
    static void register() {
        PonderIndex.addPlugin(new PickleJarPonder());
    }

    @Override
    public String getModId() {
        return KaleidoscopeChineseFood.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        helper.forComponents(KaleidoscopeChineseFood.id("pickle_jar"))
                .addStoryBoard("pickle_jar/introduction", PickleJarPonder::introduction);
    }

    private static void introduction(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("pickle_jar", "Pickle Jar");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        BlockPos pos = util.grid().at(2, 1, 2);
        var top = util.vector().blockSurface(pos, Direction.UP);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.idle(25);
        scene.overlay().showText(60).text("Sneak and right-click to open the jar").pointAt(top).placeNearTarget();
        scene.overlay().showControls(top, Pointing.DOWN, 35).rightClick().whileSneaking();
        scene.idle(10);
        scene.world().modifyBlock(pos, state -> state.setValue(PickleJarBlock.OPEN, true), false);
        scene.idle(55);
        scene.addKeyframe();
        scene.overlay().showText(75).text("Insert four of each ingredient").pointAt(top).placeNearTarget();
        ItemStack[] ingredients = {new ItemStack(ModItems.SALT, 4), new ItemStack(LETTUCE, 4), new ItemStack(ModItems.SALT, 4)};
        for (int i = 0; i < ingredients.length; i++) {
            int slot = i;
            scene.overlay().showControls(top, Pointing.DOWN, 25).rightClick().withItem(ingredients[i]);
            scene.idle(8);
            scene.world().modifyBlockEntity(pos, PickleJarBlockEntity.class,
                    jar -> jar.inventory.setStackInSlot(slot, ingredients[slot].copy()));
            scene.idle(22);
        }
        scene.addKeyframe();
        scene.overlay().showText(55).text("Sneak and close the jar").pointAt(top).placeNearTarget();
        scene.overlay().showControls(top, Pointing.DOWN, 35).rightClick().whileSneaking();
        scene.idle(10);
        scene.world().modifyBlock(pos, state -> state.setValue(PickleJarBlock.OPEN, false)
                .setValue(PickleJarBlock.FERMENTING, true), false);
        scene.idle(50);
        scene.overlay().showText(60).text("Wait for fermentation").placeNearTarget();
        scene.idle(65);
        scene.world().modifyBlockEntity(pos, PickleJarBlockEntity.class, jar -> {
            jar.inventory.clearContent();
            jar.inventory.setStackInSlot(0, new ItemStack(ModItems.CHINESE_SAUERKRAUT, 4));
        });
        scene.world().modifyBlock(pos, state -> state.setValue(PickleJarBlock.FERMENTING, false)
                .setValue(PickleJarBlock.DONE, true).setValue(PickleJarBlock.OPEN, true), false);
        scene.addKeyframe();
        scene.overlay().showText(60).text("Open the jar and take the result").pointAt(top).placeNearTarget();
        scene.overlay().showControls(top, Pointing.DOWN, 35).rightClick();
        scene.idle(30);
        scene.world().modifyBlockEntity(pos, PickleJarBlockEntity.class, jar -> jar.inventory.clearContent());
        scene.overlay().showControls(top, Pointing.DOWN, 35).withItem(new ItemStack(ModItems.CHINESE_SAUERKRAUT, 4));
        scene.idle(45);
    }
}
