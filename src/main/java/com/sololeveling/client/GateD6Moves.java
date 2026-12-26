package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateD6Crowd.Galloper;
import com.sololeveling.GateD6Crowd.Hoopla;
import com.sololeveling.GateD6Ringmaster;
import com.sololeveling.GateLord;

/**
 * How those of the Iron Carousel move, from what they are doing and for how long. Forward is +z, the right hand at -x. A
 * hanging arm goes forward with a negative first turn; the right one goes out with a negative third, the left with a positive.
 */
final class GateD6Moves {
   private static final float TURN = 6.2832F;

   private GateD6Moves() {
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

   /** Draws a warning on the floor out to its size, or leaves it away. */
   private static void warn(DeepArt.Pose p, String bone, boolean shown, float x, float z) {
      if (shown) {
         p.size(bone, Math.max(0.01F, x), 1, Math.max(0.01F, z));
      } else {
         p.hide(bone);
      }
   }

   // ================================================================ horses

   /** In mid leap, as they were cast; {@code k} is how much of it. */
   private static void leap(DeepArt.Pose p, String n, float k) {
      p.turn(n + "body", -9 * k, 0, 0).turn(n + "fR", -62 * k, 0, 0).turn(n + "fR2", 78 * k, 0, 0).turn(n + "fL", -40 * k, 0, 0).turn(n + "fL2", 66 * k, 0, 0).turn(n + "bR", 38 * k, 0, 0).turn(n + "bR2", 14 * k, 0, 0);
      p.turn(n + "bL", 28 * k, 0, 0).turn(n + "bL2", 22 * k, 0, 0).turn(n + "neck", 8 * k, 0, 0).turn(n + "head", 10 * k, 0, 0).turn(n + "jaw", 14 * k, 0, 0).turn(n + "tail", -26 * k, 0, 0);
   }

   /** A gallop: {@code step} in strides, {@code k} how much of it. */
   static void gallop(DeepArt.Pose p, String n, float step, float k) {
      float a = step * TURN;
      foreleg(p, n + "fR", a, k);
      foreleg(p, n + "fL", a - 0.9F, k);
      hindleg(p, n + "bR", a + 2.6F, k);
      hindleg(p, n + "bL", a + 1.9F, k);
      p.move(n + "body", 0, 0.12F * sin(a + 0.6F) * k, 0).turn(n + "body", 6 * sin(a + 1.6F) * k, 0, 0).turn(n + "neck", -7 * sin(a + 1.2F) * k, 0, 0).turn(n + "head", 5 * sin(a + 0.8F) * k, 0, 0).turn(n + "tail", -22 * k + 7 * sin(a) * k, 0, 0);
   }

   private static void foreleg(DeepArt.Pose p, String bone, float a, float k) {
      p.turn(bone, (-14 - 46 * sin(a)) * k, 0, 0).turn(bone + "2", (34 + 40 * sin(a + 1.4F)) * k, 0, 0);
   }

   private static void hindleg(DeepArt.Pose p, String bone, float a, float k) {
      p.turn(bone, (4 - 40 * sin(a)) * k, 0, 0).turn(bone + "2", (20 + 26 * sin(a + 1.2F)) * k, 0, 0);
   }

   static void horse(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean runs, boolean drums) {
      if (act != FloorMob.SLEEP && act != FloorMob.WAKE) {
         p.hide("long");
      }
      warn(p, "lane", act == Galloper.STRAIGHT && t < Galloper.SET, 1, 14 * ramp(t, 0, 10));
      warn(p, "stamp", act == Galloper.STAMP && t < 17, 1.75F * ramp(t, 0, 6), 1.75F * ramp(t, 0, 6));
      warn(p, "kick", act == Galloper.KICK && t < 14, 1.5F * ramp(t, 0, 5), 1.5F * ramp(t, 0, 5));
      if (drums) {
         warn(p, "tattoo", act == Galloper.TATTOO && t < 25, 4.1F * ramp(t, 0, 8), 4.1F * ramp(t, 0, 8));
         float beat = 3 * sin(age * 0.1F) + 9 * walk * sin(step * TURN * 2);
         p.turn("drumR", 0, 0, beat).turn("drumL", 0, 0, -beat);
      }
      if (dying > 0) {
         // stiff in a leap again, and over
         float k = ramp(dying, 0, 0.2F), over = ramp(dying, 0.3F, 0.72F), jolt = hold(dying, 0.72F, 0.76F, 0.78F, 0.9F);
         leap(p, "", k);
         p.turn("body", 0, 0, 86 * over).move("body", 0, 0.35F * k - 1.25F * over + 0.12F * jolt, 0);
         return;
      }
      float idle = 1 - walk;
      switch (act) {
         case FloorMob.SLEEP -> {
            leap(p, "", 1);
            p.move("body", 0, 0.55F + 0.1F * sin(age * 0.05F), 0);
            return;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 6, 14);
            leap(p, "", k);
            p.move("body", 0, 0.55F * (1 - ramp(t, 6, 11)) - 0.16F * hold(t, 10, 12, 13, 18), 0);
            p.move("long", 0, 9 * ramp(t, 4, 22) * ramp(t, 4, 22), 0).turn("long", 0, 700 * ramp(t, 4, 22), 0);
            if (t > 22) {
               p.hide("long");
            }
            p.turn("neck", 14 * hold(t, 12, 15, 21, 26), 26 * sin(t * 1.3F) * hold(t, 12, 15, 21, 26), 0);
            return;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            p.turn("body", -8 * k, 0, 9 * k * sin(t * 0.7F)).turn("neck", -16 * k, 14 * k, 0).turn("fR", -24 * k, 0, 0).turn("fR2", 40 * k, 0, 0);
         }
         case Galloper.CHARGE, Galloper.STRAIGHT -> {
            if (runs) {
               gallop(p, "", age * 0.17F, 1);
               p.turn("neck", 24, 0, 0).turn("head", -10, 0, 0).turn("jaw", 12, 0, 0);
               return;
            }
            float ready = act == Galloper.CHARGE ? Galloper.READY : Galloper.SET;
            if (t > ready) {
               // out of breath
               gallop(p, "", age * 0.08F, 0.4F);
               p.turn("neck", 18, 0, 0);
               return;
            }
            // it scrapes three times, tosses its head and gathers itself
            float scrape = sin(Math.max(0, t - 1) / 7 * TURN) * hold(t, 0, 3, 16, 20), low = ramp(t, ready - 7, ready - 1);
            p.turn("fR", -26 * Math.abs(scrape) + 22 * scrape - 20 * low, 0, 0).turn("fR2", 46 * Math.abs(scrape) + 30 * low, 0, 0);
            p.turn("neck", 18 * hold(t, 2, 6, 8, 11) - 26 * hold(t, 9, 12, 13, 17) + 26 * low, 0, 0).turn("head", -16 * hold(t, 9, 12, 13, 17), 0, 0).turn("jaw", 20 * hold(t, 9, 11, 14, 18), 0, 0);
            p.move("body", 0, -0.14F * low, -0.3F * low).turn("body", 5 * low, 0, 0).turn("bR", -16 * low, 0, 0).turn("bL", -12 * low, 0, 0).turn("bR2", 26 * low, 0, 0).turn("bL2", 22 * low, 0, 0).turn("fL", -12 * low, 0, 0).turn("fL2", 22 * low, 0, 0).turn("tail", -24 * low, 0, 0);
            return;
         }
         case Galloper.STAMP -> {
            rear(p, hold(t, 0, 9, 12, 16), t);
            float down = hold(t, 14, 16, 17, 24);
            p.move("body", 0, -0.1F * down, 0).turn("neck", 14 * down, 0, 0);
         }
         case Galloper.TATTOO -> {
            float k = hold(t, 0, 12, 20, 24);
            rear(p, k * 1.12F, t);
            float down = hold(t, 22, 24, 27, 38);
            p.move("body", 0, -0.2F * down, 0).turn("neck", 18 * down, 0, 0).move("drumR", 0, 0.16F * hold(t, 23, 25, 26, 30), 0).move("drumL", 0, 0.16F * hold(t, 23, 25, 26, 30), 0);
            // it beats them with its fore hooves while it stands
            p.turn("fR", 26 * sin(t * 0.52F) * k, 0, -16 * k).turn("fL", -26 * sin(t * 0.52F) * k, 0, 16 * k);
         }
         case Galloper.KICK -> {
            float look = hold(t, 0, 6, 10, 15), out = hold(t, 9, 13, 15, 22);
            p.turn("neck", 6 * look + 24 * out, 46 * look, 0).turn("head", 0, 30 * look, 0);
            p.turn("body", 24 * out, 0, 0).move("body", 0, 0.16F * out, 0.2F * out).turn("bR", 24 * look * (1 - out) * -1 + 74 * out, 0, 0).turn("bL", -16 * look * (1 - out) + 66 * out, 0, 0).turn("bR2", 50 * look * (1 - out), 0, 0).turn("bL2", 40 * look * (1 - out), 0, 0);
            p.turn("fR", -24 * out, 0, 0).turn("fL", -24 * out, 0, 0);
         }
         case Galloper.DOWN -> {
            float k = ramp(t, 0, 5) * (1 - ramp(t, 46, 59));
            p.turn("body", 0, 0, 84 * k).move("body", 0, -1.12F * k, 0);
            String[] legs = {"fR", "fL", "bR", "bL"};
            for (int i = 0; i < 4; i++) {
               float kick = sin(t * 0.5F + i * 1.7F) * k * (1 - 0.5F * ramp(t, 10, 40));
               p.turn(legs[i], 26 * kick, 0, 0).turn(legs[i] + "2", 24 * k + 20 * kick, 0, 0);
            }
            p.turn("neck", 10 * k + 9 * sin(t * 0.3F) * k, 0, 0);
            return;
         }
         case Galloper.STUN -> {
            float k = hold(t, 0, 3, 40, 50);
            p.turn("body", 6 * hold(t, 0, 2, 4, 10), 0, 5 * sin(t * 0.32F) * k).turn("neck", 34 * k, 12 * sin(t * 0.8F) * k, 0).turn("fR", -12 * k, 0, -7 * k).turn("fL", 6 * k, 0, 7 * k);
            if ((int)(t / 3) % 3 != 0) {
               p.mode("head", 1);
            }
            return;
         }
         case Galloper.SHY -> {
            float k = hold(t, 0, 6, 42, 50), prance = sin(t * 0.55F);
            rear(p, 0.42F * k * (0.6F + 0.4F * prance), t);
            p.turn("neck", -18 * k, 26 * sin(t * 0.4F) * k, 0).move("body", 0.12F * prance * k, 0, 0);
         }
         default -> {
         }
      }
      gallop(p, "", step, walk * 0.8F);
      p.turn("neck", 3 * sin(age * 0.05F) * idle, 5 * sin(age * 0.023F) * idle, 0).turn("tail", 5 * sin(age * 0.07F) * idle, 0, 6 * sin(age * 0.045F) * idle);
   }

