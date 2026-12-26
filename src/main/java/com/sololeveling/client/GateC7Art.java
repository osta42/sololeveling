package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC7;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** The Giant's Table as it is seen: one flame that breathes, warm on white linen, and a blue window in the dark. */
final class GateC7Art extends FloorArt {
   private static final int EYES = 14;

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How much of the flame's light there is: 1 when it burns quietly. */
   private static float fire() {
      float t = moodSince();
      return switch (mood()) {
         case GateC7.BREATH -> 1 - 0.16F * ramp(t, 4, 24);
         case GateC7.LOW -> 0.84F - 0.40F * ramp(t, 0, 5) + 0.03F * sin(t * 0.7F);
         case GateC7.FLARE -> 0.44F + 0.90F * ramp(t, 0, 4) - 0.34F * ramp(t, 26, 46);
         case GateC7.LEAN -> 1 - 0.30F * ramp(t, 0, 40);
         case GateC7.STILL -> 0.70F + 0.30F * ramp(t, 0, 6);
         case GateC7.DARK -> 1 - ramp(t, 0, 3);
         case GateC7.WINDOW -> 0;
         default -> 1 + 0.02F * sin(FloorTime.now() * 0.11F) + 0.015F * sin(FloorTime.now() * 0.31F);
      };
   }

   /** How far eyes have learnt the dark. */
   private static float dusk() {
      return mood() == GateC7.WINDOW ? ramp(moodSince(), 0, 80) : 0;
   }

   // ---------------------------------------------------------------- its air

   @Override
   void sky(GateSky sky) {
      float f = Math.min(1.2F, fire()), d = dusk();
      int foot = GateSky.mix(0x050407, 0x0C0A08, f), low = GateSky.mix(0x07070C, red() ? 0x2A0E0C : 0x17110D, f), mid = GateSky.mix(0x08090F, red() ? 0x38100E : 0x1E150D, f), top = GateSky.mix(0x05060A, 0x0E0A08, f);
      sky.dome(foot, GateSky.mix(low, 0x10182A, d), GateSky.mix(mid, 0x141E34, d), GateSky.mix(top, 0x0A101E, d), 0x030306);
   }

