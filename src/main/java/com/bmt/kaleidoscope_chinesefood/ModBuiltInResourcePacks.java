package com.bmt.kaleidoscope_chinesefood;

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public class ModBuiltInResourcePacks {
    public static void register() {
        boolean oldFridge = ResourceLoader.registerBuiltinPack(
                KaleidoscopeChineseFood.id("old_fridge"),
                FabricLoader.getInstance().getModContainer(KaleidoscopeChineseFood.MODID).orElseThrow(),
                Component.translatable("resourcepack.kaleidoscope_chinesefood.old_fridge"),
                PackActivationType.NORMAL
        );
        if (!oldFridge) {
            KaleidoscopeChineseFood.LOGGER.warn("Built-in resource pack old_fridge failed to register");
        }
    }
}
