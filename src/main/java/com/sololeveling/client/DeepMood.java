package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.sololeveling.HallProp;
import com.sololeveling.HeadSurgeon;
import com.sololeveling.Pocket;
import com.sololeveling.SoloLeveling;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The light in the descent's halls. The pocket dimension's floors stand under an open noon sky; the halls do not. Each
 * has its own dim light, the theatre goes dark when its lamp does, and the Void has a sky of its own.
 */
final class DeepMood extends DimensionSpecialEffects.OverworldEffects {
   static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "spire");
   private static HallProp hall;
   private static HeadSurgeon surgeon;
   /** 0 to 1: how far the lamp has gone out, eased. */
   private static float dark;

   /** Looks for the hall we are in. */
   static void tick(Minecraft mc) {
      if (mc.level == null || mc.player == null || !Pocket.is(mc.level)) {
         hall = null;
         surgeon = null;
         dark = 0;
         return;
      }
      if (hall != null && (hall.isRemoved() || hall.level() != mc.level || hall.distanceToSqr(mc.player) > 200.0 * 200.0)) {
         hall = null;
      }
      if (surgeon != null && surgeon.isRemoved()) {
         surgeon = null;
      }
      if (mc.level.getGameTime() % 5 == 0) {
         for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof HallProp prop && prop.kind() <= HallProp.VOID && prop.kind() > 0 && (hall == null || prop.distanceToSqr(mc.player) < hall.distanceToSqr(mc.player))) {
               hall = prop;
            } else if (entity instanceof HeadSurgeon boss) {
               surgeon = boss;
            }
         }
      }
      boolean out = surgeon != null && surgeon.flag(HeadSurgeon.LAMP_OUT) && surgeon.isAlive();
      dark = Mth.approach(dark, out ? 1.0F : 0.0F, out ? 0.12F : 0.05F);
   }

   static HallProp near(int kind) {
      return hall != null && hall.kind() == kind ? hall : null;
   }

   static HeadSurgeon surgeon() {
      return surgeon;
   }

   static int kind() {
      return hall == null ? 0 : hall.kind();
   }

   @Override
   public void adjustLightmapColors(ClientLevel level, float partial, float skyDarken, float flicker, float skyLight, int block, int sky, Vector3f colors) {
      FloorArt art = FloorArt.here();
      int kind = kind();
      if (kind == 0 && art == null) {
         return;
      }
      float b = block / 15.0F, lit = b * b * 0.45F + b * 0.55F;
      if (art != null) {
         art.light(lit, sky / 15.0F, colors);
         colors.set(Math.clamp(colors.x, 0, 1), Math.clamp(colors.y, 0, 1), Math.clamp(colors.z, 0, 1));
         return;
      }
      switch (kind) {
         case HallProp.THEATRE -> {
            // warm under the lamp, green in the rest of it; out, only what burns is seen
            float l = lit * (1 - 0.82F * dark);
            colors.set(0.26F + 1.12F * l, 0.27F + 0.95F * l, 0.29F + 0.72F * l).mul(1 - 0.5F * dark);
         }
         case HallProp.CATHEDRAL -> colors.set(0.27F + 0.90F * lit, 0.24F + 0.76F * lit, 0.37F + 0.66F * lit);
         default -> {
            float s = sky / 15.0F;
            boolean out = hall != null && (hall.state() & 1) != 0;
            colors.set(0.20F + 0.16F * s + 0.72F * lit, 0.15F + 0.12F * s + 0.56F * lit, 0.32F + 0.26F * s + 0.46F * lit).mul(out ? 0.78F : 1.0F);
         }
      }
      colors.set(Math.clamp(colors.x, 0, 1), Math.clamp(colors.y, 0, 1), Math.clamp(colors.z, 0, 1));
   }

   @Override
   public boolean renderClouds(ClientLevel level, int ticks, float partial, com.mojang.blaze3d.vertex.PoseStack stack, double x, double y, double z, Matrix4f view, Matrix4f projection) {
      return kind() != 0 || FloorArt.here() != null;
   }

   /** Stars and a low violet light under the Void; nothing at all over the other halls. */
   @Override
   public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera, Matrix4f projection, boolean foggy, Runnable fog) {
      int kind = kind();
      Minecraft mc = Minecraft.getInstance();
      if (FloorArt.gate() != null) {
         GateSky.draw(FloorArt.here(), view, ticks + partial);
         return true;
      }
      if (FloorArt.here() != null) {
         kind = com.sololeveling.FloorPlan.voidAt(Pocket.floorAt(level, mc.player.getBlockX())) ? HallProp.VOID : HallProp.THEATRE;
      }
      if (kind == 0) {
         return false;
      }
      if (kind != HallProp.VOID) {
         return true;
      }
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      FogRenderer.setupNoFog();
      Matrix4f m = new Matrix4f(view);
      BufferBuilder out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      int rows = 10, sides = 20;
      float r = 100;
      for (int i = 0; i < rows; i++) {
         double e0 = Math.PI * ((double)i / rows - 0.5), e1 = Math.PI * ((double)(i + 1) / rows - 0.5);
         for (int k = 0; k < sides; k++) {
            double a0 = Math.PI * 2 * k / sides, a1 = Math.PI * 2 * (k + 1) / sides;
            corner(out, m, e0, a0, r);
            corner(out, m, e0, a1, r);
            corner(out, m, e1, a1, r);
            corner(out, m, e1, a0, r);
         }
      }
      // stars: small squares facing in
      for (int i = 0; i < 900; i++) {
         double y = 1 - 2 * (i + 0.5) / 900, a = i * 2.39996 + 0.7 * hash(i, 3), q = Math.sqrt(1 - y * y), big = 0.10 + 0.34 * Math.pow(hash(i, 5), 4);
         float twinkle = 0.55F + 0.45F * Mth.sin((ticks + partial) * 0.05F + i);
         int c = (int)(255 * (0.35 + 0.65 * hash(i, 9)) * twinkle) << 24 | (hash(i, 11) > 0.6 ? 0xD8B8FF : 0xF0ECFF);
         double x = q * Math.cos(a), z = q * Math.sin(a), ux = -Math.sin(a), uz = Math.cos(a), vx = -y * Math.cos(a), vy = q, vz = -y * Math.sin(a);
         for (int k = 0; k < 4; k++) {
            double s = k == 0 || k == 3 ? -big : big, t = k < 2 ? -big : big;
            out.addVertex(m, (float)(x * 96 + ux * s + vx * t), (float)(y * 96 + vy * t), (float)(z * 96 + uz * s + vz * t)).setColor(c);
         }
      }
      BufferUploader.drawWithShader(out.buildOrThrow());
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
      RenderSystem.disableBlend();
      return true;
   }

   private static double hash(int a, int b) {
      return com.sololeveling.HallMath.hash(a, b, 77);
   }

   private static void corner(BufferBuilder out, Matrix4f m, double e, double a, float r) {
      double y = Math.sin(e), q = Math.cos(e), glow = Math.pow(Math.max(0, -y + 0.25), 1.6), north = Math.max(0, -Math.sin(a) * q) * 0.35 * (1 - Math.abs(y));
      int red = (int)Math.min(255, 8 + 70 * glow + 90 * north), green = (int)Math.min(255, 5 + 22 * glow + 40 * north), blue = (int)Math.min(255, 18 + 130 * glow + 170 * north);
      out.addVertex(m, (float)(q * Math.cos(a) * r), (float)(y * r), (float)(q * Math.sin(a) * r)).setColor(255 << 24 | red << 16 | green << 8 | blue);
   }

   /** The halls' own fog: thin, and never the sky's colour. */
   static void onFogColour(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor event) {
      FloorArt art = FloorArt.here();
      if (art != null) {
         int c = art.fog();
         event.setRed((c >> 16 & 255) / 255.0F);
         event.setGreen((c >> 8 & 255) / 255.0F);
         event.setBlue((c & 255) / 255.0F);
         return;
      }
      switch (kind()) {
         case HallProp.THEATRE -> {
            event.setRed(0.035F);
            event.setGreen(0.045F);
            event.setBlue(0.05F);
         }
         case HallProp.CATHEDRAL -> {
            event.setRed(0.055F);
            event.setGreen(0.04F);
            event.setBlue(0.10F);
         }
         case HallProp.VOID -> {
            event.setRed(0.07F);
            event.setGreen(0.03F);
            event.setBlue(0.16F);
         }
         default -> {
         }
      }
   }

   static void onFog(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event) {
      FloorArt art = FloorArt.here();
      if (art != null && event.getType() == net.minecraft.world.level.material.FogType.NONE) {
         event.setNearPlaneDistance(art.fogNear());
         event.setFarPlaneDistance(art.fogFar());
         event.setCanceled(true);
         return;
      }
      int kind = kind();
      if (kind == 0 || event.getType() != net.minecraft.world.level.material.FogType.NONE) {
         return;
      }
      event.setNearPlaneDistance(kind == HallProp.VOID ? 140.0F : 30.0F);
      event.setFarPlaneDistance(kind == HallProp.VOID ? 900.0F : kind == HallProp.CATHEDRAL ? 210.0F : 260.0F);
      event.setCanceled(true);
   }
}
