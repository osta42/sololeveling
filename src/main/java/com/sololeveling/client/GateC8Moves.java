package com.sololeveling.client;

import static com.sololeveling.client.DeepArt.hold;
import static com.sololeveling.client.DeepArt.ramp;

import com.sololeveling.FloorMob;
import com.sololeveling.GateC8Conductor;
import com.sololeveling.GateC8Folk;
import com.sololeveling.GateC8Folk.Clipper;
import com.sololeveling.GateC8Folk.Porter;
import com.sololeveling.GateC8Folk.Signalman;

/** How the staff of the Night Train move. A turn above 0 round x bends forward; an arm is raised forward by one below 0. */
final class GateC8Moves {
   private GateC8Moves() {
   }

   private static float sin(float x) {
      return (float)Math.sin(x);
   }

   static void pose(FloorMob mob, String shape, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float seed = mob.getId() * 1.7F;
      switch (shape) {
         case "clipper" -> clipper(p, act, t, age + seed, walk, step, dying);
         case "porter" -> porter(p, act, t, age + seed, walk, step, dying, mob.flag(Porter.BARE), mob.flag(Porter.RUNS));
         case "signalman" -> signalman(p, act, t, age + seed, walk, step, dying);
         case "conductor" -> conductor(p, mob, act, t, age, walk, step, dying);
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the Clipper

   private static void clipper(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 1.6F) * walk, jaw = 5 + 9 * Math.max(0, sin(age * 0.5F)) * Math.max(0, sin(age * 0.06F)), body = 0, y = 0.02F * sin(age * 0.12F), thigh = 0, shank = 0, side = 0, look = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            y = -0.16F;
            body = 8;
            jaw = 1;
            thigh = -22;
            shank = 26;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 2, 8);
            y = -0.16F * k;
            body = 8 * k - 14 * hold(t, 6, 9, 11, 14);
            jaw = 34 * hold(t, 6, 9, 11, 14);
         }
         case FloorMob.REEL -> {
            body = -26 * hold(t, 0, 3, 10, 16);
            jaw = 24;
         }
         case Clipper.HOP -> {
            float k = hold(t, 0, 4, 4, 6), fly = ramp(t, 5, 7);
            y = -0.2F * k;
            thigh = -26 * k + 34 * fly;
            shank = 26 * k - 30 * fly;
            body = 8 * k - 10 * fly;
         }
         case Clipper.CLIP -> {
            // it folds up on its handles, jaws wide, and lets go
            float k = hold(t, 0, 9, 12, 13), fly = hold(t, 12, 13, 19, 24), shut = ramp(t, 17, 19);
            y = -0.24F * k;
            thigh = -34 * k + 44 * fly;
            shank = 34 * k - 40 * fly;
            body = -16 * k + 8 * fly;
            jaw = 38 * Math.max(k, fly * (1 - shut));
         }
         case Clipper.SNAP -> {
            float a = hold(t, 2, 10, 11, 12) + hold(t, 13, 17, 18, 19), b = hold(t, 11, 12, 13, 15) + hold(t, 18, 19, 21, 26);
            jaw = 34 * a;
            body = -14 * a + 14 * b;
            thigh = -14 * a + 16 * b;
         }
         case GateC8Folk.OPEN -> {
            // on its back, legs working
            float k = ramp(t, 0, 5);
            side = 168 * k;
            y = 0.35F * k;
            thigh = 18 * sin(t * 0.8F);
            shank = 14 * sin(t * 0.8F + 1);
            jaw = 14 + 12 * sin(t * 0.5F);
         }
         default -> {
         }
      }
      p.move("body", 0, y + 0.05F * Math.abs(leg), 0).turn("body", body, look, side).turn("jawU", -jaw * 0.6F, 0, 0).turn("jawD", jaw * 0.7F, 0, 0).turn("strip", 14 * sin(age * 0.2F) - 26 * walk, 0, 0);
      p.turn("thighL", thigh + 26 * leg, 0, 0).turn("thighR", thigh - 26 * leg, 0, 0).turn("shankL", shank - 16 * leg, 0, 0).turn("shankR", shank + 16 * leg, 0, 0).turn("clawL", -24 * leg, 0, 0).turn("clawR", 24 * leg, 0, 0);
      if (dying > 0) {
         // it comes apart at the rivet
         float k = ramp(dying, 0, 0.4F), l = 1 - ramp(dying, 0.7F, 1);
         p.move("jawU", 0.3F * k, 1.1F * hold(dying, 0, 0.2F, 0.2F, 0.45F) - 0.45F * k, 0.5F * k).turn("jawU", 170 * k, 40 * k, 0).move("jawD", -0.3F * k, -0.3F * k, 0.3F * k).turn("thighL", 70 * k, 0, 40 * k).turn("thighR", 70 * k, 0, -40 * k).move("body", 0, -0.3F * k, 0);
         p.size("root", l + 0.02F, l + 0.02F, l + 0.02F);
      }
   }

   // ---------------------------------------------------------------- the Porter

   private static void porter(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean bare, boolean runs) {
      float leg = sin(step * 0.95F) * walk, bob = 0.06F * Math.abs(leg), breath = sin(age * 0.07F), body = 2 * breath, turn = 0, head = 0, armL = 6 * breath, armR = -6 * breath, foreL = 0, foreR = 0, y = 0, lx = 0, ly = 0, lz = 0, lturn = 1.5F * breath + 3 * leg, top = 3 * sin(age * 0.11F) + 5 * leg, armOut = 0;
      switch (act) {
         case FloorMob.SLEEP -> {
            y = -0.2F;
            body = 12;
            head = 16;
            armL = armR = -8;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 18);
            y = -0.2F * k;
            body = 12 * k - 8 * hold(t, 12, 18, 20, 26);
            head = 16 * k - 20 * hold(t, 12, 18, 20, 26);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            body = -14 * k;
            head = -16 * k;
            top = 16 * sin(t * 0.7F) * k;
         }
         case Porter.BARGE -> {
            float paw = Math.max(0, sin(t * 0.8F)) * (t < 20 ? 1 : 0), low = ramp(t, 0, 10);
            body = 14 * low + (runs ? 8 : 0);
            head = -22 * low;
            armL = armR = 30 * low;
            foreL = foreR = -14 * low;
            leg = runs ? sin(t * 0.95F) : 0.55F * paw;
            bob = runs ? 0.14F * Math.abs(sin(t * 0.95F)) : 0;
            top = runs ? 12 * sin(t * 0.95F) : 4 * paw;
         }
         case Porter.HEAVE -> {
            // reaches back into the load, and over
            float back = hold(t, 0, 9, 11, 14), over = hold(t, 11, 14, 18, 30);
            armR = -158 * back - 60 * over;
            foreR = -30 * back + 10 * over;
            body = -14 * back + 16 * over;
            turn = -20 * back + 18 * over;
            head = -6;
         }
         case Porter.SETDOWN -> {
            // the whole of it, up over his head
            float up = ramp(t, 2, 18), down = ramp(t, 20, 24);
            armL = armR = -165 * up * (1 - down) - 20 * down;
            foreL = foreR = -10 * up;
            body = -30 * up * (1 - down) + 34 * down;
            head = -14 * up;
            ly = 0.75F * up * (1 - down) - 0.55F * down;
            lz = 0.45F * up + 1.5F * down;
            lturn = -22 * up + 26 * down;
         }
         case GateC8Folk.OPEN -> {
            float k = ramp(t, 0, 5);
            body = 20 * k + 3 * sin(t * 0.4F);
            head = 14 * sin(t * 0.3F);
            armL = -20 + 12 * sin(t * 0.4F);
            armR = -20 - 12 * sin(t * 0.4F);
            y = -0.12F * k;
            if (bare) {
               // it lies before him; he bends over it
               ly = -0.55F - 0.2F * k;
               lz = 1.5F + 0.35F * k;
               lturn = 26 + 24 * k;
            } else {
               top = 18 * sin(t * 0.5F);
            }
         }
         default -> {
         }
      }
      p.move("body", 0, y + bob, 0).turn("body", body, turn, 2.5F * leg).turn("head", head - body * 0.5F, 0, 3 * leg).move("load", lx, ly, lz).turn("load", lturn, 0, 0).turn("top", top, 0, top * 0.6F);
      p.turn("armL", armL - body * 0.6F - 16 * leg, 0, armOut).turn("armR", armR - body * 0.6F + 16 * leg, 0, -armOut).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      p.turn("legL", 30 * leg + 90 * y, 0, 0).turn("legR", -30 * leg + 90 * y, 0, 0).turn("shinL", 24 * Math.max(0, -leg) - 110 * y, 0, 0).turn("shinR", 24 * Math.max(0, leg) - 110 * y, 0, 0);
      if (dying > 0) {
         // he goes down on his knees, sets it down, and is not there any more
         float k = ramp(dying, 0, 0.4F), l = 1 - ramp(dying, 0.72F, 1);
         p.move("body", 0, -0.55F * k, 0).turn("body", 24 * k, 0, 6 * k).turn("legL", -60 * k, 0, 0).turn("legR", -60 * k, 0, 0).turn("shinL", 110 * k, 0, 0).turn("shinR", 110 * k, 0, 0).turn("head", 26 * k, 0, 0);
         p.move("load", 0, -0.3F * k, -0.5F * k).turn("load", -40 * k, 0, 10 * k);
         p.size("root", l + 0.02F, l + 0.02F, l + 0.02F);
      }
   }

   // ---------------------------------------------------------------- the Signalman

   private static void signalman(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 1.05F) * walk, breath = sin(age * 0.06F), body = 1.5F * breath, turn = 0, head = 0, look = 14 * sin(age * 0.035F) * (1 - walk), blade = -4 + 3 * breath, bladeY = 0, bladeZ = 0, arm = -20 * leg, fore = 0;
      boolean red = false, green = false;
      switch (act) {
         case FloorMob.SLEEP -> {
            head = 26;
            look = 0;
            body = 5;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 14);
            head = 26 * k;
            look = 0;
            red = t > 10 && (int)(t / 3) % 2 == 0;
            blade = -60 * hold(t, 8, 14, 17, 24);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            body = -16 * k;
            head = -18 * k;
         }
         case Signalman.STOP -> {
            // the blade goes up in jerks; when it stands level the eye opens
            float warn = Signalman.WARNS, up = (ramp(t, 2, 6) + ramp(t, 9, 13) + ramp(t, 16, 20)) / 3, off = ramp(t, warn + Signalman.LASTS, warn + Signalman.LASTS + 5);
            bladeZ = -92 * up * (1 - off) - 150 * off * (1 - ramp(t, warn + Signalman.LASTS + 9, warn + Signalman.LASTS + 14));
            blade = 0;
            look = 0;
            head = -4;
            red = t < warn ? t > 6 && (int)(t / 3.5F) % 2 == 0 : off < 0.5F;
            green = off >= 0.5F;
            arm = -14;
         }
         case Signalman.CAPS -> {
            float back = hold(t, 0, 7, 8, 10), over = hold(t, 8, 10, 13, 22);
            arm = 46 * back - 130 * over;
            fore = -60 * back + 20 * over;
            body = -10 * back + 14 * over;
            turn = 22 * back - 18 * over;
            look = 0;
         }
         case Signalman.BLADE -> {
            float up = hold(t, 0, 9, 11, 14), down = hold(t, 11, 14, 19, 30);
            blade = -172 * up - 58 * down;
            body = -12 * up + 22 * down;
            turn = -14 * up + 12 * down;
            look = 0;
         }
         case GateC8Folk.OPEN -> {
            body = 12 + 4 * sin(t * 0.4F);
            head = 14 * sin(t * 0.3F);
            look = 24 * sin(t * 0.24F);
            blade = -30 + 20 * sin(t * 0.5F);
            arm = -30;
            red = (int)(t / 2) % 3 == 0;
         }
         default -> green = act == FloorMob.REST && Math.floorMod((int)(age / 5), 40) == 0;
      }
      p.hide(red ? "redoff" : "red").hide(green ? "greenoff" : "green");
      p.move("body", 0, 0.05F * Math.abs(leg), 0).turn("body", body, turn, 2 * leg).turn("head", head - body * 0.6F, look, 0).turn("blade", blade - body * 0.5F, bladeY, bladeZ).turn("arm", arm - body * 0.5F, 0, 0).turn("fore", fore - 6, 0, 0);
      p.turn("legL", 30 * leg, 0, 0).turn("legR", -30 * leg, 0, 0).turn("shinL", 6 + 32 * Math.max(0, -leg), 0, 0).turn("shinR", 6 + 32 * Math.max(0, leg), 0, 0);
      if (dying > 0) {
         // the arm falls first, then the rest folds under it
         float k = ramp(dying, 0, 0.25F), f = ramp(dying, 0.2F, 0.6F), l = 1 - ramp(dying, 0.75F, 1);
         p.turn("blade", 0, 0, -92 * (1 - k)).move("body", 0, -0.85F * f, 0).turn("body", 28 * f, 0, -16 * f).turn("head", 40 * f, 0, 0).turn("legL", -80 * f, 0, 14 * f).turn("legR", -80 * f, 0, -14 * f).turn("shinL", 140 * f, 0, 0).turn("shinR", 140 * f, 0, 0);
         p.size("root", l + 0.02F, l + 0.02F, l + 0.02F);
      }
   }

   // ---------------------------------------------------------------- the Conductor

   private static void conductor(DeepArt.Pose p, FloorMob mob, int act, float t, float age, float walk, float step, float dying) {
      float leg = sin(step * 0.62F) * walk, breath = sin(age * 0.05F), wind = age * 0.33F;
      float hipY = -0.02F * Math.abs(leg), hipZ = 0, lean = 1 + 0.8F * breath + 3 * walk, turn = 0, side = 1.2F * leg, head = 0, look = 0, tilt = 0, legL = 24 * leg, legR = -24 * leg, shinL = 4 + 26 * Math.max(0, -leg), shinR = 4 + 26 * Math.max(0, leg);
      // the arms, forward below 0; the pole as it stands in the room: 0 upright, 90 laid forward; how far it is pushed along itself
      float armR = -8 - 3 * leg, armRy = 0, armRz = 0, foreR = -6, pole = 2 + 3 * leg, poleY = 0, out = 0, armL = 14 * leg + 2 * breath, armLz = 0, foreL = -8;
      float root = 0, rootY = 0, tails = 10 + 14 * walk, scarf = 1;
      boolean punch = false;
      // every so often he looks at the time
      float look0 = act == FloorMob.REST ? hold(age % 240, 150, 164, 190, 204) * (1 - walk) : 0;
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            if (act == FloorMob.WAKE && mob.flag(GateC8Conductor.COMES)) {
               // through the door bent double, then up, and up
               float going = hold(t, 6, 12, 82, 90), low = hold(t, 34, 44, 66, 84), s = sin(t * 0.24F) * going;
               legL = 26 * s;
               legR = -26 * s;
               shinL = 4 + 28 * Math.max(0, -s) + 16 * low;
               shinR = 4 + 28 * Math.max(0, s) + 16 * low;
               lean = 3 + 34 * low;
               head = -22 * low;
               hipY = -0.22F * low - 0.03F * Math.abs(s);
               pole = 4 + 66 * low;
               armR = -8 - 24 * low;
               look0 = hold(t, 90, 97, 108, 116);
               tails = 16;
            } else {
               look0 = hold(t, 6, 16, 34, 44);
            }
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 11, 18);
            lean = -14 * k;
            head = -18 * k;
            armL = -46 * k;
            pole = 18 * k;
         }
         case GateC8Conductor.SHUNT -> {
            // drawn back along the hip, then all of it at once
            float back = hold(t, 0, 14, 18, 20), go = hold(t, 18, 20, 27, 42);
            pole = 2 + 86 * Math.max(ramp(t, 0, 12) * (1 - ramp(t, 32, 42)), 0);
            armR = -8 + 40 * back - 62 * go;
            foreR = -6 - 50 * back + 14 * go;
            out = -1.3F * back + 1.5F * go;
            turn = -26 * back + 24 * go;
            lean = -4 * back + 22 * go;
            head = -6 * go;
            legL = -24 * go - 6 * back;
            legR = 26 * go + 8 * back;
            shinL = 8 + 10 * go;
            hipY = -0.12F * go - 0.05F * back;
            armL = -40 * back + 30 * go;
            tails = 10 + 26 * go;
         }
         case GateC8Conductor.SWEEP -> {
            // low from his right to his left, and back
            float laid = ramp(t, 0, 12) * (1 - ramp(t, 42, 51)), a = ramp(t, 14, 19), b = ramp(t, 27, 32);
            pole = 2 + 96 * laid;
            float at = 72 * ramp(t, 0, 14) - 144 * a + 144 * b - 72 * ramp(t, 40, 51);
            turn = -at * 0.75F * laid;
            poleY = -at * 0.35F * laid;
            armR = -8 - 32 * laid;
            foreR = -6 + 4 * laid;
            out = 0.7F * laid;
            lean = 24 * laid;
            hipY = -0.34F * laid;
            legL = -34 * laid;
            legR = 20 * laid;
            shinL = 4 + 40 * laid;
            shinR = 4 + 26 * laid;
            armL = -50 * laid;
            head = -20 * laid;
            tails = 10 + 18 * laid;
         }
         case GateC8Conductor.PUNCH -> {
            boolean holds = mob.flag(GateC8Conductor.HOLDS);
            float back = hold(t, 0, 14, 17, 20), go = ramp(t, 17, 20) * (1 - (holds ? ramp(t, 60, 70) : ramp(t, 32, 46))), wide = ramp(t, 4, 14);
            punch = true;
            armL = 24 * back - 74 * go;
            foreL = -8 - 60 * back + 6 * go;
            armLz = 0;
            turn = 22 * back - 20 * go;
            lean = -6 * back + 16 * go;
            hipY = -0.10F * go;
            legR = -20 * go;
            legL = 18 * go;
            float shut = t < 20 ? 0 : 1, chew = holds && t > 48 ? hold(t, 48, 51, 52, 54) : 0;
            p.turn("jawU", -30 * wide * (1 - shut * ramp(t, 20, 22)) - 14 * chew, 0, 0).turn("jawD", 30 * wide * (1 - shut * ramp(t, 20, 22)) + 14 * chew, 0, 0);
         }
         case GateC8Conductor.RUN -> {
            boolean runs = mob.flag(GateC8Conductor.RUNS);
            if (!runs) {
               // two fingers where a mouth would be; then down like a runner
               float whistle = hold(t, 0, 5, 11, 15), low = ramp(t, 14, 27);
               armL = -118 * whistle - 30 * low;
               foreL = -8 - 62 * whistle;
               lean = 2 + 28 * low;
               hipY = -0.30F * low;
               legL = -46 * low;
               legR = 24 * low;
               shinL = 4 + 60 * low;
               shinR = 4 + 34 * low;
               pole = 2 + 84 * low;
               armR = -8 + 16 * low;
               out = -0.4F * low;
               head = -20 * low;
            } else {
               float s = sin(t * 0.62F);
               legL = 52 * s;
               legR = -52 * s;
               shinL = 14 + 60 * Math.max(0, -s);
               shinR = 14 + 60 * Math.max(0, s);
               lean = 28;
               head = -18;
               hipY = -0.16F + 0.14F * Math.abs(s);
               pole = 88;
               armR = -14;
               out = 0.3F;
               armL = -50 * s;
               foreL = -50;
               tails = 52;
            }
         }
         case GateC8Conductor.BRIDGE -> {
            // the pole goes up for it, then he is flat on the floor before it
            float up = hold(t, 0, 10, 34, 44), low = ramp(t, 42, 52);
            armR = -8 - 150 * up - 62 * low;
            foreR = -6;
            pole = 2 * (1 - low) + 90 * low;
            out = 0.5F * up;
            armL = -8 - 60 * up;
            head = -10 * up - 18 * low;
            // down on one knee and along the floor
            hipY = -1.45F * low;
            lean = 2 + 74 * low;
            legL = -92 * low;
            legR = 30 * low;
            shinL = 4 + 128 * low;
            shinR = 4 + 66 * low;
            tails = 10;
            armL += -20 * low;
         }
         case GateC8Conductor.CURVE -> {
            float k = hold(t, 0, 16, 24, 40), go = hold(t, 24, 27, 34, 48);
            armL = -130 * k;
            foreL = -40 * k;
            side = 12 * go;
            lean = 6 * k;
            pole = 2;
            legL = -14 * k;
            legR = 14 * k;
         }
         case GateC8Conductor.BRACE -> {
            // hook up into the frame, feet apart: the car may do what it likes
            float k = hold(t, 0, 4, 18, 26);
            armR = -8 - 132 * k;
            out = 0.3F * k;
            pole = 2 - 6 * k + 8 * sin(t * 0.5F) * k;
            lean = 10 * k + 4 * sin(t * 0.5F) * k;
            legL = -26 * k;
            legR = 26 * k;
            hipY = -0.10F * k;
            head = -10 * k;
         }
         case GateC8Conductor.OPEN -> {
            if (mob.flag(GateC8Conductor.FALLEN)) {
               // full length on his face, and the cap in front of him
               float k = ramp(t, 0, 6), up = ramp(t, 86, 99), f = k * (1 - up), b = 0.05F * Math.abs(sin(t * 0.8F)) * Math.max(0, 1 - t / 18);
               root = 84 * f;
               rootY = 0.42F * f + b;
               lean = 3 * f;
               head = -24 * f + 5 * sin(t * 0.16F) * f;
               armL = -150 * f;
               armR = -128 * f;
               foreL = foreR = -10;
               pole = 90;
               legL = 6 + 4 * sin(t * 0.3F) * f;
               legR = -4;
               p.move("cap", 0, 0.8F * f, 0.7F * f).turn("cap", 50 * f, 20 * f, 0);
               tails = 2;
            } else if (mob.flag(GateC8Conductor.STUCK)) {
               // the hook is in the boards and he pulls at it
               float pull = sin(t * 0.42F);
               pole = 124;
               armR = -48 + 6 * pull;
               armL = -48 + 6 * pull;
               foreR = foreL = -14;
               lean = 26 - 16 * pull;
               legL = -28;
               legR = 24;
               shinL = 24;
               hipY = -0.14F;
               out = 0.9F;
            } else {
               lean = 26 + 4 * sin(t * 0.3F);
               head = 12 * sin(t * 0.24F);
               tilt = 12 * sin(t * 0.3F);
               armL = -26;
               pole = 8;
               armR = -24;
               hipY = -0.14F;
               legL = -20;
               shinL = 30;
               shinR = 16;
            }
         }
         case GateC8Conductor.TURN -> {
            if (mob.form() == 2) {
               float s = sin(t * 0.7F) * (1 - ramp(t, 20, 23)), hook = hold(t, 22, 27, 31, 38), up = hold(t, 42, 50, 84, 100);
               legL = 34 * s - 30 * hook;
               legR = -34 * s + 20 * hook;
               shinL = 8 + 30 * hook;
               lean = 6 + 34 * hook - 10 * up;
               pole = 2 + 118 * hook;
               armR = -8 - 40 * hook;
               out = 0.8F * hook;
               hipY = -0.16F * hook;
               // the roof goes; he holds out his arms to the night
               armL = -20 * up;
               armLz = 62 * up;
               armRz = -34 * up;
               head = -14 * up;
               tails = 14 + 40 * up;
               scarf = 1 + up;
            } else {
               float k = hold(t, 4, 16, 34, 50);
               armL = -130 * k;
               foreL = -30 * k;
               lean = -6 * k;
               head = -10 * k;
               side = 8 * hold(t, 34, 38, 44, 56);
            }
         }
         default -> {
         }
      }
      if (look0 > 0) {
         armL += -34 * look0;
         foreL += -74 * look0;
         head += 22 * look0;
         look += -14 * look0;
      }
      if (dying > 0) {
         // he looks at his watch once more; it goes; he lets the pole be
         float k = ramp(dying, 0, 0.2F), sink = ramp(dying, 0.35F, 0.75F), l = 1 - ramp(dying, 0.82F, 1);
         root = rootY = 0;
         armL = -42 * k;
         foreL = -82 * k;
         head = 26 * k + 8 * sink;
         look = -14 * k;
         lean = 4 + 14 * sink;
         armR = -8;
         pole = 2 + 14 * sink;
         hipY = -1.25F * sink;
         legL = legR = -84 * sink;
         shinL = shinR = 4 + 100 * sink;
         turn = side = tilt = armLz = armRz = out = poleY = 0;
         punch = false;
         p.size("root", l + 0.02F, l + 0.02F, l + 0.02F);
      }
      p.hide(punch ? "watch" : "punch");
      if (!punch) {
         p.hide("jawU").hide("jawD");
      }
      p.turn("root", root, 0, 0).move("root", 0, rootY, 0).move("hips", 0, hipY, hipZ);
      p.turn("body", lean, turn, side).turn("neck", -lean * 0.35F + head * 0.4F, 0, 0).turn("head", -lean * 0.4F + head * 0.6F, look - turn * 0.5F, tilt);
      p.turn("legL", legL, 0, 0).turn("legR", legR, 0, 0).turn("shinL", shinL, 0, 0).turn("shinR", shinR, 0, 0);
      p.turn("armL", armL - lean, 0, armLz).turn("foreL", foreL, 0, 0).turn("armR", armR - lean, armRy, armRz).turn("foreR", foreR, 0, 0);
      // the pole keeps its own angle whatever the arm does
      float local = pole - armR - foreR, r = (float)Math.toRadians(local);
      p.turn("pole", local - root, poleY, 0).move("pole", 0, out * (float)Math.cos(r), out * sin(r));
      p.turn("lamp", -(pole - 2) * 0.9F + 7 * sin(age * 0.17F), 0, 5 * sin(age * 0.13F)).turn("watch", -(armL + foreL) * 0.95F + 6 * sin(age * 0.15F), 0, 5 * sin(age * 0.19F));
      // the coat goes with the wind of the ride
      for (int d = -1; d <= 1; d += 2) {
         String q = d > 0 ? "L" : "R";
         float flap = sin(wind + d * 0.8F);
         p.turn("tail" + q, tails * 0.8F + 4 * flap - lean * 0.6F, 0, d * 2).turn("tip" + q, tails * 0.6F + 8 * sin(wind - 1.1F + d * 0.8F), 0, 0).turn("skirt" + q, -Math.max(0, -(d > 0 ? legL : legR)) * 0.8F - lean * 0.5F, 0, 0);
      }
      for (int i = 0; i < 5; i++) {
         p.turn("scarf" + i, (i == 0 ? 6 - lean * 0.8F - root : 2) + scarf * 7 * sin(wind * 1.3F - i * 1.1F), scarf * 6 * sin(wind * 0.9F - i * 0.9F), 0);
      }
   }

   /** He has sat down like any passenger, and the cap has come down over the plate. */
   static void sits(DeepArt.Pose p, float clock) {
      p.hide("pole").hide("lamp").hide("punch").hide("jawU").hide("jawD");
      float breath = sin(clock * 0.05F);
      p.move("hips", 0, -1.72F, -0.1F).turn("body", -8 + 1.4F * breath, 0, 0).turn("neck", 14, 0, 0).turn("head", 22 + 2 * breath, 0, 8);
      p.turn("legL", -84, 0, 0).turn("legR", -84, 0, 0).turn("shinL", 78, 0, 0).turn("shinR", 78, 0, 0);
      p.turn("armL", -24, 0, 0).turn("foreL", -44, 0, 0).turn("armR", -26, 0, 0).turn("foreR", -46, 0, 0).turn("watch", 74, 0, 0);
      p.move("cap", 0, -0.12F, 0.16F).turn("cap", 34, 0, 0);
      for (String q : new String[] {"L", "R"}) {
         p.turn("skirt" + q, -70, 0, 0).turn("tail" + q, 62, 0, 0).turn("tip" + q, 10, 0, 0);
      }
      for (int i = 0; i < 5; i++) {
         p.turn("scarf" + i, i == 0 ? -58 : -6, 0, 0);
      }
   }
}
