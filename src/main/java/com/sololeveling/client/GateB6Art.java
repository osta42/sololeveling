package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateB6;
import com.sololeveling.GateB6Crowd;
import com.sololeveling.GateB6Gait;
import com.sololeveling.GateB6Goad;
import com.sololeveling.GateB6Harness;
import com.sololeveling.GateB6Shapes;
import com.sololeveling.GateRoll;
import org.joml.Vector3f;

/** The Walking Hill as it is seen: a clear morning going by below, step after step; and the evening in which it may sit down. */
final class GateB6Art extends FloorArt {
   // ---------------------------------------------------------------- its air

   private static float late(float from, float to) {
      return mood() == GateB6.EVENING ? ramp(moodSince(), from, to) : 0.0F;
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   // from straight down to straight up
   private static final int[] CLEAR = {0x9DB48A, 0xE8DDB4, 0xF3E6BC, 0x8CC4E4, 0x3F86C8}, SICK = {0x3A2A22, 0xA8583A, 0xD9804C, 0x9A4038, 0x4E2030}, CLOUD = {0x8A9088, 0x9AA098, 0xA6ACA6, 0x969E9E, 0x7E888C}, GOLD = {0x5E6A48, 0xE0A860, 0xFFCF84, 0x8A7AA0, 0x2A3A6A};

   private static float walked() {
      var mc = net.minecraft.client.Minecraft.getInstance();
      return mc.level == null ? 0 : mc.level.getGameTime() % GateB6Gait.CLOCK + mc.getTimer().getGameTimeDeltaPartialTick(false);
   }

   @Override
   void sky(GateSky sky) {
      float k = late(0, 200);
      int[] from = dark() ? CLOUD : red() ? SICK : CLEAR, now = new int[5];
      for (int i = 0; i < 5; i++) {
         now[i] = GateSky.mix(from[i], GOLD[i], k);
      }
      // it rocks with the land, and is still when the giant is
      sky.roll((float)GateB6Gait.pitch(walked()) * (1 - late(0, 50)));
      sky.dome(now);
      if (k > 0.5F) {
         sky.stars(130, GateSky.mix(0x00FFF4E0, 0x80FFF4E0, ramp(k, 0.5F, 1)), 0.22);
      }
      if (!dark() || k > 0) {
         int sun = red() ? 0xFF7A48 : 0xFFF0C4;
         float there = dark() ? k : 1;
         sky.disc(-128 + 36 * k, 34 - 25 * k, 5 + 2 * k, GateSky.mix(0x00FFFFFF & sun, GateSky.mix(0xFF000000 | sun, 0xFFFFD890, k), there), 26, GateSky.mix(0x00FFFFFF & sun, GateSky.mix(0x90000000 | sun, 0xA0FFB060, k), there));
      }
      int high = dark() ? 0xB0A6ACA6 : red() ? 0x70C06848 : 0x6CFFFFFF, low = dark() ? 0xE09AA098 : red() ? 0x90904432 : 0xA0FFF6E2;
      sky.bank(34, 45, 9, GateSky.mix(high, 0x80FFB890, k), 0.3, 6);
      sky.bank(13, 19, 7, GateSky.mix(low, 0xA0FFC890, k), 0.45, 11);
      sky.bank(-14, 2.5, 3, GateSky.mix(dark() ? 0xF09AA098 : red() ? 0xC0985038 : 0xC8E4DEBC, 0xC0E8B478, k), 0, 3);
   }

   @Override
   int fog() {
      return GateSky.mix(dark() ? 0x9AA098 : red() ? 0xB0644A : 0xDDDCC0, 0xE4B47C, late(0, 200)) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      float k = late(0, 140);
      return dark() ? 10.0F + 50.0F * k : 95.0F;
   }

   @Override
   float fogFar() {
      float k = late(0, 140);
      return dark() ? 62.0F + 160.0F * k : 222.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float k = late(20, 240), r = 0.68F + 0.44F * lit, g = 0.68F + 0.38F * lit, b = 0.72F + 0.16F * lit;
      if (dark()) {
         r = 0.56F + 0.40F * lit;
         g = 0.58F + 0.28F * lit;
         b = 0.62F + 0.06F * lit;
      } else if (red()) {
         r = 0.68F + 0.46F * lit;
         g = 0.48F + 0.24F * lit;
         b = 0.46F + 0.08F * lit;
      }
      colours.set(r + (0.72F + 0.46F * lit - r) * k, g + (0.60F + 0.34F * lit - g) * k, b + (0.54F + 0.10F * lit - b) * k);
   }

   // ---------------------------------------------------------------- who is here

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float own = age + mob.getId() * 17;
      if (mob instanceof GateB6Crowd.Burr) {
         GateB6Moves.burr(p, act, t, own, walk, step, dying);
      } else if (mob instanceof GateB6Crowd.Gadfly) {
         float fast = (float)Math.min(1.0, Math.hypot(mob.getX() - mob.xo, mob.getZ() - mob.zo) * 3.0);
         GateB6Moves.gadfly(p, act, t, own, fast, dying);
      } else if (mob instanceof GateB6Crowd.Hobbler) {
         GateB6Moves.hobbler(p, act, t, own, walk, step / 1.1F, dying, mob.flag(GateB6Crowd.Hobbler.CAUGHT));
      } else if (mob instanceof GateB6Crowd.Farrier) {
         GateB6Moves.farrier(p, act, t, own, walk, step / 1.6F, dying, mob.flag(GateB6Crowd.Farrier.HOLDING));
      } else if (mob instanceof GateB6Goad lord) {
         GateB6Moves.goad(p, act, t, age, walk, step / 1.6F, dying, lord.lasts(), lord.flag(GateB6Goad.LOOSE), lord.flag(GateB6Goad.SINGLE), lord.flag(GateB6Goad.CAUGHT));
      }
   }

