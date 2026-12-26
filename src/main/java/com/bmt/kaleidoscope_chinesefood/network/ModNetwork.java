package com.bmt.kaleidoscope_chinesefood.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * 网络层注册（common 源集，客户端与服务端都会执行）：
 * 载荷编解码器注册 + 服务端侧 C2S 接收器。
 * 客户端侧 S2C 接收器在客户端入口点注册（见 ClientNetworkHandlers）。
 */
public class ModNetwork {
   public static void register() {
      PayloadTypeRegistry.playS2C().register(FirecrackerBurst.TYPE, FirecrackerBurst.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(TextEditOpenS2CPayload.TYPE, TextEditOpenS2CPayload.STREAM_CODEC);
      PayloadTypeRegistry.playC2S().register(TextEditUpdateC2SPayload.TYPE, TextEditUpdateC2SPayload.STREAM_CODEC);

      ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> TextEditSessions.clear(handler.player));
      ServerPlayNetworking.registerGlobalReceiver(
         TextEditUpdateC2SPayload.TYPE,
         (payload, context) -> context.server().execute(() -> TextEditUpdateC2SPayload.handle(payload, context.player()))
      );
   }

   public static void sendToPlayer(TextEditOpenS2CPayload msg, ServerPlayer player) {
      if (TextEditSessions.open(player, msg.pos())) {
         ServerPlayNetworking.send(player, msg);
      }
   }
}
