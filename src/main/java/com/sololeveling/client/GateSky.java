package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/**
 * What a gate paints its sky with ({@link FloorArt#sky}), from the farthest to the nearest. Directions are a yaw as a
 * hunter's (0 south, 180 north) and a height in degrees over the horizon. Colours are {@code 0xAARRGGBB}.
 */
final class GateSky {
   private static final float FAR = 100.0F;
   private final Matrix4f view;
   /** Ticks, for what moves. */
   final float time;
   private BufferBuilder out;

   private GateSky(Matrix4f view, float time) {
      this.view = view;
      this.time = time;
   }

   static void draw(FloorArt art, Matrix4f view, float time) {
      if (art == null) {
         return;
      }
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      FogRenderer.setupNoFog();
      GateSky sky = new GateSky(new Matrix4f(view), time);
      sky.out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      art.sky(sky);
      MeshData mesh = sky.out.build();
      if (mesh != null) {
         BufferUploader.drawWithShader(mesh);
      }
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
   }

   /** Rolls all that is drawn after this over the hunter's head, about the line from east to west: 180 is upside down. */
   void roll(double degrees) {
      this.view.rotateX((float)Math.toRadians(degrees));
   }

   /** A curtain of light in the sky (an aurora): its foot fades in from nothing to {@code colour}, its top fades out. Yaws and heights in degrees. */
   void curtain(double from, double to, double foot, double top, int colour, double waves, double drift, int seed) {
      int parts = 48;
      double shift = this.time / 20.0 * drift;
      for (int k = 0; k < parts; k++) {
         double s0 = (double)k / parts, s1 = (double)(k + 1) / parts;
         double h0 = hang(s0, waves, seed, shift), h1 = hang(s1, waves, seed, shift);
         int c0 = faded(colour, Math.sin(Math.PI * s0) * (0.65 + 0.35 * Math.sin(s0 * 40 + shift + seed)));
         int c1 = faded(colour, Math.sin(Math.PI * s1) * (0.65 + 0.35 * Math.sin(s1 * 40 + shift + seed)));
         double a0 = from + (to - from) * s0, a1 = from + (to - from) * s1, low = (top - foot) * 0.16;
         this.point(a0, foot + h0, 95.0, colour & 0xFFFFFF);
         this.point(a1, foot + h1, 95.0, colour & 0xFFFFFF);
         this.point(a1, foot + h1 + low, 95.0, c1);
         this.point(a0, foot + h0 + low, 95.0, c0);
         this.point(a0, foot + h0 + low, 95.0, c0);
         this.point(a1, foot + h1 + low, 95.0, c1);
         this.point(a1, top + h1, 95.0, colour & 0xFFFFFF);
         this.point(a0, top + h0, 95.0, colour & 0xFFFFFF);
      }
   }

   private static double hang(double s, double waves, int seed, double shift) {
      return waves * (0.6 * Math.sin(s * 9 + seed + shift * 0.3) + 0.4 * Math.sin(s * 21 + seed * 1.7 - shift * 0.2));
   }

   private static int faded(int colour, double share) {
      return (int)((colour >>> 24) * Math.clamp(share, 0.0, 1.0)) << 24 | colour & 0xFFFFFF;
   }

   private void point(double yaw, double high, double far, int colour) {
      double a = Math.toRadians(yaw), e = Math.toRadians(high), q = Math.cos(e);
      this.out.addVertex(this.view, (float)(-Math.sin(a) * q * far), (float)(Math.sin(e) * far), (float)(Math.cos(a) * q * far)).setColor(colour);
   }

   static int mix(int a, int b, double t) {
      t = Math.clamp(t, 0.0, 1.0);
      int out = 0;
      for (int shift = 0; shift < 32; shift += 8) {
         int x = a >>> shift & 255, y = b >>> shift & 255;
         out |= (int)Math.round(x + (y - x) * t) << shift;
      }
      return out;
   }

   /** The whole sky, from straight down (the first colour) to straight up (the last), evenly between: 5 colours put the third on the horizon. */
   void dome(int... colours) {
      int rows = 24, sides = 24;
      for (int i = 0; i < rows; i++) {
         double e0 = -90.0 + 180.0 * i / rows, e1 = -90.0 + 180.0 * (i + 1) / rows;
         int c0 = along(colours, i / (double)rows), c1 = along(colours, (i + 1) / (double)rows);
         for (int k = 0; k < sides; k++) {
            double a0 = 360.0 * k / sides, a1 = 360.0 * (k + 1) / sides;
            this.point(a0, e0, FAR, c0);
            this.point(a1, e0, FAR, c0);
            this.point(a1, e1, FAR, c1);
            this.point(a0, e1, FAR, c1);
         }
      }
   }

