package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateC5Crowd.Ballast;
import com.sololeveling.GateC5Crowd.Rigger;
import com.sololeveling.GateC5Crowd.Washing;
import com.sololeveling.GateC5Ropewalker;
import com.sololeveling.GateC5Square;
import com.sololeveling.GateLord;

/**
 * How those of Rope City move, from what they are doing and for how long. Forward is +z, the right hand at -x. A hanging
 * arm goes forward with a negative first turn; the right one goes out with a negative third, the left with a positive.
 */
final class GateC5Moves {
   private static final float TURN = 6.2832F;

   private GateC5Moves() {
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

   private static float mix(float a, float b, float k) {
      return a + (b - a) * k;
   }

   /** Draws a warning on the ground out to its size, or leaves it away. */
   private static void warn(DeepArt.Pose p, String bone, boolean shown, float x, float z) {
      if (shown) {
         p.size(bone, Math.max(0.01F, x), 1, Math.max(0.01F, z));
      } else {
         p.hide(bone);
      }
   }

   // ================================================================ the Washing

   static void washing(DeepArt.Pose p, int act, float t, float age, float walk, float dying, boolean holds) {
      warn(p, "lane", act == Washing.WRAP && t < Washing.SNAPS + 1, 1, (float)Washing.LONG * ramp(t, 0, 9));
      warn(p, "slap", act == Washing.SLAP && t < Washing.SLAPS, 3.0F * ramp(t, 0, 5), 3.0F * ramp(t, 0, 5));
      float air = sin(age * 0.13F), slow = sin(age * 0.071F + 1);
      if (dying > 0) {
         // whatever held it up lets go
         float k = ramp(dying, 0, 0.45F), flat = ramp(dying, 0.3F, 0.7F);
         p.hide("line").turn("body", 74 * flat, 24 * flat, 0).move("body", 0, -1.45F * k, 0).size("body", 1 + 0.12F * flat, 1 - 0.25F * k, 1 - 0.55F * flat);
         p.turn("armR", 20 * k, 0, -70 * flat).turn("armL", -20 * k, 0, 60 * flat).turn("hem", 24 * k * (1 - flat), 0, 8 * flat).turn("legR", 0, 0, -16 * flat).turn("legL", 0, 0, 22 * flat).turn("shinL", 40 * flat, 0, 0);
         return;
      }
      // cloth in the wind: every part a little later than the one above it
      p.turn("hem", 5 * sin(age * 0.13F - 0.8F), 0, 3 * slow);
      p.turn("legR", 6 * sin(age * 0.13F - 1.6F), 0, 0).turn("legL", 6 * sin(age * 0.13F - 1.9F), 0, 0).turn("shinR", 7 * sin(age * 0.13F - 2.4F), 0, 0).turn("shinL", 7 * sin(age * 0.13F - 2.7F), 0, 0);
      if (act == FloorMob.SLEEP) {
         p.turn("body", 5 * air, 0, 0).turn("armR", 5 * sin(age * 0.13F - 0.5F), 0, -4).turn("armL", 5 * sin(age * 0.13F - 0.7F), 0, 4);
         return;
      }
      float aR = -22 + 8 * air, aL = -30 - 8 * air, zR = -34, zL = 34, fR = -26, fL = -26, bx = 6 + 26 * walk, by = 0, bz = 4 * slow, trail = 30 * walk, up = 0.05F * air;
      switch (act) {
         case FloorMob.WAKE -> {
            // it fills, tugs twice, and is off its line
            float k = ramp(t, 4, 18), tug = hold(t, 3, 5, 6, 9) + hold(t, 9, 11, 12, 15);
            aR *= k;
            aL *= k;
            zR = -4 - 30 * k - 30 * tug;
            zL = 4 + 30 * k + 30 * tug;
            bx *= k;
            up -= 0.16F * tug;
            p.size("body", 1 + 0.1F * hold(t, 2, 6, 14, 20), 1, 1 + 0.25F * hold(t, 2, 6, 14, 20));
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 16);
            bx = -26 * k;
            trail = -34 * k;
            zR = -34 - 50 * k;
            zL = 34 + 50 * k;
         }
         case Washing.SLAP -> {
            float back = hold(t, 0, 9, 10, 13), on = hold(t, 10, 13, 15, 24);
            by = -62 * back + 58 * on;
            aR = mix(aR, -84, Math.max(back, on));
            zR = mix(zR, -76 + 80 * on, Math.max(back, on));
            fR = -26 * (1 - Math.max(back, on)) + 34 * back - 14 * on;
            bx = 6 - 12 * back + 22 * on;
            trail = -16 * back + 30 * on;
         }
         case Washing.WRAP -> {
            if (holds) {
               // round them, and tight
               float pull = sin(t * 0.7F);
               bx = 4;
               aR = -82;
               aL = -82;
               zR = 26 + 5 * pull;
               zL = -26 - 5 * pull;
               fR = -62;
               fL = -62;
               trail = -38;
               p.turn("legR", -20, 0, 16).turn("legL", -20, 0, -16).turn("shinR", 30, 0, 14).turn("shinL", 30, 0, -14);
               break;
            }
            // two snaps, as when somebody shakes out a sheet; then it comes flat
            float snap = hold(t, 0, 2, 3, 6) + hold(t, 6, 8, 9, 12), wide = ramp(t, 2, 12), go = ramp(t, Washing.SNAPS - 2, Washing.SNAPS + 2) * (1 - ramp(t, Washing.SNAPS + Washing.FLIES, Washing.SNAPS + Washing.FLIES + 9));
            aR = mix(mix(aR, -10, wide), -96, go);
            aL = mix(mix(aL, -10, wide), -96, go);
            zR = mix(mix(zR, -92, wide), -34, go) - 14 * snap;
            zL = mix(mix(zL, 92, wide), 34, go) + 14 * snap;
            fR = fL = -10 - 20 * go;
            bx = -14 * wide * (1 - go) + 58 * go;
            trail = 26 * snap + 20 * go;
            up += 0.22F * wide * (1 - go);
         }
         case Washing.DOWN -> {
            float k = ramp(t, 0, 6) * (1 - ramp(t, 40, 50)), stir = sin(t * 0.6F) * k;
            bx = 80 * k;
            up = -1.42F * k;
            zR = -34 - 50 * k + 12 * stir;
            zL = 34 + 44 * k + 12 * stir;
            aR = aL = -20 * (1 - k);
            trail = 0;
            p.size("body", 1 + 0.1F * k, 1, 1 - 0.35F * k);
         }
         default -> {
         }
      }
      p.turn("body", bx, by, bz).move("body", 0, up, 0).turn("armR", aR, 0, zR).turn("armL", aL, 0, zL).turn("foreR", fR, 0, 0).turn("foreL", fL, 0, 0).turn("hem", trail, 0, 0).turn("legR", trail * 0.5F, 0, 0).turn("legL", trail * 0.4F, 0, 0).turn("line", 0, 3 * slow, 5 * air);
   }

