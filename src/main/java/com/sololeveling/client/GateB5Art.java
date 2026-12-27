package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB5;
import com.sololeveling.GateB5Hour;
import com.sololeveling.GateB5Nurse;
import com.sololeveling.GateB5Nursery.Hushabye;
import com.sololeveling.GateB5Nursery.Leadfoot;
import com.sololeveling.GateB5Nursery.Nursed;
import com.sololeveling.GateB5Nursery.Woolgather;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How those who nurse the moon move, how it flies, and the night over it: a moon with a piece out of it, until there is none. */
final class GateB5Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};
   /** Where the moon in the sky stands, how large it is, and where the bite in it is, in degrees. */
   private static final double HIGH = 30, SIZE = 7.2, BITE_X = 4.4, BITE_Y = -4.4, BITE = 3.0;

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "woolgather" -> woolgather(mob, p, stack, age, act, t, walk, step, dying);
         case "leadfoot" -> leadfoot(p, stack, age, act, t, walk, step, dying);
         case "hushabye" -> hushabye(p, stack, age, act, t, dying);
         default -> nurse(p, stack, age, act, t, walk, step, dying);
      }
   }

   private static void woolgather(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float w = step * 6.2832F, low = 0, pitch = 0, head = 3 * sin(age * 0.05F), fore = 0, hind = 0, puff = 0.02F * sin(age * 0.08F), run = walk, roll = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
            low = 0.46F * k;
            head = 26 * k;
            fore = -72 * k;
            hind = 72 * k;
            puff = 0.05F * sin(age * 0.06F) * k;
         }
         case Woolgather.BOUND -> {
            float sink = hold(t, 0, 10, Woolgather.SINKS - 2, Woolgather.SINKS + 1), air = hold(t, Woolgather.SINKS - 1, Woolgather.SINKS + 4, Woolgather.SINKS + 18, Woolgather.SINKS + 27), land = hold(t, Woolgather.SINKS + 24, Woolgather.SINKS + 27, Woolgather.SINKS + 30, Woolgather.SINKS + 44);
            low = 0.3F * sink + 0.26F * land;
            fore = 46 * sink - 74 * air - 40 * land;
            hind = -46 * sink + 74 * air + 40 * land;
            pitch = -10 * sink - 24 * air * (1 - ramp(t, Woolgather.SINKS + 6, Woolgather.SINKS + 24) * 2.1F);
            head = 14 * sink - 16 * air + 18 * land;
            puff = -0.1F * sink + 0.12F * air - 0.12F * land;
            run = 0;
         }
         case Woolgather.BUTT -> {
            float back = hold(t, 0, 9, 12, 15), on = hold(t, 13, 16, 25, 36);
            head = 44 * back + 40 * on;
            pitch = -7 * back + 8 * on;
            low = 0.12F * back;
            run = Math.max(on, back * 0.25F);
            w = t * 1.15F;
            puff = -0.05F * on;
         }
         case FloorMob.REEL, Nursed.OPEN -> {
            roll = 14 + 5 * sin(age * 0.4F);
            head = -22 + 8 * sin(age * 0.6F);
            low = 0.12F;
            fore = 14;
            hind = -14;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // counted
         float k = ramp(dying, 0, 0.5F), up = ramp(dying, 0.35F, 1);
         roll = 86 * k;
         low = 0.1F * k - 1.6F * up;
         puff = 0.5F * up;
         run = 0;
         for (int i = 0; i < 3; i++) {
            float left = 1 - up * (0.7F + 0.1F * i);
            p.size("wool" + i, left, left, left);
         }
      }
      stack.translate(0, 0.07F * run * Math.abs(sin(w)) - low, 0);
      p.turn("body", pitch + 7 * run * sin(w), 0, roll).turn("head", head - pitch * 0.6F, 0, 0).turn("tail", 0, 10 * sin(age * 0.2F), 0);
      for (int i = 0; i < 3; i++) {
         float k = 1 + puff + 0.03F * sin(age * 0.09F + i * 2.1F) + 0.05F * run * sin(w * 2 + i);
         p.size("wool" + i, k, k, k);
      }
      for (int d = 0; d < 2; d++) {
         float q = d * 0.7F;
         p.turn("fore" + SIDES[d], fore + 42 * run * sin(w + q) - pitch * 0.5F, 0, 0).turn("hind" + SIDES[d], hind - 42 * run * sin(w + q) - pitch * 0.5F, 0, 0);
         p.turn("ear" + SIDES[d], 0, 0, (d == 0 ? -1 : 1) * (8 + 14 * run * Math.abs(sin(w)) + 4 * sin(age * 0.11F + d)));
      }
   }

   private static void leadfoot(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float w = step * 6.2832F, bow = 6 + 2 * sin(age * 0.05F), turn = 0, head = 0, armL = 0, armR = 0, foreL = -8, foreR = -8, crouch = 0, legL, legR, sway = 0, up = 0;
      // he hauls each boot up and lets it fall
      float a = sin(w), b = -a;
      legL = (-34 * Math.max(0, a) + 16 * Math.max(0, -a)) * walk;
      legR = (-34 * Math.max(0, b) + 16 * Math.max(0, -b)) * walk;
      sway = 7 * a * walk;
      float line = 1, plumX = 5 * sin(age * 0.07F) + 16 * walk * sin(w), plumOut = 0, hide = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
            bow = 6 + 34 * k + 1.5F * sin(age * 0.05F);
            head = 26 * k;
            armL = armR = -30 * k;
         }
         case Leadfoot.STOMP -> {
            float lift = hold(t, 0, 14, 19, 22), down = hold(t, 20, 22, 34, 52);
            legR = -78 * lift;
            up = lift;
            bow = -12 * lift + 26 * down;
            crouch = 0.14F * down;
            armL = armR = -58 * lift + 16 * down;
            sway = -13 * lift;
            head = 12 * lift;
         }
         case Leadfoot.LINE -> {
            float swing = hold(t, 0, 5, 18, 21), out = hold(t, 20, 23, 28, 46);
            // round his head, then off along the lane
            armR = -150 * swing - 86 * out;
            foreR = -8 + 14 * out;
            turn = -18 * swing + 22 * out;
            bow = -4 * swing + 14 * out;
            plumX = 0;
            if (swing > 0) {
               p.turn("line", 84 * swing, t * 40, 0).turn("plummet", 84 * swing, t * 40, 0);
               line = 1 + 1.6F * swing;
            }
            plumOut = out;
         }
         case FloorMob.REEL, Nursed.OPEN -> {
            bow = -20 + 5 * sin(age * 0.45F);
            head = -18;
            armL = -50 + 20 * sin(age * 0.4F);
            armR = -50 - 20 * sin(age * 0.4F);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the sacking empties; the boots stay where they are
         float k = ramp(dying, 0, 0.8F);
         bow = 40 * k;
         head = 40 * k;
         legL = legR = 0;
         p.size("hips", 1 + 0.2F * k, 1 - 0.8F * k, 1 + 0.2F * k).move("hips", 0, -0.55F * k, 0);
         p.size("legL", 1, 1 - 0.05F * k, 1).size("legR", 1, 1 - 0.05F * k, 1);
         hide = dying > 0.6F ? 1 : 0;
      }
      stack.translate(0, -crouch, 0);
      p.turn("hips", 0, turn * 0.4F, sway * 0.4F).turn("chest", bow, turn * 0.6F, sway).turn("head", head - bow * 0.4F, -turn * 0.4F, -sway * 0.8F + 2 * sin(age * 0.06F));
      p.turn("legL", legL, 0, 0).turn("legR", legR, 0, 0).turn("bootL", -legL * 0.7F, 0, 0).turn("bootR", -legR * (up > 0 ? 0.55F : 0.7F), 0, 0);
      p.turn("armL", armL + 12 * walk * b, 0, 0).turn("armR", armR + 12 * walk * a, 0, 0).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      if (plumOut > 0) {
         float far = (float)Leadfoot.FAR * plumOut;
         // his arm points along the lane already: bow, arm and forearm are taken out again
         float level = -90 - armR - foreR - bow;
         p.turn("line", level, 0, 0).size("line", 1, Math.max(1, far / 0.35F), 1).turn("plummet", level, 0, 0).move("plummet", 0, -(far - 0.35F) * (float)Math.cos(Math.toRadians(level)), -(far - 0.35F) * (float)Math.sin(Math.toRadians(level)));
      } else {
         p.size("line", 1, line, 1).turn("line", plumX - armR * 0.0F, 0, 0).turn("plummet", plumX, 0, 0);
         if (line > 1) {
            p.size("plummet", 1, 1, 1);
         }
      }
      p.turn("coil", 6 * sin(age * 0.09F), 0, 0);
      if (hide > 0) {
         p.hide("line").hide("coil");
      }
   }

   private static void hushabye(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float dying) {
      float spin = age * 1.6F, tilt = 3 * sin(age * 0.05F), tiltZ = 3 * sin(age * 0.041F), fall = 0, swing = 9, face = 5 * sin(age * 0.06F), bob = 0.08F * sin(age * 0.08F), flat = 0;
      if (act == FloorMob.SLEEP) {
         spin = age * 0.25F;
         swing = 2;
         p.mode("star0", 1).mode("star1", 1).mode("star2", 1);
      } else if (act == Hushabye.STARS) {
         float k = hold(t, 0, 6, 40, 56);
         spin += 260 * ramp(t, 0, 50);
         swing = 9 + 34 * k;
         face = -16 * k;
         for (int i = 0; i < 3; i++) {
            // each star goes out on its string, and is lit again
            float gone = hold(t, 6 + i * 10, 8 + i * 10, 46, 56), s = 1 + 0.7F * hold(t, i * 10, 5 + i * 10, 6 + i * 10, 8 + i * 10) - 0.55F * gone;
            p.size("star" + i, s, 1, s);
            if (gone > 0.5F) {
               p.mode("star" + i, 1);
            }
         }
      } else if (act == Hushabye.DROP) {
         float up = hold(t, 0, 16, Hushabye.HANGS, Hushabye.HANGS + 4);
         fall = hold(t, Hushabye.HANGS, Hushabye.HANGS + 5, Hushabye.LANDS, Hushabye.LANDS + 3);
         flat = hold(t, Hushabye.LANDS - 1, Hushabye.LANDS + 3, Hushabye.LANDS + 36, Hushabye.LANDS + 50);
         spin = age * 1.6F + 500 * ramp(t, 0, Hushabye.HANGS) * (1 - flat);
         swing = 9 + 20 * up - 100 * fall + 50 * flat;
         tilt = 22 * flat + 4 * flat * sin(age * 0.5F);
         tiltZ = -13 * flat;
         face = -30 * up + 70 * flat;
      } else if (act == FloorMob.REEL || act == Nursed.OPEN) {
         tilt = 24 * sin(age * 0.3F);
         tiltZ = 18 * sin(age * 0.23F);
         swing = 40;
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.7F);
         spin = age * 1.6F * (1 - k);
         flat = Math.max(flat, k);
         tilt = 30 * k;
         bob = -0.9F * k;
         p.mode("star0", 1).mode("star1", 1).mode("star2", 1).size("canopy", 1, 1 - 0.4F * k, 1);
      }
      stack.translate(0, bob - 0.5F * flat, 0);
      p.turn("canopy", tilt, 0, tiltZ);
      // the canopy turns; the face does not
      float back = spin % 360;
      p.turn("canopy", 0, back, 0).turn("face", face - tilt, -back, -tiltZ);
      p.turn("key", 0, -3 * spin % 360, 0);
      for (int i = 0; i < 5; i++) {
         double q = Math.PI * 2 * (i + 0.5) / 5;
         float s = swing + 5 * sin(age * 0.12F + i * 1.7F);
         p.turn("star" + i, (float)(-Math.cos(q) * s), 0, (float)(Math.sin(q) * s));
      }
   }

   private static void nurse(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float glide = 0.1F + 0.05F * sin(age * 0.06F), bow = 5 * walk + 2 * sin(age * 0.05F), turn = 0, head = 0, tip = 0, armL = -8, armR = -8, armRz = 0, armLz = 0, foreL = -26, foreR = -30, pole = 24, poleY = 0, cradle = 7 * sin(age * 0.07F), wind = 1, open = 0, rise = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 14, 44);
            bow = 20 * k;
            head = 30 * k;
            rise = -0.34F * k;
            glide *= 1 - k;
            open = 0.2F * k;
            pole = 24 + 40 * k;
            wind = 1 + 3 * hold(t, 10, 22, 34, 50) * (act == FloorMob.WAKE ? 1 : 0);
            p.mode("moon", act == FloorMob.SLEEP || t < 16 ? 1 : 0);
         }
         case GateB5Nurse.SNUFF -> {
            float up = hold(t, 0, 12, 21, 24), down = hold(t, 22, 26, 42, 60);
            armR = -146 * up - 52 * down;
            foreR = -30 * (1 - up) - 6 * down;
            // the bell stays level over what it goes out for
            pole = -26 * up + 40 * down;
            bow = -12 * up + 26 * down;
            head = 10 * up;
            turn = 10 * up;
            rise = 0.12F * up - 0.1F * down;
         }
         case GateB5Nurse.ROCK -> {
            float back = hold(t, 0, 11, 14, 16), one = hold(t, 14, 17, 21, 28), two = hold(t, 29, 33, 40, 58), again = hold(t, 21, 27, 30, 32);
            turn = -52 * back + 58 * one + 62 * again - 54 * two;
            armL = -50 * Math.max(Math.max(back, one), Math.max(again, two));
            armLz = 34 * Math.max(one, again) + 18 * two;
            foreL = -40;
            cradle = 36 * (one + two) * sin(t * 0.7F);
            bow = 10 * (one + two);
            wind = 1 + 2 * (one + two);
         }
         case GateB5Nurse.QUILT -> {
            float up = hold(t, 0, 12, 18, 22), out = hold(t, 20, 24, 36, 56);
            armL = -120 * up - 74 * out;
            armR = -90 * up - 50 * out;
            foreL = -20;
            foreR = -14;
            bow = -14 * up + 30 * out;
            wind = 1 + 4 * up + 3 * out;
            open = 0.12F * out;
            // the lowest quilt goes, slides away along the ground, and is gathered in
            float far = (float)GateB5Nurse.quilt(t) * out;
            if (t > 20) {
               p.move("quilt2", 0, -0.5F * out, far * 0.62F).size("quilt2", 1.1F + 0.5F * out, Math.max(0.12F, 1 - 0.9F * out), 1 + 1.4F * out);
            }
         }
         case GateB5Nurse.DRIFT -> {
            float sink = hold(t, 0, 14, GateB5Nurse.LIFTS - 1, GateB5Nurse.LIFTS + 3), air = hold(t, GateB5Nurse.LIFTS, GateB5Nurse.LIFTS + 8, GateB5Nurse.LIFTS + 26, GateB5Nurse.LIFTS + 35), land = hold(t, GateB5Nurse.LIFTS + 32, GateB5Nurse.LIFTS + 36, GateB5Nurse.LIFTS + 44, GateB5Nurse.LIFTS + 64);
            rise = -0.4F * sink - 0.34F * land;
            open = 0.16F * sink + 0.4F * air + 0.3F * land;
            armL = -30 * air - 10 * land;
            armR = -30 * air - 10 * land;
            armRz = -62 * air;
            armLz = 62 * air;
            bow = 14 * sink + 6 * air + 22 * land;
            head = 12 * air;
            pole = 24 + 40 * air;
            wind = 1 + 5 * air;
         }
         case GateB5Nurse.COUNT -> {
            float k = hold(t, 0, 10, 40, 56), one = hold(t, 10, 13, 18, 24), two = hold(t, 24, 27, 34, 40);
            armR = -8 - 62 * k;
            armRz = -30 * one + 20 * two;
            foreR = -30 + 20 * k;
            pole = 24 + 30 * k;
            head = 8 * (one + two);
            turn = -20 * one + 22 * two;
            cradle = 22 * k * sin(t * 0.35F);
         }
         case FloorMob.REEL, GateB5Nurse.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 6);
            bow = 30 * k + 4 * sin(age * 0.35F);
            head = 24 * k;
            rise = -0.3F * k;
            open = 0.22F * k;
            armL = 14 * k;
            armR = 14 * k;
            pole = 60 * k;
            tip = 6 * k * sin(age * 0.3F);
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 10, 18, 26), up = hold(t, 20, 28, 40, 50);
            bow = 34 * down - 16 * up;
            head = 30 * down - 24 * up;
            armL = -10 * down - 40 * up;
            armR = -10 * down - 40 * up;
            armRz = -80 * up;
            armLz = 80 * up;
            rise = -0.3F * down + 0.5F * up;
            open = 0.35F * up;
            wind = 1 + 8 * up;
            p.mode("moon", t > 6 && t < 22 ? 2 : 0);
         }
         default -> {
         }
      }
      if (dying > 0) {
         // her light goes first; then the quilts settle, and nobody was in them
         float k = ramp(dying, 0.12F, 0.75F), l = ramp(dying, 0.5F, 1);
         p.mode("moon", dying > 0.18F ? 2 : (int)(age / 2) % 2);
         rise = -1.3F * k;
         open = 0.3F * k;
         bow = 30 * k;
         head = 50 * k;
         armL = armR = 30 * k;
         pole = 60 * k;
         glide = 0;
         for (int i = 0; i < 3; i++) {
            p.size("quilt" + i, 1 + 0.16F * k, 1 - 0.62F * k, 1 + 0.16F * k);
         }
         p.size("apron", 1, 1 - 0.6F * k, 1 + 0.2F * k).size("skirt", 1, 1 - 0.3F * l, 1);
         walk = 0;
      }
      stack.translate(0, Math.max(glide + rise, -1.9F), 0);
      float lean = 10 * walk;
      p.turn("skirt", lean * 0.4F, turn * 0.3F, tip).turn("chest", bow, turn * 0.7F, tip).turn("head", head - bow * 0.5F, -turn * 0.6F, 3 * sin(age * 0.043F));
      p.turn("armL", armL, 0, armLz).turn("armR", armR, 0, armRz).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("snuffer", pole - armR - foreR - bow, poleY, -armRz).turn("cradle", -armL - foreL - bow + cradle, 0, -armLz);
      for (int i = 0; i < 3; i++) {
         float sw = (2.2F * wind + 5 * walk) * sin(age * 0.07F - i * 0.9F), k = 1 + open * (0.6F + 0.3F * i) + 0.015F * wind * sin(age * 0.05F + i);
         p.turn("quilt" + i, sw + lean * 0.5F * (i + 1), 0, (1.6F * wind) * sin(age * 0.053F + i * 1.3F)).size("quilt" + i, k, 1 - open * 0.3F, k);
      }
      p.turn("apron", -3 - 16 * open - 5 * walk + 2 * wind * sin(age * 0.07F), 0, 0);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "ropes" -> {
            for (int i = 0; i < 8; i++) {
               float gone = state == 0 ? 0 : since - i * GateB5.APART;
               if (gone > 0) {
                  // it whips back to its post, and lies
                  float k = ramp(gone, 0, 9), left = 1 - 0.9F * k;
                  p.size("r" + i, left, left * (1 - 0.6F * ramp(gone, 8, 20)), left).turn("r" + i, 26 * hold(gone, 1, 5, 7, 16) * sin(gone * 0.9F), 40 * k, 0);
               } else {
                  // it pulls, and they hum
                  p.turn("r" + i, 0.22F * sin(age * 0.9F + i * 2) * Math.max(0, sin(age * 0.035F + i * 2.4F)), 0.12F * sin(age * 0.7F + i), 0);
               }
            }
         }
         case "foundling" -> foundling(p, stack, state, since);
         case "stone" -> {
            float k = Math.min(1, since / 34.0F);
            p.size("bits", k < 1 ? 0.01F : 1, k < 1 ? 0.01F : 1, k < 1 ? 0.01F : 1);
            if (k < 1) {
               // everything here falls slowly at first
               p.move("rock", 0, 26 * (1 - k * k), 0).move("tail", 0, 26 * (1 - k * k), 0).turn("rock", since * 5, since * 7, 0).hide("ring");
            } else {
               p.hide("tail").move("rock", 0, -0.22F + 0.05F * sin(age * 0.07F), 0).turn("rock", 0, 170 + 238, 0).turn("ring", 9 * sin(age * 0.05F), age * 2.2F, 0);
               float g = 1 + 0.06F * sin(age * 0.12F);
               p.size("ring", g, 1, g);
            }
         }
         case "flung" -> {
            float up = (float)Math.toRadians(state - 100), far = since * (float)GateB5Hour.FLIES;
            float y = (float)Math.sin(up) * far, z = (float)Math.cos(up) * far;
            p.move("rock", 0, y, z).turn("rock", since * 31, 0, since * 12).move("tail", 0, y, z).turn("tail", -(state - 100), 0, 0);
            float k = ramp(since, 0, 5);
            p.size("tail", 1, 1, 0.1F + 0.9F * k);
         }
         case "shaft" -> shaft(p, age, state, since);
         case "full" -> {
            int all = state == 0 ? GateB5Hour.CLOSES : GateB5Hour.CLOSES_AGAIN;
            float k = Math.clamp(since / all, 0, 1), ring = Math.max(0.01F, 1 - k);
            p.size("ring", ring, 1, ring);
            if (since > all) {
               p.hide("ring");
            }
            for (int i = 0; i < 4; i++) {
               // the dust lights up, faster and faster, all of it at the end, and that jumps
               float lit = ramp(since, i * all * 0.12F, all * 0.5F + i * all * 0.12F) * (0.55F + 0.45F * sin(since * (0.3F + 0.5F * k) + i * 1.6F)), flash = hold(since, all - 2, all, all + 3, all + 18);
               float s = Math.max(lit * (1 - ramp(since, all, all + 4)), flash);
               p.size("d" + i, 1, Math.max(0.02F, s + 22 * flash), 1);
               if (s < 0.03F) {
                  p.hide("d" + i);
               }
            }
         }
         case "little" -> {
            float left = Math.clamp(state / 20.0F, 0, 1), beat = 1 + 0.04F * sin(age * 0.1F);
            p.move("moon", 0, 0.25F + 0.06F * sin(age * 0.06F) - 0.35F * (1 - left), 0).turn("moon", 0, age * 0.7F, 0);
            p.size("glow", (0.5F + 0.6F * left) * beat, (0.5F + 0.6F * left) * beat, (0.5F + 0.6F * left) * beat).turn("glow", 0, -age * 0.9F, 0).move("glow", 0, 0.25F, 0);
            if (left < 0.25F) {
               p.mode("moon", (int)(age / 5) % 3 == 0 ? 1 : 0).hide("glow");
            }
         }
         case "jar" -> {
            float f = 1 + 0.12F * sin(age * 0.5F);
            float k = state == 0 ? 0.6F : 0.6F + 0.8F * ramp(since, 0, 20);
            p.size("flame", k, k * f, k).turn("flame", 4 * sin(age * 0.17F), 0, 5 * sin(age * 0.23F));
         }
         case "adrift" -> {
            for (int i = 0; i < 16; i++) {
               float bob = 0.5F * sin(age * 0.018F + i * 1.9F), down = state == 0 ? 0 : ramp(since, 30, 130);
               p.move("a" + i, 0.25F * sin(age * 0.011F + i), bob * (1 - down) - drop(i) * down * down, 0.25F * sin(age * 0.013F + i * 2)).turn("a" + i, (16 * sin(age * 0.012F + i) + 8 * i) * (1 - down), age * 0.3F * (i % 2 == 0 ? 1 : -1) * (1 - down) + i * 40, 14 * sin(age * 0.015F + i * 3) * (1 - down));
            }
         }
         default -> {
         }
      }
   }

   /** How far this thing hangs over the ground it left. */
   private static float drop(int i) {
      return (float)com.sololeveling.GateB5Look.adrift(i);
   }

   private static void shaft(DeepArt.Pose p, float age, int state, float since) {
      float line = 1, beam, foot = 1, flare;
      if (state == 2) {
         // the Lord comes: no warning, only light
         line = foot = 0;
         beam = 3.4F * hold(since, 0, 26, 52, 86);
         flare = 1.6F * hold(since, 20, 34, 48, 80);
      } else {
         int at = GateB5Hour.LINE;
         line = since < at ? 1 + 0.5F * Math.abs(sin(since * 0.4F)) : 0;
         foot = since < at ? 1.9F - 0.9F * ramp(since, 0, 16) : 0;
         beam = 1.25F * hold(since, at - 1, at + 1, at + 6, at + GateB5Hour.LIT + 4);
         flare = hold(since, at, at + 3, at + 5, at + GateB5Hour.LIT + 4);
      }
      if (line <= 0) {
         p.hide("line");
      } else {
         p.size("line", line, 1, line);
      }
      if (foot <= 0) {
         p.hide("foot");
      } else {
         p.size("foot", foot, 1, foot).turn("foot", 0, age * 3, 0);
      }
      if (beam < 0.02F) {
         p.hide("beam");
      } else {
         p.size("beam", beam, 1, beam).turn("beam", 0, age * 9, 0);
      }
      if (flare < 0.02F) {
         p.hide("flare");
      } else {
         p.size("flare", flare, flare, flare).turn("flare", 0, -age * 5, 0);
      }
   }

   /** Up, and north, and to its place: it is the size of what is missing there when it comes. */
   private static void foundling(DeepArt.Pose p, PoseStack stack, int state, float since) {
      if (state == 0) {
         return;
      }
      float k = (float)GateB5.way(GateB5.FREE + since), stir = hold(since, 0, 6, 10, 18);
      double a = Math.toRadians(HIGH + BITE_Y), far = 420 * k;
      // to the right of the moon's middle as one looks north: east
      double side = Math.tan(Math.toRadians(BITE_X)) * far;
      p.move("moon", (float)side, 0.9F * stir + 0.05F * sin(since * 0.9F) * stir + (float)(Math.sin(a) * far), (float)(-Math.cos(a) * far));
      p.turn("moon", 0, 8 * stir + 40 * k, 14 * k);
      float s = 1 + 0.9F * k;
      p.size("moon", s, s, s);
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static float since(int mood, float over) {
      return mood() == mood ? ramp(moodSince(), 0, over) : 0;
   }

   /** How bright the moonlight is: 0 as at first, 1 at Full Moon. */
   private static float shine() {
      return switch (mood()) {
         case GateB5.FULL -> 0.25F + 0.75F * ramp(moodSince(), 0, 58);
         case GateB5.BRIGHT -> 0.3F;
         case GateB5.LATE -> -0.18F * ramp(moodSince(), 0, 200);
         case GateB5.HELD -> 0.3F - 0.15F * ramp(moodSince(), 0, 40);
         case GateB5.GOES -> 0.15F + 0.8F * hold(moodSince(), 0, 3, 8, 40);
         case GateB5.HOME -> 0.35F + 0.4F * hold(moodSince(), 0, 4, 10, 40);
         default -> 0;
      };
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      float bright = Math.max(0, shine()), late = since(GateB5.LATE, 400);
      int low = red ? 0x2A1830 : 0x1C2C50, horizon = red ? 0x5A3450 : 0x46608E, over = red ? 0x3A2244 : 0x263C6C, top = red ? 0x160C20 : 0x0C1530;
      sky.dome(0x0A1020, low, GateSky.mix(horizon, 0x7C98C8, bright * 0.6), GateSky.mix(over, 0x4C6CA4, bright * 0.5), GateSky.mix(top, 0x24386A, bright * 0.5));
      sky.stars(1100, late > 0 ? GateSky.mix(0xD0E4ECFF, 0x20E4ECFF, late) : 0xD0E4ECFF, 0.34);
      // a road of stars
      sky.curtain(20, 160, 8, 74, 0x283C5C9C, 5, 0.05, 4);
      moon(sky, red, bright);
      if (late > 0) {
         sky.bank(-2, 26, 12, GateSky.mix(0x001A2440, 0xB81A2440, late), 0.5, 7);
      }
      // hills behind hills
      sky.bank(-40, 5.5, 5, red ? 0xFF33223E : 0xFF2C4068, 0, 5);
      sky.bank(-40, 2.6, 4, red ? 0xFF271A30 : 0xFF1F3052, 0, 11);
      sky.bank(-30, 0.4, 1.6, red ? 0x704A3450 : 0x70607CA8, 0.12, 3);
   }

   /** The moon over the hills. What is missing in it is what is tied down here. */
   private static void moon(GateSky sky, boolean red, float bright) {
      boolean home = mood() == GateB5.HOME;
      int skin = red ? 0xFFF0C8C0 : 0xFFEAF0FC, sea = red ? 0x60B08890 : 0x60A0B0D0;
      sky.disc(180, HIGH, SIZE, skin, 22, (int)(0x50 + 0x50 * bright) << 24 | (red ? 0xD09098 : 0xA8C4F4));
      sky.disc(180, HIGH, SIZE - 0.5, GateSky.mix(skin, 0xFFFFFFFF, 0.4), 0.5, skin);
      sky.disc(177.2, HIGH + 2.4, 2.1, sea, 0.7, sea);
      sky.disc(181.6, HIGH + 1.0, 1.5, sea, 0.6, sea);
      sky.disc(177.0, HIGH - 1.8, 1.3, sea, 0.5, sea);
      sky.disc(180.2, HIGH + 4.6, 0.9, sea, 0.4, sea);
      sky.disc(178.9, HIGH - 4.2, 0.7, sea, 0.3, sea);
      if (!home) {
         // the bite: night, and a pale edge where it broke
         int dark = GateSky.mix(red ? 0xFF5E3C5C : 0xFF556E9E, 0xFF8AA4D4, bright * 0.5);
         sky.disc(180 + BITE_X / Math.cos(Math.toRadians(HIGH)), HIGH + BITE_Y, BITE, dark, 0.25, dark);
         sky.disc(180 + (BITE_X - 2.3) / Math.cos(Math.toRadians(HIGH)), HIGH + BITE_Y - 0.4, 1.3, dark, 0.2, dark);
         sky.disc(180 + (BITE_X + 0.2) / Math.cos(Math.toRadians(HIGH)), HIGH + BITE_Y + 2.3, 1.2, dark, 0.2, dark);
      }
   }

   @Override
   int fog() {
      return GateSky.mix(red() ? 0x5A3450 : 0x46608E, 0x7C98C8, Math.max(0, shine()) * 0.6) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return mood() >= GateB5.GOES ? 460 : 60;
   }

   @Override
   float fogFar() {
      return mood() >= GateB5.GOES ? 900 : 260;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() < GateB5.HELD ? 0.66F : 1, more = 1 + 0.42F * shine();
      float r = (red() ? 0.56F : 0.42F) + 0.60F * lit, g = 0.50F + 0.50F * lit, b = 0.74F + 0.26F * lit;
      colours.set(r * dim * more, g * dim * more, b * dim * more);
   }
}
