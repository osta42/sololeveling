package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD5;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** The Crows' Assize as it is seen: winter grey, one low band of brass in the west, and a flock that has a mood. */
final class GateD5Art extends FloorArt {
   private static float clock;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean risen() {
      return mood() == GateD5.RISEN || mood() == GateD5.RISEN_NAMED;
   }

   private static boolean named() {
      return mood() == GateD5.NAMED || mood() == GateD5.RISEN_NAMED;
   }

   /** How much of the day there is. */
   private static float day() {
      float t = moodSince();
      return switch (mood()) {
         case GateD5.NAMED -> 1 - 0.12F * ramp(t, 0, 16);
         case GateD5.RISEN -> 0.88F - 0.10F * ramp(t, 0, 24);
         case GateD5.RISEN_NAMED -> 0.78F - 0.06F * ramp(t, 0, 16);
         case GateD5.HUSH -> 0.78F + 0.12F * ramp(t, 0, 60);
         case GateD5.LEAVING -> 0.90F + 0.10F * ramp(t, 0, 120);
         case GateD5.EMPTY -> 1;
         default -> 0.88F + 0.12F * ramp(t, 0, 30);
      };
   }

   /** How far the evening sun has come out. */
   private static float evening() {
      return mood() == GateD5.EMPTY ? 0.25F + 0.75F * ramp(moodSince(), 0, 70) : mood() == GateD5.LEAVING ? 0.25F * ramp(moodSince(), 30, 120) : 0;
   }

   // ---------------------------------------------------------------- its air

   @Override
   void sky(GateSky sky) {
      float d = day(), e = evening();
      boolean red = red();
      int foot = GateSky.mix(0x2A2E32, 0x6E7478, d), low = GateSky.mix(0x3A3F44, 0x9AA0A4, d), mid = GateSky.mix(0x454B51, red ? 0xA39A98 : 0xACB1B2, d), high = GateSky.mix(0x2C3238, 0x6C767F, d), top = GateSky.mix(0x1C2126, 0x49535D, d);
      mid = GateSky.mix(mid, 0xE8C894, e * 0.65);
      high = GateSky.mix(high, 0x8E98A6, e * 0.5);
      sky.dome(foot, low, mid, high, top);
      int band = red ? 0xC23A2A : 0xF0C878, glow = red ? 0x701C16 : 0xE6C27A;
      // the low sun, behind cloud for as long as they sit
      sky.disc(90, 4 + 2 * e, 0.6 + 1.8 * e, alpha(0xFFF0CC, 0.35 + 0.65 * e), 16 + 16 * e, alpha(band, 0.55 + 0.35 * e));
      sky.curtain(20, 160, 0.5, 9 + 9 * e, alpha(band, 0.85), 1.2, 0.02, 3);
      sky.curtain(45, 135, 1.5, 6 + 5 * e, alpha(red ? 0xE0503A : 0xFFE2A4, 0.9), 0.8, 0.03, 8);
      // long banks of cloud, all going one way
      sky.bank(13, 19, 7, alpha(GateSky.mix(0x363D44, 0x7E878E, d), 0.55), -0.10, 5);
      sky.bank(24, 33, 9, alpha(GateSky.mix(0x2E353C, 0x6A747D, d), 0.45), -0.16, 11);
      sky.bank(40, 52, 12, alpha(GateSky.mix(0x252B32, 0x58626C, d), 0.40), -0.24, 17);
      // far fells
      sky.bank(-16, 2.2, 3.2, 0xFF000000 | GateSky.mix(GateSky.mix(0x40464B, 0x8A9195, d), glow, 0.22 + 0.2 * e), 0, 2);
      sky.bank(-18, -0.6, 3.0, 0xFF000000 | GateSky.mix(GateSky.mix(0x33383C, 0x72787A, d), glow, 0.10 + 0.2 * e), 0, 7);
      sky.bank(-24, -4.6, 2.6, 0xFF000000 | GateSky.mix(0x2A2D2F, 0x5E6260, d), 0, 13);
   }

