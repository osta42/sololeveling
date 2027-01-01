package com.sololeveling.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The System's look: colours and the few shapes every System panel is drawn from. */
public final class Ui {
   public static final int CYAN = 0xFF4FD8FF;
   public static final int BRIGHT = 0xFFC8F4FF;
   public static final int TEXT = 0xFFEAF6FF;
   public static final int DIM = 0xFF7FA6C4;
   public static final int FAINT = 0xFF4A6C88;
   public static final int FRAME = 0xFF2FA8E0;
   public static final int GOLD = 0xFFFFD866;

   private Ui() {
   }

   /** Same colour with another alpha (0–255). */
   public static int alpha(int color, int alpha) {
      return (color & 0x00FFFFFF) | (Math.clamp(alpha, 0, 255) << 24);
   }

   /** A dark blue translucent panel with a cyan frame, a soft outer glow and bright corner brackets. */
   public static void panel(GuiGraphics g, int x, int y, int w, int h) {
      g.renderOutline(x - 2, y - 2, w + 4, h + 4, 0x184FD8FF);
      g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0x404FD8FF);
      g.fillGradient(x, y, x + w, y + h, 0xE60A1C36, 0xE6030A16);
      // a faint sheen under the top edge
      g.fillGradient(x + 1, y + 1, x + w - 1, y + 14, 0x304FD8FF, 0x004FD8FF);
      g.renderOutline(x, y, w, h, FRAME);
      int c = 7;
      corner(g, x - 1, y - 1, c, 1, 1);
      corner(g, x + w, y - 1, c, -1, 1);
      corner(g, x - 1, y + h, c, 1, -1);
      corner(g, x + w, y + h, c, -1, -1);
   }

   /** An L-shaped bracket whose corner pixel is (x, y), with arms running in the given directions. */
   private static void corner(GuiGraphics g, int x, int y, int len, int dx, int dy) {
      int x1 = x + dx * len;
      int y1 = y + dy * len;
      g.fill(Math.min(x, x1 + (dx > 0 ? 0 : 1)), y, Math.max(x + 1, x1), y + 1, BRIGHT);
      g.fill(x, Math.min(y, y1 + (dy > 0 ? 0 : 1)), x + 1, Math.max(y + 1, y1), BRIGHT);
   }

   /** A horizontal rule that fades out towards both ends. */
   public static void divider(GuiGraphics g, int x0, int x1, int y) {
      int w = x1 - x0;
      int steps = 8;
      int fade = Math.min(w / 3, 40);
      for (int i = 0; i < steps; i++) {
         int a = 0x90 * (i + 1) / (steps + 1);
         int s0 = x0 + fade * i / steps;
         int s1 = x0 + fade * (i + 1) / steps;
         g.fill(s0, y, s1, y + 1, alpha(CYAN, a));
         g.fill(x1 - (s1 - x0), y, x1 - (s0 - x0), y + 1, alpha(CYAN, a));
      }
      g.fill(x0 + fade, y, x1 - fade, y + 1, alpha(CYAN, 0x90));
   }

   /** A framed bar filled to {@code fraction} with a vertical gradient from {@code light} to {@code dark}. */
   public static void bar(GuiGraphics g, int x, int y, int w, int h, float fraction, int light, int dark) {
      g.fill(x, y, x + w, y + h, 0xD0050D1A);
      int inner = w - 2;
      int filled = Math.round(inner * Math.clamp(fraction, 0.0F, 1.0F));
      if (fraction > 0.0F && filled == 0) {
         filled = 1;
      }
      if (filled > 0) {
         g.fillGradient(x + 1, y + 1, x + 1 + filled, y + h - 1, light, dark);
         if (h >= 5) {
            g.fill(x + 1, y + 1, x + 1 + filled, y + 2, 0x50FFFFFF);
         }
      }
      g.renderOutline(x, y, w, h, 0xFF1F5578);
   }

   public static void text(GuiGraphics g, Font font, Component text, int x, int y, int color) {
      g.drawString(font, text, x, y, color, false);
   }

   public static void textRight(GuiGraphics g, Font font, Component text, int right, int y, int color) {
      g.drawString(font, text, right - font.width(text), y, color, false);
   }

   public static void textCentered(GuiGraphics g, Font font, Component text, int centerX, int y, int color) {
      g.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
   }

   /** Text drawn larger than the font's size, centred on {@code centerX}. */
   public static void textScaled(GuiGraphics g, Font font, Component text, float centerX, float y, float scale, int color) {
      textScaled(g, font, text, centerX, y, scale, color, false);
   }

   public static void textScaled(GuiGraphics g, Font font, Component text, float centerX, float y, float scale, int color, boolean shadow) {
      g.pose().pushPose();
      g.pose().translate(centerX - font.width(text) * scale / 2.0F, y, 0.0F);
      g.pose().scale(scale, scale, 1.0F);
      g.drawString(font, text, 0, 0, color, shadow);
      g.pose().popPose();
   }
}
