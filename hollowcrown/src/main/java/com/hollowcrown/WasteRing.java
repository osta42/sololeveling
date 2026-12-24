package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The wanderer's ring: a sunken fighting ground, 45 across, inside the ribs of something huge; its skull is the north gate. */
final class WasteRing {
   static final double FLOOR = 22.5;
   private static final int DEEP = 4;

   private WasteRing() {
   }

   static void draw(WasteKit k) {
      int f = k.y0 - DEEP;
      ground(k, f);
      // z of each pair of ribs, how much of the west and the east one is left
      double[][] ribs = {{-17, 1, 0.42}, {-11.5, 1, 1}, {-5.8, 0.55, 1}, {5.8, 1, 0.8}, {11.5, 0.9, 1}, {17, 0.35, 0.95}};
      for (double[] r : ribs) {
         rib(k, -1, r[0], r[1]);
         rib(k, 1, r[0], r[2]);
      }
      skull(k, f);
      tail(k);
      k.chest(-4, k.g(-4, -31) + 1, -31, Direction.EAST, "ruin");
      k.chest(29, k.g(29, 13) + 1, 13, Direction.EAST, "cache");
      k.guard(0, f + 1, 0);
      k.guard(-24, k.g(-28, 0) + 1, 0);
      k.guard(28, k.g(28, 0) + 1, 0);
      k.guard(0, k.g(0, 29) + 1, 29);
      for (int x = -23; x <= 23; x++) {
         for (int z = -23; z <= 23; z++) {
            if (Math.hypot(x, z) < 23) {
               k.keep(x, z);
            }
         }
      }
      k.drifts(0.9);
   }

   private static BlockState bone(WasteKit k, int x, int y, int z, Direction.Axis grain) {
      double n = k.noise(x + y * 0.8, z - y * 0.6, 3.6, 21) + 0.3 * (k.chance(x, y, z) - 0.5);
      return n > 0.45 ? Blocks.CALCITE.defaultBlockState() : n < -0.5 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : WasteKit.log(Blocks.BONE_BLOCK, grain);
   }

   /** Level dark ground, trodden hard, and broken ledges up to the flats all the way round, so no fighter is ever shut in. */
   private static void ground(WasteKit k, int f) {
      WasteKit.Stuff floor = k.worn(Blocks.TUFF, Blocks.TUFF, Blocks.ANDESITE, Blocks.GRAVEL), kerb = k.worn(Blocks.DEEPSLATE_TILES, Blocks.COBBLED_DEEPSLATE, Blocks.BLACKSTONE);
      for (int x = -34; x <= 34; x++) {
         for (int z = -34; z <= 34; z++) {
            double d = Math.hypot(x, z), a = Math.atan2(z, x);
            int g = k.g(x, z);
            // the ways in: broad ramps at the four quarters and two more between them
            double way = 9;
            for (double w : new double[] {0, 90, 180, 270, 45, 225}) {
               way = Math.min(way, d * Math.abs(Math.sin((a - Math.toRadians(w)) / 2)) * 2);
            }
            boolean ramp = way < 3.2;
            double e = d + (ramp ? 0 : 0.9 * k.noise(x, z, 6, 22));
            if (e >= 30.5) {
               continue;
            }
            double rise = e <= FLOOR ? 0 : ramp ? (e - FLOOR) / 1.75 : (e - FLOOR) / 1.35;
            int step = (int) Math.ceil(rise);
            int y = Math.min(g, f + step);
            if (y < g || d <= FLOOR + 0.5) {
               k.foot(x, z, y, step == 0 ? floor : ramp ? k.worn(Blocks.TUFF_BRICKS, Blocks.TUFF, Blocks.GRAVEL) : kerb);
               k.clear(x, z, y + 1, Math.max(g, y) + 2);
               boolean next = Math.ceil(ramp ? (e - 1 - FLOOR) / 1.75 : (e - 1 - FLOOR) / 1.35) < step;
               if (step > 0 && next && (ramp || k.noise(x, z, 4, 23) < 0.35)) {
                  Direction up = Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH;
                  k.set(x, y, z, WasteKit.stair(ramp ? Blocks.TUFF_BRICK_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS, up));
               }
            }
            if (d <= FLOOR) {
               mark(k, x, f, z, d, a);
            }
         }
      }
   }

