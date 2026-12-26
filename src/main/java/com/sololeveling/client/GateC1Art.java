package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC1;
import com.sololeveling.GateC1Astronomer;
import com.sololeveling.GateC1Creature;
import com.sololeveling.GateC1Flight;
import com.sololeveling.GateC1Glass;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Moth Observatory moves, and its one long night: a moon in a slit until the shutter closes, and then real dark. */
final class GateC1Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 28 * walk;
      switch (shape) {
         case "moth" -> moth(mob, p, stack, age, act, t, dying);
         case "page", "clerk" -> page(p, stack, age, act, t, walk, step, dying, shape.equals("clerk"));
         case "swaddler" -> swaddler(p, stack, age, act, t, walk, step, dying);
         case "astronomer" -> astronomer(mob, p, stack, age, act, t, walk, step, dying);
         default -> p.turn("body", swing, 0, 0);
      }
   }

   private static void moth(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      float beat = 48 * sin(age * 1.5F), lean = 14, still = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            // folded like a tent, on the ground
            beat = -34 + 1.5F * sin(age * 0.06F);
            lean = 0;
            stack.translate(0, -0.30F, 0);
         }
         case FloorMob.WAKE -> beat = -34 + 82 * ramp(t, 4, 18) * (0.5F + 0.5F * sin(age * 1.5F));
         case GateC1Flight.Moth.DIVE -> {
            still = hold(t, 0, 5, 13, 15);
            beat = beat * (1 - still) + 58 * still - 30 * hold(t, 14, 16, 23, 28);
            lean = 14 - 40 * still + 52 * hold(t, 13, 16, 22, 28);
         }
         case GateC1Flight.Moth.DUST -> {
            beat = 30 * sin(age * 3.2F);
            lean = 28 * hold(t, 0, 6, 22, 30);
         }
         case FloorMob.REEL, GateC1Creature.OPEN -> {
            beat = 22 * sin(age * 0.7F);
            lean = -30;
            p.turn("body", 0, 0, 25 * sin(age * 0.4F));
         }
         default -> {
            if (mob.flag(GateC1Flight.Moth.DANCES)) {
               lean = -38 + 10 * sin(age * 0.2F);
               beat = 40 * sin(age * 1.1F);
            }
         }
      }
      if (dying > 0) {
         stack.translate(0, -0.35F * ramp(dying, 0, 0.7F), 0);
         beat = beat * (1 - dying) - 60 * dying;
         p.turn("body", 0, 260 * dying, 70 * dying);
      }
      p.turn("body", lean, 0, 0).turn("abd", -10 + 6 * sin(age * 0.3F), 0, 0).turn("head", -lean * 0.5F, 0, 0);
      p.turn("wingFL", 0, 0, beat).turn("wingFR", 0, 0, -beat).turn("wingBL", 0, 0, beat * 0.8F - 6).turn("wingBR", 0, 0, -beat * 0.8F + 6);
   }

   private static void page(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying, boolean clerk) {
      float bow = 2 * sin(age * 0.07F), arm = 0, turn = 0, head = 0, pole = 0, left = 0, out = 0, glow = 1 + 0.08F * sin(age * 0.5F), door = 0;
      stack.translate(0, 0.045F * walk * Math.abs(sin(step * 6.2832F)), 0);
      switch (act) {
         case FloorMob.SLEEP -> {
            bow = 24 + 1.5F * sin(age * 0.05F);
            head = 26;
            glow = 0.35F;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 18);
            bow = 24 * k;
            head = 26 * k;
            glow = 1 - 0.65F * k;
         }
         case GateC1Flight.Page.POKE -> {
            float back = hold(t, 0, 9, 11, 13), on = hold(t, 11, 13, 17, 28);
            arm = 30 * back - 34 * on;
            turn = -22 * back + 16 * on;
            bow = -6 * back + 16 * on;
            pole = 90 * Math.max(back, on) - arm - bow;
         }
         case GateC1Flight.Page.SWEEP -> {
            float back = hold(t, 0, 10, 14, 16), on = hold(t, 14, 17, 20, 34);
            turn = -58 * back + 62 * on;
            arm = -18 * Math.max(back, on);
            pole = 84 * Math.max(back, on) - arm;
         }
         case GateC1Flight.Page.LANTERN -> {
            float up = hold(t, 0, 10, 26, 36);
            arm = -46 * up;
            pole = 30 * up;
            door = 120 * hold(t, 4, 20, 30, 46);
            glow = 1 + 0.7F * hold(t, 6, 21, 23, 27) - 0.75F * hold(t, 23, 27, 50, 58);
            bow = -8 * up;
            left = -40 * up;
         }
         case GateC1Flight.Page.ROLL -> {
            float up = hold(t, 0, 10, 34, 46);
            arm = -120 * up;
            pole = 118 * up;
            left = -70 * up;
            head = -16 * up;
            glow = 1 + 0.5F * up;
         }
         case GateC1Creature.GAZE -> {
            head = -34 * ramp(t, 0, 8);
            bow = -7 * ramp(t, 0, 8);
            left = -12;
            glow = 0.4F;
         }
         case FloorMob.REEL, GateC1Creature.OPEN -> {
            bow = -16 + 4 * sin(age * 0.5F);
            head = -14;
            arm = -24;
            out = 28;
            left = -30;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the robe goes down as if nobody had been in it
         float k = ramp(dying, 0.1F, 0.85F);
         p.size("skirt", 1 + 0.35F * k, 1 - 0.86F * k, 1 + 0.35F * k);
         stack.translate(0, 0, 0);
         p.move("body", 0, -0.92F * k, 0);
         bow += 38 * k;
         head += 30 * k;
         pole += 46 * k;
         glow *= 1 - k;
      }
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, -turn * 0.6F, 0).turn("armR", arm, 0, -out).turn("pole", pole, 0, out * 0.9F).turn("armL", left, 0, out * 0.6F);
      p.turn("skirt", 0, turn * 0.25F, 2.5F * walk * sin(step * 6.2832F)).turn("door", 0, -door, 0);
      p.turn("cage", -(bow + arm + pole) * 0.8F + 5 * sin(age * 0.11F), 0, 4 * sin(age * 0.09F));
      p.size("glow", glow, glow, glow);
      if (glow < 0.5F) {
         p.mode("glow", 1);
      }
      for (String side : SIDES) {
         float d = side.equals("L") ? 1 : -1;
         p.turn("horn" + side, 5 * sin(age * 0.13F + d), 0, d * 4 * sin(age * 0.17F));
         p.turn("wing" + side, 6, d * (22 + 5 * sin(age * 0.08F) - (act == GateC1Creature.GAZE ? 34 + 14 * sin(age * 0.9F) : 0)), 0);
      }
      if (clerk) {
         float f = 1 + 0.12F * sin(age * 0.8F);
         p.size("flames", 1, f, 1);
         if (dying > 0.3F) {
            p.hide("flames");
         }
      }
   }

   private static void swaddler(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float lean = 0, low = 0, spin = 1, sway = 3 * walk * sin(step * 6.2832F);
      switch (act) {
         case FloorMob.SLEEP -> low = 0.52F;
         case FloorMob.WAKE -> low = 0.52F * (1 - ramp(t, 6, 26));
         case GateC1Flight.Swaddler.THREAD -> {
            lean = -14 * hold(t, 0, 16, 22, 24) + 12 * hold(t, 22, 25, 30, 44);
            spin = 1 + 0.7F * hold(t, 0, 20, 24, 27);
         }
         case GateC1Flight.Swaddler.FALL -> {
            lean = -22 * hold(t, 0, 16, 22, 25) + 82 * hold(t, 22, 26, 54, 70);
            low = 0.42F * hold(t, 22, 26, 54, 70) - 0.18F * hold(t, 0, 16, 22, 25);
         }
         case GateC1Creature.GAZE -> lean = -20 * ramp(t, 0, 10);
         case FloorMob.REEL, GateC1Creature.OPEN -> {
            lean = -16;
            sway = 8 * sin(age * 0.5F);
         }
         default -> lean = 1.5F * sin(age * 0.06F);
      }
      float flat = ramp(dying, 0.1F, 0.8F);
      p.move("sac", 0, -low, 0).turn("sac", lean, 0, sway).size("sac", 1 + 0.35F * flat, 1 - 0.72F * flat, 1 + 0.35F * flat).size("spin", spin, spin, 1 + (spin - 1) * 0.5F);
      p.turn("face", -lean * 0.25F, 7 * sin(age * 0.05F), 0);
      if (act == FloorMob.SLEEP) {
         p.mode("eyes", 3);
      }
      for (int i = 0; i < 6; i++) {
         float d = i < 3 ? -1 : 1, phase = step * 6.2832F + (i % 2) * 3.1416F, up = walk * Math.max(0, sin(phase));
         float bend = low * 62 + 55 * flat;
         p.turn("leg" + i, 0, 14 * walk * sin(phase + 1.57F) * d, d * (up * 16 + bend * 0.55F)).turn("shin" + i, 0, 0, d * (-up * 10 - bend * 0.65F));
      }
   }

   private static void astronomer(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      int phase = mob.form();
      boolean veil = mob.flag(GateC1Astronomer.VEILED);
      float bow = 1.5F * sin(age * 0.05F), turn = 0, head = 0, look = 0, armX = 0, armY = 0, armZ = 0, foreX = 0, div = 0, divY = 0, leg = 0, reach = 1, leftX = 0, leftZ = 0, rings = 1, eye = 1 + 0.05F * sin(age * 0.2F);
      // folded behind him at first; free once he has turned
      float fold = phase == 1 ? 58 : 14, flutter = phase == 1 ? 2 : 7, beat = 0, hover = phase == 1 ? 0 : 0.18F + 0.08F * sin(age * 0.09F);
      boolean shut = false;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 16, 44);
            head = -30 * k;
            leftX = -34 * k;
            leftZ = 18 * k;
            if (mob.flag(GateC1Astronomer.DESCENDS) && act == FloorMob.WAKE) {
               float up = 1 - ramp(t, 0, 40);
               stack.translate(0, 16 * up * up, 0);
               fold = 58 * (1 - up);
               flutter = 2 + 26 * up;
            }
         }
         case GateC1Astronomer.MEASURE -> {
            shut = true;
            float a = hold(t, 0, 11, 14, 17), b = hold(t, 14, 17, 25, 28), c = hold(t, 27, 30, 33, 38), back = hold(t, 34, 42, 44, 47), on = hold(t, 44, 47, 54, 70);
            div = (-86 + 14 * on) * hold(t, 0, 11, 54, 70);
            turn = -48 * a + 44 * b - 40 * c - 26 * back + 22 * on;
            armY = -20 * a + 26 * b - 22 * c;
            armX = 26 * back - 14 * on;
            bow += 12 * Math.max(b, c) - 6 * back + 20 * on;
         }
         case GateC1Astronomer.CIRCLE -> {
            float k = hold(t, 0, 8, 38, 58);
            leg = -50 * k;
            reach = 1 + k;
            // the dividers grow until the far point runs on the ring that is struck
            p.size("div", 1, 1 + 0.35F * k, 1).move("div", 0, 0.95F * k, 0);
            divY = -360 * Math.clamp((t - 4) / 32, 0.0F, 1.0F);
            head = 14 * k;
            leftX = -34 * k;
            leftZ = 30 * k;
            rings = 1 + 5 * k;
         }
         case GateC1Astronomer.CHART -> {
            float k = hold(t, 0, 10, 56, 74);
            leftX = -50 * k + 10 * k * sin(t * 0.5F);
            leftZ = 24 * k + 14 * k * sin(t * 0.37F);
            head = -18 * k;
            rings = 1 + 7 * k;
            eye = 1 + 0.35F * k;
         }
         case GateC1Astronomer.WINGS -> {
            float open = hold(t, 0, 16, 23, 26), on = hold(t, 23, 27, 32, 48);
            fold = fold * (1 - Math.max(open, on)) - 6 * open;
            beat = 24 * open - 58 * on;
            bow += -14 * open + 16 * on;
            armZ = -26 * Math.max(open, on);
            leftZ = 34 * Math.max(open, on);
         }
         case GateC1Astronomer.GLASS -> {
            float k = hold(t, 0, 14, 126, 146);
            leftX = -54 * k;
            leftZ = 20 * k;
            armX = -10 * k;
            head = -20 * k;
            rings = 1 + 9 * k;
            eye = 1 + 0.6F * k + 0.1F * k * sin(age * 0.9F);
            fold = fold * (1 - 0.5F * k);
         }
         case GateC1Astronomer.BLIND -> {
            float k = hold(t, 0, 5, 56, 70);
            bow += -14 * k + 26 * hold(t, 8, 22, 52, 66);
            head = -20 * hold(t, 0, 4, 8, 16) + 26 * hold(t, 10, 20, 54, 66);
            look = 14 * k * sin(age * 0.45F);
            leftX = -78 * k;
            leftZ = -34 * k;
            armZ = -22 * k;
            flutter = 14;
            rings = 0.2F;
         }
         case FloorMob.REEL, GateC1Astronomer.OPEN -> {
            bow += -16;
            head = -12;
            armX = -30;
            armZ = -34;
            leftX = -30;
            leftZ = 24;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 14, 20, 26), up = hold(t, 20, 27, 44, 60);
            bow += 34 * down - 16 * up;
            head = 20 * down - 26 * up;
            fold = 58 + 14 * down - (58 + 14 * down - 14) * ramp(t, 20, 27);
            beat = 30 * up;
            leftX = -45 * down - 40 * up;
            leftZ = 40 * up;
            armZ = -30 * up;
            hover = 0.9F * up + 0.18F * ramp(t, 44, 60);
            rings = 1 + 12 * up;
            veil = t > 48;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // he looks up, once more; then there is only a robe
         float gaze = ramp(dying, 0, 0.2F), gone = ramp(dying, 0.42F, 0.98F);
         head = -34 * gaze + 60 * gone;
         leftX = -56 * gaze * (1 - gone);
         bow = 40 * gone;
         armZ = -20 * gaze;
         div = 0;
         hover = 0;
         fold = 14 + 60 * gone;
         flutter = 3 * (1 - gone);
         p.size("skirt", 1 + 0.3F * gone, 1 - 0.86F * gone, 1 + 0.3F * gone).move("chest", 0, -0.1F * gone, 0).move("hips", 0, -2.45F * gone, 0);
         p.turn("div", 0, 0, 78 * ramp(dying, 0.3F, 0.55F)).move("div", 0, -0.6F * ramp(dying, 0.3F, 0.55F) + 0.9F * gone, 0);
         eye = Math.max(0.05F, 1 - ramp(dying, 0.35F, 0.6F));
         rings = 1 - gone;
         veil = false;
      }
      stack.translate(0, hover, 0);
      p.turn("hips", 0, turn * 0.4F, 0).turn("chest", bow, turn * 0.6F, 0).turn("head", head - bow * 0.5F, look - turn * 0.5F, 0);
      p.turn("armR", armX, armY, armZ).turn("foreR", foreX - bow * 0.5F, 0, 0).turn("div", div - armX - bow * 0.5F, divY - (armY + turn) * 0.1F, -armZ * 0.7F);
      p.turn("leg", 0, 0, shut ? 13 : leg).size("leg", 1, reach, 1);
      if (shut || leg < -4) {
         p.hide("arc");
      }
      p.turn("armL", leftX, 0, leftZ).turn("foreL", 6 * sin(age * 0.07F), 0, 0);
      p.turn("skirt", 3 * walk, 0, 2 * walk * sin(step * 6.2832F)).turn("hem", 6 * walk + 1.5F * sin(age * 0.06F), 0, 2.5F * walk * sin(step * 6.2832F + 0.8F));
      p.turn("ringA", 0, 0, age * 0.5F * rings).turn("ringB", 0, age * 0.8F, age * 0.2F).turn("ringC", age * 0.4F, 0, -age * 0.6F * rings);
      p.size("eye", eye, eye, 1);
      if (act == GateC1Astronomer.BLIND) {
         p.mode("eye", (int)(age / 3) % 3 == 0 ? 0 : 1);
      }
      for (String side : SIDES) {
         float d = side.equals("L") ? 1 : -1, w = flutter * sin(age * (flutter > 5 ? 0.45F : 0.07F));
         if (dying > 0.42F) {
            float left = 1 - 0.55F * ramp(dying, 0.42F, 0.98F);
            p.size("wingF" + side, 1, left, 1).size("wingB" + side, 1, left, 1);
         }
         p.turn("wingF" + side, 0, d * (fold + w - beat), -d * fold * 0.12F).turn("wingB" + side, 0, d * (fold * 0.9F + w * 0.7F - beat * 0.8F), 0);
         p.turn("horn" + side, 4 * sin(age * 0.11F + d) + (act == GateC1Astronomer.BLIND ? 24 : 0), 0, d * 3 * sin(age * 0.13F));
      }
      veil(p, age, act, t, veil, dying);
   }

   /** The moths on him: they sit and fan; when he is blinded, or falls, they fly off, up and out. */
   private static void veil(DeepArt.Pose p, float age, int act, float t, boolean on, float dying) {
      float off = dying > 0 ? dying * 90 : act == GateC1Astronomer.BLIND ? t : -1;
      for (int i = 0; i < 16; i++) {
         String name = "v" + i;
         if (off < 0 && !on || off > 46) {
            p.hide(name).hide(name + "L").hide(name + "R");
            continue;
         }
         float beat = off < 0 ? 24 + 18 * sin(age * 0.12F + i * 1.7F) : 50 * sin(age * 1.6F + i);
         if (off >= 0) {
            float a = i * 2.4F + off * 0.09F, r = off * (0.05F + 0.012F * (i % 4));
            p.move(name, (float)Math.cos(a) * r, off * (0.09F + 0.02F * (i % 5)), sin(a) * r).turn(name, -30, off * 9, 0);
         } else {
            // they sit with their heads up
            p.turn(name, -62, i * 135 + 17, 0);
         }
         p.turn(name + "L", 0, 0, beat).turn(name + "R", 0, 0, -beat);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "glass" -> glass(p, age, state, since, 20);
         case "finder" -> glass(p, age, state, since, 9);
         case "grip" -> p.hide("grip");
         case "shutter" -> {
            float open = state == 0 ? 1 : 1 - ramp(since, 4, 90);
            // it sticks, and goes on
            open += state == 0 ? 0 : 0.012F * sin(since * 0.8F) * open;
            p.move("L", 7.1F * open, 0.6F * open, 0).move("R", -7.1F * open, 0.6F * open, 0);
         }
         case "stars" -> {
            for (int i = 0; i < 9; i++) {
               float lit = state == 0 ? 0 : ramp(since, i * 6, i * 6 + 10);
               p.mode("c" + i, lit > 0.3F ? 0 : 1);
            }
         }
         case "orrery" -> {
            for (int i = 0; i < 7; i++) {
               p.turn("b" + i, 0, age * 1.1F / (i + 1) + i * 40, 0);
            }
         }
         case "cocoons" -> {
            for (int i = 0; i < 8; i++) {
               p.turn("h" + i, 2.2F * sin(age * 0.03F + i * 1.9F), 0, 2.6F * sin(age * 0.037F + i));
            }
         }
         case "curtain" -> {
            for (int i = 0; i < 11; i++) {
               float k = state == 0 ? 0 : ramp(since, i % 4 * 3, 22 + i % 4 * 4);
               p.turn("s" + i, 3 * sin(age * 0.05F + i * 0.8F) * (1 - k), 0, 0).size("s" + i, 1 - 0.5F * k, Math.max(0.03F, 1 - 0.97F * k), 1);
            }
            float k = state == 0 ? 0 : ramp(since, 0, 10);
            p.size("web", 1 - k, 1 - k, 1);
            float b = 26 + 14 * sin(age * 0.1F);
            p.turn("seal", -80, 0, 0).turn("sealL", 0, 0, b).turn("sealR", 0, 0, -b);
            if (k >= 1) {
               for (String bone : new String[] {"web", "seal", "sealL", "sealR"}) {
                  p.hide(bone);
               }
            }
         }
         case "lamp" -> {
            float k = 0.25F + 0.75F * state / 20.0F, f = 1 + 0.1F * sin(age * 0.7F);
            p.size("flame", k, k * f, k);
            if (state < 6) {
               p.mode("flame", (int)(age / 5) % 2);
            }
         }
         case "spyglass" -> {
            if (state == 1) {
               p.turn("tube", -9 * hold(since, 0, 6, 12, 24), 0, 0);
            } else {
               p.mode("eye", age % 90 < 12 ? 0 : 1);
            }
         }
         case "window" -> {
            if (state == 0) {
               p.hide("lit");
            }
         }
         default -> {
         }
      }
   }

   /** Its light as {@link GateC1Glass} has it, so that what is seen on the floor is what counts. */
   private static void glass(DeepArt.Pose p, float age, int state, float since, int moths) {
      float angle = GateC1Glass.angle(state, since);
      int mode = GateC1Glass.mode(state), lamps = GateC1Glass.lamps(state);
      for (String bone : new String[] {"yoke", "wheel", "laneB", "laneR", "laneD", "dance"}) {
         p.turn(bone, 0, -angle, 0);
      }
      boolean bright = mode == GateC1Glass.FLARE, burns = mode == GateC1Glass.BURN || mode == GateC1Glass.HOT && (int)(since / 4) % 2 == 0;
      p.mode("laneB", bright ? 0 : 3).mode("laneR", burns ? 0 : 3).mode("laneD", bright || burns ? 3 : 0);
      p.mode("eye", mode == GateC1Glass.DULL && lamps < 8 ? 1 : 0);
      if (bright) {
         float k = 1 + 0.25F * hold(since, 0, 4, 8, 16);
         p.size("eye", k, k, k);
      }
      for (int i = 0; i < 8; i++) {
         p.mode("l" + i, i < lamps ? 0 : 1);
      }
      for (int i = 0; i < moths; i++) {
         String name = "m" + i;
         if (!bright || since < i % 6 * 2) {
            p.hide(name).hide(name + "L").hide(name + "R");
            continue;
         }
         float beat = 46 * sin(age * 1.3F + i * 2.1F);
         p.move(name, 0.4F * sin(age * 0.09F + i), 0.5F * sin(age * 0.13F + i * 1.7F), 0.4F * sin(age * 0.11F + i * 2.3F)).turn(name, -24, age * (i % 2 == 0 ? 5 : -5) + i * 50, 0);
         p.turn(name + "L", 0, 0, beat).turn(name + "R", 0, 0, -beat);
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How far the shutter has closed. */
   private static float shut() {
      return mood() == GateC1.SHUTTING ? ramp(moodSince(), 4, 90) : mood() == GateC1.NIGHT ? 1 : 0;
   }

   private static float night() {
      return mood() == GateC1.NIGHT ? ramp(moodSince(), 0, 50) : 0;
   }

   private static float late() {
      return mood() == GateC1.LATE ? ramp(moodSince(), 0, 200) : 0;
   }

   private static int blend(int a, int b, float k) {
      int out = 0;
      for (int s = 0; s <= 24; s += 8) {
         out |= Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
      }
      return out;
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float shut = shut();
      int low = red ? 0x3A1420 : 0x2C4074, mid = red ? 0x5A2028 : 0x4A66A8, high = red ? 0x1C0A18 : 0x141E44;
      sky.dome(blend(0x0A1024, 0x05070F, shut), blend(low, 0x0A0E1C, shut), blend(mid, 0x10162A, shut), blend(blend(low, high, 0.5F), 0x080C18, shut), blend(high, 0x04060E, shut));
      sky.stars(Math.round(260 + 900 * night()), blend(0x70DCE4FF, 0xFFF4F0E0, night()), 0.28 + 0.12 * night());
      double up = 19 - 9 * late() - 34 * shut;
      if (shut < 1) {
         int face = red && phase() >= 3 ? 0xFF1C0A10 : red ? 0xFFC8583A : blend(0xFFF2F4FF, 0xFFF4CC80, late());
         sky.disc(180, up, 10.5, face, 15, red ? 0x70C04028 : blend(0x90A0BCFF, 0x90E0A860, late()));
         // her seas
         int sea = red && phase() >= 3 ? 0xFF140810 : red ? 0xFFA84430 : blend(0xFFD2D8EC, 0xFFDCB068, late());
         double[][] seas = {{-3.4, 3.6, 2.6}, {0.6, 4.6, 1.9}, {3.6, 1.4, 2.2}, {-5.2, -0.8, 1.7}, {-0.8, 0.4, 1.5}, {2.2, -4.4, 1.3}, {-2.6, -5.2, 0.9}, {5.8, -2.4, 0.8}};
         for (double[] one : seas) {
            sky.disc(180 + one[0] / Math.cos(Math.toRadians(up)), up + one[1], one[2], sea, 0.6, sea & 0xFFFFFF | 0x60000000);
         }
      }
      // far crags over a sea of cloud, silver where she shines on it
      sky.bank(-14, 2.5, 5, blend(red ? 0xFF24101A : 0xFF1C2850, 0xFF070A14, shut), 0, 5);
      sky.bank(-30, -3, 2.5, blend(red ? 0xE0502430 : 0xE06078B4, 0xE00E1424, shut), 0.25, 9);
      sky.bank(-60, -10, 3, blend(red ? 0xF0402030 : 0xF08298CC, 0xF0121A2E, shut), -0.4, 12);
   }

   @Override
   int fog() {
      return blend(red() ? 0x3A1822 : 0x2E4070, 0x070A14, shut()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60;
   }

   @Override
   float fogFar() {
      return 230;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = (roll != null && roll.twist() == GateRoll.Twist.DARKNESS ? 0.68F : 1) * (1 - 0.62F * shut() + 0.16F * night());
      if (red()) {
         colours.set((0.56F + 0.62F * lit) * dim, (0.36F + 0.46F * lit) * dim, (0.38F + 0.34F * lit) * dim);
      } else {
         // moonlight is blue, a lamp is not
         colours.set((0.42F + 0.72F * lit) * dim, (0.50F + 0.56F * lit) * dim, (0.76F + 0.20F * lit) * dim);
      }
   }
}
