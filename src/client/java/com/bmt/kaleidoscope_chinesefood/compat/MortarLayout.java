package com.bmt.kaleidoscope_chinesefood.compat;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import com.bmt.kaleidoscope_chinesefood.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 三个配方查看器共用坐标。碗或米饭放在箭头上方，不占用原料格。 */
public final class MortarLayout {
    public static final int WIDTH = 148, HEIGHT = 70;
    public static final int OUTPUT_X = 121, OUTPUT_Y = 40;
    private static final int ARROW = 0xff8b8b8b;
    private static final ItemStack MODEL = new ItemStack(ModBlocks.MORTAR);

    static {
        MODEL.set(DataComponents.ITEM_MODEL, KaleidoscopeChineseFood.id("mortar/recipe"));
    }

    private MortarLayout() {}

    public static int x(int index, int ingredients) {
        return index < ingredients ? 6 + index % 2 * 18 : 107;
    }

    public static int y(int index, int ingredients) {
        return index < ingredients ? 12 + index / 2 * 18 : 2;
    }

    public static void draw(GuiGraphicsExtractor gui, Component steps) {
        for (int i = 0; i < 4; i++) slot(gui, x(i, 4), y(i, 4));
        slot(gui, OUTPUT_X, OUTPUT_Y);

        gui.pose().pushMatrix();
        gui.pose().translate(48, 5).scale(3.0F);
        gui.fakeItem(MODEL, 0, 0);
        gui.pose().popMatrix();

        int center = OUTPUT_X + 8;
        gui.fill(100, 19, center + 2, 22, ARROW);
        gui.fill(center - 1, 22, center + 2, 28, ARROW);
        for (int half = 7; half >= 0; half--) {
            int y = 35 - half;
            gui.fill(center - half, y, center + half + 1, y + 1, ARROW);
        }
        var font = Minecraft.getInstance().font;
        gui.text(font, steps, (WIDTH - font.width(steps)) / 2, 59, 0xff555555, false);
    }

    private static void slot(GuiGraphicsExtractor gui, int x, int y) {
        gui.fill(x - 1, y - 1, x + 17, y + 17, 0xff8b8b8b);
        gui.fill(x - 1, y - 1, x + 16, y, 0xff373737);
        gui.fill(x - 1, y, x, y + 16, 0xff373737);
        gui.fill(x, y + 16, x + 17, y + 17, 0xffffffff);
        gui.fill(x + 16, y, x + 17, y + 16, 0xffffffff);
    }
}
