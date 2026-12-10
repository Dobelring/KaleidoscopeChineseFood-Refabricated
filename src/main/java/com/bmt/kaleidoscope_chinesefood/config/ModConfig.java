package com.bmt.kaleidoscope_chinesefood.config;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import fuzs.forgeconfigapiport.fabric.api.v6.ConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;
import fuzs.forgeconfigapiport.fabric.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

/**
 * 新增 instantSmeltingOnlyOres（瞬间熔炼仅对矿石生效，默认关）。
 */
public class ModConfig {
    public static final ModConfigSpec SPEC;
    public static final BooleanValue INSTANT_SMELTING_ONLY_ORES;
    public static boolean instantSmeltingOnlyOres = false;

    public static void init() {
        String modId = KaleidoscopeChineseFood.MODID;
        ConfigRegistry.INSTANCE.register(modId, Type.LOCAL, SPEC, modId + "-common.toml");
        ModConfigEvents.loading(modId).register(ModConfig::refresh);
        ModConfigEvents.reloading(modId).register(ModConfig::refresh);
    }

    private static void refresh(fuzs.forgeconfigapiport.fabric.fml.config.ModConfig config) {
        if (config.getType() == Type.LOCAL) {
            instantSmeltingOnlyOres = INSTANT_SMELTING_ONLY_ORES.get();
        }
    }

    static {
        Builder BUILDER = new Builder();
        BUILDER.push("Compatibility Settings");
        INSTANT_SMELTING_ONLY_ORES = BUILDER.comment("instantSmeltingOnlyOres: instant smelting effect only applies to ore blocks (default false)").define("instantSmeltingOnlyOres", false);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
