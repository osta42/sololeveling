package com.huntercampaign.client;

import com.huntercampaign.chapters.Chapter5Net;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The fog on the causeway: one sees some twelve steps. It comes and goes slowly. Banks of mist drift through it as particles, so
 * that it is still fog with a shader pack that paints its own. In the silence nothing else is heard.
 */
final class Chapter5Air {
   private static float now, was, want;
   private static int left, hushed;

   private Chapter5Air() {
   }

   static void init() {
      Chapter5Net.aired = air -> {
         want = air.fog();
         left = air.ticks();
         hushed = air.hush() ? air.ticks() : 0;
      };
      NeoForge.EVENT_BUS.addListener(Chapter5Air::tick);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Chapter5Air::thick);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Chapter5Air::color);
      NeoForge.EVENT_BUS.addListener((PlaySoundEvent event) -> {
         if (hushed > 0 && event.getSound() != null && event.getSound().getSource() != net.minecraft.sounds.SoundSource.MASTER) {
            event.setSound(null);
         }
      });
   }

   /** 0 to 1. */
   static float fog(float partial) {
      return Mth.lerp(partial, was, now);
   }

   static boolean hush() {
      return hushed > 0;
   }

   /** For pictures. */
   static void put(float fog, int ticks) {
      want = now = was = fog;
      left = ticks;
   }

   private static void tick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      was = now;
      if (mc.level == null || mc.player == null) {
         now = was = want = 0.0F;
         hushed = 0;
         return;
      }
      if (mc.isPaused()) {
         return;
      }
      if (left > 0 && --left == 0) {
         want = 0.0F;
      }
      hushed = Math.max(0, hushed - 1);
      now += Mth.clamp(want - now, -0.012F, 0.02F);
      if (now > 0.25F) {
         drift(mc.level, mc);
      }
   }

   private static void drift(ClientLevel level, Minecraft mc) {
      RandomSource r = level.random;
      for (int i = 0; i < (now > 0.7F ? 3 : 1); i++) {
         double a = r.nextDouble() * Math.PI * 2, far = 7.0 + r.nextDouble() * 9.0;
         double x = mc.player.getX() + Math.cos(a) * far, z = mc.player.getZ() + Math.sin(a) * far, y = mc.player.getY() - 1.2 + r.nextDouble() * 4.0;
         level.addAlwaysVisibleParticle(r.nextInt(3) == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, true, x, y, z, 0.02 + r.nextDouble() * 0.02, 0.001, (r.nextDouble() - 0.5) * 0.03);
      }
   }

   private static float day(ClientLevel level, float partial) {
      return Mth.clamp((level.getSkyDarken(partial) - 0.2F) / 0.8F, 0.0F, 1.0F);
   }

   private static void thick(ViewportEvent.RenderFog event) {
      float f = fog((float)event.getPartialTick());
      if (f < 0.01F || event.getCamera().getFluidInCamera() != FogType.NONE) {
         return;
      }
      float ease = 1.0F - (1.0F - f) * (1.0F - f);
      float near = Mth.lerp(ease, event.getNearPlaneDistance(), 1.5F), far = Mth.lerp(ease, event.getFarPlaneDistance(), 17.0F);
      if (far < event.getFarPlaneDistance()) {
         event.setNearPlaneDistance(near);
         event.setFarPlaneDistance(far);
         event.setFogShape(FogShape.SPHERE);
         event.setCanceled(true);
      }
   }

   private static void color(ViewportEvent.ComputeFogColor event) {
      float f = fog((float)event.getPartialTick());
      Minecraft mc = Minecraft.getInstance();
      if (f < 0.01F || mc.level == null || event.getCamera().getFluidInCamera() != FogType.NONE) {
         return;
      }
      float d = day(mc.level, (float)event.getPartialTick()), ease = Math.min(1.0F, f * 1.3F);
      event.setRed(Mth.lerp(ease, event.getRed(), Mth.lerp(d, 0.15F, 0.66F)));
      event.setGreen(Mth.lerp(ease, event.getGreen(), Mth.lerp(d, 0.17F, 0.69F)));
      event.setBlue(Mth.lerp(ease, event.getBlue(), Mth.lerp(d, 0.20F, 0.69F)));
   }
}
