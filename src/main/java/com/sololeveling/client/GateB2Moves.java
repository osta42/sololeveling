package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateB2Crowd.Doorkeeper;
import com.sololeveling.GateB2Crowd.Reveller;
import com.sololeveling.GateB2Crowd.Seller;
import com.sololeveling.GateB2Crowd.Tumbler;
import com.sololeveling.GateB2Nine;

/**
 * How those of the Lantern Night move: every stance and every warning, from what a creature is doing and for how long.
 * Forward is +z. A hanging arm goes forward with a negative first turn; the arm called R goes out with a positive third.
 */
final class GateB2Moves {
   private static final float TURN = 6.2832F;

   private GateB2Moves() {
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

   /** Draws it out of nothing or folds it to nothing, about its own bone. */
   private static void all(DeepArt.Pose p, String bone, float size) {
      p.size(bone, Math.max(0.001F, size), Math.max(0.001F, size), Math.max(0.001F, size));
   }

   // ---------------------------------------------------------------- the Reveller

   static void reveller(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean split, boolean press, boolean weeps) {
      float leg = sin(step * TURN) * walk, sway = sin(age * 0.06F), head = 0, fan = press ? 20 : 5, lean = 0, armX = -8, armY = 0, armZ = 4, offX = -12, offY = 0;
      if (!weeps) {
         p.hide("tears");
      }
      p.turn("hem00", 7 * leg + 2 * sway, 0, 2 * walk).turn("hem11", -7 * leg, 0, -2 * walk).turn("hem01", -6 * leg, 0, 2 * walk + sway).turn("hem10", 6 * leg, 0, -2 * walk);
      p.move("body", 0, 0.03F * Math.abs(leg) * 2, 0);
      if (split) {
         p.turn("redL", 0, -14, -13).turn("redR", 0, 14, 13);
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // choosing, for ever
            offX = -34 + 3 * sin(age * 0.03F);
            armX = -18;
            p.turn("head", 6, 7 * sin(age * 0.017F), 3);
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 5, 14, 20);
            p.move("body", 0, 0.06F * k, 0).turn("head", 0, 24 * sin(t * 1.3F) * k, 0);
            fan = 5 + 14 * k;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -20 * k;
            armX = -60 * k;
            offX = -70 * k;
            p.turn("head", -14 * k, 18 * sin(t), 0);
         }
         case Reveller.CUT -> {
            head = 180 * hold(t, 0, 6, 19, 26);
            float up = hold(t, 1, 9, 17, 25);
            armX = -8 - 84 * up;
            armY = 78 * ramp(t, 1, 10) - 142 * ramp(t, 11, 14.5F) + 64 * ramp(t, 17, 25);
            fan = 5 + 19 * up;
            lean = -7 * hold(t, 0, 9, 10, 13) + 16 * hold(t, 11, 14, 17, 25);
            offX = -12 + 30 * up;
         }
         case Reveller.BEHIND -> {
            lean = 13;
            offX = armX = 26;
            head = 14 * sin(t * 0.5F);
         }
         case Reveller.STAB -> {
            head = 180 * hold(t, 0, 6, 31, 38);
            float up = hold(t, 1, 11, 30, 37);
            armX = -8 - 86 * up;
            armY = 80 * ramp(t, 1, 12) - 150 * ramp(t, 14, 17.5F) + 150 * ramp(t, 24, 27.5F) - 80 * ramp(t, 30, 37);
            offX = -12 - 40 * up;
            offY = -30 * up;
            fan = 5 + 21 * up;
            lean = -9 * hold(t, 0, 11, 13, 16) + 18 * hold(t, 14, 17, 30, 37);
         }
         case Reveller.DAZED -> {
            // it feels for the face that is broken
            float k = hold(t, 0, 5, 33, 40);
            head = 180;
            armX = -148 * k;
            offX = -140 * k + 7 * sin(t * 0.7F) * k;
            armY = -22 * k;
            offY = 22 * k;
            lean = -8 * k + 4 * sin(t * 0.3F) * k;
            fan = 3;
            p.turn("redL", 0, -22 * k, -20 * k).turn("redR", 0, 22 * k, 20 * k);
         }
         default -> {
         }
      }
      p.turn("body", lean + 4 * walk, 0, 1.6F * sway).turn("head", 0, head, 0);
      p.turn("armR", armX - 14 * leg, armY, armZ + 2 * sway).turn("armL", offX + 14 * leg, offY, -4 + 2 * sway);
      for (int k = 0; k < 7; k++) {
         p.turn("fan" + k, 0, (k - 3) * fan, 0);
      }
      if (dying > 0) {
         // the robe sinks straight down; two masks clap together and drop
         float k = ramp(dying, 0.1F, 0.75F), low = 1 - 0.93F * k, wide = 1 + 0.35F * k;
         p.move("body", 0, -0.98F * k, 0).size("body", wide, low, wide).size("head", 1 / wide, 1 / low, 1 / wide);
         p.move("white", 0, 0, -0.17F * ramp(dying, 0.35F, 0.6F)).move("redL", 0, 0, 0.17F * ramp(dying, 0.35F, 0.6F)).move("redR", 0, 0, 0.17F * ramp(dying, 0.35F, 0.6F));
         p.turn("head", -88 * ramp(dying, 0.6F, 0.95F), 0, 0);
      }
   }

   // ---------------------------------------------------------------- the Yoke Seller

   /** {@code goneL} and {@code goneR}: the lanterns that are thrown, by the bones' own names. */
   static void seller(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean goneL, boolean goneR, boolean bursts) {
      float leg = sin(step * TURN) * walk, bob = Math.abs(sin(step * TURN)) * walk, spin = 0, tilt = 0, fling = 0, squat = 0, armX = 0;
      switch (act) {
         case FloorMob.REEL -> p.turn("body", -16 * hold(t, 0, 4, 10, 16), 0, 0);
         case FloorMob.WAKE -> p.move("body", 0, 0.08F * hold(t, 0, 6, 12, 20), 0);
         case Seller.THROW -> {
            spin = 360 * ramp(t, 2, 18);
            fling = hold(t, 3, 12, 16, 26);
            p.turn("chest", -6 * hold(t, 0, 8, 14, 17) + 14 * hold(t, 16, 19, 22, 28), 0, 0);
            armX = -22 * hold(t, 0, 4, 20, 28);
         }
         case Seller.POLE -> {
            float up = hold(t, 0, 5, 19, 28);
            spin = 118 * ramp(t, 0, 11) - 222 * ramp(t, 11.5F, 17) + 104 * ramp(t, 19, 28);
            tilt = 8 * up;
            p.move("yoke", 0, -0.5F * up, 0.5F * up);
            armX = 34 * up;
            fling = hold(t, 10, 13, 16, 24);
            p.turn("chest", 12 * up, 0.22F * spin, 0);
            spin *= 0.78F;
         }
         case Seller.KINDLE -> squat = hold(t, 0, 8, 44, 50);
         default -> {
         }
      }
      p.move("body", 0, 0.05F * bob - 0.42F * squat, 0);
      p.turn("legL", 26 * leg - 72 * squat, 0, 0).turn("legR", -26 * leg - 72 * squat, 0, 0).turn("shinL", 18 * Math.max(0, -leg) + 118 * squat, 0, 0).turn("shinR", 18 * Math.max(0, leg) + 118 * squat, 0, 0);
      p.turn("chest", 2 * sin(age * 0.05F) + 12 * squat, 0, 0).turn("head", -2 * sin(age * 0.05F) - 8 * squat, 6 * sin(age * 0.021F), 0);
      p.turn("armL", armX, 0, 0).turn("armR", armX, 0, 0);
      for (int k = 0; k < 3; k++) {
         p.turn("coat" + k, 8 * sin(step * TURN + k * 2) * walk - 26 * squat, 0, 0);
      }
      float rock = 2.2F * sin(age * 0.07F) + 4 * leg;
      p.turn("yoke", tilt, spin, rock);
      for (int e = -1; e <= 1; e += 2) {
         String n = e < 0 ? "L" : "R";
         boolean gone = e < 0 ? goneL : goneR;
         p.turn("lamp" + n, 5 * sin(age * 0.09F + e), 0, e * 62 * fling - rock + 4 * sin(age * 0.08F + e * 2));
         if (gone && squat < 0.05F && dying == 0) {
            p.hide("lamp" + n);
         } else if (gone && dying == 0) {
            // a new one, unfolded and not yet lit
            all(p, "lamp" + n, 0.2F + 0.8F * ramp(t, 4, 30));
            p.mode("fire" + n, t < 43 ? 1 : 0);
         }
      }
      if (dying > 0) {
         if (bursts) {
            // it will not float away: it swells
            float k = ramp(dying, 0, 1);
            p.size("body", 1 + 0.5F * k, 1 + 0.25F * k, 1 + 0.5F * k).turn("body", 0, 0, 5 * sin(age * 2.4F) * k);
            return;
         }
         // nobody holds the pole any more; the lanterns carry his clothes up over the roofs
         float k = ramp(dying, 0.1F, 0.5F), up = Math.max(0, dying - 0.25F);
         p.move("root", 0.6F * sin(up * 5), 17 * up * up, 0).turn("root", 0, 0, 7 * sin(age * 0.15F) * k);
         p.size("body", 1 - 0.25F * k, 1, 1 - 0.55F * k);
         p.turn("legL", 14 * k, 0, 4 * k).turn("legR", 9 * k, 0, -4 * k).turn("armL", 40 * k, 0, 0).turn("armR", 46 * k, 0, 0).turn("head", 34 * k, 0, 0);
         p.turn("lampL", 0, 0, -168 * k).turn("lampR", 0, 0, 168 * k);
      }
   }

   // ---------------------------------------------------------------- the Sash Tumbler

   private static final int LINKS = 6;

   /** Lays one sash: how the first link leaves the wrist, how much each later one turns on, and how it writes in the air. */
   private static void sash(DeepArt.Pose p, String side, float first, float later, float wave, float age, float phase) {
      p.turn("sash" + side + 0, first + 0.5F * wave * sin(age * 0.17F + phase), 0.5F * wave * sin(age * 0.11F + phase), 0);
      for (int k = 1; k < LINKS; k++) {
         p.turn("sash" + side + k, later + wave * sin(age * 0.17F + phase - k * 0.9F), 0, 0.8F * wave * sin(age * 0.13F + phase - k * 0.8F));
      }
   }

   static void tumbler(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean high) {
      float leg = sin(step * TURN) * walk;
      p.turn("tail", 10 * sin(age * 0.12F) + 26 * walk, 0, 6 * sin(age * 0.09F));
      if (act == Tumbler.HANG || act == Tumbler.TANGLED || act == Tumbler.DROP && high && t < 14) {
         hanging(p, t, age, act == Tumbler.TANGLED);
         return;
      }
      float bounce = act == FloorMob.SLEEP ? 0 : Math.abs(sin(age * 0.16F)) * (1 - walk);
      switch (act) {
         case Tumbler.HOP -> {
            float cast = hold(t, 0, 7, 15, 18), fly = ramp(t, 10, 14);
            p.turn("armR", -172 * cast, 0, 0).turn("armL", -150 * fly, 0, 0).turn("body", -10 * cast, 0, 0);
            p.move("body", 0, -0.12F * hold(t, 0, 5, 8, 11), 0);
            p.turn("legL", 30 * fly, 0, 0).turn("legR", -50 * fly, 0, 0).turn("shinR", 80 * fly, 0, 0);
            sash(p, "R", 0, 0, 5 * (1 - cast) + 1, age, 0);
            sash(p, "L", 30, 6, 12, age, 2);
         }
         case Tumbler.SWING -> {
            // from the line, feet first, along the lane
            float back = ramp(t, 0, 16), go = ramp(t, 20, 30);
            float tilt = 34 * back - 96 * go;
            p.turn("body", tilt, 0, 0);
            p.turn("armL", -172 - 10 * go, 0, -8).turn("armR", -172 - 10 * go, 0, 8);
            p.turn("legL", -20 * back - 30 * go, 0, -4).turn("legR", -20 * back - 24 * go, 0, 4).turn("shinL", 60 * back * (1 - go), 0, 0).turn("shinR", 70 * back * (1 - go), 0, 0);
            p.turn("head", 20 * go, 0, 0);
            sash(p, "L", -tilt * 0.6F, 0, 1.5F, age, 0);
            sash(p, "R", -tilt * 0.6F, 0, 1.5F, age, 1);
         }
         case Tumbler.DROP -> {
            float low = hold(t, 0, 9, 13, 15), air = hold(t, 14, 16, 20, 23), land = hold(t, 22, 24, 29, 34);
            p.move("body", 0, -0.4F * Math.max(low, land), 0);
            p.turn("body", 24 * low + 360 * ramp(t, 14, 22.5F) + 20 * land, 0, 0);
            float k = Math.max(low, land);
            p.turn("legL", -70 * k - 110 * air, 0, -10 * k).turn("legR", -60 * k - 110 * air, 0, 14 * k).turn("shinL", 118 * k + 120 * air, 0, 0).turn("shinR", 112 * k + 120 * air, 0, 0);
            p.turn("armL", 40 * k - 60 * air, 0, -40 * land).turn("armR", 40 * k - 60 * air, 0, 40 * land);
            sash(p, "L", 60, 8 + 20 * air, 10, age * 2, 0);
            sash(p, "R", 66, 8 + 20 * air, 10, age * 2, 2);
         }
         case Tumbler.SNAP -> {
            // the sash goes stiff, and shoots
            float up = hold(t, 0, 7, 15, 22), out = hold(t, 10, 12, 15, 22);
            p.turn("armR", -20 - 72 * up, 62 * hold(t, 0, 8, 9, 12) - 6 * out, 0).turn("armL", 34 * up, 0, -30 * up).turn("body", 10 * out, 0, 0).turn("chest", 0, 20 * hold(t, 0, 8, 9, 12), 0);
            p.turn("legL", 26 * out, 0, 0).turn("legR", -34 * out, 0, 0).turn("shinR", 30 * out, 0, 0);
            float loose = 1 - up;
            sash(p, "R", 78 * loose + 24 * (up - out), 6 * loose + 26 * (up - out), 12 * loose, age, 0);
            sash(p, "L", 72, 5, 12, age, 2);
         }
         case Tumbler.FALLEN -> {
            float k = hold(t, 0, 5, 33, 40);
            p.move("body", 0, -0.78F * k, 0).turn("body", -88 * k, 0, 0).turn("armL", -30 * k, 0, -78 * k).turn("armR", -20 * k, 0, 70 * k).turn("legL", 6 * k, 0, -14 * k).turn("legR", -38 * k, 0, 8 * k).turn("shinR", 66 * k, 0, 0);
            sash(p, "L", 4, 1, 2, age, 0);
            sash(p, "R", 4, -1, 2, age, 1);
         }
         default -> {
            float reel = act == FloorMob.REEL ? hold(t, 0, 4, 10, 16) : 0;
            p.move("body", 0, 0.05F * bounce, 0).turn("body", 14 * walk - 22 * reel, 0, 0);
            p.turn("legL", 44 * leg, 0, -3).turn("legR", -44 * leg, 0, 3).turn("shinL", 40 * Math.max(0, -leg) + 8 * bounce, 0, 0).turn("shinR", 40 * Math.max(0, leg) + 8 * bounce, 0, 0);
            p.turn("armL", 24 * walk - 40 * reel, 0, -26 - 8 * bounce).turn("armR", 30 * walk - 50 * reel, 0, 26 + 8 * bounce);
            p.turn("head", -12 * walk, 14 * sin(age * 0.04F), 5 * sin(age * 0.07F));
            sash(p, "L", 70, 5, act == FloorMob.SLEEP ? 3 : 13, age, 0);
            sash(p, "R", 74, 4, act == FloorMob.SLEEP ? 3 : 13, age, 2);
         }
      }
      if (dying > 0) {
         // it bows, folds up small, and the sashes come down after it
         float bow = ramp(dying, 0, 0.4F), k = ramp(dying, 0.45F, 0.85F);
         p.turn("chest", 80 * bow, 0, 0).turn("armR", 60 * bow, 0, 30 * bow).move("body", 0, -0.86F * k, 0).size("body", 1 + 0.2F * k, 1 - 0.88F * k, 1 + 0.2F * k);
      }
   }

   private static void hanging(DeepArt.Pose p, float t, float age, boolean caught) {
      float k = caught ? 1 : ramp(t, 0, 5), rock = caught ? 16 * sin(age * 0.2F) * (1 - ramp(t, 20, 60)) : 6 * sin(age * 0.09F);
      // turned over about its middle, held by the knees
      p.move("body", 0, 0.3F * k, 0).turn("body", 180 * k + rock, caught ? age * 5 : 0, 0);
      p.turn("legL", -14 * k, 0, 0).turn("legR", -8 * k, 0, 0).turn("shinL", 96 * k, 0, 0).turn("shinR", 88 * k, 0, 0);
      if (caught) {
         p.turn("armL", -20, 0, 30).turn("armR", -20, 0, -30).turn("foreL", -60, 0, 0).turn("foreR", -60, 0, 0);
         // wound round and round in its own silk
         sash(p, "L", 60, 58, 4, age, 0);
         sash(p, "R", -60, -58, 4, age, 1);
      } else {
         p.turn("armL", -166 * k, 0, -16).turn("armR", -166 * k, 0, 16).turn("head", -20 * k, 12 * sin(age * 0.05F), 0);
         sash(p, "L", 0, 0, 5, age, 0);
         sash(p, "R", 0, 0, 5, age, 2);
      }
   }

   // ---------------------------------------------------------------- the Doorkeeper

   /** {@code up}: 0 to 1, how far his screen is before him; {@code panels} how many are left in it. */
   static void doorkeeper(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, float up, int panels, boolean full) {
      float leg = sin(step * TURN) * walk, open = 0;
      boolean sweeping = act == Doorkeeper.SWEEP || panels == 0 && dying == 0;
      p.turn("legL", 24 * leg, 0, 0).turn("legR", -24 * leg, 0, 0).turn("shinL", 20 * Math.max(0, -leg), 0, 0).turn("shinR", 20 * Math.max(0, leg), 0, 0);
      p.move("body", 0, 0.05F * Math.abs(leg), 0).turn("body", 0, 0, 2.4F * leg);
      p.turn("chest", 2 * sin(age * 0.045F), 0, 0).turn("head", -2 * sin(age * 0.045F), 7 * sin(age * 0.019F), 0);
      for (int k = 0; k < 3; k++) {
         p.turn("coat" + k, 6 * sin(step * TURN + k * 2) * walk + sin(age * 0.05F + k), 0, 0);
      }
      // the outer leaves go first
      if (panels < 4) {
         p.hide("p3");
      }
      if (panels < 3) {
         p.hide("p0");
      }
      if (panels < 2) {
         p.hide("p2");
      }
      if (panels < 1) {
         p.hide("screen");
      }
      p.hide(sweeping ? "pole" : "held");
      // carried folded on his left when it is not before him
      float aside = 1 - up;
      float inner = 12 * up + 84 * aside, outer = -22 * up - 160 * aside;
      float sx = -1.75F * aside, sy = 0.35F * aside, sz = -0.9F * aside, sturn = 0, tilt = 7 * aside;
      switch (act) {
         case FloorMob.REEL -> p.turn("body", -9 * hold(t, 0, 4, 10, 16), 0, 0);
         case Doorkeeper.SWEEP -> {
            float hold = hold(t, 0, 10, 28, 36);
            p.turn("chest", 6 * hold, 60 * ramp(t, 0, 16) - 128 * ramp(t, 19, 24) + 68 * ramp(t, 28, 36), 0);
            p.turn("armR", -34 * hold, 30 * ramp(t, 0, 16) - 58 * ramp(t, 19, 24) + 28 * ramp(t, 28, 36), 16 * hold);
            p.turn("armL", 20 * hold, 0, -16 * hold);
            p.turn("legL", -14 * hold, 0, 0).turn("legR", 16 * hold, 0, 0);
         }
         case Doorkeeper.FOLD -> {
            // it opens like a mouth, and shuts
            float in = ramp(t, 0, 5), mouth = hold(t, 2, 18, 21.5F, 24), shut = full || t < 30 ? ramp(t, 21.5F, 24) * (1 - ramp(t, 52, 58)) : 0;
            open = mouth;
            sx *= 1 - in;
            sy *= 1 - in;
            sz = sz * (1 - in) + 0.7F * mouth + 0.3F * shut;
            tilt *= 1 - in;
            inner = inner * (1 - in) + 46 * mouth + 84 * shut + 12 * in * (1 - mouth) * (1 - shut);
            outer = outer * (1 - in) - 34 * mouth + 92 * shut - 22 * in * (1 - mouth) * (1 - shut);
            float shake = full ? 2.5F * sin(age * 1.7F) * shut : 0;
            sturn = shake;
            p.turn("chest", -10 * mouth + 14 * shut, 0, 0);
            p.turn("armL", -14 * in, -26 * mouth + 16 * shut, 0).turn("armR", -14 * in, 26 * mouth - 16 * shut, 0);
         }
         case Doorkeeper.FLAT -> {
            float lift = hold(t, 0, 18, 23, 26), down = hold(t, 23, 26, 52, 71);
            sx *= 1 - ramp(t, 0, 6);
            sy = sy * (1 - ramp(t, 0, 6)) + 2.6F * lift - 0.05F * down;
            sz = sz * (1 - ramp(t, 0, 6)) - 0.7F * lift - 0.3F * down;
            tilt = tilt * (1 - ramp(t, 0, 6)) - 24 * lift + 88 * down;
            inner = inner * (1 - ramp(t, 0, 8));
            outer = outer * (1 - ramp(t, 0, 8));
            p.turn("chest", -14 * lift + 44 * down, 0, 0).turn("head", 14 * lift - 26 * down, 0, 0);
            p.turn("armL", -88 * lift - 30 * down, 0, 0).turn("armR", -88 * lift - 30 * down, 0, 0);
            p.turn("legL", -22 * down, 0, 0).turn("shinL", 30 * down, 0, 0).turn("legR", 16 * down, 0, 0);
         }
         case Doorkeeper.OPENED -> {
            float k = hold(t, 0, 5, 38, 45);
            p.turn("chest", -14 * k + 4 * sin(t * 0.25F) * k, 0, 6 * sin(t * 0.2F) * k).turn("armL", -20 * k, 0, -56 * k).turn("armR", -20 * k, 0, 56 * k).turn("head", -10 * k, 0, 9 * sin(t * 0.2F) * k);
         }
         default -> {
            if (up > 0.01F) {
               p.turn("armL", -10 * up, 8 * up, 0).turn("armR", -10 * up, -8 * up, 0);
            }
         }
      }
      if (dying > 0) {
         // he sets it down, unfolds it with care, and walks behind it; it falls over, and nobody is there
         float in = ramp(dying, 0, 0.18F);
         sx *= 1 - in;
         sy *= 1 - in;
         sz = sz * (1 - in) + 0.4F * in;
         tilt = tilt * (1 - in) + 90 * (float)Math.pow(ramp(dying, 0.7F, 0.8F), 2);
         inner = inner * (1 - in) + 8 * in;
         outer = outer * (1 - in) - 14 * in;
         float away = ramp(dying, 0.25F, 0.55F);
         for (String bone : new String[] {"chest", "legL", "legR", "coat0", "coat1", "coat2"}) {
            p.move(bone, 0, -0.5F * away, -0.4F * away);
         }
         if (dying > 0.56F) {
            for (String bone : new String[] {"chest", "legL", "legR", "coat0", "coat1", "coat2"}) {
               all(p, bone, 1 - ramp(dying, 0.56F, 0.66F));
            }
         }
      }
      p.move("screen", sx, sy, sz).turn("screen", tilt, sturn, 0);
      p.turn("p1", 0, inner, 0).turn("p0", 0, outer, 0).turn("p2", 0, -inner, 0).turn("p3", 0, -outer, 0);
   }

   // ---------------------------------------------------------------- Madam Nine

   private static final int PANELS = 18, RIBS = 16;

   /** What the art knows of her at this moment. {@code cracks} are 0 to 4 for each of the eight masks. */
   record Nine(int phase, int worn, int how, boolean full, boolean bare, int[] cracks) {
      boolean awake(int mask) {
         return mask < 4 || this.phase > 1;
      }
   }

   /** Opens or shuts a parasol, whose ribs are all made toward the south. */
   static void ribs(DeepArt.Pose p, float open, float shake) {
      for (int i = 0; i < RIBS; i++) {
         p.turn("rib" + i, 64 * (1 - open) + shake * sin(i * 2.1F), i * 360.0F / RIBS, 0);
      }
   }

   /** Her robe on its stand, before she is in it: {@code breath} 0 to 1 how far it stands out. */
   static void robe(DeepArt.Pose p, float age) {
      hem(p, age * 0.4F, 0, 0, -3, 0.4F);
      masks(p, new Nine(1, 0, 0, false, false, new int[8]), 0, 0, false, 0);
      p.hide("head").hide("lone").hide("gourd").hide("plates").hide("blank").hide("handL").move("parasol", 0.2F, 0.1F, 0.1F).turn("parasol", 7, 0, 9);
      p.turn("armR", 12, 0, 8).turn("armL", 12, 0, -8);
      ribs(p, 0, 0);
      for (int i = 0; i < 8; i++) {
         p.turn("m" + i, 2 * sin(age * 0.04F + i), 0, 0);
      }
      p.turn("tag", 4 * sin(age * 0.05F), 20 * sin(age * 0.03F), 3);
   }

   /** The bell of the robe: a slow wave from front to back, and wider or narrower by so many degrees. */
   private static void hem(DeepArt.Pose p, float age, float walk, float step, float wide, float strong) {
      for (int i = 0; i < PANELS; i++) {
         float a = TURN * i / PANELS, c = (float)Math.cos(a), q = sin(a);
         float d = wide + strong * (2.2F * sin(age * 0.07F + q * 1.6F) + 6 * walk * sin(step * TURN * 0.8F + q * 2.4F)) - 9 * walk * q;
         float k = strong * (2.6F * sin(age * 0.07F + q * 1.6F - 0.8F) + 8 * walk * sin(step * TURN * 0.8F + q * 2.4F - 1.1F)) - 7 * walk * q;
         p.turn("p" + i, -q * d, 0, c * d).turn("k" + i, -q * k, 0, c * k);
      }
      p.turn("apron", -(wide + strong * 2.2F * sin(age * 0.07F + 1.6F) - 9 * walk), 0, 0);
   }

   /** Sets every mask: on its hook, on her face, before her chest, or broken. {@code on} 0 hook to 1 face; {@code off} 0 face to 1 chest. */
   private static void masks(DeepArt.Pose p, Nine n, float on, float off, boolean waking, float t) {
      for (int k = 0; k < 4; k++) {
         p.hide("w" + k);
         if (n.worn() != GateB2Nine.SMOKE + k) {
            p.hide("g" + k);
         } else {
            all(p, "g" + k, on * (1 - off));
         }
      }
      for (int i = 0; i < 8; i++) {
         int cracks = n.cracks()[i];
         if (cracks >= 4) {
            p.hide("m" + i);
            continue;
         }
         for (int k = cracks; k < 4; k++) {
            p.hide("c" + i + "_" + k);
         }
         boolean open = waking ? i < 4 && t > 42 + i * 2 : n.awake(i);
         if (open) {
            p.hide("lid" + i);
         }
         if (n.worn() == i + 1) {
            double[] hook = com.sololeveling.GateB2Bodies.hook(i);
            float y = 72.8F + (54 - 72.8F) * off, z = 6.6F + 4.4F * off, arc = 0.7F * sin(on * 3.14159F);
            p.move("m" + i, (float)(-hook[0] / 16 * on) + 0, (float)((y - hook[1]) / 16 * on), (float)((z - hook[2]) / 16 * on) + arc);
            p.turn("m" + i, 14 * off, 360 * on * (i < 4 ? 1 : -1), 0);
         }
      }
   }

   static void nine(DeepArt.Pose p, Nine n, int act, float t, float age, float walk, float step, float dying) {
      float on = n.worn() == GateB2Nine.NONE ? 0 : 1, off = 0, open = 1, shake = 0, wide = 0, lean = 0, roll = 0, trunk = 0, twist = 0, headX = 0, headY = 0, headZ = 0;
      float rx = -38, ry = 0, rz = 6, lx = -30, ly = 0, lz = -6, frx = 0, flx = 0, px = 0, pz = 0;
      boolean waking = act == FloorMob.WAKE, plates = false, gourd = false, blank = false, bareNow = n.bare();
      boolean faceless = n.phase() > 2 && !(act == GateB2Nine.TURN && t < 30);
      switch (act) {
         case FloorMob.WAKE -> {
            float breath = ramp(t, 10, 22), down = 1 - breath;
            wide = -3 * down + 5 * hold(t, 10, 20, 28, 40);
            p.move("trunk", 0, -0.12F * down, 0);
            rx = 12 * down - 38 * breath;
            lx = 12 * down - 30 * breath;
            // she takes the price tag off, and then puts her own face on
            float tag = hold(t, 22, 27, 29, 33), face = hold(t, 30, 34, 40, 46);
            rx -= 30 * tag;
            ry = -44 * tag;
            lx -= 104 * face;
            ly = 24 * face;
            open = ramp(t, 41, 44);
            shake = 8 * hold(t, 43, 44, 46, 50);
            all(p, "head", ramp(t, 30, 36));
            p.move("head", 0, -0.5F * (1 - ramp(t, 30, 38)), 0);
            if (t > 30) {
               p.move("tag", 0, -2.2F * ramp(t, 30, 38), 0.4F * ramp(t, 30, 38));
            }
            p.size("handL", 1, 1, ramp(t, 20, 26) + 0.01F);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            lean = -13 * k;
            headX = -16 * k;
            lx = -30 - 50 * k;
         }
         case GateB2Nine.PARASOL -> {
            // shut with a snap, drawn back, and across; then the other way
            open = 1 - ramp(t, 0, 3) + ramp(t, 42, 46);
            float up = hold(t, 0, 8, 41, 46);
            px = 84 * up;
            rx = -38 - 38 * up;
            ry = 74 * ramp(t, 1, 15) - 158 * ramp(t, 17.5F, 21.5F) + 168 * ramp(t, 37.5F, 41.5F) - 84 * ramp(t, 42, 46);
            twist = 0.34F * ry;
            lean = 6 * up;
            lx = -30 + 40 * up;
         }
         case GateB2Nine.WHITE -> {
            on = ramp(t, 0, 9);
            float hold = hold(t, 4, 10, 22, 24) + (n.full() ? hold(t, 27, 31, 38, 40) : 0);
            plates = hold > 0.05F;
            all(p, "plates", hold);
            float fling = hold(t, 20, 23, 25, 30) + (n.full() ? hold(t, 36, 39, 41, 46) : 0);
            lx = -30 - 46 * hold - 40 * fling;
            ly = -54 * hold + 60 * fling;
            headX = 10 * hold(t, 8, 12, 18, 22);
            lean = 8 * fling;
            px = -14 * on;
            pz = -12 * on;
            wide = 3 * on;
         }
         case GateB2Nine.RED -> {
            on = ramp(t, 0, 9);
            float drink = hold(t, 4, 9, 14, 18), sway = ramp(t, 2, 12);
            gourd = t < 60;
            lx = -30 - 92 * drink;
            ly = 16 * drink;
            flx = -34 * drink;
            headX = -22 * drink;
            roll = 11 * sin(t * 0.33F) * sway;
            float fall = hold(t, 19, 23.5F, 26, 34) + hold(t, 38, 42.5F, 45, 53) + hold(t, 57, 61.5F, 72, 80);
            lean = 58 * fall - 10 * hold(t, 14, 18, 18.5F, 20) - 10 * hold(t, 34, 37, 37.5F, 39) - 14 * hold(t, 53, 56, 56.5F, 58);
            open = 1 - 0.7F * fall;
            rx = -38 - 70 * fall;
            rz = 6 + 26 * (1 - fall) * sway;
            lx -= 60 * fall;
            shake = 5 * sway;
         }
         case GateB2Nine.GOLD -> {
            on = ramp(t, 0, 9);
            float up = hold(t, 6, 14, 20, 24), slam = ramp(t, 24, 28.5F);
            open = 1 - ramp(t, 14, 20);
            wide = 13 * up - 6 * hold(t, 21, 25, 27, 30) + 12 * hold(t, 28, 30, 33, 42);
            lx = -30 - 60 * up;
            lz = -6 - 52 * up;
            rx = -38 - 100 * up - 20 * slam;
            rz = 6 + 26 * up;
            px = 180 * ramp(t, 16, 23);
            lean = 18 * slam;
            headX = 12 * up;
         }
         case GateB2Nine.BLACK -> {
            on = ramp(t, 0, 9);
            float gone = ramp(t, 9, 19), back = ramp(t, 35, 38.5F);
            if (t < 20) {
               open = 1 - ramp(t, 6, 12);
               fold(p, 1 - gone);
            } else if (t < 35) {
               hidden(p);
               p.move("lone", 0, 0.08F * sin(age * 0.2F), 0);
               all(p, "lone", ramp(t, 20, 24));
               return;
            } else {
               fold(p, back);
               open = 0;
            }
            float first = hold(t, 35, 37, 40, 44), second = hold(t, 44, 47.5F, 50, 55);
            px = t > 34 ? 88 * hold(t, 34, 36, 51, 56) : 0;
            rx = -38 - 46 * (first + second);
            ry = 44 * hold(t, 41, 44.5F, 45, 47.5F) - 12 * first;
            lean = 18 * (first + second);
            lx = 20 * (first + second) - 30;
         }
         case GateB2Nine.TENTH -> {
            // out of her sleeve, and held out politely
            float out = ramp(t, 4, 16), go = ramp(t, 29, 33), caught = t > 43 ? 1 : 0, toss = hold(t, 64, 68, 72, 80) * caught;
            blank = true;
            on = 0;
            all(p, "blank", ramp(t, 2, 10));
            lx = -30 - 52 * out - 8 * go;
            ly = 12 * out;
            headZ = 10 * out * (1 - go);
            headX = 8 * out;
            lean = 6 * out + 14 * go * (1 - caught) - 6 * caught + 18 * toss;
            rx = -38 - 48 * caught;
            open = 1 - 0.8F * go;
            pz = -20 * go;
            p.turn("blank", 0, 180 * (1 - out), 0);
         }
         case GateB2Nine.TANGLED -> {
            float k = hold(t, 0, 5, 52, 60);
            lean = 24 * k + 3 * sin(t * 0.9F) * k;
            roll = 6 * sin(t * 0.5F) * k;
            rx = -38 + 44 * k;
            lx = -30 + 44 * k;
            rz = 6 - 10 * k;
            lz = -6 + 10 * k;
            headX = 20 * k;
            headY = 16 * sin(t * 0.8F) * k;
            open = 1 - 0.8F * k;
            shake = 6 * k;
            off = ramp(t, 0, 6);
         }
         case GateB2Nine.OPEN -> {
            off = ramp(t, 0, 7);
            float k = ramp(t, 0, 6);
            switch (n.how()) {
               case GateB2Nine.LEANS -> {
                  // on her parasol, as on a stick
                  open = 1 - k;
                  px = 176 * k;
                  rx = -38 - 14 * k;
                  lean = 11 * k + 2 * sin(age * 0.12F);
                  headX = 10 * k;
                  lx = -30 + 20 * k;
               }
               case GateB2Nine.SLIPPED -> {
                  // both hands for her face
                  lx = -30 - 82 * k;
                  ly = 22 * k;
                  flx = -30 * k;
                  headX = 16 * k;
                  headY = 10 * sin(age * 0.2F) * k;
                  lean = -6 * k;
                  open = 1 - 0.4F * k;
                  pz = -26 * k;
               }
               case GateB2Nine.LIES -> {
                  lean = 52 * k + 2 * sin(age * 0.1F);
                  p.move("body", 0, -0.75F * k, 0);
                  wide = 16 * k;
                  open = 1 - 0.9F * k;
                  rx = -38 - 66 * k;
                  lx = -30 - 60 * k;
                  headX = -26 * k;
                  headZ = 9 * sin(age * 0.09F);
               }
               default -> {
                  // it is stuck in the paving, and she pulls
                  float pull = sin(t * 0.55F);
                  open = 0;
                  px = 180;
                  rx = -58;
                  lx = -58;
                  ly = 30;
                  ry = -16;
                  lean = 20 * k - 7 * pull;
                  headX = 12 + 5 * pull;
                  wide = 5 + 2 * pull;
               }
            }
            p.turn("head", 0, 0, 0);
         }
         case GateB2Nine.BROKE -> {
            float k = hold(t, 0, 4, 32, 40);
            lean = -15 * k;
            lx = -30 - 92 * k;
            ly = 28 * k;
            flx = -28 * k;
            headX = 22 * k;
            headY = 12 * sin(t * 0.4F) * k;
            open = 1 - 0.5F * k;
            rx = -38 + 30 * k;
            rz = 6 + 40 * k;
            wide = 8 * hold(t, 0, 3, 8, 20);
         }
         case GateB2Nine.LEAVES -> {
            // behind the parasol, and then there is nobody behind it
            float k = ramp(t, 0, 10);
            px = 86 * k;
            rx = -38 - 38 * k;
            ry = -24 * k;
            fold(p, 1 - ramp(t, 14, 29));
            if (t > 14) {
               all(p, "top", 1 - ramp(t, 24, 30));
            }
         }
         case GateB2Nine.GONE -> {
            hidden(p);
            p.hide("lone");
            return;
         }
         case GateB2Nine.ARRIVES -> {
            fold(p, ramp(t, 0, 12));
            open = ramp(t, 8, 12);
            shake = 7 * hold(t, 11, 12, 14, 19);
            wide = 9 * hold(t, 6, 12, 13, 20);
         }
         case GateB2Nine.TURN -> {
            float k = hold(t, 0, 10, 58, 70);
            open = 1 - hold(t, 0, 5, 54, 58);
            wide = 14 * hold(t, 8, 14, 20, 60);
            headX = 26 * hold(t, 0, 8, 20, 26) - 14 * hold(t, 24, 32, 56, 66);
            lx = -30 - 40 * k;
            lz = -6 - 44 * k;
            rx = -38 - 20 * k;
            rz = 6 + 30 * k;
            if (n.phase() == 2) {
               for (int i = 4; i < 8; i++) {
                  p.turn("m" + i, 0, 0, 14 * hold(t, 20 + (i - 4) * 10, 24 + (i - 4) * 10, 26 + (i - 4) * 10, 34 + (i - 4) * 10) * sin(t));
               }
            } else {
               bareNow = t > 50;
               rx -= 100 * hold(t, 36, 47, 51, 60);
               lean = -12 * hold(t, 36, 46, 48, 52) + 12 * hold(t, 48, 52, 54, 62);
               // her own face goes, in two halves
               float down = ramp(t, 20, 30);
               p.move("faceL", -0.25F * down, -0.5F * down * down, 0.35F * down).turn("faceL", 50 * down, 0, -40 * down);
               p.move("faceR", 0.25F * down, -0.5F * down * down, 0.35F * down).turn("faceR", 50 * down, 0, 40 * down);
            }
         }
         default -> {
            // she glides, bent a little forward, the parasol turning over her shoulder
            lean = 7 * walk;
            headZ = 3 * sin(age * 0.03F);
            headY = 5 * sin(age * 0.021F);
            px = -9;
            pz = -9;
         }
      }
      if (act == GateB2Nine.TURN && n.phase() == 2) {
         // four on the right open their eyes, one after another, with the drum
         Nine before = new Nine(2, 0, 0, false, false, n.cracks());
         masks(p, before, 0, 0, false, 0);
         for (int i = 4; i < 8; i++) {
            if (t < 22 + (i - 4) * 10) {
               p.mode("lid" + i, 0);
            }
         }
      } else {
         masks(p, n, on, off, waking, t);
      }
      p.hide("lone");
      if (!waking || t > 39) {
         p.hide("tag");
      }
      if (!plates) {
         p.hide("plates");
      }
      if (!gourd) {
         p.hide("gourd");
      }
      if (!blank) {
         p.hide("blank");
      }
      if (faceless) {
         p.hide("faceL").hide("faceR").size("flame", 1, 1 + 0.25F * sin(age * 0.7F), 1);
      } else {
         p.hide("hood").hide("flame");
      }
      if (bareNow) {
         p.hide("parasol");
      }
      if (dying > 0) {
         death(p, n, dying);
         hem(p, age, 0, 0, 26 * ramp(dying, 0.55F, 0.95F), 0.5F);
         ribs(p, 0, 0);
         return;
      }
      hem(p, age, walk, step, wide, 1);
      ribs(p, open, shake);
      p.turn("top", 0, age * 1.1F * (open > 0.9F ? 1 : 0), 0);
      p.turn("body", lean * 0.45F, 0, roll).turn("trunk", lean * 0.55F + trunk, twist, roll * 0.3F);
      p.move("body", 0, 0.03F * sin(age * 0.05F), 0);
      p.turn("head", headX - 3 * walk, headY, headZ - roll * 0.6F);
      p.turn("armR", rx + 38, ry, rz - 6).turn("armL", lx + 30, ly, lz + 6).turn("foreR", frx, 0, 0).turn("foreL", flx, 0, 0);
      // the parasol stays upright in the hand unless it is told otherwise
      p.turn("parasol", px - (rx + 38) - lean, 0, pz - roll);
      for (int e = 0; e < 2; e++) {
         String s = e == 0 ? "L" : "R";
         float arm = e == 0 ? lx + 30 + flx : rx + 38 + frx;
         p.turn("sleeve" + s, -arm * 0.75F + 4 * sin(age * 0.08F + e * 2) + 10 * walk, 0, 0);
      }
      for (int i = 0; i < 8; i++) {
         p.turn("drop" + i, 7 * sin(age * 0.13F + i) + 9 * walk, 0, 6 * sin(age * 0.11F + i * 2));
         if (n.worn() != i + 1) {
            p.turn("m" + i, 3 * sin(age * 0.05F + i) - lean * 0.4F, 5 * sin(age * 0.037F + i * 1.7F), 3 * sin(age * 0.06F + i));
         }
      }
   }

   /** She folds up like a paper thing: narrow first, then low. */
   private static void fold(DeepArt.Pose p, float there) {
      float thin = Math.max(0.02F, there), low = Math.max(0.02F, ramp(there, 0, 0.6F));
      p.move("body", 0, -2.6F * (1 - low), 0).size("body", thin, low, thin);
   }

   private static void hidden(DeepArt.Pose p) {
      p.hide("body");
   }

   private static void death(DeepArt.Pose p, Nine n, float dying) {
      float t = dying * 70;
      for (int i = 0; i < 8; i++) {
         if (n.cracks()[i] < 4) {
            // from their cords, one after another
            float k = ramp(t, 4 + i * 5, 14 + i * 5);
            p.move("m" + i, 0, -3.4F * k * k, 0.2F * k).turn("m" + i, 90 * k, 40 * k, 0);
            if (k >= 1) {
               p.hide("m" + i);
            }
         }
      }
      // she takes off her own face and holds it out, as one gives back something borrowed
      float reach = hold(t, 24, 32, 36, 46), give = ramp(t, 36, 46), sink = ramp(t, 48, 68);
      p.turn("armL", -96 * reach - 56 * give, 24 * reach, 0).turn("armR", -56 * give, -10 * give, 0).turn("head", 14 * ramp(t, 10, 40), 0, 0).turn("trunk", 12 * give, 0, 0);
      for (String half : new String[] {"faceL", "faceR"}) {
         p.move(half, 0, -1.1F * give, 0.9F * give).turn(half, -70 * give, 0, 0);
      }
      p.move("parasol", 0, -1.2F * ramp(t, 20, 32), 0).turn("parasol", 84 * ramp(t, 20, 34), 0, 30 * ramp(t, 20, 34));
      p.move("body", 0, -2.55F * sink, 0).size("body", 1 + 0.12F * sink, 1 - 0.92F * sink, 1 + 0.12F * sink);
   }
}
