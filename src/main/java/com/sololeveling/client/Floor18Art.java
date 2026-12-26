package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.Floor18;
import com.sololeveling.Floor18Gable;
import com.sololeveling.Floor18Passer;
import com.sololeveling.Floor18Vane;
import com.sololeveling.Floor18Watch;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

/** How the Sleeping City breathes: its sleepers, its lit windows, what is under the cloth, and the four that walk there. */
final class Floor18Art extends FloorArt {
   /** How far the great cloth has come down, and when that was last seen. */
   private static float covered;
   private static long coveredAt = -1000;

   @Override
   int fog() {
      float k = under();
      return mix(0x33, 0x14, k) << 16 | mix(0x26, 0x0F, k) << 8 | mix(0x4F, 0x20, k);
   }

   private static int mix(int a, int b, float k) {
      return Math.round(a + (b - a) * k);
   }

   private static float under() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level == null || Math.abs(mc.level.getGameTime() - coveredAt) > 10 ? 0.0F : covered;
   }

   @Override
   float fogNear() {
      return 90.0F;
   }

   @Override
   float fogFar() {
      return 420.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.34F + 0.80F * lit, 0.35F + 0.78F * lit, 0.46F + 0.66F * lit);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      double clock = prop.level().getGameTime() % 72000L + partial;
      if (shape.equals("dome")) {
         var eye = Minecraft.getInstance().player;
         if (eye != null) {
            dome(p, state, since, (float)(eye.xo + (eye.getX() - eye.xo) * partial - prop.getX()), (float)(eye.zo + (eye.getZ() - eye.zo) * partial - prop.getZ()) + Floor18.SQUARE_Z);
         }
         return;
      }
      if (shape.equals("cover")) {
         covered = ramp(since, 20, 170);
         coveredAt = prop.level().getGameTime();
      }
      thing(shape, p, stack, clock, age, state, since);
   }

   static void thing(String shape, DeepArt.Pose p, PoseStack stack, double clock, float age, int state, float since) {
      float slow = (float)clock;
      switch (shape) {
         case "hall" -> hall(p, slow, state, since);
         case "sleepers" -> {
            for (int i = 0; i < 12; i++) {
               float in = sin((float)(Math.PI * 2 * (clock / 120.0 - i * 0.07))), up;
               if (state == 1) {
                  // held, at the top of the breath
                  up = in + (1.0F - in) * ramp(since, 0, 26);
               } else if (state == 2) {
                  up = 1.0F + (sin((float)(Math.PI * 2 * (clock / 80.0 - i * 0.07))) - 1.0F) * ramp(since, 0, 40);
               } else if (state == 3) {
                  up = sin((float)(Math.PI * 2 * (clock / 160.0 - i * 0.07)));
               } else {
                  up = in;
               }
               p.move("breath" + i, 0.12F * sin(slow * 0.013F + i), 0.6F * up, 0.12F * sin(slow * 0.017F + i * 2));
            }
         }
         case "washing" -> {
            for (int i = 0; i < 3; i++) {
               p.turn("line" + i, 2.0F * sin(slow * 0.03F + i), 0, 0);
               p.turn("cloths" + i, 9.0F * sin(slow * 0.045F + i * 1.7F), 0, 0);
            }
         }
         case "window" -> {
            for (int i = 0; i < 6; i++) {
               for (int q = 0; q < 2; q++) {
                  String n = "curtain" + (q == 0 ? "L" : "R") + i;
                  float a = slow * 0.05F + i * 0.7F + q * 1.3F;
                  p.turn(n, 4.0F * sin(a), 0, 2.0F * sin(a * 0.7F));
                  p.turn(n + "b", 9.0F * sin(a - 0.9F), 0, 3.0F * sin(a * 0.8F));
                  p.turn(n + "c", 14.0F * sin(a - 1.8F), 0, 4.0F * sin(a * 0.9F + 1));
               }
            }
            p.turn("casementL", 0, 3.0F * sin(slow * 0.02F), 0).turn("casementR", 0, 3.0F * sin(slow * 0.023F + 1), 0);
            p.size("flame", 1, 0.85F + 0.25F * sin(slow * 0.6F) * sin(slow * 0.23F), 1);
         }
         case "cloth" -> cloth(p, stack, slow, state, since);
         case "citadel" -> {
            if (state == 0) {
               stack.scale(0, 0, 0);
            }
            for (int i = 0; i < 8; i++) {
               boolean lit = state == 2 ? since > 2 + i * 6 : state == 3 || state == 4 && since < (7 - i) * 4 + 2;
               p.mode("lit" + i, lit ? 0 : 1);
            }
         }
         case "watch" -> far(p, stack, slow, state, since);
         case "vane" -> {
            // one that fell: it stands in the paving on its beak
            stack.translate(0, 0.9, 0);
            p.move("spin", 0, -0.85F, 0).turn("spin", 78, 0, 4.0F * sin(age * 1.4F) * (1 - ramp(since, 0, 30)));
            p.mode("head", 1);
            stack.translate(0, -1.4F * ramp(since, 360, 400), 0);
         }
         case "cover" -> {
            float down = ramp(since, 0, 160);
            stack.translate(0, 80 - 100 * down, 0);
            stack.mulPose(Axis.YP.rotationDegrees(2.0F * (1 - down)));
         }
         case "ring" -> {
            float r = Math.max(0.1F, since * 0.5F), fade = 1 - ramp(since, 28, 33);
            for (int i = 0; i < 40; i++) {
               float a = 360.0F * i / 40, c = (float)Math.cos(Math.toRadians(a)), s = (float)Math.sin(Math.toRadians(a));
               p.move("arc" + i, c * (r - 1), 0, s * (r - 1)).turn("arc" + i, 0, -a, 0).size("arc" + i, 1, 0.2F + 0.8F * fade, r * 0.88F);
            }
         }
         case "slate" -> {
            float left = Math.max(0, 24 + state - since);
            stack.translate(0, left * 0.62F, 0);
            p.turn("slate", left * 23, left * 9, 0);
            if (left <= 0) {
               stack.translate(0, 0.1, 0);
               stack.mulPose(Axis.XP.rotationDegrees(-70 - 20 * ramp(since, 24 + state, 28 + state)));
            }
         }
         case "tether" -> {
            float out = ramp(since, 0, 60);
            p.turn("tether", 90 - state % 1000, 0, 0).turn("tether", 0, 2.0F * sin(slow * 0.03F), 0).size("tether", 1, 1, Math.max(0.02F, out * (state / 1000) / 80.0F));
         }
         default -> {
            if (shape.startsWith("hat")) {
               stack.translate(0, 0.1F * sin(slow * 0.05F), 0);
               p.turn("hat", 6.0F * sin(slow * 0.03F), since * 1.6F, 5.0F * sin(slow * 0.041F));
            } else if (shape.startsWith("drifter")) {
               stack.translate(2.2F * sin(since * 0.03F), since * 0.055F, since * 0.03F);
               p.turn("drifter", 8.0F * sin(since * 0.06F), since * 0.8F, 6.0F * sin(since * 0.05F));
               float small = 0.86F * (1 - ramp(since, 140, 160));
               p.size("drifter", small, small, small);
            }
         }
      }
   }

   /** From the ends of the city inward: which street's windows go out when. */
   private static final int[] OUT = {26, 40, 13, 54, 72, 0};

   private static void hall(DeepArt.Pose p, float slow, int state, float since) {
      boolean end = (state & Floor18.ENDING) != 0, all = (state & Floor18.ALL_LIT) != 0;
      for (int i = 0; i < 6; i++) {
         boolean gone = end && since > OUT[i];
         if (gone || !all && (state & 1 << i) == 0) {
            p.hide("w" + i);
         }
         if (gone) {
            p.hide("w" + i + "on");
         }
      }
      boolean beam = (state & Floor18.BEAM) != 0 && !end;
      if (beam) {
         p.turn("beam", 0, slow * 0.12F, 0);
      } else {
         p.hide("beam").mode("lantern", 1);
      }
      for (int i = 0; i < 3; i++) {
         p.move("boat" + i, 0, 0.12F * sin(slow * 0.03F + i * 2), 0).turn("boat" + i, 2.0F * sin(slow * 0.026F + i), 0, 3.0F * sin(slow * 0.034F + i * 1.4F));
      }
   }

   private static void cloth(DeepArt.Pose p, PoseStack stack, float slow, int state, float t) {
      float stir = state == 0 ? 0 : ramp(t, 0, 16), fold = state == 0 ? 0 : ramp(t, 46, 80), away = state == 0 ? 0 : ramp(t, 54, 150), pulse = state == 0 ? 0 : fold * sin(t * 0.16F);
      if (state != 0) {
         // it has no weight: up over the dome first, then together, and off between the two cities
         stack.translate(46 * away * away, 10.0F * ramp(t, 12, 48) + 3.5F * ramp(t, 48, 84), -20 * away * away);
         stack.mulPose(Axis.ZP.rotationDegrees(-14 * away));
      }
      float thin = 1 - 0.52F * fold + 0.08F * pulse, shrink = 1 - 0.6F * ramp(t, 110, 130) * (state == 0 ? 0 : 1);
      p.size("cloth", thin * shrink, (1 - 0.18F * fold - 0.05F * pulse) * shrink, thin * shrink);
      for (int i = 0; i < 24; i++) {
         float a = (float)(Math.PI * 2 * i / 24), c = (float)Math.cos(a), s = (float)Math.sin(a), wave = sin(slow * 0.05F + i * 1.1F);
         float mid = 5 * stir * wave - 8 * fold + 6 * pulse, low = 1.2F * wave + 16 * stir * (1 - fold) * (0.6F + 0.4F * wave) - 20 * fold + 20 * pulse;
         // outward about the line along its hem
         p.turn("mid" + i, -s * mid, 0, c * mid).turn("low" + i, -s * low, 0, c * low);
      }
   }

   static void dome(DeepArt.Pose p, int state, float t, float x, float z) {
      if (state == 0) {
         for (String b : new String[] {"dome", "glints", "panel", "lens", "spark"}) {
            p.hide(b);
         }
         for (int i = 1; i <= 20; i++) {
            p.hide("light" + i);
         }
         return;
      }
      // the lift's own way: down through the crag, floor after floor, to the eighteenth
      float at = state == 2 ? 18 * Math.clamp((t - 10) / 40.0F, 0, 1) : state == 3 ? 18 + ramp(t, 0, 12) : 0;
      for (int i = 1; i <= 20; i++) {
         boolean lit = state == 2 ? t > 50 ? i == 18 : at > 0 && (i == (int)at || i == (int)at - 1) : state == 3 && i == (t < 6 ? 18 : t > 12 ? 19 : 0);
         p.mode("light" + i, lit ? 0 : 1);
      }
      if (state == 1 || t > 54 && state == 2 || state == 3) {
         p.hide("spark");
      } else {
         p.move("spark", 0, 3.4F * (1 - ramp(t, 0, 10)) - 0.134F * at, 0.02F);
      }
      boolean lens = state == 2 && t > 52 || state == 3;
      p.mode("lens", lens ? 0 : 1);
      if (!lens) {
         p.hide("grain");
      } else {
         double r = Math.hypot(x, z + 4), k = Floor18.LENS * Math.min(1.0, 88.0 / Math.max(1, r));
         p.move("grain", (float)(x * k), (float)(4 * Floor18.LENS - (z + 4) * k), 0);
      }
   }

   /** The figure with the lamp, upside down in the other city; how he comes down; how he sleeps. */
   private static void far(DeepArt.Pose p, PoseStack stack, float slow, int state, float t) {
      if (state == Floor18.SITS || state == Floor18.FLOATS) {
         for (int i = 0; i < 7; i++) {
            p.hide("ribbon" + i);
         }
         sit(p, 1);
         p.hide("flare");
         p.mode("lamp", state == Floor18.FLOATS ? 1 : 0);
         if (state == Floor18.FLOATS) {
            float up = ramp(t, 0, 90);
            stack.translate(0, 4.4F * up + 0.4F * sin(slow * 0.04F) * up, 0);
            // curled up on his side, like the others
            stack.translate(0, 2, 0);
            stack.mulPose(Axis.ZP.rotationDegrees(72 * up));
            stack.translate(0, -2, 0);
            p.turn("body", 24 * up, 0, 0);
            p.turn("armL", 0, 0, -60 * up);
            p.move("pole", 0, 0, 0);
            p.hide("pole");
         }
         return;
      }
      p.hide("flare");
      if (state == Floor18.FALLS) {
         float turn = ramp(t, 4, 34), k = Math.clamp(t / 50.0F, 0, 1), down = k * k * (3 - 2 * k);
         stack.translate(-9, 62 - 61.95F * down - 5.0F * sin((float)Math.PI * turn) * 0.0F, -24);
         stack.translate(0, 2.7F * turn * (1 - ramp(t, 34, 50)), 0);
         stack.mulPose(Axis.YP.rotationDegrees(180));
         stack.mulPose(Axis.XP.rotationDegrees(180 * (1 - turn)));
         p.turn("legL", -20 * turn, 0, 0).turn("legR", 12 * turn, 0, 0).turn("shinR", 30 * turn, 0, 0);
         p.turn("armR", 0, 0, 40 * turn);
         ribbons(p, slow, 0, 6 * (1 - turn));
         for (int i = 0; i < 4; i++) {
            p.turn("skirt" + i, 8 * sin(slow * 0.3F + i), 0, 0);
         }
         return;
      }
      if (state == Floor18.LOOKS) {
         stack.translate(-9, 62, -24);
         stack.mulPose(Axis.ZP.rotationDegrees(180));
         p.turn("head", -46 * ramp(t, 3, 12), 0, 0).turn("body", -10 * ramp(t, 3, 14), 0, 0);
         ribbons(p, slow, 0, 0);
         return;
      }
      float went = t * 0.16F;
      double[] at = Floor18.round(state, went);
      float step = went, yaw = (float)at[2], pace = 0;
      if (at[3] > 0) {
         // there: up and down, a few steps each way
         float q = (float)at[3] % 20.0F;
         pace = q < 10 ? q - 5 : 15 - q;
         float turn = q < 10 ? ramp(q, 0, 1.5F) * 180 : 180 - ramp(q, 10, 11.5F) * 180;
         yaw = turn;
         if (at[3] < 5) {
            pace = -(float)at[3];
            yaw = 180;
         }
      }
      stack.translate(at[0], 62, at[1] + pace);
      stack.mulPose(Axis.ZP.rotationDegrees(180));
      stack.mulPose(Axis.YP.rotationDegrees(-yaw));
      stride(p, slow, step * 1.1F, 1);
      ribbons(p, slow, 0, 0);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      int flags = 0;
      for (int i = 0; i < 7; i++) {
         flags |= mob.flag(i) ? 1 << i : 0;
      }
      figure(shape, p, stack, age, act, t, walk, step, dying, flags);
   }

   /** Any of the four, from numbers alone. */
   static void figure(String shape, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, int flags) {
      if (shape.startsWith("passer")) {
         passer(p, stack, age, act, t, walk, step, dying, flags);
      } else if (shape.equals("vane")) {
         vane(p, stack, age, act, t, dying);
      } else if (shape.equals("gable")) {
         gable(p, stack, age, act, t, walk, step, dying);
      } else {
         watch(p, stack, age, act, t, walk, step, dying, flags);
      }
   }

   private static void passer(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, int flags) {
      boolean up = (flags & 1) != 0;
      if (dying == 0 && (act == Floor18Passer.STROLL || act == Floor18Passer.DROP)) {
         // its feet are on a wall, or on a ceiling: it turns about its own middle, and rights itself as it falls
         float k = act == Floor18Passer.STROLL ? ramp(t, 3, 14) : 1 - ramp(t, 15, 22);
         float over = (flags & 1 << Floor18Passer.CEILING) != 0 ? 180 : (flags & 1 << Floor18Passer.WALL_LEFT) != 0 ? 90 : (flags & 1 << Floor18Passer.WALL_RIGHT) != 0 ? -90 : 0;
         stack.translate(0, 1.1F, 0);
         stack.mulPose(Axis.ZP.rotationDegrees(over * k));
         stack.translate(0, -1.1F, 0);
      }
      p.move("body", 0, 0.05F * sin(age * 0.08F) + 0.05F * walk * Math.abs(sin(step)), 0);
      for (int i = 0; i < 4; i++) {
         p.turn("hem" + i, 3 * sin(age * 0.07F + i * 1.6F) + 9 * walk * (1 + 0.4F * sin(step * 2 + i)), 0, 3 * sin(age * 0.06F + i));
      }
      boolean open = up;
      p.hide("tip");
      if (dying > 0) {
         // the coat folds itself and falls empty; the hat stays where it was
         float a = ramp(dying, 0, 0.55F), b = ramp(dying, 0.5F, 0.95F);
         p.turn("armL", -40 * a, 0, 50 * a).turn("armR", -40 * a, 0, -50 * a).turn("foreL", -70 * a, 0, 0).turn("foreR", -70 * a, 0, 0);
         if (dying > 0.56F) {
            p.hide("hat");
         }
         p.move("head", 0, -0.25F * a, 0);
         p.move("hat", 0, 0.25F * a, 0);
         p.size("body", 1 + 0.35F * b, 1 - 0.93F * b, 1 + 0.35F * b).move("body", 0, -1.25F * b, 0);
         p.hide("canopy");
         return;
      }
      if (act == FloorMob.SLEEP) {
         // reading a shop window
         p.turn("head", 9 + 2 * sin(age * 0.02F), 10 * sin(age * 0.013F), 0).turn("armR", -6, 0, 4).turn("armL", 14, 0, -4).turn("foreL", -30, 0, 14);
         p.hide("canopy");
         return;
      }
      p.turn("armR", 14 * sin(step) * walk - 6, 0, 3).turn("armL", -16 * sin(step) * walk - 3, 0, -3).turn("foreL", -14, 0, 0).turn("body", 5 * walk, 0, 0);
      if (act == FloorMob.WAKE) {
         float turn = ramp(t, 3, 13) * (1 - ramp(t, 15, 31));
         p.turn("head", 0, 165 * turn, 0).turn("body", -8 * hold(t, 13, 18, 24, 32), 0, 0).move("hat", 0, 0.12F * hold(t, 3, 7, 10, 14), 0);
      } else if (act == Floor18Passer.GREET) {
         float k = hold(t, 2, 10, 19, 28);
         p.turn("armL", -128 * k, 0, 12 * k).turn("foreL", -34 * k, 0, 30 * k).move("hat", 0.12F * k, 0.5F * k, 0.22F * k).turn("hat", 26 * k, 0, -14 * k).turn("body", 16 * k, 0, 0).turn("head", 8 * k, 0, 0);
      } else if (act == Floor18Passer.THRUST) {
         float back = hold(t, 0, 9, 13, 15), out = hold(t, 13, 15, 18, 26);
         p.turn("body", -7 * back + 15 * out, 26 * back - 22 * out, 0).turn("head", 0, -24 * back + 18 * out, 0);
         p.turn("armR", 52 * back - 62 * out, 0, 8 * back).turn("foreR", -104 * back - 16 * out, 0, 0).turn("umbrella", -36 * back - 16 * out, 0, 0);
         p.move("umbrella", 0, -0.14F * out, 0).turn("armL", -20 * back + 34 * out, 0, -16 * back);
         if (t > 4 && t < 18) {
            p.mode("tip", 0);
         }
      } else if (act == Floor18Passer.AFTER_YOU) {
         float bow = hold(t, 0, 11, 17, 21), fly = hold(t, 17, 20, 28, 35);
         p.turn("body", 44 * bow - 10 * fly, 0, 0).turn("head", 18 * bow, 0, 0).turn("armL", -30 * bow, 0, -62 * bow).turn("foreL", -30 * bow, 0, 0).move("body", 0, -0.18F * bow, 0.1F * bow);
         p.turn("armR", -34 * bow - 118 * fly, 0, 0).turn("foreR", -26 * bow - 26 * fly, 0, 0).turn("umbrella", -20 * fly + 14 * bow, 0, 0);
         if (t > 8 && t < 19) {
            p.mode("tip", 0);
         }
         open |= t > 17 && t < 33;
         if (t > 17 && t < 33) {
            float w = 0.15F + 0.95F * hold(t, 17, 20, 28, 33);
            p.size("canopy", w, 1.4F - 0.4F * w, w);
         }
      } else if (act == Floor18Passer.TRIP) {
         // down on one knee, the umbrella far back and low, then round at the ankles and up
         float low = hold(t, 0, 11, 24, 31), back = hold(t, 2, 12, 16, 18), round = hold(t, 16, 19, 23, 31), flick = hold(t, 19, 23, 25, 31);
         p.move("body", 0, -0.36F * low, 0).turn("body", 26 * low - 14 * flick, 66 * back - 58 * round, 0).turn("head", -16 * low, -52 * back + 40 * round, 0);
         p.turn("armR", -30 * back - 44 * round - 40 * flick, 0, 30 * back).turn("foreR", -26 * back - 6 * round - 24 * flick, 0, 0).turn("umbrella", -22 * back - 26 * round - 38 * flick, 0, 0);
         p.turn("armL", -22 * low, 0, -58 * low + 20 * flick).turn("foreL", -24 * low, 0, 0).move("hat", 0, 0.16F * flick, 0).turn("hat", -10 * flick, 0, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("hem" + i, -14 * low, 0, 12 * round * sin(t * 0.9F + i));
         }
         if (t > 5 && t < 20) {
            p.mode("tip", 0);
         }
      } else if (act == Floor18Passer.STROLL) {
         // a stroll as on any pavement: cane, step, cane, one hand at the hat
         float k = hold(t, 12, 16, 41, 45), rise = hold(t, 0, 4, 9, 14), q = t * 0.5F;
         p.move("body", 0, 0.09F * k * Math.abs(sin(q)) - 0.12F * rise, 0).turn("body", 8 * k - 10 * rise, 4 * k * sin(q), 0).turn("head", 14 * k, 0, 0);
         p.turn("armR", (-34 + 26 * sin(q)) * k, 0, 6 * k).turn("foreR", -24 * k, 0, 0).turn("umbrella", (30 - 20 * sin(q)) * k, 0, 0);
         p.turn("armL", -128 * k - 50 * rise, 0, 12 * k - 40 * rise).turn("foreL", -40 * k, 0, 32 * k).turn("hat", 6 * k * sin(q * 2), 0, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("hem" + i, 12 * k * (1 + 0.5F * sin(q * 2 + i)) + 18 * rise, 0, 0);
         }
      } else if (act == Floor18Passer.DROP) {
         // gathers itself, kicks off, comes down behind the point of its umbrella
         float down = hold(t, 0, 11, 15, 17), fall = hold(t, 15, 18, 23, 25), hit = hold(t, 22, 25, 29, 39);
         p.move("body", 0, -0.34F * down - 0.3F * hit, 0).turn("body", 30 * down + 14 * fall + 28 * hit, 0, 0).turn("head", -22 * down, 0, 0);
         p.turn("armR", -40 * down - 58 * fall - 34 * hit, 0, 0).turn("foreR", -56 * down - 10 * fall - 22 * hit, 0, 0).turn("umbrella", 26 * down + 44 * fall + 22 * hit, 0, 0);
         p.turn("armL", 20 * down - 150 * fall - 20 * hit, 0, -40 * down - 14 * fall - 60 * hit).move("hat", 0, 0.2F * fall, 0);
         for (int i = 0; i < 4; i++) {
            p.turn("hem" + i, -30 * fall + 16 * hit, 0, 8 * fall * sin(t * 1.3F + i));
         }
         if (t < 26) {
            p.mode("tip", 0);
         }
      } else if (act == FloorMob.REEL || act == Floor18.ADRIFT) {
         // no hold on anything
         float k = ramp(t, 0, 8);
         stack.translate(0, 1.1, 0);
         stack.mulPose(Axis.ZP.rotationDegrees(24 * k * sin(age * 0.06F)));
         stack.mulPose(Axis.XP.rotationDegrees(-22 * k + 10 * k * sin(age * 0.045F)));
         stack.translate(0, -1.1, 0);
         p.turn("armL", -40 * k, 0, 70 * k + 14 * sin(age * 0.14F)).turn("armR", -30 * k, 0, 0).turn("armR", 0, 0, 72 * k + 14 * sin(age * 0.13F + 1)).turn("umbrella", 0, 0, 30 * k);
         p.move("hat", 0, 0.3F * k + 0.05F * sin(age * 0.11F), 0).turn("hat", 0, age * 2, 10 * k);
         for (int i = 0; i < 4; i++) {
            p.turn("hem" + i, 0, 0, 7 * sin(age * 0.17F + i * 1.6F) * k);
         }
      }
      if (up && act != Floor18Passer.THRUST && act != Floor18.ADRIFT && act != FloorMob.REEL) {
         p.turn("armR", -146 - 14 * sin(step) * walk, 0, 0).turn("foreR", -22, 0, 0).turn("umbrella", -6 + 4 * sin(age * 0.07F), 0, 4 * sin(age * 0.09F));
         p.turn("body", 0, 0, 5 * sin(age * 0.06F));
      }
      p.hide(open ? "rolled" : "canopy");
   }

   private static void vane(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      p.turn("neck", 2 * sin(age * 0.1F), 0, 0).turn("tail", 4 * sin(age * 0.12F), 0, 0);
      if (dying > 0) {
         // straight up, a tremble, and down like a dropped knife
         float up = hold(dying, 0, 0.25F, 0.5F, 0.62F), over = ramp(dying, 0.5F, 0.66F);
         p.turn("spin", -84 * up + 84 * over, 0, 7 * sin(age * 3.1F) * up);
         p.mode("head", dying > 0.3F ? 1 : 0);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> p.turn("spin", 0, 32 * sin(age * 0.011F) + 6 * sin(age * 0.05F), 0);
         case FloorMob.WAKE -> p.turn("spin", 0, 720 * ramp(t, 0, 24), 0).move("spin", 0, 0.5F * ramp(t, 10, 26), 0).turn("tail", 22 * hold(t, 4, 10, 16, 24), 0, 0);
         case Floor18Vane.POINT -> {
            // a needle that swings, broad side first, and stops dead
            float swing = t < 7 ? 90 * (float)Math.cos(t * 0.95F) * (1 - ramp(t, 4.6F, 7)) : 0, shake = t > 7 && t < 19 ? 2.4F * sin(t * 2.9F) * (1 - ramp(t, 7, 12)) : 0;
            float dive = hold(t, 19, 21, 30, 39), aim = 34 * hold(t, 4, 7, 29, 38);
            p.turn("spin", aim, swing + shake, 0).move("spin", 0, 0, -0.35F * hold(t, 8, 18, 19, 20));
            p.turn("neck", 34 * dive, 0, 0).turn("tail", -26 * dive, 0, 0).turn("wingL", -14 * dive, 0, 0).turn("wingR", -14 * dive, 0, 0);
         }
         case Floor18Vane.WHEEL -> {
            float flat = hold(t, 0, 8, 28, 34), turned = t < 17 ? t * t * 1.9F : 549 + (Math.min(t, 28) - 17) * 62 + Math.max(0, t - 28) * 20;
            p.turn("spin", 0, turned, 0).turn("bird", 0, 0, 84 * flat).turn("neck", 30 * flat, 0, 0).turn("rod", 0, 0, 40 * flat);
         }
         case Floor18Vane.GUST -> {
            // its broad side to the lane, leaning back into the wind; then the wind goes through it
            float broad = hold(t, 0, 9, 38, 48), lean = hold(t, 6, 20, 22, 25), blow = hold(t, 22, 25, 34, 42), beat = sin(t * 1.5F);
            p.turn("spin", 0, 90 * broad + 5 * sin(t * 1.9F) * blow, -30 * lean + 36 * blow + 4 * beat * blow).move("spin", 0, 0, -0.35F * lean + 0.3F * blow);
            p.turn("wingL", 0, -58 * broad - 16 * beat * broad, 10 * blow).turn("wingR", 0, 58 * broad + 16 * beat * broad, -10 * blow);
            p.turn("tail", 26 * lean - 14 * blow + 6 * beat * blow, 0, 0).turn("neck", -14 * lean + 30 * blow, 0, 0).turn("rod", 0, 0, -20 * blow + 8 * beat * blow);
         }
         case Floor18Vane.LOW -> {
            float k = hold(t, 0, 10, 44, 52);
            p.turn("spin", 14 * k, 70 * k + 8 * sin(age * 0.05F), 10 * k * sin(age * 0.07F)).turn("neck", 34 * k + 4 * sin(age * 0.16F), 0, 0).turn("tail", 26 * k, 0, 0);
         }
         case Floor18Vane.SPUN -> {
            float left = Math.max(0, 50 - t);
            p.turn("spin", 12 * sin(age * 0.3F), -left * left * 0.55F, 14 * sin(age * 0.23F)).turn("neck", 24, 0, 0).turn("tail", -18, 0, 0);
         }
         case Floor18Vane.CAUGHT -> p.turn("spin", 30 + 11 * sin(age * 0.9F), 24 * sin(age * 0.6F), 38 + 12 * sin(age * 0.75F)).turn("neck", 26 * sin(age * 0.8F), 0, 0).turn("tail", 20 * sin(age * 0.7F + 1), 0, 0);
         case FloorMob.REEL, Floor18.ADRIFT -> {
            float k = ramp(t, 0, 8);
            p.turn("spin", 40 * k * sin(age * 0.05F), age * 5, 62 * k).turn("neck", 30 * k, 0, 0).turn("tail", 20 * k, 0, 0);
         }
         default -> p.turn("spin", 5 * sin(age * 0.09F), 5 * sin(age * 0.05F), 0);
      }
   }

   private static void shutters(DeepArt.Pose p, float open) {
      p.turn("shutLa", 0, -open, 0).turn("shutRa", 0, -open, 0).turn("shutLb", 0, open, 0).turn("shutRb", 0, open, 0);
   }

   private static void gable(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      if (dying > 0) {
         p.mode("eyeL", dying > 0.06F ? 1 : 0).mode("eyeR", dying > 0.1F ? 1 : 0);
         shutters(p, 130 - 100 * ramp(dying, 0, 0.12F));
         float sides = ramp(dying, 0.14F, 0.42F), front = ramp(dying, 0.5F, 0.72F), sink = ramp(dying, 0.44F, 0.74F);
         sides *= sides;
         front *= front;
         // the sides fall outward, then the front, flat, all its length; there was nothing behind it
         p.turn("right", 0, 0, -88 * sides).turn("left", 0, 0, 88 * sides).turn("back", -88 * sides, 0, 0).turn("front", 88 * front, 0, 0);
         p.move("house", 0, -1.62F * sink, 0).size("roof", 1, 1 - 0.8F * sink, 1).size("inside", 1, 1 - 0.96F * ramp(dying, 0.42F, 0.6F), 1);
         p.move("top", 0, -2.6F * ramp(dying, 0.42F, 0.66F), 0).turn("top", 5 * sink, 0, 6 * sink);
         for (int i = 0; i < 4; i++) {
            p.size("leg" + i, 1, 1 - 0.9F * sink, 1).move("leg" + i, 0, -1.35F * sink, 0);
         }
         return;
      }
      p.turn("sign", 12 * sin(age * 0.07F) * (0.3F + walk), 0, 0);
      if (act == FloorMob.SLEEP) {
         shutters(p, 10 + 2 * sin(age * 0.03F));
         p.size("house", 1, 1 + 0.006F * sin(age * 0.05F), 1);
         return;
      }
      // one chimney at a time
      float beat = step * 0.9F;
      for (int i = 0; i < 4; i++) {
         float q = sin(beat + new float[] {0, 3.14F, 4.71F, 1.57F}[i]);
         p.move("leg" + i, 0, 0.32F * Math.max(0, q) * walk, 0.22F * sin(beat + new float[] {0, 3.14F, 4.71F, 1.57F}[i] - 1.57F) * walk);
      }
      p.turn("house", 2.0F * sin(beat * 2) * walk, 0, 4.0F * sin(beat) * walk).move("house", 0, 0.05F * sin(beat * 2) * walk + 0.015F * sin(age * 0.09F), 0);
      for (int i = 0; i < 3; i++) {
         p.move("pot" + i, 0.13F * sin(beat + i) * walk, 0, 0.1F * sin(beat * 0.7F + i * 2) * walk);
      }
      float open = 142 + 4 * sin(age * 0.11F), blink = age % 90 < 5 ? 1 : 0;
      open -= 128 * blink;
      switch (act) {
         case FloorMob.WAKE -> {
            open = 10 + 132 * ramp(t, 4, 11) * (1 - hold(t, 14, 16, 17, 20));
            p.move("house", 0, -0.2F + 0.2F * ramp(t, 22, 40), 0).turn("house", 0, 0, 3 * sin(t * 1.1F) * hold(t, 20, 26, 32, 42));
         }
         case Floor18Gable.SHUTTERS -> {
            float back = hold(t, 0, 17, 19, 21), slam = hold(t, 19, 21, 27, 36);
            open = 142 + 30 * back - 140 * slam;
            p.turn("house", -9 * back + 17 * slam, 0, 0).move("house", 0, 0, -0.25F * back + 0.45F * slam);
         }
         case Floor18Gable.SLATES -> {
            float k = hold(t, 0, 4, 20, 27);
            open = 40;
            p.turn("house", 3 * sin(t * 1.9F) * k, 9 * sin(t * 1.35F) * k, 7 * sin(t * 1.6F + 1) * k).turn("roof", 0, 0, 5 * sin(t * 2.3F) * k);
            for (int i = 0; i < 3; i++) {
               p.move("pot" + i, 0, 0.12F * Math.abs(sin(t * 1.7F + i)) * k, 0);
            }
         }
         case Floor18Gable.SIT -> {
            float crouch = hold(t, 0, 8, 9, 12), air = hold(t, 10, 14, 26, 29);
            open = 142 * (1 - ramp(t, 0, 4));
            p.move("house", 0, -0.42F * crouch - 0.55F * ramp(t, 28, 31), 0).turn("house", -5 * air, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.move("leg" + i, 0, 0.35F * air, 0).turn("leg" + i, i < 2 ? -18 * air : 18 * air, 0, 0).size("leg" + i, 1, 1 - 0.3F * crouch, 1);
            }
         }
         case Floor18Gable.CHIMNEY -> {
            // a leg goes back, kicks its chimney off, and another grows out of the roof
            for (int i = 0; i < 2; i++) {
               float q = t - i * Floor18Gable.SECOND, back = hold(q, 0, 14, 17, 20), kick = hold(q, 17, 20, 21, 24), side = i == 0 ? 1 : -1;
               if (q <= 0) {
                  continue;
               }
               p.turn("house", -9 * back + 13 * hold(q, 17, 21, 24, 34), 0, side * (6 * back + 4 * kick)).move("house", side * 0.12F * back, 0.06F * back, 0);
               p.turn("leg" + i, 38 * back - 100 * kick, 0, 0).move("leg" + i, 0, 0.35F * back + 0.5F * kick, -0.1F * back + 0.4F * kick);
               if (q > Floor18Gable.THROWN - 1) {
                  float grown = Math.max(0.03F, ramp(q, Floor18Gable.THROWN + 6, Floor18Gable.THROWN + 18));
                  p.size("leg" + i, 0.7F + 0.3F * grown, grown, 0.7F + 0.3F * grown);
                  if (q < Floor18Gable.THROWN + 6) {
                     p.hide("leg" + i);
                  }
               }
               p.move("pot" + i, 0, 0.14F * Math.abs(sin(q * 1.4F)) * back, 0);
            }
            open = 120;
         }
         case Floor18Gable.UP, Floor18Gable.HOP, Floor18Gable.DROP -> {
            int c = act == Floor18Gable.HOP ? Floor18Gable.SHORT : Floor18Gable.CROUCH, end = c + Floor18Gable.AIR;
            float crouch = hold(t, 0, c - 5, c - 1, c + 2), air = hold(t, c, c + 4, end - 4, end), hit = ramp(t, end - 1, end + 1);
            open = act == Floor18Gable.DROP ? 142 * (1 - ramp(t, 0, 5)) : 142 - 100 * crouch;
            p.move("house", 0, -0.45F * crouch + 0.15F * air - 0.5F * hit, 0).turn("house", 8 * crouch + (act == Floor18Gable.DROP ? 12 : -10) * air, 0, 2.5F * sin(t * 1.7F) * crouch + 4 * sin(t * 0.5F) * air);
            for (int i = 0; i < 4; i++) {
               p.move("leg" + i, 0, 0.3F * air, 0).turn("leg" + i, (i < 2 ? -26 : 26) * air + 7 * sin(t * 0.8F + i * 1.6F) * air, 0, (i % 2 == 0 ? -9 : 9) * air).size("leg" + i, 1, 1 - 0.3F * crouch, 1);
            }
            for (int i = 0; i < 3; i++) {
               p.move("pot" + i, 0, 0.3F * air + 0.1F * Math.abs(sin(t * 1.5F + i)) * crouch, 0);
            }
            p.turn("sign", 40 * air, 0, 0);
         }
         case Floor18Gable.OPEN -> {
            float k = hold(t, 0, 5, 33, 40);
            open = 60;
            p.move("house", 0, -0.55F * k, 0).turn("door", 0, -112 * k + 13 * sin(age * 0.24F) * k, 0).turn("house", 7 * k, 0, 2 * sin(age * 0.2F) * k);
         }
         case Floor18Gable.TIPPED, FloorMob.REEL -> {
            // over on its side, kicking
            float k = act == FloorMob.REEL ? 0.32F * ramp(t, 0, 8) : ramp(t, 0, 11) * (1 - ramp(t, 41, 50));
            stack.translate(0.95F * k, 0.3F * k, 0);
            stack.mulPose(Axis.ZP.rotationDegrees(82 * k));
            stack.translate(1.35F * k, 0, 0);
            open = 90 + 40 * sin(age * 0.5F);
            for (int i = 0; i < 4; i++) {
               p.turn("leg" + i, 24 * sin(age * 0.42F + i * 1.7F) * k, 0, 0);
            }
            p.turn("door", 0, -50 * k + 20 * sin(age * 0.3F) * k, 0);
         }
         default -> {
         }
      }
      shutters(p, open);
   }

   /** Down on the paving, knees up, hat over where his eyes would be. */
   private static void sit(DeepArt.Pose p, float k) {
      p.move("body", 0, -2.15F * k, 0).turn("body", -8 * k, 0, 0);
      p.turn("legL", -96 * k, -6 * k, 0).turn("legR", -78 * k, 6 * k, 0).turn("shinL", 40 * k, 0, 0).turn("shinR", 76 * k, 0, 0);
      for (int i = 0; i < 4; i++) {
         p.size("skirt" + i, 1 + 0.12F * k, 1 - 0.6F * k, 1 + 0.12F * k);
      }
      p.turn("head", 30 * k, 0, 0).turn("hat", 22 * k, 0, 0).move("hat", 0, -0.2F * k, 0.12F * k);
      p.turn("armR", -18 * k, 0, 0).turn("foreR", -24 * k, 0, 0).turn("pole", 40 * k, 0, 0).turn("armL", -34 * k, 0, 0).turn("foreL", 100 * k, 0, 0);
   }

   private static void ribbons(DeepArt.Pose p, float age, int gone, float slack) {
      for (int i = 0; i < 7; i++) {
         if ((gone & 1 << i) != 0) {
            p.hide("ribbon" + i);
            continue;
         }
         float a = i * 0.9F;
         p.turn("ribbon" + i, 3 * sin(age * 0.05F + i) + slack * (float)Math.cos(a * 2.4F), 0, 3 * sin(age * 0.043F + i * 2) + slack * (float)Math.sin(a * 2.4F));
      }
   }

   /** He comes down on one toe at every third step. */
   private static void stride(DeepArt.Pose p, float age, float step, float walk) {
      p.turn("legL", 26 * sin(step) * walk, 0, 0).turn("legR", -26 * sin(step) * walk, 0, 0).turn("shinL", 16 * walk * (1 - sin(step)), 0, 0).turn("shinR", 16 * walk * (1 + sin(step)), 0, 0);
      p.move("body", 0, 0.1F * walk * sin(step * 0.667F), 0).turn("body", 6 * walk, 0, 0).turn("armR", 5 * sin(step) * walk, 0, 0);
      for (int i = 0; i < 4; i++) {
         p.turn("skirt" + i, 7 * walk + 4 * sin(age * 0.05F + i * 1.7F), 0, 3 * sin(age * 0.06F + i));
      }
      p.turn("cape", 6 * walk + 2.5F * sin(age * 0.06F), 0, 0).turn("lamp", 8 * sin(age * 0.09F), 0, 6 * sin(age * 0.07F)).turn("rattle", 5 * sin(age * 0.08F), 0, 4 * sin(age * 0.1F));
   }

   private static void watch(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, int gone) {
      int held = 7 - Integer.bitCount(gone & 127);
      boolean flare = false;
      if (dying > 0) {
         sit(p, ramp(dying, 0.1F, 0.95F));
         p.hide("flare");
         ribbons(p, age, 127, 0);
         return;
      }
      // seven hold him clear of the ground, two hardly
      p.move("body", 0, 0.07F * held, 0);
      stride(p, age, step * 0.7F, act == FloorMob.REST ? walk : 0);
      float slack = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 22);
            p.move("body", 0, 0.35F * k, 0).turn("legL", -22 * k, 0, 0).turn("shinL", 34 * k, 0, 0).turn("armR", 0, 0, 34 * k).turn("body", 10 * hold(t, 8, 13, 16, 24), 0, 0);
         }
         case Floor18Watch.CROOK -> {
            float back = hold(t, 0, 17, 21, 23), swing = ramp(t, 21, 26), rest = 1 - ramp(t, 30, 40);
            p.turn("body", -7 * back + 15 * swing * rest, (74 * back - 82 * swing) * rest, 0).turn("head", 0, (-58 * back + 50 * swing) * rest, 0);
            p.turn("armR", (-96 * back - 58 * swing) * rest, 0, 14 * back).turn("foreR", (34 * back - 6 * swing) * rest, 0, 0).turn("pole", (18 * back + 118 * swing) * rest, 0, 0);
            p.turn("legL", -20 * back + 24 * swing * rest, 0, 0).turn("legR", 16 * back - 22 * swing * rest, 0, 0);
            flare = t > 6 && t < 26;
         }
         case Floor18Watch.LAMP -> {
            float up = hold(t, 0, 16, 21, 24), down = hold(t, 21, 24, 30, 38);
            p.turn("armR", -160 * up - 52 * down, 0, 0).turn("foreR", 12 * up - 18 * down, 0, 0).turn("pole", 148 * up + 146 * down, 0, 0).move("body", 0, 0.3F * up - 0.35F * down, 0).turn("body", -9 * up + 26 * down, 0, 0);
            p.turn("legR", -14 * up + 20 * down, 0, 0).turn("shinR", 30 * up, 0, 0);
            flare = t > 5 && t < 28;
         }
         case Floor18Watch.WELL -> {
            float beat = Math.max(hold(t, 0, 3, 5, 9), Math.max(hold(t, 10, 13, 15, 19), hold(t, 20, 23, 25, 29))), out = hold(t, 29, 33, 50, 64);
            p.move("rattle", 0.1F * beat, 0.9F * beat, 0.9F * beat).turn("rattle", 0, t * 70 * beat, 40 * sin(t * 2.2F) * beat).size("rattle", 1 + 0.7F * beat, 1 + 0.7F * beat, 1 + 0.7F * beat);
            p.turn("body", 9 * beat - 12 * out, 0, 0).turn("head", 10 * beat - 14 * out, 0, 0).turn("armR", -34 * out, 0, 48 * out).turn("foreR", 30 * out, 0, 0).turn("cape", 34 * out, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("skirt" + i, 0, 0, 10 * out * sin(age * 0.5F + i));
            }
            flare = t > 3 && t < 33;
         }
         case Floor18Watch.ROUNDS -> {
            float pull = ramp(t, 0, 7), drop = ramp(t, 33, 36);
            p.turn("legL", (-34 + 8 * sin(age * 0.2F)) * pull * (1 - drop), 0, 0).turn("shinL", 60 * pull * (1 - drop), 0, 0).turn("legR", (12 + 8 * sin(age * 0.2F + 1)) * pull * (1 - drop), 0, 0).turn("shinR", 24 * pull, 0, 0);
            p.turn("body", 12 * pull - 12 * drop, 0, 0).turn("armR", -40 * pull - 60 * drop, 0, 0).turn("pole", 30 * pull + 40 * drop, 0, 0).turn("head", 24 * pull, 0, 0).turn("cape", 26 * drop, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("skirt" + i, 0, 0, 12 * sin(age * 0.4F + i * 1.3F) * pull).size("skirt" + i, 1 + 0.25F * drop, 1 - 0.1F * drop, 1 + 0.25F * drop);
            }
            slack = -5 * pull + 20 * drop;
            flare = t > 10;
         }
         case Floor18Watch.HOOK -> {
            // the pole goes down level at his side and back; then out, all its length
            float back = hold(t, 0, 17, 21, 23), out = hold(t, 21, 24, 32, 46);
            p.turn("body", 4 * back + 16 * out, 34 * back - 14 * out, 0).move("body", 0, -0.18F * back, -0.25F * back + 0.4F * out).turn("head", -6 * out, -28 * back + 12 * out, 0);
            p.turn("armR", 34 * back - 74 * out, 0, 10 * back).turn("foreR", -58 * back - 12 * out, 0, 0).turn("pole", 110 * back + 158 * out, 0, 0);
            p.turn("legL", -30 * back - 34 * out, 0, 0).turn("shinL", 26 * back + 14 * out, 0, 0).turn("legR", 18 * back + 26 * out, 0, 0).turn("cape", 20 * out, 0, 0);
            flare = t > 5 && t < 27;
         }
         case Floor18Watch.SWUNG -> {
            // somebody hangs in the crook: he leans away from the weight and goes round with it, then lets go
            float k = 1 - ramp(t, Floor18Watch.HOLD + 6, Floor18Watch.HOLD + 18), pull = ramp(t, 0, 6) * (1 - ramp(t, Floor18Watch.HOLD - 2, Floor18Watch.HOLD + 2)), go = hold(t, Floor18Watch.HOLD - 2, Floor18Watch.HOLD + 2, Floor18Watch.HOLD + 6, Floor18Watch.HOLD + 18);
            p.turn("body", 10 * k - 24 * pull + 14 * go, -12 * k, 5 * sin(t * 0.35F) * pull).turn("head", 14 * pull, 0, 0);
            p.turn("armR", -76 * k + 14 * pull - 34 * go, 0, 0).turn("foreR", -12 * k, 0, 0).turn("pole", 168 * k + 6 * pull + 20 * go, 0, 0);
            p.turn("legL", 30 * pull * sin(t * 0.6F), 0, 0).turn("legR", -30 * pull * sin(t * 0.6F), 0, 0).turn("shinL", 18 * pull, 0, 0).turn("shinR", 18 * pull, 0, 0).turn("cape", 42 * pull, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("skirt" + i, -14 * pull, 0, 14 * pull).size("skirt" + i, 1 + 0.22F * pull, 1 - 0.06F * pull, 1 + 0.22F * pull);
            }
            slack = 22 * pull;
            flare = t < Floor18Watch.HOLD + 4;
         }
         case Floor18Watch.STEP -> {
            // his lamp goes out and he with it, thin as a wick; at the other lamp he is lit again
            float bow = hold(t, 0, 10, 24, 34), thin = hold(t, 12, 18, 21, 28), side = Math.max(0.04F, 1 - 0.96F * thin);
            p.size("body", side, 1 + 0.12F * thin, side);
            p.turn("head", 34 * bow, 0, 0).turn("body", 8 * bow, 0, 0).turn("armR", -48 * bow, 0, -10 * bow).turn("foreR", -26 * bow, 0, 0).turn("pole", 64 * bow, 0, 0).turn("cape", 14 * bow, 0, 0);
            slack = 10 * bow;
            if (t > 6 && t < 21) {
               p.mode("lamp", 1);
            }
            flare = t >= 21 && t < 31;
         }
         case Floor18Watch.SLACK -> {
            float k = 1 - ramp(t, held <= 3 ? 20 : 34, held <= 3 ? 30 : 45);
            slack = 46 * k + 5 * sin(age * 0.15F) * k;
            p.move("body", 0, (-0.7F - 0.07F * held) * k, 0).turn("body", 30 * k, 0, 0).turn("head", 24 * k, 0, 0).turn("legL", -56 * k, 0, 0).turn("shinL", 74 * k, 0, 0).turn("legR", 10 * k, 0, 0).turn("shinR", 34 * k, 0, 0);
            p.turn("armR", -30 * k, 0, 0).turn("pole", 14 * k, 0, 0).turn("armL", -20 * k, 0, 0).turn("foreL", 40 * k, 0, 0);
         }
         case Floor18Watch.GUARD, FloorMob.REEL -> {
            float k = act == FloorMob.REEL ? ramp(t, 0, 6) : hold(t, 0, 5, 32, 40);
            p.turn("body", -20 * k + 3 * sin(age * 0.2F) * k, -16 * k, 5 * k).turn("head", -14 * k, 20 * k, 0).turn("armR", 26 * k, 0, 44 * k).turn("pole", -30 * k, 0, 34 * k).turn("legR", -26 * k, 0, 0).turn("shinR", 22 * k, 0, 0);
            slack = 16 * k * sin(age * 0.18F);
         }
         default -> {
         }
      }
      ribbons(p, age, gone, slack);
      if (flare) {
         float s = 0.8F + 0.35F * sin(age * 0.8F);
         p.size("flare", s, s, s).turn("flare", 0, age * 9, 0);
      } else {
         p.hide("flare");
      }
   }
}
