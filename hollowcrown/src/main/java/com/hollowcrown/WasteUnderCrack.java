package com.hollowcrown;

import static com.hollowcrown.WasteUnderKit.FLOOR;
import static com.hollowcrown.WasteUnderKit.ROOF;
import static com.hollowcrown.WasteUnderKit.WATER;
import static com.hollowcrown.WasteUnderKit.along;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * rock-crack: a crag of dark layered rock, split from top to foot. The split goes down into a cave where something very large
 * lay down to die; a second, small cave beside it has grown full of pale crystal.
 */
final class WasteUnderCrack {
   private static final int F = -25;
   private static final int CRACK = 1, CAVE = 2, GLASS = 3, POOL = 4;
   /** The crack's course: x, z, the floor there, half its width. Its mouth lies at the land's own height, see {@link #nearest}. */
   private static final double[][] WAY = {{4, 17, 0, 1.6}, {3, 13, -1, 1.4}, {0, 9, -4, 1.3}, {1.5, 5, -6, 1.3}, {-1, 1, -9, 1.3}, {1, -4, -12, 1.5}, {5.5, -8.5, -16, 1.8}, {10.5, -7, -19, 1.8}, {12.5, -2, -22, 1.8}, {10.5, 3, F, 2}};
   static final int[][] GUARDS = {{6, F + 1, 4}, {-8, F + 1, 0}, {0, F + 1, 9}};

   private WasteUnderCrack() {
   }

   /** The crag's height over the land. */
   private static double crag(WasteUnderKit k, int x, int z) {
      double r = Math.hypot(x / 13.5, (z - 2) / 12.5) + 0.2 * k.patch(x, 0, z, 9);
      double h = 10.5 * (1 - Terrain.smooth(0.35, 1.0, r)) + 2.2 * k.patch(x * 2, 0, z * 2, 7) * (r < 0.9 ? 1 : 0);
      // broken in ledges, higher on the east lip of the split
      return Math.max(0, h + (x > 2 ? 2 * (1 - Terrain.smooth(0.3, 0.9, r)) : 0));
   }

