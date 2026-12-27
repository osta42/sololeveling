package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateA6Bull;
import com.sololeveling.GateA6Creature;
import com.sololeveling.GateA6Creatures.Moppet;
import com.sololeveling.GateA6Creatures.Pincushion;
import com.sololeveling.GateA6Creatures.Snips;
import com.sololeveling.GateA6Elites.Distaff;
import com.sololeveling.GateA6Elites.Pleacher;
import com.sololeveling.GateLord;
import net.minecraft.util.Mth;

/** How the lost things of gate a6 and the Bull move. Nothing here asks the game anything, so poses can be drawn without one. */
final class GateA6Poses {
   private static final float U = 1 / 16F;

   private GateA6Poses() {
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

   private static float cos(float t) {
      return Mth.cos(t);
   }

   static void pose(boolean runs, int phase, int id, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      step *= Mth.TWO_PI;
      if (act == FloorMob.SLEEP) {
         t = 0;
      }
      switch (shape) {
         case "moppet" -> moppet(id, p, age, act, t, walk, step, dying);
         case "snips" -> snips(id, p, age, act, t, walk, step, dying);
         case "pincushion" -> pincushion(id, p, age, act, t, walk, step, dying);
         case "pleacher" -> pleacher(id, p, age, act, t, walk, step, dying);
         case "distaff" -> distaff(id, p, age, act, t, walk, dying);
         case "bull" -> bull(runs, phase, p, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- Moppet

   private static void moppet(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), all = walk, low = 0, sit = 0, bodyX = 5, bodyY = 0, headX = 0, headZ = 7 * sin(age * .05F + id), aL = 0, aR = 0, aLz = 7, aRz = -7, fR = -14, up = 0;
      switch (act) {
         case FloorMob.SLEEP -> sit = 1;
         case FloorMob.WAKE -> {
            sit = 1 - ramp(t, 6, 22);
            headZ += 24 * hold(t, 2, 7, 10, 16);
         }
         case Moppet.POUNCE -> {
            float crouch = hold(t, 0, 9, 13, 16), fly = hold(t, 14, 17, 22, 27);
            low = crouch;
            bodyX += 26 * crouch + 62 * fly;
            aL = aR = 50 * crouch - 150 * fly;
            fR = -14 - 30 * fly;
            headX = -26 * crouch - 46 * fly;
            all = 0;
            p.turn("legL", 40 * fly, 0, 0).turn("legR", 60 * fly, 0, 0);
         }
         case Moppet.FLAIL -> {
            float go = hold(t, 8, 11, 21, 28);
            bodyY = t < 8 ? -40 * ramp(t, 0, 8) : -40 + 720 * ramp(t, 8, 23) + 40 * ramp(t, 23, 28);
            aLz = 7 + 74 * go;
            aRz = -7 - 74 * go;
            fR = -14 + 14 * go;
            headZ += 16 * go;
         }
         case GateA6Creature.OPEN -> {
            // flat on its back, and the arms find nothing
            float f = ramp(t, 0, 5) * (1 - ramp(t, 34, 43));
            p.turn("root", -84 * f, 0, 0).move("root", 0, .16F * f, .5F * f);
            aLz = 7 + 60 * f + 12 * f * sin(age * .7F);
            aRz = -7 - 60 * f + 12 * f * sin(age * .6F);
            p.turn("legL", 20 * f * sin(age * .8F), 0, 14 * f).turn("legR", -20 * f * sin(age * .8F), 0, -14 * f);
            all = 0;
         }
         case FloorMob.REEL -> bodyX -= 26 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (all > .05F && sit == 0) {
         // on all fours, as it was carried: arms swinging forward to the ground
         bodyX += 52 * all;
         headX -= 48 * all;
         aL += (-58 + 42 * s) * all;
         aR += (-58 - 42 * s) * all;
         low += .45F * all;
         up = 1.4F * U * Math.abs(cos(step)) * all;
         p.turn("legL", -34 * s * all, 0, 0).turn("legR", 34 * s * all, 0, 0);
      }
      if (dying > 0) {
         // the stitches go; what is left is a dress
         float f = ramp(dying, 0, .4F), g = ramp(dying, .4F, 1);
         bodyX += 78 * f;
         headX += 30 * f;
         p.size("body", 1 + .15F * g, 1, 1 - .8F * g).move("body", 0, -8 * U * f, 0).turn("legL", -80 * f, 0, 16 * f).turn("legR", -84 * f, 0, -20 * f).move("legL", 0, -8 * U * f, 0).move("legR", 0, -8 * U * f, 0).size("legL", 1, 1 - .6F * g, 1 - .6F * g).size("legR", 1, 1 - .6F * g, 1 - .6F * g);
      }
      if (sit > 0) {
         p.move("root", 0, -8 * U * sit, 0).turn("legL", -84 * sit, 14 * sit, 0).turn("legR", -80 * sit, -20 * sit, 0);
         bodyX = 5 + 12 * sit;
         headX += 34 * sit;
         headZ = headZ * (1 - sit) + 17 * sit;
         aL = aL * (1 - sit) - 12 * sit;
         aR = aR * (1 - sit) - 8 * sit;
         aRz -= 10 * sit;
         fR = -14 * (1 - sit) - 52 * sit;
      }
      p.move("body", 0, up - 3 * U * low, 0).turn("body", bodyX, bodyY, 0).turn("head", headX, 0, headZ);
      p.move("legL", 0, -1.6F * U * low, 0).move("legR", 0, -1.6F * U * low, 0);
      p.turn("armL", aL, 0, aLz).turn("armR", aR, 0, aRz).turn("foreR", fR, 0, 0).turn("hair", 5 * sin(age * .13F + id) - 16 * walk, 0, 0);
   }

   // ---------------------------------------------------------------- Snips

   private static void snips(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), open = 7 + 3 * sin(age * .08F + id), bodyX = 4 * sin(age * .06F + id), bodyY = 8 * sin(age * .045F + id), out = 0, low = 0, stride = 1;
      switch (act) {
         case FloorMob.SLEEP -> {
            // a pair of shears that somebody stuck in the ground
            open = 1;
            low = 1;
            bodyY = bodyX = 0;
         }
         case FloorMob.WAKE -> {
            low = 1 - ramp(t, 8, 22);
            open = 1 + 34 * hold(t, 15, 19, 21, 25);
            bodyY *= 1 - low;
         }
         case Snips.SNAP -> {
            float back = hold(t, 0, 9, 11, 13);
            open = 7 + 32 * hold(t, 1, 8, 12, 13.2F) - 6 * hold(t, 12.5F, 13.5F, 18, 23);
            bodyX = -16 * back + 12 * hold(t, 11, 13, 16, 23);
            out = -4 * U * back + 9 * U * hold(t, 11, 13, 16, 23);
            bodyY = 0;
         }
         case Snips.CUT -> {
            open = 7 + 48 * hold(t, 2, 15, 29, 31) - 6 * hold(t, 30, 31, 36, 42);
            float go = hold(t, 18, 21, 30, 38);
            bodyX = 10 * hold(t, 4, 14, 30, 40);
            low = .22F * hold(t, 4, 14, 30, 40);
            bodyY = 0;
            stride = 1 + .7F * go;
            if (go > .1F) {
               walk = Math.max(walk, go);
               s = sin(t * 1.3F);
            }
         }
         case GateA6Creature.OPEN -> {
            float f = ramp(t, 0, 4) * (1 - ramp(t, 36, 46));
            bodyX = 34 * f + 5 * f * sin(age * .9F);
            bodyY = 9 * f * sin(age * .5F);
            open = 1;
            low = .3F * f;
            p.turn("legL", 0, 0, 13 * f).turn("legR", 0, 0, -13 * f);
         }
         case FloorMob.REEL -> bodyX = -22 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // the screw falls out: two halves
         float f = ramp(dying, 0, .5F), g = ramp(dying, .1F, .7F);
         open = 7 + 60 * f;
         p.turn("legL", -20 * g, 0, 76 * g).turn("legR", -20 * g, 0, -76 * g);
         p.move("body", 0, -21 * U * g * g, 0).move("legL", 0, -20 * U * g * g, 0).move("legR", 0, -20 * U * g * g, 0);
         bodyX = 0;
      }
      if (low > 0) {
         float d = 4 * U * low;
         if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
            // points down
            bodyX += 82 * low;
            p.move("body", 0, 1.5F * U * low, 2 * U * low).turn("legL", 118 * low, 0, 0).turn("legR", 118 * low, 0, 0).turn("shinL", 24 * low, 0, 0).turn("shinR", 24 * low, 0, 0).move("legL", 0, 1.5F * U * low, 2 * U * low).move("legR", 0, 1.5F * U * low, 2 * U * low);
         } else {
            p.move("body", 0, -d, 0).move("legL", 0, -d, 0).move("legR", 0, -d, 0).turn("legL", -42 * low, 0, 0).turn("legR", -42 * low, 0, 0).turn("shinL", 76 * low, 0, 0).turn("shinR", 76 * low, 0, 0);
         }
      }
      p.turn("bladeL", 0, open, 0).turn("bladeR", 0, -open, 0);
      p.turn("legL", 34 * s * walk * stride, 0, 0).turn("legR", -34 * s * walk * stride, 0, 0).turn("shinL", 34 * Math.max(0, cos(step)) * walk, 0, 0).turn("shinR", 34 * Math.max(0, -cos(step)) * walk, 0, 0);
      p.move("body", 0, 1.6F * U * Math.abs(cos(step)) * walk, out).turn("body", bodyX + 6 * walk * cos(step * 2), bodyY, 0);
   }

   // ---------------------------------------------------------------- Pincushion

   private static void pincushion(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float flat = 1 + .03F * sin(age * .1F + id), wide = 1, pins = 1, hop = .13F * Math.abs(sin(step)) * walk, bodyX = 0, bodyZ = 6 * sin(step) * walk;
      switch (act) {
         case FloorMob.SLEEP -> {
            flat = .72F + .02F * sin(age * .05F + id);
            wide = 1.1F;
            pins = .82F;
         }
         case FloorMob.WAKE -> {
            float w = ramp(t, 3, 14);
            flat = .72F + .28F * w + .2F * hold(t, 8, 12, 13, 19);
            wide = 1.1F - .1F * w;
            pins = .82F + .18F * w;
         }
         case Pincushion.VOLLEY -> {
            float in = hold(t, 0, 14, 17, 19), go = hold(t, 17, 19, 21, 30);
            flat = 1 - .24F * in + .18F * go;
            wide = 1 + .12F * in - .06F * go;
            bodyX = -14 * in + 20 * go;
            pins = 1 - .16F * in;
            if (t > Pincushion.SHOOTS) {
               pins = .5F + .5F * ramp(t, 20, 32);
            }
         }
         case Pincushion.BRISTLE -> {
            float in = hold(t, 0, 12, 15, 16.5F), go = hold(t, 15, 16.5F, 19, 24);
            flat = 1 - .34F * in + .22F * go;
            wide = 1 + .16F * in;
            pins = 1 - .3F * in + .75F * go;
            if (t > Pincushion.OUT + 3) {
               pins = .05F;
            }
         }
         case GateA6Creature.OPEN -> {
            float f = ramp(t, 0, 4) * (1 - ramp(t, 32, 40));
            pins = 1 - .95F * f;
            flat = 1 - .16F * f + .03F * sin(age * .5F);
            bodyZ = 7 * f * sin(age * .35F);
         }
         case FloorMob.REEL -> bodyX = -24 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // sawdust runs out, and it is a flat thing
         float f = ramp(dying, 0, .85F);
         flat = 1 - .84F * f;
         wide = 1 + .22F * f;
         pins = Math.max(0, 1 - 1.6F * f);
         p.move("body", 0, -3.4F * U * f, 0);
      }
      p.size("body", wide, flat, wide).move("body", 0, hop, 0).turn("body", bodyX, 0, bodyZ);
      for (int i = 0; i < 6; i++) {
         if (pins < .06F) {
            p.hide("p" + i);
         } else {
            p.size("p" + i, pins, pins, pins).turn("p" + i, 0, 2 * sin(age * .07F + i), 0);
         }
      }
      for (int i = 0; i < 4; i++) {
         p.turn("f" + i, 34 * sin(step + (i == 0 || i == 3 ? 0 : Mth.PI)) * walk, 0, 0).move("f" + i, 0, hop * .5F, 0);
      }
   }

   // ---------------------------------------------------------------- the Pleacher

   private static void pleacher(int id, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), slow = age * .04F, bodyX = 4 + 3 * sin(slow) + 4 * walk, bodyY = 0, bodyZ = 3 * s * walk, headX = -4, headY = 14 * sin(slow * .6F + id), aL = -8 - 12 * s * walk, aLz = 6, fL = -10, aR = -12 + 12 * s * walk, aRz = -4, fR = -8, bill = 10, sink = 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // a piece of hedge that somebody has not finished
            float w = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 8, 40);
            bodyX += 40 * w;
            headX += 34 * w;
            headY *= 1 - w;
            aL += 14 * w;
            aR += 6 * w;
            fL -= 30 * w;
            fR -= 20 * w;
            bill += -46 * w;
            sink = 9 * U * w;
         }
         case Pleacher.BILL -> {
            float up = hold(t, 0, 16, 19, 22), down = hold(t, 19, 22, 28, 38);
            aR += -128 * up - 48 * down;
            fR += -26 * up + 8 * down;
            bill += -34 * up + 20 * down;
            aL += -96 * up - 42 * down;
            bodyX += -16 * up + 26 * down;
            headX += 12 * up - 14 * down;
         }
         case Pleacher.STAKES -> {
            float down = hold(t, 4, 16, 44, 58), press = down * (1 + .1F * sin(t * 1.3F));
            bodyX += 34 * press;
            aL += -52 * press;
            fL += 22 * press;
            headX -= 30 * down;
            aR += -10 * down;
            bill += -20 * down;
         }
         case Pleacher.LAY -> {
            float gather = hold(t, 0, 20, 24, 27), out = hold(t, 24, 27, 36, 46);
            aL += -64 * gather - 30 * out;
            aR += -64 * gather - 30 * out;
            aLz += -26 * gather + 74 * out;
            aRz += 26 * gather - 74 * out;
            bodyX += 20 * gather - 14 * out;
            headX += 16 * gather - 22 * out;
         }
         case GateA6Creature.OPEN -> {
            float f = ramp(t, 0, 8) * (1 - ramp(t, 48, 60));
            bodyX += 24 * f;
            headX += 20 * f + 5 * f * sin(age * .3F);
            sink = 8 * U * f;
            aR += 4 * f;
            bill += 16 * f;
            aL += -20 * f;
            fL += -30 * f;
         }
         case FloorMob.REEL -> bodyX -= 14 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // it takes root: down, and leaves it is
         float f = ramp(dying, .05F, .9F);
         sink = 34 * U * f;
         bodyX += 30 * f;
         headX += 26 * f;
         aLz += 24 * f;
         aRz -= 24 * f;
         bill -= 40 * f;
         p.size("body", 1 + .16F * f, 1 - .35F * f, 1 + .16F * f);
      }
      p.move("root", 0, -sink, 0);
      p.turn("legL", 26 * s * walk, 0, 0).turn("legR", -26 * s * walk, 0, 0);
      p.move("body", 0, .8F * U * Math.abs(cos(step)) * walk, 0).turn("body", bodyX, bodyY, bodyZ).turn("head", headX, headY, 0);
      p.turn("armL", aL, 0, aLz).turn("foreL", fL, 0, 0).turn("armR", aR, 0, aRz).turn("foreR", fR, 0, 0).turn("bill", bill, 0, 0);
   }

   // ---------------------------------------------------------------- the Distaff

   private static void distaff(int id, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float spin = age * 9 + id, tipX = 4 * sin(age * .11F + id) + 7 * walk, tipZ = 4 * cos(age * .11F + id), aLx = 6 * sin(age * .1F), aRx = -6 * sin(age * .1F), out = 0, lift = .05F * Math.abs(sin(age * .2F)), rise = 0;
      boolean yarn = false, edge = false;
      float far = 1;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            float w = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 6, 32);
            // it leans on nothing, quite still
            spin = act == FloorMob.SLEEP ? id * 40 : id * 40 + t * t * .5F;
            tipX = tipX * (1 - w) + 9 * w;
            tipZ = tipZ * (1 - w) + 5 * w;
            aLx = aLx * (1 - w) + 34 * w;
            aRx = aRx * (1 - w) + 34 * w;
            lift *= 1 - w;
         }
         case Distaff.WHIRL -> {
            float go = hold(t, 6, 20, 78, 92);
            spin = age * 9 + id + 900 * ramp(t, 4, 20) + Math.max(0, t - 20) * 44;
            out = go;
            edge = t > 17 && t < 84;
            tipX = 12 * go * sin(age * .35F);
            tipZ = 12 * go * cos(age * .35F);
         }
         case Distaff.YARN -> {
            float back = hold(t, 0, 13, 15, 18), throwing = hold(t, 15, 18, 24, 32);
            spin = 0;
            aLx = -20 * back - 46 * throwing;
            aRx = 40 * back - 62 * throwing;
            tipX = -9 * back + 15 * throwing;
            tipZ = 0;
            yarn = t > 17 && t < 27;
            far = t < 19 ? 6 : 14 * (1 - .9F * ramp(t, 21, 27));
         }
         case Distaff.BOBBINS -> {
            rise = hold(t, 0, 6, 26, 38);
            aLx = -110 * rise;
            aRx = -110 * rise;
            tipX = -6 * rise;
         }
         case GateA6Creature.OPEN -> {
            // over on its side, turning slowly
            float f = ramp(t, 0, 7) * (1 - ramp(t, 46, 60));
            spin = t * 3;
            p.turn("root", 0, 0, 74 * f).move("root", 0, .5F * f, 0);
            tipX = tipZ = 0;
            aLx = 30 * f * sin(age * .5F);
            aRx = -30 * f * sin(age * .5F);
            lift = 0;
         }
         case FloorMob.REEL -> tipX = -20 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (dying > 0) {
         // it runs down like a top
         float f = ramp(dying, .45F, .9F);
         spin = 700 * (1 - (1 - dying) * (1 - dying));
         float wob = 22 * dying * (1 - f);
         tipX = wob * sin(age * .6F);
         tipZ = wob * cos(age * .6F);
         p.turn("root", 0, 0, 86 * f).move("root", 0, .5F * f, 0).size("wool", 1 - .5F * f, 1 - .3F * f, 1 - .5F * f);
         lift = 0;
      }
      p.turn("body", tipX, 0, tipZ).move("body", 0, lift, 0);
      if (act == Distaff.YARN) {
         p.turn("wool", 0, 8 * sin(age * .2F), 0);
      } else {
         p.turn("body", 0, spin % 360, 0);
      }
      p.turn("armL", aLx, -30 * out, 60 * out).turn("armR", aRx, 30 * out, -60 * out).turn("foreL", 8 * sin(age * .3F), -34 * out, 0).turn("foreR", -8 * sin(age * .3F), 34 * out, 0);
      p.size("wool", 1 + .02F * sin(age * .13F), 1 + .03F * sin(age * .1F), 1 + .02F * sin(age * .13F));
      if (yarn) {
         p.size("yarn", 1, 1, far);
      } else {
         p.hide("yarn");
      }
      if (edge) {
         p.turn("edge", 0, age * 50, 0);
      } else {
         p.hide("edge");
      }
   }

   // ---------------------------------------------------------------- the Threadbound Bull

   /** Up on his hind legs: the whole of him turns about them, and they stay where they are. */
   private static void rears(DeepArt.Pose p, float f) {
      float a = 34 * f, r = a * Mth.DEG_TO_RAD, y = 58 * cos(r) - 44 * sin(r), z = -58 * sin(r) - 44 * cos(r);
      p.turn("root", -a, 0, 0).move("root", 0, (58 - y) * U, (-44 - z) * U);
      p.turn("BL", a, 0, 0).turn("BR", a, 0, 0).turn("FL", -42 * f, 0, 0).turn("FR", -58 * f, 0, 0).turn("FLs", 74 * f, 0, 0).turn("FRs", 82 * f, 0, 0);
   }

   private static void bull(boolean runs, int phase, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float s = sin(step), slow = age * .05F, neckX = 10 + 5 * sin(slow * .8F), neckY = 9 * sin(slow * .5F), neckZ = 0, headX = 4 + 3 * sin(slow), headZ = 0, jaw = 0, down = 0, bodyX = 0, bodyZ = 0, bodyY = .9F * sin(slow), wool = phase >= 3 ? 1 : 0, back = 0, tail = 8 * sin(slow * 1.3F), kneel = 0;
      boolean lead = true, loop = false;
      float round = 1, high = 0;
      if (runs) {
         walk = 0;
      }
      switch (act) {
         case FloorMob.SLEEP -> neckX = 34;
         case FloorMob.WAKE -> neckX = 34 - 24 * ramp(t, 10, 40);
         case GateA6Bull.HORNS -> {
            // down to one side, through and up; then the other
            float a = hold(t, 0, 12, 13, 16), b = hold(t, 13, 16.5F, 20, 28), c = hold(t, 27, 31.5F, 34, 44);
            neckX = 10 + 26 * a + 2 * b + 4 * c;
            neckY = 36 * a - 40 * b + 40 * c;
            headZ = 20 * a - 30 * b + 30 * c;
            headX = 4 + 16 * a - 16 * b - 16 * c;
            bodyY = 6 * a - 8 * b + 8 * c;
         }
         case GateA6Bull.CHARGE -> {
            neckX = 10 + 22 * ramp(t, 0, 12);
            headX = 4 + 8 * ramp(t, 0, 12);
            neckY = 0;
            jaw = 9;
            if (t < GateA6Bull.SETS_OFF) {
               float k = t % 10, paw = hold(k, 1, 4, 5, 9);
               back = -5 * U * ramp(t, 0, 20);
               p.turn("FR", -26 * hold(k, 0, 2, 3, 5) + 24 * paw, 0, 0).turn("FRs", 44 * hold(k, 0, 2, 4, 6), 0, 0);
               down = 2 * U;
            }
         }
         case GateA6Bull.STAMP -> {
            float up = hold(t, 2, 18, 22, 26), hit = hold(t, 25, 26.5F, 29, 42);
            rears(p, up);
            neckX = 10 - 6 * up + 20 * hit;
            jaw = 20 * up;
            down = 4 * U * hit;
            p.turn("FLs", 12 * hit, 0, 0).turn("FRs", 12 * hit, 0, 0).turn("FL", -8 * hit, 0, 0).turn("FR", -8 * hit, 0, 0);
         }
         case GateA6Bull.FOLLOW -> {
            // his nose finds it
            float find = ramp(t, 0, 10);
            neckX = 10 + 27 * find;
            headX = 4 + 20 * find + 4 * sin(age * .8F) * find;
            neckY = 16 * sin(age * .22F) * (1 - ramp(t, 14, 24));
            if (t > GateA6Bull.LIGHTS) {
               headX = 14;
            }
         }
         case GateA6Bull.HEDGE -> {
            float up = hold(t, 2, 10, 32, 44);
            neckX = 10 - 30 * up;
            headX = 4 - 22 * up + 2 * up * sin(age * 1.6F);
            jaw = 26 * up;
         }
         case GateA6Bull.TOSS -> {
            float low = hold(t, 0, 14, 19, 22), up = hold(t, 20, 23, 28, 40);
            neckX = 10 + 34 * low - 40 * up;
            headX = 4 + 14 * low - 24 * up;
            neckY = 0;
            down = 4 * U * low;
         }
         case GateA6Bull.HOLDS -> {
            float gone = hold(t, 36, 40, 44, 52);
            neckX = -26 + 4 * sin(age * .7F) + 40 * gone;
            headX = -18 + 22 * gone;
            neckY = 8 * sin(age * .45F);
            headZ = 9 * sin(age * .6F);
         }
         case GateA6Bull.TAUT -> {
            // he sets his feet and leans back from it
            float pull = hold(t, 2, 26, 32, 35), let = hold(t, 33, 35, 38, 48);
            neckX = 10 - 22 * pull + 14 * let;
            headX = 4 + 16 * pull;
            back = -9 * U * pull + 5 * U * let;
            down = 5 * U * pull;
            neckY = 3 * pull * sin(age * 1.9F);
         }
         case GateA6Bull.WIND -> {
            // his head goes round, and the thread with it
            float r = t * .42F, in = hold(t, 0, 10, 88, 100);
            neckX = 4 + 16 * in * cos(r);
            neckY = 28 * in * sin(r);
            headZ = 14 * in * cos(r);
            bodyY = 5 * in * sin(r + 2);
            lead = false;
            loop = t > 14 && t < GateA6Bull.RING1 + 3 * GateA6Bull.RINGS + 4;
            int k = t < GateA6Bull.RING1 ? 0 : 1 + (int)((t - GateA6Bull.RING1) / GateA6Bull.RINGS);
            double[] band = GateA6Bull.band(k), was = GateA6Bull.band(Math.max(0, k - 1));
            float to = (float)(band[0] + band[1]) / 2, from = k == 0 ? 2 : (float)(was[0] + was[1]) / 2, since = k == 0 ? t - 14 : (t - GateA6Bull.RING1) % GateA6Bull.RINGS;
            round = from + (to - from) * ramp(since, 3, 17);
            high = 1.6F * (1 - ramp(since, 10, k == 0 ? 17 : 22));
         }
         case GateA6Bull.STUCK -> {
            // both horns in, and he pulls
            float f = 1 - ramp(t, 78, 90), tug = f * Math.max(0, sin(age * .42F));
            neckX = 10 + 22 * f;
            headX = 4 + 16 * f + 3 * f * sin(age * 1.4F);
            neckY = 9 * f * sin(age * .42F);
            back = -4 * U * tug;
            down = 3 * U * f;
            jaw = 14 * tug;
         }
         case GateA6Bull.BOUND -> {
            float f = ramp(t, 0, 8) * (1 - ramp(t, 126, 140));
            kneel = .8F * f;
            neckX = 10 - 8 * f;
            neckY = 15 * f * sin(age * .3F);
            headX = 4 + 4 * f;
            jaw = 14 * f * Math.max(0, sin(age * .3F));
            loop = f > .1F;
            round = 2.5F + .1F * sin(age * .9F);
            high = 3.4F;
            lead = false;
         }
         case GateA6Bull.OPEN -> {
            float f = ramp(t, 0, 7) * (1 - ramp(t, 36, 46));
            kneel = f;
            neckX = 10 - 12 * f;
            headX = 4 + 6 * f;
            neckY = 14 * f * sin(age * .16F);
            headZ = 8 * f * sin(age * .13F);
         }
         case GateLord.TURN -> {
            float up = hold(t, 6, 14, 40, 56);
            neckX = 10 - 32 * up;
            headX = 4 - 20 * up;
            jaw = 28 * up;
            if (phase >= 3) {
               wool = ramp(t, 14, 60);
               bodyZ = 4 * up * sin(age * 1.7F);
            }
         }
         case FloorMob.REEL -> neckX = 10 - 20 * hold(t, 0, 3, 8, 15);
         default -> {
         }
      }
      if (runs) {
         // a gallop: hind legs together, then the fore
         float w = age * .82F, f = sin(w), h = sin(w + 1.9F);
         p.turn("FL", 46 * f, 0, 0).turn("FR", 46 * sin(w - .45F), 0, 0).turn("BL", 44 * h, 0, 0).turn("BR", 44 * sin(w + 1.5F), 0, 0);
         p.turn("FLs", 40 * Math.max(0, cos(w)), 0, 0).turn("FRs", 40 * Math.max(0, cos(w - .45F)), 0, 0).turn("BLs", 34 * Math.max(0, cos(w + 1.9F)), 0, 0).turn("BRs", 34 * Math.max(0, cos(w + 1.5F)), 0, 0);
         p.move("root", 0, 3 * U * Math.abs(sin(w * .5F)), 0).turn("body", 4 * sin(w + .8F), 0, 0);
         neckX = 28 + 5 * sin(w);
         headX = 12;
         neckY = 0;
         tail = -46;
      }
      if (dying > 0) {
         // he noses for it, and does not find it; and he lies down like a calf
         float seek = hold(dying, 0, .1F, .26F, .36F), lie = ramp(dying, .3F, .62F), small = ramp(dying, .84F, 1);
         kneel = 0;
         neckX = 10 + 26 * seek - 22 * lie;
         headX = 4 + 18 * seek - 6 * lie;
         neckY = 24 * seek * sin(age * .16F) + 34 * lie;
         headZ = 12 * lie;
         down = 29 * U * lie;
         p.turn("FL", -86 * lie, 0, 7 * lie).turn("FR", -86 * lie, 0, -7 * lie).turn("BL", -80 * lie, 0, 12 * lie).turn("BR", -80 * lie, 0, -12 * lie);
         p.turn("FLs", 150 * lie, 0, 0).turn("FRs", 150 * lie, 0, 0).turn("BLs", 60 * lie, 0, 0).turn("BRs", 60 * lie, 0, 0);
         float k = 1 - .9F * small;
         p.size("root", k, k, k);
         lead = false;
         loop = false;
      }
      if (kneel > 0) {
         // on his knees in front
         bodyX += 12 * kneel;
         down += 11 * U * kneel;
         p.turn("FL", -46 * kneel, 0, 0).turn("FR", -46 * kneel, 0, 0).turn("FLs", 118 * kneel, 0, 0).turn("FRs", 118 * kneel, 0, 0).move("FL", 0, -7 * U * kneel, 0).move("FR", 0, -7 * U * kneel, 0);
         p.turn("BL", -9 * kneel, 0, 0).turn("BR", -9 * kneel, 0, 0);
      }
      for (String leg : new String[]{"FL", "FR", "BL", "BR"}) {
         boolean one = leg.equals("FL") || leg.equals("BR");
         float a = one ? s : -s, c = one ? cos(step) : -cos(step);
         p.turn(leg, 25 * a * walk, 0, 0).turn(leg + "s", 26 * Math.max(0, c) * walk, 0, 0).move(leg, 0, -down, back);
      }
      p.move("body", 0, .8F * U * Math.abs(cos(step)) * walk - down, back).turn("body", bodyX, bodyY, bodyZ + 1.6F * s * walk).size("body", 1 + .006F * sin(slow * 1.6F), 1 + .008F * sin(slow * 1.6F), 1);
      p.turn("neck", neckX, neckY, neckZ).turn("head", headX, neckY * .3F, headZ).turn("jaw", jaw, 0, 0);
      p.turn("ring", -(neckX + headX + bodyX) * .7F + 6 * sin(age * .13F), 0, 5 * sin(age * .11F));
      p.turn("earL", 0, 0, -6 + 9 * hold(age % 90, 0, 3, 5, 9)).turn("earR", 0, 0, 6 - 9 * hold((age + 40) % 120, 0, 3, 5, 9));
      p.turn("tail", tail * .3F, 0, tail).turn("tail2", tail * .3F, 0, tail * 1.4F);
      if (runs || act == GateA6Bull.STAMP || act == GateA6Bull.HOLDS || act == GateA6Bull.HORNS) {
         lead = false;
      }
      if (!lead) {
         p.hide("lead");
      }
      if (loop) {
         p.size("loop", round, 1 + round * .12F, round).move("loop", 0, high, 0).turn("loop", 0, age * 34, 0);
      } else {
         p.hide("loop");
      }
      if (wool < .03F) {
         p.hide("wool");
      } else {
         float w = .9F + .1F * wool;
         p.size("wool", w, w, w).hide("seams");
      }
      float blink = age % 130;
      if (blink < 5 || dying > .7F) {
         p.size("eye", 1, .1F, 1);
      } else if (act == GateA6Bull.OPEN || act == GateA6Bull.STUCK || act == GateA6Bull.BOUND) {
         p.size("eye", 1, .55F, 1);
      }
   }
}
