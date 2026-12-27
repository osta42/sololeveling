package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The Mushroom Parish in real blocks: a hollow with a village in it, eight great caps over the roofs, and a church the
 * greatest of them has grown up through. The hunters come in above and look down over it.
 */
final class GateD3Place {
   /** Hunters' feet in the hollow; the middle of the churchyard and how wide it is. */
   static final int V = -4, YARD = -10;
   static final double ROUND = 16.0;
   static final int WEST = -37, EAST = 37, NORTH = -52, SOUTH = 42;
   /** The church: its front, half its width, its far end; where the great stem stands. */
   static final int FRONT = -27, NAVE = 6, APSE = -46, STEM = -37;
   /** The tower: its middle, half its width, how high its walls and the tip of its spire are. */
   static final int TOWER_X = -11, TOWER_Z = -31, TOWER = 3, BELFRY = 15, TIP = 38;

   /** A great cap: where, its stem's radius, how high over the hollow its gills are, its radius, how it is coloured. */
   record Cap(int x, int z, double stem, int high, int wide, int kind) {
      int under() {
         return V + this.high;
      }

      /** How much the dome rises over the rim. */
      double dome() {
         return this.wide * 0.56;
      }

      /** The height of the gills here: they arch up to the stem. */
      int gills(double d) {
         return this.under() + (int)Math.round(2.4 * (1.0 - Math.pow(d / this.wide, 2)));
      }
   }

   static final int WINE = 0, TAN = 1, CREAM = 2;
   /** The first is the great one. */
   static final List<Cap> CAPS = List.of(new Cap(0, STEM, 3.4, 23, 14, WINE), new Cap(-15, 13, 2.2, 14, 9, TAN), new Cap(18, 12, 2.0, 18, 8, WINE), new Cap(-27, -9, 2.5, 20, 9, WINE),
      new Cap(27, -13, 2.4, 16, 9, TAN), new Cap(22, 33, 2.1, 13, 8, WINE), new Cap(-23, 32, 2.2, 17, 9, CREAM), new Cap(24, -38, 2.3, 21, 9, CREAM));

   /** Pennants on poles: x, z. They stream with the wind. The first eight stand round the yard. */
   static final double[][] PENNANTS = {{15.2, -10}, {10.8, 0.6}, {-10.8, 0.6}, {-15.2, -10}, {-11.4, -20.6}, {11.4, -20.6}, {5.4, 6.6}, {-5.4, 6.6}, {4.4, 19.4}, {-4.4, 31.0}};
   /** Cottages, by arrangement: x and z of the middle, half the width, half the depth, the way the door looks (0 south, 1 west, 2 north, 3 east). */
   static final int[][][] COTTAGES = {{{-19, 20, 4, 3, 3}, {-20, 6, 3, 4, 3}, {11, 20, 4, 3, 0}, {20, 19, 3, 3, 1}, {10, 10, 3, 3, 1}}, {{-10, 20, 4, 3, 0}, {-20, 6, 3, 4, 3}, {19, 20, 4, 3, 1}, {8, 11, 3, 3, 1}, {-7, 10, 3, 3, 3}}};
   static final double[][] WELL = {{-3.5, 13.5}, {1, 18}};
   /** Ripe caps, by arrangement: x, z. The first six stand round the yard, the rest in the lanes. */
   static final double[][][] RIPE = {{{9.4, -4.6}, {-9.4, -4.6}, {-10.6, -14.6}, {10.6, -14.6}, {3.8, -19.6}, {-3.8, -1.0}, {-10.5, 10.8}, {5.2, 14.6}, {-8.4, 19.0}}, {{9.4, -4.6}, {-9.4, -4.6}, {-10.6, -14.6}, {10.6, -14.6}, {-3.8, -19.6}, {3.8, -1.0}, {13.4, 15.6}, {1.6, 9.6}, {-13.4, 16.6}}};
   /** Who sleeps: x, z, yaw. */
   static final double[][] SLEEPER = {{-21.6, 14.2, 300}, {21.8, 13.6, 60}};
   private static final double[][][] WAY = {{{0, 42}, {0, 31}, {0, 20}, {-3, 16}, {-6, 11}, {0, 5}, {0, -26}}, {{0, 42}, {0, 31}, {0, 21}, {5, 16}, {2.6, 11}, {0, 5}, {0, -26}}};

   private GateD3Place() {
   }

   // ---------------------------------------------------------------- the lie of the land

   /** How far outside what hunters may walk on; 0 or less inside. */
   static double out(double x, double z) {
      double yard = Math.hypot(x, z - YARD) - ROUND - 0.6;
      double dx = Math.abs(x) - 23.0, dz = Math.abs(z - 14.0) - 9.0;
      double village = Math.max(dx, dz) <= 0 ? Math.max(dx, dz) : Math.hypot(Math.max(0, dx), Math.max(0, dz));
      double lx = Math.abs(x) - 6.0, lz = Math.abs(z - 29.0) - 11.5;
      double lane = Math.max(lx, lz) <= 0 ? Math.max(lx, lz) : Math.hypot(Math.max(0, lx), Math.max(0, lz));
      return Math.min(yard, Math.min(village, lane));
   }

