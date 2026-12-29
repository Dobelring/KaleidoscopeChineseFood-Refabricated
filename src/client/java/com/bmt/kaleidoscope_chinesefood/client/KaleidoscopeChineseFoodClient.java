package com.bmt.kaleidoscope_chinesefood.client;

import com.bmt.kaleidoscope_chinesefood.client.light.DynamicLightEvents;
import com.bmt.kaleidoscope_chinesefood.config.ClientConfig;
import com.bmt.kaleidoscope_chinesefood.compat.ponder.PickleJarPonderPlugin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class KaleidoscopeChineseFoodClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientConfig.init();
        ClientSetup.init();
        ClientNetworkHandlers.register();
        // 动态光引擎(原 DynamicLightEvents 的 ClientTickEvent.Post 订阅)
        DynamicLightEvents.register();
        if (FabricLoader.getInstance().isModLoaded("ponder")) {
            PickleJarPonderPlugin.init();
        }
    }
}
