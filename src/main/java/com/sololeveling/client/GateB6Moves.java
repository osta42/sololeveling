package com.sololeveling.client;

import com.sololeveling.FloorMob;
import com.sololeveling.GateB6Crowd.Burr;
import com.sololeveling.GateB6Crowd.Farrier;
import com.sololeveling.GateB6Crowd.Gadfly;
import com.sololeveling.GateB6Crowd.Hobbler;
import com.sololeveling.GateB6Goad;
import com.sololeveling.GateLord;

/**
 * How those of the Walking Hill move, from what they are doing and for how long. Forward is +z, the right hand at -x. A
 * hanging arm goes forward with a negative first turn; the right one goes out with a negative third, the left with a positive.
 */
final class GateB6Moves {
   private static final float TURN = 6.2832F;

   private GateB6Moves() {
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

   // ================================================================ the Burr

   static void burr(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying) {
      warn(p, "lane", act == Burr.ROLL && t < Burr.WINDS + 1, 1.2F, (float)Burr.LANE * ramp(t, 0, 8));
      warn(p, "snap", act == Burr.SNAP && t < Burr.SNAPS, (float)Burr.REACH * ramp(t, 0, 4), (float)Burr.REACH * ramp(t, 0, 4));
      float bite = 5 + 4 * sin(age * 0.09F), x = 0, y = 0.05F * Math.abs(sin(step * TURN)) * walk, z = 0, tilt = 5 * sin(step * TURN) * walk;
      if (dying > 0) {
         // it opens, and is only a husk
         float k = ramp(dying, 0, 0.5F), flat = 1 - 0.45F * ramp(dying, 0.4F, 1);
         p.turn("top", -78 * k, 0, 0).turn("low", 40 * k, 0, 0).size("body", 1 + 0.2F * k, flat, 1 + 0.2F * k);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            bite = 0;
            y = -0.1F;
            x = 8 + 2 * sin(age * 0.05F);
         }
         case FloorMob.WAKE -> {
            float k = hold(t, 4, 9, 12, 18);
            bite = 55 * k;
            y = -0.1F * (1 - ramp(t, 0, 6)) + 0.45F * hold(t, 5, 9, 10, 15);
            tilt = 14 * sin(t * 0.9F) * (1 - ramp(t, 10, 20));
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 16);
            x = -34 * k;
            bite = 34 * k;
         }
         case Burr.ROLL -> {
            // back, back, and then over and over
            float back = hold(t, 0, 11, Burr.WINDS - 2, Burr.WINDS + 1), run = Math.clamp(t - Burr.WINDS, 0, Burr.ROLLS);
            x = -46 * back + run / Burr.ROLLS * 1080 + (t < Burr.WINDS ? 5 * sin(t * 2.2F) * back : 0);
            y = -0.07F * back + 0.12F * Math.abs(sin(run * 0.9F));
            bite = 0;
            if (t > Burr.WINDS + Burr.ROLLS) {
               x = 0;
               tilt = 16 * sin((t - Burr.WINDS - Burr.ROLLS) * 0.8F) * (1 - ramp(t, Burr.WINDS + Burr.ROLLS, Burr.WINDS + Burr.ROLLS + 10));
            }
         }
         case Burr.SNAP -> {
            float open = hold(t, 0, 7, Burr.SNAPS - 1, Burr.SNAPS + 1), on = hold(t, Burr.SNAPS - 2, Burr.SNAPS, Burr.SNAPS + 3, Burr.SNAPS + 10);
            bite = 82 * open;
            x = -16 * open + 18 * on;
            z = -0.2F * open + 0.55F * on;
         }
         case Burr.DOWN -> {
            float k = ramp(t, 0, 6) * (1 - ramp(t, 37, 44));
            x = 180 * k;
            y = -0.05F * k;
            tilt = 13 * sin(t * 0.7F) * k;
            bite = (24 + 18 * sin(t * 0.9F)) * k;
         }
         default -> {
         }
      }
      p.turn("body", x, 0, tilt).move("body", 0, y, z).turn("top", -bite, 0, 0).turn("low", bite * 0.4F, 0, 0);
   }

   // ================================================================ the Gadfly

   static void gadfly(DeepArt.Pose p, int act, float t, float age, float fast, float dying) {
      warn(p, "lane", act == Gadfly.STAB && t < Gadfly.HUMS + 1, 1.2F, (float)Gadfly.LANE * ramp(t, 0, 8));
      float beat = 1, x = 10 * fast, y = 0.08F * sin(age * 0.16F), z = 5 * sin(age * 0.07F), sting = 34, tail = 10 + 5 * sin(age * 0.12F), legs = 20;
      if (dying > 0) {
         float k = ramp(dying, 0, 0.5F);
         p.turn("body", 0, 40 * k, 176 * k).move("body", 0, -0.28F * k, 0).turn("wingR", 0, 0, -30 * k).turn("wingL", 0, 0, 24 * k).turn("tail", 30 * k, 0, 0);
         for (int i = 0; i < 3; i++) {
            p.turn("legR" + i, 0, 0, 60 * k).turn("legL" + i, 0, 0, -60 * k);
         }
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            // sits in the grass, its wings folded back
            beat = 0;
            x = 0;
            y = -0.2F;
            z = 0;
            legs = 0;
            tail = 6;
            p.turn("wingR", 0, 58, 6).turn("wingL", 0, -58, -6).turn("hindR", 0, 44, 3).turn("hindL", 0, -44, -3);
         }
         case FloorMob.WAKE -> {
            beat = ramp(t, 0, 4);
            y = -0.2F * (1 - ramp(t, 3, 9));
            x = -14 * hold(t, 2, 6, 12, 20);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 9, 16);
            x = -40 * k;
            z = 40 * k * sin(t * 0.8F);
            beat = 1 - 0.7F * k;
         }
         case Gadfly.STAB -> {
            float aim = ramp(t, 0, 10), go = ramp(t, Gadfly.HUMS - 3, Gadfly.HUMS + 1);
            sting = 34 * (1 - aim);
            x = -12 * hold(t, 0, 8, Gadfly.HUMS - 3, Gadfly.HUMS) + 6 * go;
            y = 0.03F * sin(t * 2.4F) * (1 - go);
            z = 3 * sin(t * 2.9F) * (1 - go);
            tail = 10 - 30 * aim;
            legs = 20 + 40 * go;
         }
         case Gadfly.STUCK -> {
            // needle in the ground, the rest of it over its head
            float k = ramp(t, 0, 4) * (1 - ramp(t, 35, 40)), pull = sin(t * 0.9F) * k;
            x = 66 * k + 7 * pull;
            sting = 0;
            y = 0.12F * k;
            z = 8 * sin(t * 1.4F) * k;
            beat = 0.35F + 0.65F * Math.abs(pull);
            tail = -16 * k;
         }
         default -> {
         }
      }
      if (act != FloorMob.SLEEP) {
         float f = 42 * sin(age * 2.6F) * beat, h = 38 * sin(age * 2.6F - 0.9F) * beat;
         p.turn("wingR", 0, 0, -10 + f).turn("wingL", 0, 0, 10 - f).turn("hindR", 0, 0, -8 + h).turn("hindL", 0, 0, 8 - h);
      }
      p.turn("body", x, 0, z).move("body", 0, y, 0).turn("tail", tail, 0, 0).turn("sting", sting, 0, 0).turn("head", 5 * sin(age * 0.11F), 7 * sin(age * 0.08F), 0);
      for (int i = 0; i < 3; i++) {
         p.turn("legR" + i, legs, 0, 0).turn("legL" + i, legs, 0, 0);
      }
   }

   // ================================================================ the Hobbler

   static void hobbler(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean caught) {
      warn(p, "lane", act == Hobbler.HOBBLE && t < Hobbler.THROWS + 1, 1.4F, (float)Hobbler.LANE * ramp(t, 0, 8));
      warn(p, "maulfan", act == Hobbler.MAUL && t < Hobbler.STRIKES, (float)Hobbler.REACH * ramp(t, 0, 5), (float)Hobbler.REACH * ramp(t, 0, 5));
      if (act != Hobbler.HOBBLE || t < Hobbler.THROWS - 1 || t > Hobbler.THROWS + 28 || dying > 0) {
         p.hide("throw");
      }
      // it cannot take a whole stride: short ones, and it rolls from side to side
      float a = sin(step * TURN), lR = -17 * a * walk, lL = 17 * a * walk, roll = 7 * a * walk, up = 0.05F * Math.abs(a) * walk;
      float bx = 6 + 4 * walk + 1.5F * sin(age * 0.06F), by = 0, aR = -34, zR = -10, fR = -58, aL = 10 * a * walk - 8, zL = 14, fL = -22, maul = 66, head = 4, headY = 10 * sin(age * 0.04F) * (1 - walk), hx = 0;
      if (dying > 0) {
         // the straw runs out of it
         float k = ramp(dying, 0, 0.7F);
         p.turn("body", 50 * k, 0, 14 * k).size("body", 1 + 0.15F * k, 1 - 0.45F * k, 1 + 0.15F * k).move("hips", 0, -0.55F * k, 0).turn("legR", -60 * k, 0, -20 * k).turn("legL", -74 * k, 0, 16 * k).turn("head", 40 * k, 0, 20 * k).turn("armR", -20 * k, 0, -30 * k).turn("armL", -30 * k, 0, 40 * k).turn("maul", 60, 0, 0);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            bx = 24 + 2 * sin(age * 0.05F);
            head = 34;
            headY = 0;
            aR = -16;
            fR = -14;
            maul = 26;
            aL = -20;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 3, 14);
            bx = mix(6, 24, k) - 14 * hold(t, 10, 14, 17, 24);
            head = 34 * k - 10 * hold(t, 10, 14, 17, 24);
            aR = mix(-34, -16, k);
            fR = mix(-58, -14, k);
            maul = mix(66, 26, k);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bx = -20 * k;
            head = -22 * k;
            aL = -30 * k;
            zL = 14 + 50 * k;
         }
         case Hobbler.MAUL -> {
            // round behind it, and flat across
            float back = hold(t, 0, 11, Hobbler.STRIKES - 4, Hobbler.STRIKES), on = hold(t, Hobbler.STRIKES - 4, Hobbler.STRIKES + 1, Hobbler.STRIKES + 7, Hobbler.STRIKES + 18);
            by = -66 * back + 62 * on;
            bx = 2 + 14 * on;
            aR = mix(-34, -70, Math.max(back, on));
            zR = -10 - 46 * back + 22 * on;
            fR = mix(-58, -12, Math.max(back, on));
            maul = mix(66, 72 - bx, Math.max(back, on));
            aL = -50 * Math.max(back, on);
            lL = -18 * on;
         }
         case Hobbler.HOBBLE -> {
            float whirl = hold(t, 0, 5, Hobbler.THROWS - 5, Hobbler.THROWS - 1), out = hold(t, Hobbler.THROWS - 4, Hobbler.THROWS, Hobbler.THROWS + 22, Hobbler.THROWS + 30);
            bx = 6 + 20 * out - 8 * whirl;
            by = 24 * whirl - 26 * out;
            aL = -8 - 64 * out - 30 * whirl;
            zL = 14 + 46 * whirl + 14 * sin(t * 1.1F) * whirl;
            fL = -22 + 14 * out;
            if (t >= Hobbler.THROWS - 1) {
               float far = (float)Hobbler.LANE * ramp(t, Hobbler.THROWS - 1, Hobbler.THROWS + 3) * (1 - ramp(t, Hobbler.THROWS + (caught ? 24 : 8), Hobbler.THROWS + 28));
               p.size("throw", 1, 1, Math.max(0.05F, far));
            }
         }
         case Hobbler.DOWN -> {
            // tripped by its own chain
            float k = ramp(t, 0, 7) * (1 - ramp(t, 42, 50));
            hx = 74 * k;
            up = -0.62F * k;
            bx = 6 + 8 * sin(t * 0.3F) * k;
            lR = 14 * k;
            lL = 9 * k;
            aL = -96 * k;
            zL = 30;
            head = -34 * k;
            headY = 20 * sin(t * 0.4F) * k;
         }
         default -> {
         }
      }
      p.turn("hips", hx, 0, roll).move("hips", 0, up, 0).turn("legR", lR, 0, 0).turn("legL", lL, 0, 0).turn("hobble", 8 * a * walk, 0, 0);
      p.turn("body", bx, by, -roll * 0.6F).turn("head", head, headY, 0).turn("armR", aR, 0, zR).turn("foreR", fR, 0, 0).turn("maul", maul, 0, 0).turn("armL", aL, 0, zL).turn("foreL", fL, 0, 0);
   }

   // ================================================================ the Farrier

   static void farrier(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, boolean holding) {
      warn(p, "lane", act == Farrier.TONGS && t < Farrier.SHUTS + 1, 1.4F, (float)Farrier.LANE * ramp(t, 0, 7));
      warn(p, "blow", act == Farrier.HAMMER && t < Farrier.STRIKES, (float)Farrier.REACH * ramp(t, 0, 5), (float)Farrier.REACH * ramp(t, 0, 5));
      warn(p, "nailfan", act == Farrier.NAILS && t < Farrier.THROWS, (float)Farrier.FAN * ramp(t, 0, 9), (float)Farrier.FAN * ramp(t, 0, 9));
      float a = sin(step * TURN), lR = -25 * a * walk, lL = 25 * a * walk, sR = 6 + 24 * Math.max(0, a) * walk, sL = 6 + 24 * Math.max(0, -a) * walk, up = 0.05F * Math.abs(a) * walk;
      float bx = 6 + 5 * walk + 1.2F * sin(age * 0.05F), by = 5 * a * walk, aR = -16 + 10 * a * walk, zR = -12, fR = -52, hammer = 44, aL = -20 - 10 * a * walk, zL = 12, fL = -46, tongs = 48, jaw = 4, head = -4, headY = 10 * sin(age * 0.035F) * (1 - walk);
      if (dying > 0) {
         // down on its knees, then on its anvil
         float k = ramp(dying, 0, 0.35F), down = ramp(dying, 0.4F, 0.85F);
         p.move("hips", 0, -0.85F * k - 0.35F * down, 0.4F * down).turn("hips", 70 * down, 0, 0).turn("legR", -30 * k, 0, 0).turn("legL", -30 * k, 0, 0).turn("shinR", 96 * k, 0, 0).turn("shinL", 96 * k, 0, 0).turn("body", 14 * k, 0, 0).turn("head", 26 * k, 0, 0).turn("armR", -10, 0, -30 * k).turn("armL", -10, 0, 34 * k).turn("hammer", 60, 0, 0).turn("tongs", 60, 0, 0);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            bx = 20 + 1.5F * sin(age * 0.05F);
            head = 26;
            headY = 0;
            aR = -30;
            fR = -24;
            hammer = 60;
         }
         case FloorMob.WAKE -> {
            float k = 1 - ramp(t, 4, 16), ring = hold(t, 14, 18, 20, 26);
            bx = mix(6, 20, k) - 8 * ring;
            head = 26 * k - 10 * ring;
            aR = mix(-16, -30, k) - 60 * ring;
            fR = mix(-52, -24, k);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bx = -14 * k;
            head = -16 * k;
            zR = -12 - 34 * k;
            zL = 12 + 34 * k;
         }
         case Farrier.HAMMER -> {
            float back = hold(t, 0, 10, Farrier.STRIKES - 4, Farrier.STRIKES), on = hold(t, Farrier.STRIKES - 4, Farrier.STRIKES + 1, Farrier.STRIKES + 7, Farrier.STRIKES + 17);
            by = -46 * back + 44 * on;
            bx = -4 * back + 20 * on;
            aR = -16 - 116 * back - 46 * on;
            zR = -12 - 24 * back + 14 * on;
            fR = -52 + 40 * on - 10 * back;
            hammer = 44 + 40 * back + 26 * on;
            lL = -20 * on;
         }
         case Farrier.NAILS -> {
            float reach = hold(t, 0, 5, 14, 18), out = hold(t, Farrier.THROWS - 4, Farrier.THROWS, Farrier.THROWS + 5, Farrier.THROWS + 18);
            aL = -20 - 150 * reach - 50 * out + 10 * sin(t * 1.2F) * reach;
            fL = -46 - 50 * reach + 40 * out;
            zL = 12 - 14 * reach + 26 * out;
            by = 26 * reach - 34 * out;
            bx = -4 * reach + 16 * out;
            tongs = 20;
         }
         case Farrier.STAMP -> {
            float lift = hold(t, 0, 12, Farrier.STAMPS - 4, Farrier.STAMPS), on = hold(t, Farrier.STAMPS - 3, Farrier.STAMPS, Farrier.STAMPS + 6, Farrier.STAMPS + 16);
            lR = -82 * lift;
            sR = 6 + 70 * lift;
            bx = -12 * lift + 16 * on;
            up = 0.12F * lift - 0.16F * on;
            zR = -12 - 26 * lift;
            zL = 12 + 26 * lift;
         }
         case Farrier.TONGS -> {
            float open = hold(t, 0, 8, Farrier.SHUTS - 2, Farrier.SHUTS), on = ramp(t, Farrier.SHUTS - 4, Farrier.SHUTS + 1) * (1 - ramp(t, Farrier.SHUTS + Farrier.HOLDS + 2, Farrier.SHUTS + Farrier.HOLDS + 13));
            jaw = 4 + 30 * open - (holding ? -6 : 3) * on;
            aL = -20 - 34 * open - 58 * on;
            fL = -46 + 38 * on;
            bx = 6 - 10 * open + 8 * on;
            by = 20 * open - 16 * on;
            tongs = mix(48, 82 - bx - 8, Math.max(on, open)) + (holding ? -16 * sin(t * 0.35F) : 0);
            lL = -16 * on;
         }
         case Farrier.DOWN -> {
            float k = ramp(t, 0, 7) * (1 - ramp(t, 32, 40));
            up = -0.75F * k;
            lR = -34 * k;
            lL = -76 * k;
            sR = 96 * k + 6;
            sL = 80 * k + 6;
            bx = 6 + 22 * k + 4 * sin(t * 0.2F) * k;
            head = 24 * k;
            headY = 18 * sin(t * 0.45F) * k;
         }
         default -> {
         }
      }
      p.move("hips", 0, up, 0).turn("legR", lR, 0, 0).turn("legL", lL, 0, 0).turn("shinR", sR, 0, 0).turn("shinL", sL, 0, 0).turn("apron", -Math.max(4, Math.max(-lR, -lL) * 0.7F), 0, 0);
      p.turn("body", bx, by, 0).turn("head", head, headY, 0).turn("armR", aR, 0, zR).turn("foreR", fR, 0, 0).turn("hammer", hammer, 0, 0).turn("armL", aL, 0, zL).turn("foreL", fL, 0, 0).turn("tongs", tongs, 0, 0).turn("jawA", 0, jaw, 0).turn("jawB", 0, -jaw, 0);
   }

   // ================================================================ the Goad

   private static final float[] LASHED = {50, -10, -28, -34, -20, 16, 24, 20}, ASIDE = {0, 14, 20, 20, -24, -30, -20, 0};

   static void goad(DeepArt.Pose p, int act, float t, float age, float walk, float step, float dying, int lasts, boolean loose, boolean single, boolean caught) {
      // ---- what he shows on the ground
      boolean storm = act == GateB6Goad.STORM, bursts = act == GateB6Goad.FLINCH && t < GateB6Goad.GOES;
      int turn = storm ? (int)(Math.max(0, t - 1) / GateB6Goad.EACH) : 0;
      float into = storm ? Math.max(0, t - 1) % GateB6Goad.EACH : t;
      boolean strips = bursts || storm && turn < 3;
      int ways = GateB6Goad.ways(loose, single, storm);
      for (int i = 0; i < 7; i++) {
         if (strips && i < ways && dying == 0) {
            warn(p, "s" + i, true, 1.6F, (float)(single ? GateB6Goad.FAR : GateB6Goad.STRIPS) * ramp(into, 0, 12));
            p.turn("s" + i, 0, (float)-GateB6Goad.way(i, loose, single, storm ? turn : -1), 0);
         } else {
            p.hide("s" + i);
         }
      }
      float lane = 0, wide = 1.4F;
      if (act == GateB6Goad.PRICK && t < GateB6Goad.TWO + 1) {
         lane = (float)GateB6Goad.LONG * (t < GateB6Goad.ONE + 1 ? ramp(t, 0, 8) : ramp(t, GateB6Goad.ONE + 1, GateB6Goad.ONE + 7));
      } else if (act == GateB6Goad.REIN && t < GateB6Goad.REINS + 1) {
         lane = (float)GateB6Goad.REIN_LANE * ramp(t, 0, 9);
         wide = 1.2F;
      } else if (act == GateB6Goad.CHARGE && t < GateB6Goad.RUNS + 1) {
         lane = (float)GateB6Goad.CHARGE_LANE * ramp(t, 0, 11);
         wide = 2.2F;
      }
      warn(p, "lane", lane > 0 && dying == 0, wide, lane);
      warn(p, "lashfan", act == GateB6Goad.LASH && t < GateB6Goad.LASHES && dying == 0, (float)GateB6Goad.REACH * ramp(t, 0, 6), (float)GateB6Goad.REACH * ramp(t, 0, 6));
      int rings = GateB6Goad.REINS + GateB6Goad.PULLS;
      warn(p, "ring", act == GateB6Goad.REIN && caught && t > rings && t < rings + GateB6Goad.STAMPS, (float)GateB6Goad.STAMP, (float)GateB6Goad.STAMP);
      float cast = act != GateB6Goad.REIN || dying > 0 ? 0 : 12.2F * ramp(t, GateB6Goad.REINS - 1, GateB6Goad.REINS + 2) * (1 - ramp(t, GateB6Goad.REINS + 4, GateB6Goad.REINS + 14));
      if (cast < 0.1F) {
         p.hide("line").hide("loop");
      } else {
         p.size("line", 1, 1, cast).move("loop", 0, 0, cast);
         for (int i = 0; i < 8; i++) {
            p.hide("lash" + i);
         }
      }

      // ---- how he stands: grown in, or on his own six
      float slow = sin(age * 0.045F), breath = sin(age * 0.08F), in = loose ? 0 : act == GateLord.TURN ? 1 - ramp(t, 40, 50) : 1, up = -0.34F * in;
      if (in <= 0) {
         p.hide("clods");
      } else {
         float k = act == GateLord.TURN ? 1 + 0.35F * ramp(t, 8, 40) : 1;
         p.size("clods", k, in * k, k);
      }
      float quick = act == GateB6Goad.CHARGE && t > GateB6Goad.RUNS - 2 ? 1 : walk, pace = act == GateB6Goad.CHARGE ? t * 0.11F : step;
      float[] raise = new float[6], sweep = new float[6], shin = new float[6];
      for (int i = 0; i < 6; i++) {
         float phase = pace * TURN + (i % 2) * TURN / 2;
         raise[i] = 20 * Math.max(0, (float)Math.cos(phase)) * quick;
         sweep[i] = 17 * sin(phase) * quick * (i < 3 ? -1 : 1);
         shin[i] = -8 * Math.max(0, (float)Math.cos(phase)) * quick;
      }

      // ---- and what he does. The goad and the lash are told how they lie in the world; the hands make up the rest.
      float hx = 0, hy = 0, bx = 9 + 6 * walk + breath, by = -8 + 3 * slow, bz = 0, head = 6, headY = -12 + 5 * slow, aR = -62, zR = -16, fR = -34, goad = -54 + 3 * breath, slide = 0, aL = -34, zL = 30, fL = -52, whip = 0, whipY = 0, flat = 0, tails = 6 * walk;
      if (dying > 0) {
         // the leather comes down with nobody in it, and the roots dry up
         float k = ramp(dying, 0, 0.35F), down = ramp(dying, 0.25F, 0.75F);
         for (int i = 0; i < 6; i++) {
            root(p, i, 30 * k - 44 * down, 0, 20 * down);
         }
         p.move("hips", 0, 0.3F * k - 1.75F * down, 0).turn("body", -14 * k + 52 * down, 0, 12 * down).size("body", 1 + 0.12F * down, 1 - 0.4F * down, 1 - 0.3F * down).turn("head", -26 * k + 60 * down, 0, 0).turn("yoke", 0, 0, 14 * down);
         p.turn("armR", -100 * k + 60 * down, 0, -50 * k + 10 * down).turn("armL", -100 * k + 60 * down, 0, 50 * k - 10 * down).turn("goad", 60, 0, 0);
         for (int i = 0; i < 8; i++) {
            p.turn("lash" + i, i == 0 ? 60 : 4, 0, 0);
         }
         p.hide("clods");
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> up -= 5.4F;
         case FloorMob.WAKE -> {
            // out of the neck, like something that has been listening
            float k = ramp(t, 2, 26), tall = hold(t, 24, 31, 34, 44);
            up -= 5.0F * (1 - k);
            hy = 30 * (1 - k);
            bx = 40 * (1 - k) + 9 - 18 * tall;
            head = 40 * (1 - k) + 6 - 20 * tall;
            aR = mix(-20, -62, k) - 60 * tall;
            aL = mix(-10, -34, k) - 40 * tall;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 4, 10, 16);
            bx = 9 - 30 * k;
            head = 6 - 22 * k;
            zR = -16 - 30 * k;
            zL = 30 + 30 * k;
         }
         case GateLord.TURN -> {
            // each root by itself, with a jerk
            float strain = hold(t, 2, 10, 42, 50), free = hold(t, 44, 49, 54, 60);
            for (int i = 0; i < 6; i++) {
               raise[i] = 34 * hold(t, 8 + i * 6, 12 + i * 6, 15 + i * 6, 20 + i * 6);
               shin[i] = -16 * hold(t, 8 + i * 6, 12 + i * 6, 15 + i * 6, 20 + i * 6);
            }
            bx = 9 + 26 * strain + 5 * sin(t * 1.1F) * strain - 34 * free;
            bz = 7 * sin(t * 0.52F) * strain;
            head = 6 + 14 * strain - 30 * free;
            aR = -62 + 10 * strain - 60 * free;
            aL = -34 - 90 * free;
            zR = -16 - 22 * free;
            zL = 30 + 22 * free;
            goad = mix(-54, 20, strain) - 20 * free;
            up += 0.28F * free;
         }
         case GateB6Goad.PRICK -> {
            boolean two = t > GateB6Goad.ONE + 3;
            float at = two ? GateB6Goad.TWO : GateB6Goad.ONE, back = two ? hold(t, GateB6Goad.ONE + 3, GateB6Goad.TWO - 5, GateB6Goad.TWO - 3, GateB6Goad.TWO) : hold(t, 0, 9, GateB6Goad.ONE - 3, GateB6Goad.ONE), on = hold(t, at - 3, at, at + (two ? 7 : 2), at + (two ? 19 : 6)), any = two ? 1 - ramp(t, at + 8, at + 20) : ramp(t, 0, 7);
            goad = mix(-54, 6, any);
            aR = mix(-62, -34, any) + 58 * back - 24 * on;
            fR = mix(-34, -44, any) - 50 * back + 32 * on;
            slide = -1.0F * back + 3.0F * on;
            by = -8 - 34 * back + 38 * on;
            bx = 9 + 14 * on;
            aL = -34 - 24 * back + 30 * on;
            zR = -10;
         }
         case GateB6Goad.LASH -> {
            float back = hold(t, 0, 12, GateB6Goad.LASHES - 4, GateB6Goad.LASHES - 1), on = hold(t, GateB6Goad.LASHES - 4, GateB6Goad.LASHES + 3, GateB6Goad.LASHES + 9, GateB6Goad.LASHES + 19);
            flat = Math.max(back, on);
            by = -8 + 58 * back - 62 * on;
            bx = 9 + 8 * on;
            aL = mix(-34, -72, flat);
            zL = 30 + 40 * back - 30 * on;
            fL = mix(-52, -12, flat);
            // laid out behind him, then round in one stroke
            whipY = 11 * back - 9 * on * (1 - ramp(t, GateB6Goad.LASHES, GateB6Goad.LASHES + 8));
         }
         case GateB6Goad.FLINCH, GateB6Goad.STORM -> {
            float top, drive;
            if (storm) {
               top = turn < 3 ? hold(into, 4, 18, GateB6Goad.EACH - 5, GateB6Goad.EACH - 1) : 0;
               drive = turn == 0 && into < 20 ? 0 : 1 - top;
            } else {
               top = hold(t, 0, 14, GateB6Goad.GOES - 4, GateB6Goad.GOES);
               drive = ramp(t, GateB6Goad.GOES - 4, GateB6Goad.GOES);
            }
            float any = Math.max(top, drive);
            // point down, in both hands
            goad = mix(-54, 88, any);
            aR = mix(-62, -152, top) * (1 - drive) - 62 * drive;
            aL = mix(-34, -148, top) * (1 - drive) - 60 * drive;
            fR = mix(-34, -26, any);
            fL = mix(-52, -30, any);
            zR = mix(-16, 20, any);
            zL = mix(30, -22, any);
            bx = 9 - 22 * top + 24 * drive;
            by = -8 * (1 - any);
            head = 6 - 16 * top + 10 * drive;
            slide = 0.9F * drive;
            up += 0.24F * top - 0.12F * drive;
         }
         case GateB6Goad.HAUL -> {
            // all his weight on the reins, one side and then the other
            float k = ramp(t, 0, 12) * (1 - ramp(t, 66, GateB6Goad.HAULS)), pull = sin(t * 0.16F) * k;
            bx = 9 - 34 * k - 5 * Math.abs(pull);
            by = -8 + 26 * pull;
            bz = 8 * pull;
            aR = mix(-62, -74, k) + 18 * pull;
            aL = mix(-34, -74, k) - 18 * pull;
            fR = mix(-34, -56, k);
            fL = mix(-52, -56, k);
            zR = -16 + 8 * k;
            zL = 30 - 22 * k;
            head = 6 + 14 * k;
         }
         case GateB6Goad.REIN -> {
            float whirl = hold(t, 0, 5, GateB6Goad.REINS - 4, GateB6Goad.REINS), out = hold(t, GateB6Goad.REINS - 3, GateB6Goad.REINS + 1, GateB6Goad.REINS + 4, GateB6Goad.REINS + 12);
            aL = -34 - 122 * whirl - 52 * out;
            zL = 30 - 18 * whirl - 16 * out;
            fL = -52 + 30 * whirl + 46 * out;
            by = -8 + 20 * whirl - 26 * out;
            bx = 9 - 6 * whirl + 12 * out;
            flat = whirl;
            whipY = 6 * whirl;
            p.turn("handL", 0, t * 46 * whirl, 0);
            if (caught && t > rings) {
               float lift = hold(t, rings, rings + 9, rings + GateB6Goad.STAMPS - 3, rings + GateB6Goad.STAMPS), on = hold(t, rings + GateB6Goad.STAMPS - 3, rings + GateB6Goad.STAMPS, rings + GateB6Goad.STAMPS + 6, rings + GateB6Goad.STAMPS + 16);
               goad = mix(-54, -90, Math.max(lift, on));
               aR = -62 - 60 * lift + 8 * on;
               slide = 0.6F * lift - 0.6F * on;
               bx = 9 - 10 * lift + 14 * on;
               up += 0.2F * lift;
            }
         }
         case GateB6Goad.CHARGE -> {
            float low = ramp(t, 0, 14), go = ramp(t, GateB6Goad.RUNS - 3, GateB6Goad.RUNS + 1);
            bx = 9 + 10 * low + 18 * go;
            goad = mix(-54, 2, low);
            aR = mix(-62, 16, low) - 34 * go;
            fR = mix(-34, -86, low) + 34 * go;
            zR = -16 + 4 * low;
            slide = -0.8F * low + 2.0F * go;
            by = -8 - 18 * low + 26 * go;
            up += -0.22F * low;
            tails = 12 + 28 * go;
            head = 6 - 14 * low - 10 * go;
            if (t < GateB6Goad.RUNS) {
               for (int i = 0; i < 6; i++) {
                  raise[i] = 15 * Math.max(0, sin(t * 0.7F + i * 2)) * low;
               }
            }
         }
         case GateB6Goad.DRIVE -> {
            float top = hold(t, 0, 22, GateB6Goad.DRIVES - 5, GateB6Goad.DRIVES), on = hold(t, GateB6Goad.DRIVES - 4, GateB6Goad.DRIVES, GateB6Goad.DRIVES + 6, GateB6Goad.DRIVES + 16);
            aR = -62 - 96 * top + 14 * on;
            aL = -34 - 116 * top - 10 * on;
            zR = -16 - 20 * top;
            zL = 30 + 6 * top;
            goad = mix(-54, -90, Math.max(top, on));
            slide = 0.8F * top - 0.8F * on;
            bx = 9 - 22 * top + 24 * on;
            head = 6 - 20 * top + 14 * on;
            up += 0.3F * top - 0.14F * on;
         }
         case GateB6Goad.GRASPED -> {
            // whatever he is, he is not used to being carried
            float k = ramp(t, 0, 8), kick = sin(t * 0.8F) * k;
            for (int i = 0; i < 6; i++) {
               raise[i] = (-26 + 22 * sin(t * 0.7F + i * 1.7F)) * k;
               sweep[i] = 14 * sin(t * 0.5F + i) * k;
            }
            bx = 4 + 12 * kick;
            bz = 10 * sin(t * 0.55F) * k;
            aR = -62 - 80 * k + 26 * kick;
            aL = -34 - 100 * k - 26 * kick;
            zR = -16 - 30 * k;
            zL = 30 + 16 * k;
            goad = -54 + 40 * sin(t * 0.4F) * k;
            head = 6 - 26 * k + 10 * kick;
            up += 0.3F * k;
         }
         case GateB6Goad.SPENT -> {
            float end = lasts, k = ramp(t, 0, 5) * (1 - ramp(t, end - 9, end)), tug = Math.abs(sin(t * 0.23F)) * k;
            if (lasts == 44 || lasts == 70) {
               // his goad has gone in, into the giant or into a tree, and does not come out again
               boolean tree = lasts == 70;
               goad = mix(tree ? 2 : 88, -54, 1 - k);
               aR = mix(-62, tree ? -54 : -62, k);
               aL = mix(-34, tree ? -62 : -60, k);
               fR = mix(-34, -18 - 26 * tug, k);
               fL = mix(-52, -24 - 26 * tug, k);
               zR = mix(-16, tree ? 6 : 20, k);
               zL = mix(30, -22, k);
               slide = (tree ? 1.2F : 0.9F) * k - 0.3F * tug;
               bx = 9 + (tree ? 6 : 24) * k - 26 * tug;
               head = 6 + 12 * k;
            } else {
               bx = 9 + 30 * k + 4 * sin(t * 0.2F) * k;
               bz = 6 * sin(t * 0.13F) * k;
               head = 6 + 24 * k;
               aR = -62 + 44 * k;
               aL = -34 + 26 * k;
               fR = -34 + 14 * k;
               zR = -16 - 8 * k;
               goad = mix(-54, 30, k);
               up -= 0.3F * k;
            }
         }
         default -> {
         }
      }
      for (int i = 0; i < 6; i++) {
         root(p, i, raise[i] + (float)Math.toDegrees(up - (-0.34F * in)) * (up < -2 ? 0 : -0.55F), sweep[i], shin[i]);
      }
      p.move("hips", 0, up, 0).turn("hips", hx, hy, 0).turn("body", bx, by, bz).turn("yoke", -2 * breath, 0, 2 * slow).turn("head", head - bx * 0.4F, headY - by * 0.6F, 0).turn("plume", -10 - 14 * walk + 6 * breath, 0, 4 * slow);
      p.turn("armR", aR, 0, zR).turn("foreR", fR, 0, 0).turn("armL", aL, 0, zL).turn("foreL", fL, 0, 0);
      // the hands make up the difference to how they are to lie
      float headed = act == GateB6Goad.CHARGE || act == GateB6Goad.PRICK ? 7 : by * 0.5F;
      GateB6Art.turn(p, "goad", lies(goad, headed, hx, hy, bx, by, bz, aR, zR, fR));
      p.move("goad", 0, 0, slide).turn("bell", -goad + 12 * sin(age * 0.3F) * (0.2F + walk), 0, 0);
      for (int i = 0; i < 9; i++) {
         p.turn("tail" + i, -tails * 0.4F + 2 * sin(age * 0.07F + i), 0, 0);
      }
      // the long rein: heaped before him, unless he uses it
      double[] held = lies(0, by, hx, hy, bx, by, bz, aL, zL, fL);
      if (flat > 0) {
         p.turn("lash0", (float)Math.toDegrees(held[0]) * flat, (float)Math.toDegrees(held[1]) * flat, (float)Math.toDegrees(held[2]) * flat);
      }
      for (int i = 0; i < 8; i++) {
         float rest = (i == 0 ? LASHED[0] + (bx - 9) * 0 : LASHED[i]) + 2 * sin(age * 0.06F + i), use = i == 0 ? 0 : 1;
         p.turn("lash" + i, mix(rest, use, flat), mix(ASIDE[i] * 0.6F, whipY, flat), 0);
      }
   }

   /** How a thing must be turned in his hand to lie at this pitch and heading, whatever his arm does. */
   private static double[] lies(float pitch, float heading, float hx, float hy, float bx, float by, float bz, float arm, float out, float fore) {
      double[][] on = GateB6Art.times(turned(hx, hy, 0), GateB6Art.times(turned(bx, by, bz), GateB6Art.times(turned(arm, 0, out), turned(fore, 0, 0))));
      return GateB6Art.angles(GateB6Art.times(GateB6Art.flipped(on), turned(pitch, heading, 0)));
   }

   private static double[][] turned(float x, float y, float z) {
      return GateB6Art.turned(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
   }

   /** One of his six roots: lifted by its far end, swept round him, bent at its knee. In degrees. */
   private static void root(DeepArt.Pose p, int i, float raise, float sweep, float shin) {
      double a = Math.PI * 2 * (i + 0.5) / 6, c = Math.cos(a), s = Math.sin(a);
      p.turn("root" + i, (float)(-s * raise), sweep, (float)(c * raise)).turn("shin" + i, (float)(-s * shin), 0, (float)(c * shin));
   }
}
