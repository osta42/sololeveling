package com.sololeveling.client;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * The rank and job ceremony on screen (look and feel 3, owner's quiz 2026-12-20): the screen dims for a moment, the
 * new rank letter (or the job's name) stamps down large in its colour with a small shake, and a diamond frame rings
 * out from it. The System box tells the rest.
 */
final class Ceremony {
   static final long STAMP = 170L;
   static final long HOLD = 1700L;
   static final long END = 2300L;
   private static Component heading;
   private static Component big;
   private static int colour;
   private static float bigScale;
   private static long startedAt;
   private static boolean shook;

   private Ceremony() {
   }

   static void start(Component heading, Component big, int colour, float bigScale) {
      Ceremony.heading = heading;
      Ceremony.big = big;
      Ceremony.colour = colour & 0xFFFFFF;
      Ceremony.bigScale = bigScale;
      startedAt = System.currentTimeMillis();
      shook = false;
   }

   static boolean active() {
      return big != null && System.currentTimeMillis() - startedAt < END;
   }

   static void render(GuiGraphics g, Minecraft mc) {
      if (big == null) {
         return;
      }
      long t = System.currentTimeMillis() - startedAt;
      if (t >= END) {
         big = null;
         return;
      }
      int w = g.guiWidth(), h = g.guiHeight();
      // the dim: in quickly, held, out slowly
      float dim = t < 200L ? t / 200.0F : t < HOLD ? 1.0F : 1.0F - (t - HOLD) / (float)(END - HOLD);
      g.fill(0, 0, w, h, Ui.alpha(0x02060C, (int)(120 * dim)));
      float fade = t < HOLD ? 1.0F : 1.0F - (t - HOLD) / (float)(END - HOLD);
      int a = Math.max(8, (int)(255 * fade));
      float cx = w / 2.0F, cy = h / 2.0F - 24.0F;
      // the stamp: big and faint, slamming down to size
      float p = Math.min(1.0F, t / (float)STAMP);
      float scale = bigScale * (1.0F + 2.2F * (1.0F - p) * (1.0F - p));
      int stampA = t < STAMP ? (int)(a * (0.3F + 0.7F * p)) : a;
      if (t >= STAMP && !shook) {
         shook = true;
         CombatFx.shake(0.8F);
      }
      // a single letter sits in a diamond; a word (a job's name) in a wide System frame. Either rings out once it lands.
      float textW = mc.font.width(big) * bigScale;
      boolean word = textW > 12.0F * bigScale;
      float midY = cy + 4.0F * bigScale;
      if (t > STAMP) {
         float r = (t - STAMP) / 600.0F;
         if (word) {
            int fw = (int)(textW + 28.0F), fh = (int)(mc.font.lineHeight * bigScale + 14.0F);
            if (r < 1.0F) {
               int grow = (int)(r * 50.0F);
               g.renderOutline((int)cx - fw / 2 - grow, (int)midY - fh / 2 - grow / 2, fw + grow * 2, fh + grow, Ui.alpha(colour, (int)(220 * (1.0F - r))));
            }
            int x0 = (int)cx - fw / 2, y0 = (int)midY - fh / 2;
            g.fill(x0, y0, x0 + fw, y0 + fh, Ui.alpha(0x0D1A2E, (int)(a * 0.7F)));
            g.renderOutline(x0, y0, fw, fh, Ui.alpha(colour, a));
            // corner ticks, as on the System's boxes
            g.fill(x0 - 2, y0 - 2, x0 + 6, y0, Ui.alpha(colour, a));
            g.fill(x0 + fw - 6, y0 + fh, x0 + fw + 2, y0 + fh + 2, Ui.alpha(colour, a));
         } else {
            if (r < 1.0F) {
               int size = (int)(14 * bigScale + r * 60.0F);
               g.pose().pushPose();
               g.pose().translate(cx, midY, 0.0F);
               g.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
               g.renderOutline(-size / 2, -size / 2, size, size, Ui.alpha(colour, (int)(220 * (1.0F - r))));
               g.pose().popPose();
            }
            int frame = (int)(14 * bigScale);
            g.pose().pushPose();
            g.pose().translate(cx, midY, 0.0F);
            g.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
            g.fill(-frame / 2, -frame / 2, frame / 2, frame / 2, Ui.alpha(0x0D1A2E, (int)(a * 0.7F)));
            g.renderOutline(-frame / 2, -frame / 2, frame, frame, Ui.alpha(colour, a));
            g.pose().popPose();
         }
      }
      float textY = midY - mc.font.lineHeight * scale / 2.0F;
      Ui.textScaled(g, mc.font, big, cx, textY, scale, Ui.alpha(colour, stampA), false); // no shadow: scaled up it showed as dark blocks on the letter
      if (t > STAMP) {
         float headY = word ? midY - mc.font.lineHeight * bigScale / 2.0F - 28.0F : cy - 12.0F * bigScale - 6.0F;
         Ui.textScaled(g, mc.font, heading, cx, headY, 1.5F, Ui.alpha(0xC8F4FF, a), true);
      }
   }
}
