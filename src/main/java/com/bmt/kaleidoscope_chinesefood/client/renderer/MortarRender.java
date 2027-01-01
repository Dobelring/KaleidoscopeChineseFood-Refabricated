package com.bmt.kaleidoscope_chinesefood.client.renderer;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class MortarRender implements BlockEntityRenderer<MortarBlockEntity> {
    // 固定投料位置，为倾斜的木杵留出空间。
    private record InputPose(float yaw, float radius, float height, float pitch, float roll, float size) {}
    private static final InputPose[] INPUT_POSES = {
            new InputPose(-95, 3.4F, 5.25F, 40, -35, 4.9F),
            new InputPose(-22, 3.4F, 5.25F, 40, -35, 4.9F),
            new InputPose(-165, 3.6F, 5.72F, 80, -27, 4.3F),
            new InputPose(40, 3.68F, 5.72F, 53, -25, 4.3F)
    };

    private static final Set<String> FOOD_MODELS = Set.of(
            "pounded_chili", "pounded_chili_egg", "pounded_chili_and_eggplant", "pounded_chili_eggplant",
            "pounded_chili_potato", "pounded_chili_beef");

    private static final ResourceLocation PESTLE = KaleidoscopeChineseFood.id("item/mortar_pestle");
    private static final ResourceLocation RICE = KaleidoscopeChineseFood.id("block/mortar/rice");
    private static final ResourceLocation MIXED_RICE = KaleidoscopeChineseFood.id("block/mortar/mixed_rice");
    private static final ResourceLocation GUI_BOWL = KaleidoscopeChineseFood.id("item/mortar_recipe_bowl");
    private static final ResourceLocation GUI_PESTLE = KaleidoscopeChineseFood.id("item/mortar_recipe_pestle");
    private static final ItemStack DISPLAY = new ItemStack(ModBlocks.MORTAR);

    public MortarRender(BlockEntityRendererProvider.Context context) {}

    public static void registerModels() {
        ModelLoadingPlugin.register(context -> {
            context.addModels(PESTLE, RICE, MIXED_RICE, GUI_BOWL, GUI_PESTLE);
            for (var name : FOOD_MODELS) context.addModels(KaleidoscopeChineseFood.id("block/mortar/" + name));
        });
    }

    public static void drawRecipe(PoseStack pose, MultiBufferSource buffers) {
        pose.pushPose();
        pose.translate(72, 29, 100);
        pose.scale(48, -48, 48);
        drawModel(GUI_BOWL, ItemDisplayContext.GUI, 0xf000f0, pose, buffers);
        drawModel(GUI_PESTLE, ItemDisplayContext.GUI, 0xf000f0, pose, buffers);
        pose.popPose();
    }

    private static void drawModel(ResourceLocation id, ItemDisplayContext context, int light, PoseStack pose,
                                  MultiBufferSource buffers) {
        var renderer = Minecraft.getInstance().getItemRenderer();
        var model = renderer.getItemModelShaper().getModelManager().getModel(id);
        renderer.render(DISPLAY, context, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
    }

    @Override public int getViewDistance() { return 32; }

    @Override
    public void render(MortarBlockEntity be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        var level = be.getLevel();
        if (level == null) return;
        long age = level.getGameTime() - be.lastHit();
        float phase = Mth.clamp((age + partial) / MortarBlockEntity.HIT_INTERVAL, 0F, 1F);
        float swing = (float)Math.sin(Math.PI * phase);
        float lift = swing * (float)(1.2 + 2.2 * Math.sin(phase * Math.PI * 2));
        float tilt = -32F + 26F * swing;
        float turn = 20F + ((be.lastHit() % 13) - 6) * 4 * swing;
        boolean hasRice = !be.rice().isEmpty();
        // 木杵落下时摊开食材，拌饭的下一击直接出餐。
        float spread = Mth.clamp((phase - 0.3F) * 2F, 0F, 1F);
        spread = spread * spread * (3F - 2F * spread);
        float riceSpread = hasRice && be.hits() > 0 ? spread : 0;
        float progress = hasRice ? 1 : 0;
        if (!hasRice && be.hits() > 0 && be.target() > 0) {
            progress = (be.hits() - 1 + spread) / be.target();
        }
        List<ItemStack> ingredients = be.ingredients();
        ItemStack food = be.preview();
        var id = BuiltInRegistries.ITEM.getKey(food.getItem());
        boolean customFood = id.getNamespace().equals(KaleidoscopeChineseFood.MODID) && FOOD_MODELS.contains(id.getPath());
        ResourceLocation foodModel = customFood ? id.withPrefix("block/mortar/") : null;
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.scale(1F / 16, 1F / 16, 1F / 16);
        if (progress > 0) {
            float width = 0.64F + 0.36F * progress;
            draw(food, foodModel, light, pose, buffers, 0, 3.55F + progress * 2.2F, 0, 0,
                    customFood ? 0 : 90, 0, width * (customFood ? 16 : 9));
        }
        for (int i = 0; progress < 1 && i < ingredients.size(); i++) {
            InputPose slot = INPUT_POSES[i];
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(slot.yaw()));
            draw(ingredients.get(i), null, light, pose, buffers, 0, slot.height() + progress, slot.radius(),
                    0, slot.pitch(), slot.roll(), slot.size() * (1 - 0.74F * progress));
            pose.popPose();
        }
        if (hasRice) {
            draw(DISPLAY, riceSpread > 0 ? MIXED_RICE : RICE, light, pose, buffers, 0, 7.05F - 0.43F * riceSpread,
                    0, 0, 0, 0, 11 + 5 * riceSpread);
        }
        draw(DISPLAY, PESTLE, light, pose, buffers, 0, 3.68F + lift + progress * 1.2F, 0, turn, 0, tilt, 16);
        pose.popPose();
    }

    private static void draw(ItemStack item, ResourceLocation model, int light, PoseStack pose, MultiBufferSource buffers,
                             float x, float y, float z, float yaw, float pitch, float roll, float size) {
        if (item.isEmpty()) return;
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(size, size, size);
        if (model != null) {
            drawModel(model, ItemDisplayContext.NONE, light, pose, buffers);
        } else {
            var minecraft = Minecraft.getInstance();
            minecraft.getItemRenderer().renderStatic(item, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                    pose, buffers, minecraft.level, 0);
        }
        pose.popPose();
    }
}