   /** Set in the floor: a worn double circle, and long sweeps where something heavy has turned round and round. */
   private static void mark(WasteKit k, int x, int f, int z, double d, double a) {
      double worn = k.noise(x, z, 5, 24);
      if ((Math.abs(d - 20.5) < 0.6 || Math.abs(d - 8) < 0.55) && worn < 0.25) {
         k.set(x, f, z, k.worn(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES));
      }
      for (int i = 0; i < 4; i++) {
         double from = 0.9 + i * 1.7, turn = a - from;
         turn -= 2 * Math.PI * Math.floor(turn / (2 * Math.PI));
         double line = 10.5 + i * 1.3 + 2.6 * turn;
         if (turn < 1.5 && (Math.abs(d - line) < 0.42 || Math.abs(d - line - 1.7) < 0.42 || Math.abs(d - line - 3.4) < 0.4) && d < 20) {
            k.set(x, f, z, Blocks.BLACKSTONE);
         }
      }
   }

   private static void rib(WasteKit k, int side, double z, double left) {
      double base = Math.sqrt(29.5 * 29.5 - z * z);
      int g = k.g((int) Math.round(side * base), (int) Math.round(z));
      double high = 21 - 0.25 * Math.abs(z);
      WasteKit.Curve c = t -> {
         // out and up from the ground, then over towards the middle
         double w = t * Math.PI * 0.62;
         return new double[] {side * (base - 1 + 2.2 * Math.sin(w * 1.6) - 13 * Math.pow(1 - Math.cos(w), 1.35) / 1.5), g - 3 + (high + 3) * Math.sin(w) / Math.sin(Math.min(w, Math.PI / 2)) * Math.sin(Math.min(w, Math.PI / 2)),
               z + z * 0.12 * t, 1.95 - 1.15 * t};
      };
      k.tube(c, 0, left, (x, y, zz) -> bone(k, x, y, zz, y < g + high * 0.75 ? Direction.Axis.Y : Direction.Axis.X));
      if (left < 0.9) {
         // the end that broke off lies outside, half under the ash
         double from = side * (base + 1), zz = z + (z > 0 ? 2.5 : -2.5);
         k.tube(t -> new double[] {from + side * 2 * t, g + 0.4 + 1.6 * Math.sin(t * Math.PI), zz + (z > 0 ? 1 : -1) * 7 * t - (z > 0 ? 3 : -3), 1.3 - 0.6 * t}, 0, 1, (x, y, q) -> bone(k, x, y, q, Direction.Axis.Z));
      }
   }

