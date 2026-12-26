package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateA7Creature;
import com.sololeveling.GateA7Creatures.Bight;
import com.sololeveling.GateA7Creatures.Lampwing;
import com.sololeveling.GateA7Creatures.Slicker;
import com.sololeveling.GateA7Elites.Cooper;
import com.sololeveling.GateA7Elites.Figurehead;
import com.sololeveling.GateA7Thole;
import com.sololeveling.GateLord;
import java.util.function.IntPredicate;
import net.minecraft.util.Mth;

/** How the crew of the Longreach and Thole move. Nothing here asks the game anything, so poses can be drawn without one. */
final class GateA7Poses {
   private static final float U = 1 / 16F, L = 1.13F / 16;

   private GateA7Poses() {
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

   /** {@code cast} is how far Thole's iron flies from where he stands. */
   static void pose(IntPredicate flag, int phase, int id, float cast, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      step *= Mth.TWO_PI;
      if (act == FloorMob.SLEEP) {
         t = 0;
      }
      switch (shape) {
         case "slicker" -> slicker(id, p, age, act, t, walk, step, dying);
         case "lampwing" -> lampwing(id, p, age, act, t, dying);
         case "bight" -> bight(id, p, age, act, t, walk, dying);
         case "cooper" -> cooper(id, p, age, act, t, walk, step, dying);
         case "figurehead" -> figurehead(id, p, age, act, t, walk, dying);
         case "thole" -> thole(flag, phase, cast, p, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- Slicker

   private static void slicker(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), wind = age * .16F + id, bodyX = 4 + 9 * walk, bodyY = 0, tip = -58, out = 0, aR = -24, aL = -30, limp = 0, flame = 1, sway = 1;
      p.turn("legL", 30 * s * walk, 0, 0).turn("legR", -30 * s * walk, 0, 0).move("body", 0, 1.1F * U * Math.abs(Mth.cos(step)) * walk, 0);
      switch (act) {
         case FloorMob.SLEEP -> limp = 1;
         case FloorMob.WAKE -> {
            limp = 1 - ramp(t, 8, 24);
            flame = ramp(t, 3, 14);
         }
         case Slicker.GAFF -> {
            float back = hold(t, 0, 9, 11, 13.5F), over = hold(t, 11, 14, 16, 24);
            bodyY = -62 * back + 66 * over;
            tip = -58 + 52 * Math.max(back, over);
            aR = aL = -24 - 44 * over;
            bodyX = -5 * back + 16 * over;
         }
         case Slicker.FISH -> {
            float back = hold(t, 0, 12, 14, 18), lay = hold(t, 14, 18, 21, 27), up = hold(t, 25, 29, 30, 32), down = hold(t, 30, 32.5F, 34, 42);
            tip = -58 + 48 * back + 68 * lay - 30 * up + 62 * down;
            out = 2.6F * lay - .5F * back;
            bodyX = -9 * back + 26 * lay - 8 * up + 20 * down;
            aR = aL = -24 - 40 * lay - 60 * up - 20 * down;
         }
         case GateA7Creature.OPEN -> {
            // off its feet: the coat hangs forward on nothing
            float f = ramp(t, 0, 5) * (1 - ramp(t, 32, 40));
            bodyX = 58 * f + 4;
            tip = -58 + 60 * f;
            aL = 20 * f;
            aR = -40;
            p.move("body", 0, -7 * U * f, -3 * U * f).turn("legL", -34 * f, 0, 12 * f).turn("legR", -34 * f, 0, -12 * f).turn("hat", 14 * f * sin(age * .3F), 0, 12 * f);
            flame = .55F;
         }
         case FloorMob.REEL -> bodyX = -26 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // the flame goes out, and the coat comes down empty
         float f = ramp(dying, .12F, .8F);
         flame = 1 - ramp(dying, 0, .18F);
         p.move("body", 0, -14 * U * f, 0).size("body", 1 + .35F * f, 1 - .72F * f, 1 + .35F * f).move("hat", 0, -2 * U * f, 0).turn("hat", 0, 80 * f, 16 * f);
         p.turn("legL", 0, 0, 74 * f).turn("legR", 0, 0, -74 * f);
         tip = -58 + 60 * f;
         sway = 1 - f;
      }
      if (limp > 0) {
         // a coat on its own hook
         p.move("body", 0, -1.5F * U * limp, 0).turn("body", 11 * limp, 0, 3 * limp).move("hat", 0, -3 * U * limp, 0).turn("hat", 24 * limp, 0, 0).turn("legL", 8 * limp, 0, -3 * limp).turn("legR", 5 * limp, 0, 3 * limp);
         aR += 34 * limp;
         aL += 38 * limp;
         tip -= 40 * limp;
         sway *= 1 - .8F * limp;
      }
      p.turn("body", bodyX, bodyY, 3 * s * walk).turn("hat", -bodyX * .3F + 3 * sin(wind * .7F) * sway, 0, 4 * sin(wind * .5F) * sway);
      p.turn("armR", aR + 12 * s * walk, 0, -8).turn("armL", aL - 12 * s * walk, 0, 8).turn("hook", tip - aR - bodyX * (limp > 0 ? 0 : 1), 0, 0).move("hook", 0, 0, out * .6F);
      for (int i = 0; i < 12; i++) {
         float a = i * Mth.TWO_PI / 12;
         p.turn("k" + i, (Mth.sin(a) * -1) * (7 + 5 * sin(wind + i * 1.3F)) * sway + 12 * walk * s * (i % 2 == 0 ? 1 : -1) * .4F, 0, Mth.cos(a) * (8 + 6 * sin(wind * 1.1F + i * .9F)) * sway);
      }
      if (flame < .05F) {
         p.hide("flame");
      } else {
         float f = flame * (1 + .14F * sin(age * .9F + id));
         p.size("flame", flame, f, flame).turn("flame", 6 * sin(age * .7F), age * 9, 5 * sin(age * .6F));
      }
   }

   // ---------------------------------------------------------------- Lampwing

   private static void lampwing(int id, DeepArt.Pose p, float age, int act, float t, float dying) {
      float beat = sin(age * .8F + id), up = 32 * beat + 6, tips = 22 * Mth.cos(age * .8F + id), shut = 0, body = 8 * sin(age * .1F + id), bright = 1 + .08F * sin(age * .8F);
      switch (act) {
         case FloorMob.SLEEP -> {
            // a lantern: its wings are folded down round it
            shut = 1;
            up = tips = body = 0;
            bright = .8F;
         }
         case FloorMob.WAKE -> {
            shut = 1 - ramp(t, 4, 15);
            up *= 1 - shut;
            tips *= 1 - shut;
         }
         case Lampwing.SWOOP -> {
            shut = .72F * ramp(t, 0, 9);
            up = t < 16 ? 0 : 7 * sin(age * 2);
            body = 34 * ramp(t, 2, 12);
            bright = 1 + .7F * hold(t, 2, 13, 17, 30);
         }
         case Lampwing.WICK -> {
            up = 26 * sin(age * 1.5F) + 14;
            body = 5 * sin(age * 2.4F);
            bright = t < 22 ? 1 + .5F * (int)(t / 5 % 2) : .25F + .75F * ramp(t, 30, 48);
         }
         case GateA7Creature.OPEN -> {
            float f = ramp(t, 0, 4) * (1 - ramp(t, 38, 45));
            up = -46 * f + 5 * sin(age * .9F);
            tips = -50 * f;
            body = 52 * f;
            p.move("body", 0, -2 * U * f, 0);
            bright = .5F + .2F * sin(age * 1.7F);
         }
         case FloorMob.REEL -> body = -30 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // the glass breaks, and the flame climbs out and is gone
         float f = ramp(dying, 0, .3F), c = ramp(dying, .2F, 1);
         p.turn("body", 90 * f, 0, 30 * f).move("lamp", 0, 0, 2.2F * c).hide("glass");
         bright = 1.3F * (1 - c);
         up = -60 * f;
         tips = -60 * f;
         p.move("body", 0, -4 * U * f, 0);
         body = 0;
      }
      p.turn("body", body, 0, act == FloorMob.SLEEP ? 0 : 6 * sin(age * .07F + id));
      p.turn("wL", 0, 40 * shut, up * (1 - shut) - 74 * shut).turn("wR", 0, -40 * shut, -up * (1 - shut) + 74 * shut).turn("tL", 0, 20 * shut, tips * (1 - shut) - 44 * shut).turn("tR", 0, -20 * shut, -tips * (1 - shut) + 44 * shut);
      p.turn("ring", act == FloorMob.SLEEP ? 0 : 26 * sin(age * .27F), 0, 0);
      if (bright < .05F) {
         p.hide("lamp");
      } else {
         p.size("lamp", bright, bright, bright).turn("lamp", 0, age * 11, 0);
      }
   }

   // ---------------------------------------------------------------- Bight

   private static void bight(int id, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float out = 1, sink = 0, turn = 6 * sin(age * .05F + id), bend = 0, stretch = 1, yaw = 9 * sin(age * .09F + id), hook = 0;
      boolean hump = false;
      switch (act) {
         case FloorMob.SLEEP -> {
            out = 0;
            turn = 0;
         }
         case FloorMob.WAKE -> {
            out = ramp(t, 3, 22);
            turn = 90 * (1 - out);
         }
         case Bight.LASH -> {
            float back = hold(t, 0, 9, 11, 13), over = hold(t, 11, 13.5F, 15, 24);
            bend = -10 * back + 15 * over;
            stretch = 1 + .75F * over;
            yaw = 0;
            hook = 30 * over;
         }
         case Bight.UNDER -> {
            sink = t < Bight.UP - 1 ? ramp(t, 1, Bight.DOWN) : 1 - ramp(t, Bight.UP - 1, Bight.UP + 3);
            out = 1 - sink;
            turn = 300 * sink;
            hump = t > Bight.DOWN - 2 && t < Bight.UP - 1;
            stretch = 1 + .6F * hold(t, Bight.UP - 1, Bight.UP + 1, Bight.UP + 2, Bight.UP + 8);
         }
         case Bight.TURN_ROUND -> {
            // the free end goes round and round
            float r = hold(t, 0, 8, 20, 30);
            yaw = t * 26 * ramp(t, 0, 6);
            bend = 7 * r;
            hook = 60 * r;
         }
         case GateA7Creature.OPEN -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 36, 45));
            bend = 17 * f;
            yaw = 160 * f + 8 * f * sin(age * .7F);
            p.turn("coil", 0, 0, 7 * f * sin(age * .5F));
         }
         case FloorMob.REEL -> bend = -14 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // it runs out: turn after turn of it goes
         out = 1 - ramp(dying, 0, .3F);
         turn = -900 * dying * dying;
         for (int i = 0; i < 6; i++) {
            float gone = ramp(dying, .1F + (5 - i) * .14F, .26F + (5 - i) * .14F);
            if (gone > .97F) {
               p.hide("c" + i);
            } else {
               p.size("c" + i, 1 - .5F * gone, 1, 1 - .5F * gone).move("c" + i, 0, -i * 2.2F * U * dying, 0);
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         float w = walk * sin(age * .5F - i * .9F);
         p.turn("c" + i, 0, turn * (i % 2 == 0 ? 1 : .7F) + age * 5 * walk, 0).move("c" + i, 1.2F * U * w, 0, 1.2F * U * walk * Mth.cos(age * .5F - i * .9F));
      }
      if (sink > 0) {
         p.move("coil", 0, -1.7F * sink, 0);
      }
      if (sink > .98F) {
         p.hide("coil");
      }
      if (out < .03F) {
         p.hide("n0");
      } else {
         p.size("n0", out, out * stretch, out).turn("n0", 0, yaw, 0);
         for (int i = 0; i < 9; i++) {
            // back, up, and over: a neck
            float rest = i < 3 ? -13 : i < 6 ? 9 : 17;
            p.turn("n" + i, rest + bend + 4 * sin(age * .12F - i * .6F + id), 0, 4 * sin(age * .09F - i * .5F));
         }
         p.turn("hook", 20 + hook, 0, 6 * sin(age * .2F));
      }
      if (hump) {
         p.move("hump", 0, .13F * sin(age * 1.4F), 0).turn("hump", 0, 0, age * 30);
      } else {
         p.hide("hump");
      }
   }

   // ---------------------------------------------------------------- the Cooper

   private static void cooper(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      step *= .7F;
      float s = sin(step), bodyX = 3 + 5 * walk, bodyY = 0, bodyZ = 7 * s * walk, low = 0, aR = -28, aL = -16, fR = -22, tip = -40, hoop = 0, head = 4 * sin(age * .07F);
      p.turn("legL", 26 * s * walk, 0, 0).turn("legR", -26 * s * walk, 0, 0).move("body", 0, 1.6F * U * Math.abs(s) * walk, 0);
      boolean rolled = false;
      switch (act) {
         case FloorMob.SLEEP -> low = 1;
         case FloorMob.WAKE -> {
            low = 1 - ramp(t, 10, 34);
            hoop = .5F * sin(t * 1.2F) * (1 - ramp(t, 20, 38));
         }
         case Cooper.HOOP -> {
            float up = hold(t, 0, 16, 21, 24.5F), down = hold(t, 21, 24.5F, 32, 44);
            aR = -28 - 138 * up - 24 * down;
            fR = -22 - 20 * up + 6 * down;
            tip = -40 - 20 * up + 78 * down;
            bodyX = 3 - 13 * up + 25 * down;
            bodyY = 8 * up - 8 * down;
            low = .4F * down;
         }
         case Cooper.ROLL -> {
            low = ramp(t, 0, 13);
            rolled = t > 13;
            if (rolled) {
               float go = Math.max(0, t - Cooper.STARTS);
               p.turn("roll", go > 0 ? Math.min(go, 5) * go * 6 : 9 * sin(t * .9F), 0, 0).move("roll", 0, .05F * Math.abs(sin(age * .8F)), 0);
            }
         }
         case Cooper.BROACH -> {
            float a = Math.max(hold(t, 1, 5, 6, 9), Math.max(hold(t, 9, 12, 13, 16), hold(t, 16, 19, 20, 24)));
            aL = -16 - 150 * a;
            bodyX = 3 - 9 * a;
            head = -14 * a;
         }
         case GateA7Creature.OPEN -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 44, 55));
            bodyX = 24 * f;
            bodyZ = 7 * f * sin(age * .22F);
            hoop = f * (1.3F + .2F * sin(age * .5F));
            low = .35F * f;
            tip = -40 + 70 * f;
            head = 20 * f;
         }
         case FloorMob.REEL -> bodyX = -9 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // one hoop goes, then all; the staves stand a moment as if they were still a cask
         float one = ramp(dying, 0, .2F), all = ramp(dying, .3F, .85F);
         hoop = 2.2F * one;
         p.turn("chest", 34 * all, 0, 18 * all).move("chest", 0, -30 * U * all, 9 * U * all).move("body", 0, -20 * U * all, 0).size("body", 1 + .3F * all, 1 - .34F * all, 1 + .3F * all);
         p.turn("legL", -40 * all, 0, 60 * all).turn("legR", -30 * all, 0, -62 * all).turn("head", 30 * all, 0, 40 * all).turn("armL", 0, 0, 70 * all).turn("armR", 0, 0, -60 * all);
         if (dying > .8F) {
            p.hide("bung");
         }
      }
      if (low > 0 && dying <= 0) {
         p.move("body", 0, -13 * U * low, 0).turn("legL", -62 * low, 0, 10 * low).turn("legR", -62 * low, 0, -10 * low).move("chest", 0, -5 * U * low, 0).move("head", 0, -6 * U * low, 0);
         if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
            aR = -28 + 20 * low;
            aL = -16 + 14 * low;
         }
      }
      p.turn("body", bodyX, bodyY, bodyZ).turn("head", head, 7 * sin(age * .045F + id), 0).turn("armR", aR - 9 * s * walk, 0, -4).turn("armL", aL + 9 * s * walk, 0, 4).turn("foreR", fR, 0, 0).turn("foreL", -20, 0, 0).turn("mallet", tip - aR - fR - bodyX, 0, 0);
      p.move("hoop", 0, hoop * 3 * U, 0).turn("hoop", 9 * hoop, 0, 7 * hoop).size("bung", 1, 1 + .16F * sin(age * .8F), 1);
      if (rolled) {
         p.hide("body").hide("legL").hide("legR");
      } else {
         p.hide("roll");
      }
   }

   // ---------------------------------------------------------------- the Figurehead

   private static void figurehead(int id, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float stern = sin(age * .06F + id), bodyX = 9 + 13 * walk, bodyZ = 5 * sin(age * .11F) * walk + 2 * stern, bodyY = 0, headX = -7 - 6 * walk, jaw = 9, arms = 0, back = 1;
      switch (act) {
         case FloorMob.SLEEP -> {
            bodyX = 9;
            bodyZ = 0;
            headX = -6;
            jaw = 0;
            back = 0;
         }
         case FloorMob.WAKE -> {
            float f = ramp(t, 8, 30);
            back = f;
            jaw = 16 * f;
            bodyZ = 5 * sin(t * .9F) * (1 - ramp(t, 24, 38));
         }
         case Figurehead.STEM -> {
            float lean = hold(t, 0, 11, 13, 15.5F), over = hold(t, 13, 15.5F, 19, 30);
            bodyX = 9 - 32 * lean + 40 * over;
            bodyY = -46 * lean + 60 * over;
            p.turn("stem", 0, -40 * lean + 66 * over, 0);
         }
         case Figurehead.RAM -> {
            float down = ramp(t, 4, 20) * (1 - ramp(t, 44, 52));
            bodyX = 9 + 62 * down;
            headX = -7 - 44 * down;
            jaw = 9 + 16 * down;
            p.turn("stem", 9 * down, 0, 0).move("body", 0, -6 * U * down, 7 * U * down);
         }
         case Figurehead.SONG -> {
            float f = hold(t, 0, 16, 66, 80);
            bodyX = 9 - 17 * f;
            headX = -7 - 27 * f + 3 * sin(age * .7F) * f;
            jaw = 9 + 24 * f;
            arms = f;
         }
         case GateA7Creature.OPEN -> {
            float f = ramp(t, 0, 5) * (1 - ramp(t, 40, 52));
            bodyX = 9 + 42 * f;
            bodyZ = 9 * f * sin(age * .2F);
            headX = 22 * f;
            jaw = 3;
         }
         case FloorMob.REEL -> bodyX = 9 - 18 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // she is only wood, and looks out ahead
         float f = ramp(dying, 0, .4F);
         bodyX = 9 + 4 * f;
         headX = -6 * f;
         jaw = 0;
         arms = 0;
         back = 1 - f;
         float last = ramp(dying, .75F, 1);
         p.turn("stem", 0, 0, 86 * last).turn("body", 0, 0, 86 * last).move("body", -20 * U * last, -18 * U * last, 0);
      }
      p.turn("body", bodyX, bodyY, bodyZ).turn("head", headX, 6 * sin(age * .05F) * back, 0).turn("jaw", jaw, 0, 0);
      p.turn("armL", -26 * arms, 34 * arms, 58 * arms).turn("armR", -26 * arms, -34 * arms, -58 * arms).turn("foreL", 0, 62 * arms, 0).turn("foreR", 0, -62 * arms, 0);
      for (int i = 0; i < 4; i++) {
         p.turn("t" + i, 0, 5 * walk * sin(age * .3F - i), 0);
      }
      for (int i = 0; i < 9; i++) {
         p.turn("h" + i, (3 * sin(age * .13F + i) - 9 * walk) * back, 2 * sin(age * .1F + i * 2) * back, 0);
      }
      for (int i = 0; i < 10; i++) {
         float a = i * Mth.TWO_PI / 10;
         p.turn("g" + i, (3 * sin(age * .15F + i * 1.4F) + 5 * walk) * back * (Mth.sin(a) < .2F ? 1 : .2F), 0, Mth.cos(a) * 3 * sin(age * .13F + i) * back);
      }
   }

   // ---------------------------------------------------------------- Thole

   private static void all(DeepArt.Pose p, float x, float y, float z) {
      p.move("body", x, y, z).move("legL", x, y, z).move("legR", x, y, z);
   }

   /** The line from his fist to a point so far ahead and so high, or the same in light. */
   private static void line(DeepArt.Pose p, String bone, float from, float to, float far) {
      float drop = from - to, long_ = Math.max(.1F, Mth.sqrt(drop * drop + far * far));
      p.move(bone, 0, from - 1.5F, 0).turn(bone, (float)Math.toDegrees(Mth.atan2(drop, far)), 0, 0).size(bone, 1, 1, long_);
   }

   private static void thole(IntPredicate flag, int phase, float cast, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      if (flag.test(GateA7Thole.AWAY)) {
         p.hide("body").hide("legL").hide("legR").hide("cast").hide("line").hide("hot").hide("loop").hide("sweep");
         return;
      }
      step *= .62F;
      float s = sin(step), slow = age * .06F, wind = age * .11F;
      // as on a deck that heels: he gives with it
      float bodyX = 4 + 4 * walk, bodyY = 0, bodyZ = 2.4F * sin(slow * .8F) + 4 * s * walk, torsoY = 0, headX = 5 + 3 * sin(slow * .7F), headY = 13 * sin(slow * .37F), kneel = 0, sit = 0;
      float aX = -16 - 8 * s * walk, aZ = -7, fX = -26, tilt = 6 + 2 * s * walk, hX = -30 + 5 * sin(slow * 1.3F) + 8 * s * walk, hY = 0, hZ = 8, gX = -26 + 7 * sin(slow * 1.9F);
      boolean iron = true, edge = false, flies = false, line = false, hot = false, loop = false, sweep = false, stow = true;
      float lift = 0, blow = 1;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float f = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, 44);
            // he looks along the line
            headX = 16 * f + 5;
            hX = -30 - 34 * f;
            headY = -34 * f;
         }
         case GateA7Thole.GAFF -> {
            float one = ramp(t, GateA7Thole.GAFF1 - 4, GateA7Thole.GAFF1 + 2), two = ramp(t, GateA7Thole.GAFF2 - 4, GateA7Thole.GAFF2 + 2), in = ramp(t, 0, 9) * (1 - ramp(t, GateA7Thole.GAFF2 + 5, GateA7Thole.GAFF2 + 12));
            torsoY = (-70 + 142 * one - 142 * two) * in;
            bodyY = torsoY * .25F;
            aX = -16 - 58 * in;
            fX = -26 + 10 * in;
            tilt = 6 + 84 * in;
            bodyX = 4 + 9 * in;
            headY = -torsoY * .7F;
            edge = in > .5F;
         }
         case GateA7Thole.IRON -> {
            boolean stuck = flag.test(GateA7Thole.STUCK);
            float up = hold(t, 2, 19, 24, 28.5F), over = hold(t, 24, 29, 36, 48), home = GateA7Thole.THROWN + cast / (float)GateA7Thole.SPEED;
            aX = -16 - 176 * up - 58 * over;
            fX = -26 - 24 * up + 22 * over;
            tilt = 6 + 84 * Math.max(up, over);
            torsoY = -38 * up + 30 * over;
            bodyX = 4 - 11 * up + 21 * over;
            headX = 2;
            headY = -torsoY * .8F;
            hX = -30 - 34 * up;
            edge = t > 8 && t < GateA7Thole.THROWN;
            if (t >= GateA7Thole.THROWN) {
               float far = t < home ? (t - GateA7Thole.THROWN) * (float)GateA7Thole.SPEED : stuck || t < GateA7Thole.HAULS ? cast : cast * (1 - (t - GateA7Thole.HAULS) / 9);
               if (far > .3F || t < GateA7Thole.HAULS) {
                  iron = false;
                  flies = true;
                  float high = 5 * (1 - ramp(t, GateA7Thole.THROWN, GateA7Thole.THROWN + 6));
                  p.move("cast", 0, high, Math.max(0, far - 3)).turn("cast", 0, 0, t < home ? t * 40 : 0);
                  hot = !stuck && t > home && t < GateA7Thole.HAULS;
                  line = !hot;
                  line(p, hot ? "hot" : "line", 4.6F, 1.5F + high, Math.max(.4F, far - 6));
                  if (t > home) {
                     // he pulls
                     float pull = ramp(t, home, home + 6);
                     bodyX = -13 * pull + 3 * sin(age * .45F) * pull;
                     hX = -74 * pull;
                     gX = -20;
                     aX = -70 * pull;
                     hY = -18 * pull;
                  }
               }
            }
         }
         case GateA7Thole.RAIN -> {
            float up = hold(t, 0, 7, 12, 30);
            headX = 5 - 34 * up;
            bodyX = 4 - 7 * up;
            aX = -16 - 120 * up;
            tilt = 6 + 8 * up;
            stow = t < 12;
            lift = t < 7 ? 0 : (t - 7) * (t - 7) * .7F;
         }
         case GateA7Thole.CHAIN -> {
            boolean left = flag.test(GateA7Thole.LEFT);
            float in = hold(t, 2, 20, GateA7Thole.SWEPT, GateA7Thole.SWEPT + 12);
            float at = (float)-GateA7Thole.sweep(t, 0, left);
            sweep = t > 5 && t < GateA7Thole.SWEPT + 8;
            float out = ramp(t, 5, 20) * (1 - ramp(t, GateA7Thole.SWEPT, GateA7Thole.SWEPT + 8));
            p.turn("sweep", t < GateA7Thole.SWEEPS ? 2 * sin(age * 2.6F) : 0, at, 0).size("sweep", 1, 1, Math.max(.05F, out));
            if (t < GateA7Thole.SWEEPS) {
               p.hide("trail");
            } else if (left) {
               p.size("trail", -1, 1, 1);
            }
            torsoY = at * .8F * in;
            bodyY = at * .2F * in;
            hX = -30 - 34 * in;
            gX = -26 + 16 * in;
            bodyX = 4 + 9 * in;
            aX = -16 + 34 * in;
            tilt = 6 - 30 * in;
         }
         case GateA7Thole.HEAD -> {
            float f = hold(t, 0, 26, 104, 128);
            bodyX = 4 - 21 * f;
            hX = -30 - 50 * f;
            gX = -10;
            aX = -16 - 62 * f;
            aZ = 16 * f;
            tilt = 6 - 34 * f;
            bodyZ += 3 * sin(age * .3F) * f;
            headX = 14 * f;
            kneel = .2F * f;
         }
         case GateA7Thole.HAND -> {
            float throws_ = hold(t, 0, 7, 9, 12), over = hold(t, 18, 23, 34, 38), land = hold(t, 36, 39, 40, 44);
            aX = -16 - 170 * throws_ - 150 * hold(t, 10, 13, 34, 38);
            tilt = 6 + 74 * throws_;
            hX = -30 - 120 * hold(t, 10, 14, 34, 38);
            iron = t < 10;
            line = t > 11 && t < 34;
            line(p, "line", 7.4F, 13, 10);
            bodyX = 4 - 24 * over + 26 * land;
            p.turn("legL", -58 * over, 0, 0).turn("legR", -44 * over, 0, 0);
            blow = 1 + 2 * over;
         }
         case GateA7Thole.TOW -> {
            float up = hold(t, 0, 7, 22, 26), over = hold(t, 22, 26, 30, 38);
            hX = -30 - 134 * up - 48 * over;
            gX = -26 + 20 * up;
            loop = t > 4 && t < 25;
            p.turn("loop", 12 * sin(age * .9F), age * 34, 0);
            bodyX = 4 - 6 * up + 14 * over;
            line = t >= 24 && t < 34;
            line(p, "line", 4.6F, 1.2F, Math.min(cast, Math.max(.5F, (t - 24) * 2.6F)));
         }
         case GateA7Thole.TOWING -> {
            line = t < 52;
            line(p, "line", 3.6F, 1.1F, 3.4F);
            hX = -58;
            hY = -10;
            bodyX = -9 + 3 * s;
            torsoY = 12;
         }
         case GateA7Thole.STAR -> {
            kneel = ramp(t, 0, 12);
            headX = 20 * kneel;
            float beat = t < GateA7Thole.VOLLEY ? ramp(t, 8, 28) : ramp((t - GateA7Thole.VOLLEY) % GateA7Thole.AGAIN, 8, 22);
            lift = 1.2F * beat;
            stow = t < GateA7Thole.VOLLEY || (t - GateA7Thole.VOLLEY) % GateA7Thole.AGAIN > 8;
            aX = -16 - 26 * kneel;
            hX = -30 - 30 * kneel;
            blow = 1 + 1.4F * hold((t + GateA7Thole.AGAIN * 9 - GateA7Thole.VOLLEY) % GateA7Thole.AGAIN, 0, 1, 3, 12);
         }
         case GateA7Thole.OPEN -> {
            float f = ramp(t, 0, 5);
            bodyX = 4 + 17 * f + 3 * sin(age * .19F);
            bodyZ += 6 * f * sin(age * .13F);
            headX = 20 * f;
            aX = -16 + 12 * f;
            tilt = 6 + 34 * f;
            hX = -30 + 16 * f;
         }
         case GateA7Thole.KNEEL -> {
            kneel = ramp(t, 0, 7);
            bodyX = 4 + 19 * kneel + 2 * sin(age * .16F);
            headX = 18 * kneel;
            aX = -16 - 40 * kneel;
            fX = -26 - 10 * kneel;
            tilt = 6;
            hX = -30 - 20 * kneel;
         }
         case GateA7Thole.DRAGGED -> {
            // across the planks on his knees, his arm before him; then he looks at the hand
            float pulled = 1 - ramp(t, 44, 62);
            kneel = 1;
            hX = -30 - 62 * pulled - 40 * ramp(t, 66, 90);
            gX = -26 + 22 * pulled - 40 * ramp(t, 66, 90);
            bodyX = 4 + 30 * pulled + 16 * (1 - pulled);
            headX = 26 * ramp(t, 60, 84) - 14 * pulled;
            iron = t > 128;
            line = t < 40;
            line(p, "line", 3.4F, 3 + t * .5F, 14);
            aX = 20 * pulled - 16;
            blow = 1 + pulled;
         }
         case GateA7Thole.LEAVES -> {
            float throws_ = hold(t, 0, 7, 9, 12), up = ramp(t, 18, 31);
            aX = -16 - 160 * Math.max(throws_, ramp(t, 11, 15));
            hX = -30 - 130 * ramp(t, 11, 15);
            tilt = 6;
            iron = t < 10;
            line = t > 10;
            line(p, "line", 7.4F, 30, 9);
            all(p, 0, 15 * up * up, 9 * up * up);
         }
         case GateA7Thole.COMES -> {
            float in = 1 - Math.min(1, t / 14), land = hold(t, 12, 15, 18, 30);
            all(p, 0, 15 * in * in, -9 * in * in);
            p.turn("legL", -40 * in, 0, 0).turn("legR", -30 * in, 0, 0);
            hX = -30 - 130 * in;
            kneel = .7F * land;
            bodyX = 4 + 14 * land;
         }
         case GateLord.TURN -> {
            if (phase >= 3) {
               // his hat goes overboard
               float gone = Math.max(0, t - 24);
               headX = -20 * hold(t, 4, 18, 60, 78);
               p.move("hat", -gone * .16F, 1.2F * sin(Math.min(gone, 40) * .06F) + gone * .03F, -gone * .1F).turn("hat", gone * 5, gone * 11, gone * 3);
               if (gone > 44) {
                  p.hide("hat");
               }
               bodyX = -5;
               hX = -46;
               blow = 2;
            } else {
               // the chain, turn after turn, round his arm
               float f = hold(t, 0, 8, 50, 60), r = t * .5F;
               hX = -56 * f - 30 + 26 * f * sin(r);
               hY = 22 * f * Mth.cos(r);
               gX = -46 * f + 18 * f * Mth.cos(r);
               bodyX = 4 - 10 * f;
               torsoY = 9 * f * sin(r);
               headX = 16 * f;
            }
         }
         case FloorMob.REEL -> bodyX = 4 - 10 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // he looks along the line; one finger after another; he sits down, as after a long day
         float look = ramp(dying, 0, .16F), lets = ramp(dying, .2F, .4F);
         sit = ramp(dying, .42F, .72F);
         headX = 14 * look - 8 * lets + 30 * ramp(dying, .74F, .92F);
         headY = -26 * look * (1 - sit);
         hX = -30 - 46 * look * (1 - sit) + 4 * sit;
         gX = -26 - 10 * look;
         aX = -16 - 34 * sit;
         tilt = 6 + 82 * sit;
         bodyX = 4 + 8 * sit;
         stow = true;
         iron = true;
         line = dying > .18F && dying < .42F;
         line(p, "line", 3.6F, 1, Math.max(.3F, 16 * (1 - lets)));
         if (dying > .34F) {
            p.hide("end");
         }
         float last = ramp(dying, .9F, 1);
         p.size("body", 1 + .2F * last, 1 - .8F * last, 1 + .2F * last).size("legL", 1, 1 - .7F * last, 1).size("legR", 1, 1 - .7F * last, 1);
      }
      if (kneel > 0) {
         all(p, 0, -15 * L * kneel, 0);
         p.turn("legL", -58 * kneel, 0, 0).turn("bootL", 58 * kneel, 0, 0).turn("legR", 30 * kneel, 0, 0).turn("bootR", 62 * kneel, 0, 0).move("legR", 0, -2 * L * kneel, 0);
      }
      if (sit > 0) {
         all(p, 0, -34 * L * sit, 0);
         p.turn("legL", -80 * sit, 0, 9 * sit).turn("legR", -80 * sit, 0, -9 * sit).turn("bootL", 8 * sit, 0, 0).turn("bootR", 8 * sit, 0, 0);
      }
      p.turn("legL", 24 * s * walk, 0, 0).turn("legR", -24 * s * walk, 0, 0).turn("bootL", 18 * Math.max(0, -Mth.cos(step)) * walk, 0, 0).turn("bootR", 18 * Math.max(0, Mth.cos(step)) * walk, 0, 0);
      p.move("body", 0, (1.6F * Math.abs(Mth.cos(step)) * walk + .5F * sin(slow)) * L, 0).turn("body", bodyX, bodyY, bodyZ).turn("torso", 0, torsoY, 0).turn("head", headX, headY, 0);
      p.turn("armI", aX, 0, aZ).turn("foreI", fX, 0, 0).turn("iron", tilt - aX - fX - bodyX, 0, 0).turn("armL", hX, hY, hZ).turn("foreL", gX, 0, 0).turn("lamp", 9 * sin(slow * 1.7F) + 8 * s * walk - bodyX, 0, 7 * sin(slow * 1.4F));
      p.turn("end", 8 * sin(wind), 0, 11 * sin(wind * .8F));
      for (int i = 0; i < 18; i++) {
         float a = i * Mth.TWO_PI / 18;
         p.turn("k" + i, -Mth.sin(a) * (4 + 4 * sin(wind + i * .8F)) * blow + 7 * s * walk * (i % 2 == 0 ? 1 : -1) - 26 * kneel * Math.max(0, Mth.sin(a)), 0, Mth.cos(a) * (4 + 4 * sin(wind * 1.1F + i * .7F)) * blow);
      }
      for (int i = 0; i < 14; i++) {
         float a = i * Mth.TWO_PI / 14;
         p.turn("p" + i, -Mth.sin(a) * (2 + 3 * sin(wind + i)) * blow, 0, Mth.cos(a) * (2 + 3 * sin(wind * .9F + i)) * blow);
      }
      for (int i = 0; i < 9; i++) {
         p.turn("b" + i, 4 * sin(wind * .8F + i * .7F) - headX * .5F, 0, 5 * sin(wind * .7F + i * .5F));
      }
      for (int i = 0; i < 7; i++) {
         if (!stow) {
            p.hide("i" + i);
         } else if (lift > 0) {
            float a = (float)Math.toRadians(-54 + i * 18);
            p.move("i" + i, sin(a) * lift, Mth.cos(a) * lift, 0);
         } else {
            p.turn("i" + i, .8F * sin(slow * 2 + i), 0, .8F * s * walk);
         }
      }
      if (phase >= 3 && act != GateLord.TURN) {
         p.hide("hat");
      }
      if (!edge) {
         p.hide("edge");
      }
      if (!iron) {
         p.hide("iron");
      }
      if (!flies) {
         p.hide("cast");
      }
      if (!line) {
         p.hide("line");
      }
      if (!hot) {
         p.hide("hot");
      }
      if (!loop) {
         p.hide("loop");
      }
      if (!sweep) {
         p.hide("sweep");
      }
   }
}
