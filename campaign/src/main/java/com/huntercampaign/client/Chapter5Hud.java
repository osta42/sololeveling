package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter5Net;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * What is heard on the causeway, to be seen: a bow round the middle of the screen on the side a sound comes from, in the sound's
 * own colour and with its own pattern and word. Ahead is up, behind is down.
 */
final class Chapter5Hud {
   private static final int[] COLORS = {0xE8C25A, 0xE8705A, 0x7AB8E8, 0xE6ECEA, 0xFFE2A8};
   private static final String[] WORDS = {"c5.sign.bells", "c5.sign.voice", "c5.sign.horn", "c5.sign.hush", "c5.sign.iron"};
   private static final String[] PLAIN = {"cowbells", "a voice: don't answer", "a horn: off the middle", "silence: out of the shadow", "iron: there it stands"};

   private static final class Heard {
      double x, z;
      long at = -100000L, until;
      boolean fresh;
   }

   private static final Heard[] HEARD = new Heard[5];

   static {
      for (int i = 0; i < 5; i++) {
         HEARD[i] = new Heard();
      }
   }

   private Chapter5Hud() {
   }

   static void take(Chapter5Net.Sign sign) {
      Heard h = HEARD[Math.floorMod(sign.kind(), 5)];
      long now = net.minecraft.Util.getMillis();
      if (now > h.until + 400L) {
         h.at = now;
      }
      h.x = sign.x();
      h.z = sign.z();
      h.until = now + sign.ticks() * 50L;
   }

