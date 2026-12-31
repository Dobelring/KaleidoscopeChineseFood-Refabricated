package com.bmt.kaleidoscope_chinesefood.client.renderer;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.block.entity.MortarBlockEntity;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class MortarRender implements BlockEntityRenderer<MortarBlockEntity, MortarRender.State> {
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

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState pestle = new ItemStackRenderState();
        final ItemStackRenderState food = new ItemStackRenderState();
        final ItemStackRenderState rice = new ItemStackRenderState();
        final ItemStackRenderState[] inputs = {new ItemStackRenderState(), new ItemStackRenderState(),
                new ItemStackRenderState(), new ItemStackRenderState()};
        int count;
        float progress, riceSpread, lift, tilt, turn;
        boolean customFood;
    }

    private final ItemModelResolver models;
    // 首次加载资源时物品组件尚未绑定，按需创建展示物品。
    private final Map<String, ItemStack> displayStacks = new HashMap<>();

    public MortarRender(BlockEntityRendererProvider.Context context) { models = context.itemModelResolver(); }

    private ItemStack model(String path) {
        return displayStacks.computeIfAbsent(path, MortarRender::createModel);
    }

    private static ItemStack createModel(String path) {
        ItemStack stack = new ItemStack(ModBlocks.MORTAR);
        stack.set(DataComponents.ITEM_MODEL, KaleidoscopeChineseFood.id(path));
        return stack;
    }

    @Override public State createRenderState() { return new State(); }
    @Override public int getViewDistance() { return 32; }

    @Override
    public void extractRenderState(MortarBlockEntity be, State state, float partial, Vec3 camera, @Nullable CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partial, camera, overlay);
        var level = be.getLevel();
        if (level == null) return;
        long age = level.getGameTime() - be.lastHit();
        float phase = Math.clamp((age + partial) / MortarBlockEntity.HIT_INTERVAL, 0F, 1F);
        float swing = (float)Math.sin(Math.PI * phase);
        state.lift = swing * (float)(1.2 + 2.2 * Math.sin(phase * Math.PI * 2));
        state.tilt = -32F + 26F * swing;
        state.turn = 20F + ((be.lastHit() % 13) - 6) * 4 * swing;
        boolean hasRice = !be.rice().isEmpty();
        // 木杵落下时摊开食材，拌饭的下一击直接出餐。
        float spread = Math.clamp((phase - 0.3F) * 2F, 0F, 1F);
        spread = spread * spread * (3F - 2F * spread);
        state.riceSpread = hasRice && be.hits() > 0 ? spread : 0;
        state.progress = hasRice ? 1 : 0;
        if (!hasRice && be.hits() > 0 && be.target() > 0) {
            state.progress = (be.hits() - 1 + spread) / be.target();
        }
        models.updateForTopItem(state.pestle, model("mortar_pestle"), ItemDisplayContext.NONE, level, null, 0);
        List<ItemStack> ingredients = be.ingredients();
        state.count = state.progress >= 1 ? 0 : ingredients.size();
        for (int i = 0; i < state.count; i++) {
            models.updateForTopItem(state.inputs[i], ingredients.get(i), ItemDisplayContext.NONE, level, null, i);
        }
        ItemStack food = be.preview();
        state.customFood = false;
        if (!food.isEmpty()) {
            var id = BuiltInRegistries.ITEM.getKey(food.getItem());
            if (id.getNamespace().equals(KaleidoscopeChineseFood.MODID) && FOOD_MODELS.contains(id.getPath())) {
                food = model("mortar/" + id.getPath());
                state.customFood = true;
            }
        }
        models.updateForTopItem(state.food, food, ItemDisplayContext.NONE, level, null, 0);
        String riceModel = state.riceSpread > 0 ? "mortar/mixed_rice" : "mortar/rice";
        models.updateForTopItem(state.rice, hasRice ? model(riceModel) : ItemStack.EMPTY, ItemDisplayContext.NONE, level, null, 0);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.scale(1F / 16, 1F / 16, 1F / 16);
        float p = state.progress;
        if (p > 0) {
            float width = 0.64F + 0.36F * p;
            draw(state.food, state.lightCoords, pose, nodes, 0, 3.55F + p * 2.2F, 0, 0,
                    state.customFood ? 0 : 90, 0, width * (state.customFood ? 16 : 9));
        }
        for (int i = 0; i < state.count; i++) {
            InputPose slot = INPUT_POSES[i];
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(slot.yaw()));
            draw(state.inputs[i], state.lightCoords, pose, nodes, 0, slot.height() + p, slot.radius(),
                    0, slot.pitch(), slot.roll(), slot.size() * (1 - 0.74F * p));
            pose.popPose();
        }
        if (!state.rice.isEmpty()) {
            draw(state.rice, state.lightCoords, pose, nodes, 0, 7.05F - 0.43F * state.riceSpread,
                    0, 0, 0, 0, 11 + 5 * state.riceSpread);
        }
        draw(state.pestle, state.lightCoords, pose, nodes, 0, 3.68F + state.lift + p * 1.2F, 0, state.turn, 0, state.tilt, 16);
        pose.popPose();
    }

    private static void draw(ItemStackRenderState item, int light, PoseStack pose, SubmitNodeCollector nodes,
                             float x, float y, float z, float yaw, float pitch, float roll, float size) {
        if (item.isEmpty()) return;
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.scale(size, size, size);
        item.submit(pose, nodes, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
