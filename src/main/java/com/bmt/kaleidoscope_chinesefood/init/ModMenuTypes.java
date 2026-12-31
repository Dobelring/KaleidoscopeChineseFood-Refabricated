package com.bmt.kaleidoscope_chinesefood.init;

import com.bmt.kaleidoscope_chinesefood.client.menu.FreezerMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class ModMenuTypes {
    // 打开冰箱时从数据包读取容量。
    public static final ExtendedScreenHandlerType<FreezerMenu> FREEZER_MENU = new ExtendedScreenHandlerType<>(FreezerMenu::new);

    public ModMenuTypes() {
    }

    public static void registerMenuTypes() {
        Registry.register(BuiltInRegistries.MENU, new ResourceLocation("kaleidoscope_chinesefood", "freezer_menu"), FREEZER_MENU);
    }
}
