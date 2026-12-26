package com.sololeveling.client;

import static com.sololeveling.client.FloorArt.hold;
import static com.sololeveling.client.FloorArt.ramp;
import static com.sololeveling.client.FloorArt.sin;

import com.sololeveling.FloorMob;
import com.sololeveling.GateE6Beast;
import com.sololeveling.GateE6Maker;
import com.sololeveling.GateE6Shapes;
import com.sololeveling.GateLord;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Every stance of the beasts of Kite Hill and of the Kitemaker. {@code to} is where the wind goes, as seen by the one posed, and {@code pull} how hard it tugs. */
final class GateE6Moves {
   private static final float RAD = (float)(Math.PI / 180.0), TURN = 6.2832F;

   private GateE6Moves() {
   }

   private static float mix(float a, float b, float t) {
      return a + (b - a) * t;
   }

   /** Something that hangs down is lifted down the wind by so many degrees. */
   private static void blown(DeepArt.Pose p, String bone, float to, float by) {
      p.turn(bone, -by * Mth.cos(to), 0, by * sin(to));
   }

   // ================================================================ the Tatter

   static void tatter(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, float to, float pull, boolean clings, boolean far) {
      float flutter = sin(clock * 0.5F), slow = sin(clock * 0.13F);
      p.turn("tail", 14 * slow, 18 * sin(clock * 0.17F), 0).turn("tail2", 16 * sin(clock * 0.2F - 1), 22 * sin(clock * 0.19F - 1), 0);
      if (dying > 0) {
         // the wind has it at last
         float up = ramp(dying, 0.1F, 1);
         p.move("body", sin(to) * 5 * up, 0.4F + 3.6F * up, Mth.cos(to) * 5 * up).turn("body", 300 * up, 160 * up, 240 * up);
         p.size("body", 1 - 0.7F * up, 1 - 0.7F * up, 1).turn("armL", 0, 50 * flutter, 0).turn("armR", 0, -50 * flutter, 0);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 6, 21), jump = act == FloorMob.WAKE ? 0.9F * hold(t, 4, 12, 14, 24) : 0;
         p.move("body", 0, -0.42F * k + jump, 0).turn("body", -84 * k + 3 * k * slow, 24 * k, 0);
         p.turn("armL", 0, 10 * k + 40 * (1 - k) * flutter * jump, 12 * k).turn("armR", 0, -10 * k - 40 * (1 - k) * flutter * jump, -12 * k);
         p.turn("legL", 14 * k, 0, 10 * k).turn("legR", 10 * k, 0, -16 * k);
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
      float a = sin(step * TURN), b = Mth.cos(step * TURN);
      // it goes in hops, hardly touching the ground
      p.move("body", 0, idle * (0.12F + 0.08F * slow + 0.24F * walk * Math.abs(a)), 0).turn("body", idle * (12 * walk + 4 * slow), idle * 9 * walk * a, idle * (5 * sin(clock * 0.09F) + 10 * walk * b));
      p.turn("armL", 0, idle * 12 * flutter * (0.4F + walk), idle * (14 + 12 * slow)).turn("armR", 0, -idle * 12 * flutter * (0.4F + walk), -idle * (14 + 12 * slow));
      p.turn("legL", idle * (-46 * a * walk + 8 * slow), 0, 0).turn("legR", idle * (46 * a * walk - 8 * slow), 0, 0).turn("toeL", idle * 30 * walk * (1 + b), 0, 0).turn("toeR", idle * 30 * walk * (1 - b), 0, 0);
      float in = Math.max(0, pull - 0.4F) / 0.6F;
      if (clings && act == FloorMob.REST) {
         // bent over down the wind, feet dug in, everything flapping
         blown(p, "body", to, -30 * in);
         blown(p, "legL", to, -30 * in);
         blown(p, "legR", to, -30 * in);
         p.turn("armL", 0, 36 * in * sin(clock * 1.5F), 0).turn("armR", 0, -36 * in * sin(clock * 1.4F), 0).move("body", 0, -0.12F * in, 0);
      }
      if (act == GateE6Beast.Tatter.SWOOP) {
         float ends = far ? 28 : 21, back = hold(t, 0, 10, 12, 15), dive = hold(t, 12, 16, ends, ends + 10);
         p.move("body", 0, 0.34F * back + 0.3F * dive, -0.24F * back).turn("body", -36 * back + 64 * dive, 0, 0);
         p.turn("armL", 0, 34 * back - 42 * dive + 8 * dive * sin(clock * 2), -34 * back).turn("armR", 0, -34 * back + 42 * dive - 8 * dive * sin(clock * 2), 34 * back);
         p.turn("legL", -30 * back + 34 * dive, 0, 0).turn("legR", -30 * back + 34 * dive, 0, 0);
      } else if (act == GateE6Beast.Tatter.FLAP) {
         float up = hold(t, 0, 8, 8, 11), one = hold(t, 8, 11, 12, 16), two = hold(t, 13, 16, 18, 26);
         p.turn("body", -14 * up + 16 * one + 16 * two, 34 * one - 34 * two, 0).move("body", 0, 0.16F * up, 0);
         p.turn("armR", 0, 40 * up - 88 * one, 26 * up).turn("armL", 0, -40 * up + 88 * two, -26 * up);
      } else if (act == GateE6Beast.Tatter.TORN) {
         float k = hold(t, 0, 6, 48, 60);
         p.move("body", 0, -0.4F * k, -0.1F * k).turn("body", -66 * k, 16 * k, 22 * k + 3 * k * sin(clock * 0.6F)).size("body", 1, 1 - 0.14F * k, 1);
         p.turn("armL", 0, 56 * k, -38 * k).turn("armR", 0, -20 * k + 10 * k * sin(clock * 0.7F), 52 * k).turn("legL", -36 * k, 0, 0).turn("legR", 22 * k + 14 * k * sin(clock * 0.5F), 0, 0);
      } else if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 10, 15);
         p.turn("body", -30 * k, 24 * k, 0).turn("armL", 0, 40 * k, 0).turn("armR", 0, -40 * k, 0);
      }
   }

   // ================================================================ the Sailhare

   static void sailhare(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, float to, float pull) {
      float breath = sin(clock * 0.1F);
      if (dying > 0) {
         float k = ramp(dying, 0, 0.45F);
         p.move("body", 0, -0.36F * k, 0).turn("body", 0, 0, 82 * k).turn("head", 24 * k, 0, 0).turn("earL", -60 * k, 0, 0).turn("earR", -40 * k, 0, 0);
         p.turn("hindL", 30 * k, 0, 0).turn("hindR", 50 * k, 0, 0).turn("foreL", -30 * k, 0, 0).turn("foreR", -10 * k, 0, 0);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 6, 18), up = act == FloorMob.WAKE ? hold(t, 0, 7, 16, 24) : 0;
         p.move("body", 0, -0.32F * k, 0).turn("head", 18 * k + 2 * breath, 0, 0).turn("earL", -96 * k + 12 * up, 0, -4 * k).turn("earR", -96 * k + 40 * up * sin(t * 0.6F), 0, 4 * k);
         p.turn("foreL", -74 * k, 0, 0).turn("foreR", -74 * k, 0, 0).move("hindL", 0, 0.22F * k, 0).move("hindR", 0, 0.22F * k, 0).size("body", 1, 1 + 0.015F * breath * k, 1);
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5);
      float a = sin(step * TURN), b = Mth.cos(step * TURN), hop = Math.max(0, a);
      p.move("body", 0, idle * 0.36F * walk * hop, 0).turn("body", idle * (-16 * walk * b), 0, 0).turn("head", idle * (12 * walk * b + 3 * breath), idle * (1 - walk) * 16 * sin(clock * 0.03F), 0);
      p.turn("hindL", idle * 44 * walk * b, 0, 0).turn("hindR", idle * 44 * walk * b, 0, 0).turn("footL", idle * -30 * walk * b, 0, 0).turn("footR", idle * -30 * walk * b, 0, 0);
      p.turn("foreL", idle * -40 * walk * b, 0, 0).turn("foreR", idle * -34 * walk * Mth.cos(step * TURN - 0.4F), 0, 0);
      // the ears stand up, and the wind bends them over
      float lean = 12 + 46 * pull;
      p.turn("earL", idle * (lean * Mth.cos(to) * 0.8F - 18 * walk + 3 * sin(clock * 0.3F)), 0, idle * (8 - lean * sin(to) * 0.6F)).turn("earR", idle * (lean * Mth.cos(to) * 0.8F - 18 * walk + 3 * sin(clock * 0.3F + 1)), 0, idle * (-8 - lean * sin(to) * 0.6F));
      if (act == GateE6Beast.Sailhare.BOUND) {
         float low = hold(t, 0, 9, 13, 17), air = hold(t, 14, 18, 29, 34), lands = hold(t, 30, 34, 36, 46);
         p.move("body", 0, -0.26F * low - 0.18F * lands, 0).turn("body", 10 * low - 20 * hold(t, 14, 17, 19, 25) + 24 * hold(t, 22, 28, 31, 36), 0, 0).turn("head", -14 * low, 0, 0);
         p.turn("earL", -30 * low - 22 * air, 0, 54 * low + 66 * air).turn("earR", -30 * low - 22 * air, 0, -54 * low - 66 * air);
         p.turn("hindL", -24 * low + 74 * air, 0, 0).turn("hindR", -24 * low + 74 * air, 0, 0).turn("footL", 20 * air, 0, 0).turn("footR", 20 * air, 0, 0).turn("foreL", -20 * low - 76 * air, 0, 0).turn("foreR", -20 * low - 76 * air, 0, 0);
      } else if (act == GateE6Beast.Sailhare.KICK) {
         float turn = hold(t, 0, 9, 18, 27), low = hold(t, 0, 8, 9, 12), kick = hold(t, 10, 12, 14, 21);
         p.turn("body", 14 * low + 30 * kick, 180 * turn, 0).move("body", 0, -0.16F * low + 0.2F * kick, 0).turn("head", -20 * kick, 30 * low, 0);
         p.turn("hindL", -20 * low + 66 * kick, 0, 0).turn("hindR", -20 * low + 66 * kick, 0, 0).turn("footL", 40 * kick, 0, 0).turn("footR", 40 * kick, 0, 0);
         p.turn("earL", -70 * turn, 0, 0).turn("earR", -70 * turn, 0, 0);
      } else if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 10, 15);
         p.turn("body", -22 * k, 0, 14 * k).turn("head", -26 * k, 0, 0).turn("earL", -60 * k, 0, 0).turn("earR", -50 * k, 0, 0);
      }
   }

   // ================================================================ the Thistleback

   static void thistleback(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, boolean bare) {
      float breath = sin(clock * 0.07F);
      if (bare) {
         for (int i = 0; i < 7; i++) {
            p.hide("clock" + i);
         }
      }
      if (dying > 0) {
         float k = ramp(dying, 0, 0.5F);
         p.move("body", 0, -0.2F * k, 0).turn("body", 0, 0, -78 * k).turn("head", 20 * k, 16 * k, 0).turn("foreL", -30 * k, 0, 0).turn("hindL", 30 * k, 0, 0).turn("foreR", -44 * k, 0, 0).turn("hindR", 20 * k, 0, 0);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float k = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 4, 18), shake = act == FloorMob.WAKE ? hold(t, 8, 12, 17, 23) : 0;
         p.move("body", 0, -0.3F * k, 0).size("body", 1, 1 + 0.02F * breath * k, 1).turn("body", 0, 0, 9 * shake * sin(t * 1.9F));
         p.move("head", 0, 0, -0.3F * k).turn("head", 34 * k, 0, 0);
         for (String leg : new String[]{"foreL", "foreR", "hindL", "hindR"}) {
            p.move(leg, 0, 0.26F * k, 0);
         }
         return;
      }
      float idle = act == FloorMob.REST ? ramp(t, 0, 6) : 1 - ramp(t, 0, 5), a = sin(step * TURN), b = Mth.cos(step * TURN);
      p.turn("body", idle * 2 * walk * b, 0, idle * (6 * walk * a + 0.8F * breath)).move("body", 0, idle * 0.05F * walk * Math.abs(b), 0).turn("head", idle * (4 * breath - 5 * walk), idle * (9 * walk * a + (1 - walk) * 10 * sin(clock * 0.025F)), 0);
      p.turn("foreL", idle * -30 * walk * a, 0, 0).turn("hindR", idle * -30 * walk * a, 0, 0).turn("foreR", idle * 30 * walk * a, 0, 0).turn("hindL", idle * 30 * walk * a, 0, 0).turn("jaw", idle * (4 + 3 * breath), 0, 0);
      if (act == GateE6Beast.Thistleback.BUTT) {
         float back = hold(t, 0, 11, 13, 16), hit = hold(t, 13, 16, 20, 34);
         p.move("body", 0, -0.1F * back, -0.34F * back + 0.3F * hit).turn("body", -9 * back + 11 * hit, 0, 0).turn("head", 32 * back - 30 * hit, 0, 0).turn("jaw", 26 * hit, 0, 0);
         p.turn("foreL", -14 * back + 24 * hit, 0, 0).turn("foreR", -14 * back + 24 * hit, 0, 0).turn("hindL", -10 * back + 30 * hit, 0, 0).turn("hindR", -10 * back + 30 * hit, 0, 0);
      } else if (act == GateE6Beast.Thistleback.SHAKE) {
         float k = hold(t, 0, 6, 26, 36);
         p.move("body", 0, -0.12F * k, 0).turn("body", 0, 9 * k * sin(t * 1.25F + 0.7F), 17 * k * sin(t * 1.25F)).turn("head", 20 * k, -12 * k * sin(t * 1.25F), 0);
         p.turn("foreL", 0, 0, -10 * k).turn("foreR", 0, 0, 10 * k).turn("hindL", 0, 0, -10 * k).turn("hindR", 0, 0, 10 * k);
      } else if (act == FloorMob.REEL) {
         float k = hold(t, 0, 3, 10, 15);
         p.turn("body", -9 * k, 0, 10 * k).turn("head", -20 * k, 20 * k, 0);
      }
   }

   // ================================================================ the Kitemaker

   /** A pose that remembers its turns, so that the spar can be pointed whatever the arm that holds it does. */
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

      /** Points the spar's head: leant so far from upright, towards this side of straight ahead. */
      void aim(float yaw, float lean) {
         Quaternionf q = new Quaternionf();
         for (String bone : new String[]{"hips", "body", "armL", "foreL", "handL"}) {
            float[] r = this.turns.get(bone);
            if (r != null) {
               q.rotateY(r[1] * RAD).rotateX(r[0] * RAD).rotateZ(r[2] * RAD);
            }
         }
         Vector3f e = q.invert().rotateY(yaw * RAD).rotateX(lean * RAD).getEulerAnglesYXZ(new Vector3f());
         this.p.turn("spar", e.x / RAD, e.y / RAD, e.z / RAD);
      }
   }

   static void maker(DeepArt.Pose p, int act, float t, float clock, float walk, float step, float dying, float to, float pull) {
      Limbs l = new Limbs(p);
      float idle = act == FloorMob.REST ? ramp(t, 0, 8) : 1 - ramp(t, 0, 6), breath = sin(clock * 0.07F);
      float a = sin(step * TURN), b = Mth.cos(step * TURN);
      // how far the great kite is open: folded on his back, and spread
      float open = 0, tilt = 0, lift = 0, yaw = 14, lean = 4, cloth = 1;
      if (dying > 0) {
         sits(l, dying, clock);
         return;
      }
      // a long, stiff, careful step, like a heron's
      l.turn("legL", idle * -34 * walk * a, 0, 0).turn("legR", idle * 34 * walk * a, 0, 0).turn("shinL", idle * 26 * walk * (1 + b), 0, 0).turn("shinR", idle * 26 * walk * (1 - b), 0, 0);
      p.move("hips", 0, idle * (0.05F * walk * Math.abs(a) - 0.02F * (1 - walk) * breath), 0);
      l.turn("body", idle * (6 * walk + 2 + breath), idle * 7 * walk * a, 0).turn("head", idle * (-4 + 2 * breath), idle * (1 - walk) * 12 * sin(clock * 0.021F), idle * 3 * sin(clock * 0.03F));
      // the spar in the left hand, like a staff; the right one holds the hat when it blows
      float holds = act == FloorMob.REST ? Math.max(0, pull - 0.5F) * 2 * idle : 0;
      l.turn("armL", idle * (-24 + 10 * walk * b), 0, idle * -14).turn("foreL", idle * -46, 0, 0);
      l.turn("armR", idle * (6 - 18 * walk * a + 2 * breath), 0, idle * 9).turn("foreR", idle * -22, 0, 0);
      l.turn("armR", -150 * holds, 0, 14 * holds).turn("foreR", -58 * holds, 0, -20 * holds);
      switch (act) {
         case FloorMob.SLEEP, FloorMob.WAKE -> {
            // off the top of the mill, down on the kite
            float up = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 2, 40), shut = act == FloorMob.SLEEP ? 1 : 1 - ramp(t, 40, 50), bow = act == FloorMob.WAKE ? hold(t, 38, 42, 43, 50) : 0;
            p.move("hips", 0, 13.5F * up - 0.24F * bow, -11.5F * up);
            open = shut;
            tilt = 46 * up;
            hangs(l, Math.min(1, up * 4), clock);
            l.turn("legL", -30 * bow, 0, 0).turn("shinL", 52 * bow, 0, 0).turn("legR", -34 * bow, 0, 0).turn("shinR", 58 * bow, 0, 0).turn("body", 20 * bow, 0, 0);
            lean = 10 + 20 * up;
         }
         case GateE6Maker.CUT -> {
            float back = hold(t, 0, 13, 15, 18), blow = ramp(t, 15, 20), end = 1 - ramp(t, 27, 41);
            float round = mix(-118 * back, 96, blow) * end;
            l.turn("body", (6 * back + 10 * blow) * end, (-40 * back + 48 * blow) * end, 0).turn("head", 0, (34 * back - 40 * blow) * end, 0);
            l.turn("armL", -78 * Math.max(back, blow) * end, (-62 * back + 58 * blow) * end, 0).turn("foreL", (-30 * back - 6 * blow) * end, 0, 0);
            l.turn("armR", -34 * Math.max(back, blow) * end, 0, (24 * back + 46 * blow) * end).turn("foreR", -40 * back * end, 0, 0);
            l.turn("legL", (16 * back - 34 * blow) * end, 0, 0).turn("legR", (-18 * back + 24 * blow) * end, 0, 0).turn("shinL", 22 * blow * end, 0, 0).turn("shinR", 18 * back * end, 0, 0);
            float on = Math.max(back, blow) * end;
            lean = mix(4, 86, on);
            yaw = on > 0.02F ? round / Math.max(0.35F, end) * end + 14 * (1 - on) : 14;
         }
         case GateE6Maker.PRICK -> {
            float back = hold(t, 0, 11, 13, 16), blow = hold(t, 13, 16, 22, 38), on = Math.max(back, blow);
            l.turn("body", -6 * back + 22 * blow, -26 * back + 24 * blow, 0).turn("head", -8 * blow, 22 * back - 20 * blow, 0);
            l.turn("armL", 34 * back - 88 * blow, 0, -10 * back).turn("foreL", -98 * back - 4 * blow, 0, 0).turn("armR", -66 * back + 30 * blow, 0, 18 * on).turn("foreR", -30 * back, 0, 0);
            l.turn("legL", 14 * back - 48 * blow, 0, 0).turn("shinL", 34 * blow, 0, 0).turn("legR", -14 * back + 34 * blow, 0, 0).turn("shinR", 14 * back, 0, 0);
            p.move("hips", 0, -0.12F * blow, 0);
            lean = mix(4, 87, on);
            yaw = 14 * (1 - on);
         }
         case GateE6Maker.PAPER -> {
            float in = hold(t, 0, 7, 8, 13), up = hold(t, 8, 16, 18, 22), out = hold(t, 19, 23, 28, 44);
            l.turn("body", 8 * in - 14 * up + 14 * out, 16 * in + 12 * up - 20 * out, 0).turn("head", 14 * in - 20 * up, 0, 0);
            l.turn("armR", -30 * in - 172 * up - 70 * out, 0, -26 * in + 8 * up).turn("foreR", -92 * in - 20 * up, 0, 0).turn("handR", 40 * in, 0, 0);
            l.turn("armL", -24 * Math.max(up, out), 0, -26 * Math.max(up, out)).turn("foreL", -40 * Math.max(up, out), 0, 0);
            l.turn("legR", 12 * up - 20 * out, 0, 0).turn("legL", -10 * up + 14 * out, 0, 0);
         }
         case GateE6Maker.OPENS -> {
            float k = ramp(t, 2, 15), tug = sin(clock * 0.4F) * k;
            open = k + 0.05F * tug;
            p.move("hips", 0, -0.1F * k, 0);
            l.turn("body", -5 * k + tug, 0, 0).turn("head", 6 * k, 0, 0);
            l.turn("armR", -22 * k, 0, 82 * k + 2 * tug).turn("foreR", -14 * k, 0, 16 * k).turn("armL", -22 * k, 0, -78 * k - 2 * tug).turn("foreL", -18 * k, 0, 0);
            l.turn("legL", -12 * k, 0, -13 * k).turn("legR", 10 * k, 0, 13 * k).turn("shinL", 14 * k, 0, 0).turn("shinR", 6 * k, 0, 0);
            lean = 4 + 4 * k;
            yaw = 14 - 14 * k;
         }
         case GateE6Maker.SAILS -> {
            float air = 1 - ramp(t, 24, 31), land = hold(t, 27, 31, 36, 52), shut = 1 - ramp(t, 38, 52);
            open = shut;
            tilt = 52 * air * ramp(t, 0, 5);
            hangs(l, air, clock);
            p.move("hips", 0, -0.5F * land, 0);
            l.turn("body", 30 * land, 0, 0).turn("head", -20 * land, 0, 0).turn("legL", -66 * land, 0, -8 * land).turn("shinL", 92 * land, 0, 0).turn("legR", -20 * land, 0, 10 * land).turn("shinR", 76 * land, 0, 0);
            l.turn("armR", 30 * land, 0, 50 * land).turn("armL", -40 * land, 0, -30 * land);
            lean = mix(4, 40, air);
         }
         case GateE6Maker.TAKEN -> {
            float down = ramp(t, 0, GateE6Maker.BLOWN), up = 1 - ramp(t, GateE6Maker.BLOWN + GateE6Maker.LIES, GateE6Maker.BLOWN + GateE6Maker.LIES + 17), k = down * up;
            float wild = 1 - ramp(t, 12, 26), kick = k * (1 - wild) * (0.4F + 0.6F * Math.abs(sin(clock * 0.03F)));
            p.move("hips", 0, -1.18F * k + 0.5F * hold(t, 0, 5, 7, 14), 0);
            l.turn("hips", -84 * k, 0, 0);
            l.turn("body", 8 * k, 0, 5 * k * sin(clock * 0.09F)).turn("head", 34 * k, 14 * k * sin(clock * 0.06F), 0);
            l.turn("legL", -50 * k * wild - 34 * kick * (0.6F + 0.4F * sin(clock * 0.31F)), 0, -10 * k).turn("legR", -20 * k * wild - 30 * kick * (0.6F - 0.4F * sin(clock * 0.31F)), 0, 12 * k).turn("shinL", 60 * kick + 40 * wild * k, 0, 0).turn("shinR", 50 * kick, 0, 0);
            l.turn("armL", -40 * k * wild, 0, -88 * k).turn("armR", -60 * k * wild - 30 * k * Math.max(0, sin(clock * 0.12F)), 0, 84 * k).turn("foreR", -40 * k * Math.max(0, sin(clock * 0.12F)), 0, 0);
            open = Math.max(0.55F, 1 - 0.45F * down) * up;
            cloth = 1 - 0.7F * k;
            // its wings are blown inside out
            p.turn("wingL", 0, 46 * hold(t, 0, 5, 16, 40) + 14 * k + 3 * k * sin(clock * 0.2F), 0).turn("wingR", 0, -46 * hold(t, 0, 5, 16, 40) - 14 * k - 3 * k * sin(clock * 0.23F), 0);
            lean = mix(4, 88, k);
            yaw = mix(14, -78, k);
         }
         case GateE6Maker.SLACK -> {
            float k = hold(t, 0, 7, 22, 34);
            open = 0.7F * (1 - ramp(t, 6, 30));
            tilt = -30 * k;
            l.turn("body", 9 * k, 0, 0).turn("head", -10 * k, 34 * k * sin(t * 0.3F), 0).turn("armR", -30 * k, 0, 34 * k).turn("foreR", -70 * k, 0, 40 * k).turn("armL", -14 * k, 0, -20 * k).turn("foreL", -30 * k, 0, 0);
         }
         case GateLord.TURN -> {
            float k = hold(t, 2, 16, 40, 50), roar = hold(t, 22, 30, 38, 48);
            open = k;
            l.turn("body", 16 * k - 34 * roar, 0, 0).turn("head", 10 * k - 26 * roar, 8 * roar * sin(t * 1.3F), 0).turn("armR", -60 * k - 90 * roar, 0, 40 * k).turn("foreR", -40 * k, 0, 0).turn("armL", -60 * k - 90 * roar, 0, -40 * k).turn("foreL", -30 * k, 0, 0);
            l.turn("legL", -14 * k, 0, -12 * k).turn("legR", 8 * k, 0, 12 * k).turn("shinL", 16 * k, 0, 0);
            p.move("hips", 0, 0.5F * roar, 0);
         }
         case FloorMob.REEL -> {
            float k = hold(t, 0, 3, 10, 15);
            l.turn("body", -22 * k, 14 * k, 0).turn("head", 24 * k, 0, 0).turn("armR", -40 * k, 0, 40 * k).turn("armL", -20 * k, 0, -36 * k).turn("legR", 24 * k, 0, 0).turn("legL", -16 * k, 0, 0).turn("shinL", 26 * k, 0, 0);
         }
         default -> {
         }
      }
      l.aim(yaw, lean);
      kite(p, open, tilt, lift);
      cloth(p, clock, to, pull * cloth, act == GateE6Maker.TAKEN);
   }

   /** Under the kite: arms up to its spar, legs trailing. */
   private static void hangs(Limbs l, float k, float clock) {
      l.turn("body", 24 * k, 0, 0).turn("head", -22 * k, 0, 0).turn("armR", -150 * k, 0, 20 * k).turn("armL", -128 * k, 0, -20 * k).turn("foreL", -20 * k, 0, 0);
      l.turn("legL", (26 + 8 * sin(clock * 0.2F)) * k, 0, -5 * k).turn("legR", (38 - 8 * sin(clock * 0.2F)) * k, 0, 5 * k).turn("shinL", 24 * k, 0, 0).turn("shinR", 34 * k, 0, 0);
   }

   private static void kite(DeepArt.Pose p, float open, float tilt, float lift) {
      p.size("great", mix(0.52F, 1.18F, open), mix(0.66F, 1.0F, open), 1).move("great", 0, 0.1F + 0.12F * open + lift, -0.04F).turn("great", mix(7, 0, open) - tilt, 0, 0);
   }

   /** All his cloth goes the way the wind goes. */
   private static void cloth(DeepArt.Pose p, float clock, float to, float pull, boolean lies) {
      for (int i = 0; i < GateE6Shapes.TAILS; i++) {
         float beat = sin(clock * (0.16F + 0.4F * pull) + i * 1.1F), more = sin(clock * (0.16F + 0.4F * pull) + i * 1.1F - 1.2F);
         blown(p, "tail" + i, to, 8 + 62 * pull + (4 + 9 * pull) * beat);
         blown(p, "end" + i, to, 6 + 22 * pull + (6 + 16 * pull) * more);
      }
      float deg = to / RAD, droop = 74 * (1 - Math.min(1, pull * 1.5F)), wave = sin(clock * (0.2F + 0.5F * pull));
      p.turn("scarfend", droop + 8 * wave, deg + 14 * sin(clock * 0.23F), 0);
      p.turn("pennon", lies ? 0 : droop * 0.8F + 8 * wave, lies ? 0 : deg + 12 * wave, 0);
      p.turn("streamL", droop + 10 * wave, deg + 12 * wave, 0).turn("streamR", droop - 10 * wave, deg - 12 * wave, 0);
      blown(p, "beard", to, 6 + 46 * pull + 6 * wave);
      p.turn("stacheL", 0, 34 * pull * Mth.cos(to), 16 * pull * sin(to) + 4 * wave).turn("stacheR", 0, -34 * pull * Mth.cos(to), 16 * pull * sin(to) + 4 * wave);
      p.turn("hat", -5 * pull * Mth.cos(to), 0, 5 * pull * sin(to));
   }

   /** The end of him: he sits down in the grass, lays his spar beside him, and looks up at them. */
   private static void sits(Limbs l, float dying, float clock) {
      float k = ramp(dying, 0, 0.4F), calm = 1 - ramp(dying, 0.05F, 0.5F), look = ramp(dying, 0.45F, 0.75F);
      l.p.move("hips", 0, -1.4F * k, -0.1F * k);
      l.turn("body", 14 * k - 10 * look, 0, 0).turn("head", 26 * k - 60 * look, 0, 0);
      l.turn("legL", -84 * k, 0, -12 * k).turn("legR", -76 * k, 0, 14 * k).turn("shinL", 12 * k, 0, 0).turn("shinR", 44 * k, 0, 0);
      l.turn("armL", -24 - 6 * k, 0, -14 - 24 * k).turn("foreL", -46 + 20 * k, 0, 0).turn("armR", -34 * k, 0, 16 * k).turn("foreR", -52 * k, 0, -20 * k);
      l.aim(mix(14, -24, k), mix(4, 88, k));
      kite(l.p, 0.12F * k, 26 * k, 0.45F * k);
      cloth(l.p, clock, 0, 0.3F * calm, false);
   }
}
