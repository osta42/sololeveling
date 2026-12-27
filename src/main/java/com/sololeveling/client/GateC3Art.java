package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateC3;
import com.sololeveling.GateC3Castellan;
import com.sololeveling.GateC3Men;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the Siege of Nowhere moves, and its one night: fires below a dark sky, until nobody has come and the sun does. */
final class GateC3Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"};

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      if (shape.equals("castellan")) {
         castellan(mob, p, stack, age, act, t, walk, step, dying);
         return;
      }
      // what every man of the garrison does: legs, sleep on his feet, a fall
      float swing = sin(step * 6.2832F) * 30 * walk, bow = 2 * sin(age * 0.07F), head = 0, turn = 0, armL = 0, armR = 0, crouch = 0, up = 0;
      boolean ladder = shape.equals("ladderman"), pavise = shape.equals("pavisier");
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
         bow = 14 * k + 1.5F * sin(age * 0.05F);
         head = 24 * k;
      } else if (act == FloorMob.REEL || act == GateC3Men.Man.OPEN) {
         bow = -16 + 4 * sin(age * 0.5F);
         head = -14;
         armL = -34;
         armR = -28;
      }
      if (ladder) {
         float tip = 7 + 3 * walk, lift = 0, slide = 0;
         if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
            tip = 2 - bow;
         }
         if (act == GateC3Men.Ladderman.FELL) {
            float back = hold(t, 0, 9, 13, 16), on = hold(t, 13, 18, 30, 44);
            tip = -18 * back + 76 * on;
            bow = -10 * back + 18 * on;
            armL = armR = -26 * back + 14 * on;
            crouch = 0.12F * on;
         } else if (act == GateC3Men.Ladderman.VAULT) {
            // planted, then he goes over it hand over hand
            float plant = hold(t, 0, 8, 14, 17), over = hold(t, 15, 20, 30, 42);
            tip = 34 * plant - 100 * over;
            bow = 20 * plant + 26 * over;
            armL = armR = -20 * plant - 70 * over;
            crouch = 0.3F * plant;
            swing = 0;
            up = 50 * over;
         } else if (act == FloorMob.REEL || act == GateC3Men.Man.OPEN) {
            tip = 38 + 4 * sin(age * 0.4F);
            slide = -0.3F;
         }
         if (dying > 0) {
            tip = 7 + 80 * ramp(dying, 0, 0.6F);
         }
         p.turn("ladder", tip - bow * 0.4F, 0, 0).move("ladder", 0, lift + slide, 0);
         armL -= 6;
         armR -= 6;
      } else if (pavise) {
         float shield = 0, ahead = 0, low = 0, aim = 1, string = 0, side = 0;
         boolean bolt = true;
         if (act == GateC3Men.Pavisier.BOLT) {
            float k = hold(t, 0, 8, 24, 32), wind = hold(t, 34, 42, 52, 58);
            armR = -24 * k + 24 * wind;
            bow = 5 * k + 22 * wind;
            turn = -12 * k;
            side = 0.24F * k;
            string = t > 23 && t < 50 ? 1 : 0;
            bolt = t < 23 || t > 54;
            shield = 6 * k + 12 * wind;
            head = -6 * k + 10 * wind;
         } else if (act == GateC3Men.Pavisier.SHOVE) {
            float back = hold(t, 0, 8, 11, 13), on = hold(t, 11, 14, 19, 32);
            ahead = -0.22F * back + 0.5F * on;
            shield = -10 * back + 14 * on;
            bow = -8 * back + 20 * on;
            low = 0.12F * back;
         } else if (act == FloorMob.REEL || act == GateC3Men.Man.OPEN) {
            shield = -34;
            side = 0.5F;
         }
         float carry = walk * 0.12F;
         if (dying > 0) {
            shield = 86 * ramp(dying, 0.1F, 0.7F);
            bolt = false;
         }
         p.turn("shield", shield, 0, act == FloorMob.SLEEP ? 0 : 2 * sin(step * 6.2832F) * walk).move("shield", side, carry - low, ahead);
         p.size("string", 1, 1, 1 - 0.75F * string);
         if (!bolt) {
            p.hide("bolt");
         }
      } else {
         float keg = 2 * sin(step * 6.2832F) * walk, wick = 0, jar = 1;
         bow += act == FloorMob.REST ? 14 : 0;
         head -= act == FloorMob.REST ? 12 : 0;
         if (act == GateC3Men.Pitchman.POT) {
            float back = hold(t, 0, 10, 12, 14), on = hold(t, 12, 15, 20, 36);
            armR = -140 * back - 70 * on;
            armL = -46 * back;
            turn = -26 * back + 20 * on;
            bow = -8 * back + 24 * on;
            jar = t < 14 ? 1 : ramp(t, 34, 42);
         } else if (act == GateC3Men.Pitchman.FUSE) {
            bow = 26;
            head = -20;
            armL = -60 + 24 * sin(age * 0.9F);
            armR = -60 - 24 * sin(age * 0.9F);
            keg += 5 * sin(age * 1.7F);
            wick = 1.1F + 0.4F * sin(age * 1.3F) + t * 0.02F;
         }
         if (dying > 0) {
            jar = 0;
         }
         if (mob.flag(GateC3Men.Pitchman.LIT)) {
            wick = Math.max(wick, 1.1F);
         }
         p.turn("keg", keg, 0, keg * 0.5F).size("wick", wick, wick, wick).size("jar", jar, jar, jar);
         if (wick <= 0) {
            p.hide("wick").hide("glow");
         } else {
            p.mode("glow", (int)(age / 3) % 2 == 0 ? 0 : 1);
         }
         if (jar <= 0) {
            p.hide("jar");
         }
      }
      if (dying > 0) {
         // his knees go, then the rest of him: there was less in the coat than one thought
         float k = ramp(dying, 0, 0.45F), l = ramp(dying, 0.35F, 0.95F);
         crouch = 0.42F * k;
         bow = 24 * k + 60 * l;
         head = 26 * k;
         armL = armR = 20 * k;
         stack.translate(0, -0.12F * l, 0);
         p.turn("hat", 40 * l, 0, 30 * l).move("hat", 0.2F * l, -0.2F * l, 0.5F * l);
      }
      stack.translate(0, 0.04F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float knee = crouch * 105;
      p.turn("body", bow, turn, 0).turn("head", head - bow * 0.4F, -turn * 0.5F, 0);
      p.turn("armL", armL - (pavise || ladder ? 0 : swing * 0.6F), 0, 0).turn("armR", armR + (pavise || ladder ? 0 : swing * 0.6F), 0, 0);
      p.turn("legL", swing - knee - up, 0, 0).turn("legR", -swing - knee - up * 0.6F, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.9F + up, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.9F + up, 0, 0);
      if (act == FloorMob.SLEEP || dying > 0.5F) {
         p.mode("eyes", 3);
      }
   }

   private static void castellan(FloorMob mob, DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 24 * walk, bow = 3 + 1.2F * sin(age * 0.05F), turn = 0, head = 0, armL = 0, armLy = 0, armR = 0, armRz = 0, lance = 0, shield = 0, crouch = 0, horn = 0, wind = 1, step2 = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 18, 44);
            bow = 16 * k;
            head = 22 * k;
            crouch = 0.35F * k;
            wind = 1 + 4 * hold(t, 14, 26, 36, 50);
         }
         case GateC3Castellan.BASH -> {
            float back = hold(t, 0, 10, 13, 15), on = hold(t, 13, 16, 22, 42);
            turn = 34 * back - 30 * on;
            armL = 16 * back - 46 * on;
            shield = -8 * back + 30 * on;
            bow = -4 * back + 16 * on;
            step2 = 22 * on;
         }
         case GateC3Castellan.THRUST -> {
            float back = hold(t, 0, 13, 17, 19), on = hold(t, 17, 20, 28, 50), level = Math.max(back, on);
            armR = 40 * back - 58 * on;
            lance = 90 * level - armR - 12 * on;
            turn = -40 * back + 30 * on;
            bow = -4 * back + 18 * on;
            step2 = 26 * on;
         }
         case GateC3Castellan.SWEEP -> {
            float back = hold(t, 0, 16, 20, 22), on = hold(t, 20, 25, 32, 52), level = Math.max(back, on);
            turn = -74 * back + 78 * on;
            armR = -26 * level;
            armRz = -30 * back;
            lance = 88 * level - armR;
            bow = 10 * level;
            armL = 20 * level;
         }
         case GateC3Castellan.PLANT -> {
            float up = hold(t, 0, 16, 24, 27), down = hold(t, 24, 28, 54, 68);
            armR = -120 * up - 24 * down;
            lance = 120 * up + 6 * down;
            crouch = 0.6F * down;
            bow = -10 * up + 22 * down;
            head = -8 * up + 12 * down;
            wind = 1 + 6 * hold(t, 24, 28, 34, 52);
         }
         case GateC3Castellan.HORN -> {
            float k = hold(t, 0, 12, 34, 48);
            horn = k;
            armL = -96 * k;
            armLy = 30 * k;
            bow = -12 * k;
            head = -14 * k;
            shield = 40 * k;
         }
         case FloorMob.REEL, GateC3Castellan.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 5);
            bow = 26 * k + 3 * sin(age * 0.4F);
            head = 18 * k;
            crouch = 0.5F * k;
            armL = 30 * k;
            armR = -18 * k;
            lance = 10 * k;
         }
         case GateLord.TURN -> {
            float down = hold(t, 0, 10, 16, 22), up = hold(t, 18, 26, 38, 50);
            crouch = 0.6F * down;
            bow = 30 * down - 14 * up;
            head = 16 * down - 20 * up;
            armR = -110 * up;
            lance = 100 * up;
            armL = 18 * down - 40 * up;
            shield = 34 * up;
            wind = 1 + 9 * up;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // he leans on the lance, lets the gate go, and kneels as on parade
         float a = ramp(dying, 0, 0.35F), b = ramp(dying, 0.3F, 0.65F), c = ramp(dying, 0.7F, 1);
         crouch = 0.55F * a + 0.45F * b;
         bow = 14 * a + 26 * b + 14 * c;
         head = 34 * b;
         armL = 20 * a;
         armR = -30 * a;
         lance = 18 * a - bow * 0.6F;
         shield = 84 * b;
         swing = 0;
         p.move("shield", 0, -0.7F * b, 0.5F * b);
         if (dying > 0.75F) {
            p.mode("eyes", 3);
         }
      }
      stack.translate(0, 0.06F * walk * Math.abs(sin(step * 6.2832F)) - crouch, 0);
      float knee = crouch * 50;
      p.turn("hips", 0, turn * 0.35F, 0).turn("chest", bow, turn * 0.65F, 0).turn("head", head - bow * 0.4F, -turn * 0.6F, 0);
      p.turn("armL", armL - swing * 0.15F, armLy, 0).turn("shield", shield - bow - armL * 0.7F, 0, 0).turn("armR", armR + swing * 0.2F, 0, armRz).turn("lance", lance - bow, 0, -armRz);
      p.turn("legL", swing - knee - step2, 0, 0).turn("legR", -swing - knee + step2 * 0.7F, 0, 0).turn("shinL", Math.max(0, -swing) * 0.9F + knee * 1.95F + step2, 0, 0).turn("shinR", Math.max(0, swing) * 0.9F + knee * 1.95F, 0, 0);
      p.move("horn", -0.18F * horn, 1.55F * horn, 0.5F * horn).turn("horn", -80 * horn, -30 * horn, 0);
      p.turn("skirt", 4 * walk + 1.5F * sin(age * 0.06F), 0, 2 * walk * sin(step * 6.2832F));
      for (int i = 0; i < 7; i++) {
         float w = sin(age * 0.09F + i * 0.8F);
         p.turn("cape" + i, 5 + 14 * walk + 1.6F * w * wind - bow * 0.5F, 0, (i - 3) * 0.5F * wind).turn("tail" + i, 4 + 16 * walk + 2.6F * sin(age * 0.09F + i * 0.8F - 0.9F) * wind, 0, 0);
      }
      for (int i = 0; i < 5; i++) {
         p.turn("rag" + i, (3 + 2.5F * wind) * sin(age * 0.11F + i) - lance * 0.8F, 0, (4 + 2 * wind) * sin(age * 0.13F + i * 0.9F));
      }
      if (mob.form() > 1) {
         p.mode("eyes", (int)(age / 2) % 7 == 0 ? 1 : 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "grille" -> {
            float up = state == 0 ? 0 : ramp(since, 4, 56);
            p.move("grille", 0, 6.7F * up + (up > 0 && up < 1 ? 0.05F * sin(since * 1.9F) : 0), 0);
         }
         case "pot" -> pot(p, age, state, since);
         case "ram" -> {
            float at = state == 0 ? 0 : (float)GateC3.ram(since);
            boolean runs = state == 1 && since > GateC3.RAM_WARNS && since < GateC3.RAM_WARNS + GateC3.RAM_RUNS;
            stack.translate(0, runs ? 0.06F * Math.abs(sin(since * 1.7F)) : 0, 0);
            p.move("cart", 0, 0, at);
            for (int i = 0; i < 4; i++) {
               p.turn("w" + i, at * 82, 0, 0);
            }
            float beam = 3 * sin(age * 0.05F);
            if (state == 1) {
               beam = -16 * hold(since, 10, 40, 44, 50) + 14 * hold(since, 60, 66, 68, 90) * sin(since * 0.3F);
            }
            p.turn("beam", beam, 0, 0);
         }
         case "stone" -> {
            float k = Math.min(1, since / 30.0F);
            if (k < 1) {
               // over the wall, out of the south
               p.move("rock", 0, 44 * (1 - k * k), 0).turn("rock", since * 13, since * 7, 0).hide("bits");
            } else {
               p.hide("rock");
               p.size("bits", 1, 1 - 0.9F * ramp(since, 48, 68), 1);
            }
         }
         case "supper" -> {
            if (state == 1) {
               p.hide("flame").hide("steam");
            } else {
               float f = 1 + 0.12F * sin(age * 0.6F);
               p.size("flame", 1, f, 1).turn("flame", 0, 0, 6 * sin(age * 0.17F)).move("steam", 0, 0.03F * sin(age * 0.07F), 0).turn("steam", 0, age * 2, 0);
            }
         }
         case "standard" -> {
            // torn down strip by strip as it loses heart
            for (int i = 0; i < 8; i++) {
               float left = Math.clamp((state - i * 1.6F) / 4.0F, 0.12F, 1.0F);
               p.turn("cloth" + i, 6 * sin(age * 0.08F + i * 0.6F), 0, 2 * sin(age * 0.05F + i)).size("cloth" + i, 1, left, 1);
            }
         }
         case "host" -> {
            for (int i = 0; i < 6; i++) {
               boolean out = state == 1 && since > i * 5;
               p.mode("h" + i, out ? 3 : (int)(age / 7 + i * 3) % 11 == 0 ? 1 : 0);
            }
         }
         case "fire" -> {
            float left = state == 0 ? 1 : 1 - ramp(since, 0, 60);
            for (int i = 0; i < 5; i++) {
               float f = left * (0.86F + 0.2F * sin(age * 0.5F + i * 2.1F));
               p.size("f" + i, left * (0.9F + 0.1F * sin(age * 0.7F + i)), f, left).turn("f" + i, 5 * sin(age * 0.23F + i), age * 2 + i * 70, 6 * sin(age * 0.19F + i * 1.3F));
               if (left <= 0.02F) {
                  p.hide("f" + i);
               }
            }
            if (left < 0.5F) {
               p.mode("coals", 1);
            }
         }
         case "flag" -> {
            for (int i = 0; i < 6; i++) {
               float fall = state == 0 ? 0 : ramp(since, 0, 34);
               p.move("s" + i, 0, -11 * fall * fall, 0.9F * fall).turn("s" + i, 2.5F * sin(age * 0.05F + i * 0.5F) - 20 * hold(since, 0, 12, 24, 34) * Math.min(1, state), 0, 0);
               p.turn("t" + i, 3.5F * sin(age * 0.05F + i * 0.5F - 0.8F), 0, 0).size("t" + i, 1, 1 - 0.8F * ramp(fall, 0.8F, 1), 1);
            }
         }
         case "pennon" -> {
            float droop = state == 0 ? 0 : ramp(since, 0, 50);
            for (int i = 0; i < 6; i++) {
               p.turn("s" + i, 0, (10 + 3 * i) * sin(age * 0.13F - i * 0.7F) * (1 - droop), i == 0 ? -84 * droop - 4 : -2 * (1 - droop));
            }
         }
         case "sling" -> {
            float a = 24 + sin(age * 0.03F);
            p.turn("arm", a, 0, 0).turn("box", -a + 1.5F * sin(age * 0.04F), 0, 0).turn("bag", -a, 0, 3 * sin(age * 0.05F));
         }
         default -> {
         }
      }
   }

   private static void pot(DeepArt.Pose p, float age, int state, float since) {
      float tip = 0, wheel = 0, full = 1, pour = 0, lies = 0;
      if (state == 1) {
         tip = 14 * ramp(since, 0, 14) + 92 * ramp(since, 15, 24);
         wheel = 200 * ramp(since, 0, 20);
         full = 1 - ramp(since, 20, 46);
         pour = hold(since, 16, 20, 40, 52);
         lies = hold(since, 17, 26, 58, 78);
      } else if (state == 2) {
         tip = 106 * (1 - ramp(since, 10, 60));
         wheel = 200 - 200 * ramp(since, 10, 60);
         full = ramp(since, 90, 350);
      }
      p.turn("pot", tip + 1.5F * sin(age * 0.05F), 0, 0).turn("wheel", wheel, 0, 0).size("oil", 0.4F + 0.6F * full, 1, 0.4F + 0.6F * full).move("oil", 0, -0.6F * (1 - full), 0);
      if (full < 0.05F) {
         p.hide("oil");
      }
      if (pour < 0.05F) {
         p.hide("fall");
      } else {
         p.size("fall", pour, 1, 1);
      }
      if (lies < 0.05F) {
         p.hide("stream");
      } else {
         p.size("stream", 0.5F + 0.5F * lies, 1, lies);
      }
      p.mode("coals", (int)(age / 9) % 5 == 0 ? 1 : 0);
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How far the morning has come. */
   private static float dawn() {
      return mood() == GateC3.DAWN ? ramp(moodSince(), 0, 120) : mood() == GateC3.LATE ? 0.12F * ramp(moodSince(), 0, 600) : 0;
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
      float day = dawn();
      sky.dome(blend(0x070B14, 0xB8A48C, day), blend(red ? 0x34141A : 0x16243A, 0xF0C890, day), blend(red ? 0x4A1E20 : 0x24405C, 0xFFD8A0, day), blend(red ? 0x200C16 : 0x101E36, 0xA8C4DC, day), blend(red ? 0x0C060C : 0x070D1C, 0x5C90C4, day));
      if (day < 0.8F) {
         sky.stars(Math.round(900 * (1 - day)), blend(0xC0DCE8FF, 0x00DCE8FF, Math.min(1, day * 1.5F)), 0.32);
      }
      if (day > 0.02F) {
         // in the north, behind the wall, where the town was
         double up = -7 + 17 * day;
         sky.disc(180, up, 7.5, 0xFFFFF4D8, 26, blend(0x00FFC070, 0xB0FFC878, day));
      }
      // cloud far below and all round: there is no land anywhere
      sky.bank(-26, -5, 2.5, blend(red ? 0xE0301420 : 0xE01A2A42, 0xE0F4D8B8, day), 0.15, 9);
      sky.bank(-60, -13, 3, blend(red ? 0xF0281018 : 0xF0141F34, 0xF0FFE8CC, day), -0.25, 12);
   }

   @Override
   int fog() {
      return blend(red() ? 0x2A1218 : 0x16243A, 0xF0CCA0, dawn()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 70;
   }

   @Override
   float fogFar() {
      return 260;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() < GateC3.SILENT ? 0.68F : 1, day = dawn();
      float r = (red() ? 0.50F : 0.34F) + 0.92F * lit, g = 0.40F + 0.60F * lit, b = (red() ? 0.42F : 0.58F) + 0.24F * lit;
      // fire against a blue night; and then only morning
      colours.set((r + (1.10F - r) * day) * dim, (g + (0.98F - g) * day) * dim, (b + (0.82F - b) * day) * dim);
   }
}