   static boolean inside(double x, double z) {
      return out(x, z) <= 0;
   }

   static double noise(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (Sculpt.hash(i, j, seed) * (1 - u) + Sculpt.hash(i + 1, j, seed) * u) * (1 - w) + (Sculpt.hash(i, j + 1, seed) * (1 - u) + Sculpt.hash(i + 1, j + 1, seed) * u) * w;
   }

   static double path(double x, double z, int arrangement) {
      double[][] way = WAY[arrangement];
      double best = 99.0;
      for (int i = 0; i + 1 < way.length; i++) {
         double ax = way[i][0], az = way[i][1], bx = way[i + 1][0] - ax, bz = way[i + 1][1] - az;
         double t = Math.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0.0, 1.0);
         best = Math.min(best, Math.hypot(x - ax - bx * t, z - az - bz * t));
      }
      return best;
   }

   /** The ground in halves of a block: where feet stand. */
   static int halves(int x, int z) {
      double lane = V * Math.clamp((32.0 - z) / 11.0, 0.0, 1.0);
      if (Math.abs(x) <= 7 && z > 20) {
         return (int)Math.round(lane * 2.0);
      }
      double off = Math.max(0.0, out(x, z) - 0.5);
      double y = (z > 23 ? lane : V) + off * (0.42 + 0.5 * noise(x, z, 6, 3)) + (off > 1 ? 1.6 * noise(x, z, 4, 11) : 0);
      // behind the church and past the rim it falls away again, so nobody sees an edge standing up
      y = Math.min(y, 5.0 + 2.0 * noise(x, z, 5, 13));
      return 2 * (int)Math.floor(y + 0.5);
   }

   static double feet(double x, double z) {
      return halves((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5)) * 0.5;
   }

   /** Where a body this wide stands: on the highest of what is under it. */
   static double stands(double x, double z, double wide) {
      double r = wide * 0.5 + 0.05;
      return Math.max(feet(x, z), Math.max(Math.max(feet(x - r, z - r), feet(x + r, z - r)), Math.max(feet(x - r, z + r), feet(x + r, z + r))));
   }

   /** Room for a body this wide: nothing stands here. */
   static boolean free(double x, double z, double wide, int arrangement) {
      double r = wide * 0.5;
      if (out(x, z) > -r - 0.6) {
         return false;
      }
      for (int[] c : COTTAGES[arrangement]) {
         if (Math.abs(x - c[0]) < c[2] + r + 1.6 && Math.abs(z - c[1]) < c[3] + r + 1.6) {
            return false;
         }
      }
      for (Cap cap : CAPS) {
         if (Math.hypot(x - cap.x, z - cap.z) < cap.stem + r + 1.9) {
            return false;
         }
      }
      if (Math.hypot(x - WELL[arrangement][0], z - WELL[arrangement][1]) < 2.3 + r) {
         return false;
      }
      for (double[] p : RIPE[arrangement]) {
         if (Math.hypot(x - p[0], z - p[1]) < 1.0 + r) {
            return false;
         }
      }
      // the yard's low wall
      return Math.abs(Math.hypot(x, z - YARD) - ROUND) > r + 0.8 || z > 0 && Math.abs(x) < 4.6 - r;
   }

   // ---------------------------------------------------------------- laying it

   static void build(FloorCanvas c, int arrangement) {
      ground(c, arrangement);
      yard(c);
      church(c);
      for (int[] cottage : COTTAGES[arrangement]) {
         cottage(c, cottage);
      }
      for (Cap cap : CAPS) {
         cap(c, cap);
      }
      well(c, WELL[arrangement]);
      gate(c);
      green(c, arrangement);
      wall(c);
   }

   private static void ground(FloorCanvas c, int arrangement) {
      for (int x = WEST; x <= EAST; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            int halves = halves(x, z), top = Math.floorDiv(halves, 2);
            boolean half = Math.floorMod(halves, 2) == 1;
            double way = path(x, z, arrangement) + 0.9 * noise(x, z, 2, 7), h = Sculpt.hash(x, 4, z), far = Math.hypot(x, z - YARD), warp = noise(x, z, 4, 17) - Math.max(0, far - 3) * 0.02 - (z + 27) * 0.03;
            Block on;
            if (way < 2.0) {
               on = h > 0.88 ? Blocks.MOSS_BLOCK : h > 0.6 ? Blocks.STONE_BRICKS : h > 0.42 ? Blocks.MOSSY_STONE_BRICKS : h > 0.2 ? Blocks.COBBLESTONE : Blocks.ANDESITE;
            } else if (far < ROUND && warp > 0.42) {
               // where he has walked it has turned
               on = Blocks.WARPED_NYLIUM;
            } else {
               on = way < 2.8 ? h > 0.4 ? Blocks.PODZOL : Blocks.COARSE_DIRT : noise(x, z, 3, 21) < 0.36 ? Blocks.MOSS_BLOCK : noise(x, z, 5, 27) > 0.7 ? Blocks.MYCELIUM : Blocks.PODZOL;
            }
            for (int y = top - 3; y < top; y++) {
               c.set(x, y, z, y == top - 1 && !half ? on : y > top - 3 ? Blocks.DIRT : Blocks.STONE);
            }
            if (half) {
               c.set(x, top, z, slab(h > 0.6 ? Blocks.MOSSY_STONE_BRICK_SLAB : h > 0.3 ? Blocks.STONE_BRICK_SLAB : Blocks.COBBLESTONE_SLAB, SlabType.BOTTOM));
            }
         }
      }
   }

   private static void yard(FloorCanvas c) {
      for (int x = -18; x <= 18; x++) {
         for (int z = YARD - 18; z <= YARD + 18; z++) {
            double far = Math.hypot(x, z - YARD);
            if (Math.abs(far - ROUND) < 0.55 && !(z > 0 && Math.abs(x) <= 4) && !(z < FRONT + 4 && Math.abs(x) <= 6)) {
               double h = Sculpt.hash(x, 6, z);
               c.set(x, V, z, h > 0.45 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
               if (h > 0.12) {
                  c.set(x, V + 1, z, slab(h > 0.5 ? Blocks.MOSSY_COBBLESTONE_SLAB : Blocks.COBBLESTONE_SLAB, SlabType.BOTTOM));
               }
            }
            // a ring of old flags in the middle
            if (far < 5.2 && far > 3.6 && Sculpt.hash(x, 8, z) > 0.25) {
               c.set(x, V - 1, z, Sculpt.hash(x, 9, z) > 0.5 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
            }
         }
      }
      // headstones along the wall, a mushroom on the odd one
      for (int i = 0; i < 22; i++) {
         double a = Math.toRadians(i * 360.0 / 22 + 8);
         int x = (int)Math.round(Math.sin(a) * 14.3), z = (int)Math.round(YARD + Math.cos(a) * 14.3);
         if (z > 1 && Math.abs(x) < 6 || z < -21 && Math.abs(x) < 8) {
            continue;
         }
         double h = Sculpt.hash(i, 31, 7);
         if (h > 0.66) {
            c.set(x, V, z, Blocks.STONE_BRICK_WALL);
         } else if (h > 0.3) {
            c.set(x, V, z, stairs(h > 0.5 ? Blocks.ANDESITE_STAIRS : Blocks.MOSSY_COBBLESTONE_STAIRS, Direction.getNearest(Math.sin(a), 0, Math.cos(a)), Half.BOTTOM));
         } else {
            c.set(x, V, z, h > 0.15 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM);
         }
      }
   }

   // ---- the caps

   private static final int RAYS = 11;

   /** Whether the gill at this place is one of those that shine. */
   private static boolean shines(Cap cap, int dx, int dz) {
      double d = Math.hypot(dx, dz);
      if (d < cap.stem + 1.6 || d > cap.wide - 0.9) {
         return false;
      }
      double turn = Math.atan2(dz, dx) / (Math.PI * 2) + 0.5, rays = cap.wide > 10 ? RAYS + 5 : RAYS;
      double in = turn * rays - Math.floor(turn * rays);
      return Math.abs(in - 0.5) * 2.0 * Math.PI * d / rays < 1.15;
   }

   /** Where the light of this cap is, from its rim inwards: these go out when it closes. */
   static List<int[]> glows(Cap cap) {
      List<int[]> all = new ArrayList<>();
      for (int dx = -cap.wide; dx <= cap.wide; dx++) {
         for (int dz = -cap.wide; dz <= cap.wide; dz++) {
            if (shines(cap, dx, dz)) {
               all.add(new int[]{cap.x + dx, cap.gills(Math.hypot(dx, dz)), cap.z + dz});
            }
         }
      }
      all.sort(java.util.Comparator.comparingDouble(p -> -Math.hypot(p[0] - cap.x, p[2] - cap.z)));
      return all;
   }

   private static void cap(FloorCanvas c, Cap cap) {
      int seed = cap.x * 5 + cap.z, foot = halves(cap.x, cap.z) / 2;
      // the stem: wide at the foot, a frill under the cap
      for (int y = foot - 3; y <= cap.under() + 2; y++) {
         double t = (y - foot) / (double)(cap.under() - foot), lean = 0.8 * Math.sin(t * 3 + seed), r = cap.stem * (1.0 - 0.18 * Math.min(1, Math.max(0, t) * 2)) + 1.3 * Math.exp(-Math.max(0, y - foot) * 0.55);
         boolean frill = y == cap.under() - 5;
         int far = (int)Math.ceil(r + 2.4);
         for (int dx = -far; dx <= far; dx++) {
            for (int dz = -far; dz <= far; dz++) {
               double d = Math.hypot(dx - lean * t * (1 - t) * 2, dz), a = Math.atan2(dz, dx);
               if (d <= r) {
                  double h = Sculpt.hash(cap.x + dx, y / 4, cap.z + dz);
                  c.set(cap.x + dx, y, cap.z + dz, d < r - 1.6 ? Blocks.MUSHROOM_STEM : h > 0.8 ? Blocks.BONE_BLOCK : h > 0.7 && y < foot + 5 ? Blocks.STRIPPED_BIRCH_WOOD : Blocks.MUSHROOM_STEM);
               } else if (frill && d < r + 1.6 + 0.6 * Math.sin(a * 7) || y == cap.under() - 6 && d > r + 0.7 && d < r + 1.7 + 0.6 * Math.sin(a * 7) && Math.sin(a * 7) > 0.1) {
                  c.set(cap.x + dx, y, cap.z + dz, Blocks.CALCITE);
               }
            }
         }
      }
      double dome = cap.dome();
      for (int dx = -cap.wide - 1; dx <= cap.wide + 1; dx++) {
         for (int dz = -cap.wide - 1; dz <= cap.wide + 1; dz++) {
            double d = Math.hypot(dx, dz), wide = cap.wide + 0.4;
            if (d > wide) {
               continue;
            }
            int x = cap.x + dx, z = cap.z + dz, low = cap.gills(d), high = cap.under() + 1 + (int)Math.floor(dome * Math.pow(1.0 - Math.pow(d / wide, 2.4), 0.62));
            for (int y = low + 1; y <= high; y++) {
               if (y > high - 2 || y == low + 1 || d > cap.wide - 1.6) {
                  c.set(x, y, z, skin(cap, x, y, z, y >= high - 1));
               }
            }
            if (d > cap.stem * 0.8) {
               double h = Sculpt.hash(x, 40, z);
               c.set(x, low, z, d > cap.wide - 0.9 ? skin(cap, x, low, z, false) : shines(cap, dx, dz) ? cap.kind == TAN ? Blocks.SHROOMLIGHT : Blocks.OCHRE_FROGLIGHT : h > 0.6 ? Blocks.STRIPPED_BIRCH_WOOD : Blocks.MUSHROOM_STEM);
            }
         }
      }
   }

   private static Block skin(Cap cap, int x, int y, int z, boolean top) {
      double h = Sculpt.hash(x, y, z), spot = noise(x + y * 0.8, z - y * 0.6, 2.6, 51 + cap.x);
      if (top && spot > 0.8) {
         return h > 0.3 ? Blocks.CALCITE : Blocks.BONE_BLOCK;
      }
      return switch (cap.kind) {
         case WINE -> h > 0.82 ? Blocks.NETHER_WART_BLOCK : h > 0.12 ? Blocks.RED_MUSHROOM_BLOCK : Blocks.RED_TERRACOTTA;
         case TAN -> h > 0.8 ? Blocks.TERRACOTTA : h > 0.1 ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.PACKED_MUD;
         default -> h > 0.75 ? Blocks.SMOOTH_SANDSTONE : h > 0.2 ? Blocks.MUSHROOM_STEM : Blocks.BIRCH_PLANKS;
      };
   }

   // ---- the church

   /** Lamps behind its windows: they are the last to go out. */
   static List<int[]> churchLamps() {
      List<int[]> all = new ArrayList<>();
      for (int z = FRONT - 4; z > APSE + 2; z -= 5) {
         for (int e = -1; e <= 1; e += 2) {
            all.add(new int[]{e * (NAVE - 1), V + 4, z});
            all.add(new int[]{e * (NAVE - 1), V + 3, z});
         }
      }
      for (int x = -1; x <= 1; x++) {
         all.add(new int[]{x, V + 9, FRONT - 1});
         all.add(new int[]{x, V + 10, FRONT - 1});
      }
      all.add(new int[]{-3, V + 1, FRONT - 3});
      all.add(new int[]{3, V + 1, FRONT - 3});
      return all;
   }

   private static Block masonry(int x, int y, int z) {
      double h = Sculpt.hash(x, y, z), damp = noise(x + z, y, 3, 61) - (y - V) * 0.02;
      return damp > 0.62 ? h > 0.4 ? Blocks.MOSSY_STONE_BRICKS : Blocks.MOSSY_COBBLESTONE : h > 0.86 ? Blocks.CRACKED_STONE_BRICKS : h > 0.74 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
   }

   private static void church(FloorCanvas c) {
      Cap great = CAPS.get(0);
      // floor and walls
      for (int x = -NAVE; x <= NAVE; x++) {
         for (int z = APSE; z <= FRONT; z++) {
            c.fill(x, V, z, x, V + 14, z, Blocks.AIR);
            for (int y = V - 3; y < V; y++) {
               c.set(x, y, z, y == V - 1 ? Math.floorMod(x + z, 2) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE : Blocks.STONE);
            }
            boolean side = Math.abs(x) == NAVE, end = z == APSE || z == FRONT;
            int eaves = V + 8, ridge = eaves + NAVE - Math.abs(x) + 1;
            for (int y = V; side && y <= eaves || end && y < ridge; y++) {
               if (y > ridge + 2) {
                  break;
               }
               c.set(x, y, z, masonry(x, y, z));
            }
         }
      }
      // tall windows down both sides, buttresses between
      for (int z = FRONT - 4; z > APSE + 2; z -= 5) {
         for (int e = -1; e <= 1; e += 2) {
            for (int y = V + 2; y <= V + 6; y++) {
               c.set(e * NAVE, y, z, y == V + 6 ? Blocks.CHISELED_STONE_BRICKS : y % 2 == 0 ? Blocks.ORANGE_STAINED_GLASS : Blocks.YELLOW_STAINED_GLASS);
            }
         }
      }
      for (int z = FRONT - 1; z >= APSE; z -= 5) {
         for (int e = -1; e <= 1; e += 2) {
            c.fill(e * (NAVE + 1), V - 1, z, e * (NAVE + 1), V + 6, z, Blocks.STONE_BRICKS);
            c.set(e * (NAVE + 1), V + 7, z, stairs(Blocks.STONE_BRICK_STAIRS, e > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM));
         }
      }
      // the front: a door, a round window over it
      for (int y = V; y <= V + 5; y++) {
         for (int x = -2; x <= 2; x++) {
            boolean open = Math.abs(x) <= 1 && y <= V + 4;
            c.set(x, y, FRONT, open ? Blocks.AIR : y == V + 5 || Math.abs(x) == 2 && y == V + 4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int y = V + 7; y <= V + 11; y++) {
            double d = Math.hypot(x, y - V - 9);
            if (d < 2.4) {
               c.set(x, y, FRONT, d > 1.7 ? Blocks.CHISELED_STONE_BRICKS : d < 0.5 ? Blocks.RED_STAINED_GLASS : (x + y & 1) == 0 ? Blocks.YELLOW_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS);
            }
         }
      }
      // steps before the door
      for (int x = -3; x <= 3; x++) {
         c.set(x, V - 1, FRONT + 1, Blocks.STONE_BRICKS);
         c.set(x, V - 1, FRONT + 2, Blocks.MOSSY_STONE_BRICKS);
      }
      // the roof, as far as the stem has left one
      for (int z = APSE - 1; z <= FRONT + 1; z++) {
         for (int x = -NAVE - 1; x <= NAVE + 1; x++) {
            int y = V + 8 + NAVE - Math.abs(x) + 1;
            double torn = Math.hypot(x - great.x, z - great.z) + 1.8 * noise(x, z, 1.7, 71);
            if (torn < great.stem + 3.2) {
               continue;
            }
            double h = Sculpt.hash(x, y, z);
            if (x == 0) {
               c.set(x, y, z, Blocks.DEEPSLATE_TILES);
               c.set(x, y + 1, z, slab(Blocks.DEEPSLATE_TILE_SLAB, SlabType.BOTTOM));
            } else {
               c.set(x, y, z, stairs(h > 0.84 ? Blocks.COBBLED_DEEPSLATE_STAIRS : Blocks.DEEPSLATE_TILE_STAIRS, x > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM));
               c.set(x, y - 1, z, Blocks.DARK_OAK_PLANKS);
            }
         }
      }
      for (int[] lamp : churchLamps()) {
         c.set(lamp[0], lamp[1], lamp[2], Blocks.SHROOMLIGHT);
      }
      tower(c);
   }

   private static void tower(FloorCanvas c) {
      for (int x = -TOWER; x <= TOWER; x++) {
         for (int z = -TOWER; z <= TOWER; z++) {
            int bx = TOWER_X + x, bz = TOWER_Z + z, edge = Math.max(Math.abs(x), Math.abs(z)), ground = halves(bx, bz) / 2;
            boolean corner = Math.abs(x) == TOWER && Math.abs(z) == TOWER;
            for (int y = Math.min(ground, V) - 2; y <= V + BELFRY + 5; y++) {
               boolean bell = y > V + BELFRY && y <= V + BELFRY + 4;
               if (edge == TOWER) {
                  if (bell && !corner && Math.abs(x) != 2 && Math.abs(z) != 2 && (y < V + BELFRY + 4)) {
                     continue;
                  }
                  c.set(bx, y, bz, y == V + BELFRY || y == V + BELFRY + 5 || y == V + 8 ? Blocks.CHISELED_STONE_BRICKS : corner ? Blocks.POLISHED_ANDESITE : masonry(bx, y, bz));
               } else if (y == V + BELFRY || y < ground) {
                  c.set(bx, y, bz, Blocks.SPRUCE_PLANKS);
               }
            }
         }
      }
      // slits
      for (int y : new int[]{V + 4, V + 5, V + 11, V + 12}) {
         c.set(TOWER_X, y, TOWER_Z + TOWER, Blocks.YELLOW_STAINED_GLASS);
         c.set(TOWER_X, y, TOWER_Z + TOWER - 1, Blocks.SHROOMLIGHT);
      }
      // the spire goes up through the great cap
      int from = V + BELFRY + 6;
      for (int y = from; y <= V + TIP; y++) {
         double r = (TOWER + 1.0) * (1.0 - (y - from) / (double)(V + TIP - from + 1));
         for (int x = -TOWER - 1; x <= TOWER + 1; x++) {
            for (int z = -TOWER - 1; z <= TOWER + 1; z++) {
               double d = Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.74);
               if (d <= r + 0.3 && d > r - 1.5) {
                  double h = Sculpt.hash(TOWER_X + x, y, TOWER_Z + z);
                  c.set(TOWER_X + x, y, TOWER_Z + z, (y - from) % 6 == 5 ? Blocks.OXIDIZED_CUT_COPPER : h > 0.8 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
               }
            }
         }
      }
   }

   // ---- the village

   /** The lamps of a cottage, close behind its panes. */
   static List<int[]> lamps(int[] m) {
      List<int[]> all = new ArrayList<>();
      for (Direction side : Direction.Plane.HORIZONTAL) {
         int reach = (side.getAxis() == Direction.Axis.X ? m[2] : m[3]) - 1, across = side.getAxis() == Direction.Axis.X ? m[3] : m[2];
         Direction right = side.getClockWise();
         for (int k = -across + 1; k < across; k++) {
            if (Math.abs(k) == 2 || side != door(m) && k == 0 && across < 4) {
               all.add(new int[]{m[0] + side.getStepX() * reach + right.getStepX() * k, V + 1, m[1] + side.getStepZ() * reach + right.getStepZ() * k});
            }
         }
      }
      return all;
   }

   private static Direction door(int[] m) {
      return switch (m[4]) {
         case 1 -> Direction.WEST;
         case 2 -> Direction.NORTH;
         case 3 -> Direction.EAST;
         default -> Direction.SOUTH;
      };
   }

   private static void cottage(FloorCanvas c, int[] m) {
      int cx = m[0], cz = m[1], w = m[2], d = m[3], seed = cx * 3 + cz;
      boolean along = w >= d; // the ridge runs along x
      int eaves = V + 4, half = along ? d : w;
      for (int x = -w; x <= w; x++) {
         for (int z = -d; z <= d; z++) {
            int bx = cx + x, bz = cz + z;
            boolean ex = Math.abs(x) == w, ez = Math.abs(z) == d;
            c.set(bx, V - 1, bz, Blocks.SPRUCE_PLANKS);
            int gable = along ? ex ? eaves + d - Math.abs(z) : eaves : ez ? eaves + w - Math.abs(x) : eaves;
            for (int y = V; y <= gable; y++) {
               if (!ex && !ez) {
                  continue;
               }
               boolean post = ex && ez || (along ? ez && Math.abs(x) % 4 == 0 && w > 3 : ex && Math.abs(z) % 4 == 0 && d > 3), beam = y == eaves;
               double h = Sculpt.hash(bx, y, bz);
               c.set(bx, y, bz, y == V ? (h > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState() : post ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : beam ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,
                  ez && !ex ? Direction.Axis.X : Direction.Axis.Z) : (h > 0.8 ? Blocks.MUSHROOM_STEM : h > 0.55 ? Blocks.CALCITE : Blocks.WHITE_TERRACOTTA).defaultBlockState());
            }
         }
      }
      // windows on every side that has room, the door on its own
      Direction door = door(m);
      for (Direction side : Direction.Plane.HORIZONTAL) {
         int reach = side.getAxis() == Direction.Axis.X ? w : d, across = side.getAxis() == Direction.Axis.X ? d : w;
         Direction right = side.getClockWise();
         for (int k = -across + 1; k < across; k++) {
            int bx = cx + side.getStepX() * reach + right.getStepX() * k, bz = cz + side.getStepZ() * reach + right.getStepZ() * k;
            if (side == door && k == 0) {
               for (int y = V; y <= V + 2; y++) {
                  c.set(bx, y, bz, y == V + 2 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
               }
               c.set(bx + side.getStepX(), V - 1, bz + side.getStepZ(), Blocks.STONE_BRICKS);
               BlockState lamp = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
               c.set(bx + side.getStepX() + right.getStepX(), V + 3, bz + side.getStepZ() + right.getStepZ(), lamp);
            } else if (Math.abs(k) == 2 || side != door && k == 0 && across < 4) {
               c.set(bx, V + 1, bz, Blocks.ORANGE_STAINED_GLASS);
               c.set(bx, V + 2, bz, Blocks.YELLOW_STAINED_GLASS);
               c.set(bx + side.getStepX(), V, bz + side.getStepZ(), Sculpt.hash(bx, 3, bz) > 0.5 ? Blocks.POTTED_RED_MUSHROOM : Blocks.POTTED_BROWN_MUSHROOM);
            }
         }
      }
      for (int[] lamp : lamps(m)) {
         c.set(lamp[0], lamp[1], lamp[2], Blocks.SHROOMLIGHT);
      }
      // the roof: deep eaves, and shelves of fungus on it
      for (int a = -(along ? w : d) - 1; a <= (along ? w : d) + 1; a++) {
         for (int b = -half - 1; b <= half + 1; b++) {
            int bx = cx + (along ? a : b), bz = cz + (along ? b : a), y = eaves + half - Math.abs(b) + 1;
            double fungus = noise(bx, bz, 2.4, 80 + seed);
            if (b == 0) {
               c.set(bx, y, bz, Blocks.SPRUCE_PLANKS);
               c.set(bx, y + 1, bz, slab(Blocks.SPRUCE_SLAB, SlabType.BOTTOM));
            } else {
               Direction up = along ? b > 0 ? Direction.NORTH : Direction.SOUTH : b > 0 ? Direction.WEST : Direction.EAST;
               c.set(bx, y, bz, stairs(Sculpt.hash(bx, y, bz) > 0.8 ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS, up, Half.BOTTOM));
               if (Math.abs(b) <= half) {
                  c.set(bx, y - 1, bz, stairs(Blocks.SPRUCE_STAIRS, up.getOpposite(), Half.TOP));
               }
               if (fungus > 0.78) {
                  c.set(bx, y + 1, bz, slab(fungus > 0.88 ? Blocks.SMOOTH_RED_SANDSTONE_SLAB : Blocks.MOSSY_COBBLESTONE_SLAB, SlabType.BOTTOM));
               } else if (fungus < 0.12) {
                  c.set(bx, y, bz, Blocks.MOSS_BLOCK);
               }
            }
         }
      }
      // a chimney
      int hx = cx + (along ? w - 1 : 1), hz = cz + (along ? 1 : d - 1);
      for (int y = eaves; y <= eaves + half + 3; y++) {
         c.set(hx, y, hz, y == eaves + half + 3 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.COBBLESTONE);
      }
   }

   private static void well(FloorCanvas c, double[] at) {
      int x = (int)Math.floor(at[0] + 0.5), z = (int)Math.floor(at[1] + 0.5);
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            if (i == 0 && j == 0) {
               c.set(x, V - 1, z, Blocks.STONE);
               c.set(x, V, z, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3));
            } else {
               c.set(x + i, V, z + j, (i + j & 1) == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
            }
         }
      }
      for (int e = -1; e <= 1; e += 2) {
         c.fill(x + e, V + 1, z, x + e, V + 2, z, Blocks.DARK_OAK_FENCE);
         for (int j = -1; j <= 1; j++) {
            c.set(x + e, V + 3, z + j, stairs(Blocks.SPRUCE_STAIRS, e > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM));
         }
      }
      c.fill(x, V + 3, z - 1, x, V + 3, z + 1, Blocks.SPRUCE_PLANKS);
      c.set(x, V + 2, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
   }

   /** The roofed gate over the lane, where the hill goes down. */
   private static void gate(FloorCanvas c) {
      int z = 31, foot = 0;
      for (int e = -1; e <= 1; e += 2) {
         for (int k = 0; k <= 1; k++) {
            int y0 = Math.floorDiv(halves(e * 4, z + k), 2);
            c.set(e * 4, y0, z + k, Blocks.STONE_BRICKS);
            c.fill(e * 4, y0 + 1, z + k, e * 4, foot + 4, z + k, Blocks.STRIPPED_DARK_OAK_LOG);
         }
         c.set(e * 3, foot + 4, z, stairs(Blocks.DARK_OAK_STAIRS, e > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
         c.set(e * 3, foot + 4, z + 1, stairs(Blocks.DARK_OAK_STAIRS, e > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
         c.set(e * 3, foot + 3, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
      }
      for (int x = -5; x <= 5; x++) {
         c.set(x, foot + 5, z, Blocks.DARK_OAK_PLANKS);
         c.set(x, foot + 5, z + 1, Blocks.DARK_OAK_PLANKS);
         c.set(x, foot + 5, z - 1, stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM));
         c.set(x, foot + 5, z + 2, stairs(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM));
         c.set(x, foot + 6, z, stairs(Blocks.SPRUCE_STAIRS, Direction.SOUTH, Half.BOTTOM));
         c.set(x, foot + 6, z + 1, stairs(Blocks.SPRUCE_STAIRS, Direction.NORTH, Half.BOTTOM));
      }
   }

   /** What grows: small mushrooms by the hundred, moss, roots where it has turned, and young caps on the slopes. */
   private static void green(FloorCanvas c, int arrangement) {
      int[][] young = {{-30, 14, 5, 3}, {31, 4, 6, 3}, {-14, 34, 4, 2}, {12, 37, 5, 3}, {-31, -24, 6, 3}, {33, -27, 5, 3}, {-22, -36, 8, 4}, {13, -46, 7, 3}, {31, 22, 5, 3}, {-31, 24, 4, 2}, {-16, -45, 6, 3}, {33, 38, 5, 3}, {-34, 2, 7, 3}, {-10, 40, 3, 2}};
      for (int[] y : young) {
         int foot = halves(y[0], y[1]) / 2;
         c.fill(y[0], foot - 1, y[1], y[0], foot + y[2], y[1], Blocks.MUSHROOM_STEM);
         boolean red = Sculpt.hash(y[0], 1, y[1]) > 0.45;
         for (int dx = -y[3]; dx <= y[3]; dx++) {
            for (int dz = -y[3]; dz <= y[3]; dz++) {
               double d = Math.hypot(dx, dz);
               if (d <= y[3] + 0.3 && Math.abs(y[0] + dx) <= EAST && y[1] + dz <= SOUTH && y[1] + dz >= NORTH) {
                  int top = foot + y[2] + (d < y[3] - 1.2 ? 1 : 0);
                  c.set(y[0] + dx, top, y[1] + dz, Sculpt.hash(dx, y[0], dz) > 0.84 ? Blocks.CALCITE : red ? Blocks.RED_MUSHROOM_BLOCK : Blocks.BROWN_MUSHROOM_BLOCK);
                  if (d > 0.5 && d < y[3] - 0.4 && top > foot + y[2] && Sculpt.hash(dx, 7, dz) > 0.4) {
                     c.set(y[0] + dx, top - 1, y[1] + dz, Blocks.SHROOMLIGHT);
                  }
               }
            }
         }
      }
      for (int x = WEST; x <= EAST; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            int halves = halves(x, z), y = halves / 2;
            BlockState below = c.exact(x, y - 1, z);
            if (Math.floorMod(halves, 2) == 1 || !c.empty(x, y, z) || below == null || path(x, z, arrangement) < 2.6 || Math.hypot(x, z - 36) < 4.5) {
               continue;
            }
            double far = Math.hypot(x, z - YARD), h = Sculpt.hash(x, 17, z), wild = noise(x, z, 5, 23) + (inside(x, z) ? 0 : 0.5);
            if (below.is(Blocks.WARPED_NYLIUM)) {
               if (h < 0.2) {
                  c.set(x, y, z, h < 0.04 ? Blocks.WARPED_FUNGUS : h < 0.12 ? Blocks.WARPED_ROOTS : Blocks.NETHER_SPROUTS);
               }
               continue;
            }
            if (!(below.is(Blocks.PODZOL) || below.is(Blocks.MOSS_BLOCK) || below.is(Blocks.MYCELIUM)) || far < 11) {
               continue;
            }
            if (h < 0.1 * wild) {
               c.set(x, y, z, Sculpt.hash(x, 19, z) > 0.45 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM);
            } else if (h < 0.24 * wild) {
               c.set(x, y, z, Blocks.FERN);
            } else if (h < 0.3 * wild) {
               c.set(x, y, z, Blocks.MOSS_CARPET);
            } else if (!inside(x, z) && h > 0.965) {
               c.set(x, y, z, Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
         }
      }
   }

   /** An unseen wall round what hunters may walk on, and across the church door. */
   private static void wall(FloorCanvas c) {
      for (int x = WEST; x <= EAST; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            if (inside(x, z)) {
               continue;
            }
            boolean edge = false;
            for (int a = -1; a <= 1; a++) {
               for (int d = -1; d <= 1; d++) {
                  edge |= inside(x + a, z + d);
               }
            }
            if (edge) {
               for (int y = Math.floorDiv(halves(x, z), 2); y < 11; y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
      c.fill(-1, V, FRONT, 1, V + 4, FRONT, Sculpt.WALL);
   }

   private static BlockState slab(Block block, SlabType type) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
   }

   private static BlockState stairs(Block block, Direction up, Half half) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, half);
   }
}
