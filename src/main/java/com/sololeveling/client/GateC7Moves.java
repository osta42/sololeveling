package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateC7Crumb;
import com.sololeveling.GateC7Folk.Corkscrew;
import com.sololeveling.GateC7Folk.Nibbler;
import com.sololeveling.GateC7Folk.Straw;
import com.sololeveling.GateC7Folk.Thimble;
import com.sololeveling.GateC7Folk.Underling;
import com.sololeveling.GateC7Rat;

/**
 * How those who live on the Giant's Table move. Forward is +z; a hanging arm goes forward with a negative first turn; the
 * arm called R goes out with a positive third.
 */
final class GateC7Moves {
   private static final float ROUND = 6.2832F;

   private GateC7Moves() {
   }

   private static float ramp(float t, float from, float to) {
      return DeepArt.ramp(t, from, to);
   }

   private static float hold(float t, float a, float b, float c, float d) {
      return DeepArt.hold(t, a, b, c, d);
   }

   private static float sin(float t) {
      return (float)Math.sin(t);
   }

   private static void all(DeepArt.Pose p, String bone, float size) {
      float s = Math.max(0.001F, size);
      p.size(bone, s, s, s);
   }

   static void pose(FloorMob mob, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean bold = mob.flag(GateC7Rat.BOLD);
      p.hide(bold ? "eye" : "eyer");
      float seed = mob.getId() * 1.7F;
      switch (shape) {
         case "nibbler" -> nibbler(p, act, t, age + seed, walk, step, dying);
         case "thimble" -> thimble(p, act, t, age + seed, walk, step, dying);
         case "straw" -> straw(p, act, t, age + seed, walk, step, dying);
         case "underling" -> underling(p, act, t, age + seed, walk, step, dying, mob.form() == 2, mob.flag(Underling.HOLE));
         case "corkscrew" -> corkscrew(p, act, t, age, walk, step, dying, mob.flag(Corkscrew.SPINS), mob.flag(Corkscrew.STUCK), mob.flag(Corkscrew.RUNS));
         case "crumb" -> crumb(p, mob, act, t, age, walk, step, dying, bold);
         default -> {
         }
      }
   }

   /** Ears that turn by themselves, and lie back when it means to bite. */
   private static void ears(DeepArt.Pose p, float age, float back) {
      float flick = Math.max(0, sin(age * 0.11F) - 0.93F) * 14;
      p.turn("earL", -back + 16 * flick, 6 * sin(age * 0.05F), 0).turn("earR", -back, 6 * sin(age * 0.043F + 1), 0);
   }

   private static void tail(DeepArt.Pose p, float age, float lift, float swing) {
      for (int i = 0; i < 3; i++) {
         p.turn("tail" + i, lift * (i == 0 ? 1 : 0.4F), swing * sin(age * 0.09F - i * 0.9F), 0);
      }
   }

   // ---------------------------------------------------------------- the Nibbler