   // ---------------------------------------------------------------- what is here

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      float clock = prop.level().getGameTime() % GateB6Gait.CLOCK + partial;
      switch (shape) {
         case "hall" -> hall(p, clock, state, since);
         case "spur" -> spur(p, clock, state, since);
         case "buckle" -> {
            float up = state == 0 ? 0 : ramp(since, 0, 22);
            p.turn("tongue", 0, 0, 84 * up + 5 * hold(since, 20, 24, 25, 34) * up);
            for (int s = 0; s < 2; s++) {
               p.turn(s == 0 ? "chimeR" : "chimeL", 9 * swing(clock) + (state == 1 && since < 80 ? 26 * (1 - since / 80) * sin(since * 0.4F + s) : 0), 0, 0);
            }
         }
         case "stone" -> {
            float grown = ramp(since, 0, 9), far = Math.max(0, since - GateB6Harness.SHOWN) * (float)GateB6Harness.PACE;
            p.size("ball", grown, grown, grown).move("ball", 0, 2.2F * (1 - ramp(since, 2, 12)) + (far == 0 ? 0.05F * Math.abs(sin(since * 1.7F)) : 0), far).turn("ball", (float)Math.toDegrees(far / GateB6Shapes.STONE) + (far == 0 ? 4 * sin(since * 1.1F) : 0), 0, 0);
            if (far > 0 || state == 0) {
               p.hide("lane");
            } else {
               p.size("lane", 3.0F, 1, state * ramp(since, 0, 12));
            }
         }
         case "splinter" -> {
            float k = ramp(since, 0, 6), up = 0.22F * Math.min(2, Math.max(0, state - 1 + k));
            if (state >= 3) {
               float out = ramp(since, 0, 16);
               if (out >= 1) {
                  p.hide("wood");
               } else {
                  p.move("wood", 0, 0.44F + 1.5F * out, 0).turn("wood", 70 * out, 0, 40 * out);
               }
               float grow = ramp(since, 24, 70);
               if (grow <= 0) {
                  p.hide("bloom");
               } else {
                  p.size("bloom", grow, grow, grow);
               }
            } else {
               p.hide("bloom").move("wood", 0, state == 0 ? 0 : up, 0).turn("wood", state == 0 ? 0 : 7 * (1 - k) * sin(since * 2), 0, 0);
            }
         }
         default -> {
         }
      }
   }

   /** Something hung up, that every footfall sets going again. */
   private static float swing(float clock) {
      float t = clock % GateB6Shapes.STEP;
      return sin(t * 0.42F) * (float)Math.exp(-t * 0.05F);
   }

   private static void spur(DeepArt.Pose p, float clock, int state, float since) {
      boolean out = (state & GateB6Harness.OUT) != 0, slack = (state & GateB6Harness.SLACK) != 0, warn = (state & GateB6Harness.WARN) != 0, near = (state & GateB6Harness.NEAR) != 0;
      int blows = state & 7;
      if (!warn) {
         p.hide("glow");
      } else {
         float k = 1 + 0.06F * sin(clock * 0.5F);
         p.size("glow", k, 1, k);
      }
      if (out) {
         // up, over, and down on its side
         float t = Math.min(since, 14) / 14;
         p.move("spur", 0.4F * t, 3.4F * 4 * t * (1 - t) * 0.6F + 0.45F * t, 0.6F * t).turn("spur", 96 * t, 0, 6 * t);
      } else {
         float shake = blows > 0 && since < 14 ? 5 * (1 - since / 14) * sin(since * 1.9F) : 0;
         p.turn("spur", -3.5F * blows + shake, 0, 1.5F * blows).move("spur", 0, 0.16F * blows, 0);
      }
      if (!out && !slack) {
         p.hide("heap");
      }
      double far = near ? Math.hypot(12, 7) : Math.hypot(11, 22), rise = GateB6Shapes.CHAIN - 3.9, sag = (near ? 0.35 : 0.8) + 0.12 * swing(clock);
      for (int i = 0; i < 13; i++) {
         double u = i * 2 / (far + 0.6), w = (i + 1) * 2 / (far + 0.6);
         if (out || slack || u > 0.96) {
            p.hide("k" + i);
            continue;
         }
         double y = rise * u - sag * 4 * u * (1 - u), e = rise * w - sag * 4 * w * (1 - w), jerk = blows > 0 && since < 16 ? 0.18 * (1 - since / 16) * Math.sin(since * 1.6 + i) : 0;
         p.move("k" + i, 0, (float)(y + jerk), 0).turn("k" + i, (float)-Math.toDegrees(Math.atan2(e - y, 2)), 0, 0);
      }
   }

   // ---------------------------------------------------------------- everything over, under and round it

   private static void hall(DeepArt.Pose p, float clock, int state, float since) {
      boolean ending = (state & GateB6.ENDING) != 0, free = (state & GateB6.FREE) != 0;
      double walked = GateB6Gait.walked(clock, ending, since);
      float stride = (float)GateB6Gait.stride(ending, since), risen = (float)GateB6Gait.risen(ending, since), dip = (float)GateB6Gait.dip(walked) * stride, pitch = (float)GateB6Gait.pitch(walked) * stride;
      p.move("land", 0, risen - dip, 0).turn("land", pitch, 0, 0);
      for (int i = 0; i < GateB6Shapes.STRIPS; i++) {
         double z = (i * GateB6Shapes.STRIP + walked * GateB6Shapes.SPEED) % GateB6Shapes.ROUND - GateB6Shapes.ROUND / 2;
         p.move("t" + i, 0, 0, (float)z);
      }
      limbs(p, state, since, walked, stride, risen - dip, ending);
      head(p, clock, since, stride, ending, free, walked);
      for (int i = 0; i < GateB6Shapes.BELLS; i++) {
         p.turn("bell" + i, 13 * swing(clock + i * 0.7F) * stride + 2 * sin(clock * 0.05F + i), 0, 5 * sin(clock * 0.04F + i * 2) * stride);
      }
      for (int i = 0; i < 7; i++) {
         p.turn("rib" + i, 24 + 14 * sin(clock * 0.11F + i * 1.3F), 10 * sin(clock * 0.07F + i), 0);
      }
      birds(p, clock, ending, since);
   }

   // ---------------------------------------------------------------- its limbs

   private static double[] minus(double[] a, double[] b) {
      return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
   }

   private static double[] mix(double[] a, double[] b, double t) {
      return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
   }

   private static double dot(double[] a, double[] b) {
      return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
   }

   /** The rotation of {@link DeepArt.Pose#turn}: about z, then x, then y. Rows of a matrix; angles in radians. */
   static double[][] turned(double x, double y, double z) {
      double a = Math.cos(x), b = Math.sin(x), c = Math.cos(y), d = Math.sin(y), e = Math.cos(z), f = Math.sin(z);
      return new double[][] {{c * e + d * b * f, -c * f + d * b * e, d * a}, {a * f, a * e, -b}, {-d * e + c * b * f, d * f + c * b * e, c * a}};
   }

   static double[][] times(double[][] a, double[][] b) {
      double[][] r = new double[3][3];
      for (int i = 0; i < 3; i++) {
         for (int k = 0; k < 3; k++) {
            r[i][k] = a[i][0] * b[0][k] + a[i][1] * b[1][k] + a[i][2] * b[2][k];
         }
      }
      return r;
   }

   private static double[] times(double[][] a, double[] v) {
      return new double[] {dot(a[0], v), dot(a[1], v), dot(a[2], v)};
   }

   static double[][] flipped(double[][] a) {
      return new double[][] {{a[0][0], a[1][0], a[2][0]}, {a[0][1], a[1][1], a[2][1]}, {a[0][2], a[1][2], a[2][2]}};
   }

   static double[] angles(double[][] r) {
      return new double[] {Math.asin(Math.clamp(-r[1][2], -1.0, 1.0)), Math.atan2(r[0][2], r[2][2]), Math.atan2(r[1][0], r[1][1])};
   }

   static void turn(DeepArt.Pose p, String bone, double[] a) {
      p.turn(bone, (float)Math.toDegrees(a[0]), (float)Math.toDegrees(a[1]), (float)Math.toDegrees(a[2]));
   }

   /** Bends a limb so that its hand is at {@code to}, its elbow towards {@code out}, its hand turned as {@code hand} says. */
   private static void bend(DeepArt.Pose p, int k, double[] to, double[] out, double[][] hand) {
      double b = GateB6Shapes.BONE;
      double[] from = GateB6Shapes.LIMBS[k], way = minus(to, from);
      double far = Math.sqrt(dot(way, way)), d = Math.clamp(far, 6.0, 2 * b - 0.05);
      double[] u = {way[0] / far, way[1] / far, way[2] / far};
      double along = dot(out, u);
      double[] side = {out[0] - u[0] * along, out[1] - u[1] * along, out[2] - u[2] * along};
      double l = Math.sqrt(dot(side, side)), h = Math.sqrt(b * b - d * d / 4);
      double[] one = {(u[0] * d / 2 + side[0] / l * h) / b, (u[1] * d / 2 + side[1] / l * h) / b, (u[2] * d / 2 + side[2] / l * h) / b};
      double[] two = {u[0] * d / b - one[0], u[1] * d / b - one[1], u[2] * d / b - one[2]};
      double[] a = {Math.acos(Math.clamp(-one[1], -1.0, 1.0)), Math.atan2(-one[0], -one[2]), 0};
      double[][] r = turned(a[0], a[1], 0);
      double[] in = times(flipped(r), two), c = {Math.acos(Math.clamp(-in[1], -1.0, 1.0)), Math.atan2(-in[0], -in[2]), 0};
      turn(p, "a" + k, a);
      turn(p, "b" + k, c);
      turn(p, "c" + k, angles(times(flipped(times(r, turned(c[0], c[1], 0))), hand)));
   }

   private static double[] curve(double[] a, double[] over, double[] b, double t) {
      return mix(mix(a, over, t), mix(over, b, t), t);
   }

   private static void limbs(DeepArt.Pose p, int state, float since, double walked, float stride, float land, boolean ending) {
      int side = ending ? 0 : GateB6.side(state);
      float sat = ending ? ramp(since, GateB6Gait.SITS, GateB6Gait.SAT) : 0;
      for (int k = 0; k < 4; k++) {
         double[] from = GateB6Shapes.LIMBS[k], foot = GateB6Gait.foot(k, walked);
         boolean arm = k % 2 == 1;
         double s = from[0] > 0 ? 1 : -1, ground = GateB6Shapes.LAND + 1.6 + land;
         // when it sits, its hands are laid down before it and its knees go out
         double[] to = {from[0] + s * ((arm ? 7 : 5) + (arm ? 4 : 17) * sat), ground + foot[1] * stride, from[2] + (arm ? -3 : 3) + foot[0] * (1 - sat) + (arm ? -14 : -16) * sat};
         double[] out = arm ? new double[] {s * (0.5 + sat), 0.15 + sat, 1} : new double[] {s * (0.35 + 1.2 * sat), 0.3 + sat, -1};
         double lifted = foot[1] / 8.5 * stride, dip = -26 * lifted, yaw = 0, curl = 14 * lifted;
         if (arm && side == (s > 0 ? 1 : 2)) {
            double x = GateB6.handX(state), z = GateB6.handZ(state), t = since;
            double[] over = {s * 60, 20, z - 6}, high = {x + s * 8.6, 13, z}, low = {x + s * 8.6, 6.4 + GateB6Gait.carried(t), z};
            double up = ramp((float)t, 0, GateB6Gait.OVER), back = ramp((float)t, GateB6Gait.LETS + 12, GateB6Gait.AWAY), k1 = up * (1 - back), down = ramp((float)t, GateB6Gait.OVER, GateB6Gait.SHUT) * (1 - ramp((float)t, GateB6Gait.LETS + 2, GateB6Gait.LETS + 16));
            to = mix(curve(to, over, high, k1), low, down * k1);
            out = mix(out, new double[] {s * 1.2, 1.2, 0.35}, ramp((float)k1, 0, 0.5F));
            yaw = s * 90 * k1;
            dip = dip * (1 - k1) + 12 * k1 * (1 - down);
            curl = -14 * k1 + (62 + 14) * ramp((float)t, GateB6Gait.SHUT - 6, GateB6Gait.SHUT + 2) * (1 - ramp((float)t, GateB6Gait.LETS - 1, GateB6Gait.LETS + 5));
         }
         bend(p, k, to, out, turned(Math.toRadians(dip), Math.toRadians(yaw), 0));
         if (arm) {
            String in = "c" + k;
            for (int f = 0; f < 4; f++) {
               p.turn(in + "f" + f, (float)-curl, 0, 0).turn(in + "g" + f, (float)(-curl * 0.9), 0, 0);
            }
            p.turn(in + "t", (float)(-curl * 0.6), 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- its head

   private static void head(DeepArt.Pose p, float clock, float since, float stride, boolean ending, boolean free, double walked) {
      float nod = 1.6F * sin((float)(walked % GateB6Shapes.STRIDE) * 6.2832F / (2 * GateB6Shapes.STEP)) * stride, calm = sin(clock * 0.021F);
      // every now and then it looks back over its shoulder at who is there, as far as the reins allow
      float at = clock % 900, side = (int)(clock / 900) % 2 == 0 ? 1 : -1, look = hold(at, 520, 590, 700, 770) * side;
      float neckX = nod * 0.5F - 2, neckY = look * (free ? 30 : 22), headX = -nod * 0.6F + 2 * calm, headY = look * (free ? 76 : 58), headZ = look * 6, lids = Math.max(blink(clock, 173, 31), blink(clock, 173, 41));
      if (ending) {
         float turn = ramp(since, 62, 128) * (1 - 0.06F * ramp(since, 236, 330)), sunk = ramp(since, 236, 330);
         neckX = nod * 0.5F * (1 - turn) + 9 * sunk;
         neckY = -40 * turn;
         headX = 4 * turn + 6 * sunk + 1.2F * calm;
         headY = -92 * turn;
         headZ = -7 * turn + 5 * sunk;
         lids = Math.max(Math.max(blink(since, 1000, 140), blink(since, 1000, 176)), 0.35F * ramp(since, 230, 262) + 0.65F * ramp(since, 284, 316));
      }
      p.turn("neck", neckX, neckY, 0).turn("skull", headX, headY, headZ);
      float ear = 7 * swing(clock) * stride + 3 * calm + 16 * hold(clock % 260, 200, 204, 206, 214);
      p.turn("earR", 0, 0, ear).turn("earL", 0, 0, -ear).turn("jaw", 1.5F + 1.5F * calm + (ending ? 10 * hold(since, 78, 92, 104, 122) : 0), 0, 0);
      if (lids > 0.01F) {
         p.size("lidR", 1, 1 + 1.75F * lids, 1.05F).size("lidL", 1, 1 + 1.75F * lids, 1.05F).move("lidR", 0, 0, -1.5F * lids).move("lidL", 0, 0, -1.5F * lids);
      }
      if (free) {
         p.hide("reinR").hide("reinL").hide("seatR").hide("seatL");
         return;
      }
      double[] nape = GateB6Shapes.NAPE, skull = {GateB6Shapes.SKULL[0], GateB6Shapes.SKULL[1] + 4, GateB6Shapes.SKULL[2]};
      double[][] n = turned(Math.toRadians(neckX), Math.toRadians(neckY), 0), h = turned(Math.toRadians(headX), Math.toRadians(headY), Math.toRadians(headZ));
      for (int s = -1; s <= 1; s += 2) {
         double[] bit = {s * 12.8 * GateB6Shapes.HEAD, -5.6 * GateB6Shapes.HEAD, -(13.6 + 14) * GateB6Shapes.HEAD}, on = times(h, bit);
         double[] way = minus(new double[] {on[0] + skull[0], on[1] + skull[1], on[2] + skull[2]}, nape), end = times(n, way), from = {s * 14, 6, -52};
         double[] to = {end[0] + nape[0] - from[0], end[1] + nape[1] - from[1], end[2] + nape[2] - from[2]};
         double far = Math.sqrt(dot(to, to));
         // the piece lies along -z
         p.turn(s < 0 ? "reinR" : "reinL", (float)Math.toDegrees(Math.asin(to[1] / far)), (float)Math.toDegrees(Math.atan2(-to[0], -to[2])), 0).size(s < 0 ? "reinR" : "reinL", 1, 1, (float)far);
      }
   }

   private static float blink(float clock, float every, float at) {
      return hold(clock % every, at, at + 3, at + 4, at + 8);
   }

   private static void birds(DeepArt.Pose p, float clock, boolean ending, float since) {
      for (int i = 0; i < GateB6Shapes.BIRDS; i++) {
         String n = "f" + (char)('A' + i);
         int flock = i % 2;
         float way = flock == 0 ? 1 : -1, r = 24 + 7 * sin(i * 2.3F) + 4 * sin(clock * 0.009F + i), a = way * (clock * 0.017F + i * 0.42F + 0.3F * sin(clock * 0.013F + i * 0.7F));
         float x = (flock == 0 ? -16 : 22) + r * (float)Math.cos(a), z = (flock == 0 ? -34 : 6) + r * sin(a), y = 15 + 6 * flock + 4 * sin(clock * 0.02F + i * 1.1F);
         float flap = sin(clock * 0.5F + i * 2) * (sin(clock * 0.045F + i) > -0.2F ? 1 : 0.1F);
         p.move(n, x, y, z).turn(n, -5 * (float)Math.cos(clock * 0.02F + i * 1.1F), (float)Math.toDegrees(-a) + (way < 0 ? 180 : 0), way * 20);
         p.turn(n + "R", 0, 0, 26 * flap).turn(n + "L", 0, 0, -26 * flap).turn(n + "Rt", 0, 0, -20 * flap).turn(n + "Lt", 0, 0, 20 * flap);
      }
   }
}
