package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateD8;
import com.sololeveling.GateD8Hands.Fender;
import com.sololeveling.GateD8Hands.Hand;
import com.sololeveling.GateD8Hands.Oilskin;
import com.sololeveling.GateD8Storm;
import com.sololeveling.GateD8Warning;
import com.sololeveling.GateLord;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** How the harbour's hands move, how the boats pull and at last go, and an evening with a storm standing in it. */
final class GateD8Art extends FloorArt {
   private static final String[] SIDES = {"L", "R"}, HEAPS = {"belly", "chest", "head", "armL", "armR", "foreL", "foreR"};

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "fender" -> fender(p, stack, age, act, t, walk, step, dying);
         case "oilskin" -> oilskin(p, stack, age, act, t, walk, step, dying);
         default -> warning(p, stack, age, act, t, walk, step, dying);
      }
   }

   private static void fender(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float w = step * 6.2832F, roll = 0, squash = 0.03F * sin(age * 0.09F), up = 0.05F * walk * Math.abs(sin(w)), tilt = 9 * walk * sin(w), spin = 0, lash = 12 * sin(age * 0.07F), curl = 10 * sin(age * 0.08F), feet = 1, eyes = 1, face = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
            squash = -0.12F * k + 0.015F * sin(age * 0.05F);
            feet = 1 - 0.9F * k;
            up = -0.22F * k;
            eyes = 1 - 0.92F * k;
            lash = 30 * k;
            curl = -20 * k;
         }
         case Fender.ROLL -> {
            float wind = hold(t, 0, 11, 14, 17), on = hold(t, 15, 17, Fender.WINDS + Fender.ROLLS, Fender.WINDS + Fender.ROLLS + 8);
            roll = -70 * wind;
            if (t > 14) {
               // whole turns, and it comes to rest upright
               roll += 1080 * ramp(t, 15, Fender.WINDS + Fender.ROLLS + 4);
            }
            squash = -0.14F * wind;
            feet = 1 - Math.max(wind * 0.6F, on);
            up = -0.14F * on;
            lash = -40 * wind - 70 * on;
            curl = 46 * on;
         }
         case Fender.LASH -> {
            float back = hold(t, 0, 10, 12, 14);
            spin = -100 * back + (t > 12 ? 460 * ramp(t, 12, 20) + (t > 20 ? 0 : 0) : 0);
            if (t > 24) {
               spin += 0;
            }
            // 460 less a turn is 100: brought back while it settles
            spin -= t > 22 ? 100 * ramp(t, 22, 33) : 0;
            float out = hold(t, 11, 13, 20, 28);
            lash = 26 * back + 8 * out;
            curl = 40 * back - 6 * out;
            squash = -0.08F * back + 0.08F * out;
            tilt = 0;
            for (int i = 0; i < 3; i++) {
               p.size("lash" + i, 1 + 0.45F * out, 1, 1);
            }
         }
         case FloorMob.REEL, Hand.OPEN -> {
            spin = age * 14;
            tilt = 12 * sin(age * 0.35F);
            eyes = 0.4F + 0.3F * sin(age * 0.8F);
            lash = 40;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it comes undone
         float k = ramp(dying, 0, 0.9F);
         squash = -0.62F * k;
         feet = 1 - k;
         up = -0.3F * k;
         eyes = 1 - k;
         lash = 60 * k;
         p.size("ball", 1 + 0.35F * k, 1, 1 + 0.35F * k);
      }
      stack.translate(0, up, 0);
      p.turn("ball", roll, spin, tilt).size("ball", 1 - squash * 0.6F, 1 + squash, 1 - squash * 0.6F).turn("face", face, 0, 0);
      float blink = age % 74 < 3 ? 0.1F : 1;
      for (int d = 0; d < 2; d++) {
         p.size("eye" + SIDES[d], 1, Math.max(0.06F, eyes * blink), 1);
         float a = (d == 0 ? 1 : -1) * sin(w);
         p.size("foot" + SIDES[d], Math.max(0.05F, feet), Math.max(0.05F, feet), Math.max(0.05F, feet)).turn("foot" + SIDES[d], -40 * walk * a, 0, 0).move("foot" + SIDES[d], 0, 0.1F * walk * Math.max(0, a), 0);
      }
      p.turn("lash0", 0, curl * 0.4F, lash * 0.5F).turn("lash1", 0, curl * 0.6F, lash * 0.4F + 6 * sin(age * 0.1F)).turn("lash2", 0, curl * 0.7F, lash * 0.3F + 9 * sin(age * 0.1F + 1));
   }

   private static void oilskin(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float w = step * 6.2832F, a = sin(w), bow = 5 + 2 * sin(age * 0.05F) + 5 * walk, turn = 0, sway = 3 * sin(age * 0.037F) + 4 * walk * a, hat = 3 * sin(age * 0.05F + 1), armL = -10 - 14 * walk * a, armR = -34 + 8 * walk * a, foreL = -14, foreR = -40, hook = 0, up = 0.04F * walk * Math.abs(a), legL = -30 * walk * a, legR = 30 * walk * a, out = 0, swell = 1 + 0.015F * sin(age * 0.07F);
      // carried upright while it walks
      float carry = 1;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // on its peg again: hung up, sleeves straight down
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18);
            bow = 5 - 3 * k;
            hat = 24 * k;
            armL = -10 + 8 * k;
            armR = -34 + 10 * k;
            foreL = -14 * (1 - k);
            sway = 2 * sin(age * 0.03F);
            if (act == FloorMob.SLEEP) {
               p.mode("coat", 1);
            }
         }
         case Oilskin.HOOK -> {
            float back = hold(t, 0, 12, 16, 18), throwing = hold(t, 16, 18, 21, 25), pull = hold(t, 21, 27, 32, 44);
            turn = 44 * back - 30 * throwing + 30 * pull;
            armR = -34 - 16 * back - 54 * throwing - 22 * pull;
            foreR = -40 - 20 * back + 38 * throwing - 30 * pull;
            armL = -10 - 60 * throwing - 40 * pull;
            bow = 5 - 8 * back + 20 * throwing - 12 * pull;
            out = throwing;
            carry = 1 - Math.max(back, Math.max(throwing, pull));
         }
         case Oilskin.JAB -> {
            float back = hold(t, 0, 8, 11, 13), on = hold(t, 11, 13, 17, 28);
            turn = 34 * back - 26 * on;
            armR = -34 + 10 * back - 48 * on;
            foreR = -40 - 24 * back + 34 * on;
            bow = 5 - 4 * back + 16 * on;
            out = 0.16F * on;
            carry = 1 - Math.max(back, on);
         }
         case FloorMob.REEL, Hand.OPEN -> {
            bow = -14 + 6 * sin(age * 0.5F);
            sway = 12 * sin(age * 0.33F);
            hat = -26;
            armL = -60 + 24 * sin(age * 0.45F);
            armR = -20;
            swell = 0.94F;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // nobody in it: it falls in a heap, the hat last
         float k = ramp(dying, 0.05F, 0.6F), h = ramp(dying, 0.3F, 0.85F);
         p.size("coat", 1 + 0.25F * k, 1 - 0.86F * k, 1 + 0.25F * k).move("coat", 0, -1.35F * k, 0).size("hat", 1, 1 / Math.max(0.14F, 1 - 0.86F * k), 1);
         p.move("hat", 0.1F * h, (k - h) * 1.4F, 0);
         hat = 20 * h;
         armL = armR = 50 * k;
         p.mode("hat", dying > 0.3F ? 1 : 0).mode("coat", 1);
         legL = legR = 0;
      }
      stack.translate(0, up, 0);
      p.turn("coat", bow, turn, sway).size("coat", swell, 1, swell).turn("hat", hat - bow * 0.5F, -turn * 0.6F, -sway * 0.6F);
      p.turn("armL", armL, 0, 0).turn("foreL", foreL, 0, 0).turn("armR", armR, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("bootL", legL, 0, 0).turn("bootR", legR, 0, 0);
      // the pole lies level, but for when it is carried
      hook = -bow - armR - foreR - 62 * carry;
      // out along itself, not along the arm
      float far = (float)(Oilskin.FAR - 2.6) * out;
      p.turn("hook", hook, 0, 0).move("hook", 0, -(float)Math.sin(Math.toRadians(hook)) * far, (float)Math.cos(Math.toRadians(hook)) * far);
      float line = (16 * far - 18.4F) / 100;
      if (line > 0.01F) {
         p.size("line", 1, 1, line);
      } else {
         p.hide("line");
      }
   }

   private static void warning(DeepArt.Pose p, PoseStack stack, float age, int act, float t, float walk, float step, float dying) {
      float bow = 4 * walk + 2 * sin(age * 0.045F), turn = 0, head = 0, armL = -8, armLz = 6, armR = -20, armRz = -6, foreL = -24, foreR = -34, mast = 0, up = 0.05F * sin(age * 0.06F), big = 1, rain = 1, light = 0.6F + 0.4F * sin(age * 0.31F) * sin(age * 0.17F), carry = 1, lean = 6 * walk;
      boolean black = mood() == GateD8.BLACK;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float k = act == FloorMob.SLEEP ? 0 : ramp(t, 0, 40);
            big = 0.15F + 0.85F * k;
            rain = k;
            up = -0.6F * (1 - k);
            head = 20 * (1 - k);
            light = 2 * hold(t, 30, 34, 38, 48);
         }
         case GateD8Warning.FORK -> {
            float back = hold(t, 0, 13, 15, 18), on = hold(t, 15, 19, 24, 42);
            turn = 62 * back - 62 * on;
            armR = -20 - 60 * back - 58 * on;
            armRz = -6 - 46 * back + 20 * on;
            foreR = -34 + 26 * Math.max(back, on);
            bow += 14 * on;
            carry = 1 - Math.max(back, on);
            light += back;
         }
         case GateD8Warning.GUST -> {
            float in = hold(t, 0, 18, 20, 23), out = hold(t, 20, 23, 30, 46);
            big = 1 + 0.2F * in - 0.12F * out;
            bow = -16 * in + 22 * out;
            head = -12 * in + 10 * out;
            armL = -8 + 30 * in - 70 * out;
            armR = -20 + 26 * in - 40 * out;
            armLz = 6 + 26 * in;
         }
         case GateD8Warning.HAIL -> {
            float k = hold(t, 0, 9, 44, 66), beat = Math.max(0, sin(t * 0.63F));
            armR = -20 - 140 * k;
            foreR = -34 + 26 * k;
            armL = -8 - 120 * k;
            foreL = -24 + 14 * k;
            head = -18 * k;
            up += 0.12F * k * beat;
            light += k * beat;
            carry = 1 - k;
            mast = -50 * k;
         }
         case GateD8Warning.POUR -> {
            float gone = hold(t, 0, GateD8Warning.RISES, GateD8Warning.FALLS - 5, GateD8Warning.FALLS + 1), land = hold(t, GateD8Warning.FALLS - 1, GateD8Warning.FALLS + 3, GateD8Warning.FALLS + 26, GateD8Warning.FALLS + 52);
            up = 5.0F * gone * gone - 0.5F * land;
            big = 1 - 0.97F * gone * gone + 0.1F * land;
            rain = 1 + 1.6F * gone - 0.5F * land;
            armL = -8 - 140 * gone + 20 * land;
            armR = -20 - 130 * gone + 20 * land;
            bow = 24 * land;
            head = 22 * land;
         }
         case GateD8Warning.BLACKENS, GateLord.TURN -> {
            float in = hold(t, 0, 12, 18, 24), out = hold(t, 20, 25, 36, 46);
            black = t > 20;
            bow = 28 * in - 18 * out;
            head = 24 * in - 26 * out;
            armL = 20 * in - 50 * out;
            armR = 20 * in - 50 * out;
            armLz = 6 + 60 * out;
            armRz = -6 - 60 * out;
            big = 1 - 0.12F * in + 0.16F * out;
            light = 2 * out;
         }
         case FloorMob.REEL, GateD8Warning.OPEN -> {
            float k = act == FloorMob.REEL ? 1 : ramp(t, 0, 6);
            up = -0.42F * k;
            bow = 26 * k + 3 * sin(age * 0.5F);
            head = 26 * k;
            armL = 16 * k;
            armR = 10 * k;
            rain = 1 - 0.55F * k;
            light = 1.4F * k * Math.abs(sin(age * 0.9F));
         }
         default -> {
         }
      }
      if (dying > 0) {
         // it rains itself out
         float k = ramp(dying, 0.1F, 0.9F);
         big = 1 - 0.9F * k;
         rain = 1 + 0.4F * k;
         up = 0.4F * k;
         head = 20 * k;
         black = black && dying < 0.4F;
         light = 0;
         p.size("mast", 1, 1, 1).move("mast", 0, -1.2F * ramp(dying, 0.2F, 0.6F), 0);
      }
      stack.translate(0, up, 0);
      p.turn("belly", bow * 0.4F, turn * 0.35F, lean * 0.3F * sin(step * 6.28F)).turn("chest", bow * 0.6F, turn * 0.65F, 0).turn("head", head - bow * 0.4F, -turn * 0.6F, 2 * sin(age * 0.04F));
      p.turn("armL", armL, 0, armLz).turn("foreL", foreL, 0, 0).turn("armR", armR, 0, armRz).turn("foreR", foreR, 0, 0);
      p.turn("mast", -bow - armR - foreR - 58 * carry + mast, 0, -armRz * (1 - carry) * 0.4F);
      for (String d : SIDES) {
         p.turn("cone" + d, 10 * sin(age * 0.11F + (d.equals("L") ? 0 : 1)) + 58 * carry, 0, 7 * sin(age * 0.09F));
      }
      for (int i = 0; i < HEAPS.length; i++) {
         float k = big * (1 + 0.025F * sin(age * 0.07F + i * 1.3F));
         p.size("w_" + HEAPS[i], k, k, k).size("b_" + HEAPS[i], k * 1.02F, k * 1.02F, k * 1.02F).hide((black ? "w_" : "b_") + HEAPS[i]);
      }
      if (big < (act == GateD8Warning.POUR ? 0.75F : 0.45F)) {
         for (int i = 1; i < HEAPS.length; i++) {
            p.hide("w_" + HEAPS[i]).hide("b_" + HEAPS[i]);
         }
         p.hide("light").hide("brow");
         if (dying <= 0) {
            p.hide("mast").hide("coneL").hide("coneR");
         }
      }
      float l = Math.max(0.05F, light + (black ? 0.35F : 0));
      p.size("light", 1, l, 1);
      if (l < 0.3F) {
         p.hide("light");
      }
      for (int i = 0; i < 3; i++) {
         // it falls and falls
         float f = (age * 0.09F + i / 3.0F) % 1;
         p.size("rain" + i, 1 + 0.12F * f, Math.max(0.05F, rain * (0.72F + 0.3F * f)), 1 + 0.12F * f).turn("rain" + i, 0, age * 2 + i * 40, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "storm" -> {
            GateD8Clouds.lies(prop.position());
            storm(p, age, state);
         }
         case "boat" -> boat(prop, p, age, state, since, false);
         case "ferry" -> boat(prop, p, age, state, since, true);
         case "ropes0", "ropes1" -> {
            for (int i = 0; i < 9; i++) {
               float gone = state == 0 ? 0 : since - (i == 8 ? GateD8.FERRY - GateD8.SLIPS : i * GateD8.APART);
               if (gone > 0) {
                  float k = 1 - ramp(gone, 0, 9);
                  p.move("r" + i, 0, -1.6F * (1 - k), 0).size("r" + i, 1, Math.max(0.02F, k), 1);
                  if (gone > 9) {
                     p.hide("r" + i);
                  }
               } else {
                  p.turn("r" + i, 0.5F * sin(age * 0.7F + i) * Math.max(0, sin(age * 0.04F + i * 2)), 0, 0);
               }
            }
         }
         case "cones" -> {
            float k = state == 0 ? 0 : ramp(since, 0, 46);
            for (int i = 0; i < 2; i++) {
               p.turn("cone" + SIDES[i], 6 * sin(age * 0.045F + i) * (1 - k), age * 0.4F * (1 - k), 8 * sin(age * 0.037F + i * 2) * (1 - k)).move("cone" + SIDES[i], 0, -11.0F * k, 0);
               if (k >= 1) {
                  // folded, on the boards
                  p.size("cone" + SIDES[i], 1, 1 - 0.8F * ramp(since, 46, 56), 1).move("cone" + SIDES[i], 0, -4.2F * ramp(since, 46, 56), 0);
               }
            }
         }
         case "bolt" -> bolt(p, age, state, since);
         case "swell" -> {
            int up = GateD8Storm.CREEPS, down = up + GateD8Storm.STANDS;
            float creep = ramp(since, 0, up), high = hold(since, up - 3, up + 5, down, down + GateD8Storm.SINKS);
            float s = 0.8F + 0.2F * high;
            p.move("cloud", 0, -4.6F + 2.0F * creep + 2.7F * high + 0.12F * sin(since * 0.3F) * high, 0).turn("cloud", 0, since * 0.35F, 0).size("cloud", 1, s, 1);
            if (since > down + GateD8Storm.SINKS - 1) {
               p.hide("cloud");
            }
            if (since > up + 2) {
               p.hide("rim");
            } else {
               p.size("rim", 1, 1 + 2 * creep, 1);
            }
         }
         case "hail" -> {
            for (int i = 0; i < 7; i++) {
               float at = 24 + (i == 0 ? 0 : (i % 3) * 1.5F), k = Math.min(1, since / at), out = ramp(since, at, at + 5);
               p.move("i" + i, 0, 17 * (1 - k * k), 0).turn("i" + i, since * 11, since * 7, 0).size("i" + i, 1 + 0.6F * out, Math.max(0.03F, 1 - out), 1 + 0.6F * out);
               if (out >= 1) {
                  p.hide("i" + i);
               }
            }
            float b = hold(since, 23, 26, 34, 43);
            p.size("bits", 0.4F + 0.7F * ramp(since, 23, 30), Math.max(0.02F, b * 1.6F), 0.4F + 0.7F * ramp(since, 23, 30));
            if (b <= 0.02F) {
               p.hide("bits");
            }
         }
         case "case" -> p.turn("ticket", state == 0 ? 3 * sin(age * 0.12F) : 0, 0, 0).move("ticket", 0, state == 0 ? 0 : 0.28F * ramp(since, 0, 14), 0);
         default -> {
         }
      }
   }

   private static void storm(DeepArt.Pose p, float age, int state) {
      for (int i = 0; i < 5; i++) {
         // now here, now there
         float beat = (age * 0.021F + i * 0.37F) % 1, on = beat < (state == 1 ? 0.10F : 0.045F) ? 1 : 0;
         if (on > 0 && state != 2 && (int)(age * 0.7F) % 3 != 0) {
            p.size("f" + i, 1, 1, 1);
         } else {
            p.hide("f" + i);
         }
      }
   }

   private static void boat(FloorProp prop, DeepArt.Pose p, float age, int state, float since, boolean ferry) {
      boolean sails = state % 10 == 1;
      int paint = state / 10 % 3, id = Math.round(prop.getYRot()) + paint * 40;
      for (int i = 0; i < 3; i++) {
         if (i != paint) {
            p.hide("paint" + i);
         }
      }
      float out = sails ? ramp(since, 6, 34) : 0, tug = Math.max(0, sin(age * 0.022F + id)) * (sails ? 0 : 1), f = ferry ? 0.45F : 1;
      for (int i = 0; i < (ferry ? 2 : 1); i++) {
         float k = Math.max(0.03F, out);
         p.size("sail" + i, 1, k, 0.3F + 0.7F * k + 0.05F * sin(age * 0.2F + i));
         if (out <= 0) {
            p.hide("sail" + i);
         } else {
            p.size("furl" + i, 1, 1 - 0.6F * out, 1 - 0.6F * out);
         }
         p.turn("flag" + i, 0, 16 * sin(age * 0.13F + i + id), 6 * sin(age * 0.17F));
      }
      p.turn("bell", ferry && sails ? 24 * sin(since * 0.4F) * hold(since, 0, 4, 60, 100) : 3 * sin(age * 0.04F), 0, 0);
      float bob = 0.12F * sin(age * 0.045F + id) * f + 0.28F * tug * f, pitch = (2.0F * sin(age * 0.04F + id * 1.7F) - 4.5F * tug) * f, roll = 3.0F * sin(age * 0.033F + id * 0.6F) * f;
      float x = 0, y = bob, z = 0, turn = 0;
      if (sails) {
         // first a little up and off, then round to the west, then away
         float go = Math.max(0, since - 14), v = ferry ? 0.42F : 0.55F, far = go < 60 ? v * go * go / 120 : v * (go - 30);
         float yaw = prop.getYRot(), to = 90 - 6 * sin(id * 0.7F), by = net.minecraft.util.Mth.wrapDegrees(to - yaw) * ramp(since, 10, ferry ? 90 : 64);
         double a = Math.toRadians(to), r = Math.toRadians(yaw), wx = -Math.sin(a) * far, wz = Math.cos(a) * far;
         // west over the harbour: high enough for its masts
         y += (ferry ? 5 : 11) * ramp(since, 4, 70) + 0.03F * far;
         x = (float)(wx * Math.cos(r) + wz * Math.sin(r));
         z = (float)(-wx * Math.sin(r) + wz * Math.cos(r));
         turn = -by;
         pitch -= 7 * hold(since, 6, 30, 60, 110);
         roll += 8 * hold(since, 10, 30, 50, 80) * Math.signum(by);
      }
      p.move("boat", x, y, z).turn("boat", pitch, turn, roll);
   }

   private static void bolt(DeepArt.Pose p, float age, int state, float since) {
      float at = state == 2 ? 0 : GateD8Storm.HELD, lit = hold(since, at - 0.5F, at, at + 3, at + 11) * (since > at + 4 && (int)since % 3 == 0 ? 0.35F : 1);
      if (since < at) {
         float k = 0.6F + 0.4F * Math.abs(sin(since * 1.3F));
         p.size("lead", k * 1.4F, 1, k * 1.4F).hide("bolt").hide("flare").turn("foot", 0, age * 5, 0);
         if (state == 1) {
            p.hide("foot");
         }
      } else {
         p.hide("lead").hide("foot");
         if (lit < 0.05F) {
            p.hide("bolt").hide("flare");
         } else {
            float w = state == 2 ? 1.8F : 1;
            p.size("bolt", w, 1, w).size("flare", w * (0.6F + 0.8F * lit), Math.max(0.1F, lit) * w, w * (0.6F + 0.8F * lit)).turn("bolt", 0, (int)(since / 3) * 50, 0);
         }
      }
   }

   // ---------------------------------------------------------------- its air

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   /** How black it is, 0 to 1, and how golden. */
   private static float black() {
      return switch (mood()) {
         case GateD8.BLACK -> ramp(moodSince(), 0, 40);
         case GateD8.CLEARS -> 0.6F * (1 - ramp(moodSince(), 0, 70));
         default -> 0;
      };
   }

   private static float gold() {
      return switch (mood()) {
         case GateD8.CLEARS -> 0.45F * ramp(moodSince(), 10, 80);
         case GateD8.GOLD -> 0.45F + 0.55F * ramp(moodSince(), 0, 80);
         default -> 0;
      };
   }

   private static int blend(int day, int night, int gold) {
      return GateSky.mix(GateSky.mix(day, night, black()), gold, gold());
   }

   @Override
   void sky(GateSky sky) {
      boolean red = red();
      int low = blend(0xB4B8D0, 0x545C7C, 0xE8BCA8), rim = blend(red ? 0xE89890 : 0xF2CDB4, red ? 0x8A5C70 : 0x7C84A4, 0xFFC888), mid = blend(red ? 0xB08098 : 0xA9BEDA, red ? 0x503C58 : 0x4A5678, 0xE8A890), top = blend(red ? 0x5A4A78 : 0x5C86BC, red ? 0x281E38 : 0x263050, 0x5A6CAE);
      sky.dome(low, low, rim, mid, top, top);
      float g = gold(), b = black();
      if (g > 0.5F) {
         sky.stars(500, (int)(0x90 * (g - 0.5F)) << 24 | 0xFFF4E0, 0.24);
      }
      // the sun, low in the west, where they want to go
      int sun = GateSky.mix(0xFFFFE8C4, 0xFFFFF0C8, g);
      sky.disc(90, 7 - 3 * g, 3.6 + 0.8 * g, GateSky.mix(sun, 0x40C0A8B0, b), 26 + 16 * g, GateSky.mix(0x88FFC890, 0x10A090A8, b));
      // long thin clouds before it, then heaps
      sky.bank(9, 10.2, 1.0, blend(0x38FFE4CC, 0x406A7290, 0x60FFB070), 0.05, 2);
      sky.bank(15, 16.6, 1.6, blend(0x28FFF0E4, 0x38606888, 0x48FF9C78), 0.08, 9);
      sky.bank(-30, 3.0, 2.6, blend(0x90D8CCD8, 0xA0687090, 0x90F4B49C), 0.06, 5);
      sky.bank(-40, 0.6, 2.0, blend(0xFFDCD2DC, 0xFF6C7494, 0xFFF0C0A8), 0.1, 13);
      sky.bank(-60, -3.0, 1.6, blend(0xFFE8DEE2, 0xFF7E86A4, 0xFFF8D0B4), 0.14, 21);
      sky.bank(-90, -9, 2.2, blend(0xFFDAD4E2, 0xFF747C9C, 0xFFF0C2AC), 0.10, 33);
      sky.bank(-90, -19, 3.0, blend(0xFFCED0E4, 0xFF6A7294, 0xFFE8B6A8), 0.07, 47);
      double gone = mood() == GateD8.GOLD ? 1 : mood() == GateD8.CLEARS ? ramp(moodSince(), 0, 150) : 0;
      GateD8Clouds.draw(sky, blend(0xFFA9AFCE, 0xFF565F82, 0xFFD69E9C), blend(0xFFD6D3E4, 0xFF7780A0, 0xFFF0BEA8), blend(0xFFFBF3F0, 0xFFA0A8C2, 0xFFFFE6C4), blend(0xFFFFE4C8, 0xFFA8A8BC, 0xFFFFDC9C), mood() == GateD8.BLACK ? b : 0, gone);
   }

   @Override
   int fog() {
      return blend(red() ? 0xD8A0A0 : 0xDCD2DC, 0x6C7494, 0xF4C8AC) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 110;
   }

   @Override
   float fogFar() {
      return 420;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      GateRoll.Roll roll = roll();
      float dim = (roll != null && roll.twist() == GateRoll.Twist.DARKNESS && mood() < GateD8.CLEARS ? 0.62F : 1) * (1 - 0.3F * black()), g = gold();
      colours.set((0.74F + 0.28F * lit + 0.12F * g) * dim, (0.70F + 0.24F * lit + 0.02F * g) * dim, (0.76F + 0.08F * lit - 0.14F * g) * dim);
   }
}