   @Override
   int fog() {
      float f = Math.min(1, fire());
      return GateSky.mix(GateSky.mix(0x08080C, red() ? 0x1C0A0C : 0x15110F, f), 0x0C1424, dusk()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60.0F;
   }

   @Override
   float fogFar() {
      return 240.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float f = fire(), w = Math.max(0, f - 1);
      float r = 0.46F + 0.88F * lit, g = 0.38F + 0.64F * lit, b = 0.38F + 0.32F * lit;
      if (red()) {
         g *= 0.80F;
         b *= 0.74F;
      }
      // when the flame lies low what is left is bluer, when it leaps it is whiter
      float dim = Math.max(0, 1 - f);
      r *= f - 0.10F * dim + w * 0.1F;
      g *= f + 0.04F * dim + w * 0.35F;
      b *= f + 0.28F * dim + w * 0.7F;
      float dark = mood() == GateC7.DARK || mood() == GateC7.WINDOW ? 1 - Math.min(1, f) : 0, d = dusk();
      r = Math.max(r, dark * (0.11F + 0.19F * d + 0.10F * d * lit));
      g = Math.max(g, dark * (0.11F + 0.27F * d + 0.12F * d * lit));
      b = Math.max(b, dark * (0.15F + 0.43F * d + 0.14F * d * lit));
      colours.set(r, g, b);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      GateC7Moves.pose(mob, shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- what stands here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % 72000L + partial;
      FloorTime.now(clock);
      switch (shape) {
         case "hall" -> hall(p, clock, state);
         case "flame", "redflame" -> flame(p, clock);
         case "cloche" -> cloche(p, state, since);
         case "slice" -> {
            for (int q = 0; q < Math.min(4, state); q++) {
               p.hide("q" + q);
            }
         }
         case "seesaw" -> seesaw(p, state, since);
         case "ring" -> ring(p, state, since);
         case "kingfork" -> {
            p.turn("fork", 9, 0, 4);
            p.turn("fork", 5 * sin(since * 1.9F) * Math.max(0, 1 - since / 50), 0, 4 * sin(since * 2.3F) * Math.max(0, 1 - since / 50));
         }
         case "gob" -> gob(p, state, since);
         case "lump" -> {
            if (state >= 100) {
               float k = Math.min(1, since / (state - 100)), up = 20 * (1 - k) * (0.35F + k);
               p.hide("bits").move("drop", 0, up, 0).turn("drop", since * 11, since * 7, 0);
            } else {
               p.hide("drop");
               float k = ramp(since, 0, 5);
               p.size("bits", 0.3F + 0.7F * k, 1, 0.3F + 0.7F * k);
            }
         }
         case "grip" -> {
            // it rides on the end of the spoon, which turns about its nut 6.2 blocks to the north
            float a = tilt(state, since) * 0.0174533F;
            p.move("bow", 0, 6.2F * sin(-a) * -1 * -1, 6.2F * (sin(1.5708F - a) - 1)).turn("bow", tilt(state, since), 0, 5 * sin(clock * 0.07F));
         }
         case "setting" -> {
            p.size("light", 1, 0.9F + 0.2F * sin(clock * 0.37F), 1);
            if (state == 1) {
               p.hide("cider");
            }
         }
         default -> {
         }
      }
   }

   private static void hall(DeepArt.Pose p, float clock, int state) {
      p.hide("a" + (1 - state % 2) + "_stalk");
      p.turn("curtainL", 1.2F * sin(clock * 0.021F), 0, 0).turn("curtainR", 1.1F * sin(clock * 0.019F + 1), 0, 0);
      float t = moodSince();
      int mood = mood();
      for (int i = 0; i < 5; i++) {
         if (mood >= GateC7.DARK) {
            p.hide("lit" + i);
            continue;
         }
         float low = mood == GateC7.LOW ? 0.45F : mood == GateC7.FLARE ? 1.35F : 1, q = low * (0.95F + 0.14F * sin(clock * 0.43F + i * 2.1F));
         float lean = mood == GateC7.BREATH || mood == GateC7.LEAN ? 26 * ramp(t, 0, 20) : mood == GateC7.LOW ? -30 * hold(t, 0, 6, 40, 70) : 0;
         p.size("lit" + i, 1, q, 1).turn("lit" + i, -lean, 0, 4 * sin(clock * 0.3F + i));
      }
      // small eyes at the edge of the light: only when it is dark, and at the end, when somebody is heard
      for (int i = 0; i < EYES; i++) {
         float show = mood == GateC7.LOW ? hold(t, 6 + i * 2, 12 + i * 2, 56, 66) : mood == GateC7.LEAN ? ramp(t, -20, 0) : mood == GateC7.STILL ? 1 - ramp(t, i, i + 2) : 0;
         float blink = Math.floorMod((int)clock + i * 37, 90) < 4 ? 0.05F : 1;
         if (show < 0.02F) {
            p.hide("eyes" + i);
         } else {
            p.size("eyes" + i, 1, show * blink, 1);
         }
      }
   }

   /** The flame: it stands, leans to the chair, lies down, leaps, and at the end goes out. North is -z: a turn below 0 leans there. */
   private static void flame(DeepArt.Pose p, float clock) {
      float t = moodSince(), lean = 0, high = 1, wide = 1, wild = 1;
      int mood = mood();
      switch (mood) {
         case GateC7.BREATH -> {
            lean = -17 * ramp(t, 0, 20);
            high = 1 + 0.12F * ramp(t, 0, 20);
            wide = 1 - 0.14F * ramp(t, 0, 20);
         }
         case GateC7.LOW -> {
            lean = -17 + 39 * ramp(t, 0, 5) - 22 * ramp(t, 22, 50);
            high = 1.12F - 0.84F * ramp(t, 0, 6);
            wide = 0.86F - 0.22F * ramp(t, 0, 6);
            wild = 2.4F;
         }
         case GateC7.FLARE -> {
            high = 0.28F + 1.72F * ramp(t, 0, 5) - 1.0F * ramp(t, 22, 46);
            wide = 0.64F + 0.66F * ramp(t, 0, 5) - 0.30F * ramp(t, 22, 46);
            wild = 1.6F;
         }
         case GateC7.LEAN -> {
            lean = -24 * ramp(t, 0, 36);
            high = 1 + 0.10F * ramp(t, 0, 36);
            wild = 0.7F;
         }
         case GateC7.STILL -> {
            lean = -24 + 24 * ramp(t, 0, 5);
            wild = 0;
         }
         case GateC7.DARK, GateC7.WINDOW -> {
            float k = mood == GateC7.WINDOW ? 99 : t;
            lean = 30 * ramp(k, 0, 3);
            high = 1 - ramp(k, 2, 5);
            wide = 1 - 0.7F * ramp(k, 2, 5);
         }
         default -> {
         }
      }
      if (high < 0.02F) {
         p.hide("fire");
         for (int i = 0; i < 5; i++) {
            p.hide("f" + i);
         }
      } else {
         p.size("fire", wide, high, wide);
         for (int i = 0; i < 5; i++) {
            float phase = clock * 0.16F - i * 0.9F;
            p.turn("f" + i, lean + wild * (1.2F + i) * sin(phase * 1.31F + 2), 0, wild * (1.4F + i) * sin(phase));
            float q = 1 + 0.05F * wild * sin(clock * 0.5F - i * 1.3F);
            p.size("f" + i, q, 1, q);
         }
      }
      boolean out = mood >= GateC7.DARK;
      float after = mood == GateC7.WINDOW ? t + 80 : t;
      if (!out) {
         p.mode("ember", 1);
      } else {
         float glow = 1.3F - 1.25F * ramp(after, 20, 200);
         p.size("ember", glow, glow, glow);
      }
      for (int i = 0; i < 8; i++) {
         if (!out || after > 190) {
            p.hide("smoke" + i);
            continue;
         }
         float k = (after + i * 9) % 72 / 72.0F, thin = (1 - k) * ramp(after, i * 9, i * 9 + 6) * (1 - ramp(after, 120, 190));
         p.move("smoke" + i, (0.4F + 1.8F * k) * sin(k * 7 + clock * 0.03F), 19 * k, 1.2F * k * sin(k * 5 + 1)).size("smoke" + i, 0.5F + thin, 0.6F + 1.4F * k, 0.5F + thin);
         if (thin < 0.05F) {
            p.hide("smoke" + i);
         }
      }
   }

   /** 0 it stands, 1 it rattles, 2 it goes up into the dark, 3 it leans on the glass, and he is loose. */
   private static void cloche(DeepArt.Pose p, int state, float since) {
      switch (state) {
         case 1 -> {
            float k = Math.max(0, 1 - since / 46);
            p.turn("cover", 2.6F * k * sin(since * 1.7F), 0, 2.2F * k * sin(since * 1.3F)).move("cover", 0, 0.12F * k * Math.abs(sin(since * 1.7F)), 0);
            p.size("line", 1 + 0.03F * sin(since * 0.2F), 1, 1 + 0.03F * sin(since * 0.2F));
         }
         case 2 -> {
            float k = Math.max(0, since - 6);
            p.move("cover", 0, 0.06F * k + 0.034F * k * k, 0).turn("cover", 0, 0, 5 * ramp(since, 0, 12)).hide("line");
         }
         case 3 -> p.turn("cover", 0, 0, -62).move("cover", 0, 6.4F, 0).hide("line");
         default -> p.hide("line");
      }
   }

   /** 0 its bowl lies down and its handle stands up; 1 he sits in it; 2 struck: the bowl flies up; 3 it comes down again. */
   private static void seesaw(DeepArt.Pose p, int state, float since) {
      p.turn("spoon", tilt(state, since), 0, 0);
   }

   private static float tilt(int state, float since) {
      float down = -15;
      return switch (state) {
         case 1 -> down + 1.5F * sin(since * 0.8F) * Math.max(0, 1 - since / 12);
         case 2 -> down - 2 * down * ramp(since, 0, 4) + 3 * sin(since * 0.9F) * Math.max(0, 1 - since / 24);
         case 3 -> -down + 2 * down * ramp(since, 0, 16);
         default -> down;
      };
   }

   /** 0 lies; 1 rolls round the dish (the server moves it), 2 settles. */
   private static void ring(DeepArt.Pose p, int state, float since) {
      if (state == 1) {
         // round and inwards to where it will lie
         float k = Math.min(1, since / 52), r = 9 * (1 - k) * (1 - 0.3F * k), a = since * 0.17F + 0.8F;
         p.move("ring", r * sin(a + 1.5708F), 0, r * sin(a)).turn("ring", 14, -a * 57.2958F - 90, since * 24);
      } else if (state == 2) {
         // it lies down as a coin does: lower and lower, faster and faster
         float k = Math.min(1, since / 46), tilt = 76 * k * k + 14, spin = since * 9 + since * since * 0.5F;
         if (k >= 1) {
            tilt = 90;
            spin = 46 * 9 + 46 * 46 * 0.5F;
         }
         p.turn("ring", tilt, spin, 0).move("ring", 0, -0.68F * ramp(tilt, 14, 90), 0);
      } else {
         p.turn("ring", 90, 40, 0).move("ring", 0, -0.68F, 0);
      }
   }

   /** 0 falls, 1 lies and glows, 2 cold. */
   private static void gob(DeepArt.Pose p, int state, float since) {
      if (state >= 100 || state == 0) {
         // out of the dark over the candle: seen in the last twelve ticks
         float left = Math.max(0, state - 100 - since);
         p.hide("pat").hide("hot").size("drop", 1.7F, 2 + 0.2F * sin(since), 1.7F).move("drop", 0, left * (1.6F + left * 0.03F), 0).turn("drop", 0, since * 9, 0);
      } else {
         float wide = 0.7F + 1.1F * ramp(since, 0, 4);
         p.hide("drop").size("pat", wide, 0.9F, wide);
         p.size("hot", 1.02F, state == 1 ? 1.02F : 0.5F, 1.02F);
         if (state == 2) {
            p.hide("hot");
         }
      }
   }

   /** The clock of the last frame, for what flickers without knowing of any thing in the world. */
   private static final class FloorTime {
      private static float clock;

      static float now() {
         return clock;
      }

      static void now(float to) {
         clock = to;
      }
   }
}
