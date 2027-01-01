package com.bmt.kaleidoscope_chinesefood.client;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.client.gui.FreezerScreen;
import com.bmt.kaleidoscope_chinesefood.client.renderer.block.CoupletBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.block.EnchantedPlateBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.block.HorizontalScrollBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.MortarRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.block.PickleJarBlockEntityRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.entity.KongmingLanternRender;
import com.bmt.kaleidoscope_chinesefood.client.renderer.entity.YellowCroakerRender;
import com.bmt.kaleidoscope_chinesefood.init.ModBlockEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.bmt.kaleidoscope_chinesefood.init.ModEntities;
import com.bmt.kaleidoscope_chinesefood.init.ModFoodBiteRegistry;
import com.bmt.kaleidoscope_chinesefood.init.ModMenuTypes;
import com.bmt.kaleidoscope_chinesefood.init.ModPlateRegistry;
import com.bmt.kaleidoscope_chinesefood.init.ModTea;
import com.bmt.kaleidoscope_chinesefood.integration.KaleidoscopeDollIntegration;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.MenuScreens;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class ClientSetup {
    public static void init() {
        MenuScreens.register(ModMenuTypes.FREEZER_TOP_MENU, FreezerScreen::new);
        MenuScreens.register(ModMenuTypes.FREEZER_BOTTOM_MENU, FreezerScreen::new);
        MortarRender.registerModels();
        BlockEntityRenderers.register(ModBlockEntities.MORTAR, MortarRender::new);
        BlockEntityRenderers.register(ModBlockEntities.PICKLE_JAR, PickleJarBlockEntityRender::new);
        EntityRendererRegistry.register(ModEntities.FIRECRACKER, ThrownItemRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.COUPLET, CoupletBlockEntityRender::new);
        BlockEntityRenderers.register(ModBlockEntities.HORIZONTAL_SCROLL, HorizontalScrollBlockEntityRender::new);
        BlockEntityRenderers.register(ModBlockEntities.ENCHANTED_PLATE, EnchantedPlateBlockEntityRender::new);
        EntityRendererRegistry.register(ModEntities.KONGMING_LANTERN, KongmingLanternRender::new);
        EntityRendererRegistry.register(ModEntities.YELLOW_CROAKER, YellowCroakerRender::new);
        registerBlockRenderLayers();
        registerDollIntegrationClient();
    }

    // 玩偶联动客户端侧：联动实体玩偶物品模型是 builtin/entity，需要注册动态渲染器
    // （DollEntityItemRender 引用隔离在 DollClientIntegration，玩偶缺席时该类永不加载）
    private static void registerDollIntegrationClient() {
        if (!KaleidoscopeDollIntegration.isIntegrated()) {
            return;
        }
        DollClientIntegration.register(KaleidoscopeDollIntegration.getEntityDollItems());
    }

    // 需要 cutout 渲染的方块通过 BlockRenderLayerMap 注册到 CUTOUT 层，避免透明像素渲染成不透明底色
    private static void registerBlockRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                ModBlocks.CANDIED_GOLDEN_APPLE_SKEWER_UPRIGHT,
                ModBlocks.CANDIED_GOLDEN_APPLE_SKEWER_SIDE,
                ModBlocks.EGGPLANT_CROP,
                ModBlocks.CORN_RISTRA,
                ModBlocks.BOWL_STACK,
                ModBlocks.SALT_BLOCK,
                ModBlocks.FIRECRACKER,
                ModBlocks.FU_CHARACTER,
                ModBlocks.KONGMING_LANTERN,
                ModBlocks.BAMBOO_STEAMED_EGG,
                ModBlocks.STRAW_BED
        );

        // 菜肴 / 盘子 / 茶杯 / 人偶方块由数据注册表驱动生成，按 id 从注册表反查后注册
        List<ResourceLocation> cutoutIds = new ArrayList<>(List.of(
                ModFoodBiteRegistry.SICHUAN_BOILED_PORK_SLICES,
                ModFoodBiteRegistry.SICHUAN_BOILED_FISH,
                ModFoodBiteRegistry.YELLOW_CROAKER_SOUP,
                ModFoodBiteRegistry.RED_RICE_ROLL,
                ModFoodBiteRegistry.YELLOW_CROAKER_TOFU_SOUP,
                ModFoodBiteRegistry.STEAMED_RICE_ROLLS,
                ModFoodBiteRegistry.FOUR_JOY_MEATBALLS,
                ModFoodBiteRegistry.STUFFED_EGGPLANT,
                ModPlateRegistry.GOLDEN_APPLE_PLATTER,
                ModPlateRegistry.ENCHANTED_GOLDEN_APPLE_PLATTER,
                ModTea.DIANHONG_TEA,
                ModTea.HK_MILK_TEA
        ));
        for (int i = 0; i <= 5; i++) {
            cutoutIds.add(KaleidoscopeChineseFood.id("doll_" + i));
        }
        for (ResourceLocation id : cutoutIds) {
            Block block = BuiltInRegistries.BLOCK.get(id);
            if (block != Blocks.AIR) {
                BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
            }
        }
    }
}
