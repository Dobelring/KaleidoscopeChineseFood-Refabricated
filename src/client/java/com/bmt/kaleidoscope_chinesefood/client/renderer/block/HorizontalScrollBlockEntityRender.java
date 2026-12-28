package com.bmt.kaleidoscope_chinesefood.client.renderer.block;

import com.bmt.kaleidoscope_chinesefood.block.HorizontalScrollBlock;
import com.bmt.kaleidoscope_chinesefood.block.entity.HorizontalScrollBlockEntity;
import com.bmt.kaleidoscope_chinesefood.client.renderer.GlyphMetrics;
import com.bmt.kaleidoscope_chinesefood.config.ClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * 1.1.11 重构：只由分组锚点（owner）渲染整段文字，发光态走 8x 描边。
 * 渲染参数沿用移植版既有的 ClientConfig 滑条（默认值已对齐官方 1.1.11 调参）。
 */
public class HorizontalScrollBlockEntityRender implements BlockEntityRenderer<HorizontalScrollBlockEntity> {
   private static final ResourceLocation COUPLET_FONT = ResourceLocation.fromNamespaceAndPath("kaleidoscope_chinesefood", "couplet_font");
   private static final int GLOW_COLOR = 15789004;
   private static final int GLOW_LIGHT = 15728880;
   private final Font font;

   public HorizontalScrollBlockEntityRender(Context context) {
      this.font = context.getFont();
   }

   public void render(
      HorizontalScrollBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay
   ) {
      BlockState state = blockEntity.getBlockState();
      if (blockEntity.getOwnerPos().equals(blockEntity.getBlockPos())) {
         String text = blockEntity.getTruncatedLine(0);
         if (text != null && !text.isBlank()) {
            int totalWidth = blockEntity.getSegmentCount();
            boolean glowing = blockEntity.isGlowing();
            Direction facing = (Direction)state.getValue(HorizontalScrollBlock.FACING);
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.translate(0.0, 0.0, -0.48);
            float scale = ClientConfig.BANNER_TEXT_SCALE;
            poseStack.scale(scale, -scale, scale);
            float charWidth = ClientConfig.BANNER_CHAR_WIDTH;
            // 旧版水平偏移默认值包含拼接补偿，只保留玩家相对默认值的微调。
            float offset = switch (totalWidth) {
               case 1 -> ClientConfig.BANNER_SINGLE_OFFSET - ClientConfig._BANNER_SINGLE_OFFSET.getDefault().floatValue();
               case 2 -> ClientConfig.BANNER_DOUBLE_OFFSET - ClientConfig._BANNER_DOUBLE_OFFSET.getDefault().floatValue();
               default -> ClientConfig.BANNER_TRIPLE_OFFSET - ClientConfig._BANNER_TRIPLE_OFFSET.getDefault().floatValue();
            };
            float centerX = (totalWidth - 1) * 0.5F / scale + offset;
            float firstCenterX = centerX - (text.length() - 1) * charWidth / 2.0F;
            float currentY = ClientConfig.BANNER_VERTICAL_OFFSET;
            Style style = Style.EMPTY.withFont(COUPLET_FONT);
            int color = glowing ? GLOW_COLOR : 0;
            int light = glowing ? GLOW_LIGHT : packedLight;

            for (int i = 0; i < text.length(); i++) {
               FormattedCharSequence seq = Component.literal(String.valueOf(text.charAt(i))).withStyle(style).getVisualOrderText();
               GlyphMetrics.InkBox ink = GlyphMetrics.measure(this.font, COUPLET_FONT, text.charAt(i));
               float x = firstCenterX + i * charWidth - (ink.left() + ink.right()) / 2.0F;
               Matrix4f pose = poseStack.last().pose();
               if (glowing) {
                  this.font.drawInBatch8xOutline(seq, x, currentY, color, 0, pose, bufferSource, light);
               } else {
                  this.font.drawInBatch(seq, x, currentY, color, false, pose, bufferSource, DisplayMode.POLYGON_OFFSET, 0, light);
               }
            }

            poseStack.popPose();
         }
      }
   }

   public boolean shouldRenderOffScreen(HorizontalScrollBlockEntity blockEntity) {
      return true;
   }

   public int getViewDistance() {
      return 96;
   }
}
