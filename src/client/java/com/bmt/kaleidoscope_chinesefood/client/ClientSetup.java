package com.bmt.kaleidoscope_chinesefood.client;

import com.bmt.kaleidoscope_chinesefood.client.gui.FreezerScreen;
import com.bmt.kaleidoscope_chinesefood.client.renderer.CoupletBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.EnchantedPlateBlockEntityRenderer;
import com.bmt.kaleidoscope_chinesefood.client.renderer.HorizontalScrollBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.PickleJarRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.MortarRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.entity.KongmingLanternRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.entity.YellowCroakerRender;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModMenuTypes;
import com.bmt.kaleidoscope_chinesefood.inventory.FreezerMenu;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ClientSetup {
    public static void init() {
        registerFreezerScreen(ModMenuTypes.FREEZER_TOP_MENU, FreezerScreen::new);
        registerFreezerScreen(ModMenuTypes.FREEZER_BOTTOM_MENU, FreezerScreen::new);

        registerBlockEntityRenderer(ModBlockEntities.MORTAR, MortarRender::new);
        registerBlockEntityRenderer(ModBlockEntities.PICKLE_JAR, PickleJarRender::new);
        registerBlockEntityRenderer(ModBlockEntities.COUPLET_BLOCK_ENTITY, CoupletBlockEntityRender::new);
        registerBlockEntityRenderer(ModBlockEntities.HORIZONTAL_BANNER, HorizontalScrollBlockEntityRender::new);
        registerBlockEntityRenderer(ModBlockEntities.ENCHANTED_PLATE, EnchantedPlateBlockEntityRenderer::new);

        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.FIRECRACKER, ThrownItemRenderer::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.KONGMING_LANTERN, KongmingLanternRender::new);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.YELLOW_CROAKER, YellowCroakerRender::new);
    }

    private static void registerFreezerScreen(MenuType<FreezerMenu> type, ScreenConstructor<FreezerMenu, FreezerScreen> screen) {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), screen);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
            BlockEntityType<T> type, BlockEntityRendererProvider<T, S> renderer
    ) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), renderer);
    }
}
