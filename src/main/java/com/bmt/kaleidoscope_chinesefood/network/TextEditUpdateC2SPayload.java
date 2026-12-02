package com.bmt.kaleidoscope_chinesefood.network;

import com.bmt.kaleidoscope_chinesefood.KaleidoscopeChineseFood;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;

/** 客户端 → 服务端：提交编辑后的墙面文字（服务端做距离与长度校验） */
public record TextEditUpdateC2SPayload(BlockPos pos, String text) implements CustomPacketPayload {
   public static final Type<TextEditUpdateC2SPayload> TYPE = new Type<>(KaleidoscopeChineseFood.id("text_edit_update"));
   public static final StreamCodec<FriendlyByteBuf, TextEditUpdateC2SPayload> STREAM_CODEC = new StreamCodec<FriendlyByteBuf, TextEditUpdateC2SPayload>() {
      public TextEditUpdateC2SPayload decode(FriendlyByteBuf buf) {
         return new TextEditUpdateC2SPayload(buf.readBlockPos(), buf.readUtf(2048));
      }

      public void encode(FriendlyByteBuf buf, TextEditUpdateC2SPayload msg) {
         buf.writeBlockPos(msg.pos());
         buf.writeUtf(msg.text(), 2048);
      }
   };

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(TextEditUpdateC2SPayload payload, ServerPlayer player) {
      TextEditSessions.submit(player, payload.pos(), payload.text());
   }
}
