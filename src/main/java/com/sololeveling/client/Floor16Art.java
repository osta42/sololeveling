package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor16Crown;
import com.sololeveling.Floor16Gold;
import com.sololeveling.Floor16Heap;
import com.sololeveling.Floor16Mobs;
import com.sololeveling.Floor16Mobs.Dross;
import com.sololeveling.Floor16Mobs.Mould;
import com.sololeveling.Floor16Mobs.Refused;
import com.sololeveling.Floor16Mobs.Sprue;
import com.sololeveling.Floor16Shapes;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * The Crown Foundry alive. Hammer, wheel, crane, crown and gold are all drawn from one number, the ticks since the last
 * blow, by the same rules the server burns by ({@link Floor16Gold}).
 */
final class Floor16Art extends FloorArt {
   private static final float ANVIL = -119.4F, CAST = -60.6F, IDLE = -200, LAST = -45.4F;
   /** Where things stood before the end began: it goes on from there. */
   private static float beamWas = (float)Floor16Shapes.DOWN, wheelWas = 28, yawWas = IDLE;
   /** Ticks since the blow, as the hall knows them: a mould's casting is read by it. */
   private static float beat;
   private static final Map<FloorMob, float[]> EASED = new WeakHashMap<>();

   // ---------------------------------------------------------------- its air

   @Override
   int fog() {
      return 0x170D0B;
   }

   @Override
   float fogNear() {
      return 45.0F;
   }

   @Override
   float fogFar() {
      return 150.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      colours.set(0.29F + 0.92F * lit, 0.24F + 0.76F * lit, 0.24F + 0.50F * lit);
   }

   // ---------------------------------------------------------------- small helpers

   private static float frac(float x) {
      return x - Mth.floor(x);
   }

   private static float hash(int i, int k) {
      return frac(Mth.sin(i * 12.9898F + k * 78.233F) * 43758.547F);
   }

   /** From {@code a} to {@code b} between two moments. */
   private static float go(float t, float from, float to, float a, float b) {
      return a + (b - a) * ramp(t, from, to);
   }

   /** A white glint, there between two moments only. */
   private static void flash(DeepArt.Pose p, String bone, float t, float from, float to) {
      if (t < from || t >= to) {
         p.hide(bone);
         return;
      }
      float s = 0.35F + 0.75F * Math.abs(sin((t - from) * 0.75F + 0.5F));
      p.size(bone, s, s, s).turn(bone, 0, 0, t * 9);
   }

   /** Follows a target softly from frame to frame, for things the server switches at once. */
   private static float ease(FloorMob mob, float age, float target, float each) {
      float[] v = EASED.computeIfAbsent(mob, m -> new float[] {target, age});
      float step = Math.clamp(age - v[1], 0.0F, 10.0F) * each;
      v[1] = age;
      v[0] = v[0] < target ? Math.min(target, v[0] + step) : Math.max(target, v[0] - step);
      return v[0];
   }

   // ---------------------------------------------------------------- the machines' clock

   /** How far round the wheel stands: a cam comes to the beam's tail at 28 degrees and lets it go at 88. */
   private static float wheel(int mode, float t) {
      return switch (mode) {
         case Floor16Gold.HELD -> 88;
         case Floor16Gold.OVER -> wheelWas + 46 * (1 - (float)Math.exp(-t / 34));
         default -> 28 + 60 * Math.clamp((t - Floor16Gold.RISE) / (Floor16Gold.UP - Floor16Gold.RISE), 0.0F, 1.0F);
      };
   }

   /** The beam's slope with a cam pressing on its tail: degrees, head down. */
   private static float pressed(float wheel) {
      double a = Math.toRadians(wheel), z = Floor16Shapes.WHEEL_Z + Floor16Shapes.CAM * Math.sin(a), y = Floor16Shapes.WHEEL_Y + Floor16Shapes.CAM * Math.cos(a);
      double dz = Floor16Shapes.AXLE_Z - z, dy = y - Floor16Shapes.AXLE_Y;
      return (float)Math.toDegrees(Math.atan2(dy, dz) - Math.asin(1.3 / Math.hypot(dz, dy)));
   }

   private static float beam(int mode, float t) {
      float down = (float)Floor16Shapes.DOWN, up = pressed(88);
      if (mode == Floor16Gold.OVER) {
         return go(t, 0, 26, beamWas, down);
      }
      float fall = mode == Floor16Gold.HELD ? 212 : Floor16Gold.FALL;
      if (t >= fall) {
         float k = Math.min(1, (t - fall) / 8);
         return up + (down - up) * k * k;
      }
      if (mode == Floor16Gold.HELD) {
         return up;
      }
      if (t < 12) {
         return down - 2.2F * (float)Math.exp(-t / 4) * Math.abs(sin(t * 0.8F));
      }
      float shake = t > Floor16Gold.RATTLE ? 0.22F * sin(t * 2.3F) * ramp(t, Floor16Gold.RATTLE, 145) : 0;
      return Math.min(down, pressed(wheel(mode, t))) + shake;
   }

   private static float yaw(int mode, float t) {
      if (mode == Floor16Gold.HELD) {
         return IDLE;
      }
      if (mode == Floor16Gold.OVER) {
         // never through the hammer, which is down for good: round the other way
         float from = yawWas < -100 ? yawWas + 360 : yawWas;
         return go(t, 40, 72, from, LAST) + go(t, 98, 112, 0, CAST - LAST) + go(t, 172, 200, 0, 180 - CAST);
      }
      return go(t, 80, 90, IDLE, ANVIL) + go(t, 97, 104, 0, CAST - ANVIL) + go(t, 117, 126, 0, -180 - CAST) + go(t, 126, 134, 0, IDLE + 180);
   }

   /** How far the tongs are let down. */
   private static float drop(int mode, float t) {
      if (mode == Floor16Gold.HELD) {
         return 0.6F;
      }
      float cast = 6.78F - (float)Floor16Shapes.BROW;
      if (mode == Floor16Gold.OVER) {
         return 0.6F + go(t, 74, 85, 0, 6.1F) - go(t, 88, 98, 0, 6.1F) + (cast - 0.6F) * (ramp(t, 112, 122) - ramp(t, 160, 170)) + 12 * (ramp(t, 200, 234) - ramp(t, 240, 264));
      }
      return 0.6F + 4.18F * (ramp(t, 88, 93) - ramp(t, 94, 98)) + (cast - 0.6F) * (ramp(t, 103, 108) - ramp(t, 114, 118));
   }