   /** A long horned skull, jaws towards the ring. The way in runs up between its teeth and out at the back. */
   private static void skull(WasteKit k, int f) {
      double cy = f + 10.5, cz = -27.5;
      for (int x = -9; x <= 9; x++) {
         for (int z = -34; z <= -17; z++) {
            for (int y = k.y0 - 4; y <= f + 18; y++) {
               double ax = Math.abs(x);
               double brain = Math.pow(ax / 7.2, 2.4) + Math.pow(Math.abs(y - cy) / 6.4, 2.4) + Math.pow(Math.abs(z - cz) / 6.3, 2.4);
               // the snout runs out over the ledges and droops a little
               double s = (z + 25) / 7.5, half = 5.2 - 1.9 * s, roof = f + 13.5 - 3.6 * s;
               boolean snout = s > -0.2 && s <= 1 && ax <= half && y <= roof - 0.35 * Math.max(0, ax - half + 2) * 2 && y >= f + 7 - 0.4 * s;
               boolean brow = Math.hypot(ax - 4.4, y - f - 14.2) < 1.7 && z >= -26 && z <= -22;
               boolean eye = Math.pow((ax - 5.2) / 2.4, 2) + Math.pow((y - f - 11.4) / 1.9, 2) + Math.pow((z + 23.6) / 2.3, 2) < 1;
               boolean nostril = Math.hypot(ax - 1.4, y - f - 9.6) < 1.0 && z >= -19;
               boolean hollow = Math.pow(ax / 5.2, 2) + Math.pow((y - cy + 0.5) / 4.4, 2) + Math.pow((z - cz) / 4.6, 2) < 1;
               boolean cheek = ax >= 5 && ax <= 6.4 && y >= k.g(x, z) - 1 && y < f + 9 && z >= -29 && z <= -26;
               boolean throat = ax <= 2.6 && y <= f + 8.3 - (ax > 1.6 ? 1 : 0);
               if ((brain < 1 || snout || brow || cheek) && !eye && !nostril && !hollow && !throat) {
                  k.set(x, y, z, bone(k, x, y, z, Direction.Axis.Z));
               }
            }
         }
      }
      BlockState tooth = WasteKit.log(Blocks.BONE_BLOCK, Direction.Axis.Y);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 4; i++) {
            int z = -18 - 2 * i, x = side * (int) Math.round(3.1 + 0.5 * i);
            int len = i == 0 ? 4 : i == 2 ? 2 : 3;
            for (int h = 0; h < len; h++) {
               k.set(x, f + 6 - h, z, h == len - 1 ? Blocks.DIORITE_WALL.defaultBlockState() : tooth);
            }
         }
         int s = side;
         // lower jaw, fallen open and sunk to either side of the way
         k.tube(t -> new double[] {s * (6 - 0.6 * t), k.g(s * 6, -28) + 0.2 - 2.4 * t, -28 + 6 * t, 1.4 - 0.4 * t}, 0, 1, (x, y, z) -> bone(k, x, y, z, Direction.Axis.Z));
         // horns: back, out, up and forward again; the east one is broken
         k.tube(t -> new double[] {s * (5 + 11 * Math.sin(t * 1.9)), f + 14.5 + 11 * t * t + 2 * t, -28.5 - 3.2 * Math.sin(t * Math.PI) + 6 * t * t, 2.1 - 1.5 * t}, 0, side < 0 ? 1 : 0.5,
               k.worn(Blocks.SMOOTH_BASALT, Blocks.DEEPSLATE, Blocks.SMOOTH_BASALT));
      }
   }

   /** Backbones, half sunk, lead off to the south beside the way in. */
   private static void tail(WasteKit k) {
      double[][] at = {{6.5, 27, 2.6}, {7.8, 31, 2.1}, {-7, 28, 1.7}};
      for (double[] b : at) {
         int g = k.g((int) b[0], (int) b[1]);
         for (int x = (int) (b[0] - 4); x <= b[0] + 4; x++) {
            for (int z = (int) (b[1] - 3); z <= Math.min(34, b[1] + 3); z++) {
               for (int y = g - 2; y <= g + 7; y++) {
                  double dx = x - b[0], dz = z - b[1], dy = y - g - 1;
                  boolean body = dx * dx + dy * dy < b[2] * b[2] && Math.abs(dz) < 1.7, wing = Math.abs(dy) < 0.8 && Math.abs(dx) < b[2] + 1.7 && Math.abs(dz) < 0.8;
                  boolean spine = Math.abs(dx) < 0.7 && dy > 0 && dy < b[2] + 2.6 && Math.abs(dz + 0.3 * dy) < 1;
                  if (body || wing || spine) {
                     k.set(x, y, z, bone(k, x, y, z, Direction.Axis.Z));
                  }
               }
            }
         }
      }
      // teeth of dark rock stand between the ribs' ends and the skull and beside the south way
      double[][] teeth = {{-20, -22, 8}, {20, -22, 10}, {-13, 25, 9}, {15, 24, 7}, {-20, 21, 6}, {22, 20, 5}};
      for (double[] t : teeth) {
         double l = Math.hypot(t[0], t[1]);
         int g = k.g((int) t[0], (int) t[1]);
         k.slabStone(t[0], g - 3, t[1], -0.28 * t[0] / l, 1, -0.28 * t[1] / l, t[2] + 3, 1.9, 1.5, 0.25, Math.atan2(t[1], t[0]) + 1.4, (along, a, b, x, y, z) -> Math.abs(a) + Math.abs(b) > 1.6 ? null
               : (along * 6 + a * 0.4) % 2 < 1 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState());
      }
   }
}
