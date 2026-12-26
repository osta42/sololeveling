package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateA4Air;
import com.sololeveling.GateA4Creature;
import com.sololeveling.GateA4Creatures.Foldling;
import com.sololeveling.GateA4Creatures.Hod;
import com.sololeveling.GateA4Creatures.Lintel;
import com.sololeveling.GateA4Elites.OldScaffold;
import com.sololeveling.GateA4Elites.WindingStair;
import com.sololeveling.GateA4Ostrand;
import com.sololeveling.GateLord;
import java.util.function.IntPredicate;
import net.minecraft.util.Mth;

/** How the household of gate a4 and Ostrand move. Nothing here asks the game anything, so poses can be drawn without one. */
final class GateA4Poses {
   private static final float U = 1 / 16F, L = 1.15F / 16;
   private static final String[] SIDES = {"R", "L"}, LEGS = {"A", "B", "C", "D"};

   private GateA4Poses() {
   }

   private static float ramp(float t, float from, float to) {
      return DeepArt.ramp(t, from, to);
   }

   private static float hold(float t, float a, float b, float c, float d) {
      return DeepArt.hold(t, a, b, c, d);
   }

   private static float sin(float t) {
      return Mth.sin(t);
   }

   static void pose(IntPredicate flag, int phase, int id, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      step *= Mth.TWO_PI;
      if (act == FloorMob.SLEEP) {
         t = 0;
      }
      switch (shape) {
         case "foldling" -> foldling(id, p, age, act, t, walk, dying);
         case "lintel" -> lintel(id, p, age, act, t, walk, step, dying);
         case "hod" -> hod(flag, id, p, age, act, t, walk, step, dying);
         case "scaffold" -> scaffold(id, p, age, act, t, walk, step, dying);
         case "stair" -> stair(flag, id, p, age, act, t, walk, step, dying);
         case "ostrand" -> ostrand(flag, phase, p, age, act, t, walk, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- Foldling

   private static void foldling(int id, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float open = act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 4, 18) : dying > 0 ? ramp(dying, .1F, .55F) : 0;
      if (open > 0) {
         // a sheet, creased across and along; folded together it is gone, and the swift is there
         float f = 1 - open;
         for (int k = 0; k < 4; k++) {
            int dx = k % 2 == 0 ? -1 : 1, dz = k < 2 ? -1 : 1;
            p.turn("q" + k, dz * 62 * f, 0, dx * 74 * f);
         }
         p.size("flat", 1 - .4F * f, 1 - .4F * f, 1 - .4F * f).turn("flat", dying > 0 ? 30 * sin(age * .2F) : 0, id * 37 + (dying > 0 ? age * 7 : 0), act == FloorMob.SLEEP ? .8F * sin(age * .3F + id) : 0);
         if (act == FloorMob.WAKE) {
            p.move("flat", 0, .4F * f, 0);
         }
         if (open < .5F) {
            float s = 1 - open * 2;
            p.size("body", s, s, s);
            p.size("flat", open * 2, open * 2, open * 2);
         } else {
            p.hide("body");
         }
         return;
      }
      p.hide("flat");
      float beat = sin(age * .55F + id), glide = hold((age + id * 13) % 90, 30, 40, 62, 74), up = 34 * beat * (1 - glide) + 9 * glide;
      float narrow = 0, bank = 16 * sin(age * .035F + id);
      switch (act) {
         case Foldling.DART -> {
            narrow = ramp(t, 0, 9);
            bank = t > 15 ? (t - 15) * 48 : 3 * sin(age * 2.4F);
            up = 0;
         }
         case Foldling.CUT -> {
            bank = 58 * ramp(t, 0, 7);
            up = 6 + 5 * sin(age * 1.9F);
         }
         case GateA4Creature.OPEN -> {
            // crumpled on the floor
            float c = ramp(t, 0, 6) * (1 - ramp(t, 40, 45));
            p.turn("body", 24 * c, 20 * c, 34 * c + 4 * sin(age * .9F)).move("body", 0, -.26F * c, 0).turn("wL", 40 * c, 30 * c, 96 * c).turn("wR", -30 * c, 34 * c, -70 * c).turn("tL", 0, 0, 80 * c).turn("tR", 0, 0, -86 * c).turn("head", 40 * c, 25 * c, 0);
            return;
         }
         case FloorMob.REEL -> {
            p.turn("body", -28 * hold(t, 0, 3, 8, 15), 0, 0);
            up = 50;
         }
         default -> {
         }
      }
      p.turn("body", 0, 0, bank).turn("wL", 0, 74 * narrow, up * (1 - narrow)).turn("wR", 0, -74 * narrow, -up * (1 - narrow)).turn("tL", 0, 0, (beat * 20 + 6) * (1 - narrow) - 8).turn("tR", 0, 0, -(beat * 20 + 6) * (1 - narrow) + 8);
      p.turn("tail", 6 * sin(age * .3F), 9 * sin(age * .19F), 0).turn("head", -5 * sin(age * .2F), 0, 0);
   }

   // ---------------------------------------------------------------- Lintel

   private static void lintel(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), door = 14 + 8 * sin(age * .11F + id) + 14 * walk * Math.abs(s), lean = 0;
      p.turn("jL", 20 * s * walk, 0, 0).turn("jR", -20 * s * walk, 0, 0).turn("body", 0, 9 * s * walk, 3 * s * walk).move("body", 0, 1.4F * U * walk * Math.abs(s), 0);
      boolean wind = false;
      switch (act) {
         case FloorMob.SLEEP -> door = 0;
         case FloorMob.WAKE -> {
            door *= ramp(t, 6, 20);
            p.move("body", 0, .1F * hold(t, 0, 5, 8, 13), 0).turn("body", 0, 0, 4 * sin(t * 1.1F) * (1 - ramp(t, 10, 24)));
         }
         case Lintel.SHUT -> {
            door = 0;
            float f = ramp(t, 0, 6);
            p.move("body", 0, -1.6F * U * f, 0).turn("jL", -8 * f, 0, 6 * f).turn("jR", -8 * f, 0, -6 * f).turn("body", 5 * f, 0, 0);
         }
         case Lintel.SLAM -> {
            door = 128 * hold(t, 0, 10, 12, 14.5F);
            lean = -12 * hold(t, 0, 10, 12, 14) + 20 * hold(t, 12, 14.5F, 17, 25);
         }
         case Lintel.COME -> {
            door = 150 * ramp(t, 0, 8) * (1 - ramp(t, 46, 56));
            lean = 7 * hold(t, 4, 12, 22, 30);
            wind = t < 24;
         }
         case GateA4Creature.OPEN -> {
            float f = ramp(t, 0, 4) * (1 - ramp(t, 34, 44));
            door = 165 * f + 6 * sin(age * .8F) * f;
            lean = -15 * f;
            p.turn("body", 0, 0, 7 * f * sin(age * .23F));
         }
         case FloorMob.REEL -> {
            lean = -14 * hold(t, 0, 3, 8, 15);
            door = 60;
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the keystone, the jambs; and the door stands there a moment longer, and falls
         float key = ramp(dying, 0, .25F), fall = ramp(dying, .15F, .5F), last = ramp(dying, .7F, 1);
         p.move("key", 0, -2.45F * key * key, .4F * key).turn("key", 80 * key, 0, 30 * key).turn("jL", 0, 0, 84 * fall).turn("jR", 0, 0, -84 * fall).move("jL", .5F * fall, -2.2F * fall, 0).move("jR", -.5F * fall, -2.2F * fall, 0).move("top", 0, -2.2F * fall * fall, -.4F * fall).turn("top", -20 * fall, 0, 0);
         p.turn("door", 88 * last, 0, 0).move("door", 0, -1.16F * last, .4F * last);
         if (dying > .15F) {
            p.hide("sky");
         }
         return;
      }
      p.turn("body", lean, 0, 0).turn("door", 0, -door, 0);
      if (door < 1) {
         p.hide("sky");
      }
      if (wind) {
         p.move("wind", 0, 0, (t * .5F % 1.6F) * .5F).size("wind", 1, 1, 1 + 14 * (t * .5F % 1.6F));
      } else {
         p.move("wind", 0, .3F * sin(age * .4F), 0);
      }
   }

   // ---------------------------------------------------------------- Hod

   private static void hod(IntPredicate flag, int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step * 1.3F), c = Mth.cos(step * 1.3F), back = 0;
      p.turn("legL", 34 * s * walk, 0, 0).turn("legR", -34 * s * walk, 0, 0).turn("lowL", 30 * Math.max(0, -c) * walk, 0, 0).turn("lowR", 30 * Math.max(0, c) * walk, 0, 0);
      p.move("body", 0, 1.4F * U * Math.abs(c) * walk, 0).turn("body", 5 * walk, 0, 4 * s * walk).turn("trough", 2 * sin(age * .13F + id), 0, -5 * s * walk);
      for (int k = 0; k < 4; k++) {
         p.turn("rag" + k, 14 * sin(age * .32F - k * 1.1F + id) - 12 * walk, 0, 9 * sin(age * .27F - k));
      }
      boolean empty = flag.test(Hod.EMPTY);
      switch (act) {
         case FloorMob.SLEEP -> {
            p.move("body", 0, -11 * U, 0).turn("legL", -72, 0, 14).turn("legR", -72, 0, -14).turn("lowL", 118, 0, 0).turn("lowR", 118, 0, 0);
         }
         case FloorMob.WAKE -> {
            float f = 1 - ramp(t, 4, 18);
            p.move("body", 0, -11 * U * f, 0).turn("legL", -72 * f, 0, 14 * f).turn("legR", -72 * f, 0, -14 * f).turn("lowL", 118 * f, 0, 0).turn("lowR", 118 * f, 0, 0).turn("trough", 0, 0, 9 * sin(t * 1.1F) * (1 - ramp(t, 12, 20)));
         }
         case Hod.LAY -> back = -34 * hold(t, 0, 10, 12, 14.5F) + 50 * hold(t, 12, 14.5F, 16, 24);
         case Hod.THREE -> {
            back = -44 * hold(t, 8, 20, 22, 24.5F) + 66 * hold(t, 22, 24.5F, 27, 38);
            p.move("body", 0, -2 * U * Math.abs(sin(t * .4F)) * (1 - ramp(t, 18, 22)), 0);
         }
         case Hod.TIP -> {
            back = 118 * hold(t, 5, 16, 20, 24) - 16 * hold(t, 0, 4, 5, 8);
            p.turn("legL", -12, 0, 10).turn("legR", -12, 0, -10);
         }
         case Hod.RUN -> p.turn("trough", 24 + 6 * sin(age * 1.2F), 0, 8 * sin(age * .9F));
         case GateA4Creature.OPEN, FloorMob.REEL -> back = -30 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      p.turn("trough", back, 0, 0).turn("body", back * .18F, 0, 0);
      if (empty) {
         p.hide("load");
      }
      if (dying > 0) {
         float f = ramp(dying, 0, .4F), fold = ramp(dying, .4F, 1);
         p.turn("trough", 0, 0, 170 * f).move("load", 0, -4.5F * ramp(dying, .3F, 1), 0).size("load", 1, 1 + f, 1);
         p.move("body", 0, -16 * U * fold, 0).turn("legL", -80 * fold, 0, 26 * fold).turn("legR", -80 * fold, 0, -26 * fold).turn("lowL", 130 * fold, 0, 0).turn("lowR", 130 * fold, 0, 0);
      }
   }

   // ---------------------------------------------------------------- Old Scaffold

   private static void scaffold(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float drop = 0, fold = 0, bridge = 0, shake = 0, level = 0;
      for (int k = 0; k < 4; k++) {
         int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
         float s = sin(step * .8F + (k == 0 || k == 3 ? 0 : Mth.PI)), lift = Math.max(0, Mth.cos(step * .8F + (k == 0 || k == 3 ? 0 : Mth.PI))) * walk;
         float up = 0;
         if (act == OldScaffold.FEET) {
            // leg after leg goes high, and comes down
            float at = t - 6 - k * 12;
            up = hold(at, 0, 11, 14, 18);
         }
         p.turn("l" + LEGS[k], (20 * s * walk - 16 * lift) + -sz * 52 * up, 0, sx * 34 * up).turn("k" + LEGS[k], 26 * lift + sz * 40 * up, 0, -sx * 30 * up);
      }
      p.move("body", 0, 2.4F * U * Math.abs(sin(step * .8F)) * walk, 0).turn("body", 0, 0, 2.6F * sin(step * .8F) * walk + .6F * sin(age * .05F));
      p.turn("d2", 0, 0, 2.2F * sin(age * .07F) + 3 * walk * sin(step * .8F - 1)).turn("lamp", 10 * sin(age * .08F) + 20 * walk * sin(step * .8F), 0, 9 * sin(age * .063F));
      for (int k = 0; k < 3; k++) {
         p.turn("b" + k, 9 * sin(age * .11F + k * 2) - 12 * walk, 0, 8 * sin(age * .09F + k));
      }
      switch (act) {
         case FloorMob.SLEEP -> fold = 0;
         case FloorMob.WAKE -> {
            shake = 1 - ramp(t, 20, 40);
            drop = -4 * hold(t, 6, 20, 26, 40);
         }
         case OldScaffold.GANGWAY -> {
            float up = hold(t, 0, 17, 22, 26);
            bridge = ramp(t, 21, 26) * (1 - ramp(t, 34, 46));
            level = 5 * hold(t, 22, 26, 28, 40) - 7 * up;
            p.turn("body", -7 * up + 5 * hold(t, 22, 26, 28, 40), 0, 0);
            if (t < 22) {
               p.turn("bridge", -7 * up + 1.4F * sin(age * 2.2F) * up, 0, 0);
            }
         }
         case OldScaffold.FEET -> p.turn("body", 3 * sin(t * .13F), 0, 4 * sin(t * .26F));
         case OldScaffold.HOUSE -> fold = hold(t, 2, 20, 35, 39);
         case OldScaffold.TOOLS -> shake = hold(t, 0, 5, 24, 34);
         case GateA4Creature.OPEN -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 32, 40));
            drop = -11 * f;
            p.turn("body", 6 * f, 0, 4 * f * sin(age * .2F));
         }
         case FloorMob.REEL -> p.turn("body", -7 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      if (shake > 0) {
         p.turn("body", 0, 2.4F * shake * sin(age * 2.7F), 2.8F * shake * sin(age * 3.1F));
      }
      if (drop != 0) {
         p.move("body", 0, drop * U, 0);
         for (int k = 0; k < 4; k++) {
            int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
            p.turn("l" + LEGS[k], sz * drop * 1.6F, 0, -sx * drop * 1.6F).turn("k" + LEGS[k], -sz * drop * 2.6F, 0, sx * drop * 2.6F);
         }
      }
      if (fold > 0) {
         p.size("d1", 1, 1 - .2F * fold, 1).move("d1", 0, -11 * U * fold, 0).move("d2", 0, -11 * U * fold, 0).turn("bridge", -5 * fold, 0, 0);
         for (int k = 0; k < 4; k++) {
            int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
            p.turn("l" + LEGS[k], -sz * 66 * fold, 0, sx * 40 * fold).turn("k" + LEGS[k], sz * 118 * fold, 0, -sx * 30 * fold);
         }
         p.move("body", 0, -14 * U * hold(t, 4, 18, 22, 25), 0);
      }
      // the gangway: folded up in two; down, it opens over the whole lane
      p.turn("bridge", (90 - level) * bridge, 0, 0).turn("fold", 176 * (1 - bridge), 0, 0).move("bridge", 0, -42 * U * bridge, 0);
      if (dying > 0) {
         float first = ramp(dying, 0, .3F), all = ramp(dying, .3F, .75F), last = ramp(dying, .7F, 1);
         p.turn("body", 12 * first, 0, -10 * first).move("body", 0, -46 * U * all, 0);
         p.move("d1", 0, -14 * U * all, 0).move("d2", 0, -29 * U * all, 0).turn("d1", 0, 14 * all, 3 * all).turn("d2", 0, -20 * all, -3 * all);
         for (int k = 0; k < 4; k++) {
            int sx = k % 2 == 0 ? -1 : 1, sz = k < 2 ? 1 : -1;
            p.turn("l" + LEGS[k], -sz * 66 * all, 0, sx * 62 * all).turn("k" + LEGS[k], sz * 20 * all, 0, 0);
         }
         p.turn("bridge", 80 * all, 0, 0).move("lamp", 0, 40 * U * all * (1 - last) + 14 * U * last, 0);
         if (dying > .92F) {
            p.mode("lamp", 1);
         }
      }
   }

   // ---------------------------------------------------------------- the Winding Stair

   private static void stair(IntPredicate flag, int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float per = 25.7F, turn = -step * 40 - age * .35F, loose = 0, sink = 0, tight = 0;
      boolean lash = false;
      switch (act) {
         case FloorMob.SLEEP -> turn = 0;
         case FloorMob.WAKE -> {
            turn = -240 * ramp(t, 8, 40);
            per = 12 + 13.7F * ramp(t, 0, 34);
         }
         case WindingStair.UNWIND -> {
            tight = ramp(t, 0, 20);
            per = 25.7F - 15 * tight;
            turn -= 200 * tight * tight;
         }
         case GateA4Creature.OPEN -> {
            // unwound: every step stands off from the next, and hangs
            float out = hold(t, 0, 3, 46, 55);
            loose = out;
            turn += 420 * ramp(t, 0, 7);
         }
         case WindingStair.RAIL -> {
            lash = t > 5 && t < 25;
            turn = 0;
            float back = hold(t, 0, 9, 11, 14), over = ramp(t, 11, 16);
            p.turn("lash", 0, -60 * back - 58 * (t < 11 ? 0 : 1) + 116 * over, 0).size("lash", 1, 1, .25F + .75F * ramp(t, 5, 13) * (1 - ramp(t, 18, 25)));
         }
         case WindingStair.UPSTAIRS -> {
            for (int i = 0; i < 14; i++) {
               // step after step comes down on its place
               p.move("s" + i, 0, 7 * U * sin(Math.clamp((t - 2 - i * 2.2F) / 10, 0, 1) * Mth.PI), 0);
            }
         }
         case WindingStair.DOWN -> {
            sink = t < WindingStair.UP ? ramp(t, 2, WindingStair.GONE) : 1 - ramp(t, WindingStair.UP - 1, WindingStair.UP + 4);
            turn -= 620 * ramp(t, 0, WindingStair.GONE) - 500 * ramp(t, WindingStair.UP, WindingStair.UP + 12);
         }
         case FloorMob.REEL -> p.turn("screw", -12 * hold(t, 0, 3, 8, 15), 0, 0);
         default -> {
         }
      }
      p.turn("screw", 5 * walk, turn, 2 * sin(age * .06F + id)).move("screw", 0, -98 * U * sink, 0);
      for (int i = 0; i < 14; i++) {
         float y = 0, droop = 0, a = i * per;
         if (loose > 0) {
            a = i * (per + 5 * loose);
            droop = (15 + 9 * sin(age * .3F + i)) * loose;
            y = -i * .6F * U * loose;
         }
         if (dying > 0) {
            float f = ramp(dying, .1F, .8F);
            y = -(i * 5.6F - i * .22F) * U * f;
            a = i * per + 160 * f * (1 - i / 14F);
            if (i > 0) {
               p.hide("curl");
            }
         }
         p.turn("s" + i, droop, a, 0).move("s" + i, 0, y, 0);
      }
      if (dying > 0) {
         p.size("newel", 1, 1 - .88F * ramp(dying, .1F, .8F), 1);
      }
      if (!lash) {
         p.hide("lash");
      } else {
         p.hide("curl");
      }
      if (sink > .99F || flag.test(WindingStair.UNDER) && act != WindingStair.DOWN) {
         p.hide("screw");
      }
   }

   // ---------------------------------------------------------------- Ostrand

   private static void ostrand(IntPredicate flag, int phase, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      if (flag.test(GateA4Ostrand.AWAY)) {
         p.hide("body").hide("swing").hide("sheet").hide("sky").hide("draft").hide("inks");
         return;
      }
      float slow = age * .07F, wind = 1, spread = 0, headX = 3 * sin(slow * .7F), headY = 9 * sin(slow * .43F), bodyX = 3 + 9 * walk, bodyY = 0, bodyZ = 2 * sin(slow * .6F), high = .12F * sin(slow);
      float sX = 0, sY = 0, sZ = 0, fX = 0, fY = 0, qX = 2 * sin(slow), qY = 0, qZ = 0, long_ = 1;
      float pX = 0, pY = 0, pZ = 0, lX = 8 * sin(age * .09F) - 16 * walk, lZ = 6 * sin(age * .075F);
      boolean edge = false, swing = false, sheet = false, sky = false, held = true, line = true;
      float draft = 0, there = 1;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            draft = act == FloorMob.SLEEP ? 0 : ramp(t, 0, 16);
            there = act == FloorMob.SLEEP ? 0 : ramp(t, 16, 28);
         }
         case GateA4Ostrand.DRAWN -> {
            draft = ramp(t, 0, 18) * (1 - ramp(t, 28, 34));
            there = ramp(t, 18, 32);
         }
         case GateA4Ostrand.FOLD -> {
            there = 1 - ramp(t, 4, 16);
            draft = hold(t, 6, 14, 22, 29);
            high = 6 * ramp(t, 16, 30);
         }
         case GateA4Ostrand.RULE -> {
            // level, from his one side to the other, and back
            float one = ramp(t, GateA4Ostrand.RULE1 - 4, GateA4Ostrand.RULE1 + 2), two = ramp(t, GateA4Ostrand.RULE2 - 4, GateA4Ostrand.RULE2 + 2), three = ramp(t, GateA4Ostrand.RULE3 - 4, GateA4Ostrand.RULE3 + 2);
            boolean thrice = t > GateA4Ostrand.RULE2 + 13;
            float in = ramp(t, 0, 9) * (1 - ramp(t, thrice ? GateA4Ostrand.RULE3 + 4 : GateA4Ostrand.RULE2 + 7, thrice ? GateA4Ostrand.RULE3 + 12 : GateA4Ostrand.RULE2 + 13));
            bodyY = (78 - 150 * one + 150 * two - (thrice ? 150 * three : 0)) * in;
            qX = 84 * in;
            qY = -20 * in;
            fX = -18 * in;
            bodyX = 12 * in;
            long_ = 1 + .66F * in;
            edge = in > .5F;
            spread = 16 * in;
         }
         case GateA4Ostrand.SQUARE -> {
            boolean stuck = flag.test(GateA4Ostrand.STUCK);
            float up = hold(t, 0, 16, 21, 25), down = t < 21 ? 0 : stuck ? ramp(t, 21, 25) : ramp(t, 21, 25) * (1 - ramp(t, 27, 40));
            sX = -96 * up + 10 * down;
            qX = -26 * up + 92 * down;
            fX = -20 * up;
            bodyX = -14 * up + 30 * down;
            bodyY = -14 * down;
            long_ = 1 + .95F * Math.max(up * .3F, down);
            edge = t > 6 && t < 28;
            spread = 26 * up - 14 * down;
            headX = 14 * down;
            if (stuck) {
               // he pulls at it
               bodyX += 5 * sin(t * .8F);
               bodyZ += 3 * sin(t * .55F);
               pX = -46 * down;
               pY = -26 * down;
            }
         }
         case GateA4Ostrand.PLUMB -> {
            float over = GateA4Ostrand.SWINGS + 2 * GateA4Ostrand.TURN_TICKS, up = hold(t, 0, 16, over + 4, over + 14);
            pX = -112 * up;
            pZ = -14 * up;
            swing = t >= GateA4Ostrand.SWINGS - 2 && t < over;
            line = !swing && t < over;
            lX = t < GateA4Ostrand.SWINGS ? 30 * ramp(t, 8, 20) * sin(t * .7F) : 0;
            lZ = t < GateA4Ostrand.SWINGS ? 30 * ramp(t, 8, 20) * Mth.cos(t * .7F) : 0;
            float a = (float)GateA4Ostrand.bob(t, 0);
            p.turn("swing", 2 * sin(t * .3F), -a, 0);
            bodyX = -4 * up;
            bodyZ = swing ? 7 * sin(-a * Mth.DEG_TO_RAD) : 0;
            if (t > over) {
               pX += -40 * hold(t, over, over + 5, over + 12, over + 20);
               headX = -20 * hold(t, over, over + 5, over + 14, over + 22);
            }
         }
         case GateA4Ostrand.COLONNADE -> {
            // three taps with the foot of the square
            float tap = Math.abs(sin(t * .36F)) * (1 - ramp(t, 22, 28));
            sX = -34 * tap;
            p.move("square", 0, 9 * L * tap, 0);
            pX = -120 * hold(t, 14, 24, 32, 40);
            headX = -16 * hold(t, 14, 24, 32, 40);
            spread = 12 * hold(t, 14, 24, 32, 40);
         }
         case GateA4Ostrand.STRIKEOUT -> {
            float out = hold(t, 0, 9, 48, 58);
            sX = -82 * out;
            fX = -14 * out;
            qX = 76 * out;
            qZ = 24 * out * sin(t * .5F);
            bodyY = 13 * out * sin(t * .5F);
            headX = 9 * out;
            headY = 0;
         }
         case GateA4Ostrand.ELEVATION -> {
            float push = ramp(t, 26, 40) * (1 - ramp(t, GateA4Air.WALL_GOES - 14, GateA4Air.WALL_GOES - 2));
            sX = -48 * push;
            pX = -52 * push;
            sY = -14 * push;
            pY = 14 * push;
            bodyX = 24 * push + 3 * push * sin(t * .4F);
            held = push < .4F;
            line = push < .4F;
            spread = -8 * push;
            headX = 12 * push;
         }
         case GateA4Ostrand.ROLL -> {
            float wide = hold(t, 0, 14, 19, 23), shut = hold(t, 19, 23, 27, 36);
            sX = -40 * wide - 66 * shut;
            pX = -40 * wide - 66 * shut;
            sY = 46 * wide - 26 * shut;
            pY = -46 * wide + 26 * shut;
            spread = 34 * wide - 20 * shut;
            bodyX = -9 * wide + 20 * shut;
            line = false;
            sheet = t > 3;
            sheet(p, 16 * (1 - wide) * (t > 19 ? 2 : 1) , ramp(t, 3, 14) * (1 - ramp(t, 30, 38)));
         }
         case GateA4Ostrand.HELD -> {
            float squeeze = 1 + .06F * sin(t * .9F), out = 1 - ramp(t, 36, 46);
            sX = pX = -88 * out;
            sY = -22 * out;
            pY = 22 * out;
            bodyX = 8 * out;
            line = false;
            sheet = t < 44;
            sheet(p, 43, out * squeeze);
            p.turn("sheet", 0, t * 5, 0);
         }
         case GateA4Ostrand.LETGO -> {
            float up = ramp(t, 4, 22), snip = ramp(t, GateA4Ostrand.SNIP - 3, GateA4Ostrand.SNIP + 2);
            sX = -150 * up;
            fX = -18 * up;
            pX = -150 * up;
            headX = -26 * up * (1 - snip) + 20 * snip;
            sky = t < GateA4Ostrand.SNIP;
            if (sky) {
               float w = .4F + 1.2F * up + .3F * sin(age * 1.4F);
               p.size("sky", w, 1, w);
            }
            line = false;
            high += t > GateA4Ostrand.SNIP ? 1.6F * hold(t, GateA4Ostrand.SNIP, GateA4Ostrand.SNIP + 20, 100, GateA4Ostrand.LANDS) : 0;
            spread = 34 * up;
            wind = 1.6F;
         }
         case GateA4Ostrand.KNEEL -> {
            float f = ramp(t, 0, 6) * (1 - ramp(t, 70, 80));
            high = -1.5F * f;
            bodyX = 34 * f;
            headX = 24 * f;
            sX = -58 * f;
            pX = -58 * f;
            sY = -20 * f;
            pY = 20 * f;
            qX = 60 * f;
            line = f < .5F;
            spread = -16 * f;
            p.turn("pen", -58 * f, 0, 0);
         }
         case GateA4Ostrand.OPEN -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 32, 42));
            bodyX = -20 * f;
            bodyZ = 9 * f * sin(age * .25F);
            headX = -14 * f;
            sX = 26 * f;
            sZ = 40 * f;
            pZ = -46 * f;
            spread = 20 * f;
         }
         case GateLord.TURN -> {
            float look = hold(t, 0, 8, 96, 112), out = hold(t, 8, 24, 90, 108);
            headX = -32 * look;
            sZ = 54 * out;
            sX = -30 * out;
            pZ = -58 * out;
            pX = -30 * out;
            spread = 36 * out;
            high += 1.1F * out;
            wind = 1 + 1.4F * out;
         }
         case FloorMob.REEL -> {
            bodyX = -15 * hold(t, 0, 3, 8, 15);
            headX = -16 * hold(t, 0, 3, 8, 15);
         }
         default -> {
         }
      }
      if (dying > 0) {
         death(p, dying, age);
         p.hide("swing").hide("sheet").hide("sky").hide("draft").hide("edge").hide("inks");
         return;
      }
      p.move("body", 0, high, 0).turn("body", bodyX, bodyY, bodyZ).turn("head", headX, headY, 0);
      p.turn("armS", sX, sY, sZ).turn("foreS", fX, fY, 0).turn("square", qX, qY, qZ).size("square", 1, long_, 1);
      p.turn("armP", pX, pY, pZ);
      // the line hangs as a line does, whatever the arm is at
      p.turn("line", -pX - bodyX + lX, 0, lZ - pZ);
      for (int d = 0; d < 2; d++) {
         float w = d == 0 ? -1 : 1;
         for (int i = 0; i < 6; i++) {
            float f = age * .3F * Math.min(wind, 1.3F) - i * .7F + d * .5F;
            p.turn("c" + SIDES[d] + i, (4 * sin(f) - 5 * walk) * wind, 0, -w * (spread * (.55F + i * .1F) + 3 * sin(f * .8F))).turn("e" + SIDES[d] + i, 9 * wind * sin(f - 1.1F) - 8 * walk, 0, 5 * wind * sin(f * .9F - .8F));
         }
         for (int i = 0; i < 3; i++) {
            p.turn("h" + SIDES[d] + i, 9 * wind * sin(age * .27F - i + d) - 14 * walk, 0, 6 * wind * sin(age * .22F - i));
         }
      }
      if (there <= .01F) {
         p.hide("body");
      } else if (there < 1) {
         // out of the lines he steps as a sheet opens
         p.size("body", there, 1, there);
      }
      if (draft > .01F) {
         p.size("draft", 1, act == GateA4Ostrand.FOLD ? draft : Math.max(.02F, draft), 1).move("draft", 0, act == GateA4Ostrand.FOLD ? high : 0, 0);
      } else {
         p.hide("draft");
      }
      if (!edge) {
         p.hide("edge");
      }
      if (!swing) {
         p.hide("swing");
      }
      if (!sheet) {
         p.hide("sheet");
      }
      if (!sky) {
         p.hide("sky");
      }
      if (!held) {
         p.hide("square");
      }
      if (!line) {
         p.hide("line");
      }
   }

   /** The sheet that closes round a hunter: how far each strip is turned from the last, and how large it is. */
   private static void sheet(DeepArt.Pose p, float bend, float size) {
      p.size("sheet", Math.max(.02F, size), 1, Math.max(.02F, size));
      p.turn("p0", 0, 4 * bend, 0);
      for (int k = 1; k < 9; k++) {
         p.turn("p" + k, 0, -bend, 0);
      }
      if (bend > 30) {
         // rolled: the ring's middle where the hunter is
         p.move("p0", 2.7F, 0, -1.1F);
      }
   }

   private static void death(DeepArt.Pose p, float dying, float age) {
      // once more he holds his square against the sky
      float up = hold(dying, 0, .14F, .3F, .42F), fold = ramp(dying, .55F, .95F);
      p.turn("armS", -150 * up, 0, 0).turn("head", -26 * up + 16 * ramp(dying, .3F, .5F), 0, 0).turn("body", 14 * ramp(dying, .4F, .7F), 0, 0);
      for (int k = 0; k < 4; k++) {
         // the lights go out from the top storey down
         if (dying > .16F + (3 - k) * .08F) {
            p.mode("lit" + k, 2);
         }
      }
      for (int d = 0; d < 2; d++) {
         float w = d == 0 ? -1 : 1;
         for (int i = 0; i < 6; i++) {
            float off = ramp(dying, .34F + (i * 2 + d) * .03F, .72F + (i * 2 + d) * .02F);
            if (off >= .99F) {
               p.hide("c" + SIDES[d] + i);
            } else {
               p.move("c" + SIDES[d] + i, w * 2 * off, 15 * off * off, -off).turn("c" + SIDES[d] + i, 50 * off * sin(age * .2F + i), 90 * off * w, 30 * off);
            }
         }
      }
      p.move("body", 0, -2.2F * fold, 0).size("body", 1 - .6F * fold, 1 - .82F * fold, 1 - .6F * fold);
      if (dying > .5F) {
         p.move("line", 0, 14 * ramp(dying, .5F, .9F), 0).move("square", 0, -1.5F * fold, 0);
      }
      if (dying > .95F) {
         p.hide("body");
      }
   }
}
