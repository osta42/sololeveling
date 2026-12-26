package com.sololeveling.client;

import com.sololeveling.FloorMob;

/**
 * How the three beasts of the Kennels move, reckoned from plain numbers. Turning a bone about x: more lowers what is in
 * front of it and swings what hangs from it backward. Legs' ends are what must look right, so a body that sinks folds them.
 */
final class Floor04Moves {
   private static final int FIRST = 10;

   private Floor04Moves() {
   }

   private static float sin(double a) {
      return (float)Math.sin(a);
   }

   private static float cos(double a) {
      return (float)Math.cos(a);
   }

   private static float ramp(float t, float a, float b) {
      return DeepArt.ramp(t, a, b);
   }

   private static float hold(float t, float a, float b, float c, float d) {
      return DeepArt.hold(t, a, b, c, d);
   }

   // ---------------------------------------------------------------- the Shorn

   /** Sinks onto folded legs: 0 stands, 1 lies on its belly. */
   private static void fold(DeepArt.Pose p, float fore, float hind) {
      float f = (float)Math.sqrt(fore), h = (float)Math.sqrt(hind);
      p.move("root", 0, -.6F * (fore + hind) / 2, 0).turn("body", 11 * (fore - hind), 0, 0);
      for (String k : new String[] {"L", "R"}) {
         p.turn("fore" + k, 62 * f, 0, 0).turn("shin" + k, -140 * f, 0, 0);
         p.turn("hind" + k, -46 * h, 0, 0).turn("hock" + k, 82 * h, 0, 0).turn("foot" + k, -94 * h, 0, 0);
      }
   }