   /** Up on its hind legs. */
   private static void rear(DeepArt.Pose p, float k, float t) {
      p.turn("body", -44 * k, 0, 0).move("body", 0, 0.42F * k, -0.42F * k).turn("bR", 40 * k, 0, 0).turn("bL", 36 * k, 0, 0).turn("bR2", 6 * k, 0, 0).turn("bL2", 8 * k, 0, 0);
      p.turn("fR", (-42 + 10 * sin(t * 0.6F)) * k, 0, 0).turn("fR2", 84 * k, 0, 0).turn("fL", (-28 - 10 * sin(t * 0.6F)) * k, 0, 0).turn("fL2", 74 * k, 0, 0).turn("neck", 18 * k, 0, 0).turn("head", 12 * k, 0, 0).turn("jaw", 18 * k, 0, 0).turn("tail", 26 * k, 0, 0);
   }

   /** One of the three on a rail: standing in its leap until they are off, then running. */
   static void rider(DeepArt.Pose p, String n, float strides, float runs) {
      leap(p, n, 1 - runs);
      gallop(p, n, strides, runs);
   }

   // ================================================================ the Hoopla Man

   static void hoopla(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, int hoops) {
      warn(p, "lane", act == Hoopla.BOWL && t < Hoopla.ROLLS + 1, 1, 13 * ramp(t, 0, 7));
      warn(p, "crook", act == Hoopla.CROOK && t < 13, 3.6F * ramp(t, 0, 5), 3.6F * ramp(t, 0, 5));
      if (act != Hoopla.REFILL && dying == 0) {
         for (int i = 0; i < 4; i++) {
            if (i >= hoops) {
               p.hide("hoop" + i);
            }
         }
      }
      float a = sin(step * TURN) * walk, sway = sin(age * 0.06F);
      p.turn("legR", -30 * a, 0, 0).turn("legL", 30 * a, 0, 0).turn("shinR", 26 * Math.max(0, a) + 4, 0, 0).turn("shinL", 26 * Math.max(0, -a) + 4, 0, 0);
      float armR = 18 * a, armL = -18 * a, rz = -8, lz = 8, foreR = -14, foreL = -14, lean = 4 * walk;
      for (int i = 0; i < 4; i++) {
         p.turn("hoop" + i, 5 * sin(age * 0.09F + i) + 8 * walk * sin(step * TURN + i), 0, 5 * sin(age * 0.08F + i * 2));
      }
      if (dying > 0) {
         // one, two, three, four, and he is only a post in a hat
         float fold = ramp(dying, 0.45F, 0.75F);
         for (int i = 0; i < 4; i++) {
            float k = ramp(dying, 0.08F + i * 0.1F, 0.3F + i * 0.1F);
            p.move("hoop" + i, 0, -(1.85F + i * 0.03F) * k, 0).size("hoop" + i, 1 + 0.45F * k, 1, 1 + 0.45F * k);
         }
         p.turn("armR", 0, 0, 10 * fold).turn("armL", 0, 0, -10 * fold).turn("legR", 0, 0, 8 * fold).turn("legL", 0, 0, -8 * fold).turn("neck", 10 * fold, 0, 0).turn("head", 34 * fold, 0, 0).move("body", 0, -0.1F * fold, 0);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // set down beside a stall like any other ring stand
            p.turn("head", 26, 0, 0).turn("body", 4, 0, 0);
            rz = -3;
            lz = 3;
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 4, 16, 24);
            p.turn("head", 26 * (1 - ramp(t, 0, 8)), 360 * ramp(t, 4, 18), 0).move("body", 0, 0.12F * hold(t, 14, 17, 18, 22), 0);
            rz = -8 - 40 * k;
            lz = 8 + 40 * k;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -22 * k;
            p.turn("neck", -14 * k, 0, 10 * sin(t) * k);
            rz -= 40 * k;
            lz += 40 * k;
         }
         case Hoopla.THROW -> {
            // off over his head, round his hand, and away
            float up = hold(t, 0, 7, 18, 23), off = ramp(t, 2, 9), go = ramp(t, 18, 22);
            armL = -160 * up;
            foreL = -14 * (1 - up);
            armR = 26 * up;
            lean = -10 * up + 20 * hold(t, 18, 22, 25, 33);
            lz = 8 + 10 * up;
            if (hoops > 0 && t < Hoopla.LETS) {
               String h = "hoop" + (hoops - 1);
               p.move(h, 0.6F * off, (1.9F - 0.15F * hoops) * off, 0.9F * go).turn(h, 14 * sin(t * 0.9F) * off, t * 38, 14 * off * (1 - go));
            }
         }
         case Hoopla.BOWL -> {
            float down = hold(t, 0, 7, 16, 25), swing = ramp(t, 9, 14);
            lean = 34 * down;
            p.move("body", 0, -0.2F * down, 0).turn("legR", -38 * down, 0, 0).turn("legL", -20 * down, 0, 0).turn("shinR", 52 * down, 0, 0).turn("shinL", 46 * down, 0, 0);
            armL = (58 - 128 * swing) * down;
            foreL = -6;
            if (hoops > 0 && t < Hoopla.ROLLS) {
               String h = "hoop" + (hoops - 1);
               float off = ramp(t, 0, 6);
               p.move(h, 0.75F * off, -0.9F * off, (-0.5F + 1.1F * swing) * off).turn(h, 0, 0, 90 * off);
            }
         }
         case Hoopla.CROOK -> {
            float back = hold(t, 0, 8, 9, 12), out = hold(t, 9, 12, 14, 23);
            armR = 60 * back - 78 * out;
            foreR = -60 * back + 6 * out;
            lean = -8 * back + 18 * out;
            p.turn("body", 0, -40 * back + 34 * out, 0).turn("cane", -46 * out, 0, 0).move("cane", 0, -0.95F * out, 0);
         }
         case Hoopla.REFILL -> {
            float k = hold(t, 0, 6, 44, 50);
            p.turn("body", 0, t * 28.8F * k, 0).turn("head", 0, -t * 28.8F * k * 0.5F, 0);
            rz = -8 - 74 * k;
            lz = 8 + 74 * k;
            for (int i = 0; i < 4; i++) {
               float at = 6 + i * 10, fall = ramp(t, at, at + 8);
               if (t < at) {
                  p.hide("hoop" + i);
               } else {
                  p.move("hoop" + i, 0, 1.3F * (1 - fall), 0);
               }
            }
         }
         case Hoopla.FLOORED -> {
            float k = ramp(t, 0, 5) * (1 - ramp(t, 38, 49));
            lean = -88 * k;
            p.move("body", 0, -0.55F * k, 0).turn("legR", -40 * k + 24 * sin(t * 0.5F) * k, 0, 0).turn("legL", -40 * k - 24 * sin(t * 0.5F) * k, 0, 0).turn("shinR", 30 * k, 0, 0).turn("shinL", 30 * k, 0, 0);
            rz = -8 - 60 * k;
            lz = 8 + 60 * k;
         }
         default -> p.turn("head", 0, 12 * sin(age * 0.03F), 5 * sway);
      }
      p.turn("body", lean, 0, 2.5F * sway).move("body", 0, 0.03F * Math.abs(a), 0);
      p.turn("armR", armR, 0, rz).turn("armL", armL, 0, lz).turn("foreR", foreR, 0, 0).turn("foreL", foreL, 0, 0);
   }

   // ================================================================ the Ringmaster

   /** The whip: {@code curl} 1 is coiled in his hand, 0 stretched out; a wave runs along it. */
   private static void whip(DeepArt.Pose p, float curl, float wave, float phase) {
      for (int i = 0; i < 18; i++) {
         float share = i / 17.0F;
         p.turn("w" + i, 41 * curl + wave * sin(phase - i * 0.62F) * (0.3F + 0.7F * share), 0, 5 * curl);
      }
   }

   /** All that is his alone: arms, legs, back, in one set of numbers. */
   private static final class Stance {
      float hx, hy, hz, up, bx, by, bz, head, headY, headZ, aR, aRy, aRz = -12, fR = -24, hR, aL, aLy, aLz = 12, fL = -24, hL, lR, lRz, lL, lLz, sR, sL, curl = 1, wave, phase, whipX, whipY, whipZ, whipLong = 1, tails = 6;

      void put(DeepArt.Pose p) {
         p.turn("hips", this.hx, this.hy, this.hz).move("hips", 0, this.up, 0).turn("body", this.bx, this.by, this.bz).turn("head", this.head, this.headY, this.headZ);
         p.turn("armR", this.aR, this.aRy, this.aRz).turn("foreR", this.fR, 0, 0).turn("handR", this.hR, 0, 0).turn("armL", this.aL, this.aLy, this.aLz).turn("foreL", this.fL, 0, 0).turn("handL", this.hL, 0, 0);
         p.turn("legR", this.lR, 0, this.lRz).turn("legL", this.lL, 0, this.lLz).turn("shinR", this.sR, 0, 0).turn("shinL", this.sL, 0, 0);
         p.turn("tailR", this.tails, 0, 0).turn("tailL", this.tails, 0, 0).turn("skirtR", 0, 0, -this.tails * 0.4F).turn("skirtL", 0, 0, this.tails * 0.4F);
         p.turn("whip", this.whipX, this.whipY, this.whipZ).size("whip", 1, this.whipLong, 1);
         whip(p, this.curl, this.wave, this.phase);
      }

      /** Hanging in his joints; {@code k} how far. */
      void slack(float k, float t) {
         this.bx = this.bx * (1 - k) + 34 * k;
         this.head = this.head * (1 - k) + 46 * k;
         this.headZ += 8 * k;
         this.aR = this.aR * (1 - k) + (-30 + 3 * sin(t * 0.12F)) * k;
         this.aL = this.aL * (1 - k) + (-34 - 3 * sin(t * 0.11F)) * k;
         this.aRz = this.aRz * (1 - k) - 4 * k;
         this.aLz = this.aLz * (1 - k) + 4 * k;
         this.fR = this.fR * (1 - k) - 6 * k;
         this.fL = this.fL * (1 - k) - 6 * k;
         this.lR -= 22 * k;
         this.lL -= 14 * k;
         this.sR += 34 * k;
         this.sL += 26 * k;
         this.up -= 0.14F * k;
         this.curl = this.curl * (1 - k) + 0.9F * k;
      }
   }

   static void ringmaster(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, int lasts, boolean stopped, boolean holds, boolean runs) {
      Stance s = new Stance();
      warn(p, "lane", act == GateD6Ringmaster.CRACK && t < GateD6Ringmaster.CRACKS + 1 || act == GateD6Ringmaster.SEAT && t < GateD6Ringmaster.TAKES + 1, act == GateD6Ringmaster.SEAT ? 0.67F : 1,
         (act == GateD6Ringmaster.SEAT ? 7 : 8) * ramp(t, 0, 6));
      boolean second = act == GateD6Ringmaster.CRACK && !stopped && t >= GateD6Ringmaster.CRACKS + 1 && t < GateD6Ringmaster.BACKS + 1;
      warn(p, "backhand", second, 4.8F * ramp(t, 14, 19), 4.8F * ramp(t, 14, 19));
      warn(p, "band", act == GateD6Ringmaster.WHEEL && t < GateD6Ringmaster.WHIRLS + GateD6Ringmaster.ROUND, 1, 1);
      if (act == GateD6Ringmaster.WHEEL) {
         p.turn("band", 0, -t * 9, 0);
      }
      if (act != GateD6Ringmaster.LAP) {
         p.hide("mbody");
      }
      if (act != FloorMob.WAKE || t > 44) {
         p.hide("brass");
      }
      float key = age * 7, a = sin(step * TURN * 0.7F) * walk;
      // a showman's walk: long, from the hip, one hand always offered to the crowd
      s.lR = -30 * a;
      s.lL = 30 * a;
      s.sR = 6 + 34 * Math.max(0, sin(step * TURN * 0.7F + 1.2F)) * walk;
      s.sL = 6 - 34 * Math.min(0, sin(step * TURN * 0.7F + 1.2F)) * walk;
      s.up = -0.03F + 0.05F * Math.abs(a);
      s.bx = 3 + 1.2F * sin(age * 0.07F) + 5 * walk;
      s.by = 6 * a;
      s.head = -4 + 2 * sin(age * 0.05F);
      s.headY = 7 * sin(age * 0.031F);
      s.aR = -26 + 12 * a;
      s.fR = -46;
      s.hR = 8;
      s.aL = -24 - 14 * a + 4 * sin(age * 0.06F);
      s.aLz = 30;
      s.fL = -40;
      s.hL = -18;
      s.tails = 6 + 14 * walk + 3 * sin(age * 0.08F);
      if (dying > 0) {
         figure(p, s, dying, age);
         return;
      }
      switch (act) {
         case FloorMob.WAKE -> {
            // down the brass pole with an arm out, let go, and a bow
            float down = 1 - ramp(t, 0, 26), on = 1 - ramp(t, 26, 31), bow = hold(t, 31, 37, 42, 49);
            s.up = 9.5F * down - 0.18F * hold(t, 25, 27, 28, 32);
            s.hy = 200 * down;
            s.aR = s.aR * (1 - on) - 150 * on;
            s.fR = s.fR * (1 - on) - 40 * on;
            s.aRz = -12 * (1 - on) + 6 * on;
            s.lR = -28 * on;
            s.sR = 60 * on;
            s.lL = -8 * on;
            s.sL = 20 * on;
            s.aL = s.aL * (1 - on) - 12 * on;
            s.aLz = 30 + 52 * on + 44 * bow;
            s.fL = -40 * (1 - on);
            s.bx = 3 + 44 * bow;
            s.head = -4 + 14 * bow;
            s.lL -= 14 * bow;
            p.move("brass", 0, 13 * ramp(t, 32, 44), 0);
            key = 360 * (ramp(t, 35, 38) + ramp(t, 39, 42) + ramp(t, 43, 46));
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            s.bx = -18 * k;
            s.head = -20 * k;
            s.headZ = 14 * k;
            s.aLz = 30 + 50 * k;
            s.aRz = -12 - 40 * k;
         }
         case GateD6Ringmaster.CRACK -> {
            float back = hold(t, 0, 9, 11, 14), out = hold(t, 11, 14, 17, 22);
            s.aR = -26 - 172 * back - 62 * out;
            s.fR = -46 * (1 - out) * (1 - 0.5F * back);
            s.by = -34 * back + 22 * out;
            s.bx = -12 * back + 16 * out;
            s.curl = 1 - ramp(t, 2, 10);
            s.wave = 26 * back + 30 * out * (1 - ramp(t, 13, 18));
            s.phase = t * 0.9F;
            s.lL = -26 * out;
            s.sL = 16 * out;
            s.lR = 18 * out;
            s.aLz = 30 + 34 * back;
            if (stopped) {
               // his arm is flung up behind him, and there he stands
               float open = hold(t, 14, 18, 50, 59);
               s.aR = -26 - 150 * open;
               s.aRz = -12 - 50 * open;
               s.bx = -16 * open;
               s.head = -20 * open;
               s.aLz = 30 + 40 * open;
               s.wave = 14 * open;
               s.curl = ramp(t, 48, 58);
               s.by = -30 * open;
            } else if (t > 18) {
               // and round the other way, low, close to him
               float wind = hold(t, 18, 24, 25, 28), cut = hold(t, 25, 29, 36, 47);
               s.by = -96 * wind + 86 * cut;
               s.aR = -26 - 62 * Math.max(wind, cut);
               s.aRz = -12;
               s.fR = -46 * (1 - Math.max(wind, cut));
               s.whipLong = 1 - 0.55F * Math.max(wind, cut);
               s.curl = ramp(t, 38, 47);
               s.wave = 16 * Math.max(wind, cut);
               s.bx = 10 * cut;
            }
         }
         case GateD6Ringmaster.WHEEL -> {
            float over = hold(t, 0, 7, 22, 27), round = ramp(t, 22, 26) * (1 - ramp(t, 37, 42));
            s.curl = 1 - ramp(t, 1, 8);
            s.aR = -26 * (1 - Math.max(over, round)) - 176 * over;
            s.aRz = -12 - 74 * round;
            s.fR = -46 * (1 - Math.max(over, round));
            s.hR = 0;
            s.whipX = 82 * over;
            s.whipY = t * 34 * over;
            s.wave = 5;
            s.phase = t;
            s.head = -26 * over + 6 * round;
            s.bx = -8 * over + 8 * round;
            s.aLz = 30 + 48 * Math.max(over, round);
            // all of him goes round once, the whip straight out from his side
            float k = Math.clamp((t - GateD6Ringmaster.WHIRLS) / GateD6Ringmaster.ROUND, 0.0F, 1.0F);
            s.hy = 90 * ramp(t, 18, 26) - 360 * k - 90 * ramp(t, 36, 42);
            s.up -= 0.12F * round;
         }
         case GateD6Ringmaster.ABOARD -> {
            float point = hold(t, 0, 6, 17, 25);
            s.aL = -24 - 66 * point;
            s.aLz = 30 - 14 * point;
            s.fL = -40 * (1 - point);
            s.hL = -18 * (1 - point);
            s.by = -26 * point;
            s.bx = -4 * point;
            s.head = -14 * point;
            s.headY = 20 * point;
            s.aRz = -12 - 26 * point;
            s.lL = -14 * point;
         }
         case GateD6Ringmaster.SEAT -> {
            float trail = hold(t, 0, 7, 14, 19), out = ramp(t, 15, 20);
            s.curl = 1 - ramp(t, 0, 7);
            s.aR = -26 + 74 * trail - 66 * out;
            s.fR = -46 * (1 - Math.max(trail, out));
            s.by = -30 * trail + 12 * out;
            s.bx = 14 * trail + 4 * out;
            s.wave = 10 * trail + 20 * hold(t, 15, 18, 21, 26);
            s.phase = t * 0.8F;
            s.whipX = 36 * trail;
            if (holds) {
               s.whipLong = 0.55F;
               s.bx = -20 * ramp(t, 20, 26);
               s.aL = -80 * ramp(t, 20, 26);
               s.aLz = 10;
               s.lR = -20;
               s.lL = 16;
               s.wave = 3;
               s.tails = 34;
            } else if (t > 24) {
               s.whipLong = 1;
               s.curl = ramp(t, 30, 46);
               s.aR = -92 + 66 * ramp(t, 40, 60);
            }
         }
         case GateD6Ringmaster.WHISTLE -> {
            float k = hold(t, 2, 12, 26, 30);
            s.aL = -24 - 72 * k;
            s.aLz = 30 - 44 * k;
            s.fL = -40 - 74 * k;
            s.head = -14 * k;
            s.bx = -6 * hold(t, 14, 18, 26, 30);
            s.aRz = -12 - 18 * k;
         }
         case GateD6Ringmaster.LAP -> {
            float mount = ramp(t, 14, 30), hop = hold(t, 14, 21, 23, 31), down = 1 - ramp(t, 0, 22);
            p.move("mbody", 0, 9 * down, 0);
            if (runs) {
               gallop(p, "m", age * 0.17F, 1);
            } else {
               leap(p, "m", 1 - ramp(t, 20, 30));
            }
            float ride = runs ? 0.14F * sin(age * 0.17F * TURN + 0.9F) : 0;
            s.up = 0.92F * mount + 0.6F * hop + ride;
            s.lR = -58 * mount;
            s.lL = -58 * mount;
            s.lRz = -30 * mount;
            s.lLz = 30 * mount;
            s.sR = 62 * mount;
            s.sL = 62 * mount;
            s.bx = 12 * mount + 4 * ride;
            s.aL = -24 - 46 * mount;
            s.aLz = 30 - 24 * mount;
            float crack = runs ? (t - GateD6Ringmaster.MOUNTS) % 22 : 11, up = hold(crack, 0, 3, 5, 9);
            s.aR = -26 * (1 - mount) + (-120 - 60 * up) * mount;
            s.aRz = -12 - 24 * mount;
            s.fR = -46 * (1 - mount) - 14 * mount;
            s.curl = 1 - 0.86F * mount;
            s.wave = 14 * mount + 20 * up;
            s.phase = age * 0.7F;
            s.tails = 6 + 40 * mount;
         }
         case GateD6Ringmaster.SPENT, GateD6Ringmaster.RIDDEN -> {
            float back = lasts - 18;
            key = age * 7 * 0 + 360 * (ramp(t, back, back + 4) + ramp(t, back + 6, back + 10) + ramp(t, back + 12, back + 16));
            float up = ramp(t, back + 2, lasts - 1);
            if (act == GateD6Ringmaster.RIDDEN) {
               // over they go: he lies on his back with his boots up
               float k = ramp(t, 0, 6) * (1 - ramp(t, back - 4, back + 12)), flail = sin(t * 0.5F) * (1 - ramp(t, 8, 26));
               s.hx = -84 * k;
               s.up = s.up * (1 - k) - 1.35F * k + 0.8F * hold(t, 0, 3, 4, 8);
               s.lR = (-34 + 16 * flail) * k;
               s.lL = (-52 - 16 * flail) * k;
               s.sR = 40 * k;
               s.sL = 56 * k;
               s.aRz = -12 - 70 * k;
               s.aLz = 30 + 50 * k;
               s.head = 20 * k;
               s.slack(ramp(t, back - 4, back) * (1 - up), t);
            } else {
               s.slack(ramp(t, 0, 7) * (1 - up), t);
               s.bz = 4 * sin(t * 0.13F) * (1 - up);
            }
         }
         case GateLord.TURN, GateD6Ringmaster.HALF -> {
            float thrown = hold(t, 0, 5, 14, 22), out = hold(t, 20, 27, 33, 40), show = hold(t, 40, 48, 60, 70);
            s.bx = -24 * thrown + 14 * hold(t, 22, 27, 30, 33) - 26 * hold(t, 31, 35, 38, 44) - 8 * show;
            s.head = -24 * thrown - 14 * show;
            s.aRz = -12 - 62 * thrown - 66 * show;
            s.aLz = 30 + 44 * thrown + 52 * show;
            s.aR = -26 - 66 * out;
            s.aL = -24 - 24 * show;
            s.fR = -46 * (1 - out) * (1 - show);
            s.fL = -40 * (1 - show);
            s.curl = (1 - ramp(t, 16, 24)) + ramp(t, 40, 52);
            s.wave = 22 * hold(t, 20, 25, 28, 32);
            s.phase = t;
            s.whipLong = 1 + 0.5F * out;
            s.lR = -20 * hold(t, 30, 35, 38, 44);
            s.sR = 24 * hold(t, 30, 35, 38, 44);
            key = age * 7 + 900 * ramp(t, 0, 60);
         }
         default -> {
         }
      }
      s.put(p);
      p.turn("key", 0, 0, key).turn("hatring", 0, age * (act == GateD6Ringmaster.SPENT || act == GateD6Ringmaster.RIDDEN ? 0.6F : 3.4F), 0);
   }

   /** The end: a step, a slower one, and then a figure on a carousel. {@code k} 1 is how he stays. */
   private static void figure(DeepArt.Pose p, Stance s, float k, float age) {
      float one = hold(k, 0, 0.12F, 0.2F, 0.32F), two = hold(k, 0.3F, 0.52F, 0.62F, 0.86F), stand = ramp(k, 0.55F, 0.95F);
      s.lR = -30 * one + 14 * two;
      s.lL = 16 * one - 26 * two - 9 * stand;
      s.sR = 26 * one;
      s.sL = 22 * two + 4 * stand;
      s.up = -0.04F;
      s.bx = 3 + 10 * one + 12 * two * (1 - stand) - 5 * stand;
      s.by = 9 * stand;
      s.head = 10 * (one + two) * (1 - stand) - 10 * stand;
      s.headY = 0;
      s.headZ = 6 * stand;
      s.aR = -26 * (1 - stand) - 16 * stand;
      s.aRz = -12 - 10 * stand;
      s.fR = -46;
      // an arm out to whoever comes next
      s.aL = -24 * (1 - stand) - 74 * stand;
      s.aLz = 30 - 2 * stand;
      s.fL = -40 * (1 - stand) - 12 * stand;
      s.hL = -18 * (1 - stand);
      s.tails = 6;
      s.put(p);
      p.turn("key", 0, 0, 360 * ramp(k, 0.1F, 0.7F)).turn("hatring", 0, 40 * ramp(k, 0, 1), 0);
   }

   /** As he stays, once he has run down. */
   static void still(DeepArt.Pose p) {
      for (String bone : new String[] {"lane", "backhand", "band", "brass", "mbody"}) {
         p.hide(bone);
      }
      figure(p, new Stance(), 1, 0);
   }
}
