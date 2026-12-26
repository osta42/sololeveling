package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.DeepBoss;
import com.sololeveling.Floor14Mobs.Clinker;
import com.sololeveling.Floor14Mobs.Pall;
import com.sololeveling.Floor14Mobs.Raker;
import com.sololeveling.Floor14Mobs.Tally;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import org.joml.Vector3f;

/**
 * How the Incinerator moves: fire that runs in from both ends of a lane, names that light row by row, and the four that a
 * fire leaves. Its air is black-red and turns grey as the furnaces go out.
 */
final class Floor14Art extends FloorArt {
   private static final String[] PARTS = {"a", "b", "c"}, LIMBS = {"shinL", "shinR", "legL", "legR", "body", "armL", "armR", "foreL", "foreR"};
   /** 0 while all burns, 1 when nothing does; eased. */
   private static float cold;

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      int r = (int)(255 * (0.075F + (0.06F - 0.075F) * cold)), g = (int)(255 * (0.045F + (0.06F - 0.045F) * cold)), b = (int)(255 * (0.04F + (0.065F - 0.04F) * cold));
      return r << 16 | g << 8 | b;
   }

   @Override
   float fogNear() {
      return 50.0F;
   }

   @Override
   float fogFar() {
      return 190.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.29F - 0.03F * cold + (1.0F - 0.1F * cold) * lit, 0.25F + 0.02F * cold + (0.86F + 0.02F * cold) * lit, 0.26F + 0.05F * cold + (0.72F + 0.12F * cold) * lit);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      if (shape.equals("hall")) {
         float want = Math.min(state, 6) / 6.0F;
         cold += Math.clamp(want - cold, -0.004F, 0.004F);
      }
      thing(p, shape, age + (shape.equals("fire") ? prop.getId() * 1.7F : 0), state, since);
   }

   /** Turns a thing's bones; apart from the game's own objects, so that it can be looked at without a game. */
   static void thing(DeepArt.Pose p, String shape, float age, int state, float t) {
      if (shape.startsWith("sleeper")) {
         float[] from = {0, 5, 9};
         for (int i = 0; i < 3 && state == 1; i++) {
            float d = ramp(t, from[i], from[i] + 21);
            p.size("a" + i, 1 + 0.16F * d, 1 - 0.88F * d, 1 + 0.06F * d);
         }
         return;
      }
      if (shape.startsWith("reader")) {
         reader(p, state, t);
         return;
      }
      switch (shape) {
         case "hall" -> {
            p.turn("lid0", 0, 0, -97 + 1.5F * sin(age * 0.03F));
            float open = state == 7 ? -98 * ramp(t, 0, 16) - 9 * hold(t, 14, 19, 20, 30) : 0;
            p.turn("lid1", 0, 0, open).turn("lid2", 0, 0, open);
         }
         case "fire" -> fire(p, age, state, t);
         case "hearth" -> hearth(p, age, state, t);
         case "door" -> {
            float fall = state == 1 ? Math.min(1, t / 7) : 0, up = 9.4F * (1 - fall * fall) + (state == 1 ? 0.35F * hold(t, 7, 9, 9, 12) + 0.1F * hold(t, 12, 13.5F, 13.5F, 15) : 0);
            p.move("door", 0, up, 0).turn("door", state == 1 ? 1.6F * hold(t, 7, 8.5F, 9, 14) : 0, 0, 0);
         }
         case "names" -> names(p, state, t);
         case "inked" -> {
            for (int r = 0; r < 72; r++) {
               p.hide("c" + r);
               if (state == 0 || t < r * 1.4F) {
                  p.hide("r" + r);
               }
            }
            if (state == 0 || t < 4) {
               p.hide("twelve").hide("last").hide("third");
            }
            for (int b = 0; b < 4; b++) {
               if (state == 0) {
                  p.hide("cut" + b);
               }
            }
         }
         case "tag" -> {
            // it was thrown up, turning; it comes down on edge and falls over
            float d = Math.min(1, t / 18), over = ramp(t, 18, 24), gone = ramp(t, 28, 34);
            p.move("root", 0, 6.4F * (1 - d * d) + 0.03F, 0).turn("root", 82 * over, (1 - d) * t * 34, 14 * (1 - d) * sin(t * 0.7F));
            p.size("root", 1 - gone, 1 - gone, 1 - gone);
         }
         default -> {
         }
      }
   }

   private static void fire(DeepArt.Pose p, float age, int state, float t) {
      boolean hush = state == 1 || state == 4, burn = state == 2;
      float draw = state == 4 ? 60 : 40, in = hush ? t / draw : 0;
      int maw = state == 3 ? -1 : burn ? t < 34 ? 2 : 1 : hush ? in > 0.62F ? 2 : in > 0.25F ? 1 : 0 : 0;
      for (int i = 0; i < 3; i++) {
         if (i != maw) {
            p.hide("maw" + i);
         } else {
            p.size("maw" + i, 1, 0.9F + 0.16F * sin(age * 0.5F) + 0.1F * sin(age * 0.83F), 1).turn("maw" + i, hush ? -9 * in : 5, 0, 3 * sin(age * 0.37F));
         }
      }
      for (int j = 0; j < 6; j++) {
         if (!hush) {
            p.hide("run" + j);
            continue;
         }
         // ribbons of ash, home to the mouth: faster as the breath deepens
         float at = (t * t / draw * 0.45F + t * 0.16F + j * 2.3F) % 13, seen = hold(at, 0, 2.5F, 10.5F, 13) * ramp(t, j * 3, j * 3 + 8) * (1 - ramp(t, draw - 2, draw));
         p.move("run" + j, 0.12F * sin(age * 0.3F + j), -0.42F * (1 - seen), 5 - at).size("run" + j, 1, 1, 1);
      }
      for (int i = 0; i < 8; i++) {
         String k = "k" + i;
         // exactly as Floor14Fight.burns: up by the tick after its number, whole until 37 less it
         float up = burn ? ramp(t, i - 0.4F, i + 1.2F) * (1 - ramp(t, 37 - i, 40.5F - i * 0.9F)) : 0;
         boolean line = hush && t > draw * (0.2F + 0.055F * i) || burn && t < 37 - i;
         if (!line) {
            p.hide("kerb" + i);
         } else {
            p.size("kerb" + i, 1, 1 + 1.6F * ramp(t, draw - 14, draw) * (0.6F + 0.4F * sin(t * 1.3F)), 1);
         }
         if (up <= 0.01F) {
            p.hide(k);
            continue;
         }
         p.size(k, 1, up, 0.55F + 0.45F * up);
         float rise = (age * 0.045F + i * 0.37F) % 1;
         p.move(k + "s", 0.3F * sin(age * 0.2F + i), 1.5F * rise, 1.1F * rise).mode(k + "s", rise > 0.92F ? 3 : 0);
         for (int q = 0; q < 3; q++) {
            float o = i * 1.9F + q * 2.1F;
            p.size(k + PARTS[q], 1, 0.86F + 0.15F * sin(age * 0.71F + o) + 0.1F * sin(age * 1.37F + o * 2), 1).turn(k + PARTS[q], 1.4F * sin(age * 0.55F + o), 0, 1.6F * sin(age * 0.47F + o));
         }
      }
   }

   private static void hearth(DeepArt.Pose p, float age, int state, float t) {
      for (int j = 0; j < 6; j++) {
         if (state != 3) {
            p.hide("run" + j);
            continue;
         }
         float at = (t * t / 40 * 0.4F + t * 0.18F + j * 2.1F) % 12, seen = hold(at, 0, 2, 9.5F, 12) * ramp(t, j * 2, j * 2 + 8);
         p.move("run" + j, 0.15F * sin(age * 0.3F + j), -0.42F * (1 - seen), 4 - at);
      }
      for (int i = 0; i < 16; i++) {
         float far = Math.abs(i - 7.5F), high = 0;
         if (state == 1) {
            // it catches in the middle and climbs; when the names are lit it makes room for them
            high = ramp(t, far * 1.5F, far * 1.5F + 26) * (1 - 0.76F * ramp(t, 44, 76)) * (1 - 0.35F * ramp(t, 100, 128));
         } else if (state == 2) {
            high = 0.62F * ramp(t, far * 0.12F, 3) * (1 - ramp(t, 30, 38));
         }
         if (state != 3 && !(state == 2 && t < 30)) {
            p.hide("line" + i);
         } else {
            boolean seen = state == 2 || t > 8 + far * 2;
            p.mode("line" + i, seen ? 0 : 3).size("line" + i, 1, 1 + 1.4F * ramp(t, 26, 40), 1);
         }
         if (state == 0 || (state == 3 && t < 10 + far)) {
            p.hide("coal" + i);
         } else if (sin(age * 0.13F + i * 2.3F) < -0.55F) {
            p.mode("coal" + i, 1);
         }
         for (int q = 0; q < 2; q++) {
            String k = "h" + i + (q == 0 ? "a" : "b");
            if (high < 0.02F) {
               p.hide(k);
               continue;
            }
            float o = i * 1.3F + q * 2.4F;
            p.size(k, 1, high * (0.92F + 0.13F * sin(age * 0.6F + o) + 0.07F * sin(age * 1.21F + o)), 0.5F + 0.5F * Math.min(1, high * 2)).turn(k, 0, 0, 2.6F * sin(age * 0.41F + o))
               .move(k, 0.16F * sin(age * 0.5F + o), 0, 0);
         }
      }
   }

   private static void names(DeepArt.Pose p, int state, float t) {
      for (int r = 0; r < 72; r++) {
         float on = state == 1 ? r * 0.92F : r * 0.16F, off = state == 1 ? 110 + (71 - r) * 0.55F : 56 + (71 - r) * 0.12F, wait = state == 1 ? 9 : 3;
         boolean lit = state != 0;
         // cherry first, then the strokes themselves; and it goes the same way
         p.mode("c" + r, !lit || t < on || t > off + 7 ? 3 : t > off + 3 ? 1 : 0);
         p.mode("r" + r, !lit || t < on + wait || t > off + 3 ? 3 : t > off ? 1 : 0);
      }
      for (int b = 0; b < 4; b++) {
         p.mode("cut" + b, state == 0 || t < b * 5 || t > (state == 1 ? 160 : 72) ? 3 : 0);
      }
      float last = state == 1 ? 150 : 66;
      int near = state == 0 || t < 5 || t > last + 4 ? 3 : t > last ? 1 : 0;
      p.mode("twelve", near).mode("last", near).mode("third", near);
   }

   private static void reader(DeepArt.Pose p, int state, float t) {
      String[] parts = {"top", "mid", "low"};
      for (int i = 0; i < 3; i++) {
         float d = state == 2 ? 1 : ramp(t, i * 12, i * 12 + 22);
         if (state == 0 || d <= 0) {
            p.hide(parts[i]);
            continue;
         }
         // flakes that stop in the air, on something
         p.move(parts[i], 0, 0.45F * (1 - d), 0).size(parts[i], 0.7F + 0.3F * d, 0.2F + 0.8F * d, 0.7F + 0.3F * d);
         if (state == 2) {
            float f = ramp(t, 8 - i * 4, 26 - i * 3);
            p.move(parts[i], 0, new float[] {-1.42F, -0.82F, -0.2F}[i] * f, 0.1F * f).size(parts[i], 1 + 0.35F * f, 1 - 0.9F * f, 1 + 0.35F * f);
         }
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      creature(p, shape, age + mob.getId() * 3.1F, act, t, walk, step, dying, mob.flag(0), mob.flag(1));
   }

   static void creature(DeepArt.Pose p, String shape, float age, int act, float t, float walk, float step, float dying, boolean hot, boolean half) {
      switch (shape) {
         case "clinker" -> clinker(p, age, act, t, walk, step, dying, hot, half);
         case "raker" -> raker(p, age, act, t, walk, step, dying, hot);
         case "pall", "pallhot" -> pall(p, age, act, t, walk, step, dying, hot);
         case "tally" -> tally(p, age, act, t, walk, step, dying, hot, half);
         default -> {
         }
      }
   }

   private static void clinker(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean hot, boolean bursts) {
      // 0 dark, 1 cherry, 2 orange, 3 yellow
      int heat = hot ? 2 : act == DeepBoss.SLEEP ? 1 : 1;
      float roll = 0, lift = 0, side = 0;
      switch (act) {
         case DeepBoss.SLEEP -> {
            side = 7;
            lift = -0.05F;
         }
         case DeepBoss.WAKE -> {
            roll = -14 * ramp(t, 0, 4);
            side = 6 * sin(t * 2.2F);
         }
         case Clinker.RIDE -> {
            roll = t * 38;
            lift = 0.16F * Math.abs(sin(t * 0.7F));
         }
         case Clinker.ROLL -> {
            if (t < 16) {
               roll = -30 * ramp(t, 0, 9) + 2.5F * sin(t * 2.6F) * ramp(t, 6, 14);
               lift = 0.08F * ramp(t, 0, 9);
            } else {
               roll = -30 + Math.min(t - 16, 13) * 43 - 9 * hold(t, 29, 31, 31, 34);
               lift = t < 29 ? 0.12F * Math.abs(sin((t - 16) * 0.75F)) : 0;
            }
         }
         case Clinker.BOUNCE -> {
            // flat against the bricks, off them spinning askew, then over and over
            float flat = hold(t, 0, 1, 2, 5), hop = hold(t, 2, 6, 6, 11);
            p.size("body", 1 + 0.16F * flat, 1 + 0.16F * flat, 1 - 0.32F * flat);
            roll = 49 + Math.clamp(t - 2, 0, 13) * 47 - 9 * hold(t, 15, 17, 17, 20);
            lift = 0.42F * hop + (t > 11 && t < 15 ? 0.1F * Math.abs(sin(t)) : 0);
            side = 38 * hold(t, 2, 6, 8, 14) * sin(t * 0.9F);
            heat = hot || t < 9 ? 2 : 1;
         }
         case Clinker.LIES -> {
            roll = -400 * (1 - ramp(t, 0, 9)) * (t < 9 ? 1 : 0) + 180;
            side = 16 * hold(t, 0, 6, 8, 16) + 4 * sin(t * 0.8F) * ramp(t, 22, 28);
            heat = hot ? 2 : 0;
         }
         case Clinker.CRACK -> {
            heat = t < 22 ? (t * t / 60) % 1.6F > 0.75F || t > 17 ? 3 : 2 : t < 27 ? 3 : 0;
            float swell = 0.1F * ramp(t, 2, 21) * (1 - ramp(t, 22, 25));
            p.size("body", 1 + swell, 1 + swell, 1 + swell);
            for (int i = 0; i < 4; i++) {
               float o = 0.13F * ramp(t, 4, 21) + 0.22F * hold(t, 21, 23, 24, 36);
               p.move("p" + i, (i & 1) == 0 ? -o : o, o * 0.4F, i < 2 ? o : -o);
            }
            side = t < 22 ? 2.2F * sin(t * 3.1F) * ramp(t, 4, 20) : 0;
         }
         case DeepBoss.REEL -> {
            roll = -24 * hold(t, 0, 5, 24, 38);
            side = 18 * sin(t * 0.35F) * hold(t, 0, 5, 24, 38);
         }
         default -> {
            // it moves by falling over: a quarter turn, a knock, a quarter turn
            float q = step * 0.42F, whole = (float)Math.floor(q), f = ramp(q - whole, 0.12F, 0.95F);
            roll = (whole % 4 + f) * 90;
            lift = 0.2F * sin(f * 3.1416F) * Math.min(1, walk * 3);
            side = 2 * sin(age * 0.09F);
         }
      }
      p.turn("body", roll, 0, side).move("body", 0, lift, 0);
      // it dies in 46 ticks; with a hunter near, the first 16 of them it swells
      float ticks = dying * 46;
      boolean swelling = bursts && dying > 0 && ticks < 16;
      if (swelling) {
         float d = ramp(ticks, 0, 15), quake = d * sin(ticks * 3.3F);
         heat = ticks > 11 || sin(ticks * ticks * 0.09F) > 0 ? 3 : 2;
         p.size("body", 1 + 0.2F * d, 1 + 0.26F * d, 1 + 0.2F * d).move("body", 0.03F * quake, 0.1F * d, 0).turn("body", 0, 0, 5 * quake);
         for (int i = 0; i < 4; i++) {
            float o = 0.17F * d;
            p.move("p" + i, (i & 1) == 0 ? -o : o, o * 0.5F, i < 2 ? o : -o);
         }
         dying = 0;
      } else if (dying > 0) {
         dying = Math.clamp(bursts ? (ticks - 15) / 31 : ticks / 34, 0.001F, 1.0F);
      }
      if (dying > 0) {
         heat = dying < 0.22F ? 3 : dying < 0.45F ? 2 : dying < 0.75F ? 1 : 0;
         float out = ramp(dying, 0, 0.4F), down = ramp(dying, 0.12F, 0.5F);
         for (int i = 0; i < 4; i++) {
            float x = ((i & 1) == 0 ? -1 : 1) * (bursts ? 1.7F : 1), z = (i < 2 ? 1 : -1) * (bursts ? 1.7F : 1);
            p.move("p" + i, x * 0.5F * out, 0.2F * hold(dying, 0, 0.15F, 0.2F, 0.4F) - 0.2F * down, z * 0.45F * out).turn("p" + i, z * 50 * out, 20 * i * out, -x * 62 * out);
         }
         p.hide("core0").hide("core1").hide("core2");
      }
      for (int i = 0; i < 4; i++) {
         p.mode("p" + i + "w", heat == 1 ? 0 : heat == 0 ? 1 : 3).mode("p" + i + "k", heat == 2 ? 0 : 3).mode("p" + i + "y", heat == 3 ? 0 : 3);
      }
      if (dying == 0) {
         p.mode("core0", heat == 1 ? sin(age * 0.11F) < -0.8F ? 1 : 0 : heat == 0 ? 1 : 3).mode("core1", heat == 2 ? 0 : 3).mode("core2", heat == 3 ? 0 : 3);
      }
   }

   private static void raker(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean hot) {
      float breath = sin(age * 0.09F);
      p.turn("body", 5 + 1.6F * breath + 4 * walk, 4 * walk * sin(step), 1.5F * sin(age * 0.045F));
      p.turn("legL", 25 * walk * sin(step), 0, 0).turn("legR", -25 * walk * sin(step), 0, 0).turn("shinL", 20 * walk * Math.max(0, -sin(step + 0.6F)), 0, 0).turn("shinR", 20 * walk * Math.max(0, sin(step + 0.6F)), 0, 0);
      p.move("body", 0, 0.05F * walk * Math.abs(sin(step)), 0);
      p.turn("apron", -4 * walk + 2 * breath, 0, 1.5F * sin(age * 0.06F)).turn("rake", 2 * breath, 0, 0).turn("armL", 1.5F * breath, 0, 0).turn("armR", 1.5F * breath, 0, 0);
      // the cowl looks for the wind in small jerks
      float seek = age * 0.045F, jerk = (float)Math.floor(seek) + ramp(seek - (float)Math.floor(seek), 0, 0.22F);
      p.turn("cowl", 0, 26 * sin(jerk * 1.9F), 0);
      float lit = 1;
      switch (act) {
         case DeepBoss.SLEEP -> {
            // a burnt post with a cap on
            p.turn("body", 19, 0, 0).turn("neck", 16, 0, 0).turn("cowl", 0, 150 - 26 * sin(jerk * 1.9F), 0).turn("armL", 12, 0, 4).turn("armR", 8, 0, -4).turn("rake", 16, 0, 0);
            lit = 0;
         }
         case DeepBoss.WAKE -> {
            float d = 1 - ramp(t, 6, 22);
            p.turn("body", 19 * d - 9 * hold(t, 10, 16, 17, 24), 0, 0).turn("neck", 16 * d, 0, 0).turn("cowl", 0, 150 * (1 - ramp(t, 9, 15)), 0).turn("rake", 16 * d, 0, 0).turn("armL", 12 * d, 0, 0);
            lit = ramp(t, 0, 14);
         }
         case Raker.HAUL -> {
            float back = hold(t, 0, 5, 5, 9), out = hold(t, 5, 9, 19, 29), tug = hold(t, 18, 21, 24, 31);
            p.turn("body", -9 * back + 25 * out - 28 * tug, -26 * back + 6 * out, 0).turn("cowl", 0, 26 * back - 26 * sin(jerk * 1.9F), 0).turn("neck", -16 * out + 14 * tug, 0, 0);
            p.move("root", 0, 0, 0.95F * out - 0.75F * tug).turn("legL", -34 * out + 20 * tug, 0, 0).turn("legR", 30 * out - 12 * tug, 0, 0).turn("shinR", 14 * out, 0, 0);
            p.move("rake", -0.48F * out + 0.3F * tug, 0.12F * out, 1.75F * out - 1.5F * tug).turn("rake", -31 * out - 10 * back + 16 * tug, 17 * out, 0);
            p.turn("armL", -34 * out + 24 * tug, 10 * out, 0).turn("foreL", -18 * out + 10 * tug, 0, 0).turn("armR", -46 * out + 40 * tug, 0, 0).turn("foreR", -10 * out, 0, 0);
         }
         case Raker.OPEN -> {
            float pull = sin(t * 0.55F), d = 1 - ramp(t, 32, 40);
            p.turn("body", (18 + 11 * pull) * d, 0, 4 * pull * d).move("root", 0, 0, 0.5F * d).move("rake", -0.4F * d, 0, 1.5F * d).turn("rake", (-16 - 9 * pull) * d, 17 * d, 0).turn("armL", -26 * d, 0, 0).turn("armR", (-36 - 6 * pull) * d, 0, 0);
            p.turn("legL", -26 * d, 0, 0).turn("legR", 22 * d, 0, 0).turn("cowl", 0, 60 * d * sin(t * 0.9F), 0);
         }
         case Raker.BACKHAND -> {
            float back = hold(t, 3, 12, 13, 15), cut = hold(t, 13, 16, 18, 26);
            p.turn("cowl", 0, -26 * sin(jerk * 1.9F) + 34 * hold(t, 0, 3, 12, 16), 0);
            p.turn("body", -4 * back + 12 * cut, 74 * back - 62 * cut, 0).turn("rake", -30 * back - 22 * cut, 6 * back - 34 * cut, 0).move("rake", 0, 0.2F * back + 0.12F * cut, 0.25F * cut);
            p.turn("armL", -16 * back - 26 * cut, 0, 0).turn("armR", -20 * back - 30 * cut, 0, 10 * back).turn("legL", -14 * back + 16 * cut, 0, 0).turn("legR", 16 * back - 18 * cut, 0, 0).turn("apron", 0, 0, -10 * back + 14 * cut);
         }
         case Raker.EMBERS -> {
            // three short pulls draw them together at its side; then the long rake goes round, low to high
            float reach = hold(t, 0, 4, 18, 22), pull = reach * (0.5F + 0.5F * sin(t * 1.05F - 1.6F)), wind = hold(t, 14, 20, 21, 23), fling = hold(t, 21, 25, 29, 45);
            p.turn("body", 17 * reach + 7 * pull - 6 * fling, -20 * reach - 44 * wind + 58 * fling, 4 * reach - 9 * fling);
            p.turn("rake", 6 * reach + 7 * pull - 50 * fling, 24 * reach + 10 * wind - 38 * fling, 0).move("rake", 0, -0.12F * reach + 0.35F * fling, 0.55F * reach - 0.5F * pull + 0.35F * fling);
            p.turn("armL", -16 * reach + 14 * pull - 40 * fling, 0, 0).turn("armR", -26 * reach + 22 * pull - 46 * fling, 0, 14 * fling).turn("foreL", -10 * reach + 8 * pull, 0, 0).turn("foreR", -12 * reach + 10 * pull - 8 * fling, 0, 0);
            p.turn("legL", -20 * reach + 6 * fling, 0, 0).turn("legR", 18 * reach - 20 * fling, 0, 0).turn("shinR", 12 * reach, 0, 0).turn("apron", 6 * pull, 0, -12 * wind + 18 * fling);
            p.turn("neck", 12 * reach - 10 * fling, 0, 0).turn("cowl", 0, -26 * sin(jerk * 1.9F) + 40 * wind - 34 * fling, 0).move("root", 0, -0.08F * reach, 0.25F * fling);
         }
         case Raker.VAULT -> {
            // the rake is set down ahead; over it goes on the pole, legs to the side, and comes down on both feet
            float crouch = hold(t, 0, 7, 8, 11), air = hold(t, 9, 14, 20, 25), land = hold(t, 24, 26, 28, 38);
            p.turn("body", 26 * crouch - 12 * air + 30 * land, 14 * air, -48 * air).move("root", 0, -0.34F * crouch + 0.2F * air - 0.3F * land, 0);
            p.turn("rake", 34 * crouch + 46 * air - 14 * land, 0, 34 * air).move("rake", 0, -0.1F * crouch - 0.5F * air, 0.4F * crouch + 0.1F * air);
            p.turn("armL", -26 * crouch - 34 * air - 18 * land, 0, -14 * air).turn("armR", -32 * crouch - 44 * air - 14 * land, 0, 10 * air).turn("foreL", -14 * crouch, 0, 0).turn("foreR", -14 * crouch, 0, 0);
            p.turn("legL", -52 * crouch - 34 * air - 46 * land, 0, 26 * air).turn("legR", -40 * crouch - 58 * air - 24 * land, 0, 34 * air).turn("shinL", 74 * crouch + 40 * air + 66 * land, 0, 0).turn("shinR", 66 * crouch + 24 * air + 58 * land, 0, 0);
            p.turn("apron", -30 * air + 10 * land, 0, 16 * air).turn("cowl", 0, 200 * ramp(t, 11, 26) - 200 * ramp(t, 28, 38), 0).turn("neck", -14 * crouch + 10 * land, 0, 0);
         }
         case Raker.STOKE -> {
            float dig = hold(t, 0, 5, 20, 24), lean = hold(t, 4, 20, 22, 24), fling = hold(t, 22, 26, 29, 41);
            p.turn("body", 14 * dig - 34 * lean - 16 * fling, 0, 1.4F * sin(t * 2.4F) * lean).turn("rake", 14 * dig - 4 * lean - 66 * fling, 17 * dig, 0).move("rake", 0, -0.1F * dig + 0.4F * fling, 0.3F * dig + 0.2F * fling);
            p.turn("neck", 18 * lean + 14 * fling, 0, 0).turn("armL", 8 * lean - 58 * fling, 0, 0).turn("armR", 10 * lean - 50 * fling, 0, 0).turn("legL", -22 * dig, 0, 0).turn("legR", 18 * dig, 0, 0).turn("apron", 12 * lean - 20 * fling, 0, 0);
         }
         case DeepBoss.REEL -> {
            float d = hold(t, 0, 5, 26, 38);
            p.turn("body", -24 * d, 10 * d, 9 * sin(t * 0.3F) * d).turn("cowl", 0, t * 38 * (1 - ramp(t, 18, 34)), 0).turn("neck", -12 * d, 0, 8 * d).turn("armL", 20 * d, 0, -16 * d).turn("armR", 24 * d, 0, 26 * d).turn("rake", -20 * d, 0, 24 * d);
         }
         default -> {
         }
      }
      float swell = 0.94F + 0.09F * breath;
      for (int i = 0; i < LIMBS.length; i++) {
         // dying, the light goes out from the feet up
         float gone = 0.02F + 0.035F * i;
         boolean dark = lit < 0.5F || dying > gone;
         p.mode(LIMBS[i] + "e", hot && dying == 0 ? 3 : dark ? 1 : 0).mode(LIMBS[i] + "h", hot && dying == 0 ? 0 : 3);
         p.size(LIMBS[i] + "e", swell, 1, swell);
      }
      boolean blind = lit < 0.4F || dying > 0.42F;
      p.mode("eye", hot || blind ? blind ? 1 : 3 : 0).mode("eyeh", hot && !blind ? 0 : 3);
      if (dying > 0) {
         // one last turn of the cowl; it stands, a burnt post; then it falls to charcoal
         float stand = ramp(dying, 0, 0.2F), fall = ramp(dying, 0.55F, 0.84F), bits = ramp(dying, 0.74F, 1);
         p.turn("cowl", 0, 360 * ramp(dying, 0.12F, 0.5F), 0).turn("body", 12 * stand + 66 * fall, 0, 14 * fall).turn("neck", 10 * stand + 34 * bits, 0, 0).move("neck", 0, 0, 0.3F * bits);
         p.move("root", 0, -0.42F * fall - 0.3F * bits, 0.2F * fall).turn("legL", -58 * fall, 0, -12 * fall).turn("legR", -40 * fall, 0, 14 * fall).turn("shinL", 80 * fall, 0, 0).turn("shinR", 76 * fall, 0, 0);
         p.turn("armL", 30 * bits, 0, -50 * bits).turn("armR", 30 * bits, 0, 54 * bits).turn("rake", 30 * bits, 40 * bits, 0).move("rake", 0, -0.4F * bits, 0.4F * bits).turn("foreL", 0, 0, -30 * bits).turn("foreR", 0, 0, 30 * bits);
      }
   }

   /** Swings what hangs outward from the middle, on the side that looks this way (degrees from the front). */
   private static void flare(DeepArt.Pose p, String bone, float way, float much) {
      float a = (float)Math.toRadians(way);
      p.turn(bone, -much * net.minecraft.util.Mth.cos(a), 0, much * net.minecraft.util.Mth.sin(a));
   }

   private static void pall(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean hot) {
      float loose = hot ? 0.25F : 1, bob = 0.07F * sin(age * 0.07F) * loose;
      p.move("root", 0, 0.1F + bob, 0).turn("sheet", 6 * walk + 1.5F * sin(age * 0.05F) * loose, 0, 2 * sin(age * 0.041F) * loose);
      float yaw = 0, open = 0, front = 0, swell = 1, tilt = 0, high = 1, wide = 1;
      switch (act) {
         case DeepBoss.SLEEP -> {
            high = 0.13F;
            wide = 1.6F;
         }
         case DeepBoss.WAKE -> {
            float d = ramp(t, 3, 30);
            high = 0.13F + 0.87F * d + 0.08F * hold(t, 22, 28, 28, 34);
            wide = 1.6F - 0.6F * ramp(t, 0, 22);
         }
         case Pall.HEM -> {
            float back = hold(t, 0, 10, 11, 14), cut = hold(t, 11, 15, 17, 26);
            yaw = -58 * back + 66 * cut;
            tilt = 9 * back - 12 * cut;
            open = 6 * back + 34 * cut;
            p.turn("sheet", 10 * cut, 0, 13 * back - 16 * cut);
         }
         case Pall.SIFT -> {
            float in = hold(t, 0, 18, 19, 22), out = hold(t, 19, 22, 26, 36);
            swell = 1 + 0.3F * in - 0.14F * out;
            open = 18 * in - 6 * out;
            front = 26 * out;
            tilt = -14 * in + 20 * out;
         }
         case Pall.FOLD -> {
            float up = ramp(t, 0, 20), shut = ramp(t, 24, 28), d = up * (1 - shut);
            front = 46 * d;
            open = 20 * d - 9 * hold(t, 24, 28, 34, 44);
            tilt = -16 * d + 14 * hold(t, 24, 28, 32, 44);
            high = 1 + 0.12F * d - 0.12F * hold(t, 24, 28, 32, 42);
         }
         case Pall.WRAP -> {
            // it rises and opens like a cloak held out for somebody, leans over them, and closes
            float up = ramp(t, 0, 13), over = hold(t, 13, 18, 22, 35), d = up * (1 - ramp(t, 17, 20));
            front = 54 * d;
            open = 12 * d - 10 * over;
            tilt = -20 * d + 26 * over;
            high = 1 + 0.2F * d - 0.08F * over;
            wide = 1 + 0.12F * d - 0.08F * over;
            p.turn("sheet", -9 * d + 20 * over, 0, 3 * sin(t * 0.9F) * d).move("root", 0, 0.16F * d, 0.25F * over);
         }
         case Pall.HELD -> {
            // drawn tight round somebody, who struggles
            float shut = ramp(t, 0, 5), fight = shut * (0.6F + 0.4F * sin(t * 0.23F));
            open = -9 * shut + 4 * Math.max(0, sin(t * 0.8F)) * fight;
            front = -12 * shut;
            tilt = 16 * shut + 5 * sin(t * 0.55F) * fight;
            wide = 1 - 0.1F * shut + 0.07F * sin(t * 1.1F) * fight;
            high = 1 - 0.04F * shut + 0.03F * sin(t * 0.7F) * fight;
            p.turn("sheet", 5 * sin(t * 0.62F) * fight, 0, 7 * sin(t * 0.83F) * fight);
         }
         case Pall.LOOSE, DeepBoss.REEL -> {
            float d = hold(t, 0, 4, 22, 34);
            open = (30 + 7 * sin(t * 0.7F)) * d;
            front = 22 * d;
            tilt = -26 * d;
            yaw = 14 * sin(t * 0.4F) * d;
         }
         default -> {
         }
      }
      p.move("sheet", 0, (high - 1) * 27 / 16.0F, 0).size("sheet", swell * wide, high, swell * wide).turn("sheet", 0, yaw, 0).turn("hood", tilt, 0, 0);
      // the face goes with the hood it is pressed into
      p.move("face", 0, (high - 1) * 27 / 16.0F * 1.3F + (high < 0.9F ? -0.1F : 0), 0).turn("face", tilt + 6 * walk, yaw, 0).size("face", swell, Math.min(1, high), swell);
      if (Math.abs(yaw) > 1) {
         float a = (float)Math.toRadians(yaw);
         p.move("face", -0.19F * sin(a), 0, 0.19F * (1 - net.minecraft.util.Mth.cos(a)));
      }
      for (int i = 0; i < 8; i++) {
         float way = 52 + i * 36.5F, wave = sin(age * 0.08F + i * 1.7F), edge = i == 0 || i == 7 ? 1 : i == 1 || i == 6 ? 0.45F : 0;
         flare(p, "f" + i, way, 2.2F * wave * loose + open + front * edge);
         flare(p, "g" + i, way, 5 * sin(age * 0.08F + i * 1.7F - 0.9F) * loose + 0.5F * open + front * 0.4F * edge);
         p.turn("g" + i, 9 * walk, 0, 0);
         if ((act == Pall.FOLD || act == Pall.WRAP) && edge > 0) {
            // like a coat held out: the two edges also go to the sides
            p.turn("f" + i, 0, 0, (i < 4 ? 1 : -1) * front * 0.55F * edge);
         }
      }
      flare(p, "back", 180, 1.5F * sin(age * 0.06F) + 0.5F * open);
      for (int k = 0; k < 3; k++) {
         // ash falls from the hem, and is drawn up again
         float f = (age * 0.021F + k / 3.0F) % 1, y = f < 0.5F ? -0.3F * f * 2 : -0.3F + 0.5F * (f - 0.5F) * 2;
         p.move("dust" + k, 0, y + 0.1F, 0).turn("dust" + k, 0, age * 0.7F + k * 40, 0);
         if (high < 0.5F || dying > 0) {
            p.hide("dust" + k);
         }
      }
      if (dying > 0) {
         // it runs straight down, like sand in a glass; for a moment the face is left hanging by itself
         float run = ramp(dying, 0, 0.44F), gone = ramp(dying, 0.7F, 0.95F), flat = ramp(dying, 0.86F, 1);
         p.size("sheet", 1 + 0.35F * run, (1 - 0.95F * run) * (1 - 0.6F * flat), 1 + 0.35F * run).move("sheet", 0, -1.58F * run, 0);
         p.move("face", 0, 0.05F * sin(age * 0.2F) - 1.9F * gone, 0).size("face", 1 - 0.4F * gone, 1 - 0.95F * gone, 1);
      }
   }

   private static void tally(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean hot, boolean half) {
      int heat = hot ? 2 : half && sin(age * 0.21F) > 0.35F ? 2 : 1;
      float lift = 4 + 2 * walk, stir = 1, back = 0, body = 0, yaw = 0, hood = 0, ring = 0;
      float al = 0, ar = 0, ol = 0, or = 0, fl = 0, fr = 0;
      switch (act) {
         case DeepBoss.SLEEP -> stir = 0;
         case DeepBoss.WAKE -> {
            // a light that has stayed behind stands up, and is taller than the hearth
            float d = ramp(t, 0, 40);
            p.move("root", 0, -0.35F * (1 - d), 0).size("root", 0.5F + 0.5F * ramp(t, 0, 26), 0.16F + 0.84F * d, 0.5F + 0.5F * ramp(t, 0, 26));
            body = 34 * (1 - ramp(t, 14, 44));
            hood = 30 * (1 - ramp(t, 24, 48));
            lift = 4 + 26 * (1 - d);
            heat = t < 44 ? 2 : heat;
         }
         case Tally.SLEEVE -> {
            float draw = hold(t, 0, 15, 16, 18), cut = hold(t, 16, 20, 23, 34);
            yaw = 46 * draw - 64 * cut;
            body = -6 * draw + 14 * cut;
            ar = 34 * draw - 84 * cut;
            or = 46 * draw + 22 * cut;
            fr = -20 * draw + 6 * cut;
            al = -16 * draw + 20 * cut;
            ring = 24 * draw + 30 * cut;
         }
         case Tally.SCATTER -> {
            float d = hold(t, 0, 5, 26, 40);
            ar = -60 * d;
            or = 96 * d;
            body = -18 * d;
            yaw = 26 * d;
            ring = 46 * d;
            p.size("foreR", 1 + 0.7F * d, 1 + 0.2F * d, 1 + 0.7F * d).size("armR", 1 + 0.25F * d, 1, 1 + 0.25F * d);
         }
         case Tally.COUNT -> {
            float shake = hold(t, 0, 4, 12, 17), up = hold(t, 6, 14, 60, 72);
            yaw = 9 * sin(t * 1.9F) * shake;
            lift += 20 * shake;
            al = -118 * up + 6 * sin(t * 0.35F) * up;
            ol = -14 * up;
            ar = -26 * up;
            fr = -30 * up;
            hood = -10 * up;
         }
         case Tally.BREATH -> {
            // every tag still, pressed in; then out, bent double, and hollow behind
            float in = hold(t, 0, 24, 26, 29), out = hold(t, 26, 30, 38, 58), spent = hold(t, 34, 42, 58, 72);
            stir = 1 - ramp(t, 0, 4) * (1 - ramp(t, 27, 29));
            lift = 4 * stir + 34 * out;
            body = -15 * in + 27 * out + 10 * spent;
            hood = -20 * in + 12 * out;
            al = 24 * in - 34 * out;
            ar = 24 * in - 34 * out;
            ol = -14 * in - 22 * out;
            or = 14 * in + 22 * out;
            back = 36 * out + 40 * spent;
            heat = t > 6 ? 2 : heat;
         }
         case Tally.NAME -> {
            // it plucks one tag from its breast, holds it up to its own light to read, and throws it
            float pluck = hold(t, 0, 7, 9, 13), read = hold(t, 9, 15, 24, 28), cast = hold(t, 27, 30, 34, 47);
            ar = -58 * pluck - 118 * read - 84 * cast;
            fr = -70 * pluck - 44 * read + 4 * cast;
            or = -22 * pluck - 8 * read + 6 * cast;
            al = 14 * read - 22 * cast;
            yaw = -8 * pluck + 30 * read - 34 * cast;
            body = 4 * pluck - 10 * read + 18 * cast;
            hood = 14 * pluck - 20 * read + 8 * cast;
            stir = 1 - 0.8F * read;
            ring = 14 * cast;
            lift += 10 * cast;
            heat = read > 0.4F ? 2 : heat;
         }
         case Tally.SMOKE -> {
            // the coat folds in upon itself and is gone in the smoke; there it fills again from below
            float gone = t < 24 ? ramp(t, 5, 22) : 1 - ramp(t, 24, 37), whirl = t < 24 ? ramp(t, 2, 24) : ramp(t, 24, 38) - 1;
            p.size("root", 1 - 0.72F * gone, 1 - 0.93F * gone, 1 - 0.72F * gone);
            yaw = 170 * whirl;
            body = 26 * gone;
            hood = 26 * gone;
            al = -30 * gone;
            ar = -30 * gone;
            ol = 16 * gone;
            or = -16 * gone;
            lift += 34 * hold(t, 2, 14, 30, 42);
            heat = t > 3 && t < 34 ? 2 : heat;
         }
         case Tally.TOTAL -> {
            float up = ramp(t, 0, 24) * (1 - ramp(t, 33, 40)), burst = hold(t, 31, 34, 37, 52);
            stir = 0;
            lift = 4 + 52 * up + 30 * burst;
            al = -8 * up;
            ar = -8 * up;
            ol = -88 * up - 20 * burst;
            or = 88 * up + 20 * burst;
            hood = -24 * up + 20 * burst;
            body = -9 * up + 16 * burst;
            heat = t > 10 && t < 40 ? 2 : heat;
            p.move("root", 0, 0.22F * up - 0.1F * burst, 0);
         }
         case Tally.READ -> {
            // it stops to read
            float d = hold(t, 0, 10, 52, 60);
            stir = 1 - d;
            lift = 4 - 3 * d;
            hood = -24 * d + 7 * d * sin(t * 0.09F);
            body = -8 * d;
            back = 34 * d;
            ar = -22 * d;
            fr = -34 * d;
         }
         case DeepBoss.REEL -> {
            float d = hold(t, 0, 6, 26, 40);
            body = -18 * d;
            yaw = 12 * sin(t * 0.3F) * d;
            ol = -40 * d;
            or = 44 * d;
            lift += 22 * d;
            hood = -14 * d;
         }
         default -> {
         }
      }
      float sway = sin(age * 0.045F) * stir;
      p.turn("body", 4 + body + 3 * walk + 1.2F * sway, yaw + 5 * walk * sin(step * 0.7F), 2.4F * walk * sin(step * 0.7F) + 1.2F * sin(age * 0.031F) * stir);
      p.move("body", 0, 0.07F * walk * Math.abs(sin(step * 0.7F)), 0);
      p.turn("hood", hood + 3 * sin(age * 0.05F) * stir, 8 * sin(age * 0.021F) * stir, 0);
      p.turn("armL", al - 6 - 12 * walk * sin(step * 0.7F) + 2 * sway, 0, ol - 4).turn("armR", ar - 6 + 12 * walk * sin(step * 0.7F) - 2 * sway, 0, or + 4).turn("foreL", fl - 5 + 3 * sway, 0, 0).turn("foreR", fr - 5 - 3 * sway, 0, 0);
      for (int k = 0; k < 8; k++) {
         // the hot air lifts them like the feathers of a bird
         float way = (k + 0.5F) * 45, behind = k == 3 || k == 4 ? 1 : k == 2 || k == 5 ? 0.35F : 0, wave = (2.4F * sin(age * 0.13F + k * 1.4F) + 1.2F * sin(age * 0.31F + k)) * stir;
         flare(p, "u" + k, way, 0.35F * lift + 0.6F * wave + back * 0.45F * behind);
         flare(p, "l" + k, way, 0.7F * lift + wave + ring * 0.2F + back * behind);
      }
      if (ring > 0 && act == Tally.SLEEVE) {
         p.size("foreR", 1 + ring * 0.008F, 1, 1 + ring * 0.008F);
      }
      p.size("lick", 1, 0.8F + 0.3F * sin(age * 0.6F), 1).size("plume", 1, (act == Tally.READ || act == Tally.BREATH && t < 27 ? 0.5F : 0.85F) + 0.25F * sin(age * 0.5F), 1).turn("plume", 10 * walk, 0, 5 * sin(age * 0.27F));
      int mode = 0;
      if (dying > 0) {
         // the fire goes out in it; the coat stands a moment, dark, still the shape of someone; then it comes down, ringing
         heat = dying < 0.08F ? 1 : 0;
         mode = dying > 0.2F ? 2 : dying > 0.15F ? 1 : 0;
         p.hide("lick").hide("plume");
         float low = ramp(dying, 0.3F, 0.72F), high = ramp(dying, 0.4F, 0.86F), arms = ramp(dying, 0.32F, 0.62F), spread = ramp(dying, 0.45F, 0.95F);
         for (int k = 0; k < 8; k++) {
            float way = (k + 0.5F) * 45, late = 0.05F * (k * 3 % 8) / 8, r = (float)Math.toRadians(way);
            float dl = ramp(dying, 0.3F + late, 0.66F + late), du = ramp(dying, 0.4F + late, 0.82F + late);
            flare(p, "l" + k, way, 70 * dl);
            flare(p, "u" + k, way, 74 * du);
            p.move("l" + k, 0.5F * dl * sin(r), -2.2F * dl, 0.5F * dl * net.minecraft.util.Mth.cos(r)).move("u" + k, 0.9F * du * sin(r), -3.78F * du, 0.9F * du * net.minecraft.util.Mth.cos(r));
            p.size("u" + k, 1, 1 - 0.25F * du, 1 - 0.55F * du * Math.abs(net.minecraft.util.Mth.cos(r)));
         }
         p.turn("armL", 0, 0, -34 * arms).turn("armR", 0, 0, 34 * arms).move("armL", -0.5F * arms, -3.4F * ramp(dying, 0.36F, 0.68F), 0.2F * arms).move("armR", 0.5F * arms, -3.4F * ramp(dying, 0.4F, 0.72F), 0.4F * arms);
         p.turn("foreL", -52 * high, 0, 0).turn("foreR", -56 * high, 0, 0).turn("armL", -34 * high, 0, 0).turn("armR", -30 * high, 0, 0);
         p.move("hood", 0, -3.62F * high, 0.5F * spread).turn("hood", 24 * high, 0, 12 * spread).size("hood", 1 + 0.35F * spread, 1 - 0.72F * spread, 1 + 0.35F * spread);
         p.turn("body", -4 * low, 0, 0);
      }
      for (int i = 0; i < 3; i++) {
         int m = i == heat ? mode : 3;
         p.mode("c" + i, m).mode("hc" + i, m);
         for (String arm : new String[] {"armL", "armR", "foreL", "foreR"}) {
            p.mode(arm + "c" + i, m);
         }
      }
   }
}
