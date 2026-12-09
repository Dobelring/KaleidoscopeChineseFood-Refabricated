package com.bmt.kaleidoscope_chinesefood;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModBuiltInResourcePacks {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModBuiltInResourcePacks.class);

    public static void register() {
        boolean fridgePack = ResourceManagerHelper.registerBuiltinResourcePack(
                KaleidoscopeChineseFood.id("old_fridge"),
                FabricLoader.getInstance().getModContainer(KaleidoscopeChineseFood.MODID).orElseThrow(),
                Component.translatable("resourcepack.kaleidoscope_chinesefood.old_fridge"),
                ResourcePackActivationType.NORMAL
        );
        if (!fridgePack) {
            LOGGER.warn("[KCF] Failed to register builtin resource pack old_fridge (folder resourcepacks/old_fridge missing)");
        }
    }
}
