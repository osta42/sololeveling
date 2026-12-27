package com.sololeveling.client;

import static com.sololeveling.client.FloorArt.hold;
import static com.sololeveling.client.FloorArt.ramp;
import static com.sololeveling.client.FloorArt.sin;

import com.sololeveling.FloorMob;
import com.sololeveling.GateE7Beast;
import com.sololeveling.GateE7Blot;
import com.sololeveling.GateE7Shapes;
import com.sololeveling.GateLord;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Every stance of what is drawn on the Blank Page, and of the Blot. */
final class GateE7Moves {
   private static final float RAD = (float)(Math.PI / 180.0), TURN = 6.2832F;

   private GateE7Moves() {
   }

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   /** Shows a beast as it is drawn, or as wet ink. */
   static void kind(DeepArt.Pose p, String[] bones, boolean dry) {
      for (String bone : bones) {
         p.hide(bone + (dry ? "W" : "D"));
      }
   }

   /** Flat on the page, on its side, and up from there. {@code k} 1 is flat, {@code half} is half its height. */
   private static void flat(DeepArt.Pose p, float k, float half) {
      p.move("body", 0, -half * k, 0).turn("body", 0, 0, 90 * k).size("body", 1 - 0.93F * k, 1, 1);
   }

   // ================================================================ the Scrawl