   /** {@code latched}: its teeth are in someone. */
   static void shorn(DeepArt.Pose p, float age, boolean latched, int act, float t, float walk, float step, float dying) {
      float breath = sin(age * .21), quick = ramp(walk, .55F, .95F), trot = walk * (1 - quick);
      // always a little low in front, the head under the shoulders
      p.turn("neck", 20 + breath * 1.4F, sin(age * .043) * 5 * (1 - walk), 0).turn("head", -14 - breath, 0, sin(age * .031) * 4);
      p.size("waist", 1 + .02F * breath, 1 + .03F * breath, 1).turn("jaw", 5 + 4 * sin(age * .42), 0, 0);
      p.turn("tail", 6 + 5 * sin(age * .06), 9 * sin(age * .05), 0).turn("tail2", 10 * sin(age * .05 - .8), 12 * sin(age * .05 - .7), 0);
      p.turn("strap", 6 * sin(age * .11) + 26 * walk * sin(step * 2), 0, 9 * sin(age * .09));
      float twitch = hold(age % 71, 3, 5, 7, 11), other = hold(age % 53, 9, 11, 12, 16);
      p.turn("earL", -10 * twitch - 24 * quick, 26 * twitch, 0).turn("earR", -10 * other - 24 * quick, -26 * other, 0);
      p.turn("mane", 5 * sin(age * .13) + 8 * walk, 0, 0).turn("mane2", 5 * sin(age * .13 - 1) + 8 * walk, 0, 0);
      // trot: two and two across; the blades rise over the leg that carries
      for (int side = 0; side < 2; side++) {
         String k = side == 0 ? "L" : "R";
         double a = step + Math.PI * side, b = a + Math.PI;
         p.turn("fore" + k, 30 * trot * cos(a), 0, 0).turn("shin" + k, 34 * trot * Math.max(0, sin(a)), 0, 0).turn("blade" + (side == 0 ? "L" : "R"), -9 * trot * cos(a), 0, 0).move("blade" + k, 0, .05F * trot * -sin(a), 0);
         p.turn("hind" + k, 26 * trot * cos(b), 0, 0).turn("hock" + k, 30 * trot * Math.max(0, sin(b)), 0, 0).turn("foot" + k, -28 * trot * Math.max(0, sin(b)), 0, 0);
         // run: the hind legs reach past the fore, the back bends and springs open
         double g = step * .9 + .35 * side;
         p.turn("fore" + k, 48 * quick * cos(g), 0, 0).turn("shin" + k, quick * (18 + 44 * Math.max(0, sin(g))), 0, 0).move("blade" + k, 0, .06F * quick * sin(g), 0);
         p.turn("hind" + k, 44 * quick * cos(g + 2.5), 0, 0).turn("hock" + k, 40 * quick * Math.max(0, sin(g + 2.5)), 0, 0).turn("foot" + k, -30 * quick * Math.max(0, sin(g + 2.5)), 0, 0);
      }
      p.move("root", 0, .025F * trot * Math.abs(sin(step)) + .1F * quick * sin(step * .9 + .8), 0).turn("body", 7 * quick * sin(step * .9), 0, 2.5F * trot * sin(step));
      p.turn("waist", -13 * quick * sin(step * .9 + 1.1), 3 * trot * sin(step), 0).turn("neck", -10 * quick - 6 * quick * sin(step * .9), 0, 0).turn("tail", -26 * quick, 0, 0);
      switch (act) {
         case FloorMob.SLEEP -> asleep(p, age, 1);
         case FloorMob.WAKE -> {
            asleep(p, age, 1 - ramp(t, 3, 17));
            // stretches out of it, and every hair on end
            float s = hold(t, 7, 13, 17, 24);
            p.turn("neck", -26 * s, 0, 0).turn("jaw", 26 * s, 0, 0).size("mane", 1, 1 + .4F * s, 1).size("mane2", 1, 1 + .4F * s, 1);
         }
         case FloorMob.REEL -> {
            float s = hold(t, 0, 3, 16, 32);
            fold(p, .28F * s, .1F * s);
            p.turn("root", 0, 0, 15 * s * sin(t * .33)).turn("neck", -20 * s, 40 * s * sin(t * .5), 0).turn("head", 0, 0, 30 * s * sin(t * .43)).turn("jaw", 24 * s, 0, 0);
            p.turn("earL", -30 * s, 0, 0).turn("earR", -30 * s, 0, 0);
         }
         case FIRST -> { // snap: 13
            float back = hold(t, 0, 8, 11, 13), out = hold(t, 11, 13, 15, 21);
            fold(p, .16F * back, .3F * back);
            p.move("root", 0, 0, -.22F * back + .34F * out).turn("neck", -34 * back + 8 * out, 0, 0).turn("head", 22 * back - 10 * out, 0, 14 * out).move("neck", 0, .02F * back, .16F * out);
            p.turn("jaw", 40 * hold(t, 6, 11, 12.4F, 13.4F), 0, 0).turn("earL", -44 * (back + out) / 1.3F, 0, 0).turn("earR", -44 * (back + out) / 1.3F, 0, 0);
            p.turn("foreR", -30 * out, 0, 0).turn("hindL", 24 * out, 0, 0).turn("hindR", 20 * out, 0, 0).turn("tail", -20 * out, 0, 0);
         }
         case FIRST + 1 -> { // leap: off at 16, down at 25
            float down = hold(t, 0, 11, 14.5F, 17), air = hold(t, 15, 18, 23, 27), land = hold(t, 23, 26, 30, 39), shake = down * sin(t * 2.4) * .8F;
            fold(p, .34F * down + .42F * land, .56F * down + .1F * land);
            p.turn("waist", 5 * shake, 6 * shake, 0).turn("neck", 6 * down - 24 * air + 16 * land, 0, 0).turn("head", -6 * down + 14 * air, 0, 0).turn("jaw", 14 * down + 34 * air, 0, 0);
            p.turn("body", -16 * hold(t, 15, 17, 19, 23) + 12 * hold(t, 20, 23, 25, 29), 0, 0).turn("waist", -10 * air, 0, 0);
            for (String k : new String[] {"L", "R"}) {
               p.turn("fore" + k, -66 * air, 0, k.equals("L") ? -7 * air : 7 * air).turn("shin" + k, 22 * air, 0, 0).turn("hind" + k, 66 * air, 0, 0).turn("hock" + k, -38 * air, 0, 0).turn("foot" + k, 44 * air, 0, 0);
               p.turn("ear" + k, -46 * (down + air) / 1.2F, 0, 0).move("blade" + k, 0, .09F * down, 0);
            }
            p.turn("tail", -34 * air + 20 * down, 0, 0);
         }
         case FIRST + 2 -> { // hamstring: 14
            float low = hold(t, 0, 7, 15, 24), bite = hold(t, 11.5F, 14, 16, 21);
            fold(p, .4F * low, .24F * low);
            p.turn("neck", 14 * low - 4 * bite, 18 * low - 34 * bite, 0).turn("head", -8 * low, 0, 62 * low - 20 * bite).move("neck", 0, 0, .17F * bite).move("root", 0, 0, .3F * bite - .1F * low);
            p.turn("jaw", 38 * hold(t, 5, 11, 13.4F, 14.4F), 0, 0).turn("earL", -50 * low, 0, 0).turn("earR", -50 * low, 0, 0).turn("tail", 26 * low, 0, 0);
            p.turn("body", 0, 0, -6 * low);
         }
         case FIRST + 3 -> { // eats
            float e = hold(t, 0, 8, 70, 80), tear = hold(t % 22, 9, 13, 14, 20);
            fold(p, .42F * e, .06F * e);
            p.turn("neck", 34 * e - 20 * e * tear, 16 * e * tear * sin(t * 1.3), 0).turn("head", 16 * e, 0, 24 * e * tear * sin(t * 1.3)).turn("jaw", 12 * e + 14 * e * Math.abs(sin(t * .7)), 0, 0);
            p.turn("foreL", -14 * e, 0, 0).turn("tail", 18 * e, 0, 0).turn("waist", -3 * e * tear, 0, 0);
         }
         case FIRST + 4 -> { // rends: teeth in at 14, shakes at 20 and 26, off at 30
            float coil = hold(t, 0, 10, 12, 14), bite = latched ? hold(t, 12, 14, 28, 31) : hold(t, 12, 14, 17, 25), off = latched ? hold(t, 29, 31, 34, 40) : 0;
            float tug = latched ? hold(t, 16, 19, 20.5F, 23) - hold(t, 22, 25, 26.5F, 29) : 0, pull = Math.abs(tug);
            fold(p, .1F * coil + .3F * bite + .2F * off, .42F * coil + .2F * pull + .3F * hold(t, 28, 30, 31, 34) * (latched ? 1 : 0));
            p.move("root", 0, 0, -.28F * coil + .32F * bite - .16F * pull).turn("neck", -24 * coil + 14 * bite - 12 * pull, -10 * coil + 34 * tug, 0).move("neck", 0, 0, .14F * bite);
            p.turn("head", 18 * coil - 8 * bite, 12 * tug, 20 * coil * sin(t * .9F) * .3F + 46 * tug).turn("jaw", 46 * hold(t, 4, 11, 13, 14.2F) + (latched ? 9 * bite : 0) + 26 * off, 0, 0);
            p.turn("body", -4 * pull, -8 * tug, 0).turn("waist", 6 * coil, -16 * tug, 5 * tug).turn("tail", 26 * coil - 18 * bite, -26 * tug, 0);
            p.size("mane", 1, 1 + .45F * Math.max(coil, bite), 1).size("mane2", 1, 1 + .45F * Math.max(coil, bite), 1);
            for (String k : new String[] {"L", "R"}) {
               // braced: the forelegs stand out before it, the hind ones dig in
               p.turn("fore" + k, -34 * bite + 30 * off, 0, k.equals("L") ? -9 * bite : 9 * bite).turn("hind" + k, 16 * pull - 34 * off, 0, 0).turn("ear" + k, -48 * Math.max(coil, bite), 0, 0);
            }
         }
         default -> {
         }
      }
      if (dying > 0) {
         float fall = ramp(dying, .08F, .5F), limp = ramp(dying, .3F, .75F);
         p.turn("root", 0, 0, 86 * fall * fall).move("root", -.35F * fall, .3F * fall, 0);
         p.turn("neck", 14 * fall - 30 * hold(dying, 0, .12F, .2F, .45F), -26 * limp, 0).turn("jaw", 22 * limp, 0, 0).turn("tail", 14 * limp, 0, 0);
         for (String k : new String[] {"L", "R"}) {
            float kick = sin(dying * 40 + (k.equals("L") ? 0 : 2)) * (1 - limp) * fall;
            p.turn("fore" + k, 24 * limp + 24 * kick, 0, 0).turn("shin" + k, -30 * limp, 0, 0).turn("hind" + k, -18 * limp - 24 * kick, 0, 0).turn("hock" + k, 26 * limp, 0, 0);
         }
      }
   }

