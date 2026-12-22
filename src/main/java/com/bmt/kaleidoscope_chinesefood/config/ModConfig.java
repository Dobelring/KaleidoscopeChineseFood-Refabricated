package com.bmt.kaleidoscope_chinesefood.config;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public class ModConfig {
    public static final ModConfigSpec SPEC;
    public static final BooleanValue ENABLE_CUSTOM_PACKS;
    public static void init() {
        ConfigRegistry.INSTANCE.register(KaleidoscopeChineseFood.MODID, net.neoforged.fml.config.ModConfig.Type.COMMON, SPEC);
    }

    static {
        Builder BUILDER = new Builder();
        BUILDER.push("Compatibility Settings");
        ENABLE_CUSTOM_PACKS = BUILDER.comment("是否启用模糊烹饪配方").define("enableCustomPacks", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