   static void scrawl(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      float a = sin(step * TURN), b = Mth.cos(step * TURN), breath = sin(clock * 0.14F);
      if (dying > 0) {
         melts(p, dying, 0.8F);
         p.turn("head", -30 * dying, 0, 0).turn("tail", 40 * dying, 0, 0);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 14), shake = act == FloorMob.WAKE ? hold(t, 13, 15, 19, 24) : 0;
         flat(p, k, 0.76F);
         gallop(p, k, 0.7F, 0.7F);
         p.turn("body", 0, 0, 12 * shake * sin(t * 2.1F)).turn("head", 16 * shake, 0, 14 * shake * sin(t * 2.1F + 1));
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 5) : 1 - ramp(t, 0, 4);
      // its line never keeps still
      p.turn("tail", 10 * sin(clock * 0.21F), 26 * sin(clock * 0.33F), 0).turn("jaw", idle * (6 + 5 * breath), 0, 0);
      p.move("body", 0, idle * 0.16F * walk * Math.abs(b), 0).turn("body", idle * 9 * walk * a, 0, 0).turn("head", idle * (-7 * walk * a + 3 * breath), idle * (1 - walk) * 18 * sin(clock * 0.04F), 0);
      gallop(p, idle * walk, a, b);
      if (act == GateE7Beast.Scrawl.POUNCE) {
         float low = hold(t, 0, 8, 12, 15), air = hold(t, 13, 16, 23, 28), lands = hold(t, 24, 28, 30, 40);
         p.move("body", 0, -0.26F * low - 0.16F * lands, -0.2F * low).turn("body", -7 * low - 14 * hold(t, 13, 15, 17, 22) + 16 * hold(t, 20, 25, 27, 34), 0, 0).turn("head", 14 * low - 12 * air, 0, 0).turn("jaw", 34 * air, 0, 0);
         for (String side : new String[]{"L", "R"}) {
            p.turn("legF" + side, -34 * low - 68 * air - 20 * lands, 0, 0).turn("shinF" + side, 52 * low + 20 * air + 30 * lands, 0, 0).turn("legH" + side, 30 * low + 62 * air - 20 * lands, 0, 0).turn("shinH" + side, -46 * low - 12 * air + 30 * lands, 0, 0);
         }
         p.turn("tail", 30 * low - 46 * air, 0, 0);
      } else if (act == GateE7Beast.Scrawl.SNAP) {
         float back = hold(t, 0, 6, 7, 10), one = hold(t, 8, 10, 12, 15), two = hold(t, 15, 17, 19, 27);
         p.move("body", 0, 0, -0.18F * back + 0.22F * (one + two)).turn("head", 16 * back - 10 * (one + two), 22 * one - 22 * two, 14 * one - 14 * two).turn("jaw", 36 * hold(t, 4, 8, 9, 11) + 36 * hold(t, 12, 15, 16, 18), 0, 0);
         p.turn("legFL", -16 * (one + two), 0, 0).turn("legFR", -16 * (one + two), 0, 0);
      } else {
         common(p, act, t, 34);
      }
   }

   private static void gallop(DeepArt.Pose p, float k, float a, float b) {
      p.turn("legFL", -46 * k * a, 0, 0).turn("legFR", -40 * k * b, 0, 0).turn("legHL", 44 * k * b, 0, 0).turn("legHR", 40 * k * a, 0, 0);
      p.turn("shinFL", 26 * k * (1 + b), 0, 0).turn("shinFR", 26 * k * (1 - a), 0, 0).turn("shinHL", -24 * k * (1 + a), 0, 0).turn("shinHR", -24 * k * (1 - b), 0, 0);
   }

   /** Drinking and reeling: the same for all three. */
   private static void common(DeepArt.Pose p, int act, float t, float down) {
      if (act == GateE7Beast.DRINKS) {
         float k = hold(t, 0, 5, 22, 29);
         p.turn("head", down * k + 6 * k * sin(t * 0.9F), 0, 0).turn("body", 10 * k, 0, 0);
      } else if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 10, 15);
         p.turn("body", -14 * k, 0, 12 * k).turn("head", -22 * k, 20 * k, 0);
      }
   }

   /** Killed, it runs back into the page. */
   private static void melts(DeepArt.Pose p, float dying, float half) {
      float k = ramp(dying, 0, 0.7F);
      p.move("body", 0, -half * k, 0).turn("body", 0, 0, 14 * k).size("body", 1 + 0.5F * k, 1 - 0.95F * k, 1 + 0.4F * k);
   }

   // ================================================================ the Crosshatch

   static void crosshatch(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      float a = sin(step * TURN), b = Mth.cos(step * TURN), breath = sin(clock * 0.08F);
      if (dying > 0) {
         melts(p, dying, 0.72F);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 15), shake = act == FloorMob.WAKE ? hold(t, 14, 16, 20, 24) : 0;
         flat(p, k, 0.7F);
         p.turn("body", 0, 0, 7 * shake * sin(t * 1.7F)).turn("head", 14 * shake, 0, 0).turn("legFL", -30 * k, 0, 0).turn("legFR", 16 * k, 0, 0).turn("legHL", 28 * k, 0, 0).turn("legHR", -14 * k, 0, 0);
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
      p.turn("tail", 0, 20 * sin(clock * 0.2F), 0).size("body", 1, 1 + 0.012F * breath, 1);
      p.move("body", 0, idle * 0.06F * walk * Math.abs(b), 0).turn("body", idle * 3 * walk * b, 0, idle * 4 * walk * a).turn("head", idle * (5 * breath + 6 * walk), idle * (1 - walk) * 14 * sin(clock * 0.03F), 0);
      p.turn("legFL", idle * -32 * walk * a, 0, 0).turn("legHR", idle * -32 * walk * a, 0, 0).turn("legFR", idle * 32 * walk * a, 0, 0).turn("legHL", idle * 32 * walk * a, 0, 0);
      if (act == GateE7Beast.Crosshatch.CHARGE) {
         float low = hold(t, 0, 5, 18, 22), runs = hold(t, 19, 22, 41, 48), paw = low * Math.max(0, sin(t * 0.75F)), brakes = hold(t, 42, 47, 50, 62), q = t * 0.95F;
         p.move("body", 0, -0.06F * low + 0.1F * runs * Math.abs(sin(q)), -0.22F * low - 0.1F * brakes).turn("body", 7 * low + 7 * runs * sin(q) - 9 * brakes, 0, 0).turn("head", 26 * low + 22 * runs - 16 * brakes, 0, 0);
         p.turn("legFR", -40 * paw + 20 * low, 0, 0);
         p.turn("legFL", -52 * runs * sin(q) - 26 * brakes, 0, 0).turn("legFR", -52 * runs * sin(q + 0.6F) - 26 * brakes, 0, 0).turn("legHL", 52 * runs * sin(q + 0.3F) - 20 * brakes, 0, 0).turn("legHR", 52 * runs * sin(q + 0.9F) - 20 * brakes, 0, 0);
      } else if (act == GateE7Beast.Crosshatch.HOOK) {
         float back = hold(t, 0, 9, 11, 14), up = hold(t, 11, 14, 18, 30);
         p.move("body", 0, -0.08F * back, -0.16F * back + 0.24F * up).turn("body", 7 * back - 13 * up, -10 * back + 14 * up, 0).turn("head", 34 * back - 40 * up, -16 * back + 26 * up, 14 * up);
         p.turn("legFL", -30 * up, 0, 0).turn("legFR", -20 * up, 0, 0).turn("legHL", 18 * up, 0, 0).turn("legHR", 18 * up, 0, 0);
      } else {
         common(p, act, t, 38);
      }
   }

   // ================================================================ the Nib

   static void nib(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      float a = sin(step * TURN), b = Mth.cos(step * TURN), breath = sin(clock * 0.09F);
      if (dying > 0) {
         melts(p, dying, 1.0F);
         p.turn("neck", 50 * dying, 0, 0).turn("wingL", 0, 0, -60 * dying).turn("wingR", 0, 0, 60 * dying);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 14), flap = act == FloorMob.WAKE ? hold(t, 12, 14, 19, 24) : 0;
         flat(p, k, 0.98F);
         p.turn("neck", 26 * k, 0, 0).turn("legL", -20 * k, 0, 0).turn("legR", 30 * k, 0, 0).turn("wingL", 0, 0, -58 * flap * Math.abs(sin(t * 1.1F))).turn("wingR", 0, 0, 58 * flap * Math.abs(sin(t * 1.1F)));
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
      // a wader's step: the foot is lifted high, and the head stays where it is
      p.turn("legL", idle * -40 * walk * a, 0, 0).turn("legR", idle * 40 * walk * a, 0, 0).turn("shinL", idle * 40 * walk * Math.max(0, b), 0, 0).turn("shinR", idle * 40 * walk * Math.max(0, -b), 0, 0);
      p.move("body", 0, idle * 0.05F * walk * Math.abs(b), 0).turn("body", idle * (5 * walk + 1.5F * breath), 0, 0).turn("neck", idle * (9 * walk * sin(step * TURN * 2) + 2 * breath), 0, 0).turn("head", idle * (-9 * walk * sin(step * TURN * 2)), idle * (1 - walk) * 26 * sin(clock * 0.035F), idle * (1 - walk) * 9 * sin(clock * 0.023F));
      if (act == GateE7Beast.Nib.FLICK) {
         float back = hold(t, 0, 12, 14, 17), shot = hold(t, 15, 17, 18, 21) + hold(t, 20, 22, 23, 26) + hold(t, 25, 27, 29, 38);
         p.turn("body", -13 * back + 6 * shot, 0, 0).turn("neck", -46 * back + 28 * shot, 0, 0).turn("head", 34 * back - 40 * shot, 0, 0).turn("wingL", 0, 0, -44 * back - 14 * shot).turn("wingR", 0, 0, 44 * back + 14 * shot).turn("tail", 20 * back, 0, 0);
      } else if (act == GateE7Beast.Nib.JAB) {
         float back = hold(t, 0, 7, 8, 11), jab = hold(t, 8, 11, 14, 25);
         p.turn("body", -10 * back + 26 * jab, 0, 0).turn("neck", -40 * back + 40 * jab, 0, 0).turn("head", 40 * back - 34 * jab, 0, 0).turn("legL", 8 * back - 26 * jab, 0, 0).turn("legR", 8 * back - 6 * jab, 0, 0).turn("wingL", 0, 0, -30 * jab).turn("wingR", 0, 0, 30 * jab);
      } else {
         if (act == GateE7Beast.DRINKS) {
            float k = hold(t, 0, 5, 22, 29);
            p.turn("body", 34 * k, 0, 0).turn("legL", -34 * k, 0, 0).turn("legR", -34 * k, 0, 0).turn("neck", 74 * k, 0, 0);
         }
         common(p, act, t, 6);
      }
   }

   // ================================================================ the Blot

   /** A pose that remembers its turns, so that the pen can be pointed whatever the arm that holds it does. */
   private static final class Limbs {
      final DeepArt.Pose p;
      final Map<String, float[]> turns = new HashMap<>();

      Limbs(DeepArt.Pose p) {
         this.p = p;
      }

      Limbs turn(String bone, float x, float y, float z) {
         this.p.turn(bone, x, y, z);
         float[] r = this.turns.computeIfAbsent(bone, k -> new float[3]);
         r[0] += x;
         r[1] += y;
         r[2] += z;
         return this;
      }

      /** Points the nib: raised so far from straight down, towards this side of straight ahead. */
      void aim(float yaw, float up) {
         Quaternionf q = new Quaternionf();
         for (String bone : new String[]{"body", "mid", "armL", "foreL", "handL"}) {
            float[] r = this.turns.get(bone);
            if (r != null) {
               q.rotateY(r[1] * RAD).rotateX(r[0] * RAD).rotateZ(r[2] * RAD);
            }
         }
         Vector3f e = q.invert().rotateY(yaw * RAD).rotateX(-up * RAD).getEulerAnglesYXZ(new Vector3f());
         this.p.turn("pen", e.x / RAD, e.y / RAD, e.z / RAD);
      }
   }

   private static final String[] PARTS = {"body", "mid", "tip"};

   static void blot(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying) {
      Limbs l = new Limbs(p);
      float idle = act == FloorMob.REST ? ramp(t, 0, 8) : 1 - ramp(t, 0, 6), slow = sin(clock * 0.06F), a = sin(step * TURN), b = Mth.cos(step * TURN);
      float yaw = 10, up = 8, roars = 0, empty = 0, fills = 0, arm = 1;
      p.hide("dot");
      // it is a drop: it never stands quite still
      p.size("body", 1 - 0.014F * slow, 1 + 0.018F * slow, 1 - 0.014F * slow);
      p.turn("tip", 5 * sin(clock * 0.05F), 0, 7 * sin(clock * 0.041F));
      for (int i = 0; i < GateE7Shapes.DRIPS; i++) {
         float runs = (clock * 0.011F + i * 0.37F) % 1;
         p.move("drip" + i, 0, 0.12F - 0.55F * runs, 0).size("drip" + i, 1 - 0.4F * runs, 0.6F + 0.7F * runs, 1 - 0.4F * runs);
      }
      float blink = clock % 97 < 5 ? 0.12F : 1;
      p.size("eyeL", 1, blink, 1).size("eyeR", 1, blink, 1);
      if (dying > 0) {
         // smaller and smaller, down to a full stop
         p.hide("pen").hide("maw").hide("bodyO").hide("midO").hide("tipO");
         float k = ramp(dying, 0.05F, 0.85F), shiver = (1 - k) * 5 * sin(clock * 1.4F), s = Math.max(0.03F, 1 - k);
         l.turn("body", 0, 0, shiver).turn("tip", 40 * k, 0, 0).turn("armL", -50 * k, 0, 24 * k).turn("armR", -50 * k, 0, -24 * k);
         p.size("body", s * (1 + 0.35F * sin(k * 3.14F)), s, s * (1 + 0.35F * sin(k * 3.14F))).size("splash", 1 - 0.7F * k, 1, 1 - 0.7F * k);
         return;
      }
      // it glides, leaning after its own weight
      p.size("body", 1 + idle * 0.05F * walk * b, 1 - idle * 0.06F * walk * b, 1 + idle * 0.05F * walk * b);
      l.turn("body", idle * 6 * walk, 0, idle * 3 * walk * a).turn("mid", idle * (3 * walk + 1.5F * slow), idle * 5 * walk * a, 0).turn("tip", idle * -26 * walk, 0, 0);
      l.turn("armL", idle * (-44 + 5 * walk * a), 0, idle * -9).turn("foreL", idle * (-74 + 3 * slow), 0, 0);
      l.turn("armR", idle * (-8 - 16 * walk * a), 0, idle * (7 + 2 * slow)).turn("foreR", idle * (-20 + 4 * slow), 0, 0);
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // up out of the pool, and its pen after it
            float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 34), wide = act == FloorMob.WAKE ? hold(t, 0, 10, 20, 36) : 0;
            roars = act == FloorMob.WAKE ? hold(t, 34, 38, 44, 50) : 0;
            p.move("body", 0, -3.9F * k, 0).size("body", 1 + 0.12F * wide, 1 + 0.2F * hold(t, 18, 28, 30, 42), 1 + 0.12F * wide).size("splash", 1 + 0.5F * wide, 1, 1 + 0.5F * wide);
            l.turn("mid", -14 * roars, 0, 0).turn("armL", -70 - 60 * k - 20 * roars, 0, -14 * roars).turn("foreL", -50, 0, 0).turn("armR", -60 * k - 60 * roars, 0, 40 * roars);
            up = 8 + 30 * k;
         }
         case GateE7Blot.STROKE -> {
            float back = hold(t, 0, 13, 15, 18), blow = ramp(t, 15, 20), end = 1 - ramp(t, 27, 41), on = Math.max(back, blow) * end;
            float round = mix(-112 * back, 92, blow);
            l.turn("body", 5 * blow * end, (-20 * back + 26 * blow) * end, 0).turn("mid", 6 * on, (-34 * back + 40 * blow) * end, 0).turn("tip", 0, 0, (-18 * back + 34 * blow) * end);
            l.turn("armL", -80 * on - 40 * (1 - on) * (1 - end), (-50 * back + 46 * blow) * end, 0).turn("foreL", (-26 * back - 6 * blow) * end, 0, 0).turn("armR", 10 * on, 0, (22 * back + 40 * blow) * end).turn("foreR", -34 * on, 0, 0);
            yaw = mix(10, round, on);
            up = mix(8, 84, on);
         }
         case GateE7Blot.STOP -> {
            float high = hold(t, 0, 13, 16, 20), down = hold(t, 16, 20, 30, 46), lead = Math.max(high, down);
            p.size("body", 1 - 0.07F * high + 0.08F * down, 1 + 0.12F * high - 0.12F * down, 1 - 0.07F * high + 0.08F * down);
            l.turn("body", -7 * high + 14 * down, 0, 0).turn("mid", -9 * high + 17 * down, 12 * down, 0).turn("armL", -168 * high - 84 * down, 0, 6 * high).turn("foreL", -8 * high - 10 * down, 0, 0);
            l.turn("armR", -140 * high - 66 * down, 0, 22 * high + 6 * down).turn("foreR", -30 * lead, 0, -20 * lead);
            yaw = 10 * (1 - lead);
            up = mix(8, 4 + 16 * down, lead);
         }
         case GateE7Blot.SPATTER -> {
            float k = hold(t, 0, 5, 15, 18), out = hold(t, 16, 19, 23, 38);
            l.turn("body", 0, 15 * k * sin(t * 1.9F), 7 * k * sin(t * 1.9F + 1)).turn("mid", 10 * k - 15 * out, 17 * k * sin(t * 1.9F - 0.6F), 0).turn("tip", 24 * k - 50 * out, 0, 30 * k * sin(t * 1.9F - 1.4F));
            p.size("body", 1 + 0.12F * k - 0.05F * out, 1 - 0.13F * k + 0.1F * out, 1 + 0.12F * k - 0.05F * out);
            l.turn("armL", -40 * k - 104 * out, 0, -16 * k - 24 * out).turn("foreL", -70 * k - 24 * out, 0, 0).turn("armR", -40 * k - 120 * out, 0, 16 * k + 30 * out).turn("foreR", -60 * k, 0, 0);
            up = 8 + 50 * out;
         }
         case GateE7Blot.LINE -> {
            float draws = hold(t, 0, 7, 26, 32), at = ramp(t, 8, 26), wipes = hold(t, 32, 40, 78, 88), rub = sin(t * 0.32F);
            l.turn("body", 9 * draws, (-20 + 40 * at) * draws, 0).turn("mid", 16 * draws + 6 * wipes, (-22 + 44 * at) * draws + 16 * wipes, 0).turn("tip", 0, 0, (20 - 40 * at) * draws);
            l.turn("armL", -66 * draws - 62 * wipes, (-20 + 40 * at) * draws, 0).turn("foreL", -34 * draws - 64 * wipes, 0, 0).turn("armR", 8 * draws - (62 + 9 * rub) * wipes, 0, 24 * draws - 26 * wipes).turn("foreR", -(40 + 12 * rub) * wipes, 0, -12 * wipes).turn("face", 12 * wipes, 0, 0);
            yaw = mix(10, -58 + 116 * at, draws) * (1 - wipes) + 78 * wipes;
            up = mix(8, 42, draws) * (1 - wipes) + 74 * wipes;
         }
         case GateE7Blot.BEAST -> {
            float k = hold(t, 0, 7, 38, 52), q = t * 0.9F;
            l.turn("body", 9 * k, 5 * k * sin(q * 0.5F), 0).turn("mid", 18 * k, 9 * k * sin(q), 0).turn("armL", (-66 + 8 * sin(q * 1.3F)) * k, 14 * k * sin(q), 0).turn("foreL", (-36 + 9 * sin(q)) * k, 0, 0).turn("armR", -20 * k, 0, 34 * k).turn("face", 14 * k, 0, 0);
            yaw = mix(10, 22 * sin(q), k);
            up = mix(8, 34 + 9 * sin(q * 1.3F), k);
         }
         case GateE7Blot.SPILL -> {
            float k = ramp(t, 0, GateE7Blot.BREAKS - 4), over = ramp(t, GateE7Blot.BREAKS - 3, GateE7Blot.BREAKS + 3);
            roars = ramp(t, 14, 26);
            float swell = k * (1 - over);
            p.size("body", 1 + 0.2F * swell, 1 + 0.08F * swell, 1 + 0.2F * swell).size("splash", 1 + 0.7F * k, 1, 1 + 0.7F * k);
            l.turn("body", -8 * swell + 10 * over, 0, 3 * swell * sin(t * 1.3F)).turn("mid", -12 * swell + 22 * over, 0, 0).turn("tip", -18 * swell + 50 * over, 0, 12 * swell * sin(t * 1.3F));
            l.turn("armL", -70 * k - 50 * swell, 0, -36 * k).turn("foreL", -20 * k, 0, 0).turn("armR", -70 * k - 50 * swell, 0, 36 * k).turn("foreR", -20 * k, 0, 0);
            up = 8 + 46 * k;
            empty = t > GateE7Blot.BREAKS + 1 ? 1 : 0;
         }
         case GateE7Blot.HOLLOW -> {
            empty = 1;
            fills = ramp(t, GateE7Blot.EMPTY - 26, GateE7Blot.EMPTY - 2);
            float k = 1 - ramp(t, GateE7Blot.EMPTY - 16, GateE7Blot.EMPTY);
            p.size("splash", 1.7F - 0.7F * (1 - k), 1, 1.7F - 0.7F * (1 - k));
            l.turn("body", 5 * k, 0, 4 * k * sin(clock * 0.11F)).turn("mid", 20 * k, 0, 6 * k * sin(clock * 0.09F)).turn("tip", 46 * k, 0, 14 * k * sin(clock * 0.08F)).turn("face", 10 * k, 0, 8 * k * sin(clock * 0.07F));
            l.turn("armL", -44 - 6 * k, 0, -9).turn("foreL", -74 + 6 * k, 0, 0).turn("armR", 6 * k, 0, 14 * k).turn("foreR", -14 * k, 0, 0);
            up = 8 + 10 * k;
         }
         case GateLord.TURN -> {
            float k = hold(t, 2, 14, 42, 50);
            roars = hold(t, 18, 28, 40, 48);
            p.size("body", 1 + 0.12F * k, 1 + 0.14F * roars, 1 + 0.12F * k).size("splash", 1 + 0.6F * k, 1, 1 + 0.6F * k);
            l.turn("body", 0, 0, 3 * roars * sin(t * 1.5F)).turn("mid", 14 * k - 34 * roars, 0, 0).turn("tip", -20 * roars, 0, 20 * roars * sin(t * 1.5F)).turn("armL", -60 * k - 90 * roars, 0, -34 * k).turn("foreL", -30 * k, 0, 0).turn("armR", -60 * k - 90 * roars, 0, 34 * k).turn("foreR", -30 * k, 0, 0);
            up = 8 + 100 * roars;
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 10, 15);
            p.size("body", 1 + 0.1F * k, 1 - 0.1F * k, 1 + 0.1F * k);
            l.turn("body", -9 * k, 0, 0).turn("mid", -18 * k, 12 * k, 0).turn("tip", 34 * k, 0, 0).turn("armL", -50 * k, 0, -34 * k).turn("foreL", -60 * k, 0, 0).turn("armR", -40 * k, 0, 40 * k);
         }
         default -> {
         }
      }
      if (roars > 0.05F) {
         p.hide("mouth").size("maw", 0.5F + 0.6F * roars, 0.4F + 0.9F * roars, 1);
      } else {
         p.hide("maw");
      }
      if (empty > 0) {
         hollow(p, fills);
      } else {
         for (String part : PARTS) {
            p.hide(part + "O");
         }
      }
      l.aim(yaw, up);
   }

   /** Only the line round it; {@code fills} from 0 to 1 the ink rises in it again. */
   private static void hollow(DeepArt.Pose p, float fills) {
      for (int i = 0; i < 3; i++) {
         float k = Math.clamp(fills * 3 - i, 0, 1);
         if (k <= 0) {
            p.hide(PARTS[i] + "W");
         } else {
            p.size(PARTS[i] + "W", 1, k, 1);
         }
      }
      if (fills >= 1) {
         for (String part : PARTS) {
            p.hide(part + "O");
         }
      }
   }
}