   private static int along(int[] colours, double t) {
      double at = t * (colours.length - 1);
      int i = Math.min(colours.length - 2, (int)at);
      return colours.length == 1 ? colours[0] | 0xFF000000 : mix(colours[i] | 0xFF000000, colours[i + 1] | 0xFF000000, at - i);
   }

   /** A round of light or dark: {@code size} and {@code glow} are its radius and the width of the light round it, in degrees. */
   void disc(double yaw, double high, double size, int colour, double glow, int light) {
      int sides = 40;
      double a = Math.toRadians(yaw), e = Math.toRadians(high);
      double fx = -Math.sin(a) * Math.cos(e), fy = Math.sin(e), fz = Math.cos(a) * Math.cos(e);
      double rx = Math.cos(a), rz = Math.sin(a);
      double ux = fy * rz, uy = fz * rx - fx * rz, uz = -fy * rx;
      double r = Math.tan(Math.toRadians(size)), g = Math.tan(Math.toRadians(size + glow));
      for (int k = 0; k < sides; k++) {
         double[][] rim = new double[4][];
         for (int j = 0; j < 4; j++) {
            double t = Math.PI * 2.0 * (k + (j == 1 || j == 2 ? 1 : 0)) / sides, q = j < 2 ? r : g;
            double s = Math.cos(t) * q, u = Math.sin(t) * q;
            rim[j] = new double[]{fx + rx * s + ux * u, fy + uy * u, fz + rz * s + uz * u};
         }
         if (glow > 0.0) {
            this.at(rim[0], light);
            this.at(rim[1], light);
            this.at(rim[2], light & 0xFFFFFF);
            this.at(rim[3], light & 0xFFFFFF);
         }
         double[] middle = {fx, fy, fz};
         this.at(middle, colour);
         this.at(middle, colour);
         this.at(rim[1], colour);
         this.at(rim[0], colour);
      }
   }

   private void at(double[] p, int colour) {
      this.out.addVertex(this.view, (float)(p[0] * 94.0), (float)(p[1] * 94.0), (float)(p[2] * 94.0)).setColor(colour);
   }

   /** Stars, twinkling, over the whole sky. */
   void stars(int count, int colour, double size) {
      for (int i = 0; i < count; i++) {
         double y = 1.0 - 2.0 * (i + 0.5) / count, a = i * 137.50776 + 40.0 * hash(i, 3), high = Math.toDegrees(Math.asin(y));
         double big = size * (0.25 + 0.75 * Math.pow(hash(i, 5), 4.0)), wide = big / Math.max(0.15, Math.cos(Math.toRadians(high)));
         double lit = (0.35 + 0.65 * hash(i, 9)) * (0.75 + 0.25 * Math.sin(this.time * 0.05 + i));
         int c = (int)((colour >>> 24) * lit) << 24 | colour & 0xFFFFFF;
         this.point(a - wide, high - big, 97.0, c);
         this.point(a + wide, high - big, 97.0, c);
         this.point(a + wide, high + big, 97.0, c);
         this.point(a - wide, high + big, 97.0, c);
      }
   }

   /** A bank of cloud, mist or far hills round the horizon: its foot and its ragged top in degrees, drifting so many degrees a second. */
   void bank(double foot, double top, double ragged, int colour, double drift, int seed) {
      int sides = 120;
      double shift = this.time / 20.0 * drift;
      for (int k = 0; k < sides; k++) {
         double a0 = 360.0 * k / sides + shift, a1 = 360.0 * (k + 1) / sides + shift;
         this.point(a0, foot, 92.0, colour);
         this.point(a1, foot, 92.0, colour);
         this.point(a1, top + ragged * wave((k + 1) % sides, seed), 92.0, colour);
         this.point(a0, top + ragged * wave(k, seed), 92.0, colour);
      }
   }

   private static double wave(int k, int seed) {
      double a = Math.PI * 2.0 * k / 120.0;
      return 0.5 * Math.sin(a * 5 + seed) + 0.3 * Math.sin(a * 11 + seed * 2.3) + 0.2 * Math.sin(a * 23 + seed * 3.7);
   }

   private static double hash(int a, int b) {
      return com.sololeveling.HallMath.hash(a, b, 77);
   }
}
