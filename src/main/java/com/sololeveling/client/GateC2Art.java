package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC2;
import com.sololeveling.GateC2Carver;
import com.sololeveling.GateC2Creature;
import com.sololeveling.GateC2Folk;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Salt Saints move, and the light in their salt: rose, and at the end only pale. */
final class GateC2Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "baker", "washer", "porter" -> neighbour(mob, p, stack, shape, age, act, t, walk, step, dying);
         case "chipling" -> chipling(p, stack, age, act, t, walk, step, dying);
         case "hand" -> hand(p, stack, age, act, t, walk, step, dying);
         case "likeness" -> likeness(p, stack, age, act, t, walk, step, dying);
         case "carver" -> carver(mob, p, stack, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- neighbours

   /** As each stands at its work: this is how it is carved, how it sleeps, and what it goes back to. {@code k} from 0 to 1. */
   private static float[] work(String trade, float k) {
      // bow, turn, head, armR, foreR, tool wanted, armL, foreL, armRz, armLz
      return switch (trade) {
         case "baker" -> new float[] {10 * k, -14 * k, 6 * k, -34 * k, -22 * k, -10 * k - 66 * (1 - k), -46 * k, -26 * k, 0, -8 * k};
         case "washer" -> new float[] {22 * k, 0, 14 * k, -46 * k, -30 * k, 0, -46 * k, -34 * k, 10 * k, -10 * k};
         default -> new float[] {16 * k, 0, 4 * k, -128 * k, -40 * k, 0, -128 * k, -40 * k, -10 * k, 10 * k};
      };
   }

   private static void stand(DeepArt.Pose p, String trade, float[] w) {
      p.turn("chest", w[0], w[1], 0).turn("head", w[2] - w[0] * 0.3F, -w[1] * 0.6F, 0).turn("armR", w[3], 0, w[8]).turn("foreR", w[4], 0, 0).turn("armL", w[6], 0, w[9]).turn("foreL", w[7], 0, 0);
      if (!trade.equals("porter")) {
         p.turn("tool", w[5] - w[3] - w[4] - w[0], 0, 0);
      }
      if (trade.equals("washer")) {
         p.hide("legR").hide("legL");
      }
   }

   private static void neighbour(FloorMob mob, DeepArt.Pose p, PoseStack stack, String trade, float age, int act, float t, float walk, float step, float dying) {
      float swing = 26 * walk * sin(step * 6.2832F), k = 0;
      float[] w = work(trade, 0);
      boolean face = true;
      w[0] = 3 + 1.5F * sin(age * 0.07F);
      w[3] = -10 - swing * 0.4F;
      w[6] = -6 + swing * 0.7F;
      w[4] = w[7] = -14;
      if (trade.equals("porter")) {
         w[0] = 14;
         w[3] = w[6] = -8;
      }
      if (trade.equals("washer")) {
         w[5] = 6 + 5 * sin(age * 0.09F);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            w = work(trade, 1);
            face = false;
         }
         case FloorMob.WAKE -> {
            k = 1 - ramp(t, 6, 18);
            float[] a = work(trade, 1);
            for (int i = 0; i < w.length; i++) {
               w[i] += (a[i] - w[i]) * k;
            }
            // it comes loose with a jerk
            w[1] += 7 * sin(t * 2.6F) * hold(t, 0, 4, 10, 18);
            face = t > 5 || mob.flag(GateC2Folk.Neighbour.FRESH);
         }
         case GateC2Folk.Neighbour.PEEL -> {
            float back = hold(t, 0, 9, 12, 14), on = hold(t, 12, 14, 18, 30);
            w[0] = -4 * back + 18 * on;
            w[1] = -26 * back + 22 * on;
            w[3] = 24 * back - 52 * on;
            w[4] = -46 * back - 8 * on;
            w[5] = -66 * (1 - Math.max(back, on));
            w[6] = -30 * back - 40 * on;
         }
         case GateC2Folk.Neighbour.FLOUR -> {
            float up = hold(t, 0, 14, 20, 23), on = hold(t, 20, 24, 30, 46);
            w[1] = -36 * up + 42 * on;
            w[3] = -60 * up - 66 * on;
            w[4] = -20;
            w[5] = -40 * up + 8 * on;
            w[6] = -50 * up - 40 * on;
            w[0] = -8 * up + 12 * on;
         }
         case GateC2Folk.Neighbour.SHEET -> {
            float back = hold(t, 0, 10, 14, 16), on = hold(t, 14, 17, 20, 34);
            w[1] = -64 * back + 78 * on;
            w[3] = -56 * Math.max(back, on);
            w[8] = -34 * back;
            w[5] = -74 * Math.max(back, on);
            w[6] = -30 * back;
         }
         case GateC2Folk.Neighbour.WRING -> {
            float a = hold(t, 0, 8, 22, 36);
            w[3] = w[6] = -72 * a;
            w[4] = w[7] = -24 * a;
            w[8] = 18 * a;
            w[9] = -18 * a;
            w[5] = -84 * a + 16 * a * sin(t * 1.3F);
            w[2] = 12 * a;
         }
         case GateC2Folk.Neighbour.SACK -> {
            float up = hold(t, 0, 14, 23, 26), on = hold(t, 23, 26, 50, 64);
            w[0] = -14 * up + 56 * on;
            w[3] = w[6] = -160 * up - 74 * on;
            w[4] = w[7] = -20 * Math.max(up, on);
            // out of the harness, over the head, and down before him
            p.move("tool", 0, 0.75F * up - 0.62F * on, 0.42F * up + 1.35F * on).turn("tool", -20 * up + 60 * on, 0, 0);
         }
         case GateC2Folk.Neighbour.SHOULDER -> {
            float low = hold(t, 0, 12, 27, 42);
            w[0] = 38 * low;
            w[1] = -44 * low;
            w[2] = -26 * low;
            w[3] = 20 * low;
            w[6] = -30 * low;
            swing *= 1 + low;
         }
         case FloorMob.REEL, GateC2Creature.OPEN -> {
            w[0] = -14 + 4 * sin(age * 0.5F);
            w[2] = -12;
            w[3] = w[6] = -26;
            w[8] = -30;
            w[9] = 30;
         }
         default -> {
         }
      }
      stand(p, trade, w);
      p.turn("legR", swing, 0, 0).turn("legL", -swing, 0, 0);
      if (trade.equals("washer")) {
         p.turn("skirt", 2 * walk, 0, 3 * walk * sin(step * 6.2832F));
      }
      stack.translate(0, 0.04F * walk * Math.abs(sin(step * 6.2832F)), 0);
      if (!face) {
         p.hide("face").mode("glow", 1);
      } else {
         float g = 1 + 0.2F * sin(age * 0.2F);
         p.size("glow", g, g, 1);
      }
      if (dying > 0) {
         // it goes to pieces from the feet up
         float d = ramp(dying, 0.05F, 0.9F);
         p.hide("face").mode("glow", 1);
         p.move("hips", 0, -0.82F * d, 0).turn("hips", 14 * d, 0, 10 * d).size("legR", 1 + 0.4F * d, 1 - 0.8F * d, 1 + 0.4F * d).size("legL", 1 + 0.4F * d, 1 - 0.8F * d, 1 + 0.4F * d).size("skirt", 1 + 0.4F * d, 1 - 0.85F * d, 1 + 0.4F * d);
         p.turn("chest", 40 * d, 20 * d, 0).move("head", 0, -0.3F * d, 0.25F * d).turn("head", 50 * d, 0, 30 * d);
      }
   }

   // ---------------------------------------------------------------- small ones, and hands

   private static void chipling(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float low = 0, nose = 0, jaw = 8 + 6 * sin(age * 0.3F), run = 34 * walk;
      switch (act) {
         case FloorMob.SLEEP -> low = 0.30F;
         case FloorMob.WAKE -> low = 0.30F * (1 - ramp(t, 4, 16));
         case GateC2Folk.Chipling.LEAP -> {
            low = 0.16F * hold(t, 0, 8, 12, 14);
            nose = -18 * hold(t, 0, 8, 12, 14) + 16 * hold(t, 13, 15, 20, 26);
            jaw = 34 * hold(t, 6, 12, 18, 24);
         }
         case FloorMob.REEL, GateC2Creature.OPEN -> nose = 20 * sin(age * 0.8F);
         default -> {
         }
      }
      p.move("body", 0, -low, 0).turn("body", nose, 0, 0).turn("jaw", jaw, 0, 0).turn("head", 0, 12 * sin(age * 0.11F), 0);
      for (int i = 0; i < 4; i++) {
         float d = i % 2 == 0 ? -1 : 1, ph = step * 9 + (i == 0 || i == 3 ? 0 : 3.14F);
         p.turn("leg" + i, run * sin(ph), 0, d * (low * 120 + 14 * walk * Math.max(0, sin(ph + 1.57F))));
      }
      if (dying > 0) {
         float d = ramp(dying, 0, 0.7F);
         p.size("body", 1 + 0.5F * d, 1 - 0.85F * d, 1 + 0.5F * d).move("body", 0, -0.36F * d, 0);
      }
   }

   private static void hand(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float low = 0.03F * sin(age * 0.08F), nose = 0, yaw = 0, on = 0, curl = 0, tap = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            low = -0.42F;
            curl = 1;
         }
         case FloorMob.WAKE -> {
            curl = 1 - ramp(t, 4, 18);
            low = -0.42F * curl;
         }
         case GateC2Folk.Hand.WORK -> {
            float b = t % 10;
            nose = -14 + 5 * sin(t * 0.13F);
            tap = 0.22F * (b < 7 ? -b / 7 : (b - 7) / 3 * 1.4F - 1);
            low = 0.16F;
         }
         case GateC2Folk.Hand.STAB -> {
            on = -0.35F * hold(t, 0, 9, 12, 14) + 0.75F * hold(t, 12, 14, 18, 28);
            nose = -10 * hold(t, 0, 9, 12, 14) + 12 * hold(t, 12, 14, 18, 28);
         }
         case GateC2Folk.Hand.FLICK -> {
            float up = hold(t, 0, 12, 19, 21);
            nose = -30 * up + 14 * hold(t, 19, 22, 26, 38);
            low = 0.18F * up;
            p.turn("f1", 46 * up - 60 * hold(t, 19, 21, 24, 38), 0, 0).turn("t1", 50 * up - 70 * hold(t, 19, 21, 24, 38), 0, 0);
         }
         case FloorMob.REEL, GateC2Creature.OPEN -> {
            nose = -26;
            yaw = 10 * sin(age * 0.5F);
         }
         default -> {
         }
      }
      p.move("palm", 0, low, 0).turn("palm", nose, yaw, 3 * walk * sin(step * 9)).move("chisel", 0, 0, on + tap).turn("chisel", -nose * 0.6F, 0, 0).turn("wrist", 5 * sin(age * 0.1F) - nose * 0.4F, 0, 3 * sin(age * 0.07F));
      for (int i = 0; i < 4; i++) {
         float ph = step * 9 + i * 1.9F;
         if (act != GateC2Folk.Hand.FLICK || i != 1) {
            p.turn("f" + i, 22 * walk * sin(ph) - nose * 0.7F - 34 * curl, 0, 0).turn("t" + i, -20 * walk * Math.max(0, sin(ph + 1.5F)) + 70 * curl, 0, 0);
         }
      }
      for (String side : SIDES) {
         float ph = step * 9 + (side.equals("L") ? 1 : 4);
         p.turn("p" + side, 18 * walk * sin(ph) - nose * 0.7F, 0, (side.equals("L") ? 1 : -1) * 40 * curl);
      }
      if (dying > 0) {
         // it closes, like any hand
         float d = ramp(dying, 0, 0.6F), gone = ramp(dying, 0.6F, 1);
         p.move("palm", 0, -0.55F * d, 0).turn("palm", 0, 0, 150 * d).size("palm", 1 - 0.4F * gone, 1 - 0.4F * gone, 1 - 0.4F * gone).hide("chisel");
         for (int i = 0; i < 4; i++) {
            p.turn("f" + i, 50 * d, 0, 0).turn("t" + i, 60 * d, 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- the Likeness

   private static void likeness(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float bow = 2 * sin(age * 0.05F), turn = 0, armR = -8, armL = -8, out = 6, fore = -20, round = age * 1.4F, up = 0, away = 0, gone = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            bow = 18;
            round = 0;
            armR = armL = -40;
            fore = -70;
            out = -12;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 8, 30);
            bow = 18 * k;
            armR = armL = -8 - 32 * k;
            fore = -20 - 50 * k;
            round = 90 * ramp(t, 8, 34);
         }
         case GateC2Folk.Likeness.SHAWL -> {
            float back = hold(t, 0, 10, 14, 16), on = hold(t, 14, 17, 21, 38);
            turn = -66 * back + 80 * on;
            armR = -60 * Math.max(back, on);
            out = 6 + 48 * Math.max(back, on);
            float s = 1 + 0.55F * Math.max(0.3F * back, on);
            p.size("shawl", s, 1, s).turn("shawl", 0, -turn * 0.3F, 0);
         }
         case GateC2Folk.Likeness.FACES -> {
            float k = hold(t, 0, 12, 44, 58);
            up = 2.4F * hold(t, 0, 18, 22, 23);
            gone = t > 22 && t < 46 ? 1 : 0;
            away = t >= 46 ? 1 - ramp(t, 46, 60) : 0;
            armR = armL = -120 * k;
            out = 6 + 24 * k;
            round = age * 1.4F + 220 * ramp(t, 0, 20);
            bow = -10 * k;
         }
         case GateC2Folk.Likeness.EMBRACE -> {
            float open = hold(t, 0, 12, 27, 30), shut = hold(t, 27, 30, 40, 58);
            armR = armL = -62 * Math.max(open, shut);
            out = 6 + 62 * open - 40 * shut;
            fore = -20 + 10 * open - 30 * shut;
            bow = 6 * open + 22 * shut;
         }
         case FloorMob.REEL, GateC2Creature.OPEN -> {
            bow = -18;
            armR = armL = -30;
            out = 40;
            round = age * 9;
         }
         default -> {
         }
      }
      if (dying > 0) {
         float d = ramp(dying, 0.1F, 0.95F);
         bow = 46 * d;
         p.size("skirt", 1 + 0.3F * d, 1 - 0.8F * d, 1 + 0.3F * d);
         up = -1.6F * d;
         round = age * 2;
      }
      stack.translate(0, 0.03F * sin(age * 0.09F), 0);
      p.turn("skirt", 4 * walk, turn * 0.3F, 2 * walk * sin(step * 6.2832F)).turn("chest", bow, turn * 0.7F, 0).turn("head", -bow * 0.6F, -turn * 0.4F, 0);
      p.turn("armR", armR, 0, -out).turn("armL", armL, 0, out).turn("foreR", fore, 0, 0).turn("foreL", fore, 0, 0);
      for (int i = 0; i < 3; i++) {
         p.turn("m" + i, 0, round, 0).move("m" + i, 0, up + 0.05F * sin(age * 0.1F + i * 2) + 1.2F * away, 0);
         if (gone > 0) {
            p.hide("m" + i);
         }
      }
   }

   // ---------------------------------------------------------------- the Carver

   private static void carver(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      int phase = mob.form();
      float swing = 24 * walk * sin(step * 6.2832F);
      float bow = 8 + 1.5F * sin(age * 0.05F), turn = 0, head = 4, look = 0, down = 0, legs = 0;
      // where the tools should point, whatever the arms do: 0 level, below 0 upwards
      float armR = -6 - swing * 0.4F, armRz = -4, foreR = -16, mallet = 38, armL = -10 + swing * 0.4F, armLz = 6, foreL = -22, chisel = 26, chiselY = 0, malletY = 0;
      float open = phase >= 2 ? 1 : 0, work = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 18, 44);
            head = 4 - 26 * k;
            armR = -6 - 40 * k;
            mallet = 38 - 80 * k;
         }
         case GateC2Carver.CHISEL -> {
            float a = hold(t, 0, 11, 13, 15), b = hold(t, 13, 16, 19, 24), c = hold(t, 18, 30, 34, 37), d = hold(t, 34, 37, 50, 64);
            turn = -40 * c * 0.4F + 58 * a - 62 * b + 14 * d;
            armL = -10 - 48 * Math.max(a, b);
            armLz = 6 + 50 * a - 30 * b;
            foreL = -22 + 14 * Math.max(a, b);
            chisel = 26 * (1 - Math.max(a, b)) + 6 * b;
            chiselY = 60 * a - 26 * b;
            armR = -6 - 150 * c - 62 * d;
            foreR = -16 - 24 * c;
            mallet = 38 * (1 - Math.max(c, d)) - 100 * c + 38 * d;
            bow = 8 - 16 * c + 30 * d;
         }
         case GateC2Carver.DRIVE -> {
            float set = hold(t, 0, 12, 44, 62), up = hold(t, 6, 20, 25, 28), on = hold(t, 25, 28, 36, 52);
            armL = -10 - 40 * set;
            foreL = -22 * (1 - set);
            chisel = 26 + 34 * set;
            armR = -6 - 150 * up - 60 * on;
            armRz = -4 + 16 * Math.max(up, on);
            foreR = -16 - 20 * up;
            mallet = 38 * (1 - Math.max(up, on)) - 95 * up + 30 * on;
            bow = 8 + 16 * set - 20 * up + 8 * on;
            down = 0.35F * set;
            legs = 18 * set;
         }
         case GateC2Carver.SHAVINGS -> {
            float back = hold(t, 0, 18, 22, 24), on = hold(t, 22, 25, 32, 48);
            turn = 46 * back - 44 * on;
            armL = -30 * back - 74 * on;
            armLz = 40 * back;
            armR = -30 * back - 66 * on;
            foreL = foreR = -40 * back - 6 * on;
            chisel = 10 * back - 2 * on + 26 * (1 - Math.max(back, on));
            mallet = 38 - 30 * Math.max(back, on);
            bow = 8 - 8 * back + 26 * on;
         }
         case GateC2Carver.SETTING -> {
            float k = hold(t, 0, 10, 60, 78), beat = t < 58 ? Math.max(0, sin((t - 4) * 0.39F)) : 0;
            armL = -10 - 90 * k;
            foreL = -22 * (1 - k) - 18 * k * beat;
            chisel = 26 - 66 * k + 20 * k * beat;
            armR = -6 - 40 * k;
            mallet = 38 - 40 * k;
            head = 4 - 12 * k;
         }
         case GateC2Carver.GRIEF -> {
            float hold = hold(t, 0, 8, 19, 24), run = hold(t, 20, 25, 38, 52);
            armR = -6 - 128 * hold - 40 * run;
            armL = -10 - 128 * hold - 50 * run;
            armRz = -4 + 14 * hold - 20 * run;
            armLz = 6 - 14 * hold + 20 * run;
            foreR = foreL = -16 - 34 * hold;
            mallet = 38 - 128 * hold + 20 * run;
            chisel = 26 - 116 * hold - 20 * run;
            head = 4 + 26 * hold - 20 * run;
            bow = 8 - 4 * hold + 34 * run;
            look = 12 * hold * sin(age * 0.9F);
            if (t > 24 && t < 40) {
               swing = 40 * sin(t * 0.9F);
            }
         }
         case GateC2Carver.CARVE -> {
            float b = t % GateC2Carver.STROKE, in = ramp(t, 0, 8), up = hold(b, 2, 15, 20, 23.5F), on = t < 20 ? 0 : b < 5 ? 1 - b / 5 : b > 23 ? 1 : 0;
            armL = -10 - 52 * in;
            foreL = -22 * (1 - in) - 8;
            chisel = 26 - 14 * in + 3 * on;
            armR = -6 - (70 + 72 * up) * in;
            armRz = -4 + 18 * in;
            foreR = -16 - 12 * up;
            mallet = 38 * (1 - in) + (10 - 100 * up) * in;
            bow = 8 + (10 - 12 * up + 5 * on) * in;
            head = 4 + 6 * in;
            work = 1;
         }
         case GateC2Carver.KNEEL -> {
            float k = hold(t, 0, 7, 48, 60);
            down = 0.95F * k;
            legs = 78 * k;
            bow = 8 + 30 * k + 3 * k * sin(age * 0.25F);
            head = 4 + 22 * k;
            armR = -6 - 34 * k;
            armL = -10 - 34 * k;
            mallet = 38 - 42 * k;
            chisel = 26 - 14 * k;
         }
         case GateC2Carver.EMPTY -> {
            float k = hold(t, 0, 14, 84, 100);
            bow = 8 + 12 * k;
            head = 4 + 18 * k;
            look = 16 * k * sin(age * 0.06F);
            armR = armL = 0;
            mallet = 38 + 24 * k;
            chisel = 26 + 30 * k;
         }
         case FloorMob.REEL, GateC2Carver.OPEN -> {
            bow = -14;
            head = -10;
            armR = -24;
            armRz = -34;
            armL = -30;
            armLz = 44;
         }
         case GateLord.TURN -> {
            float low = hold(t, 0, 16, 20, 26), up = hold(t, 20, 27, 46, 60);
            bow = 8 + 34 * low - 22 * up;
            head = 4 + 16 * low - 22 * up;
            armR = armL = -10 - 34 * up;
            armRz = -4 - 40 * up;
            armLz = 6 + 40 * up;
            mallet = 38 - 40 * up;
            chisel = 26 - 40 * up;
            open = phase == 2 ? ramp(t, 20, 30) : 1;
            work = up;
         }
         default -> {
         }
      }
      boolean wood = false;
      if (dying > 0) {
         // the mallet falls; he puts his hand up and wipes; then there is a face, and he goes to salt
         float k = ramp(dying, 0.05F, 0.2F), wipe = hold(dying, 0.2F, 0.32F, 0.46F, 0.58F), gone = ramp(dying, 0.66F, 1);
         down = 0.95F * k + 0.9F * gone;
         legs = 78 * k;
         bow = 14 + 26 * gone;
         head = 6 - 22 * ramp(dying, 0.42F, 0.6F) + 20 * gone;
         armR = -30 - 74 * wipe;
         armRz = 0;
         foreR = -20 - 10 * wipe;
         armL = -16;
         chisel = 40;
         open = 1 - k;
         work = 0;
         look = 14 * wipe * sin(age * 0.3F);
         wood = dying > 0.44F;
         float drop = ramp(dying, 0.02F, 0.1F);
         p.hide("mallet").move("fallen", 0, 1.1F * (1 - drop) - 0.7F * gone, 0).turn("fallen", -50 * (1 - drop), 0, 0);
         float s = 1 - 0.75F * gone;
         p.size("chest", 1 + 0.2F * gone, s, 1 + 0.2F * gone).size("hips", 1, 1 - 0.6F * gone, 1);
         stack.translate(0, -0.7F * gone, 0);
      }
      float all = bow;
      p.move("hips", 0, -down, 0).turn("hips", 0, turn * 0.3F, 0).turn("chest", bow, turn * 0.7F, 0).turn("head", head - bow * 0.6F, look - turn * 0.6F, 0);
      p.turn("armR", armR, 0, armRz).turn("foreR", foreR, 0, 0).turn("mallet", mallet - armR - foreR - all, malletY, 0);
      p.turn("armL", armL, 0, armLz).turn("foreL", foreL, 0, 0).turn("chisel", chisel - armL - foreL - all, chiselY, 0);
      p.turn("legR", swing - legs, 0, 0).turn("shinR", Math.max(0, -swing) * 0.7F + legs * 1.5F, 0, 0).turn("legL", -swing - legs, 0, 0).turn("shinL", Math.max(0, swing) * 0.7F + legs * 1.5F, 0, 0);
      p.turn("tails", 8 * walk + 2 * sin(age * 0.06F) + legs * 0.3F, 0, 2 * walk * sin(step * 6.2832F)).turn("apron", -5 * walk * Math.abs(sin(step * 6.2832F)) - legs * 0.75F, 0, 0);
      p.turn("beard", -bow * 0.35F - head * 0.5F + 3 * sin(age * 0.07F), 0, 2.5F * sin(age * 0.09F));
      float lamp = 1 + 0.05F * sin(age * 0.3F);
      p.size("lamp", lamp, lamp, 1);
      if (dying > 0.6F) {
         p.mode("lamp", 1);
      }
      if (!wood) {
         p.hide("face");
      }
      if (dying <= 0) {
         p.hide("fallen");
      }
      for (String side : SIDES) {
         // folded flat on his back, or spread and busy
         float d = side.equals("L") ? 1 : -1, busy = open * (4 + 10 * work) * sin(age * (0.1F + 0.5F * work) + d);
         p.turn("x" + side, -6 * open + 14 * (1 - open), 0, d * (26 * (1 - open)) + busy * 0.4F).turn("y" + side, 24 * open * work + busy, 0, d * (118 * (1 - open) - 10 * open) + busy);
      }
   }

   // ---------------------------------------------------------------- things

   /** How far all salt has gone soft. */
   private static float soft() {
      return mood() == GateC2.WEEPING ? ramp(moodSince(), 20, 125) : mood() == GateC2.PALE ? 1 : 0;
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float soft = soft();
      switch (shape) {
         case "raw_baker", "raw_washer", "raw_porter" -> raw(p, shape.substring(4), age, state, since, soft);
         case "wash", "lines", "table", "dice", "hoop", "cradle", "mender" -> {
            if (soft > 0) {
               p.size("all", 1 + 0.06F * soft, 1 - 0.55F * soft, 1 + 0.06F * soft);
            }
         }
         case "crystals" -> {
            for (int i = 0; i < 13; i++) {
               float k = state == 0 ? 0 : ramp(since, i * 5 % 7, 9 + i * 5 % 7);
               float s = 1 - k + (state == 0 ? 0.015F * sin(age * 0.08F + i) : 0);
               p.size("c" + i, 1 + 0.3F * k, Math.max(0.02F, s), 1 + 0.3F * k).turn("c" + i, 30 * k * (i % 2 == 0 ? 1 : -1), 0, 0);
               if (k >= 1) {
                  p.hide("c" + i);
               }
            }
         }
         case "spring" -> {
            float full = state / 20.0F, j = (0.35F + 0.65F * full) * (1 + 0.08F * sin(age * 0.6F));
            p.size("jet", j, j, j).turn("jet", 0, age * 1.5F, 0).move("water", 0, -0.06F * (1 - full), 0);
            p.size("crust", 1, Math.max(0.02F, 1.2F * (1 - full)), 1);
            if (full > 0.95F) {
               p.hide("crust");
            }
            if (state == 0) {
               p.hide("jet");
            }
         }
         case "portrait" -> {
            if (state == 1) {
               float k = ramp(since, 4, 26);
               p.move("man", 0, 0.5F * k, 0).turn("man", 0, 200 * k, 0).size("man", 1 - k, 1 - k, 1 - k);
               if (k >= 1) {
                  p.hide("man");
               }
            }
         }
         case "tears" -> {
            for (int i = 0; i < 26; i++) {
               float k = state == 0 ? 0 : ramp(since, i * 7 % 26 * 2, 36 + i * 7 % 26 * 3);
               if (k <= 0) {
                  p.hide("w" + i);
               } else {
                  p.size("w" + i, 0.85F + 0.15F * sin(age * 0.17F + i), k, 1);
               }
            }
            for (String side : SIDES) {
               float k = state == 0 ? 0 : ramp(since, 40, 130);
               if (k <= 0) {
                  p.hide("g" + side);
               } else {
                  p.size("g" + side, 1, 1, k);
               }
            }
         }
         case "crack" -> {
            for (int i = 0; i < 14; i++) {
               float k = hold(since, i * 0.55F, i * 0.55F + 2, 24 + i * 0.4F, 38);
               p.size("s" + i, 0.5F + 0.5F * k, Math.max(0.02F, k), 0.5F + 0.5F * k);
               if (k <= 0) {
                  p.hide("s" + i);
               }
            }
         }
         default -> {
         }
      }
   }

   /** One that is not finished: what is out of the rock, the lit edge where the work goes on, cracks where hunters struck. */
   private static void raw(DeepArt.Pose p, String trade, float age, int state, float since, float soft) {
      int stage = state & 3, cracks = state >> 2 & 7;
      boolean works = (state & 32) != 0;
      stand(p, trade, work(trade, 1));
      p.hide("face");
      for (int i = 0; i < 4; i++) {
         if (i != stage) {
            p.hide("r" + i);
         }
         if (i > 0 && i != stage) {
            p.hide("e" + i);
         }
         if (i + 1 > cracks) {
            p.hide("k" + (i + 1));
         }
      }
      if (stage == 0) {
         for (String bone : new String[] {"head", "chest", "armR", "armL", "foreR", "foreL", "tool", "hips", "legR", "legL", "skirt", "glow"}) {
            p.hide(bone);
         }
      } else if (stage == 1) {
         for (String bone : new String[] {"tool", "legR", "legL", "skirt", "glow"}) {
            p.hide(bone);
         }
      } else if (stage == 2) {
         p.mode("glow", 1);
      } else {
         float beat = 1.1F + 0.35F * Math.max(0, sin(age * 0.35F));
         p.size("glow", beat, beat, 1.2F);
      }
      if (stage > 0) {
         float w = works ? 1.07F + 0.06F * sin(age * 0.7F) : 1;
         p.size("e" + stage, w, works ? 1.6F : 1, w).mode("e" + stage, works || (int)(age / 9) % 4 == 0 ? 0 : 1);
      }
      if (soft > 0) {
         for (String bone : new String[] {"hips", "r" + stage, "e" + stage}) {
            p.size(bone, 1 + 0.1F * soft, 1 - 0.5F * soft, 1 + 0.1F * soft);
         }
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How far the rose has gone out of the light. */
   private static float pale() {
      return mood() == GateC2.PALE ? ramp(moodSince(), 0, 60) : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   @Override
   int fog() {
      return blend(red() ? 0x5C1A1E : 0xA8615C, 0xC8C4C0, pale()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 55;
   }

   @Override
   float fogFar() {
      return 260;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.66F : 1, k = pale();
      if (mood() == GateC2.LATE) {
         dim *= 1 - 0.12F * ramp(moodSince(), 0, 200);
      }
      float r = red() ? 0.42F + 0.66F * lit : 0.44F + 0.74F * lit, g = red() ? 0.20F + 0.40F * lit : 0.27F + 0.62F * lit, b = red() ? 0.20F + 0.34F * lit : 0.28F + 0.56F * lit;
      colours.set((r + (0.74F + 0.30F * lit - r) * k) * dim, (g + (0.74F + 0.28F * lit - g) * k) * dim, (b + (0.76F + 0.26F * lit - b) * k) * dim);
   }
}
