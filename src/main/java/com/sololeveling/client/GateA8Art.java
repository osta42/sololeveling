package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA8;
import com.sololeveling.GateA8Ground;
import com.sololeveling.GateA8Mobs;
import com.sololeveling.GateA8Undertaker;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Sun's Tomb moves: hands that pass a sun round, under a sky that has gone dark for want of it. */
final class GateA8Art extends FloorArt {
   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "undertaker" -> undertaker(mob, p, stack, age, act, t, walk, step, dying);
         case "scarab" -> scarab(mob, p, stack, age, act, t, walk, step, dying);
         default -> person(mob, shape, p, stack, age, act, t, walk, step, dying);
      }
   }

   private static void person(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      boolean mourner = shape.equals("mourner"), mirror = shape.equals("mirrorman"), canopy = shape.equals("canopist");
      float swing = sin(step * 6.2832F) * 28 * walk, bow = 2 * sin(age * 0.06F), head = 0, turn = 0, crouch = 0, armL = 0, armR = 0, outL = 0, outR = 0, foreL = 0, foreR = 0;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         // on their knees before it
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, canopy ? 30 : 18);
         crouch = 0.42F * k * (canopy ? 1.4F : 1);
         bow = (mourner ? 34 : 14) * k + 1.5F * sin(age * 0.05F);
         head = 20 * k;
         armL = armR = mourner ? -30 * k : 0;
      } else if (act == FloorMob.REEL || act == GateA8Mobs.Kin.OPEN) {
         bow = -18 + 4 * sin(age * 0.5F);
         head = -16;
         armL = -30;
         armR = -24;
         outL = -30;
         outR = 30;
      }
      if (mourner) {
         float blades = 0;
         if (act == GateA8Mobs.Mourner.REAP) {
            float back = hold(t, 0, 9, 12, 14), on = hold(t, 12, 15, 21, 34);
            armR = -150 * back - 40 * on;
            outR = 20 * back - 40 * on;
            turn = -40 * back + 46 * on;
            bow = -6 * back + 22 * on;
            armL = 30 * back - 10 * on;
            blades = 20 * on;
         } else if (act == GateA8Mobs.Mourner.CROSS) {
            float a = hold(t, 0, 7, 10, 12), b = hold(t, 10, 13, 17, 22), c = hold(t, 17, 22, 25, 27), d = hold(t, 25, 28, 34, 46);
            turn = 34 * a - 36 * b - 30 * c + 38 * d;
            armL = -90 * a - 60 * b;
            outL = -50 * a + 40 * b;
            armR = -90 * c - 60 * d;
            outR = 50 * c - 40 * d;
            bow = 10 * b + 18 * d;
         } else if (act == FloorMob.REST) {
            armL = -14 + 3 * sin(age * 0.07F);
            armR = -14 - 3 * sin(age * 0.07F);
            outL = -10;
            outR = 10;
         }
         p.turn("bladeL", -20 + blades, 0, 0).turn("bladeR", -20 + blades, 0, 0);
         for (int i = 0; i < 5; i++) {
            p.turn("veil" + i, 6 + 20 * walk + 3 * sin(age * 0.08F + i * 0.9F) - bow * 0.5F, 0, 2 * sin(age * 0.06F + i));
         }
         p.size("tears", 1, 0.8F + 0.2F * sin(age * 0.1F), 1);
      } else if (mirror) {
         float up = 0, out = 0, tilt = 0;
         if (act == GateA8Mobs.Mirrorman.GLEAM) {
            float k = hold(t, 0, 14, 34, 48), kick = hold(t, 29, 31, 33, 40);
            up = 0.22F * k;
            tilt = -14 * k - 10 * kick;
            bow = -6 * k - 8 * kick;
            armL = armR = -16 * k;
         } else if (act == GateA8Mobs.Mirrorman.BASH) {
            float back = hold(t, 0, 9, 12, 14), on = hold(t, 12, 15, 20, 34);
            out = -0.12F * back + 0.4F * on;
            bow = -10 * back + 22 * on;
            armL = armR = 12 * back - 34 * on;
         } else if (act == FloorMob.REEL || act == GateA8Mobs.Kin.OPEN) {
            tilt = 60;
            up = -0.3F;
         }
         if (dying > 0) {
            tilt = 80 * ramp(dying, 0.1F, 0.6F);
            up = -0.6F * ramp(dying, 0.1F, 0.7F);
            out = 0.3F * ramp(dying, 0.1F, 0.7F);
         }
         p.turn("mirror", tilt, 0, 1.5F * sin(age * 0.08F)).move("mirror", 0, up + 0.03F * walk * sin(step * 12.566F), out);
         // it shines when there is something to shine with
         if (mob.flag(GateA8Mobs.Kin.GILT)) {
            p.hide("dull");
         } else {
            p.hide("face");
         }
      } else {
         float shut = 0, pole = 3 * sin(age * 0.04F), poleY = 0;
         if (act == GateA8Mobs.Canopist.SWEEP) {
            float back = hold(t, 0, 13, 17, 20), on = hold(t, 17, 22, 28, 46), level = Math.max(back, on);
            shut = level;
            turn = -70 * back + 74 * on;
            pole = 84 * level;
            bow = 10 * level;
            armR = -20 * level;
         } else if (act == GateA8Mobs.Canopist.DRIVE) {
            float back = hold(t, 0, 14, 19, 22), on = hold(t, 20, 24, 32, 50), level = Math.max(back, on);
            shut = ramp(t, 2, 10) * (1 - ramp(t, 48, 60));
            pole = 92 * level;
            armR = 40 * back - 50 * on;
            pole -= armR;
            turn = -34 * back + 26 * on;
            bow = -6 * back + 20 * on;
         } else if (act == FloorMob.SLEEP) {
            shut = 1;
         } else if (act == FloorMob.WAKE) {
            shut = 1 - ramp(t, 12, 32);
         } else if (act == FloorMob.REEL || act == GateA8Mobs.Kin.OPEN) {
            shut = 0.7F;
            pole = 26;
         }
         if (dying > 0) {
            shut = ramp(dying, 0, 0.35F);
            // laid down before him, however far he bends
            pole = 84 * ramp(dying, 0.25F, 0.8F) - 24 * ramp(dying, 0, 0.45F) - 58 * ramp(dying, 0.35F, 0.95F);
         }
         p.turn("pole", pole - bow, poleY, 0);
         for (int i = 0; i < 12; i++) {
            // each cloth folds down about the line across its middle, and its rib goes with it
            double a = Math.PI * 2 * (i + 0.5) / 12;
            float down = 62 * shut + 2 * sin(age * 0.09F + i * 0.9F);
            fold(p, "c" + i, Math.sin(a), -Math.cos(a), Math.toRadians(down));
         }
         outL = act == FloorMob.REST ? -8 : outL;
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.45F), l = ramp(dying, 0.35F, 0.95F);
         crouch = (canopy ? 0.7F : 0.45F) * k;
         bow = 24 * k + 58 * l;
         head = 26 * k;
         stack.translate(0, -0.12F * l, 0);
      }
      stack.translate(0, 0.04F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float knee = crouch * (canopy ? 68 : 100), arms = mirror ? 0 : 0.6F;
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, -turn * 0.5F, 0);
      p.turn("armL", armL - swing * arms, 0, -outL).turn("armR", armR + (canopy ? 0 : swing * arms), 0, -outR).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("legL", swing - knee, 0, 0).turn("legR", -swing - knee, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.9F, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.9F, 0, 0);
      if (!mob.flag(GateA8Mobs.Kin.GILT)) {
         // cold gold
         p.mode("gilt", 1).mode("giltH", 1);
      }
      if (mourner && (act == FloorMob.SLEEP || dying > 0.5F)) {
         p.mode("tears", 1);
      }
   }

   /** Turns a bone about the level line (x, z), however far: three turns of its own that come to the same. */
   private static void fold(DeepArt.Pose p, String bone, double x, double z, double angle) {
      double c = Math.cos(angle), s = Math.sin(angle), k = 1 - c;
      p.turn(bone, (float)Math.toDegrees(Math.asin(x * s)), (float)Math.toDegrees(Math.atan2(x * z * k, c + z * z * k)), (float)Math.toDegrees(Math.atan2(z * s, c)));
   }

   private static void scarab(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float lift = 0, tilt = 0, over = 0, ball = step * 200 * walk, ballZ = 0, kick = walk, jaw = 8 * sin(age * 0.15F), open = 0;
      boolean has = true;
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 16);
         lift = -0.14F * k;
      } else if (act == GateA8Mobs.Scarab.ROLL) {
         float back = hold(t, 0, 10, 19, 22), on = hold(t, 20, 23, 34, 46);
         tilt = 22 * back + 12 * on;
         ballZ = 0.1F * back;
         ball = t < 22 ? 12 * sin(t * 0.8F) : (t - 22) * 46;
         kick = t > 20 && t < 36 ? 2 : 0.6F;
      } else if (act == GateA8Mobs.Scarab.PINCH) {
         float back = hold(t, 0, 7, 9, 11), on = hold(t, 9, 11, 15, 26);
         jaw = 44 * back - 20 * on;
         tilt = -14 * back + 12 * on;
         has = false;
      } else if (act == GateA8Mobs.Kin.OPEN || act == FloorMob.REEL) {
         over = act == FloorMob.REEL ? 24 * sin(age * 0.6F) : 176;
         kick = 2.4F;
         lift = act == FloorMob.REEL ? 0 : 0.03F;
         has = false;
         open = act == FloorMob.REEL ? 0 : 26;
      }
      if (dying > 0) {
         over = 178 * ramp(dying, 0, 0.5F);
         lift = 0.03F + 0.4F * sin(3.1416F * ramp(dying, 0, 0.5F));
         kick = 2 * (1 - dying);
         open = 40 * dying;
         has = false;
      }
      p.turn("body", tilt, 0, over).move("body", 0, lift - 0.03F + 0.012F * sin(age * 0.2F), 0);
      p.turn("jawL", 0, -jaw, 0).turn("jawR", 0, jaw, 0).turn("shellL", 0, 0, open).turn("shellR", 0, 0, -open);
      float beat = act == GateA8Mobs.Kin.OPEN || act == GateA8Mobs.Scarab.ROLL || dying > 0 ? age * 0.9F : step * 12.566F;
      for (int i = 0; i < 6; i++) {
         p.turn("leg" + i, 0, 20 * kick * sin(beat + i * 2.1F), 9 * kick * sin(beat + i * 2.1F + 1.5F));
      }
      if (has) {
         p.turn("ball", ball, 0, 0).move("ball", 0, 0, ballZ);
      } else {
         p.hide("ball");
      }
      if (!mob.flag(GateA8Mobs.Kin.GILT)) {
         p.mode("gilt", 1);
      }
   }

   private static void undertaker(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 22 * walk, bow = 3 + sin(age * 0.045F), turn = 0, head = 0, armL = 0, outL = 0, armR = 0, outR = 0, spade = -3, crouch = 0, open = 0, glow = 0, wind = 1, foreL = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 16, 44);
            bow = 24 * k;
            head = 30 * k;
            crouch = 0.9F * k;
         }
         case GateA8Undertaker.CHARGE -> {
            float down = hold(t, 0, 20, 62, 82), run = hold(t, 33, 36, 62, 70);
            crouch = 0.45F * down;
            bow = 34 * down + 6 * run;
            head = -34 * down;
            armL = 44 * down;
            armR = 4 * down;
            spade = -3 - 71 * down;
            swing = run > 0.1F ? sin(t * 0.8F) * 46 * run : 4 * sin(t) * down;
            glow = down;
            wind = 1 + 3 * run;
         }
         case GateA8Undertaker.CLEAVE -> {
            float up = hold(t, 0, 16, 21, 24), on = hold(t, 21, 26, 42, 60);
            armR = -165 * up - 62 * on;
            spade = -3 - 205 * up - 47 * on;
            armL = -60 * up - 10 * on;
            turn = -14 * up + 10 * on;
            bow = -16 * up + 34 * on;
            crouch = 0.6F * on;
            head = -8 * up + 10 * on;
         }
         case GateA8Undertaker.SHOVEL -> {
            float back = hold(t, 0, 16, 22, 25), on = hold(t, 22, 28, 36, 56);
            turn = -78 * back + 80 * on;
            armR = -34 * Math.max(back, on);
            outR = 22 * back;
            spade = -3 - 55 * Math.max(back, on);
            bow = 14 * Math.max(back, on);
            crouch = 0.35F * Math.max(back, on);
            armL = 20 * back - 20 * on;
         }
         case GateA8Undertaker.HEAP -> {
            float dig = hold(t, 0, 6, 9, 12), fling = hold(t, 9, 14, 24, 44);
            bow = 34 * dig - 18 * fling;
            crouch = 0.7F * dig;
            armR = -20 * dig - 130 * fling;
            spade = -3 - 25 * dig - 130 * fling;
            armL = -20 * dig - 40 * fling;
            turn = 20 * dig - 24 * fling;
         }
         case FloorMob.REEL, GateA8Undertaker.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 8);
            crouch = 1.05F * k;
            bow = -10 * k + 3 * sin(age * 0.3F);
            head = 26 * k;
            armL = -14 * k;
            outL = -34 * k;
            armR = -14 * k;
            outR = 34 * k;
            open = 112 * k;
            glow = 1;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 10, 16, 22), up = hold(t, 18, 26, 38, 50);
            crouch = 0.8F * down;
            bow = 28 * down - 18 * up;
            head = 16 * down - 22 * up;
            outL = -70 * up;
            outR = 70 * up;
            open = 125 * up;
            glow = up;
            wind = 1 + 5 * up;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it kneels, sets its spade aside, opens its doors: there is nobody to lay in them
         float a = ramp(dying, 0, 0.35F), b = ramp(dying, 0.3F, 0.7F), c = ramp(dying, 0.75F, 1);
         crouch = 0.6F * a + 0.55F * b;
         bow = 14 * a - 6 * b;
         head = 36 * b;
         open = 125 * b;
         armL = -20 * a;
         outL = -20 * b;
         armR = -26 * a;
         swing = 0;
         spade = -3;
         glow = 1 - c;
         if (c > 0) {
            p.mode("inside", 1).mode("halo", 1).mode("eyes", 3);
         }
      }
      stack.translate(0, 0.08F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float knee = crouch * 34;
      p.turn("hips", 0, turn * 0.35F, 0).turn("chest", bow, turn * 0.65F, 0).turn("head", head - bow * 0.5F, -turn * 0.5F, 0);
      float arm = armR + swing * 0.3F, stands = Math.max(0, (float)Math.cos(Math.toRadians(spade)) * 2 - 1);
      p.turn("armL", armL - swing * 0.4F, 0, -outL).turn("foreL", foreL, 0, 0).turn("armR", arm, 0, -outR);
      // the spade keeps its own slant whatever the arm does; upright, the hand slides down it as he sinks
      p.turn("spade", spade - bow - arm, 0, outR).move("spade", 0, (0.35F + crouch + 0.2F * walk) * stands, 0);
      p.turn("legL", swing - knee, 0, 0).turn("legR", -swing - knee, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.95F, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.95F, 0, 0);
      p.turn("doorL", 0, open + 1.5F * glow * sin(age * 1.3F), 0).turn("doorR", 0, -open - 1.5F * glow * sin(age * 1.3F), 0);
      if (open < 2 && glow < 0.05F) {
         p.hide("inside");
      } else {
         float beat = 1 + 0.05F * sin(age * 0.4F);
         p.size("inside", beat, beat, 1);
      }
      p.turn("halo", 0, 0, age * (0.4F + 0.5F * mob.form()));
      for (int i = 0; i < 6; i++) {
         p.turn("sash" + i, -4 * walk + 2 * wind * sin(age * 0.08F + i * 0.8F), 0, 1.5F * sin(age * 0.06F + i));
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "sun" -> {
            double[] at = GateA8Ground.sun(state, since);
            float size = (float)at[3] * (1 + 0.16F * flare()) * (1 + 0.012F * sin(age * 0.21F));
            p.move("sun", (float)at[0], (float)at[1], (float)(at[2] - GateA8Ground.HZ)).size("sun", size, size, size);
            p.turn("skin", 0, age * 0.35F, 0).turn("rays0", 0, age * 0.25F, 0).turn("rays1", 0, -age * 0.4F, 4 * sin(age * 0.02F));
            float r = 0.92F + 0.08F * sin(age * 0.13F) + 0.3F * flare();
            p.size("rays0", r, r, r).size("rays1", r, r, r);
         }
         case "hand" -> hand(p, age, state, since);
         case "fallen" -> {
            for (int i = 0; i < 4; i++) {
               p.turn("f" + i, 20 + 8 * i, 0, 0).turn("g" + i, 26, 0, 0);
            }
            p.turn("thumb", 0, 0, 24);
         }
         case "door" -> {
            // slat after slat into the ground
            for (int i = 0; i < 7; i++) {
               p.move("l" + i, 0, state == 0 ? 0 : -15 * ramp(since, 4 + (6 - i) * 2, 64), 0);
            }
         }
         case "lamp" -> {
            if (state == 0) {
               p.hide("flame");
            } else {
               p.size("flame", 1, 1 + 0.12F * sin(age * 0.5F), 1).turn("flame", 0, 0, 5 * sin(age * 0.17F));
            }
         }
         case "jar" -> {
            float left = Math.clamp(state / 20.0F, 0.04F, 1);
            p.size("night", 1, left, 1).turn("night", 0, age * 0.5F, 0);
         }
         case "ember" -> {
            float k = Math.min(1, since / 34.0F);
            if (k < 1) {
               p.move("drop", 0, 44 * (1 - k), 0).hide("pool");
            } else {
               float left = 1 - ramp(since, 44, 68);
               p.hide("drop").size("pool", left, 1, left);
            }
         }
         default -> {
         }
      }
   }

   /** State 0 waits, open; 1 holds it; 2 has let go for good and sinks a little, like one who may sleep. */
   private static void hand(DeepArt.Pose p, float age, int state, float since) {
      float hold = state == 1 ? ramp(since, 90, 170) : state == 0 ? 1 - ramp(since, 0, 50) : 0, rest = state == 2 ? ramp(since, 0, 60) : 0, sleep = state == 2 ? ramp(since, 170, 270) : 0;
      // seen for the first time it has long been doing what it does
      p.turn("hand", -6 * hold + 14 * rest - 6 * sleep + 0.6F * sin(age * 0.02F), 0, 0);
      for (int i = 0; i < 4; i++) {
         float up = 34 * hold - 24 * rest + 52 * sleep + 1.2F * sin(age * 0.03F + i);
         p.turn("f" + i, up, 0, (i - 1.5F) * -3 * (1 - hold)).turn("g" + i, 24 * hold - 8 * rest + 46 * sleep, 0, 0);
      }
      p.turn("thumb", 0, 0, 22 * hold - 12 * rest + 34 * sleep).turn("thumbg", 0, 0, 16 * hold + 20 * sleep);
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float flare() {
      if (mood() != GateA8.FLARE) {
         return 0;
      }
      float t = Math.min(moodSince(), 90);
      return shown != null ? 1 : 0.5F * ramp(t, 0, 60) + hold(t, 60, 64, 66, 84) * 0.8F;
   }

   /** How far it has gone down, and how far the night has come after it. */
   private static float evening() {
      return mood() == GateA8.SETTING ? ramp(moodSince(), 20, 200) : mood() == GateA8.NIGHT ? 1 : 0;
   }

   private static float night() {
      return mood() == GateA8.NIGHT ? ramp(moodSince(), 0, 90) : 0;
   }

   private static int blend(int a, int b, float k) {
      return GateSky.mix(a, b, k);
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float eve = evening(), dark = night(), flare = Math.min(1, flare());
      int[] day = red ? new int[] {0x5A1E0C, 0xA84420, 0xD8683A, 0x6A2438, 0x240C28} : new int[] {0x7A4A1E, 0xC88A44, 0xE8B070, 0x5C4470, 0x161238};
      int[] dusk = {0x3A1C24, 0xA8442C, 0xFF9A50, 0x8A4A78, 0x1E2050}, last = {0x05070F, 0x0C1226, 0x1C2A4C, 0x0E1734, 0x060A1C};
      int[] now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = blend(blend(blend(day[i], 0xFFF2D0, flare * 0.55F), dusk[i], eve), last[i], dark);
      }
      sky.dome(now);
      // the stars never left: there has been no sun up there to hide them
      sky.stars(700, blend(blend(0x90FFF0D8, 0xB0FFF0E0, eve), 0xFFE8F0FF, dark), 0.3);
      if (eve > 0) {
         sky.disc(90, 2, 9, blend(0x00FF9040, 0x40FF9040, eve * (1 - dark)), 38, blend(0x00FF8038, 0x90FF8038, eve * (1 - dark)));
      }
      // dunes, one behind the other
      sky.bank(-40, 3.6, 3.2, blend(blend(red ? 0xFFB4583A : 0xFFD09A5E, 0xFF7A3C3A, eve), 0xFF141B34, dark), 0, 4);
      sky.bank(-60, 1.0, 2.6, blend(blend(red ? 0xFF8E3E28 : 0xFFB67E48, 0xFF5A2A32, eve), 0xFF0D1328, dark), 0, 11);
   }

   @Override
   int fog() {
      int day = red() ? 0xC06038 : 0xDCA868;
      return blend(blend(day, 0xC87050, evening()), 0x18233F, night()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 110;
   }

   @Override
   float fogFar() {
      return 330;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() < GateA8.SETTING ? 0.7F : 1, eve = evening(), dark = night(), flare = flare() * 0.25F;
      float r = 0.42F + 0.72F * lit, g = 0.36F + 0.64F * lit, b = (red() ? 0.30F : 0.40F) + 0.42F * lit;
      r += (0.34F + 0.62F * lit - r) * eve;
      g += (0.26F + 0.38F * lit - g) * eve;
      b += (0.36F + 0.34F * lit - b) * eve;
      r += (0.20F + 0.30F * lit - r) * dark;
      g += (0.25F + 0.32F * lit - g) * dark;
      b += (0.42F + 0.34F * lit - b) * dark;
      colours.set((r + flare) * dim, (g + flare * 0.9F) * dim, (b + flare * 0.6F) * dim);
   }
}
