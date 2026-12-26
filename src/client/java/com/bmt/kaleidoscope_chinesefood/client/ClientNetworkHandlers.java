package com.bmt.kaleidoscope_chinesefood.client;

import com.bmt.kaleidoscope_chinesefood.client.gui.TextEditScreen;
import com.bmt.kaleidoscope_chinesefood.compat.create.ContraptionBlockDataPayload;
import com.bmt.kaleidoscope_chinesefood.network.TextEditOpenS2CPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

/** 客户端网络接收器（S2C）：收到服务端请求后打开墙面文字编辑界面 */
public class ClientNetworkHandlers {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(com.bmt.kaleidoscope_chinesefood.network.FirecrackerBurst.TYPE, (burst, context) -> {
            Minecraft mc = context.client();
            mc.execute(() -> {
                if (mc.level == null) return;
                var explosion = new net.minecraft.world.item.component.FireworkExplosion(
                        net.minecraft.world.item.component.FireworkExplosion.Shape.BURST,
                        it.unimi.dsi.fastutil.ints.IntList.of(burst.color()),
                        it.unimi.dsi.fastutil.ints.IntList.of(), false, false);
                mc.level.createFireworks(burst.x(), burst.y(), burst.z(), 0, 0, 0, java.util.List.of(explosion));
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(TextEditOpenS2CPayload.TYPE, (payload, context) -> {
            Minecraft mc = context.client();
            mc.execute(() -> {
                if (mc.level == null || mc.player == null) {
                    return;
                }
                // 文字/上限/格数全部由服务端下发，不读客户端 BE，避免同步延迟导致显示上一个方块的内容
                // 26.1.2：Minecraft.setScreen 尚未移入 Gui（26.2 才移入）
                mc.setScreen(new TextEditScreen(
                        payload.pos(), payload.text(), payload.maxChars(), payload.segmentCount(), payload.vertical()
                ));
            });
        });
        // 1.2.0：Create 机械方块数据同步
        ClientPlayNetworking.registerGlobalReceiver(ContraptionBlockDataPayload.TYPE, (payload, context) -> {
            Minecraft mc = context.client();
            mc.execute(() -> ContraptionBlockDataHandler.handle(payload));
        });
    }
}