   /** Where the foot of a crown held by the tongs is, from the floor's middle. */
   private static float[] held(int mode, float t) {
      double a = Math.toRadians(yaw(mode, t));
      return new float[] {(float)(Floor16Shapes.POST_X + Math.sin(a) * Floor16Shapes.REACH), 6.78F - drop(mode, t), (float)(Floor16Shapes.POST_Z + Math.cos(a) * Floor16Shapes.REACH)};
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(p, age, state, since);
         case "hammer" -> {
            float a = beam(state, since), wild = state == Floor16Gold.HELD ? 0 : state == Floor16Gold.OVER ? (float)Math.exp(-since / 20) : since < 20 ? 1 - since / 20 : ramp(since, Floor16Gold.RATTLE, 140);
            if (state != Floor16Gold.OVER) {
               beamWas = a;
            }
            p.turn("beam", a, 0, 0).turn("head", -(float)Floor16Shapes.DOWN, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("chain" + i, -a + 3 * sin(age * 0.05F + i) + wild * 9 * sin(age * 1.5F + i * 2), 0, wild * 7 * sin(age * 1.9F + i));
            }
            p.mode("ember", state == Floor16Gold.HELD || state == Floor16Gold.OVER || since > 110 ? 2 : 0);
         }
         case "wheel" -> {
            float a = wheel(state, since);
            if (state != Floor16Gold.OVER) {
               wheelWas = a;
            }
            p.turn("wheel", a, 0, 0);
            float let = state == Floor16Gold.HELD ? 211 : 151;
            p.turn("cam0", 82 * ramp(since, let, let + 2), 0, 0);
            if (state == Floor16Gold.BEATING || state == Floor16Gold.AGAIN) {
               p.turn("cam1", 82 * (1 - ramp(since, 8, 22)), 0, 0);
            }
         }
         case "crane" -> {
            float y = yaw(state, since), d = drop(state, since), sway = 2.5F * sin(age * 0.09F);
            if (state != Floor16Gold.OVER) {
               yawWas = y;
            }
            float open = state == Floor16Gold.OVER ? hold(since, 40, 60, 84, 87) + hold(since, 234, 236, 300, 301) : state == Floor16Gold.HELD ? 0.6F : 1 - ramp(since, 92, 94) + ramp(since, 125.5F, 126.5F);
            p.turn("arm", 0, y, 0).move("tong", 0, -d, 0).turn("tong", 0, sway * 2, 0).size("rope", 1, Math.max(0.1F, d + 0.1F), 1);
            for (int i = 0; i < 3; i++) {
               p.size("claw" + i, 1 + 0.4F * open, 1, 1 + 0.4F * open);
            }
         }
         case "crown" -> this.crown(p, state, since);
         case "last" -> this.last(p, state, since);
         case "pillar" -> this.pillar(p, state, since);
         case "rod" -> {
            if (state == 0) {
               p.move("rod", 0, 0, since * 1.6F).turn("rod", 0, 0, since * 40);
               if (since > 10) {
                  p.move("rod", 0, -1.25F * ramp(since, 10, 13), -(since - 10) * 1.6F).hide("trail");
               }
            } else {
               float f = Math.min(1, since / 6);
               p.hide("trail").move("rod", 0.4F * f, -1.3F * f * f - 0.3F * ramp(since, 20, 34), (state - 1) / 10.0F - 0.5F * f).turn("rod", 6 * f, 200 * f * (2 - f), 0);
            }
         }
         case "arm" -> {
            // end over end through the air, then on its hand in the floor until it sinks
            float far = state % 1000 / 10.0F, rise = (state / 1000 - 100) / 10.0F, fly = Floor16Shapes.ARM_FLIES, u = Math.min(1, since / fly), late = Math.max(0, since - fly);
            float sink = ramp(late, 34, 54), shake = 9 * (float)Math.exp(-late / 4) * sin(late * 1.7F);
            p.move("arm", 0, 2.1F * (1 - u) + (rise + 0.55F) * u + 4 * (1.2F + far * 0.09F) * u * (1 - u) - 1.4F * sink, far * u);
            p.turn("arm", u < 1 ? 70 - 720 * (1 - u) : 70 + shake, 0, u < 1 ? 0 : shake * 0.5F);
         }
         case "flock" -> {
            // all its crowns, on their rims, to where it gathers
            float far = state / 10.0F;
            for (int i = 0; i < 18; i++) {
               float u = Math.clamp((since - i * 0.35F) / (19 + 3 * hash(i, 11)), 0.0F, 1.0F), wide = (hash(i, 12) - 0.5F) * 4.4F;
               if (u <= 0 && since > 4 || u >= 1) {
                  p.hide("q" + i);
                  continue;
               }
               float on = u * u * (3 - 2 * u), dx = wide * Mth.cos(u * Mth.PI) * Mth.PI;
               float y = (0.2F + i * 0.1F) * (1 - ramp(u, 0, 0.3F)) + 0.3F * Math.abs(sin(u * 9 + i)) * (1 - u) + (0.3F + i * 0.12F) * ramp(u, 0.86F, 1);
               this.roll(p, "q" + i, wide * sin(u * Mth.PI), y, far * on, dx, Math.max(0.1F, far), far * on, 0, 7 * sin(u * 16 + i));
            }
         }
         case "hoop" -> {
            float z = state == 0 ? Math.min(16, since * 0.8F) : (state - 1) / 10.0F, f = state == 0 ? 0 : ramp(since, 0, 9);
            p.move("hoop", 0, 0.12F * Math.abs(sin(z * 2.2F)) * (1 - f) - 0.42F * f - 0.7F * ramp(state == 0 ? 0 : since, 22, 36), z).turn("hoop", z * 109, 0, 88 * f);
            if (f > 0 && f < 1) {
               p.turn("hoop", 0, 0, 8 * sin(since * 2));
            }
         }
         case "puddle" -> this.puddle(p, age, state, since);
         case "remains" -> {
            float grow = ramp(since, 4, 18), sink = ramp(since, 88, 110);
            p.size("pool", grow, 1, grow).move("pool", 0, -0.12F * sink, 0).mode("glow", since > 46 ? 2 : 0);
            p.move("crown", state == 0 ? 0.1F : 0, (state == 0 ? 0.32F : 0.9F * (1 - ramp(since, 8, 18))) - 0.95F * sink, state == 0 ? -0.15F : 0).turn("crown", state == 0 ? -18 : 5 + 10 * (1 - ramp(since, 16, 24)) * sin(since), 30, state == 0 ? 24 : 0);
         }
         case "spill" -> this.spill(p, state, since);
         default -> {
         }
      }
   }

   private void hall(DeepArt.Pose p, float age, int mode, float t) {
      beat = mode == Floor16Gold.BEATING || mode == Floor16Gold.AGAIN ? t : 0;
      List<Floor16Gold.Piece> pieces = Floor16Gold.PIECES;
      for (int i = 0; i < pieces.size(); i++) {
         Floor16Gold.Piece one = pieces.get(i);
         float start = (float)one.start(), end = start + Floor16Gold.FIRM;
         boolean set = Floor16Gold.set(mode, one.far(), t);
         // the skin is through the molten gold two ticks after it bears, and gone two ticks after it does not
         float up = !set ? 0 : mode == Floor16Gold.AGAIN ? 1 : mode == Floor16Gold.HELD ? ramp(t, -2, 6) : ramp(t, start - 1, start + 3);
         boolean melts = !set && (mode == Floor16Gold.BEATING || mode == Floor16Gold.AGAIN) && t >= end && t < end + 2;
         String s = "s" + i, g = "g" + i, c = "c" + i, d = "d" + i;
         if (set || melts) {
            float cracks = Floor16Gold.cracks(mode, one.far(), t), sink = melts ? (t - end) / 2 : 0;
            p.move(s, 0, -0.07F * (1 - (melts ? 1 : up)) - 0.09F * sink + 0.02F * cracks * sin(t * 1.4F + i), 0);
            if (cracks <= 0 && !melts) {
               p.hide(c);
            }
            if (cracks < 0.4F && !melts) {
               p.hide(d);
            }
         } else {
            p.hide(s).hide(c).hide(d);
         }
         if (set && up >= 1) {
            p.hide(g).hide("a" + i).hide("b" + i);
            continue;
         }
         // it flows: what drifts on it melts in at one end of the piece and out at the other
         float len = (float)one.length();
         for (int k = 0; k < 2; k++) {
            String f = (k == 0 ? "a" : "b") + i;
            float u = frac(age * 0.05F / len + k * 0.5F + i * 0.37F), seen = hold(u, 0, 0.2F, 0.8F, 1);
            if (seen < 0.06F || set) {
               p.hide(f);
            } else {
               p.move(f, (float)one.dx() * (u - 0.5F) * len, 0.004F * sin(age * 0.07F + i), (float)one.dz() * (u - 0.5F) * len).size(f, seen, 1, seen);
            }
         }
      }
      // the fall
      boolean still = mode == Floor16Gold.HELD;
      float thin = mode == Floor16Gold.OVER ? 1 - ramp(t, 30, 74) : 1;
      if (thin < 0.02F) {
         p.hide("stream");
      } else {
         p.size("stream", thin * (1 + 0.03F * sin(age * 0.4F)), 1, thin).mode("stream", still ? 1 : 0);
      }
      for (int i = 0; i < 8; i++) {
         float u = frac(age / 34 + i / 8.0F);
         p.move("drop" + i, 0, -25 * (0.35F * u + 0.65F * u * u), 0);
         if (still || thin < 0.5F || u > 0.98F) {
            p.hide("drop" + i);
         }
      }
      for (int i = 0; i < 6; i++) {
         float u = frac(age / 11 + i * 0.37F), k = 0.4F + 0.8F * sin(u * Mth.PI);
         p.size("splash" + i, k, k, k).turn("splash" + i, 0, i * 25, 0);
         if (still || thin < 0.5F) {
            p.hide("splash" + i);
         }
      }
      for (int i = 0; i < 14; i++) {
         float a = age * 0.21F + i * 1.9F;
         p.size("flame" + i, 0.95F + 0.12F * sin(a * 1.7F), 0.95F + 0.2F * sin(a) + 0.12F * sin(a * 2.7F), 0.95F + 0.12F * sin(a * 1.3F)).turn("flame" + i, 4 * sin(a), 0, 4 * sin(a * 1.4F));
      }
      for (int i = 0; i < 5; i++) {
         p.turn("ladle" + i, 0.7F * sin(age * 0.021F + i), 3 * sin(age * 0.009F + i), 0.8F * sin(age * 0.017F + i * 2));
      }
      p.mode("lamp", mode == Floor16Gold.OVER && t > 222 ? 1 : 0);
   }

   private void crown(DeepArt.Pose p, int state, float t) {
      int mode = state % 10, kind = 1 + state / 10 % Floor16Crown.KINDS, hot = t < 97 ? 0 : t < 113 ? 1 : 2;
      boolean there = (mode == Floor16Gold.BEATING || mode == Floor16Gold.AGAIN) && t > 56 && t < 160;
      for (int k = 1; k <= Floor16Crown.KINDS; k++) {
         for (int m = 0; m < 3; m++) {
            if (!there || k != kind || m != hot) {
               p.hide("k" + k + "m" + m);
            }
         }
      }
      if (!there) {
         return;
      }
      if (t < 93) {
         p.move("c", 0, 2, 0);
      } else if (t < 126) {
         float[] at = held(mode, t);
         p.move("c", at[0], at[1], at[2]).turn("c", 0, 40 * ramp(t, 108, 114), 0);
      } else {
         // it is thrown away: over the yard, onto the hill of them
         float[] from = held(mode, 126);
         float u = Math.min(1, (t - 126) / 28), x = 38 + kind * 1.7F, z = -30 + kind % 3, y = (float)Floor16Heap.mound(0, x, z) + 0.15F;
         float h = 4 * 9 * u * (1 - u), late = Math.max(0, t - 154);
         p.move("c", from[0] + (x - from[0]) * u, from[1] + (y - from[1]) * u + h + 0.9F * (float)Math.exp(-late / 2) * Math.abs(sin(late * 1.1F)) - late * 0.05F, from[2] + (z - from[2]) * u);
         p.turn("c", u * 560, u * 200, 20 + 60 * u);
      }
   }

   /** The crown of the end: from where the last one fell it rolls over the set gold to the crane, is tried, and is let down the chute. */
   private void last(DeepArt.Pose p, int state, float t) {
      if (t > 236) {
         p.hide("c");
         return;
      }
      if (t >= 86) {
         float[] at = held(Floor16Gold.OVER, t);
         p.move("c", at[0], at[1], at[2]).turn("c", 0, 50 * ramp(t, 98, 122), 0);
         return;
      }
      float[] to = held(Floor16Gold.OVER, 86);
      float x0 = state / 1000 - 100, z0 = state % 1000 - 100, cx = x0 < 0 ? -15 : 18, cz = x0 < 0 ? 13 : 7, u = 1 - (1 - Math.clamp(t / 74, 0.0F, 1.0F)) * (1 - 0.62F * Math.clamp(t / 74, 0.0F, 1.0F));
      float x = (1 - u) * (1 - u) * x0 + 2 * u * (1 - u) * cx + u * u * to[0], z = (1 - u) * (1 - u) * z0 + 2 * u * (1 - u) * cz + u * u * to[2];
      float dx = 2 * (1 - u) * (cx - x0) + 2 * u * (to[0] - cx), dz = 2 * (1 - u) * (cz - z0) + 2 * u * (to[2] - cz);
      float lie = ramp(t, 70, 82), long_ = (Math.abs(cx - x0) + Math.abs(cz - z0) + Math.abs(to[0] - cx) + Math.abs(to[2] - cz)) * 0.8F;
      this.roll(p, "c", x, 0, z, dx, dz, u * long_, lie, t > 72 && t < 86 ? 8 * sin(t * 1.6F) * (1 - ramp(t, 76, 86)) : 0);
   }

   /** A crown rolling on its rim: where, which way, how far it has come; {@code lie} lays it down on its band. */
   private void roll(DeepArt.Pose p, String bone, float x, float y, float z, float dx, float dz, float far, float lie, float wobble) {
      p.move(bone, x, y + 0.5F * (1 - lie), z).turn(bone, far * 115 * (1 - lie), (float)Math.toDegrees(Math.atan2(dx, dz)), 90 * (1 - lie) + wobble);
   }

   private void pillar(DeepArt.Pose p, int state, float t) {
      float hx = state == 0 ? 23 : 20, hz = -4;
      float bend = ramp(t, 174, 181) * (1 - ramp(t, 182, 188)), pitch = (float)Floor16Shapes.PITCH * (1 - 0.42F * ramp(t, 181, 188));
      float a = 0, px = 0, py = 0;
      for (int i = 0; i < Floor16Shapes.STACK; i++) {
         String b = "p" + i;
         float done = Floor16Shapes.settles(i), takes = i == 0 ? 36 : i == 1 ? 26 : Math.max(13, 24 - i * 0.5F), u = (t - done + takes) / takes;
         if (i > 0) {
            // it bends in the middle, like a neck that has been still too long; the chink runs up it
            a += bend * 74 * Math.max(0, 1 - Math.abs(i - 14) / 7.0F) / 7;
            px -= pitch * sin(a * Mth.DEG_TO_RAD);
            py += pitch * Mth.cos(a * Mth.DEG_TO_RAD);
         }
         if (u <= 0) {
            p.hide(b);
            continue;
         }
         float way = i == 0 ? 0 : (hash(i, 1) - 0.5F) * 2.6F, sx = hx - Mth.cos(way) * (i < 2 ? 4 : 12), sz = hz + sin(way) * (i < 2 ? 4 : 12), fx = hx - Mth.cos(way) * 17.6F, fz = hz + sin(way) * 17.6F, sy = i < 2 ? 14 : 6.6F;
         float stand = i * (float)Floor16Shapes.PITCH;
         if (u < 1) {
            // down the slope in jumps, over the floor on its rim, and up onto the others
            float slope = i == 0 ? 0.45F : 0.4F, floor = i == 0 ? 1.0F : 0.74F, d0 = (float)Math.hypot(sx - fx, sz - fz), d1 = (float)Math.hypot(fx, fz);
            if (u < slope) {
               float k = u / slope;
               this.roll(p, b, sx + (fx - sx) * k, sy * (1 - k * k) + 0.9F * Math.abs(sin(k * 7)) * (1 - k), sz + (fz - sz) * k, fx - sx, fz - sz, d0 * k, 0, 6 * sin(k * 20));
            } else if (u < floor) {
               float k = (u - slope) / (floor - slope), end = i == 0 ? 0 : 1.3F / d1, on = 1 - (1 - end) * k;
               this.roll(p, b, fx * on, 0, fz * on, -fx, -fz, d0 + d1 * k, i == 0 ? ramp(k, 0.82F, 1) : 0, i == 0 ? 10 * sin(k * 30) * ramp(k, 0.6F, 0.9F) : 0);
            } else {
               float k = (u - floor) / (1 - floor), out = 1.3F / d1 * (1 - k * k);
               float y = stand * ramp(k, 0, 0.7F) + (0.5F + stand * 0.06F) * sin(k * Mth.PI);
               this.roll(p, b, fx * out, y, fz * out, -fx, -fz, d0 + d1 + k, ramp(k, 0.35F, 0.95F), 0);
            }
            continue;
         }
         float late = t - done, ring = (i == 0 ? 11 : 4) * (float)Math.exp(-late / (i == 0 ? 6 : 2.4F)) * sin(late * (1.2F + late * 0.05F));
         float chink = hold(t, 174 + i * 0.35F, 175 + i * 0.35F, 176 + i * 0.35F, 178 + i * 0.35F);
         p.move(b, px, py + 0.05F * chink, 0).turn(b, ring, i * 47 % 360, a + ring * 0.7F);
      }
   }

   private void puddle(DeepArt.Pose p, float age, int state, float t) {
      float lands = Math.abs(state), after = t - lands;
      if (after < 0) {
         p.hide("pool").hide("skin");
         float u = t / lands;
         if (state < 0 || u < 0.3F) {
            p.hide("gob");
         } else {
            float k = (u - 0.3F) / 0.7F;
            p.move("gob", 0, 5.5F * (1 - k * k), 0).turn("gob", 20 * sin(age), age * 8, 0).size("gob", 0.8F + 0.1F * sin(age * 0.9F), 1 + 0.3F * k, 0.8F + 0.1F * sin(age * 1.1F));
         }
         return;
      }
      p.hide("gob");
      float grow = 0.35F + 0.65F * ramp(after, 0, 5) + 0.015F * sin(age * 0.3F);
      p.size("pool", grow, 1, grow).size("skin", 1, 1, 1);
      // while it burns it shines; the skin closes as it stops
      if (after < 59) {
         p.hide("skin");
      } else {
         p.hide("pool").move("skin", 0, -0.05F * ramp(after, 61, 66), 0);
      }
   }

   private void spill(DeepArt.Pose p, int state, float t) {
      for (int i = 0; i < 18; i++) {
         String b = "q" + i;
         float from = state > 5 ? i * 2.2F : i;
         if (i >= state || t < from) {
            p.hide(b);
            continue;
         }
         float u = t - from, way = i * 2.4F + hash(i, 5), far = (state > 5 ? 6 : 3) + (state > 5 ? 8 : 2.4F) * hash(i, 6), stop = 30 + 20 * hash(i, 7);
         float k = Math.min(1, u / stop), d = far * (1 - (1 - k) * (1 - k)), high = (state > 5 ? 0.6F + i * 0.24F : 2.4F) * Math.max(0, 1 - u * u / 60);
         float lie = ramp(u, stop - 5, stop + 3), sink = ramp(t, state > 5 ? 130 : 78, state > 5 ? 156 : 98);
         this.roll(p, b, sin(way) * d, high + 0.35F * Math.abs(sin(u * 0.35F)) * (1 - k) + 0.19F * lie - 0.8F * sink, Mth.cos(way) * d, sin(way), Mth.cos(way), d, lie, 9 * sin(u * 1.4F) * hold(u, stop - 6, stop, stop + 2, stop + 10));
      }
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (mob) {
         case Dross one -> this.dross(one, p, age, act, t, walk, step, dying);
         case Sprue one -> this.sprue(one, p, age, act, t, walk, step, dying);
         case Mould one -> this.mould(one, p, age, act, t, walk, step, dying);
         case Refused one -> this.refused(one, p, age, act, t, walk, step, dying);
         default -> {
         }
      }
   }

   private void dross(Dross mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean set = act == Floor16Mobs.SET, asleep = act == FloorMob.SLEEP;
      float sunk = ease(mob, age, mob.flag(Dross.SWIMS) && dying == 0 ? 1 : 0, 0.12F), breath = set || dying > 0 ? 0 : sin(age * 0.09F);
      float rise = act == Dross.SMEAR ? hold(t, 0, 5, 44, 52) : act == Dross.SLOP || act == Dross.DRAG ? hold(t, 0, 8, 22, 28) : act == FloorMob.REEL ? 0.6F : 0;
      p.move("root", 0, -sunk * (set ? 0.4F : asleep ? 0.74F : 0.62F * (1 - rise)), 0);
      if (asleep && sunk < 0.5F) {
         p.size("root", 1.06F, 0.62F, 1.06F);
      }
      p.size("body", 1 + 0.015F * breath, 1 + 0.04F * breath, 1 + 0.015F * breath);
      for (int i = 0; i < 9; i++) {
         float s = set || dying > 0 ? 0 : sin(age * 0.11F + i * 1.7F);
         p.move("p" + i, 0, 0.012F * s, 0.03F * s + 0.05F * walk * sin(step * 2 + i)).turn("p" + i, 2 * s, 0, 2 * sin(age * 0.07F + i) * (set ? 0 : 1));
      }
      if (act != Dross.DRAG || dying > 0) {
         p.hide("flash");
      }
      if (dying > 0) {
         // it goes flat, and the crust closes over it
         float d = ramp(dying, 0, 0.6F);
         p.size("body", 1 + 0.3F * d, 1 - 0.8F * d, 1 + 0.2F * d).move("root", 0, -0.3F * ramp(dying, 0.75F, 1), 0);
         p.turn("armL", 40 * d, -50 * d, 0).turn("armR", 40 * d, 50 * d, 0).turn("tail", 0, 30 * d, 0).hide("crown");
         for (int i = 0; i < 9; i++) {
            p.size("p" + i, 1 + 0.35F * d, 1, 1 + 0.35F * d);
         }
         if (dying > 0.55F) {
            p.mode("body", 1).mode("armL", 1).mode("armR", 1).mode("foreL", 1).mode("foreR", 1).mode("handL", 1).mode("handR", 1).mode("tail", 1);
         }
         return;
      }
      if (set) {
         // one arm out, as the blow found it
         p.turn("armL", -18, 14, 0).turn("armR", 12, 26, 0).turn("body", -6, 5, 3);
         return;
      }
      float pull = sin(step), lurch = Math.abs(pull);
      p.turn("tail", 0, 8 * sin(age * 0.06F) + 16 * walk * sin(step + 1), 0);
      if (sunk > 0.6F && rise < 0.1F) {
         // it glides: only the crown is seen
         p.turn("armL", 20, -60, 0).turn("armR", 20, 60, 0).turn("body", 0, 6 * walk * sin(step), 5 * sin(age * 0.08F)).move("body", 0, 0.03F * sin(age * 0.13F), 0);
      } else {
         p.turn("body", -3 * lurch * walk, 9 * walk * pull, 3 * walk * pull).move("body", 0, 0.05F * walk * lurch, 0);
         p.turn("armL", -26 * walk * Math.max(0, pull), 14 * walk * pull, 0).turn("foreL", -20 * walk * Math.max(0, pull), 0, 0);
         p.turn("armR", 26 * walk * Math.min(0, pull), 14 * walk * pull, 0).turn("foreR", 20 * walk * Math.min(0, pull), 0, 0);
      }
      switch (act) {
         case FloorMob.WAKE -> {
            float k = hold(t, 0, 8, 12, 20);
            p.turn("body", -26 * k, 6 * sin(t * 1.3F) * k, 0).turn("armL", -50 * k, 0, 0).turn("armR", -50 * k, 0, 0).move("body", 0, 0.12F * k, 0);
         }
         case FloorMob.REEL -> p.turn("body", -14, 7 * sin(t * 0.5F), 16 + 4 * sin(t * 0.7F)).turn("armL", 30, -40, 0).turn("armR", -10, 50, -20);
         case Dross.SLOP -> {
            // it rears, swallows, and heaves
            float up = ramp(t, 0, 11) * (1 - ramp(t, 12, 16)), heave = hold(t, 12, 16, 18, 26);
            p.turn("body", -58 * up + 16 * heave, 0, 4 * sin(t * 1.1F) * up).move("body", 0, 0.3F * up, -0.25F * up);
            p.size("body", 1 + 0.12F * up, 1, 1 - 0.06F * up + 0.14F * heave);
            for (String side : new String[] {"L", "R"}) {
               float k = side.equals("L") ? -1 : 1;
               p.turn("arm" + side, -40 * up + 24 * heave, k * 40 * up, 0).turn("fore" + side, -35 * up, 0, 0);
            }
         }
         case Dross.SMEAR -> {
            // it digs both hands in and gathers itself behind them, then lets the ground go under it
            float dig = ramp(t, 0, 13) * (1 - ramp(t, 17, 20)), run = ramp(t, 17, 20.5F) * (1 - ramp(t, 37, 48)), swim = sin(t * 1.1F) * run, brake = hold(t, 37, 41, 43, 52);
            p.turn("body", 9 * dig - 3 * run - 9 * brake, 9 * swim, 6 * swim).move("body", 0, -0.1F * dig - 0.17F * run, -0.5F * dig + 0.15F * run);
            p.size("body", 1 + 0.1F * dig - 0.12F * run, 1 + 0.12F * dig - 0.26F * run, 1 - 0.16F * dig + 0.3F * run);
            p.turn("tail", 12 * dig, -26 * swim + 5 * sin(t * 1.6F) * dig, 0).size("tail", 1, 1, 1 + 0.8F * run);
            for (String side : new String[] {"L", "R"}) {
               float k = side.equals("L") ? -1 : 1;
               p.turn("arm" + side, -14 * dig + 12 * run + 14 * brake, k * (-14 * dig + 122 * run - 40 * brake), 0).turn("fore" + side, -20 * dig + 14 * run, 0, 0).size("fore" + side, 1, 1, 1 + 0.45F * dig).turn("hand" + side, 26 * dig, 0, 0);
            }
         }
         case Dross.DRAG -> {
            float back = ramp(t, 0, 10) * (1 - ramp(t, 12, 14)), out = ramp(t, 12, 14.5F) * (1 - ramp(t, 17, 26));
            p.turn("body", 10 * back - 12 * out, 0, 0).move("body", 0, 0, -0.35F * back + 0.4F * out);
            for (String side : new String[] {"L", "R"}) {
               float k = side.equals("L") ? -1 : 1;
               p.turn("arm" + side, -34 * back + 14 * out, k * (72 * back - 18 * out), 0).turn("fore" + side, -30 * back + 26 * out, 0, 0).size("fore" + side, 1, 1, 1 + 0.7F * out).turn("hand" + side, -30 * back + 30 * out, 0, 0);
            }
            flash(p, "flash", t, 7, 14);
         }
         default -> {
         }
      }
   }

   private static final String[] SPRUE = {"body", "chest", "head", "armL", "foreL", "armR", "foreR", "legL", "shinL", "legR", "shinR", "rod0", "rod1", "rod2", "spear", "twin", "twinbody"};

   private void sprue(Sprue mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      for (int i = 0; i < 3; i++) {
         if (mob.flag(Sprue.GONE + i)) {
            p.hide("rod" + i);
         }
      }
      boolean twin = mob.form() == Sprue.TWIN;
      if (twin) {
         p.hide("crown").hide("rod0").hide("rod1").hide("rod2");
      } else {
         p.hide("twin").hide("twinbody");
      }
      // the arm it threw is gone, and runs out of the shoulder again thin and soft
      float arm = ease(mob, age, mob.flag(Sprue.ARMLESS) ? 0 : 1, 0.028F);
      if (mob.flag(Sprue.ARMLESS)) {
         p.hide("armL");
      } else if (arm < 1) {
         float thick = Math.max(0.15F, arm * arm), late = 1 - arm;
         p.size("armL", thick, Math.max(0.1F, ramp(arm, 0, 0.7F)), thick).turn("armL", 0, 0, -10 * late * sin(age * 0.5F)).turn("foreL", 14 * late * sin(age * 0.7F), 0, 0);
      }
      if (act != Sprue.ARM || t < 11 || t >= 18 || dying > 0) {
         p.hide("torn");
      }
      if (act != Sprue.BREAK || t < 8 || t >= 22 || dying > 0) {
         p.hide("held");
      }
      if (act != Sprue.THRUST && act != Sprue.BROAD && act != Sprue.RIPOSTE || dying > 0) {
         p.hide("flash");
      }
      if (act == Floor16Mobs.SET) {
         // stopped in the middle of a step, one foot in the air
         float k = (mob.getId() & 1) == 0 ? 1 : -1;
         String a = k > 0 ? "L" : "R", b = k > 0 ? "R" : "L";
         p.hide("pool").turn("leg" + a, -44, 0, 0).turn("shin" + a, 38, 0, 0).turn("leg" + b, 16, 0, 0).turn("shin" + b, 8, 0, 0).turn("body", 7, 0, 3 * k).turn("chest", 4, 14 * k, 0).turn("head", -6, -12 * k, 5);
         p.turn("armL", 24 * k, 0, -8).turn("armR", -24 * k, 0, 8).turn("foreL", -24, 0, 0).turn("foreR", -30, 0, 0).turn("spear", 24 + 24 * k, 0, 0);
         if (dying > 0) {
            // struck while it was set: three clean pieces
            float c = ramp(dying, 0.03F, 0.42F), l = ramp(dying, 0.2F, 0.62F), sink = ramp(dying, 0.82F, 1);
            p.turn("chest", 92 * c * c, 20 * c, 0).move("chest", 0, -1.32F * c * c, 0.55F * c);
            p.turn("body", 0, 0, -64 * l).move("body", -0.3F * l, -0.95F * l * l, 0);
            p.turn("legL", 30 * l, 0, -76 * l).move("legL", -0.2F * l, -1.0F * l * l, 0).turn("legR", -24 * l, 0, 80 * l).move("legR", 0.25F * l, -1.0F * l * l, 0);
            p.move("root", 0, -0.35F * sink, 0);
         }
         return;
      }
      if (dying > 0) {
         // it folds at the knees and runs out
         float k = ramp(dying, 0, 0.4F), run = ramp(dying, 0.3F, 0.85F);
         p.turn("legL", -80 * k, 0, 0).turn("shinL", 125 * k, 0, 0).turn("legR", -76 * k, 0, 0).turn("shinR", 120 * k, 0, 0).move("root", 0, -0.55F * k, 0);
         p.turn("body", 14 * k, 0, 0).turn("chest", 38 * k, 0, 6 * k).turn("head", 34 * k, 0, 0).turn("armL", 10 * k, 0, -14 * k).turn("armR", 10 * k, 0, 14 * k).turn("spear", 60 * k, 0, 0);
         float flat = 1 - 0.95F * run, wide = 1 + 0.5F * run;
         for (String b : new String[] {"body", "legL", "legR"}) {
            p.size(b, wide, flat, wide).move(b, 0, -0.62F * run, 0);
         }
         p.move("pool", 0, 0.55F * k, 0).size("pool", 0.1F + 0.9F * run, 1, 0.1F + 0.9F * run);
         if (run < 0.03F) {
            p.hide("pool");
         }
         if (dying > 0.5F) {
            p.hide("crown");
         }
         if (dying > 0.9F) {
            p.hide("body").hide("legL").hide("legR");
         }
         return;
      }
      p.hide("pool");
      if (act == FloorMob.SLEEP) {
         for (String b : SPRUE) {
            p.mode(b, 1);
         }
         p.turn("head", 26, 0, 0).turn("chest", 6, 0, 0).turn("armL", 0, 0, 6).turn("armR", 0, 0, -6).turn("spear", 62, 0, 0);
         return;
      }
      // walks in stiff half steps: each leg goes at once and is held
      float q = Math.clamp(sin(step) * 2.4F, -1.0F, 1.0F) * walk, lift = Math.max(0, Mth.cos(step)) * walk, stir = sin(age * 0.07F);
      p.turn("legL", -27 * q, 0, 0).turn("legR", 27 * q, 0, 0).turn("shinL", 12 * walk + 24 * lift, 0, 0).turn("shinR", 12 * walk + 24 * Math.max(0, -Mth.cos(step)) * walk, 0, 0);
      p.move("root", 0, -0.05F * Math.abs(q), 0).turn("body", 4 * walk, 0, 2.5F * q).turn("chest", 1.2F * stir, 9 * q, 0).turn("head", 2 * stir, 7 * sin(age * 0.031F) - 6 * q, 0);
      p.turn("crown", 1.5F * sin(age * 0.09F) + 3 * q, 0, 3 * q);
      float ar = -14 + 16 * q, fr = -34;
      p.turn("armL", 20 * q, 0, -7).turn("foreL", -20 - 5 * stir, 0, 0);
      float point = 16;
      switch (act) {
         case FloorMob.WAKE -> {
            // the mould lets go of it: a shudder, and the head comes up
            float k = 1 - ramp(t, 4, 18), shake = hold(t, 2, 6, 12, 18);
            p.turn("head", 26 * k, 14 * shake * sin(t * 2), 0).turn("chest", 6 * k, 6 * shake * sin(t * 1.7F), 0).turn("armL", -40 * shake, 0, -26 * shake).move("root", 0, 0, 0.12F * ramp(t, 10, 20));
            p.turn("legL", -20 * hold(t, 10, 14, 18, 24), 0, 0);
            for (String b : SPRUE) {
               p.mode(b, t < 7 && frac(t * 0.6F) > 0.4F ? 1 : 0);
            }
            point = 62 * k + 16 * (1 - k);
         }
         case FloorMob.REEL -> {
            p.turn("chest", -20, 8 * sin(t * 0.4F), 8 * sin(t * 0.55F)).turn("head", -24, 0, 12).turn("armL", -30, 0, -44).turn("legL", -18, 0, 0).turn("shinL", 26, 0, 0).turn("body", -6, 0, 5 * sin(t * 0.55F));
            ar = 24;
            fr = -20;
            point = 40;
         }
         case Sprue.THRUST -> {
            float back = ramp(t, 0, 9) * (1 - ramp(t, 13.5F, 16)), out = ramp(t, 13.5F, 16) * (1 - ramp(t, 21, 32));
            ar = -14 * (1 - back - out) + 52 * back - 82 * out;
            fr = -34 * (1 - back - out) - 104 * back - 6 * out;
            point = 16 * (1 - Math.min(1, back + out)) + 5 * out;
            p.turn("chest", 16 * out, 28 * back - 30 * out, 0).turn("body", 3 * back + 14 * out, 0, 0).move("root", 0, -0.05F * back - 0.14F * out, 0.1F * out);
            p.turn("legL", 14 * back - 42 * out, 0, 0).turn("shinL", 6 * back + 34 * out, 0, 0).turn("legR", -8 * back + 34 * out, 0, 0).turn("armL", -30 * back + 40 * out, 0, -18 * back - 26 * out).turn("head", -14 * out, -24 * back + 26 * out, 0);
            p.move("spear", 0, 0, 0.55F * out - 0.1F * back);
            flash(p, "flash", t, 9, 16);
         }
         case Sprue.ARM -> {
            // the spear goes in under its own left shoulder, and it leans on it until the arm comes off
            float lever = ramp(t, 0, 7) * (1 - ramp(t, 10.5F, 13)), snap = hold(t, 10, 11.2F, 12, 16), draw = ramp(t, 11, 15) * (1 - ramp(t, 15.5F, 18.5F)), cast = ramp(t, 15.5F, 18.5F) * (1 - ramp(t, 24, 36));
            float all = Math.min(1, lever + draw + cast);
            ar = -14 * (1 - all) - 58 * lever - 158 * draw - 72 * cast;
            fr = -34 * (1 - all) - 74 * lever - 40 * draw - 6 * cast;
            point = 16 * (1 - all) - 30 * lever - 118 * draw + 14 * cast;
            p.turn("armR", 0, 44 * lever, 0).turn("spear", 0, 38 * lever, 0);
            p.turn("chest", 10 * lever - 14 * draw + 26 * cast, 30 * lever - 34 * draw + 30 * cast, 9 * lever * (1 + 0.3F * sin(t * 2.6F)) - 14 * snap).turn("head", 12 * lever - 8 * cast, -34 * lever + 26 * draw - 24 * cast, -14 * snap);
            p.turn("armL", -12 * lever, 0, -34 * lever).turn("body", -4 * draw + 12 * cast, 0, 0).move("root", 0, -0.08F * lever - 0.1F * cast, 0);
            p.turn("legL", -12 * lever - 26 * draw - 34 * cast, 0, 0).turn("shinL", 14 * lever + 30 * draw + 24 * cast, 0, 0).turn("legR", 12 * lever + 14 * draw + 26 * cast, 0, 0);
         }
         case Sprue.GUARD -> {
            // knees bent, the spear across it in both hands
            float k = hold(t, 0, 6, 36, 44), sway = sin(t * 0.22F) * k;
            ar = -14 * (1 - k) - 66 * k;
            fr = -34 * (1 - k) - 52 * k;
            point = 16 * (1 - k) - 24 * k;
            p.turn("armR", 0, 26 * k, 0).turn("spear", 0, 62 * k, 0).turn("armL", -58 * k, -14 * k, 0).turn("foreL", -44 * k, 0, 0);
            p.turn("chest", 7 * k, 16 * k + 4 * sway, 0).turn("head", 6 * k, -16 * k - 4 * sway, 0).move("root", 0.03F * sway, -0.16F * k, 0);
            p.turn("legL", -34 * k, 0, -7 * k).turn("shinL", 42 * k, 0, 0).turn("legR", 6 * k, 0, 9 * k).turn("shinR", 26 * k, 0, 0);
         }
         case Sprue.RIPOSTE -> {
            // out of the guard the spear drops low behind it, and it steps in under the blow
            float g = 1 - ramp(t, 0, 6), back = ramp(t, 1, 8) * (1 - ramp(t, 11, 13.6F)), out = ramp(t, 11, 13.6F) * (1 - ramp(t, 19, 30)), rest_ = 1 - Math.min(1, g + back + out);
            ar = -14 * rest_ - 66 * g + 64 * back - 98 * out;
            fr = -34 * rest_ - 52 * g - 46 * back - 4 * out;
            point = 16 * rest_ - 24 * g + 30 * back - 10 * out;
            p.turn("armR", 0, 26 * g, 0).turn("spear", 0, 62 * g, 360 * ramp(t, 2, 11)).move("spear", 0, 0, 0.6F * out);
            p.turn("chest", 7 * g + 20 * back + 12 * out, 16 * g + 34 * back - 38 * out, 0).turn("head", -14 * back - 10 * out, -16 * g - 30 * back + 34 * out, 0).turn("body", 6 * back + 12 * out, 0, 0);
            p.move("root", 0, -0.16F * g - 0.24F * back - 0.3F * out, 0).turn("armL", -58 * g - 40 * back + 62 * out, 0, -30 * out).turn("foreL", -44 * g - 20 * back, 0, 0);
            p.turn("legL", -34 * g - 46 * back - 62 * out, 0, 0).turn("shinL", 42 * g + 66 * back + 52 * out, 0, 0).turn("legR", 6 * g + 20 * back + 48 * out, 0, 0).turn("shinR", 26 * g + 30 * back + 6 * out, 0, 0);
            flash(p, "flash", t, 5, 13);
         }
         case Sprue.BROAD -> {
            // it turns its back half round, all its spikes out, and comes about
            float spin = go(t, 1, 14, 0, -125) + go(t, 15.5F, 20.5F, 0, 275) + go(t, 24, 34, 0, -150), wide = hold(t, 2, 12, 22, 32);
            p.turn("body", 8 * wide, spin, 0).turn("legL", -12 * wide, 0, -10 * wide).turn("legR", 12 * wide, 0, 10 * wide).move("root", 0, -0.09F * wide, 0);
            p.turn("chest", 14 * wide, 0, 0).turn("armL", -8 * wide, 0, -66 * wide).turn("armR", 0, 0, 66 * wide).turn("foreL", 14 * wide, 0, -10 * wide);
            fr = -34 * (1 - wide) - 10 * wide;
            point = 16;
            flash(p, "flash", t, 10, 18);
         }
         case Sprue.BREAK -> {
            float grip = hold(t, 0, 6, 8, 12), draw = ramp(t, 9, 18) * (1 - ramp(t, 20, 22.5F)), cast = ramp(t, 20, 22.5F) * (1 - ramp(t, 27, 36)), snap = hold(t, 7, 8, 9, 13);
            p.turn("armL", -150 * grip + 26 * draw - 96 * cast, 0, 40 * grip - 50 * draw - 8 * cast).turn("foreL", -70 * grip - 86 * draw + 12 * cast, 0, 0).turn("held", 60 * draw - 10 * cast + 40 * grip, 0, 0);
            p.turn("chest", -8 * draw + 18 * cast, -16 * grip - 34 * draw + 34 * cast, -12 * snap).turn("head", 8 * grip, 24 * draw - 20 * cast, 16 * snap).turn("body", 10 * cast, 0, 0);
            p.turn("legL", -20 * draw - 24 * cast, 0, 0).turn("shinL", 20 * draw + 20 * cast, 0, 0).turn("legR", 16 * draw + 18 * cast, 0, 0);
         }
         default -> {
         }
      }
      p.turn("armR", ar, 0, 7).turn("foreR", fr, 0, 0).turn("spear", -ar - fr + point, 0, 0);
   }

   private void mould(Mould mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float open = 0, lit = 10, lean = 0;
      if (act != Mould.CLAP && act != Mould.SNATCH || dying > 0) {
         p.hide("flashL").hide("flashR");
      }
      if (act != Mould.SPOILT) {
         p.hide("pool");
      }
      if (act != Mould.POUR || t < 24 || t > 46 || dying > 0) {
         p.hide("pour");
      }
      if (dying > 0) {
         // the hinge breaks: one half goes over, then the other, and they lie open to the vault
         float l = ramp(dying, 0.1F, 0.36F), r = ramp(dying, 0.34F, 0.6F);
         l *= l;
         r *= r;
         float bl = 5 * hold(dying, 0.36F, 0.4F, 0.4F, 0.46F), br = 5 * hold(dying, 0.6F, 0.64F, 0.64F, 0.7F);
         p.turn("halfL", 0, -12 * ramp(dying, 0, 0.12F), 90 * l - bl).move("halfL", -0.15F * l, 1.02F * l, 0.5F * l).turn("halfR", 0, 12 * ramp(dying, 0, 0.12F), -90 * r + br).move("halfR", 0.15F * r, 1.02F * r, 0.5F * r);
         p.move("root", 0, -0.5F * ramp(dying, 0.92F, 1), 0).hide("cup");
         if (dying > 0.7F) {
            p.mode("halfL", 1).mode("halfR", 1);
         }
         lit = 10 * (1 - ramp(dying, 0, 0.1F));
         this.lines(p, lit, false);
         return;
      }
      boolean asleep = act == FloorMob.SLEEP;
      // walked like a heavy chest: one lower corner forward, then the other
      float q = sin(step), side = Math.abs(q);
      p.turn("root", 0, 11 * walk * Mth.cos(step), 6.5F * walk * q).move("root", 0, 0.1F * walk * side, 0);
      if (!asleep) {
         open = 1.2F + 0.8F * sin(age * 0.06F);
      }
      switch (act) {
         case FloorMob.SLEEP -> lit = 0;
         case FloorMob.WAKE -> {
            lit = 10 * ramp(t, 4, 24);
            float shake = hold(t, 2, 6, 22, 29);
            open = 7 * shake * Math.abs(sin(t * 0.9F));
            p.turn("root", 0, 3 * shake * sin(t * 1.4F), 2.5F * shake * sin(t * 1.1F));
         }
         case FloorMob.REEL -> {
            open = 24 + 12 * sin(t * 0.3F);
            lean = -8;
            p.turn("root", 0, 0, 5 * sin(t * 0.24F));
         }
         case Mould.CLAP -> {
            float wide = ramp(t, 0, 19), shut = ramp(t, 23.6F, 26), hop = hold(t, 24, 26, 27, 34);
            open = 78 * wide * (1 - shut * shut) + 6 * hold(t, 26, 27.5F, 28, 32);
            lean = -9 * wide * (1 - shut) + 11 * hop;
            p.move("root", 0, 0.12F * hold(t, 22, 24, 24, 26), 0.35F * hop);
            flash(p, "flashL", t, 16, 25);
            flash(p, "flashR", t, 16, 25);
         }
         case Mould.SNATCH -> {
            // it opens like a pair of arms, comes on, and shuts; and if somebody is in it the light climbs
            float wide = ramp(t, 0, 17), shut = ramp(t, 23, 25.5F), in = ramp(t, 27, 53);
            boolean full = mob.flag(Mould.FULL);
            open = 96 * wide * (1 - shut * shut) + 5 * hold(t, 25, 26.5F, 27, 31);
            lean = 6 * wide * (1 - shut) + 9 * hold(t, 24, 26, 27, 34);
            lit = full ? 10 * in : 10;
            float rattle = full ? 1 : 0;
            p.turn("root", 0, rattle * 2.2F * sin(t * 1.9F), rattle * 3.2F * sin(t * 1.3F)).move("root", 0, 0.16F * hold(t, 20, 22, 23, 25), 0);
            if (t < 24) {
               p.turn("root", 0, 2.5F * wide * sin(t * 0.9F), 0);
            }
            flash(p, "flashL", t, 13, 24);
            flash(p, "flashR", t, 13, 24);
         }
         case Mould.SPEWS -> {
            open = 104 * ramp(t, 0, 4) * (1 - ramp(t, 28, 42)) + 7 * hold(t, 3, 5, 6, 14) * sin(t * 1.6F);
            lean = -10 * hold(t, 0, 3, 6, 14) + 5 * hold(t, 11, 15, 18, 26);
         }
         case Mould.TOPPLE -> {
            // it rocks back on its heel, hangs, and goes over on its face; then it draws its foot up to its head
            float back = ramp(t, 0, 17) * (1 - ramp(t, 19, 23)), over = ramp(t, 19, 28), up = ramp(t, 44, 63);
            over = over * over * over * (1 - up);
            float jolt = 5 * hold(t, 28, 30, 30, 34);
            lean = -15 * back + 88 * over - jolt;
            open = 2 + 9 * hold(t, 27, 29, 31, 40);
            p.turn("root", 0, 0, 2.2F * back * sin(t * 1.2F) + 5 * hold(t, 46, 50, 56, 62) * sin(t * 0.6F));
            p.move("body", 0, 0, 0.6F * (1 - Mth.cos(lean * Mth.DEG_TO_RAD)));
         }
         case Mould.JAMMED -> {
            open = 58 + 9 * Math.abs(sin(t * 0.8F)) * (1 - ramp(t, 30, 38)) - 57 * ramp(t, 34, 40);
            lean = -6 * (1 - ramp(t, 30, 40));
            p.turn("root", 0, 4 * sin(t * 1.1F) * (1 - ramp(t, 24, 40)), 0);
         }
         case Mould.POUR -> {
            float k = ramp(t, 2, 24) * (1 - ramp(t, 42, 52));
            lean = 31 * k;
            open = 5 * k;
            p.move("body", 0, 0.12F * k, -0.35F * k);
            float far = go(t, 24, 34, 0.55F, 8.2F), thin = 1 - ramp(t, 36, 46);
            p.size("pour", 0.2F + 0.8F * thin, 1, far);
         }
         case Mould.CASTS -> {
            // the light climbs with the hammer's clock: full, it is ready
            lit = 10 * Math.clamp(beat / Floor16Gold.BEAT, 0.0F, 1.0F);
            float heat = lit / 10;
            open = 0;
            p.turn("root", 0, 0.8F * heat * sin(age * 1.7F), 0.9F * heat * sin(age * 2.1F));
         }
         case Mould.OPENS -> open = 84 * ramp(t, 3, 15) * (1 - ramp(t, 28, 40)) + 4 * hold(t, 14, 16, 18, 22) * sin(t * 2);
         case Mould.SPOILT -> {
            lit = 10 * (1 - ramp(t, 0, 16));
            open = 15 * hold(t, 0, 4, 28, 40) + 3 * sin(t * 0.9F) * (1 - ramp(t, 20, 36));
            lean = 7 * hold(t, 2, 10, 28, 40);
            p.turn("root", 0, 0, 5 * sin(t * 0.35F) * (1 - ramp(t, 24, 40)));
            float pool = ramp(t, 2, 20);
            p.size("pool", pool, 1, pool).move("pool", 0, -0.09F * ramp(t, 32, 40), 0);
         }
         default -> {
         }
      }
      p.turn("body", lean, 0, 0).move("body", 0, lean < 0 ? 0.6F * sin(-lean * Mth.DEG_TO_RAD) : 0.6F * sin(lean * Mth.DEG_TO_RAD), 0);
      p.turn("halfL", 0, -open, 0).turn("halfR", 0, open, 0);
      if (asleep) {
         p.mode("cup", 1);
      }
      this.lines(p, lit, open > 9);
   }

   /** The line of light down a mould's front, lit from the foot up to here. Open, its two halves show their own. */
   private void lines(DeepArt.Pose p, float lit, boolean open) {
      for (int i = 0; i < 10; i++) {
         if (open) {
            p.hide("line" + i);
         } else if (i >= lit) {
            p.mode("line" + i, 1);
         }
      }
   }

   private void refused(Refused mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      boolean noL = mob.flag(Refused.NO_LEFT), noR = mob.flag(Refused.NO_RIGHT), left = mob.flag(Refused.LEFT);
      for (int i = 0; i < 3; i++) {
         p.size("air" + i, 1, 0.7F + 0.35F * sin(age * 0.33F + i * 2), 1).turn("air" + i, 6 * sin(age * 0.21F + i), 0, 7 * sin(age * 0.27F + i * 3));
         if (mob.flag(Refused.HOOPLESS)) {
            p.hide("hip" + i);
         }
      }
      if (act != Refused.LONG || dying > 0) {
         p.hide("flashL").hide("flashR");
      }
      if (act != Refused.ANVILS || dying > 0) {
         p.hide("anvil");
      }
      // how far apart the crowns of each arm hang, and how loosely
      float sl = 0.006F * sin(age * 0.1F), sr = 0.006F * sin(age * 0.1F + 1), loose = 0;
      float al = 0, ar = 0, fl = -14, fr = -14, zl = -5, zr = 5, yl = 0, yr = 0, chest = 0, body = 0;
      if (dying > 0) {
         // from the feet up: what it stood on is gone first
         float legs = ramp(dying, 0, 0.28F), trunk = ramp(dying, 0.24F, 0.52F), top = ramp(dying, 0.46F, 0.74F), last = ramp(dying, 0.7F, 0.86F);
         p.size("legL", 1, 1 - 0.98F * legs, 1).size("legR", 1, 1 - 0.98F * legs, 1).move("legL", -0.3F * legs, -2.0F * legs, 0).move("legR", 0.3F * legs, -2.0F * legs, 0);
         p.move("body", 0, -2.0F * legs * legs, 0).size("body", 1, 1 - 0.1F * trunk, 1);
         p.move("chest", 0, -0.75F * trunk * trunk, 0).turn("chest", 10 * trunk, 0, 8 * trunk).size("colL", 1, 1 - 0.96F * top, 1).size("colR", 1, 1 - 0.96F * top, 1);
         p.move("neck", 0, -1.2F * top * top, 0).turn("head", 30 * last, 60 * last, 50 * last).move("head", 0.5F * last, -0.5F * last, 0.5F * last);
         loose = legs;
         sl = sr = 0.06F * legs;
         al = ar = 14 * trunk;
         zl = -5 - 40 * trunk;
         zr = 5 + 40 * trunk;
         for (int i = 0; i < 10; i++) {
            if (dying > 0.42F + i * 0.03F) {
               p.hide("aL" + (9 - i)).hide("aR" + (9 - i));
            }
         }
         if (dying > 0.56F) {
            p.hide("armL").hide("armR");
         }
         if (legs >= 1) {
            p.hide("legL").hide("legR");
         }
         for (int i = 0; i < 3; i++) {
            p.hide("air" + i).hide("hip" + i);
         }
         if (dying > 0.9F) {
            p.move("root", 0, -(dying - 0.9F) * 12, 0);
         }
      } else {
         float q = sin(step), rest = 1 - walk, breath = sin(age * 0.06F);
         p.turn("legL", -24 * walk * q, 0, 0).turn("legR", 24 * walk * q, 0, 0).turn("shinL", 8 * walk + 26 * walk * Math.max(0, Mth.cos(step)), 0, 0).turn("shinR", 8 * walk + 26 * walk * Math.max(0, -Mth.cos(step)), 0, 0);
         p.move("root", 0, -0.09F * walk * Math.abs(q), 0).turn("body", 3 * walk, 5 * walk * q, 3 * walk * q).turn("neck", 1.5F * breath * rest, 0, 2 * sin(age * 0.043F)).turn("head", 3 * walk, 5 * sin(age * 0.027F), 2 * sin(age * 0.05F));
         chest = 3 * walk + 1.4F * breath;
         al = 22 * walk * q;
         ar = -22 * walk * q;
         if (mob.flag(Refused.SAGS)) {
            // the molten gold has its feet
            float s = ease(mob, age, 1, 0.08F);
            p.size("shinL", 1 + 0.2F * s, 1 - 0.32F * s, 1 + 0.2F * s).size("shinR", 1 + 0.2F * s, 1 - 0.32F * s, 1 + 0.2F * s).move("legL", 0, -0.32F * s, 0).move("legR", 0, -0.32F * s, 0).move("body", 0, -0.32F * s, 0);
            chest += 14 * s;
            zl -= 26 * s;
            zr += 26 * s;
            loose = 0.25F * s;
         } else {
            ease(mob, age, 0, 0.08F);
         }
         switch (act) {
            case FloorMob.WAKE -> {
               // the pillar parts: legs, then the trunk's columns, then arms, and at last the crown turns its notch
               float l = 1 - ramp(t, 1, 13), c = 1 - ramp(t, 5, 18), a = 1 - ramp(t, 9, 25);
               p.move("legL", 0.535F * l, 0, 0).move("legR", -0.535F * l, 0.02F * l, 0).move("colL", 0.71F * c, 0, 0).move("colR", -0.71F * c, 0.02F * c, 0);
               p.move("armL", 1.46F * a, 0, 0).move("armR", -1.46F * a, 0.02F * a, 0);
               zl = -5 * (1 - a) - 38 * hold(t, 10, 18, 20, 30);
               zr = 5 * (1 - a) + 38 * hold(t, 10, 18, 20, 30);
               fl = fr = -14 * (1 - a) - 40 * hold(t, 14, 20, 22, 31);
               p.turn("head", 0, 150 * (1 - ramp(t, 17, 30)), 0);
               chest = 9 * hold(t, 2, 10, 14, 24);
               loose = 0.12F * hold(t, 4, 12, 18, 30);
            }
            case FloorMob.REEL -> {
               chest = -17 + 3 * sin(t * 0.3F);
               zl = -24;
               zr = 24;
               al = ar = 16 + 8 * sin(t * 0.4F);
               fl = fr = -6;
               sl = sr = 0.05F;
               loose = 0.35F;
               p.turn("neck", -14, 0, 10 * sin(t * 0.35F)).turn("legL", -14, 0, 0).turn("shinL", 20, 0, 0);
            }
            case Refused.LONG -> {
               // short and thick, then it flies apart along a chain of air, and back
               float draw = ramp(t, 0, 13) * (1 - ramp(t, 18, 20)), out = ramp(t, 18, 20) * (1 - ramp(t, 24, 37)), aim = hold(t, 1, 14, 30, 42);
               boolean stump = left ? noL : noR;
               float s = -0.13F * draw + (stump ? 0.75F : 0.5F) * out, a = -74 * aim + 24 * draw, f = -14 * (1 - aim) - 30 * draw * (1 - out);
               String side = left ? "L" : "R";
               for (int i = 0; i < 10; i++) {
                  p.size("a" + side + i, 1 + 0.13F * draw - 0.1F * out, 1, 1 + 0.13F * draw - 0.1F * out);
               }
               if (left) {
                  sl = s;
                  al = a;
                  fl = f;
                  yl = 12 * aim;
                  zl = -5 * (1 - aim);
                  ar = 26 * aim;
               } else {
                  sr = s;
                  ar = a;
                  fr = f;
                  yr = -12 * aim;
                  zr = 5 * (1 - aim);
                  al = 26 * aim;
               }
               float turn = left ? 1 : -1;
               p.turn("body", 0, turn * (-20 * draw + 24 * out), 0).turn("legL", -16 * aim * turn, 0, 0).turn("legR", 16 * aim * turn, 0, 0).turn("shinL", 12 * aim, 0, 0).turn("shinR", 12 * aim, 0, 0);
               chest = -7 * draw + 12 * out;
               flash(p, "flash" + side, t, 12, 19);
               p.hide("flash" + (left ? "R" : "L"));
            }
            case Refused.ANVILS -> {
               // both arms go into its own trunk, and come out with an anvil
               boolean second = mob.flag(Refused.TWICE) && t > 30;
               float n = second ? t - 30 : t, turn = second ? -1 : 1;
               float take = hold(n, 0, 7, 9, 16), up = ramp(n, 10, 21) * (1 - ramp(n, 25, 28.5F)), cast = ramp(n, 25, 28.5F) * (1 - ramp(n, 34, 47));
               if (second) {
                  // still low from the first
                  cast = Math.max(cast, 1 - ramp(n, 0, 7));
               }
               al = ar = -62 * take - 170 * up - 58 * cast;
               fl = fr = -14 - 56 * take - 12 * up + 6 * cast;
               yl = 34 * take + 9 * up;
               yr = -34 * take - 9 * up;
               zl = -5 + 9 * up - 10 * cast;
               zr = 5 - 9 * up + 10 * cast;
               sl = sr = 0.045F * up + 0.05F * cast;
               chest = 12 * take - 17 * up + 30 * cast;
               p.move("colL", -0.16F * take, 0, 0).move("colR", 0.16F * take, 0, 0);
               p.turn("body", -5 * up + 14 * cast, turn * (16 * up - 20 * cast), 0).turn("neck", -8 * up - 16 * cast, 0, 0);
               p.turn("legL", -10 * up - 26 * cast, 0, 0).turn("shinL", 14 * up + 26 * cast, 0, 0).turn("legR", 8 * up + 20 * cast, 0, 0);
               if (n < 8 || n >= 28) {
                  p.hide("anvil");
               } else {
                  float k = 0.4F + 0.6F * ramp(n, 8, 15), sag = 0.06F * sin(n * 1.4F) * hold(n, 18, 20, 23, 25);
                  p.size("anvil", k, k, k).move("anvil", 0, 2.75F * ramp(n, 10, 21) + sag, 0.5F * hold(n, 8, 12, 13, 20) + 1.5F * ramp(n, 25, 28)).turn("anvil", 55 * ramp(n, 25, 28), 0, turn * 8 * sin(n * 0.5F));
               }
            }
            case Refused.SCATTER -> {
               if (t >= 20 && t < 38) {
                  p.hide("root");
                  return;
               }
               // it lets go of itself from the feet up; and is put together again as quickly, from the feet too
               float f = t < 30 ? ramp(t, 3, 19) : 1 - ramp(t, 38, 47), legs = ramp(f, 0, 0.55F), trunk = ramp(f, 0.3F, 0.8F), top = ramp(f, 0.5F, 1), hum = hold(t, 0, 3, 14, 19) + hold(t, 45, 47, 48, 60);
               p.size("legL", 1, 1 - 0.95F * legs, 1).size("legR", 1, 1 - 0.95F * legs, 1).move("legL", -0.3F * legs, -1.95F * legs, 0).move("legR", 0.3F * legs, -1.95F * legs, 0);
               p.move("body", 0, -1.95F * legs, 0).size("body", 1 + 0.12F * trunk, 1 - 0.55F * trunk, 1 + 0.12F * trunk);
               p.size("colL", 1, 1 - 0.8F * top, 1).size("colR", 1, 1 - 0.8F * top, 1).move("neck", 0, -0.9F * top, 0).turn("head", 24 * top, 200 * top, 0);
               p.turn("body", 0, 60 * f, 0).move("root", 0.03F * hum * sin(t * 3.1F), 0, 0.03F * hum * sin(t * 2.7F));
               float slam = hold(t, 45, 47, 50, 66);
               al = ar = -34 * hum * (1 - f) - 40 * slam;
               zl = -5 - 62 * f - 20 * slam;
               zr = 5 + 62 * f + 20 * slam;
               fl = fr = -14 - 20 * f;
               sl = sr = -0.12F * f + 0.03F * slam;
               loose = 0.6F * f + 0.2F * slam;
               chest = 22 * slam;
               p.move("root", 0, -0.3F * slam, 0).turn("legL", -26 * slam, 0, -8 * slam).turn("legR", -26 * slam, 0, 8 * slam).turn("shinL", 48 * slam, 0, 0).turn("shinR", 48 * slam, 0, 0);
            }
            case Refused.HOOPS -> {
               float take = hold(t, 0, 8, 10, 16), draw = ramp(t, 10, 19) * (1 - ramp(t, 22, 24.5F)), cast = ramp(t, 22, 24.5F) * (1 - ramp(t, 30, 42));
               al = ar = -16 * take + 34 * draw - 62 * cast;
               fl = fr = -14 - 52 * take - 26 * draw;
               yl = 26 * take;
               yr = -26 * take;
               zl = -5 - 30 * draw - 12 * cast;
               zr = 5 + 30 * draw + 12 * cast;
               chest = 10 * take - 12 * draw + 20 * cast;
               for (int i = 0; i < 3; i++) {
                  // off its hip, and fanned out before it
                  float off = ramp(t, 8, 18);
                  p.move("hip" + i, (i - 1) * 0.5F * off, 0.7F * off - 1.5F * ramp(t, 21, 24), 0.35F * off + 0.7F * ramp(t, 21, 24)).turn("hip" + i, 0, 0, t * 14 * off);
               }
               p.turn("legL", -12 * cast, 0, 0).turn("legR", 12 * cast, 0, 0);
            }
            case Refused.DOWNFALL -> {
               float up = ramp(t, 2, 22) * (1 - ramp(t, 29, 32)), fall = ramp(t, 29, 32) * (1 - ramp(t, 58, 72)), quake = hold(t, 14, 26, 28, 30);
               al = ar = -176 * up - 46 * fall;
               fl = fr = -14 * (1 - up) * (1 - fall) - 6 * fall;
               zl = -5 + 11 * up - 10 * fall;
               zr = 5 - 11 * up + 10 * fall;
               sl = sr = 0.05F * up + 0.02F * quake * sin(t * 3) + 0.12F * fall;
               loose = 0.08F * quake + 0.9F * ramp(t, 31, 34) * (1 - ramp(t, 56, 70));
               chest = -13 * up + 40 * fall;
               p.turn("body", -4 * up + 26 * fall, 0, 0).turn("neck", -10 * up - 34 * fall, 0, 0);
               p.move("root", 0, -0.62F * fall, 0).turn("legL", -44 * fall, 0, -8 * fall).turn("legR", -44 * fall, 0, 8 * fall).turn("shinL", 78 * fall, 0, 0).turn("shinR", 78 * fall, 0, 0);
               p.move("body", 0, 0.05F * up, -0.2F * fall);
            }
            default -> {
            }
         }
      }
      p.turn("chest", chest, 0, 0).turn("body", body, 0, 0);
      p.turn("armL", al, yl, zl).turn("armR", ar, yr, zr).turn("foreL", fl, 0, 0).turn("foreR", fr, 0, 0);
      for (int i = 0; i < 10; i++) {
         // every limb bends like a spine: each crown sits a little askew on the one before
         float jl = loose * (hash(i, 3) - 0.5F), jr = loose * (hash(i, 4) - 0.5F), kl = loose * (hash(i, 7) - 0.5F), kr = loose * (hash(i, 8) - 0.5F), ripple = 2.2F * sin(age * 0.08F + i * 0.7F);
         p.move("aL" + i, jl * 0.6F, -sl * i, kl * 0.6F).move("aR" + i, jr * 0.6F, -sr * i, kr * 0.6F).turn("aL" + i, ripple + kl * 40, 0, jl * 50).turn("aR" + i, ripple + kr * 40, 0, jr * 50);
         if (i >= 5 && noL) {
            p.hide("aL" + i);
         }
         if (i >= 5 && noR) {
            p.hide("aR" + i);
         }
      }
   }
}