   private static int alpha(int colour, double share) {
      return (int)(255 * Math.clamp(share, 0, 1)) << 24 | colour & 0xFFFFFF;
   }

   @Override
   int fog() {
      return GateSky.mix(GateSky.mix(0x3C4247, red() ? 0x8E8482 : 0x8F979D, day()), 0xD8BE94, evening() * 0.5) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 40.0F;
   }

   @Override
   float fogFar() {
      return 190.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float d = day(), e = evening();
      float r = 0.24F + 0.62F * lit, g = 0.25F + 0.63F * lit, b = 0.28F + 0.64F * lit;
      if (red()) {
         g *= 0.90F;
         b *= 0.88F;
      }
      colours.set(r * d * (1 + 0.28F * e), g * d * (1 + 0.10F * e), b * d * (1 - 0.18F * e));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      GateD5Moves.pose(mob, shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- what is here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      clock = prop.level().getGameTime() % 72000L + partial;
      switch (shape) {
         case "hall" -> hall(p, state, since);
         case "roost" -> roost(p);
         case "wheel" -> wheel(p, state, age);
         case "stream" -> stream(p, state, since);
         case "cordon" -> cordon(p, state, since);
         case "spout" -> spout(p, state, since);
         case "papers" -> papers(p, state, since);
         case "jurybox" -> jurybox(p, state, since);
         case "heap" -> heap(p, state, since);
         case "bell", "mirror", "key" -> shines(p, shape, state, since);
         case "gate" -> gate(p, state, since);
         case "hoard" -> hoard(p, state, since);
         case "last" -> last(p, state, since);
         case "relics" -> relics(p, since);
         case "quill" -> p.move("pen", 0, 1.6F * (1 - ramp(since, 0, 3)) - 1.7F * ramp(since, 34, 46), 0).turn("pen", 10 * sin(since * 1.7F) * Math.max(0, 1 - since / 16), 0, 0);
         default -> {
         }
      }
   }

   /** Beats the wings of a whole layer: up through flat to down, on two bones that take turns. */
   static void beat(DeepArt.Pose p, String layer, float phase, float share) {
      float s = 0.25F + share * sin(phase);
      if (s >= 0) {
         p.hide(layer + "d").size(layer + "u", 1, s + 0.04F, 1);
      } else {
         p.hide(layer + "u").size(layer + "d", 1, 0.04F - s, 1);
      }
   }

   private static void hall(DeepArt.Pose p, int state, float since) {
      float still = state == 0 ? 0 : ramp(since, 0, 30);
      for (int g = 0; g < 10; g++) {
         // gusts come from the west and cross the hill
         float gust = 0.5F + 0.5F * sin(clock * 0.055F - g * 0.6F), flutter = sin(clock * 0.6F + g * 2);
         float x = (0.02F + 0.11F * gust * gust + 0.015F * flutter * gust) * (1 - still) - 0.15F * still;
         p.move("t" + g, x, -0.05F * gust * (1 - still) + 0.05F * still, 0);
      }
   }

   private static void roost(DeepArt.Pose p) {
      float t = moodSince();
      int mood = mood();
      for (int g = 0; g < 8; g++) {
         boolean gone = mood == GateD5.EMPTY || mood == GateD5.LEAVING && t > 6 + g * 13 || risen() && g % 2 == 1 && t > g * 2;
         if (gone) {
            p.hide("r" + g);
            continue;
         }
         // idle: now one part looks round, now another. Named: all at once
         boolean left = named() ? t < 1.5F && g % 2 == 0 : mood == GateD5.HUSH ? t > 26 + g * 5 : (int)(clock / 37 + g * 5.3F) % 3 == 0 ^ g % 2 == 0;
         p.hide("r" + g + (left ? "b" : "a"));
      }
   }

   /** Five rings of crows round the crown, each its own size, height and pace. */
   private static void wheel(DeepArt.Pose p, int which, float age) {
      float wide = switch (which) {
         case 0 -> 0.80F;
         case 1 -> 1.15F;
         case 2 -> 1.45F;
         case 3 -> 1.0F;
         default -> 1.75F;
      }, high = which == 0 ? 2 : which == 1 ? 13 : which == 2 ? -5 : which == 3 ? 23 : 17, pace = (which % 2 == 0 ? 1 : 0.8F) * (0.85F - 0.09F * which), t = moodSince();
      if (risen()) {
         float k = ramp(t, 0, 50);
         wide *= 1 - 0.22F * k;
         high -= 7 * k;
         pace *= 1.5F;
      } else if (named()) {
         wide *= 1 - 0.08F * ramp(t, 0, 20);
      } else if (mood() == GateD5.LEAVING || mood() == GateD5.EMPTY) {
         float k = mood() == GateD5.EMPTY ? 1 : ramp(t, 8 + which * 14, 100 + which * 12);
         if (k > 0.985F) {
            p.hide("root");
            for (int g = 0; g < 10; g++) {
               p.hide("w" + g);
            }
            return;
         }
         // it opens, tilts to the west, and draws out into the light
         p.move("root", -150 * k * k, 6 * k - 16 * k * k, -14 * k);
         wide *= 1 - 0.55F * k;
      }
      p.move("root", 0, high, 0).size("root", wide, 1, wide).turn("root", (6 + 2 * which) * sin(clock * 0.004F + which), 0, 9 * sin(clock * 0.0033F + which * 1.7F));
      for (int g = 0; g < 10; g++) {
         p.turn("w" + g, 0, clock * pace * (1 + 0.04F * (g % 3)) + g * 31 + which * 70, 0).move("w" + g, 0, 1.6F * sin(clock * 0.02F + g * 1.3F), 0);
         // crows beat a while, then sail
         float sail = ramp(sin(clock * 0.03F + g * 1.9F + which), 0.2F, 0.7F);
         beat(p, "w" + g, clock * 0.62F + g * 1.1F, 0.95F - 0.75F * sail);
      }
   }

   /** One long line. State 0: thin and far, coming out of the light to the tree. 1: all of them leave, over the hunters' heads. */
   private static void stream(DeepArt.Pose p, int state, float since) {
      for (int g = 0; g < 14; g++) {
         String b = "s" + g;
         float x, y, z, k, x1, y1, z1;
         if (state == 0) {
            if (mood() >= GateD5.HUSH && mood() != GateD5.RISEN_NAMED) {
               p.hide(b);
               continue;
            }
            k = (clock * 0.0022F + g / 14.0F) % 1.0F;
         } else {
            k = (since - g * 9) / 130;
            if (k <= 0 || k >= 1) {
               p.hide(b);
               continue;
            }
            k = 1 - k;
         }
         float q = k + (state == 0 ? 0.01F : -0.01F);
         x = -150 * (1 - k) - 4 * k;
         x1 = -150 * (1 - q) - 4 * q;
         y = state == 0 ? 20 + 12 * k + 5 * sin(k * 9) : 14 + 14 * k * k + 4 * sin(k * 8);
         y1 = state == 0 ? 20 + 12 * q + 5 * sin(q * 9) : 14 + 14 * q * q + 4 * sin(q * 8);
         z = state == 0 ? -60 + 36 * k + 14 * sin(k * 7) : 6 - 30 * k * k + 12 * sin(k * 6);
         z1 = state == 0 ? -60 + 36 * q + 14 * sin(q * 7) : 6 - 30 * q * q + 12 * sin(q * 6);
         float yaw = (float)Math.toDegrees(Math.atan2(x1 - x, z1 - z)), size = state == 0 ? 0.9F : 1.25F;
         p.move(b, x, y, z).turn(b, 0, yaw, 0).size(b, size, 1, size * 1.3F);
         beat(p, b, clock * 0.66F + g * 1.7F, 0.95F);
      }
   }

   private static void cordon(DeepArt.Pose p, int state, float since) {
      float in = state == 0 ? ramp(since, 0, 34) : 1, off = state == 0 ? 0 : ramp(since, 0, 60);
      for (int g = 0; g < 8; g++) {
         String b = "c" + g;
         if (off > 0.98F) {
            p.hide(b);
            continue;
         }
         float wide = 1 + 1.1F * (1 - in) + 0.9F * off + 0.018F * sin(clock * 0.11F + g);
         p.turn(b, 0, clock * (1.5F + 0.13F * (g % 4)) + g * 47, 0).size(b, wide, 1, wide).move(b, 0, 22 * (1 - in) + 24 * off + 0.22F * sin(clock * 0.09F + g * 2), 0);
         beat(p, b, clock * 0.8F + g * 1.9F, 0.95F);
      }
   }

   /** 0 up from the bench, round, and down again into one shape. 1 out of an empty robe. 2 a part of the tree lets go. 3 the Jury is scattered. */
   private static void spout(DeepArt.Pose p, int state, float since) {
      float end = state == 0 ? 52 : state == 2 ? 70 : 46;
      for (int g = 0; g < 7; g++) {
         String b = "p" + g;
         float t = since - g * (state == 0 ? 1.5F : 0.8F);
         if (t < 0 || t > end) {
            p.hide(b);
            continue;
         }
         float wide, up;
         if (state == 0) {
            wide = 0.5F + 2.0F * hold(t, 0, 16, 26, 42);
            up = 5.5F * hold(t, 0, 18, 24, 42) - 0.12F * g * ramp(t, 30, 42);
         } else {
            float k = t / end, far = state == 1 ? 7 : state == 2 ? 9 : 5;
            wide = (state == 2 ? 2 : 0.6F) + far * k;
            up = (state == 2 ? 16 : 12) * k * k + 1.2F * k + (g % 3) * 2 * k;
         }
         p.turn(b, 0, t * (state == 0 ? 15 : 6) + g * 51, 0).size(b, wide / 5, Math.min(1, wide / 3), wide / 5).move(b, state == 0 ? 0 : 3 * t / end, up, 0);
         beat(p, b, clock * 0.9F + g * 1.4F, 1);
      }
   }

   private static void papers(DeepArt.Pose p, int state, float since) {
      float now = state == 0 ? clock : clock - since, fall = state == 0 ? 0 : ramp(since, 0, 44);
      for (int i = 0; i < 12; i++) {
         float k = (now * (0.0032F + 0.0009F * (i % 4)) + i * 0.137F) % 1.0F, x = -46 + 92 * k, z = -20 + (i * 23) % 58 + 4 * sin(k * 9 + i);
         float d = (float)Math.sqrt(x * x + z * z), ground = -10 * ramp(d, 20, 36);
         float y = ground + 1.0F + 1.8F * (1 + sin(k * 21 + i * 2)) + 3.0F * hold(k, 0.3F, 0.5F, 0.5F, 0.7F);
         y += (ground + 0.12F - y) * fall;
         float wild = 1 - fall;
         p.move("q" + i, x, y, z).turn("q" + i, wild * 70 * sin(now * 0.13F + i), now * 4 + i * 40, wild * 80 * sin(now * 0.17F + i * 2));
         if (k < 0.03F || k > 0.97F) {
            p.hide("q" + i);
         }
      }
   }

   /** 0 they sit; 1 they have gone up; 2 they come home. */
   private static void jurybox(DeepArt.Pose p, int state, float since) {
      boolean over = mood() == GateD5.LEAVING && moodSince() > 60 || mood() == GateD5.EMPTY;
      for (int i = 0; i < 12; i++) {
         String b = "j" + i;
         if (over || state == 1 && since > i * 0.5F || state == 2 && since < 6 + i * 2) {
            p.hide(b);
            continue;
         }
         boolean left = named() || (int)(clock / 41 + i * 3.7F) % 3 == 0;
         p.hide(b + (left ? "x" : "h"));
         p.move(b, 0, 0.05F * Math.max(0, sin(clock * 0.07F + i * 2.3F) - 0.8F) * 4, 0).turn(b, 3 * sin(clock * 0.05F + i), 0, 0);
      }
   }

   private static void heap(DeepArt.Pose p, int state, float since) {
      if (state == 1) {
         p.hide("sleep");
         return;
      }
      for (int g = 0; g < 3; g++) {
         p.size("n" + g, 1 + 0.014F * sin(clock * 0.05F + g * 2), 1 + 0.03F * sin(clock * 0.05F + g * 2), 1 + 0.014F * sin(clock * 0.05F + g * 2));
      }
   }

   /** 0 it shines, and winks now and then. 1 struck: it swings and flashes. 2 dull. */
   private static void shines(DeepArt.Pose p, String shape, int state, float since) {
      p.hide("swing" + (state == 2 ? 0 : 1));
      float swing = state == 1 ? 34 * Math.max(0, 1 - since / 110) * sin(since * 0.42F) : 2.5F * sin(clock * 0.06F);
      if (shape.equals("mirror")) {
         p.turn("swing0", 0, state == 1 ? since * 17 * Math.max(0.25F, 1 - since / 110) : 6 * sin(clock * 0.05F), 0).turn("swing1", 0, 18, 0);
      } else {
         p.turn("swing0", 0, 0, swing).turn("swing1", 0, 0, 2 * sin(clock * 0.06F));
      }
      float wink = state == 1 ? 0.7F + 0.5F * sin(since * 0.9F) : state == 2 ? 0 : Math.max(0, sin(clock * 0.045F + shape.length()) - 0.86F) * 5;
      if (wink < 0.05F) {
         p.hide("flash");
      } else {
         p.size("flash", wink, wink, wink).turn("flash", 0, clock * 3, 0).turn("flash", 0, 0, clock * 2);
      }
   }

   private static void gate(DeepArt.Pose p, int state, float since) {
      if (state == 1) {
         p.hide("sat").turn("leaf", 0, -104 * ramp(since, 8, 34) + 5 * sin(since * 0.4F) * Math.max(0, 1 - since / 70), 0);
      }
   }

   private static void hoard(DeepArt.Pose p, int state, float since) {
      p.size("bird", 1, 1 + 0.03F * sin(clock * 0.05F), 1);
      if (state == 0) {
         p.hide("open").hide("gift").turn("bhead", 38, 62, 0);
      } else {
         float k = ramp(since, 0, 14), fall = ramp(since, 22, 32);
         p.turn("bhead", 38 * (1 - k) + 8 * hold(since, 16, 20, 24, 30), 62 * (1 - k) + 24 * sin(clock * 0.04F) * k, 14 * k * sin(clock * 0.03F));
         if (since < 6) {
            p.hide("open");
         } else {
            p.hide("shut");
         }
         p.move("gift", 0, -0.45F * fall, 0.35F * fall).turn("gift", 80 * fall, 0, 0);
         if (since < 16) {
            p.hide("gift");
         }
      }
   }

   /** 0 and 1: it sits and looks (black, white). 2 and 3: it goes. */
   private static void last(DeepArt.Pose p, int state, float since) {
      String b = state % 2 == 0 ? "black" : "white";
      p.hide(state % 2 == 0 ? "white" : "black");
      if (state < 2) {
         float left = hold(since, 14, 18, 30, 33), right = ramp(since, 34, 38);
         p.hide(b + "L").hide(b + "R").turn(b + "head", 6, 52 * left - 52 * right, 16 * right - 16 * left);
      } else {
         float beat = 48 * sin(since * 0.75F), k = since / 20;
         p.hide(b + "fold").turn(b + "L", 0, 0, beat).turn(b + "R", 0, 0, -beat).turn(b, -14, 0, 0);
         p.move(b, 0, 1.2F * k + 0.9F * k * k, 2.5F * k + 4.2F * k * k);
      }
   }

   private static void relics(DeepArt.Pose p, float since) {
      float k = 1 - ramp(since, 8, 40);
      p.move("wig", 0.4F * sin(since * 0.16F) * k, 3.0F * k, 0).turn("wig", 10 * k * sin(since * 0.2F), 40 * k, 12 * k * sin(since * 0.16F));
      float m = 1 - ramp(since, 0, 8);
      p.move("maul", 0, 1.6F * m, 0).turn("maul", -70 * m, 0, 0).move("wire", 0, 3.4F * (1 - ramp(since, 4, 14)), 0);
   }
}