   static void draw(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
         return;
      }
      long now = net.minecraft.Util.getMillis();
      float partial = delta.getGameTimeDeltaPartialTick(true), cx = g.guiWidth() / 2.0F, cy = g.guiHeight() / 2.0F;
      int row = 0;
      for (int kind = 0; kind < 5; kind++) {
         Heard h = HEARD[kind];
         float in = Mth.clamp((now - h.at) / 120.0F, 0.0F, 1.0F), out = Mth.clamp((h.until + 350L - now) / 350.0F, 0.0F, 1.0F), alpha = in * out;
         if (alpha <= 0.01F) {
            continue;
         }
         if (kind == Chapter5Net.HUSH) {
            pale(g, alpha);
         }
         double dx = h.x - mc.player.getPosition(partial).x, dz = h.z - mc.player.getPosition(partial).z;
         float turn = kind == Chapter5Net.HUSH ? 0.0F : (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0 - mc.player.getViewYRot(partial));
         float near = 1.0F - Mth.clamp((float)(Math.sqrt(dx * dx + dz * dz) - 4.0) / 40.0F, 0.0F, 0.7F);
         bow(g, cx, cy, 54.0F + 4.0F * (1.0F - in), turn, kind, alpha, near, now);
         String word = net.minecraft.client.resources.language.I18n.exists(WORDS[kind]) ? net.minecraft.client.resources.language.I18n.get(WORDS[kind]) : PLAIN[kind];
         g.pose().pushPose();
         g.pose().translate(cx, cy + 20.0F + 12.0F * row++, 0.0F);
         int wide = mc.font.width(word);
         g.fill(-wide / 2 - 5, -2, wide / 2 + 5, 10, (int)(120 * alpha) << 24 | 0x060A10);
         g.drawString(mc.font, Component.literal(word), -wide / 2, 0, Math.max(8, (int)(255 * alpha)) << 24 | COLORS[kind], true);
         g.pose().popPose();
      }
   }

   /** The silence has no side: the edge of the screen grows pale all round. */
   private static void pale(GuiGraphics g, float alpha) {
      int w = g.guiWidth(), h = g.guiHeight(), c = (int)(95 * alpha) << 24 | 0xDDE6E4, deep = 46;
      g.fillGradient(0, 0, w, deep, c, 0x00DDE6E4);
      g.fillGradient(0, h - deep, w, h, 0x00DDE6E4, c);
      Matrix4f m = g.pose().last().pose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      b.addVertex(m, 0, 0, 0).setColor(c);
      b.addVertex(m, 0, h, 0).setColor(c);
      b.addVertex(m, deep, h, 0).setColor(0x00DDE6E4);
      b.addVertex(m, deep, 0, 0).setColor(0x00DDE6E4);
      b.addVertex(m, w - deep, 0, 0).setColor(0x00DDE6E4);
      b.addVertex(m, w - deep, h, 0).setColor(0x00DDE6E4);
      b.addVertex(m, w, h, 0).setColor(c);
      b.addVertex(m, w, 0, 0).setColor(c);
      BufferUploader.drawWithShader(b.buildOrThrow());
   }

   /** bells: dashes that hop; a voice: a bow that swells; the horn: three bows, one behind the other; iron: a thin one that opens; silence: a whole thin ring. */
   private static void bow(GuiGraphics g, float cx, float cy, float r, float turn, int kind, float alpha, float near, long now) {
      int rgb = COLORS[kind], a = (int)(230 * alpha);
      float wide = switch (kind) {
         case Chapter5Net.BELLS -> 20.0F;
         case Chapter5Net.VOICE -> 26.0F;
         case Chapter5Net.HORN -> 34.0F;
         case Chapter5Net.HUSH -> 180.0F;
         default -> 14.0F;
      } * (0.7F + 0.5F * near);
      if (kind == Chapter5Net.HUSH) {
         wide = 180.0F;
      }
      switch (kind) {
         case Chapter5Net.BELLS -> {
            for (int i = -2; i <= 2; i++) {
               float hop = (float)Math.abs(Math.sin(now / 90.0 + i * 1.1)) * 4.0F, at = turn + i * wide * 0.42F;
               arc(g, cx, cy, r + hop, 3.5F, at - wide * 0.14F, at + wide * 0.14F, rgb, a);
            }
         }
         case Chapter5Net.VOICE -> {
            float swell = 1.0F + 0.35F * (float)Math.sin(now / 130.0);
            arc(g, cx, cy, r, 2.5F + 4.0F * swell, turn - wide, turn + wide, rgb, a);
            arc(g, cx, cy, r + 10.0F, 1.2F, turn - wide * 0.6F, turn + wide * 0.6F, rgb, a / 2);
         }
         case Chapter5Net.HORN -> {
            for (int i = 0; i < 3; i++) {
               float run = (now / 260.0F + i / 3.0F) % 1.0F;
               arc(g, cx, cy, r + 26.0F - 26.0F * run, 3.0F, turn - wide * (1.0F - run * 0.4F), turn + wide * (1.0F - run * 0.4F), rgb, (int)(a * Math.sin(Math.PI * run)));
            }
            arc(g, cx, cy, r, 2.0F, turn - wide * 0.6F, turn + wide * 0.6F, rgb, a);
         }
         case Chapter5Net.HUSH -> arc(g, cx, cy, r + 3.0F * (float)Math.sin(now / 400.0), 1.0F, -180.0F, 180.0F, rgb, a / 2);
         default -> arc(g, cx, cy, r, 5.0F, turn - wide, turn + wide, rgb, a);
      }
   }

   /** Soft at both ends and with a dark rim, so that it can be seen before any land. */
   private static void arc(GuiGraphics g, float cx, float cy, float r, float thick, float from, float to, int rgb, int a) {
      strip(g, cx, cy, r - 1.2F, thick + 2.4F, from - 1.0F, to + 1.0F, 0x05080C, a * 5 / 9);
      strip(g, cx, cy, r, thick, from, to, rgb, a);
   }

   private static void strip(GuiGraphics g, float cx, float cy, float r, float thick, float from, float to, int rgb, int a) {
      if (a < 3) {
         return;
      }
      Matrix4f m = g.pose().last().pose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
      int n = Math.max(4, (int)((to - from) / 4.0F));
      for (int i = 0; i <= n; i++) {
         float f = i / (float)n, deg = Mth.lerp(f, from, to) * Mth.DEG_TO_RAD;
         float ends = to - from > 300.0F ? 1.0F : Mth.clamp(Math.min(f, 1.0F - f) * 5.0F, 0.0F, 1.0F);
         float sin = Mth.sin(deg), cos = -Mth.cos(deg);
         int c = (int)(a * ends) << 24 | rgb;
         b.addVertex(m, cx + sin * (r + thick), cy + cos * (r + thick), 0).setColor(c);
         b.addVertex(m, cx + sin * r, cy + cos * r, 0).setColor(c);
      }
      RenderSystem.disableCull();
      BufferUploader.drawWithShader(b.buildOrThrow());
      RenderSystem.enableCull();
   }
}