   static void build(WasteUnderKit k) {
      int[][] tops = new int[37][37];
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            int h = (int) Math.round(crag(k, x, z)), g = k.top(x, z);
            tops[x + 18][z + 18] = h > 0 ? g + h : g;
            for (int y = g; h > 0 && y <= g + h; y++) {
               k.set(x, y, z, rock(k, x, y, z));
            }
            if (h > 0) {
               k.set(x, g + h + 1, z, WastePiece.AIR);
               if (h < 9 && k.patch(x, 8, z, 5) > 0.1) {
                  k.set(x, g + h + 1, z, Fill.state(Mat.of(Mat.ASH_LAYERS, 1 + (k.hash(x, 1, z) & 1))));
               }
            }
         }
      }
      // the crack, followed in small steps; open to the sky until it dives under the crag's north side
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            double[] n = nearest(k, x, z);
            if (n[0] > n[2]) {
               continue;
            }
            int floor = (int) Math.round(n[1]), up = n[3] <= 3 ? tops[x + 18][z + 18] + 2 : floor + (n[3] == 4 ? 7 : 5) - (n[0] > n[2] - 0.7 ? 1 : 0);
            for (int y = floor + 1; y <= up; y++) {
               k.p.set(x, k.y0 + y, z, WastePiece.AIR);
               k.dig(CRACK, x, y, z);
            }
         }
      }
      // the great cave
      for (int x = -16; x <= 15; x++) {
         for (int z = -10; z <= 15; z++) {
            double e = Math.pow((x + 0.5) / 14.5, 2) + Math.pow((z - 3) / 11.5, 2) + 0.2 * k.patch(x * 2, 1, z * 2, 9);
            if (e >= 1) {
               continue;
            }
            int up = (int) Math.round(11.5 * Math.sqrt(1 - e) + 1.3 * k.patch(x * 3, 5, z * 3, 7)), low = e > 0.88 ? 2 : e > 0.74 ? 1 : 0;
            if (up - low >= 3) {
               k.box(CAVE, x, F + 1 + low, z, x, F + Math.min(up, 12), z);
            }
         }
      }
      // a pool in its north-west
      for (int x = -14; x <= -4; x++) {
         for (int z = -8; z <= 0; z++) {
            double d = Math.hypot((x + 9) / 4.2, (z + 4) / 3.2) + 0.2 * k.patch(x * 3, 2, z * 3, 5);
            if (d < 1 && k.dug(x, F + 1, z)) {
               k.box(POOL, x, F - (d < 0.6 ? 2 : 0), z, x, F, z);
            }
         }
      }
      // the crystal cave, up a short crawl on the west side
      for (int x = -17; x <= -9; x++) {
         for (int z = 7; z <= 17; z++) {
            double e = Math.pow((x + 13) / 4.4, 2) + Math.pow((z - 13) / 4.4, 2) + 0.15 * k.patch(x * 3, 7, z * 3, 5);
            if (e < 1) {
               int up = (int) Math.round(6.5 * Math.sqrt(1 - e));
               if (up >= 2) {
                  k.box(GLASS, x, F + 3, z, x, F + 2 + Math.min(6, up + 1), z);
               }
            }
         }
      }
      for (int i = 0; i < 5; i++) {
         k.box(CAVE, -10 - i / 3, F + 1 + Math.min(2, i / 2), 7 + i, -8 - i / 3, F + 5, 7 + i);
      }
      k.line((room, x, y, z, face) -> paint(k, room, x, y, z, face));
      walls(k);
      // the ledge that carries the way down along the cave's wall
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            double[] n = nearest(k, x, z);
            int h = (int) Math.round(n[1] - Math.max(0, n[0] - n[2]) * 1.6);
            for (int y = F + 1; n[0] < n[2] + 5 && n[3] >= 5 && y <= h; y++) {
               if (k.dug(x, y, z)) {
                  k.set(x, y, z, y == h ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : rock(k, x, y, z));
               }
            }
         }
      }
      steps(k);
      pool(k);
      beast(k);
      camp(k);
      crystals(k);
      growth(k);
   }

   /** The nearest point of the crack's course: how far, the floor there, half the width, which stretch. */
   private static double[] nearest(WasteUnderKit k, int x, int z) {
      double[] best = {99, 0, 0, 0};
      // the land by the bank stands higher than at the site's middle: the first two stretches run down from it, a step at a time
      double mouth = k.top((int) WAY[0][0], (int) WAY[0][1] + 1);
      for (int i = 0; i + 1 < WAY.length; i++) {
         double[] a = WAY[i], b = WAY[i + 1];
         double from = i == 0 ? mouth : i == 1 ? (mouth + WAY[2][2]) / 2 : a[2], to = i == 0 ? (mouth + WAY[2][2]) / 2 : b[2];
         for (int s = 0; s <= 30; s++) {
            double t = s / 30.0, d = Math.hypot(x - a[0] - (b[0] - a[0]) * t, z - a[1] - (b[1] - a[1]) * t);
            if (d < best[0]) {
               best = new double[] {d, from + (to - from) * t, a[3] + (b[3] - a[3]) * t, i};
            }
         }
      }
      return best;
   }

   /** Beds of dark rock, tilted, one paler seam. */
   private static BlockState rock(WasteUnderKit k, int x, int y, int z) {
      int bed = Math.floorMod((int) Math.floor(y + 0.22 * x + 0.1 * z + 1.4 * k.patch(x, 0, z, 11)), 9);
      return bed <= 2 ? along(Blocks.BASALT, Direction.Axis.Y) : bed == 3 ? Blocks.TUFF.defaultBlockState() : bed <= 5 ? Blocks.BLACKSTONE.defaultBlockState() : bed == 6 ? Blocks.SMOOTH_BASALT.defaultBlockState()
            : bed == 7 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState();
   }

   private static BlockState paint(WasteUnderKit k, int room, int x, int y, int z, int face) {
      double wear = k.patch(x, y, z, 6);
      if (room == GLASS) {
         return (wear > 0.1 ? Blocks.CALCITE : wear > -0.3 ? Blocks.SMOOTH_BASALT : Blocks.DIORITE).defaultBlockState();
      }
      if (room == POOL) {
         return (wear > 0 ? Blocks.CLAY : Blocks.GRAVEL).defaultBlockState();
      }
      if (face == FLOOR) {
         return (wear > 0.3 ? Blocks.GRAVEL : wear > -0.05 ? Blocks.TUFF : wear > -0.4 ? Blocks.COBBLED_DEEPSLATE : Blocks.SMOOTH_BASALT).defaultBlockState();
      }
      return rock(k, x, y, z);
   }

   /** The crag above the land where the crack opens it has no lining of its own; nothing to add, the rock is already there. */
   private static void walls(WasteUnderKit k) {
      // fallen blocks at the foot of the crag
      for (int[] s : new int[][] {{9, 16, 2}, {10, 16, 1}, {9, 17, 1}, {-3, 17, 1}, {-4, 16, 2}, {-15, 8, 1}, {15, 3, 2}, {16, 4, 1}, {-13, -11, 1}}) {
         int t = k.top(s[0], s[1]);
         for (int y = t; y <= t + s[2]; y++) {
            if (k.get(s[0], y, s[1]) == null || k.open(s[0], y, s[1])) {
               k.set(s[0], y, s[1], rock(k, s[0], y, s[1]));
            }
         }
      }
   }

   private static void steps(WasteUnderKit k) {
      // slabs where the way drops, so it can be walked rather than jumped
      for (int x = -17; x <= 17; x++) {
         for (int z = -10; z <= 17; z++) {
            for (int y = F + 2; y <= 0; y++) {
               if (!k.dug(x, y, z) || k.dug(x, y - 1, z) || !k.dug(x, y + 2, z) || !k.dug(x, y + 1, z)) {
                  continue;
               }
               boolean higher = false;
               for (Direction d : Direction.Plane.HORIZONTAL) {
                  int nx = x + d.getStepX(), nz = z + d.getStepZ();
                  higher |= !k.dug(nx, y, nz) && k.dug(nx, y + 1, nz) && k.dug(nx, y + 2, nz) && k.dug(nx, y + 3, nz);
               }
               if (higher && y > F + 2) {
                  k.stand(x, y, z, WasteUnderKit.slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
               }
            }
         }
      }
   }

   private static void pool(WasteUnderKit k) {
      for (int x = -14; x <= -4; x++) {
         for (int z = -8; z <= 0; z++) {
            for (int y = F - 2; y <= F; y++) {
               if (k.dug(x, y, z)) {
                  k.set(x, y, z, WATER);
               }
            }
         }
      }
      k.pickles(-9, F - 2, -4, 4);
      k.pickles(-10, F - 2, -5, 3);
      k.pickles(-8, F - 2, -3, 4);
   }

   /** The bones: it lies on its belly from the west, its head by the east wall, ribs standing round a space one can walk through. */
   private static void beast(WasteUnderKit k) {
      BlockState x_ = along(Blocks.BONE_BLOCK, Direction.Axis.X), y_ = along(Blocks.BONE_BLOCK, Direction.Axis.Y), z_ = along(Blocks.BONE_BLOCK, Direction.Axis.Z);
      // the spine, sagging, broken once
      for (int x = -9; x <= 6; x++) {
         int y = F + (int) Math.round(6.6 - 0.035 * (x - 1) * (x - 1));
         if (x == -5) {
            continue;
         }
         bone(k, x, y, 4, x_);
         if (Math.floorMod(x, 3) == 0) {
            bone(k, x, y + 1, 4, y_);
         }
      }
      // ribs, every third block, two of them snapped
      for (int i = 0; i < 5; i++) {
         int x = -7 + 3 * i, top = F + (int) Math.round(6.6 - 0.035 * (x - 1) * (x - 1)), wide = i == 0 || i == 4 ? 3 : 4;
         for (int s = -1; s <= 1; s += 2) {
            boolean snapped = i == 1 && s > 0 || i == 3 && s < 0;
            for (int d = 1; d < wide; d++) {
               bone(k, x, top - (d > 2 ? 1 : 0), 4 + s * d, z_);
            }
            for (int y = top - 1; y >= F + 1; y--) {
               if (snapped && y < F + 4) {
                  continue;
               }
               bone(k, x, y, 4 + s * (y <= F + 1 ? wide - 1 : wide), y <= F + 1 ? z_ : y_);
            }
         }
      }
      // the tail
      for (int i = 0; i < 4; i++) {
         bone(k, -10 - i, F + 3 - i, 4 - (i + 1) / 2, x_);
      }
      // neck and skull: brow, sockets, a long upper jaw with teeth, the lower jaw dropped
      bone(k, 7, F + 5, 4, x_);
      bone(k, 7, F + 4, 4, x_);
      for (int x = 8; x <= 12; x++) {
         int half = x <= 10 ? 2 : 1;
         for (int z = 4 - half; z <= 4 + half; z++) {
            boolean side = Math.abs(z - 4) == half;
            for (int y = F + 2; y <= F + 5; y++) {
               boolean socket = x == 10 && side && y == F + 4, hollow = !side && y < F + 5 && x > 8;
               boolean roof = y == F + 5 && x > 10;
               if (socket || hollow || roof || y == F + 2 && !(side && x % 2 == 0) || y == F + 2 && x == 8) {
                  continue;
               }
               bone(k, x, y, z, y == F + 2 ? y_ : x_);
            }
            if (x > 10) {
               bone(k, x, F + 4, z, x_);
            }
         }
      }
      k.set(9, F + 1, 4, WasteUnderKit.LAMP);
      k.chest(3, F + 1, 4, Direction.WEST, "vault");
      k.set(4, F + 1, 4, Blocks.BONE_BLOCK);
      k.set(4, F + 1, 5, WasteUnderKit.slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
   }

   private static void bone(WasteUnderKit k, int x, int y, int z, BlockState s) {
      if (k.dug(x, y, z)) {
         k.set(x, y, z, s);
      }
   }

   /** Someone followed the crack down, and stayed. */
   private static void camp(WasteUnderKit k) {
      k.stand(5, F + 1, 11, Blocks.SOUL_CAMPFIRE.defaultBlockState());
      k.stand(3, F + 1, 12, Blocks.GRAY_WOOL.defaultBlockState());
      k.stand(2, F + 1, 12, WasteUnderKit.slab(Blocks.SPRUCE_SLAB, false));
      k.stand(7, F + 1, 12, Blocks.BARREL.defaultBlockState());
      k.stand(3, F + 1, 11, Blocks.SKELETON_SKULL.defaultBlockState().setValue(net.minecraft.world.level.block.SkullBlock.ROTATION, 6));
      int up = F + 1;
      while (!k.dug(6, up, 11)) {
         up++;
      }
      k.chest(6, up, 11, Direction.NORTH, "cache");
   }

   private static void crystals(WasteUnderKit k) {
      // the same crystal has begun to come through the great cave's walls
      for (int[] s : new int[][] {{-13, 5}, {-14, 4}, {-12, 8}, {13, 8}, {12, 9}, {-2, 13}, {0, 14}, {-1, -7}, {1, -7}, {-3, 13}}) {
         int y = F + 1;
         while (y < F + 6 && !k.open(s[0], y, s[1])) {
            y++;
         }
         k.stand(s[0], y, s[1], along(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
         k.stand(s[0], y + 1, s[1], Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.UP));
      }
      // groups of crystal: a pale foot, long needles that give the only light in here
      int[][] at = {{-15, 15, 3}, {-14, 16, 2}, {-16, 13, 2}, {-11, 16, 2}, {-10, 14, 1}, {-15, 10, 1}};
      for (int[] s : at) {
         int y = F + 3;
         while (y < F + 6 && !k.dug(s[0], y, s[1])) {
            y++;
         }
         if (!k.dug(s[0], y, s[1]) || k.dug(s[0], y - 1, s[1])) {
            continue;
         }
         for (int i = 0; i < s[2]; i++) {
            if (k.dug(s[0], y + i, s[1])) {
               k.set(s[0], y + i, s[1], i == s[2] - 1 ? Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.UP) : along(Blocks.QUARTZ_PILLAR, Direction.Axis.Y));
            }
         }
      }
      for (int x = -17; x <= -9; x++) {
         for (int z = 9; z <= 17; z++) {
            int roof = F + 3;
            if (!k.dug(x, roof, z)) {
               continue;
            }
            while (k.dug(x, roof, z)) {
               roof++;
            }
            int n = k.hash(x, 9, z) % 13;
            if (n == 0) {
               k.set(x, roof - 1, z, Blocks.QUARTZ_BLOCK);
            } else if (n == 1) {
               k.set(x, roof - 1, z, Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.DOWN));
            }
         }
      }
      for (int z = 15; z >= 12; z--) {
         if (k.dug(-13, F + 3, z) && !k.dug(-13, F + 2, z)) {
            k.chest(-13, F + 3, z, Direction.NORTH, "rift");
            return;
         }
      }
   }

   private static void growth(WasteUnderKit k) {
      // lichen in bands where water seeps down the walls
      for (int x = -17; x <= 17; x++) {
         for (int z = -17; z <= 17; z++) {
            for (int y = F + 1; y <= -3; y++) {
               if (!k.dug(x, y, z) || !k.open(x, y, z) || k.patch(x * 2, y / 3, z * 2, 7) < 0.42) {
                  continue;
               }
               for (Direction d : Direction.Plane.HORIZONTAL) {
                  if (!k.dug(x + d.getStepX(), y, z + d.getStepZ()) && k.hash(x, y, z) % 3 != 0) {
                     k.lichen(x, y, z, d);
                     break;
                  }
               }
            }
         }
      }
   }
}
