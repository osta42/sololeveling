package com.hollowcrown;

import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3f;

/**
 * What shows a Lord's ground from far off (docs/overhaul/WASTELAND.md, sections 3 and 5): smoke that stands over the land by
 * day, lights as well by night, for every ground a sign of its own. Seen while the Lord waits there, to {@link #FAR} blocks;
 * a hunter on the ground itself sees the Lord instead. Particles only, twice a second, to each hunter alone. A place can draw
 * its own with {@link WasteSite#sign}.
 */
final class FarSigns {
   static final int FAR = 340;
   /** Lights are small: from farther than this only the smoke is sent. */
   private static final int LIGHTS = 220;
   private static final ParticleOptions LANTERN = new DustParticleOptions(new Vector3f(1F, 0.72F, 0.34F), 4F), WHITE = new DustParticleOptions(new Vector3f(0.93F, 0.93F, 0.9F), 4F),
         EMBER = new DustParticleOptions(new Vector3f(1F, 0.38F, 0.12F), 4F);

   /** Everything one sign needs to draw itself for one hunter. */
   record Brush(ServerLevel level, ServerPlayer to, WasteSite site, long now, boolean night, boolean near) {
      double floor(double dx, double dz) {
         return Terrain.height(this.site.x + (int) Math.round(dx), this.site.z + (int) Math.round(dz)) + 1;
      }

      /** A puff that climbs: `speed` 0.09 stands about 20 blocks high, 0.03 stays low. */
      void smoke(double dx, double dz, double up, double speed) {
         this.level.sendParticles(this.to, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, this.site.x + dx + this.level.random.nextGaussian() * 0.5, this.floor(dx, dz) + up, this.site.z + dz + this.level.random.nextGaussian() * 0.5, 0, 0, speed, 0, 1);
      }

      void light(ParticleOptions what, double dx, double dz, double up, int count, double wide, double tall) {
         if (this.near) {
            this.level.sendParticles(this.to, what, true, this.site.x + dx, this.floor(dx, dz) + up, this.site.z + dz, this.night ? 2 * count : count, wide, tall, wide, 0);
         }
      }
   }

   private FarSigns() {
   }

   /** Once every ten ticks for each ground whose Lord waits. */
   static void show(ServerLevel level, WasteSite site) {
      long now = level.getGameTime() / 10;
      for (ServerPlayer p : level.players()) {
         double d = Math.hypot(p.getX() - site.x, p.getZ() - site.z);
         if (!p.isSpectator() && d < FAR && d > site.reach + 12) {
            site.sign(new Brush(level, p, site, now, level.isNight(), d < LIGHTS));
         }
      }
   }

   /** The signs of the seven grounds; for any other a single column of smoke. */
   static void draw(Brush b) {
      double t = b.now * 0.12;
      switch (b.site.name) {
         case "rays-shoal" -> { // something cuts slowly round through the ash and drags its dust behind it
            for (int i = 0; i < 2; i++) {
               double a = b.now * 0.05 - i * 0.05;
               b.smoke(30 * Math.cos(a), 30 * Math.sin(a), 0.5, 0.035);
            }
         }
         case "cairn-saddle" -> { // blue light between stones, a thin straight smoke
            if (b.now % 2 == 0) {
               b.smoke(0, 0, 10, 0.07);
            }
            b.light(ParticleTypes.SOUL_FIRE_FLAME, 0, 0, 6, 6, 1.6, 3);
         }
         case "dry-quay" -> { // a lantern as high as a roof, up and down the river
            double at = 34 * Math.sin(b.now * 0.025), swing = 1.5 * Math.sin(b.now * 0.5);
            b.light(LANTERN, at + swing, 0, 8, 5, 0.25, 0.25);
            if (b.now % 3 == 0) {
               b.smoke(at, 0, 9, 0.05);
            }
         }
         case "unlit-pyre" -> { // four fires, one after the other
            double a = Math.PI / 4 + (b.now % 4) * Math.PI / 2;
            b.smoke(26 * Math.cos(a), 26 * Math.sin(a), 2, 0.09);
            b.light(EMBER, 26 * Math.cos(a), 26 * Math.sin(a), 2, 5, 0.6, 0.8);
         }
         case "pale-kneel" -> { // white, falling, without a sound
            b.light(WHITE, 0, 0, 14, 4, 5, 6);
            b.light(ParticleTypes.END_ROD, 0, 0, 12, 1, 3, 5);
            if (b.now % 3 == 0) {
               b.smoke(0, 0, 16, 0.02);
            }
         }
         case "open-graves" -> { // a lantern goes between tombs, stops, goes on
            double go = Math.floor(b.now / 24.0) + Math.min(1, b.now % 24 / 12.0), r = 20 + 6 * Math.sin(go * 2.1);
            b.light(LANTERN, r * Math.cos(go * 1.3), r * Math.sin(go * 1.3), 3, 4, 0.2, 0.2);
            if (b.now % 4 == 0) {
               b.smoke(r * Math.cos(go * 1.3), r * Math.sin(go * 1.3), 1, 0.045);
            }
         }
         case "vigil-field" -> { // a row of dark lanterns, only by night
            if (b.night) {
               int i = (int) (b.now % 6);
               double along = -30 + 12 * i + (b.now * 0.05) % 12;
               b.light(ParticleTypes.SOUL_FIRE_FLAME, along, 4 * Math.sin(t + i), 4, 5, 0.2, 0.3);
               b.smoke(along, 0, 4, 0.05);
            }
         }
         default -> b.smoke(0, 0, 4, 0.09);
      }
   }
}