   private static void asleep(DeepArt.Pose p, float age, float k) {
      fold(p, k, k);
      p.turn("neck", 24 * k, 58 * k, 0).turn("head", 10 * k, 36 * k, 10 * k).turn("waist", 0, -18 * k, 0).turn("tail", 10 * k, -52 * k, 0).turn("tail2", 0, -40 * k, 0);
      p.size("waist", 1 + .03F * k * sin(age * .07), 1 + .04F * k * sin(age * .07), 1).turn("jaw", -7 * k, 0, 0);
      float dream = hold(age % 190, 20, 24, 40, 50) * k;
      p.turn("footL", 9 * dream * sin(age * 1.1), 0, 0).turn("shinR", 7 * dream * sin(age * .9), 0, 0).turn("earL", -20 * dream, 0, 0);
   }

   // ---------------------------------------------------------------- the Hark

   /** {@code up}: hanging by its leash, or not; {@code leash}: how many blocks of that there are over its back. */
   static void hark(DeepArt.Pose p, float age, boolean up, float leash, boolean hears, int act, float t, float walk, float step, float dying) {
      float breath = sin(age * .16), hang = up ? 1 : 0;
      if (act == FIRST + 1) {
         // lets go: over in the fall, so that it lands on its hands
         hang = 1 - ramp(t, 14, 21);
      } else if (act == FIRST + 6) {
         // up from the ground: over on the way, hands to the chain
         hang = ramp(t, 14, 25);
      }
      if (dying > 0) {
         hang *= 1 - ramp(dying, .05F, .3F);
      }
      float sway = hang * (act == FloorMob.SLEEP ? 1.6F : 1);
      p.turn("root", 0, 0, 180 * hang).move("root", 0, 1.12F * hang, 0);
      p.turn("body", 0, 9 * sway * sin(age * .045), 0).turn("hips", 5 * sway * sin(age * .06), 0, 6 * sway * sin(age * .052));
      p.turn("wrap", 10 * sin(age * .1), 0, 8 * sin(age * .08) + 150 * hang);
      p.size("drum", 1 + .03F * breath, 1 + .05F * breath, 1 + .03F * breath).turn("jaw", 4 + 2 * breath, 0, 0);
      for (int i = 0; i < 6; i++) {
         float left = leash + .35F - i;
         if (hang < .5F || left <= .02F) {
            p.hide("leash" + i);
         } else if (left < 1) {
            p.size("leash" + i, 1, left, 1);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String k = side < 0 ? "L" : "R";
         // ears never still: each turns by itself, both the same way once there is something to hear
         float own = 13 * sin(age * .07 + side) + 18 * hold((age + side * 23) % 61, 4, 7, 12, 18), at = hears ? 0 : 1;
         p.turn("ear" + k, -6 * at + (hears ? 10 : 0), side * (own * at - (hears ? 24 : 0)), side * (hears ? 5 * sin(age * .9) : 4 * breath));
         // hanging, hands and feet meet on the chain
         p.turn("arm" + k, 0, 0, side * -70 * hang).turn("fore" + k, 25 * hang, 0, side * 38 * hang).turn("hand" + k, -30 * hang, 0, side * 14 * hang);
         p.turn("leg" + k, 0, 0, side * -58 * hang).turn("shin" + k, -44 * hang, 0, side * 28 * hang).turn("paw" + k, 30 * hang, 0, 0);
         // on the ground it goes low and wide, like a spider that has four
         float on = 1 - hang;
         double a = step * 1.1 + (side < 0 ? 0 : Math.PI);
         p.turn("arm" + k, 0, side * 26 * walk * on * cos(a), side * 20 * walk * on * Math.max(0, sin(a))).turn("fore" + k, 0, 0, side * -10 * walk * on * Math.max(0, sin(a)));
         p.turn("leg" + k, 0, side * -24 * walk * on * cos(a + Math.PI), side * 18 * walk * on * Math.max(0, -sin(a)));
      }
      p.move("root", 0, -.04F * walk * (1 - hang) * Math.abs(sin(step * 1.1)), 0).turn("body", 0, 6 * walk * (1 - hang) * sin(step * 1.1), 0);
      p.turn("neck", -8 * (1 - hang) - 24 * hang, 10 * sin(age * .037), 0).turn("head", 0, 0, 14 * sin(age * .029) + (hears ? 12 * sin(age * .21) : 0));
      switch (act) {
         case FloorMob.SLEEP -> closed(p, age, 1);
         case FloorMob.WAKE -> {
            float open = ramp(t, 6, 16);
            closed(p, age, 1 - open);
            p.turn("head", -18 * hold(t, 8, 13, 16, 24), 0, 0);
         }
         case FloorMob.REEL -> {
            float s = hold(t, 0, 3, 18, 34);
            p.turn("root", 0, 0, 12 * s * sin(t * .4)).turn("neck", 26 * s, 34 * s * sin(t * .6), 0).turn("jaw", 20 * s, 0, 0);
            p.turn("earL", 46 * s, 30 * s, 0).turn("earR", 46 * s, -30 * s, 0);
         }
         case FIRST -> { // cries: breath in to 24, out to 44
            float in = hold(t, 0, 22, 23.5F, 26), out = hold(t, 23, 25, 36, 45), shake = out * sin(t * 3.1);
            p.size("drum", 1 + .42F * in - .16F * out + .05F * shake, 1 + .75F * in - .3F * out, 1 + .42F * in - .16F * out + .05F * shake);
            p.size("body", 1 + .07F * in, 1 + .1F * in, 1).turn("neck", -26 * in + 14 * out, 0, 0).turn("head", -16 * in + 6 * out + 2 * shake, 0, 3 * shake).turn("jaw", 6 * in + 56 * out + 3 * shake, 0, 0);
            p.turn("earL", 18 * in - 34 * out, 26 * in - 34 * out, 5 * shake).turn("earR", 18 * in - 34 * out, -26 * in + 34 * out, -5 * shake).size("earL", 1 + .14F * in, 1 + .14F * in, 1).size("earR", 1 + .14F * in, 1 + .14F * in, 1);
            p.turn("wrap", 60 * out, 0, 0).turn("body", -6 * in + 5 * out, 0, 0);
         }
         case FIRST + 1 -> { // drops
            float draw = hold(t, 0, 10, 13, 16), land = hold(t, 18, 20.5F, 24, 34), air = hold(t, 14, 16, 18, 20);
            p.move("root", 0, .16F * draw - .3F * land, 0).turn("body", 0, 12 * draw * sin(t * 1.9), 0).turn("jaw", 16 * draw + 34 * air, 0, 0);
            for (int side = -1; side <= 1; side += 2) {
               String k = side < 0 ? "L" : "R";
               p.turn("arm" + k, 0, 0, side * (40 * air + 32 * land)).turn("fore" + k, 0, 0, side * (30 * air - 34 * land)).turn("leg" + k, 0, 0, side * (30 * air + 30 * land)).turn("shin" + k, 0, 0, side * -32 * land).turn("ear" + k, 40 * land, 0, 0);
            }
         }
         case FIRST + 2 -> { // rakes: 13
            float lift = hold(t, 0, 9, 11, 14), cut = hold(t, 11, 14, 16, 23);
            p.turn("body", -14 * lift + 8 * cut, -24 * lift + 32 * cut, 0).move("root", 0, .06F * lift, .2F * cut);
            p.turn("armR", -46 * lift - 20 * cut, 30 * lift - 58 * cut, 34 * lift - 10 * cut).turn("foreR", -50 * lift - 40 * cut, 0, -10 * lift).turn("handR", 40 * lift - 30 * cut, 0, 0);
            p.turn("jaw", 30 * cut + 8 * lift, 0, 0).turn("earL", 24 * lift, 0, 0).turn("earR", 24 * lift, 0, 0).turn("neck", 8 * lift, 20 * lift - 20 * cut, 0);
         }
         case FIRST + 3 -> { // listens, low on its leash
            float s = hold(t, 0, 10, 50, 60);
            p.turn("neck", -16 * s, 42 * s * sin(t * .11), 0).turn("head", 0, 0, 24 * s * sin(t * .11 + .7));
            p.turn("earL", 12 * s, -22 * s + 34 * s * sin(t * .19), 0).turn("earR", 12 * s, 22 * s + 34 * s * sin(t * .23 + 1), 0).turn("hips", 14 * s * sin(t * .09), 0, 0);
            // one hand lets go and feels at the air
            p.turn("armR", -30 * s, 0, 58 * s + 8 * s * sin(t * .3)).turn("foreR", -34 * s, 0, 20 * s).turn("handR", 26 * s * sin(t * .4), 0, 0);
         }
         case FIRST + 4 -> { // eats
            float e = hold(t, 0, 8, 70, 80), tear = hold(t % 18, 7, 10, 11, 16);
            p.turn("body", 16 * e, 0, 0).move("root", 0, -.1F * e, 0).turn("neck", 26 * e - 18 * e * tear, 0, 0).turn("head", 8 * e, 0, 22 * e * tear * sin(t * 1.4)).turn("jaw", 18 * e * Math.abs(sin(t * .6)), 0, 0);
            p.turn("armL", 0, 0, -12 * e).turn("armR", 0, 0, 12 * e).turn("earL", 30 * e, 0, 0).turn("earR", 30 * e, 0, 0);
         }
         case FIRST + 5 -> { // shrieks at one: drawn back to 20, thrown forward from 22
            float in = hold(t, 0, 17, 20, 22.5F), out = hold(t, 20.5F, 23, 31, 40), shake = out * sin(t * 4.3);
            p.turn("neck", 30 * in - 26 * out, 0, 2 * shake).move("neck", 0, 0, -.08F * in + .2F * out).turn("head", -22 * in + 6 * out, 0, 5 * shake).turn("jaw", 10 * in + 68 * out + 4 * shake, 0, 0);
            p.size("drum", 1 + .2F * in - .22F * out, 1 + .5F * in - .4F * out, 1 + .3F * in - .2F * out).turn("body", 9 * in - 11 * out, 0, 0).turn("hips", -12 * in + 16 * out, 0, 0);
            // both ears close to a horn about the mouth
            p.turn("earL", 24 * in + 10 * out, -20 * in + 58 * out, 6 * shake).turn("earR", 24 * in + 10 * out, 20 * in - 58 * out, -6 * shake).size("earL", 1, 1 + .2F * out, 1).size("earR", 1, 1 + .2F * out, 1);
            p.turn("armR", 0, 16 * out, 0).turn("armL", 0, -16 * out, 0).turn("wrap", 70 * out, 0, 0);
         }
         case FIRST + 6 -> { // climbs: gathers to 13, leaps, takes the chain
            float low = hold(t, 0, 9, 12, 15), leap = hold(t, 13, 16, 19, 25), take = hold(t, 20, 24, 26, 30);
            p.move("root", 0, -.26F * low, 0).turn("body", -14 * low + 24 * leap, 0, 0).turn("neck", -34 * low - 20 * leap, 0, 0).turn("jaw", 18 * leap, 0, 0);
            for (int side = -1; side <= 1; side += 2) {
               String k = side < 0 ? "L" : "R";
               p.turn("arm" + k, -20 * leap, 0, side * (30 * low + 52 * leap)).turn("fore" + k, 0, 0, side * (-32 * low + 46 * leap)).turn("leg" + k, 26 * leap, 0, side * (30 * low - 24 * leap)).turn("shin" + k, 20 * leap, 0, side * (-32 * low + 20 * leap));
               p.turn("ear" + k, 34 * leap, 0, 0).turn("hand" + k, 30 * take, 0, 0);
            }
            p.turn("hips", 22 * take, 0, 12 * take * sin(t * .8));
         }
         case FIRST + 7 -> { // along the track, hand over hand, trailing behind its chain
            float on = ramp(t, 0, 6), reach = sin(t * .62);
            p.turn("body", 20 * on, 12 * on * reach, 0).turn("hips", 18 * on + 6 * on * sin(t * .62 - .9), 0, 11 * on * reach).turn("neck", -22 * on, -8 * on * reach, 0).turn("jaw", 12 * on, 0, 0);
            for (int side = -1; side <= 1; side += 2) {
               String k = side < 0 ? "L" : "R";
               float mine = Math.max(0, side * reach) * on, rest = Math.max(0, -side * reach) * on;
               p.turn("arm" + k, -26 * mine + 14 * rest, 0, side * -16 * mine).turn("fore" + k, -30 * mine + 10 * rest, 0, side * 12 * mine).turn("hand" + k, 24 * mine, 0, 0);
               p.turn("leg" + k, 16 * rest - 8 * mine, 0, side * 14 * rest).turn("ear" + k, 40 * on + 5 * sin(t * 1.3 + side), 0, 0);
            }
            p.turn("wrap", 40 * on, 0, 0);
         }
         default -> {
         }
      }
      if (dying > 0) {
         float down = ramp(dying, .2F, .55F), curl = ramp(dying, .45F, .95F);
         p.move("root", 0, -.36F * down, 0).turn("root", 0, 0, 22 * down).turn("neck", 24 * down, 20 * curl, 0).turn("jaw", 26 * down - 10 * curl, 0, 0).size("drum", 1 - .2F * curl, 1 - .5F * curl, 1 - .2F * curl);
         for (int side = -1; side <= 1; side += 2) {
            String k = side < 0 ? "L" : "R";
            p.turn("arm" + k, 0, 0, side * (38 * down - 60 * curl)).turn("fore" + k, 0, 0, side * (-40 * down - 40 * curl)).turn("leg" + k, 0, 0, side * (36 * down - 56 * curl)).turn("shin" + k, 0, 0, side * (-38 * down - 40 * curl));
            p.turn("ear" + k, 60 * down, side * -34 * curl, 0);
         }
      }
   }

   /** The ears shut over the face like hands. */
   private static void closed(DeepArt.Pose p, float age, float k) {
      p.turn("neck", 40 * k, 0, 0).turn("head", 34 * k, 0, 0).turn("jaw", -4 * k, 0, 0);
      p.turn("earL", 20 * k, 64 * k, 0).turn("earR", 20 * k, -64 * k, 0).size("earL", 1 - .16F * k, 1, 1).size("earR", 1 - .16F * k, 1, 1);
      p.size("drum", 1 + .04F * k * sin(age * .06), 1 + .1F * k * sin(age * .06), 1);
   }

   // ---------------------------------------------------------------- the Yoked

   private static void kneel(DeepArt.Pose p, float fore, float hind) {
      float f = (float)Math.sqrt(fore), h = (float)Math.sqrt(hind);
      p.move("root", 0, -.72F * (fore + hind) / 2, 0).turn("body", 13 * (fore - hind), 0, 0);
      for (String k : new String[] {"L", "R"}) {
         p.turn("fore" + k, -58 * f, 0, 0).turn("shin" + k, 140 * f, 0, 0);
         p.turn("hind" + k, -52 * h, 0, 0).turn("hock" + k, 82 * h, 0, 0);
      }
   }

   /** {@code held}: it has caught someone on its bars. */
   static void yoked(DeepArt.Pose p, float age, boolean meal, boolean right, boolean held, int act, float t, float walk, float step, float dying) {
      float breath = sin(age * .1);
      double g = step * .62;
      p.size("rump", 1 + .012F * breath, 1 + .016F * breath, 1).turn("neck", 9 + 2.2F * breath, sin(age * .03) * 7 * (1 - walk), 0).turn("head", 2 - breath, 0, 2 * sin(age * .041));
      p.turn("jaw", 4 + 3 * sin(age * .1 - .6), 0, 0).turn("ring", 9 * sin(age * .13) + 24 * walk * sin(g * 2), 0, 0).turn("tail", 5 * sin(age * .07), 0, 16 * sin(age * .055));
      // the frame is heavier than its wearer: it comes after every step, and drags the shoulder round
      p.turn("yoke", 1.2F * breath + 3 * walk * sin(g * 2 - .8), 0, 1.4F * sin(age * .035) + 3.4F * walk * sin(g - .9));
      float off = act == FIRST ? 30 : 14;
      float run = (act == FIRST || act == FIRST + 7) && t > off ? ramp(t, off, off + 4) : 0, go = walk * (1 - run);
      for (int side = 0; side < 2; side++) {
         String k = side == 0 ? "L" : "R";
         double a = g + Math.PI * side, b = a + Math.PI * .55;
         p.turn("fore" + k, 25 * go * cos(a), 0, 0).turn("shin" + k, 34 * go * Math.max(0, sin(a)), 0, 0).turn("hind" + k, 23 * go * cos(b), 0, 0).turn("hock" + k, 24 * go * Math.max(0, sin(b)), 0, 0);
         double r = t * .62 + .5 * side;
         p.turn("fore" + k, 42 * run * cos(r), 0, 0).turn("shin" + k, 46 * run * Math.max(0, sin(r)), 0, 0).turn("hind" + k, 40 * run * cos(r + 2.6), 0, 0).turn("hock" + k, 30 * run * Math.max(0, sin(r + 2.6)), 0, 0);
      }
      p.move("root", 0, -.035F * go * Math.abs(cos(g)), 0).turn("body", 1.6F * go * sin(g * 2), 2 * go * sin(g), 3.6F * go * sin(g)).turn("rump", 0, -4 * go * sin(g), -3 * go * sin(g));
      p.turn("neck", 3 * go * sin(g * 2 + .6), 0, 0);
      if (run > 0) {
         double r = t * .62;
         p.move("root", 0, .09F * run * sin(r + .9), 0).turn("body", 6 * run * sin(r), 0, 0).turn("neck", 22 * run, 0, 0).turn("head", 14 * run, 0, 0).turn("tail", -50 * run, 0, 0).turn("yoke", 4 * sin(r - .8), 0, 3 * sin(r * 2));
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            if (meal) {
               eats(p, age, 1);
            } else {
               kneel(p, 1, 1);
               lift(p, .2F);
               p.turn("neck", 20, 14, 0).turn("head", -8, 0, 0).size("rump", 1 + .02F * breath, 1 + .03F * breath, 1);
            }
         }
         case FloorMob.WAKE -> {
            float up = 1 - ramp(t, 4, 24), roar = hold(t, 14, 21, 27, 34);
            if (meal) {
               eats(p, age, up);
            } else {
               kneel(p, up, up * ramp(t, 40, 0));
               lift(p, .2F * up);
               p.turn("neck", 20 * up, 14 * up, 0).turn("head", -8 * up, 0, 0);
            }
            p.turn("neck", -26 * roar, 0, 0).turn("head", -10 * roar, 0, 4 * roar * sin(t * 1.4)).turn("jaw", 34 * roar, 0, 0).turn("body", -5 * roar, 0, 0).turn("yoke", 4 * roar * sin(t * 1.7), 0, 3 * roar * sin(t * 1.3));
         }
         case FloorMob.REEL -> {
            float s = hold(t, 0, 4, 20, 36);
            kneel(p, .4F * s, 0);
            p.turn("root", 0, 0, 7 * s * sin(t * .26)).turn("neck", 14 * s, 24 * s * sin(t * .3), 0).turn("head", 0, 0, 18 * s * sin(t * .34)).turn("jaw", 18 * s, 0, 0).turn("yoke", 0, 0, 9 * s * sin(t * .3 - .8));
         }
         case FIRST -> { // charge: paws for 30, then runs
            float set = hold(t, 0, 9, 29, 34);
            kneel(p, .13F * set, 0);
            p.turn("neck", 20 * set, 0, 0).turn("head", 12 * set, 0, 0).move("root", 0, 0, -.18F * hold(t, 18, 28, 30, 33));
            // the hoof goes out, bites, and drags
            float cycle = t < 30 ? (t + 5) % 9 : 0, out = hold(cycle, 0, 3, 3.6F, 8) * set;
            p.turn("foreR", -34 * out + 14 * set * hold(cycle, 5, 7, 7.5F, 9), 0, 0).turn("shinR", 40 * hold(cycle, 0, 1.6F, 2.2F, 4) * set, 0, 0).turn("body", 0, 0, 3 * out).turn("jaw", 12 * set, 0, 0).turn("tail", 0, 0, 24 * set * sin(t * .5));
         }
         case FIRST + 1 -> { // hook: down on one side, up across at 21
            int side = right ? -1 : 1;
            float down = hold(t, 0, 12, 17, 21), up = hold(t, 18, 22, 25, 38);
            kneel(p, .24F * down, 0);
            p.turn("neck", 24 * down - 40 * up, side * (44 * down - 50 * up), 0).turn("head", 10 * down - 18 * up, side * (14 * down - 22 * up), side * (-24 * down + 30 * up)).turn("jaw", 8 * down + 26 * up, 0, 0);
            p.turn("body", -9 * up, side * (13 * down - 22 * up), side * (-6 * down + 9 * up)).turn("yoke", 0, 0, side * (-4 * down + 8 * up)).turn("rump", 0, side * (-9 * down + 14 * up), 0);
            p.turn("foreL", -10 * up, 0, 0).turn("foreR", -10 * up, 0, 0);
         }
         case FIRST + 2 -> { // stamp: rears, and is down at 22
            float rear = hold(t, 2, 15, 19, 22), hit = hold(t, 21, 22.6F, 26, 38);
            // round its hind feet
            p.turn("root", -27 * rear, 0, 0).move("root", 0, .69F * rear - .13F * hit, -.17F * rear);
            for (String k : new String[] {"L", "R"}) {
               p.turn("hind" + k, 27 * rear, 0, 0).turn("fore" + k, -40 * rear - 14 * hit, 0, 0).turn("shin" + k, 74 * rear + 30 * hit, 0, 0);
            }
            p.turn("neck", 16 * rear + 14 * hit, 0, 0).turn("jaw", 26 * rear, 0, 0).turn("yoke", -5 * rear + 9 * hit * cos(t * .9), 0, 4 * hit * sin(t)).turn("tail", 20 * rear, 0, 0).turn("body", 4 * hit, 0, 0);
         }
         case FIRST + 3 -> { // its frame has caught: it hauls, and hauls, and comes free
            float s = hold(t, 0, 2, 52, 60), knock = hold(t, 0, 2, 5, 14), haul = hold((t + 6) % 14, 0, 6, 8, 11) * s * ramp(t, 8, 16);
            kneel(p, .18F * s + .2F * knock, .12F * haul);
            p.turn("body", 3 * s, 5 * haul * sin(t * .22), -9 * s).turn("yoke", 9 * s, 0, 7 * s - 2 * haul).turn("neck", 22 * s - 30 * haul, 22 * s * sin(t * .31), 0).turn("head", 0, 0, 20 * haul * sin(t * .5)).turn("jaw", 12 * s + 24 * haul, 0, 0);
            p.move("root", 0, 0, .1F * s - .22F * haul).turn("hindL", 12 * haul, 0, 0).turn("hindR", 20 * haul, 0, 0).turn("foreL", -22 * haul, 0, 0).turn("foreR", -14 * haul, 0, 0).turn("tail", 0, 0, 40 * haul);
         }
         case FIRST + 4 -> eats(p, t, hold(t, 0, 7, 33, 40));
         case FIRST + 5 -> { // toss: bars under at 19, up at 22; with a load on them it throws it over at 43
            float down = hold(t, 0, 13, 18.5F, 22), up = held ? hold(t, 19, 23.5F, 36, 41) : hold(t, 19, 23, 26, 37);
            float dip = held ? hold(t, 34, 39, 40.5F, 43) : 0, over = held ? hold(t, 40.5F, 44, 48, 61) : 0, heave = held ? up * sin(t * .8) : 0;
            kneel(p, .4F * down + .2F * dip + .14F * hold(t, 47, 51, 54, 61) * (held ? 1 : 0), .1F * over);
            // round its hind feet, as when it rears
            float rear = 7 * up + 19 * over;
            p.turn("root", -rear, 0, 0).move("root", 0, .026F * rear, -.006F * rear);
            p.turn("neck", 26 * down - 34 * up + 12 * dip - 52 * over, 5 * heave, 0).turn("head", 16 * down - 14 * up - 22 * over, 0, 7 * heave).turn("jaw", 10 * down + 16 * up + 30 * over, 0, 0);
            p.turn("yoke", 9 * down - 9 * up + 5 * dip - 14 * over + 2 * heave, 0, 3 * heave).turn("body", 3 * down, 0, 3 * heave).turn("tail", 26 * over, 0, 20 * up * sin(t * .5));
            for (String k : new String[] {"L", "R"}) {
               p.turn("hind" + k, rear, 0, 0).turn("fore" + k, .6F * rear - 40 * over, 0, 0).turn("shin" + k, 62 * over, 0, 0);
            }
         }
         case FIRST + 6 -> { // wheels: slides, sits back, throws its front across, and is set by 20
            int side = right ? -1 : 1;
            float slide = hold(t, 0, 3, 5, 9), about = hold(t, 3, 8, 13, 19), set = ramp(t, 14, 20), beat = Math.abs(sin(t * .55)) * about;
            kneel(p, .13F * set + .1F * slide, .34F * about + .3F * slide);
            p.move("root", 0, .05F * beat, -.1F * slide).turn("body", 0, side * 9 * about, side * 9 * about).turn("rump", 0, side * -20 * about, side * -6 * about);
            p.turn("neck", -20 * slide + 20 * set, side * 34 * about, 0).turn("head", 12 * set, side * 14 * about, side * 8 * about).turn("jaw", 26 * hold(t, 8, 11, 15, 20), 0, 0);
            // the frame swings on after the turn is done
            p.turn("yoke", 7 * slide, side * -7 * about, side * (-11 * about + 6 * hold(t, 13, 16, 17, 20)));
            for (int i = 0; i < 2; i++) {
               String k = i == 0 ? "L" : "R";
               float step2 = Math.max(0, sin(t * 1.1 + Math.PI * i)) * about;
               p.turn("fore" + k, -30 * slide - 26 * step2, 0, side * 14 * step2).turn("shin" + k, 48 * step2, 0, 0);
            }
            p.turn("tail", 0, side * 30 * about, 0);
         }
         case FIRST + 7 -> { // gathers itself a second time, already set
            float set = 1 - ramp(t, 13, 18), dig = hold(t, 2, 6, 7, 11);
            kneel(p, .13F * set + .08F * hold(t, 6, 12, 13, 16), 0);
            p.turn("neck", 20 * set, 0, 0).turn("head", 12 * set, 0, 0).move("root", 0, 0, -.2F * hold(t, 4, 12, 14, 17));
            p.turn("foreL", -30 * dig, 0, 0).turn("shinL", 42 * dig, 0, 0).turn("jaw", 14 * set, 0, 0).turn("tail", 0, 0, 26 * set * sin(t * .7)).turn("yoke", 0, 0, 4 * set * sin(t * .8) * ramp(t, 0, 3));
         }
         default -> {
         }
      }
      if (dying > 0) {
         // the knees go, then the rest; the frame comes down straight and stays on its own feet
         float fore = ramp(dying, .05F, .36F), hind = ramp(dying, .25F, .6F), limp = ramp(dying, .5F, .9F);
         kneel(p, fore, hind);
         lift(p, .2F * Math.min(fore, hind));
         p.turn("neck", 30 * fore - 44 * hold(dying, 0, .08F, .16F, .34F), 14 * limp, 0).turn("head", 6 * limp, 0, 16 * limp).turn("jaw", 20 * limp, 0, 0).turn("rump", 0, 0, 9 * limp).turn("tail", 0, 0, -14 * limp);
      }
   }

   /** The body is on the floor but the frame, which hangs lower than half of it, stands there first. */
   private static void lift(DeepArt.Pose p, float by) {
      p.move("yoke", 0, by, 0);
   }

   private static void eats(DeepArt.Pose p, float t, float e) {
      float tear = hold(t % 26, 10, 15, 17, 24);
      kneel(p, .3F * e, 0);
      p.turn("neck", 30 * e - 16 * e * tear, 6 * e * sin(t * .1), 0).turn("head", 22 * e - 6 * e * tear, 0, 16 * e * tear * sin(t * .9)).turn("jaw", 14 * e * Math.abs(sin(t * .35)) + 6 * e, 0, 0).turn("yoke", -5 * e, 0, 3 * e * tear * sin(t * .9));
   }
}
