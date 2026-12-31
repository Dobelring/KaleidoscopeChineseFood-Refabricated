package com.bmt.kaleidoscope_chinesefood.compat.ponder;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.resources.ResourceLocation;

public final class PickleJarPonderPlugin implements PonderPlugin {
    private static final ResourceLocation COMPONENT = KaleidoscopeChineseFood.id("pickle_jar");

    public static void init() {
        PonderIndex.addPlugin(new PickleJarPonderPlugin());
    }

    @Override
    public String getModId() {
        return KaleidoscopeChineseFood.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(COMPONENT).addStoryBoard("pickle_jar/introduction", PickleJarScenes::introduction);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        // 仅在厨房提供 Ponder 插件时添加分类。
        ResourceLocation tag = ResourceLocation.fromNamespaceAndPath("kaleidoscope_cookery", "kitchen_blocks");
        if (PonderIndex.streamPlugins().anyMatch(plugin -> tag.getNamespace().equals(plugin.getModId()))) {
            helper.addToTag(tag).add(COMPONENT);
        }
    }
}
