package com.bmt.kaleidoscope_chinesefood;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.network.chat.Component;

public class ModBuiltInResourcePacks {
    public static void register() {
        ModContainer container = FabricLoader.getInstance().getModContainer(KaleidoscopeChineseFood.MODID).orElse(null);
        if (container == null) {
            return;
        }

        // 原：PackType.CLIENT_RESOURCES / required=false / PackSource.BUILT_IN
        ResourceManagerHelper.registerBuiltinResourcePack(
            KaleidoscopeChineseFood.id("old_fridge"),
            container,
            Component.translatable("resourcepack.kaleidoscope_chinesefood.old_fridge"),
            ResourcePackActivationType.NORMAL
        );
    }
}