   private static void nibbler(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float run = sin(step * ROUND) * walk, back = 0, body = 0, up = 0, head = 3 * sin(age * 0.07F), jaw = 0;
      float fore = 0, hind = 0;
      up = 0.06F * Math.abs(run);
      body = 7 * run;
      switch (act) {
         case FloorMob.SLEEP -> {
            // it eats
            jaw = 9 + 9 * sin(age * 0.9F);
            head = 14 + 3 * sin(age * 0.45F);
            body = -10;
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 3, 9, 14);
            body = -34 * k;
            head = 20 * k;
            fore = -30 * k;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            body = -26 * k;
            p.turn("root", 0, 0, 24 * k * sin(t * 0.5F));
         }
         case Nibbler.NIP -> {
            // up on its hind feet, teeth shown, and down
            float k = hold(t, 0, 8, 10, 12);
            body = -46 * k + 16 * hold(t, 10, 12, 14, 19);
            head = 30 * k - 10 * hold(t, 10, 12, 14, 19);
            jaw = 34 * hold(t, 2, 8, 11, 12.5F);
            fore = -40 * k;
            back = 40 * hold(t, 0, 6, 13, 19);
         }
         case Nibbler.JUMP -> {
            float k = hold(t, 0, 10, 14, 17), fly = hold(t, 15, 18, 23, 27);
            up = -0.07F * k;
            body = 5 * k + (t > 6 && t < 15 ? 4 * sin(t * 2.4F) : 0) - 24 * hold(t, 15, 17, 18, 24) + 14 * ramp(t, 20, 26);
            fore = -70 * fly;
            hind = 66 * fly;
            jaw = 36 * fly;
            back = 46 * hold(t, 0, 6, 26, 28);
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40);
            body = -30 * k;
            head = 40 * k;
            fore = -112 * k;
            up = 0.015F * sin(t * 2.6F) * k;
            back = 50 * k;
         }
         case GateC7Rat.OPEN -> {
            // over on its back, all four in the air
            float k = ramp(t, 0, 5);
            p.turn("root", 0, 0, 172 * k).move("root", 0, 0.42F * k, 0);
            fore = 26 * sin(t * 0.9F) * k;
            hind = -26 * sin(t * 0.9F + 1) * k;
            head = -14 * k;
         }
         default -> {
         }
      }
      p.turn("body", body, 0, 0).move("body", 0, up, 0).turn("head", head - body * 0.6F, 5 * sin(age * 0.05F), 0).turn("jaw", jaw, 0, 0);
      p.turn("foreL", fore + 46 * run, 0, 0).turn("foreR", fore + 38 * run, 0, 0).turn("hindL", hind - 46 * run - body * 0.8F, 0, 0).turn("hindR", hind - 38 * run - body * 0.8F, 0, 0);
      ears(p, age, back);
      tail(p, age + step * 6, -8, 16);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.25F), s = 1 - ramp(dying, 0.7F, 1);
         p.turn("root", 0, 0, 96 * k).move("root", 0, 0.2F * k, 0);
         p.move("crumb", 0.2F * ramp(dying, 0.1F, 0.4F), 0, 0.8F * ramp(dying, 0.1F, 0.5F));
         all(p, "body", s);
      }
   }

   // ---------------------------------------------------------------- the Thimble

   private static void thimble(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * ROUND) * walk, bob = Math.abs(leg), lean = 4 * walk, turn = 0, armL = 0, armLy = 0, armR = 0, foreR = 0, pike = 0, head = 3 * sin(age * 0.05F), down = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            armL = 26;
            armR = 12;
            pike = -58;
            head = 16 + 2 * sin(age * 0.06F);
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 14);
            armL = 26 * k;
            pike = -58 * k;
            down = 0.08F * hold(t, 10, 13, 14, 18);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -24 * k;
            armL = 50 * k;
            armR = -60 * k;
         }
         case Thimble.PIN -> {
            float pull = hold(t, 0, 10, 12.5F, 14), out = hold(t, 12.5F, 14, 17, 24);
            armR = 62 * pull - 74 * out;
            foreR = -56 * pull + 34 * out;
            pike = -4 * pull + 40 * out;
            turn = 26 * pull - 30 * out;
            armL = 14 * out;
            lean = -6 * pull + 14 * out;
            down = 0.06F * out;
         }
         case Thimble.BUTTON -> {
            float pull = hold(t, 0, 12, 14, 16), out = hold(t, 14, 16, 20, 28);
            bob += 0.8F * (hold(t, 1, 3, 4, 5) + hold(t, 7, 9, 10, 11));
            armL = 22 * pull - 52 * out;
            armLy = 34 * pull - 18 * out;
            turn = -28 * pull + 32 * out;
            lean = -10 * pull + 20 * out;
            down = 0.1F * out;
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40);
            lean = 16 * k;
            armL = 40 * k;
            armR = -150 * k;
            foreR = -30 * k;
            pike = 100 * k;
            head = 24 * k + 2 * sin(t * 2.2F) * k;
            down = 0.1F * k;
         }
         case GateC7Rat.OPEN -> {
            float k = ramp(t, 0, 5);
            lean = (-18 + 9 * sin(t * 0.3F)) * k;
            turn = 14 * sin(t * 0.23F) * k;
            armL = 62 * k;
            armLy = 30 * k;
            armR = 34 * k;
            head = 16 * sin(t * 0.3F + 1) * k;
            p.turn("helm", 0, 40 * k, 6 * sin(t * 0.3F));
         }
         default -> {
         }
      }
      p.move("hips", 0, 0.05F * bob - down, 0).turn("hips", lean * 0.4F, 0, 3 * leg).turn("torso", lean * 0.6F, turn, 0).turn("head", head - lean * 0.5F, -turn * 0.7F, 0);
      p.turn("legL", 42 * leg - lean * 0.4F, 0, 0).turn("legR", -42 * leg - lean * 0.4F, 0, 0);
      p.turn("armL", armL + 5 * leg, armLy, 0).turn("armR", armR - 8 * leg, 0, 0).turn("foreR", foreR, 0, 0).turn("pike", pike, 0, 0);
      tail(p, age, 0, 9);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.35F);
         p.turn("root", -88 * k, 0, 0).move("root", 0, 0.12F * k, 0);
         p.move("helm", 0, 0.6F * hold(dying, 0.1F, 0.3F, 0.32F, 0.55F), 0).turn("helm", 0, 400 * ramp(dying, 0.1F, 0.7F), 0);
         all(p, "hips", 1 - ramp(dying, 0.75F, 1));
      }
   }

   // ---------------------------------------------------------------- the Straw

   private static void straw(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * ROUND) * walk, cheek = 1, lean = 5 * walk, pipe = 34, head = 0, arm = 22, bob = Math.abs(leg) * 0.05F, back = 0, turn = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            pipe = 62;
            head = 12 + 2 * sin(age * 0.05F);
         }
         case FloorMob.WAKE -> pipe = 62 - 28 * ramp(t, 3, 12);
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -24 * k;
            pipe = 34 - 80 * k;
            head = -16 * k;
         }
         case Straw.PEA -> {
            float k = hold(t, 0, 5, 18, 22), puff = hold(t, 2, 12, 13, 14.5F);
            pipe = 34 - 34 * k;
            arm = 22 - 22 * k;
            cheek = 1 + 0.9F * puff;
            lean = -9 * puff + 9 * hold(t, 13, 14.5F, 16, 21);
            head = -4 * puff;
         }
         case Straw.PODFUL -> {
            float k = hold(t, 0, 6, 33, 40), puff = hold(t, 2, 22, 23, 31);
            pipe = 34 - 44 * k;
            arm = 22 - 28 * k;
            cheek = 1 + 1.5F * puff;
            lean = -15 * puff + 10 * hold(t, 23, 24, 31, 38);
            turn = t < 24 ? 0 : -14 + 14 * Math.min(2, (int)((t - 24) / 3));
            turn *= k;
            bob += 0.01F * sin(t * 3) * puff;
         }
         case Straw.HOP -> {
            float k = hold(t, 0, 2, 8, 13);
            lean = 22 * k;
            leg = 0.9F * k;
            pipe = -40 * k;
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40);
            lean = 22 * k;
            head = 30 * k;
            pipe = 34 + 36 * k;
            arm = 22 - 130 * k;
            back = 50 * k;
         }
         case GateC7Rat.OPEN -> {
            float k = ramp(t, 0, 5);
            lean = (-16 + 8 * sin(t * 0.35F)) * k;
            pipe = 34 + 30 * k;
            head = 14 * sin(t * 0.3F) * k;
         }
         default -> {
         }
      }
      p.move("hips", 0, bob, 0).turn("torso", lean, turn, 0).turn("head", head - lean * 0.6F, 4 * sin(age * 0.05F), 0);
      p.turn("legL", 50 * leg, 0, 0).turn("legR", -50 * leg, 0, 0);
      p.turn("pipe", pipe, 0, 0).turn("armL", arm, 0, 0).turn("armR", arm, 0, 0);
      p.size("cheekL", cheek, cheek, cheek).size("cheekR", cheek, cheek, cheek);
      p.turn("pod", 4 * leg, 0, 3 * sin(age * 0.06F));
      ears(p, age, back);
      tail(p, age, 0, 12);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.3F);
         p.turn("root", 84 * k, 0, 20 * k).move("root", 0, 0.12F * k, 0);
         all(p, "hips", 1 - ramp(dying, 0.72F, 1));
      }
   }

   // ---------------------------------------------------------------- the Underling

   private static void underling(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean under, boolean hole) {
      float leg = sin(step * ROUND) * walk;
      p.turn("crease", 0, 9 * sin(age * 0.7F) * walk, 0);
      if (under) {
         p.hide("up").hide("hole");
         float swell = act == Underling.UP ? 1 + 0.5F * ramp(t, 0, 18) + 0.08F * sin(t * 2.4F) : 1 + 0.05F * sin(age * 0.25F), high = act == Underling.UP ? 0.45F + 1.1F * ramp(t, 4, 21) : 1;
         p.size("lump", swell, high * (1 + 0.12F * Math.abs(leg)), swell);
         p.turn("lump", 0, 0, 3 * leg);
         if (walk < 0.05F) {
            p.size("crease", 1, 0.3F, 0.2F);
         }
         if (dying > 0) {
            p.size("lump", 1 + 0.3F * dying, Math.max(0.03F, 1 - ramp(dying, 0, 0.6F)), 1 + 0.3F * dying);
         }
         return;
      }
      p.hide("lump");
      if (hole) {
         p.hide("legL").hide("legR").hide("tail0");
      } else {
         p.hide("hole");
      }
      float rise = 0, bend = 14, neck = -16, arm = 6 * sin(age * 0.05F), open = 0, reach = 0;
      if (hole) {
         float out = act == Underling.UP ? ramp(t, 21, 24.5F) : 1;
         rise = -0.5F - 1.5F * (1 - out);
         p.size("hole", 0.4F + 0.6F * out, 0.4F + 0.6F * out, 0.4F + 0.6F * out);
         bend = 12 - 34 * (act == Underling.UP ? hold(t, 21, 24, 25, 30) : 0);
         reach = act == Underling.UP ? -140 * hold(t, 21, 23, 25, 32) : 0;
      }
      switch (act) {
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bend = 14 - 44 * k;
            reach = -50 * k;
         }
         case Underling.BITE -> {
            float pull = hold(t, 0, 9, 11, 13), out = hold(t, 11, 13, 15, 21);
            bend = 14 - 30 * pull + 34 * out;
            neck = -16 - 14 * pull + 4 * out;
            reach = -96 * pull - 62 * out;
            open = 26 * hold(t, 2, 9, 11.5F, 13);
         }
         case Underling.DOWN -> {
            float k = ramp(t, 2, 15);
            rise = (hole ? -0.5F : 0) - 1.7F * k;
            reach = -150 * k;
            p.size("hole", 1, 1, 1);
         }
         case GateC7Rat.OPEN -> {
            // it blinks at the light, and its veil has slipped
            float k = ramp(t, 0, 4);
            bend += (8 + 7 * sin(t * 0.25F)) * k;
            neck += 14 * sin(t * 0.2F) * k;
            reach = -20 * k;
            p.turn("veil", 0, 0, 16 * k);
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40);
            bend = 14 + 26 * k;
            reach = -140 * k;
            neck = 20 * k;
         }
         default -> {
         }
      }
      p.move("up", 0, rise + 0.03F * Math.abs(leg), 0);
      p.turn("low", bend * 0.3F, 0, 0).turn("mid", bend * 0.4F, 0, 3 * sin(age * 0.045F)).turn("top", bend * 0.5F, 6 * leg, 0).turn("head", neck + open * 0.4F, 5 * sin(age * 0.06F), 4 * sin(age * 0.04F));
      p.turn("armL", reach + arm + 24 * leg, 0, -6).turn("armR", reach - arm - 24 * leg, 0, 6).turn("foreL", -14, 0, 0).turn("foreR", -14, 0, 0);
      if (!hole) {
         p.turn("legL", 40 * leg - bend * 0.3F, 0, 0).turn("legR", -40 * leg - bend * 0.3F, 0, 0);
      }
      p.turn("veil", 5 * walk + 2 * sin(age * 0.07F), 0, act == GateC7Rat.OPEN ? 16 : 0);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.5F);
         p.turn("low", 20 * k, 0, 0).turn("mid", 40 * k, 0, 10 * k).turn("top", 50 * k, 0, 0).move("up", 0, rise - 1.6F * ramp(dying, 0.35F, 1), 0);
      }
   }

   // ---------------------------------------------------------------- the Corkscrew

   private static void corkscrew(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean spins, boolean stuck, boolean runs) {
      float leg = sin(step * ROUND) * walk, bob = Math.abs(leg) * 0.07F, lean = 5 * walk, turn = 0, armR = 0, foreR = 0, lance = 0, armL = 0, foreL = 0, head = 3 * sin(age * 0.04F), cape = 8 + 24 * walk + 3 * sin(age * 0.09F), legs = 0, down = 0;
      p.turn("screw", 0, 0, spins ? age * 41 : 0);
      switch (act) {
         case FloorMob.SLEEP -> {
            head = 18;
            lance = -46;
            armR = 14;
         }
         case FloorMob.WAKE -> {
            float k = ramp(t, 6, 20);
            head = 18 * (1 - k);
            lance = -46 * (1 - k) - 34 * hold(t, 16, 22, 28, 34);
            armR = 14 * (1 - k) - 60 * hold(t, 16, 22, 28, 34);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -20 * k;
            armR = 30 * k;
            armL = -60 * k;
         }
         case Corkscrew.JAB -> {
            float a = hold(t, 0, 10, 12.5F, 14), b = hold(t, 12.5F, 14, 16, 20), c = hold(t, 18, 27, 30.5F, 32), d = hold(t, 30.5F, 32, 35, 42);
            armR = 58 * (a + c) - 60 * (b + d);
            foreR = -48 * (a + c) + 26 * (b + d);
            lance = -8 * (a + c) + 34 * (b + d);
            turn = 26 * (a + c) - 26 * (b + d);
            lean = -8 * (a + c) + 18 * (b + d);
            armL = 40 * (b + d);
         }
         case Corkscrew.DRILL -> {
            // couched, one foot scraping
            float k = ramp(t, 0, 10);
            lean = 26 * k + (runs ? 8 : 0);
            head = -20 * k;
            armR = 12 * k;
            foreR = -14 * k;
            lance = -lean + 8 * k;
            armL = 46 * k;
            cape = 14 + (runs ? 58 + 6 * sin(age) : 0);
            down = 0.16F * k;
            if (!runs) {
               legs = 26 * k;
               leg = 0.5F * sin(t * 0.8F) * k;
            } else {
               leg = sin(age * 1.5F);
               bob = 0.06F;
            }
         }
         case Corkscrew.BOTTLE -> {
            float squat = hold(t, 0, 10, 12, 15), air = hold(t, 14, 18, 40, 41), over = ramp(t, 15, 23);
            down = 0.34F * squat;
            lean = 16 * squat + 58 * over;
            armR = -30 * squat + 10 * over;
            lance = 26 * over;
            head = -10 * squat;
            legs = 40 * squat + 30 * air;
            cape = 8 + 60 * air;
            armL = 60 * air;
         }
         case GateC7Rat.OPEN -> {
            float k = ramp(t, 0, 4);
            if (stuck) {
               // it hauls at its lance with both hands
               float pull = sin(t * 0.42F);
               lean = (38 - 14 * pull) * k;
               armR = (-22 + 12 * pull) * k;
               armL = (-34 + 12 * pull) * k;
               foreL = -30 * k;
               lance = 34 * k - lean * 0.2F;
               head = -12 * k;
               legs = 20 * k;
               down = 0.2F * k;
            } else {
               turn = t < 24 ? 900 * ramp(t, 0, 24) : 0;
               lean = (12 * sin(t * 0.28F)) * k;
               head = 16 * sin(t * 0.33F) * k;
               lance = 30 * k;
               armL = 40 * k;
            }
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40);
            armL = -118 * k;
            foreL = -34 * k;
            lean = 8 * k;
            head = 14 * k;
            lance = 24 * k;
         }
         default -> {
         }
      }
      p.move("hips", 0, bob - down, 0).turn("hips", lean * 0.45F, 0, 3 * leg).turn("torso", lean * 0.55F, turn, 0).turn("head", head - lean * 0.3F, turn > 60 ? 0 : -turn * 0.7F, 0);
      p.turn("legL", 38 * leg - legs - lean * 0.45F, 0, 0).turn("legR", -38 * leg - legs * 0.6F - lean * 0.45F, 0, 0);
      p.turn("shinL", legs * 1.4F + 26 * Math.max(0, -leg), 0, 0).turn("shinR", legs + 26 * Math.max(0, leg), 0, 0);
      p.turn("armR", armR - 8 * leg, 0, 0).turn("foreR", foreR, 0, 0).turn("lance", lance, 0, 0).turn("armL", armL + 22 * leg, 0, 0).turn("foreL", foreL, 0, 0).turn("cape", cape, 0, 0);
      p.turn("tail", 0, 12 * sin(age * 0.08F), 0);
      if (dying > 0) {
         // to its knees, and over; the shell goes last
         float k = ramp(dying, 0, 0.3F), l = ramp(dying, 0.35F, 0.6F);
         p.move("hips", 0, -0.55F * k, 0).turn("legL", 80 * k, 0, 0).turn("legR", 80 * k, 0, 0).turn("root", 82 * l, 0, 0).move("root", 0, 0.3F * l, 0);
         all(p, "hips", 1 - ramp(dying, 0.82F, 1));
      }
   }

   // ---------------------------------------------------------------- Crumb

   private static void crumb(DeepArt.Pose p, FloorMob mob, int act, float t, float age, float walk, float step, float dying, boolean bold) {
      boolean on4 = mob.flag(GateC7Crumb.FOUR), runs = mob.flag(GateC7Crumb.RUNS), gone = mob.flag(GateC7Crumb.GONE);
      boolean turning = act == GateC7Crumb.TURN && mob.form() == 2;
      if (turning) {
         on4 = t > 20;
      }
      if (mob.flag(GateC7Crumb.NOFORK) || on4 && act != GateC7Crumb.SCURRY && act != GateC7Crumb.BITES) {
         p.hide("fork");
      }
      if (mob.flag(GateC7Crumb.NOKNOT)) {
         p.hide("knot");
      }
      // how far down he is on four feet
      float four = !on4 ? 0 : turning ? ramp(t, 20, 27) : act == GateC7Crumb.SCURRY || act == GateC7Crumb.BITES || act == GateC7Crumb.SCRUFF || act == GateC7Crumb.NIGHT ? mob.form() == 2 ? 1 : ramp(t, 0, 7) : 1;
      float leg = sin(step * ROUND) * walk, breath = sin(age * 0.07F), bob = Math.abs(leg) * 0.08F;
      float lean = 5 * walk, turn = 0, side = 0, head = 2 * breath, look = 4 * sin(age * 0.031F), jaw = 0, back = 0, down = 0, hipY = 0, legs = 0;
      float armR = 0, foreR = 0, handR = 0, armRy = 0, armRz = 0, fork = -58, armL = 0, foreL = 0, armLz = 0, cape = 5 + 16 * walk, sweep = 0, tailUp = 0, dizzy = 0;
      if (runs) {
         leg = sin(age * 1.35F);
         bob = 0.12F * Math.abs(leg);
         cape = 46 + 9 * sin(age * 1.1F);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            head = 14 + 5 * sin(age * 0.5F);
            jaw = 8 + 8 * sin(age * 0.8F);
         }
         case FloorMob.WAKE -> {
            if (mob.flag(GateC7Crumb.CLIMBS)) {
               float k = 1 - ramp(t, 26, 40);
               armL = -140 * k;
               armR = -30 * k;
               fork = -58 + 90 * k;
               legs = 40 * k * (0.5F + 0.5F * sin(t * 0.6F));
               lean = 14 * k;
            } else {
               // he sits and eats, and has seen you
               float k = 1 - ramp(t, 28, 42);
               armL = -78 * k;
               foreL = -62 * k + 10 * sin(t * 0.9F) * k;
               jaw = (12 + 12 * sin(t * 0.9F)) * k;
               head = 12 * k;
               down = 0.5F * k;
               legs = 62 * k;
            }
            float bang = hold(t, 36, 41, 43, 45);
            armR += -44 * bang;
            fork += 6 * bang;
            float roar = hold(t, 46, 50, 56, 60);
            jaw += 42 * roar;
            head += -26 * roar;
            lean += -10 * roar;
            armL += -40 * roar;
            armLz = -34 * roar;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            lean = -18 * k;
            head = -14 * k;
            armL = -50 * k;
         }
         case GateC7Crumb.TURN -> {
            if (turning) {
               float wind = hold(t, 0, 7, 9, 11), cast = hold(t, 9, 11, 16, 20), gnaw = hold(t, 18, 20, 21, 25);
               armR = 60 * wind - 96 * cast;
               fork = -58 + 58 * ramp(t, 0, 7);
               lean = (-14 * wind + 22 * cast) * (1 - four);
               jaw = 36 * wind + 30 * gnaw + (t > 34 && !runs ? 12 + 12 * sin(t * 1.2F) : 0);
               turn = -30 * gnaw;
               head = t > 34 && !runs ? -18 : 0;
               back = 30;
            } else {
               // the fork again, and up he gets
               float k = hold(t, 18, 26, 44, 54), roar = hold(t, 44, 50, 60, 70);
               armR = -128 * k;
               fork = -58 + 40 * k;
               jaw = 44 * roar;
               head = -22 * roar;
               armL = -50 * roar;
               armLz = -40 * roar;
            }
         }
         case GateC7Crumb.FORK -> {
            float a = hold(t, 0, 13, 16, 18), b = hold(t, 16, 18, 21, 25), c = hold(t, 21, 28, 30.4F, 32), d = hold(t, 30.4F, 32, 36, 44);
            float draw = a + c, out = b + d;
            fork = -58 * (1 - hold(t, 0, 9, 37, 44));
            armR = 46 * draw - 66 * out;
            foreR = -40 * draw + 26 * out;
            handR = -6 * draw + 28 * out;
            turn = 24 * draw - 22 * out;
            lean = -9 * draw + 20 * out;
            armL = 30 * out - 30 * draw;
            jaw = 20 * out;
            back = 34;
            legs = 10 * out;
         }
         case GateC7Crumb.KNOT -> {
            // the whole of him goes round, and the court with him
            float a = hold(t, 0, 20, 23, 26), b = hold(t, 31, 38, 39.5F, 42);
            sweep = 70 * a + 360 * ramp(t, 22, 28) - 70 * ramp(t, 22, 26) * 0 - 50 * b - 360 * ramp(t, 38, 44);
            tailUp = -16 * hold(t, 6, 18, 44, 54);
            lean = 12 * hold(t, 0, 10, 44, 54);
            armL = -40 * hold(t, 0, 10, 44, 54);
            armLz = -44 * hold(t, 0, 10, 44, 54);
            head = -10 * a;
            jaw = 26 * a + 26 * b;
         }
         case GateC7Crumb.SCURRY -> {
            back = 46;
            fork = 0;
            jaw = runs ? 26 : 8;
            if (!runs) {
               leg = 0.55F * sin(t * 0.9F);
               down = 0.12F * ramp(t, 4, 14);
            }
         }
         case GateC7Crumb.SUGAR -> {
            // enthroned
            float beat = Math.max(hold(t, 14, 19, 20, 24), Math.max(hold(t, 40, 45, 46, 50), hold(t, 66, 71, 72, 76))), k = ramp(t, 4, 10);
            down = 0.55F * k;
            legs = 78 * k;
            lean = -8 * k + 8 * beat;
            armL = -150 * beat + 10;
            foreL = -20 * beat;
            jaw = 16 * beat;
            head = -8 * beat;
         }
         case GateC7Crumb.FLUNG -> {
            float k = ramp(t, 0, 5);
            p.turn("root", -t * 21, 0, 0);
            armL = -140 * k + 24 * sin(t);
            armR = -120 * k - 24 * sin(t);
            armLz = -50 * k;
            legs = 34 + 20 * sin(t * 1.3F);
            jaw = 44;
            hipY = 0.8F * k;
         }
         case GateC7Crumb.TALLOW -> {
            float a = hold(t, 0, 4, 5, 6.5F) + hold(t, 8, 12, 13, 14.5F), up = hold(t, 15, 20, 32, 40);
            if (mob.form() == 2) {
               down = -0.25F * a;
               lean = -16 * a;
            } else {
               armR = -36 * a;
               fork = -58 + 4 * a;
            }
            head = -34 * up;
            jaw = 26 * up;
         }
         case GateC7Crumb.BITES -> {
            fork = 0;
            back = 46;
            for (int i = 0; i < 3; i++) {
               float at = 16 + i * 10, pull = hold(t, at - (i == 0 ? 15 : 7), at - 4, at - 2.5F, at - 0.5F), snap = hold(t, at - 1.5F, at, at + 1, at + 4);
               lean += -16 * pull + 14 * snap;
               jaw += 46 * pull;
               head += -16 * pull + 10 * snap;
               turn += (i == 1 ? -1 : 1) * 16 * pull;
            }
         }
         case GateC7Crumb.SCRUFF -> {
            float k = hold(t, 0, 12, 18, 21), out = hold(t, 19, 22, 28, 40);
            down = 0.26F * k;
            jaw = 24 * k + 48 * out;
            lean = -8 * k + 10 * out;
            head = -12 * k;
            armL = armR = -70 * out;
            back = 46;
            turn = k * 4 * sin(t * 1.4F);
         }
         case GateC7Crumb.HOLDS -> {
            jaw = 14;
            head = -14 + 6 * sin(t * 0.9F);
            look = 26 * sin(t * 0.75F);
            turn = 10 * sin(t * 0.75F);
            armL = armR = -30;
         }
         case GateC7Crumb.NIGHT -> {
            float fly = hold(t, 16, 19, 25, 29);
            armL = armR = -92 * fly;
            jaw = 44 * hold(t, 12, 17, 26, 29);
            legs = -44 * fly;
            back = 46;
            lean = -14 * hold(t, 16, 18, 20, 26);
         }
         case GateC7Rat.COWER -> {
            float k = hold(t, 0, 4, 34, 40), shake = 2 * sin(t * 2.4F) * k;
            armL = -124 * k + shake;
            foreL = -40 * k;
            armR = four > 0 ? -124 * k + shake : -30 * k;
            head = 24 * k;
            lean = 8 * k;
            back = 60 * k;
            down = 0.2F * k;
         }
         case GateC7Rat.OPEN -> {
            float k = ramp(t, 0, 5);
            if (mob.flag(GateC7Crumb.STUCK)) {
               // head and shoulders in, the rest of him kicking
               lean = (14 + 5 * sin(t * 0.7F)) * k;
               head = 36 * k;
               armL = (-90 + 16 * sin(t * 0.9F)) * k;
               armR = (-90 - 16 * sin(t * 0.9F)) * k;
               fork = 0;
               leg = 0.7F * sin(t * 0.8F) * k;
               down = 0.2F * k;
               hipY = 0.25F * k;
            } else if (mob.flag(GateC7Crumb.ONBACK)) {
               p.turn("root", -90, 0, 0).move("root", 0, 0.95F, -1.6F);
               armL = -60 + 20 * sin(t * 0.5F);
               armR = -60 + 20 * sin(t * 0.5F + 2);
               armLz = -40;
               armRz = 40;
               legs = 60 + 18 * sin(t * 0.55F);
               fork = 0;
               jaw = 20;
               head = 10 * sin(t * 0.3F);
            } else if (mob.flag(GateC7Crumb.SORTS)) {
               // down to see to them, turned about
               turn = 38 * k;
               lean = 24 * k;
               head = 20 * k;
               look = 40 * k;
               armL = (-54 + 12 * sin(t * 0.6F)) * k;
               down = 0.4F * k;
               legs = 40 * k;
               dizzy = k;
            } else {
               float ring = Math.max(0, 1 - t / 40);
               fork = -30 * k + 9 * sin(t * 2.6F) * ring;
               armR = -30 * k + 6 * sin(t * 2.6F + 1) * ring;
               lean = -12 * k;
               head = 12 * sin(t * 0.3F) * k;
               jaw = 14 * k;
            }
         }
         default -> {
         }
      }
      float pitch = 66 * four;
      p.move("hips", 0, bob - down + hipY - 0.26F * four, -0.55F * four + 0.12F * four * leg).turn("hips", lean * 0.4F + pitch, sweep, 2.5F * leg * (1 - four));
      p.turn("torso", lean * 0.6F + 6 * four + (four > 0 ? 6 * leg * four : 0) + 0.8F * breath, turn, 0).size("belly", 1 + 0.02F * breath, 1, 1 + 0.03F * breath);
      p.turn("head", head - lean * 0.5F - 64 * four, look - turn * 0.7F, 0).turn("jaw", jaw, 0, 0);
      float gait = 34 + 14 * four, run2 = runs ? sin(age * 1.35F + 0.7F) : leg;
      p.turn("legL", gait * leg - legs - lean * 0.4F - pitch + 8 * four, 0, 0).turn("legR", -gait * (four > 0.5F && runs ? -run2 : leg) - legs - lean * 0.4F - pitch + 8 * four, 0, 0);
      p.turn("shinL", legs * 0.9F + 10 * four, 0, 0).turn("shinR", legs * 0.9F + 10 * four, 0, 0);
      float fore = -72 * four;
      p.turn("armL", armL + fore + 5 * breath * (1 - four) - (22 + 16 * four) * leg, 0, armLz).turn("foreL", foreL + 58 * four, 0, 0);
      p.turn("armR", armR + fore + (10 + 28 * four) * (four > 0.5F && runs ? -run2 : leg), armRy, armRz).turn("foreR", foreR + 58 * four, 0, 0).turn("handR", handR, 0, 0);
      if (four > 0.5F && !mob.flag(GateC7Crumb.NOFORK)) {
         // laid along his flank
         fork = -10;
      }
      p.turn("fork", fork, 0, 0);
      p.turn("tail0", -pitch * 0.9F + tailUp + 5 * breath, 8 * sin(age * 0.05F), 0);
      for (int i = 1; i < 4; i++) {
         p.turn("tail" + i, tailUp * 0.3F, (mob.flag(GateC7Crumb.NOKNOT) ? 16 : 7) * sin(age * (runs ? 0.5F : 0.06F) - i * 0.8F), 0);
      }
      for (int k = 0; k < 7; k++) {
         p.turn("m" + k, -cape - 22 * four * (runs ? 1 : 0) + 3 * sin(age * 0.09F + k * 0.8F), 0, (k - 3) * -0.6F * walk);
         p.turn("m" + k + "b", -cape * 0.5F + 4 * sin(age * 0.09F + k * 0.8F - 0.9F), 0, 0);
      }
      if (!mob.flag(GateC7Crumb.NOKNOT)) {
         for (int i = 0; i < 5; i++) {
            // each of them would rather go its own way
            boolean flies = act == GateC7Crumb.KNOT && t > 6 && t < 50;
            p.turn("c" + i, flies ? -9 * hold(t, 6, 16, 44, 50) : 0, 11 * sin(age * 0.13F + i * 2.1F) + (dizzy > 0 ? 30 * sin(t * 0.3F + i) * dizzy : 0), 0);
            p.move("c" + i, 0, 0.06F * Math.max(0, sin(age * 0.4F + i * 1.9F)) * (0.4F + walk), 0);
         }
      }
      ears(p, age, back);
      if (gone) {
         // two eyes in the dark
         for (String bone : new String[] {"hips", "torso", "belly", "head", "jaw", "crown", "earL", "earR", "eye", "legL", "legR", "shinL", "shinR", "footL", "footR", "armL", "armR", "foreL", "foreR", "handL", "handR", "fork", "tail0", "tail1", "tail2", "tail3", "knot", "c0", "c1", "c2", "c3", "c4"}) {
            p.mode(bone, 3);
         }
         for (int k = 0; k < 7; k++) {
            p.mode("m" + k, 3).mode("m" + k + "b", 3);
         }
      }
      if (dying > 0) {
         // he sits down, tired; he shrinks out of the ring until a mouse sits there, and then not
         float k = ramp(dying, 0, 0.22F), small = 1 - 0.86F * ramp(dying, 0.3F, 0.82F);
         p.move("hips", 0, -0.6F * k, 0).turn("legL", -80 * k, 0, 0).turn("legR", -80 * k, 0, 0).turn("shinL", 70 * k, 0, 0).turn("shinR", 70 * k, 0, 0);
         p.turn("head", 26 * k, 0, 0).turn("armL", -14 * k, 0, 0).turn("armR", -14 * k, 0, 0);
         p.size("root", small, small, small).mode("fork", 3).mode("knot", 3);
         if (dying > 0.93F) {
            all(p, "root", 0.14F * (1 - ramp(dying, 0.93F, 1)));
         }
      }
   }
}