   // ================================================================ the Rigger

   static void rigger(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean caught, boolean lowered) {
      warn(p, "lane", act == Rigger.GRAPNEL && t < Rigger.THROWS + 1, 1, (float)Rigger.LANE * ramp(t, 0, 7));
      warn(p, "hook", act == Rigger.HOOK && t < Rigger.HOOKS, 2.8F * ramp(t, 0, 5), 2.8F * ramp(t, 0, 5));
      boolean hangs = act == Rigger.SWING && t > Rigger.LETS - 5 && t < Rigger.LETS + Rigger.SAILS || act == FloorMob.WAKE && lowered && t < 36;
      if (!hangs) {
         p.hide("swing");
      }
      if (act != Rigger.GRAPNEL || t > Rigger.THROWS + 19 || dying > 0) {
         p.hide("line").hide("grapnel");
      }
      float a = sin(step * TURN), idle = 1 - walk;
      float lR = -32 * a * walk, lL = 32 * a * walk, sR = 8 + 30 * Math.max(0, a) * walk, sL = 8 + 30 * Math.max(0, -a) * walk;
      float aR = 14 * a * walk - 12, aL = -14 * a * walk - 12, zR = -14, zL = 14, fR = -30, fL = -30, bx = 8 + 8 * walk, by = 5 * a * walk, bz = 0, head = -6 + 3 * sin(age * 0.06F), headY = 14 * sin(age * 0.037F) * idle, up = -0.02F, reel = 0;
      float wheel = step * 120;
      if (dying > 0) {
         // its line runs out, and there is nothing left to hold it up
         float k = ramp(dying, 0, 0.3F), down = ramp(dying, 0.25F, 0.65F);
         p.turn("wheel", 1400 * dying, 0, 0).turn("drum", -1400 * dying, 0, 0).turn("body", -14 * k + 60 * down, 0, 16 * down).move("hips", 0, -0.72F * down, 0).turn("head", -20 * k + 50 * down, 0, 0);
         p.turn("legR", -70 * down, 0, -20 * down).turn("legL", -84 * down, 0, 24 * down).turn("shinR", 60 * down, 0, 0).turn("shinL", 40 * down, 0, 0).turn("armR", -20 * k, 0, -50 * k + 30 * down).turn("armL", -20 * k, 0, 50 * k - 30 * down);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // hung up by its own wheel, and everything else let go
            bx = 22;
            head = 40;
            headY = 0;
            aR = aL = -20;
            fR = fL = -4;
            zR = -4;
            zL = 4;
         }
         case FloorMob.WAKE -> {
            if (lowered) {
               float down = 1 - ramp(t, 0, 27), land = hold(t, 25, 28, 30, 38);
               up = 10 * down - 0.2F * land;
               p.move("swing", 0, 10 * down + 12 * ramp(t, 29, 36), 0);
               wheel = 900 * down;
               zR = -14 - 146 * (1 - ramp(t, 27, 33));
               fR = -30 * ramp(t, 27, 33);
               lR = -24 * down - 20 * land;
               lL = 10 * down - 20 * land;
               sR = 40 * down + 40 * land;
               sL = 20 * down + 40 * land;
            } else {
               float k = 1 - ramp(t, 2, 12);
               bx = 22 * k + 8 * (1 - k);
               head = 40 * k - 14 * hold(t, 10, 14, 16, 22);
               wheel = 700 * ramp(t, 3, 16);
               zR = -14 - 40 * hold(t, 8, 12, 15, 22);
               zL = 14 + 40 * hold(t, 8, 12, 15, 22);
            }
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bx = -20 * k;
            head = -18 * k;
            zR = -14 - 50 * k;
            zL = 14 + 50 * k;
            wheel = -300 * k;
         }
         case Rigger.GRAPNEL -> {
            float whirl = hold(t, 0, 4, 14, 18), out = hold(t, 15, 18, 34, 42);
            aR = mix(-12, -168, whirl) - 74 * out;
            fR = -30 * (1 - Math.max(whirl, out));
            zR = mix(-14, -8, Math.max(whirl, out));
            by = -26 * whirl + 18 * out;
            bx = -4 * whirl + 14 * out;
            aL = -12 - 50 * out;
            lL = -20 * out;
            lR = 18 * out;
            if (t < Rigger.THROWS) {
               float round = t * 46, r = 0.3F + 1.0F * ramp(t, 0, 8), c = (float)Math.toRadians(round);
               p.move("line", 0, 1.5F * whirl + 0.3F, -0.2F).turn("line", 6, round, 0).size("line", 1, 1, r);
               p.move("grapnel", sin(c) * r, 1.4F * whirl + 0.3F, -0.2F + (float)Math.cos(c) * r).turn("grapnel", 0, round, 0);
            } else {
               float far = 11.4F * ramp(t, Rigger.THROWS - 1, Rigger.THROWS + 2) * (1 - ramp(t, Rigger.THROWS + (caught ? 3 : 5), Rigger.THROWS + 18));
               p.size("line", 1, 1, Math.max(0.05F, far)).move("grapnel", 0, 0, far).turn("grapnel", 0, 0, t * 20);
               wheel = -t * 50;
               reel = t * 50;
               bx = mix(bx, -16, hold(t, 22, 26, 32, 38));
            }
         }
         case Rigger.HOOK -> {
            float back = hold(t, 0, 8, 9, 12), on = hold(t, 9, 12, 15, 24);
            by = -48 * back + 50 * on;
            aR = -12 - 96 * Math.max(back, on);
            zR = -14 - 60 * back + 40 * on;
            fR = -30 * (1 - on) - 40 * back;
            bx = 8 + 16 * on;
            lL = -24 * on;
            lR = 16 * on;
         }
         case Rigger.SWING -> {
            float grip = ramp(t, 4, 12) * (1 - ramp(t, Rigger.LETS + Rigger.SAILS, Rigger.LETS + Rigger.SAILS + 6)), fly = hold(t, Rigger.LETS - 2, Rigger.LETS + 3, Rigger.LETS + Rigger.SAILS - 3, Rigger.LETS + Rigger.SAILS + 2), land = hold(t, Rigger.LETS + Rigger.SAILS - 2, Rigger.LETS + Rigger.SAILS + 2, Rigger.LETS + Rigger.SAILS + 8, Rigger.LETS + Rigger.SAILS + 16);
            aR = mix(-12, -172, grip);
            aL = mix(-12, -172, grip);
            fR = fL = -30 * (1 - grip);
            up = -0.2F * hold(t, 6, 13, 14, 17) - 0.28F * land;
            lR = -58 * fly - 26 * land;
            lL = -46 * fly - 34 * land;
            sR = 8 + 20 * fly + 50 * land;
            sL = 8 + 30 * fly + 50 * land;
            bx = 8 - 24 * fly + 20 * land;
            wheel = t * 30 * grip;
            p.turn("swing", 18 * fly, 0, 0);
         }
         case Rigger.DOWN -> {
            float k = ramp(t, 0, 7) * (1 - ramp(t, 40, 50));
            up = -0.76F * k;
            lR = -82 * k;
            lL = -74 * k;
            sR = 20;
            sL = 30;
            bx = 8 + 22 * k + 6 * sin(t * 0.2F) * k;
            head = 26 * k;
            headY = 16 * sin(t * 0.4F) * k;
            zR = -14 - 20 * k;
            zL = 14 + 20 * k;
            wheel = t * 25 * k;
         }
         default -> {
         }
      }
      p.turn("legR", lR, 0, 0).turn("legL", lL, 0, 0).turn("shinR", sR, 0, 0).turn("shinL", sL, 0, 0).move("hips", 0, up, 0).turn("body", bx, by, bz).turn("head", head, headY, 0).turn("wheel", wheel, 0, 0).turn("drum", reel - wheel * 0.5F, 0, 0);
      p.turn("armR", aR, 0, zR).turn("armL", aL, 0, zL).turn("foreR", fR, 0, 0).turn("foreL", fL, 0, 0).turn("hookR", 6 * sin(age * 0.09F), 0, 0).turn("hookL", 6 * sin(age * 0.09F + 1), 0, 0);
   }

   // ================================================================ the Ballast

   static void ballast(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean elite, boolean lowered) {
      float reach = elite ? 4.3F : 3.4F;
      warn(p, "fist", act == Ballast.WEIGHT && t < Ballast.STRIKES, reach * ramp(t, 0, 6), reach * ramp(t, 0, 6));
      float a = sin(step * TURN);
      if (dying > 0) {
         // the net gives; stone goes where stone goes
         float k = ramp(dying, 0, 0.25F), down = ramp(dying, 0.2F, 0.5F), jolt = hold(dying, 0.48F, 0.53F, 0.55F, 0.7F);
         p.turn("body", 8 * k + 12 * down, 0, 13 * sin(dying * 40) * k * (1 - down)).move("body", 0, -0.62F * down + 0.07F * jolt, 0).size("body", 1 + 0.2F * down, 1 - 0.34F * down, 1 + 0.2F * down).turn("head", 20 * down, 0, 24 * down);
         p.turn("armR", 0, 0, -28 * down).turn("armL", 0, 0, 28 * down).turn("weightR", 0, 0, 28 * down).turn("weightL", 0, 0, -28 * down).turn("legR", 0, 0, -46 * down).turn("legL", 0, 0, 46 * down);
         return;
      }
      float lR = -20 * a * walk, lL = 20 * a * walk, bx = 3 + 5 * walk, by = 0, bz = 7 * a * walk, up = 0.05F * Math.abs(a) * walk, aR = 12 * a * walk, aL = -12 * a * walk, zR = -9, zL = 9, wR = 9 * sin(step * TURN - 1) * walk, wL = -9 * sin(step * TURN - 1) * walk, head = 3 * sin(age * 0.05F), headY = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            // a net of stones that somebody has set down
            up = -0.46F;
            bx = 0;
            aR = aL = 0;
            zR = -5;
            zL = 5;
            head = 10;
            p.turn("legR", 0, 0, -30).turn("legL", 0, 0, 30);
         }
         case FloorMob.WAKE -> {
            if (lowered) {
               float down = 1 - ramp(t, 0, 27), land = hold(t, 25, 28, 30, 38);
               up = 10 * down * down - 0.3F * land;
               zR = -9 - 40 * hold(t, 2, 8, 24, 30);
               zL = 9 + 40 * hold(t, 2, 8, 24, 30);
               p.move("legR", 0, up, 0).move("legL", 0, up, 0);
            } else {
               float k = 1 - ramp(t, 4, 18);
               up = -0.46F * k + 0.05F * sin(t * 1.4F) * k;
               bz = 6 * sin(t * 0.9F) * hold(t, 2, 6, 14, 20);
               p.turn("legR", 0, 0, -30 * k).turn("legL", 0, 0, 30 * k);
            }
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bx = -14 * k;
            zR = -9 - 30 * k;
            zL = 9 + 30 * k;
         }
         case Ballast.WEIGHT -> {
            float back = hold(t, 0, 11, 12, 16), on = hold(t, 12, 16, 22, 34);
            by = -74 * back + 64 * on;
            aR = -78 * Math.max(back, on);
            zR = -9 - 68 * back + 50 * on;
            wR = 40 * back * -1 + 66 * on;
            bx = 3 - 8 * back + 16 * on;
            bz = -8 * back + 8 * on;
            aL = -30 * on + 20 * back;
            zL = 9 + 22 * back;
            lL = -18 * on;
            lR = 14 * on;
         }
         case Ballast.DROP -> {
            float squat = hold(t, 2, 16, 18, 21), fly = hold(t, 19, 23, 30, 34), land = hold(t, 32, 35, 41, 54);
            up = -0.42F * squat - 0.46F * land;
            bx = 14 * squat - 8 * fly + 8 * land;
            zR = -9 + 4 * squat - 70 * fly - 24 * land;
            zL = 9 - 4 * squat + 70 * fly + 24 * land;
            aR = 26 * squat;
            aL = 26 * squat;
            p.turn("legR", -30 * fly, 0, -26 * (squat + land)).turn("legL", -30 * fly, 0, 26 * (squat + land));
         }
         case Ballast.DAZED -> {
            float k = hold(t, 0, 4, 30, 40);
            by = 90 * hold(t, 0, 3, 5, 16);
            bz = 11 * sin(t * 0.3F) * k;
            bx = -6 * k;
            head = 14 * k;
            headY = 40 * sin(t * 0.35F) * k;
            zR = -9 - 26 * k;
            zL = 9 + 26 * k;
            wR = 24 * sin(t * 0.4F) * k;
            wL = -24 * sin(t * 0.4F) * k;
         }
         case Ballast.TOLL -> {
            float up2 = hold(t, 0, 14, 20, 24), ring = hold(t, 22, 25, 28, 40);
            aR = -164 * up2 - 120 * ring;
            aL = -164 * up2 - 120 * ring;
            zR = -9 - 26 * up2 + 26 * ring;
            zL = 9 + 26 * up2 - 26 * ring;
            bx = -10 * up2 + 6 * ring;
            up = 0.06F * up2;
            p.turn("bell", 0, 0, 14 * sin(t * 1.5F) * ring).size("bell", 1 + 0.06F * ring, 1, 1 + 0.06F * ring);
         }
         default -> {
         }
      }
      p.turn("body", bx, by, bz).move("body", 0, up, 0).turn("legR", lR, 0, 0).turn("legL", lL, 0, 0).turn("head", head, headY, 0).turn("armR", aR, 0, zR).turn("armL", aL, 0, zL).turn("weightR", wR, 0, 0).turn("weightL", wL, 0, 0);
   }

   // ================================================================ the Ropewalker

   /** Where everything of him is. The pole is moved, and his hands are laid on it. */
   private static final class Stance {
      float hx, hy, hz, up, out, bx, by, bz, head, headY, headZ, lR, lRz, lL, lLz, sR, sL, fR, fL, tail = 6, tailZ, belt;
      /** The pole: moved from before his chest, turned, slid along itself; how far from its middle each hand holds it. */
      float px, py, pz, rx, ry, rz, slide, gR = 9, gL = 9, plumb;
      /** How far each hand is off the pole, and where that arm is then. */
      float offR, offL, aR = -12, aRz = -20, eR = -16, aL = -12, aLz = 20, eL = -16;

      void put(DeepArt.Pose p, float age) {
         p.turn("hips", this.hx, this.hy, this.hz).move("hips", 0, this.up, this.out).turn("body", this.bx, this.by, this.bz).turn("head", this.head, this.headY, this.headZ);
         p.turn("legR", this.lR, 0, this.lRz).turn("legL", this.lL, 0, this.lLz).turn("shinR", this.sR, 0, 0).turn("shinL", this.sL, 0, 0).turn("footR", this.fR, 0, 0).turn("footL", this.fL, 0, 0);
         p.turn("sash", this.tail * 0.6F, 0, this.tailZ).turn("tail", this.tail, 0, this.tailZ).turn("belt", this.belt, 0, 0);
         double[] along = this.along(1);
         p.turn("pole", this.rx, this.ry, this.rz).move("pole", (this.px + (float)along[0] * this.slide) / 16, (this.py + (float)along[1] * this.slide) / 16, (this.pz + (float)along[2] * this.slide) / 16);
         // what hangs from its ends hangs down, whatever the pole does
         p.turn("plumbR", 0, 0, -this.rz + this.plumb + 6 * sin(age * 0.11F)).turn("plumbL", 0, 0, -this.rz + this.plumb + 6 * sin(age * 0.11F + 1));
         this.arm(p, "R", -1, this.gR, this.offR, this.aR, this.aRz, this.eR);
         this.arm(p, "L", 1, this.gL, this.offL, this.aL, this.aLz, this.eL);
      }

      /** One step along the pole. */
      private double[] along(double by) {
         double z = Math.toRadians(this.rz), x = Math.toRadians(this.rx), y = Math.toRadians(this.ry);
         double ax = Math.cos(z), ay = Math.sin(z), az = 0, by2 = ay * Math.cos(x) - az * Math.sin(x), bz2 = ay * Math.sin(x) + az * Math.cos(x);
         return new double[] {by * (ax * Math.cos(y) + bz2 * Math.sin(y)), by * by2, by * (-ax * Math.sin(y) + bz2 * Math.cos(y))};
      }

      /** An arm of two lengths from the shoulder to its place on the pole, the elbow down and out. */
      private void arm(DeepArt.Pose p, String k, int side, float grip, float off, float ax, float az, float elbow) {
         double[] g = this.along(side * grip);
         double dx = this.px + g[0] - side * 9, dy = 46 + this.py + g[1] - 62, dz = 12.4 + this.pz + g[2], far = Math.max(1.0E-3, Math.sqrt(dx * dx + dy * dy + dz * dz)), d = Math.clamp(far, 6.0, 31.2);
         double bend = Math.PI - Math.acos(Math.clamp((16 * 16 + 15.6 * 15.6 - d * d) / (2 * 16 * 15.6), -1.0, 1.0)), gamma = Math.atan2(15.6 * Math.sin(bend), 16 + 15.6 * Math.cos(bend));
         float x = (float)Math.toDegrees(gamma - Math.acos(Math.clamp(-dy / far, -1.0, 1.0))), y = (float)Math.toDegrees(Math.atan2(dx, dz));
         p.turn("arm" + k, mix(x, ax, off), y * (1 - off), az * off).turn("fore" + k, mix(-(float)Math.toDegrees(bend), elbow, off), 0, 0);
      }

      /** Down on the boards, on his face; {@code k} how far. */
      void flat(float k, float t) {
         this.hx = 82 * k;
         this.up = this.up * (1 - k) - 2.25F * k;
         this.lR = mix(this.lR, 8, k);
         this.lL = mix(this.lL, -6, k);
         this.lRz = -9 * k;
         this.lLz = 12 * k;
         this.sR = mix(this.sR, 6, k);
         this.sL = mix(this.sL, 34, k);
         this.bx = mix(this.bx, -4, k);
         this.head = mix(this.head, -18, k);
         this.offR = this.offL = k;
         this.aR = -150;
         this.aL = -128;
         this.aRz = -30;
         this.aLz = 40;
         this.eR = -20;
         this.eL = -34;
         // the pole lies beside him
         this.px = -16 * k;
         this.pz = 4 * k;
         this.py = 2 * k;
         this.rz = 90 * k;
         this.head += 5 * sin(t * 0.25F) * k;
      }

      /** Out of breath, bent over his pole. */
      void slack(float k, float t) {
         float breath = sin(t * 0.28F);
         this.bx = mix(this.bx, 34 + 5 * breath, k);
         this.head = mix(this.head, 20 - 5 * breath, k);
         this.up -= 0.34F * k;
         this.lR = mix(this.lR, -40, k);
         this.lL = mix(this.lL, -22, k);
         this.sR = mix(this.sR, 58, k);
         this.sL = mix(this.sL, 44, k);
         this.py = mix(this.py, -7, k);
      }
   }

   static void ropewalker(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, int lasts, boolean aloft, boolean holds, boolean tumbles, boolean second) {
      warn(p, "sweep", act == GateC5Ropewalker.SWEEP && t < GateC5Ropewalker.SWEEPS, 5.6F * ramp(t, 0, 6), 5.6F * ramp(t, 0, 6));
      if (act != GateC5Ropewalker.SWEEP || t < GateC5Ropewalker.SWEEPS + 1 || t > GateC5Ropewalker.CHOPS + 1) {
         p.hide("chop");
      }
      warn(p, "lane", act == GateC5Ropewalker.NOOSE && t < GateC5Ropewalker.NOOSES + 1, 1, (float)GateC5Ropewalker.LANE * ramp(t, 0, 8));
      if (act != FloorMob.WAKE) {
         p.hide("wire");
      }
      boolean noose = act == GateC5Ropewalker.NOOSE && dying == 0;
      if (!noose) {
         p.hide("noose").hide("loop");
      }
      if (second) {
         p.hide("tail");
      }
      Stance s = new Stance();
      float a = sin(step * TURN * 0.5F) * walk, sway = sin(age * 0.055F);
      // heel to toe, as on a rope, and the pole tells what his feet find
      s.lR = -30 * a;
      s.lL = 30 * a;
      s.lRz = 3 * walk;
      s.lLz = -3 * walk;
      s.sR = 5 + 30 * Math.max(0, sin(step * TURN * 0.5F + 1.1F)) * walk;
      s.sL = 5 - 30 * Math.min(0, sin(step * TURN * 0.5F + 1.1F)) * walk;
      s.fR = 10 * walk;
      s.fL = 10 * walk;
      s.up = -0.03F;
      s.bx = 2 + 6 * walk;
      s.by = 5 * a;
      s.head = 4 * walk + 2 * sin(age * 0.06F);
      s.headY = 6 * sin(age * 0.027F);
      s.rz = 5 * sway + 7 * a;
      s.bz = -2 * sway;
      s.tail = 6 + 16 * walk + 4 * sin(age * 0.09F);
      s.tailZ = 4 * sway;
      if (dying > 0) {
         // a knot goes at the crown of his head, and all of him runs down into a heap
         float shake = hold(dying, 0, 0.06F, 0.18F, 0.3F), run = ramp(dying, 0.2F, 0.86F);
         s.offR = s.offL = ramp(dying, 0.02F, 0.12F);
         s.aR = -40 * shake;
         s.aL = -30 * shake;
         s.aRz = -24 - 40 * shake;
         s.aLz = 24 + 40 * shake;
         s.py = -30 * ramp(dying, 0.06F, 0.2F);
         s.bz = 7 * sin(dying * 60) * shake;
         s.head = 12 * run;
         s.put(p, age);
         p.size("hips", 1 - 0.55F * run, Math.max(0.02F, 1 - run), 1 - 0.55F * run).move("hips", 0, -2.4F * run, 0).turn("hips", 0, 260 * run * run, 0);
         p.size("heap", Math.max(0.05F, ramp(run, 0, 0.6F)), Math.max(0.02F, run), Math.max(0.05F, ramp(run, 0, 0.6F))).turn("heap", 0, -300 * run, 0);
         if (run > 0.97F) {
            p.hide("hips");
         }
         return;
      }
      p.hide("heap");
      switch (act) {
         case FloorMob.WAKE -> {
            // in from the north on a rope of his own, and off its end on to the boards
            float on = 1 - ramp(t, 0, 40), stride = sin(t * 0.42F), k = 1 - ramp(t, 38, 44), bow = hold(t, 42, 45, 47, 50);
            s.up += 5.4F * on;
            s.out = -26 * on;
            s.lR = -26 * stride * k;
            s.lL = 26 * stride * k;
            s.sR = 6 + 30 * Math.max(0, sin(t * 0.42F + 1.1F)) * k;
            s.sL = 6 - 30 * Math.min(0, sin(t * 0.42F + 1.1F)) * k;
            s.rz = 12 * sin(t * 0.21F) * k;
            s.bz = -5 * sin(t * 0.21F) * k;
            s.head = 12 * bow;
            s.bx = 2 + 10 * bow;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            s.bx = -18 * k;
            s.rz = 34 * k;
            s.head = -14 * k;
            s.lR = -26 * k;
            s.sR = 30 * k;
         }
         case GateC5Ropewalker.SWEEP -> sweep(s, t);
         case GateC5Ropewalker.VAULT -> {
            float plant = hold(t, 2, 11, 16, 24), fly = hold(t, 12, 17, 27, 32), down = ramp(t, 24, 31), crouch = hold(t, 2, 10, 12, 15);
            s.up -= 0.5F * crouch;
            s.sR += 56 * crouch;
            s.sL += 56 * crouch;
            s.lR = -34 * crouch - 70 * fly;
            s.lL = -34 * crouch - 44 * fly;
            s.sR += 80 * fly;
            s.sL += 60 * fly;
            s.bx = 16 * crouch + 20 * fly;
            s.head = -14 * fly + 12 * down;
            s.rz = mix(0, 86, Math.max(plant, down));
            s.py = 8 * plant + 10 * fly - 4 * down;
            s.slide = 20 * plant - 22 * down;
            s.tail = 6 - 40 * fly;
         }
         case GateC5Ropewalker.NOOSE -> {
            float whirl = hold(t, 0, 7, 17, 21), out = ramp(t, 18, 22);
            s.offR = 1;
            s.aR = -12 - 148 * whirl - 72 * out;
            s.aRz = -20 + 8 * whirl;
            s.eR = -20 * (1 - Math.max(whirl, out));
            // the pole goes behind him, along his other arm
            s.gL = 2;
            s.px = 12 * ramp(t, 0, 7);
            s.rz = 62 * ramp(t, 0, 7);
            s.by = -14 * whirl + 16 * out;
            s.bx = -6 * whirl + 8 * out;
            if (t < GateC5Ropewalker.NOOSES) {
               float round = t * 30, r = 0.4F + 1.5F * ramp(t, 0, 10), c = (float)Math.toRadians(round);
               p.move("noose", -0.5F, 2.6F, -0.6F).turn("noose", 8, round, 0).size("noose", 1, 1, r);
               p.move("loop", -0.5F + sin(c) * r, 2.45F, -0.6F + (float)Math.cos(c) * r).turn("loop", 0, round, 0);
            } else if (holds) {
               p.size("noose", 1, 1, 2.6F).move("loop", 0, 0.3F, 2.2F).turn("noose", -6, 0, 0).size("loop", 0.8F, 1, 0.8F);
               s.bx = -16;
               s.lR = -18;
               s.lL = 14;
               s.sR = 24;
            } else {
               float far = 13 * ramp(t, GateC5Ropewalker.NOOSES - 1, GateC5Ropewalker.NOOSES + 3) * (1 - ramp(t, GateC5Ropewalker.NOOSES + 5, GateC5Ropewalker.NOOSES + 14));
               p.size("noose", 1, 1, Math.max(0.05F, far)).move("loop", 0, -0.6F * ramp(far, 0, 8), far).turn("noose", 2, 0, 0);
            }
         }
         case GateC5Ropewalker.CUT, GateC5Ropewalker.THREE -> {
            if (!aloft) {
               float k = hold(t % 1000, 0, 1, 2, 3);
               s.lR = -40;
               s.sR = 60;
               s.rz = 10 * sin(t * 0.5F) * k;
               break;
            }
            float at = act == GateC5Ropewalker.CUT ? t : (t - 1) % GateC5Ropewalker.EACH + 1, runs = act == GateC5Ropewalker.CUT ? GateC5Ropewalker.RUNS : 14, down = ramp(at, runs - 3, runs + 3), stride = sin(at * 0.95F), saw = sin(at * 0.75F);
            // up the rope at a run, then down on one knee, and the hook of his free hand goes to and fro
            s.lR = -44 * stride * (1 - down) - 84 * down;
            s.lL = 44 * stride * (1 - down) - 18 * down;
            s.sR = (20 + 40 * Math.max(0, stride)) * (1 - down) + 92 * down;
            s.sL = (20 + 40 * Math.max(0, -stride)) * (1 - down) + 104 * down;
            s.up -= 1.05F * down;
            s.bx = 22 * (1 - down) + 38 * down;
            s.by = 7 * saw * down;
            s.head = -10 * (1 - down) + 16 * down;
            s.offR = down;
            s.aR = -58 + 24 * saw;
            s.aRz = 4;
            s.eR = -34 - 20 * saw;
            s.gL = 1;
            s.rz = 9 * sin(at * 0.3F);
            s.py = 8 * down;
         }
         case GateC5Ropewalker.SKIP -> {
            float hop = hold(t, 0, 5, 8, 13), over = ramp(t, 8, 18), laid = 12 + GateC5Square.LAID, end = laid + GateC5Square.ROUND * GateC5Square.ROUNDS, on = 1 - ramp(t, end, end + 10);
            s.lR = -40 * hop - 10 * over;
            s.lL = -30 * hop + 6 * over;
            s.sR = 5 + 60 * hop + 8 * over * on;
            s.sL = 5 + 50 * hop;
            s.py = 34 * over * on;
            s.pz = -9 * over * on;
            s.rz = 4 * sway * on;
            s.bx = -6 * over * on;
            s.head = 14 * over * on;
            s.tail = 6 + 34 * ramp(t, laid, laid + 20) * on;
            s.lRz = -10 * over * on;
            s.lLz = 10 * over * on;
         }
         case GateC5Ropewalker.FALLEN -> {
            float fall = 1 - ramp(t, 24, 30), climb = ramp(t, 28, 34) * (1 - ramp(t, 70, 76)), flail = sin(t * 0.9F), pull = sin(t * 0.42F);
            s.offR = s.offL = 1;
            s.aR = mix(-60 + 60 * flail, -156 - 22 * pull, climb);
            s.aL = mix(-60 - 60 * flail, -156 + 22 * pull, climb);
            s.aRz = -60 * fall - 6;
            s.aLz = 60 * fall + 6;
            s.eR = -30 - 30 * pull * climb;
            s.eL = -30 + 30 * pull * climb;
            s.bx = -14 * fall;
            s.lR = -34 * fall + 30 * flail * fall - (30 + 26 * pull) * climb;
            s.lL = -34 * fall - 30 * flail * fall - (30 - 26 * pull) * climb;
            s.sR = 30 + (30 + 26 * pull) * climb;
            s.sL = 30 + (30 - 26 * pull) * climb;
            // on his back while he climbs
            s.pz = -24;
            s.rz = 40;
            s.head = -26;
            s.tail = 6 - 60 * fall;
         }
         case GateC5Ropewalker.RIDE -> {
            float up = ramp(t, 0, 5), knees = hold(t, 2, 9, 26, 33), land = hold(t, 30, 34, 36, 44);
            s.offR = up * (1 - ramp(t, 31, 36));
            s.aR = -170;
            s.aRz = -6;
            s.eR = 0;
            s.gL = 1;
            s.rz = 16 + 6 * sin(t * 0.3F);
            s.px = 6;
            s.lR = -58 * knees;
            s.lL = -34 * knees;
            s.sR = 5 + 50 * knees + 30 * land;
            s.sL = 5 + 30 * knees + 30 * land;
            s.up -= 0.3F * land;
            s.bx = -8 * knees + 14 * land;
            s.tail = 6 + 40 * knees;
         }
         case GateC5Ropewalker.SPENT -> spent(s, t, lasts, tumbles);
         case GateLord.TURN -> {
            // to the middle; he takes the great rope off his own shoulder and cuts it
            float hop = hold(t, 0, 6, 12, 17), cut = hold(t, 18, 23, 32, 36), wide = hold(t, 34, 39, 45, 50), saw = sin(t * 1.1F);
            s.lR = -50 * hop;
            s.lL = -24 * hop;
            s.sR = 5 + 70 * hop;
            s.sL = 5 + 40 * hop;
            s.offR = Math.max(cut, wide);
            s.aR = mix(-104 + 16 * saw, -40, wide);
            s.aRz = mix(48, -98, wide);
            s.eR = mix(-96 + 18 * saw, -6, wide);
            s.offL = wide;
            s.aL = -40;
            s.aLz = 98;
            s.eL = -6;
            s.gL = 1;
            s.bx = 10 * cut - 14 * wide;
            s.by = 14 * cut;
            s.head = 18 * cut - 24 * wide;
            s.headY = 26 * cut;
            s.py = -6 * cut;
         }
         default -> {
         }
      }
      s.put(p, age);
   }

   /** All round before him with the whole length of the pole; then up, and straight down. */
   private static void sweep(Stance s, float t) {
      float back = hold(t, 0, 11, 12, 15), go = ramp(t, 12, 19), end = ramp(t, 42, 52), up = hold(t, 19, 27, 28, 32), down = ramp(t, 28, 32), held = ramp(t, 2, 10) * (1 - end);
      s.ry = -90 * held;
      s.slide = 34 * held * (1 - 0.3F * back);
      s.gR = 10;
      s.gL = 8;
      s.by = (-104 * back + 92 * go * (1 - ramp(t, 20, 27))) * (1 - end);
      s.bx = 4 - 6 * back + 12 * hold(t, 14, 18, 20, 26) - 16 * up + 26 * down * (1 - end);
      s.rz = (6 + 92 * up - 15 * down * (1 - up)) * held;
      s.py = (2 + 18 * up - 7 * down * (1 - up)) * held;
      s.lL = -26 * go * (1 - end);
      s.lR = 20 * go * (1 - end);
      s.sR = 5 + 20 * go * (1 - end);
      s.sL = 5 + 22 * down * (1 - end);
      s.up -= 0.16F * down * (1 - end);
      s.head = -10 * up + 10 * down * (1 - end);
   }

   private static void spent(Stance s, float t, int lasts, boolean tumbles) {
      float back = ramp(t, lasts - 13, lasts);
      if (tumbles) {
         s.flat(ramp(t, 0, 8) * (1 - back), t);
         return;
      }
      float k = ramp(t, 0, 6) * (1 - back);
      switch (lasts) {
         case 34 -> {
            // the pole has been struck out of its way, and has him with it
            s.by = 70 * hold(t, 0, 4, 9, 24);
            s.ry = -60 * k;
            s.rz = 34 * k;
            s.slack(0.6F * k, t);
            s.lRz = -14 * k;
         }
         case 36 -> {
            s.offR = k;
            s.aR = -36 + 14 * sin(t * 0.5F);
            s.aRz = -8;
            s.eR = -50;
            s.gL = 1;
            s.rz = 50 * k;
            s.px = 10 * k;
            s.bx = 20 * k;
            s.head = 22 * k;
         }
         case 40 -> {
            // it stands in the boards to a third of its length; he pulls
            float pull = Math.abs(sin(t * 0.32F)) * k;
            s.rz = 88 * (1 - back);
            s.slide = -22 * (1 - back);
            s.pz = 5 * k;
            s.py = -4 * (1 - back);
            s.bx = 8 * k - 26 * pull;
            s.up -= 0.3F * k;
            s.lR = -44 * k;
            s.lL = 10 * k;
            s.sR = 50 * k;
            s.sL = 30 * k;
            s.head = 10 * k;
         }
         case 56 -> {
            // everything still goes round
            s.bz = 13 * sin(t * 0.22F) * k;
            s.bx = 9 * (float)Math.cos(t * 0.22F) * k;
            s.rz = -24 * sin(t * 0.22F - 0.6F) * k;
            s.headY = 24 * sin(t * 0.3F) * k;
            s.head = 8 * k;
            s.hz = -5 * sin(t * 0.22F) * k;
            s.lR = -16 * Math.max(0, sin(t * 0.22F)) * k;
            s.lL = 16 * Math.min(0, sin(t * 0.22F)) * k;
            s.sR = 5 - s.lR * 1.6F;
            s.sL = 5 - s.lL * 1.6F;
         }
         default -> s.slack(k, t);
      }
   }
}
