package com.sololeveling;

import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Every block of gate a3, the Unspent Hour (docs/gates/a3-unspent-hour.md): the two bulbs of the glass, one above the
 * other, with all that lies in them. Heights are where feet stand: ground 3 has its topmost block at y 2.
 */
public final class GateA3Glass {
   /** The glass, the hill's foot, the Great Dial under it, the court. */
   static final double WIDE = 72, HILL = 35, DIAL = 44, COURT = 22.5, COURT_Z = 40;
   /** The sand of the upper bulb: where feet stand on it, and how wide its hole is. */
   static final int BOWL = 120, CEILING = 184;
   static final double NECK = 6;
   static final double[] EDGES = {18, 24, 30, 36};
   /** The door of the Movement's stair in the west, and where the other comes up in the east. */
   private static final double OUT_X = 36, OUT_Z = -14;
   /** Pillars that hang from the ceiling: x, z, how long. */
   static final int[][] HANGING = {{-52, 8, 9}, {-45, 24, 12}, {-40, -12, 8}, {-30, 34, 11}, {-26, -30, 10}, {8, -36, 13}, {31, -27, 9}, {38, 22, 12}, {20, 44, 8}};

   /** What the dunes are made of. */
   static Supplier<Block> sand = () -> FloorBlocks.STILL_SAND.get(), sandSlab = () -> FloorBlocks.STILL_SAND_SLAB.get();

   private GateA3Glass() {
   }

   // ---------------------------------------------------------------- the curve and the ground

   /** The glass's radius at a height: the drawn scene's own curve, made wider. */
   public static double bulb(double y) {
      double t = Math.clamp(y > 92 ? (184 - y) / 92 : y / 92, 0.0, 1.0);
      return 5 + 67 * Math.pow(Math.max(0.0, Math.cos(Math.max(0.0, t - .22) / .78 * Math.PI / 2)), .72);
   }

   /** Smooth noise from -1 to 1. */
   static double noise(double x, double z, double size, int seed) {
      double u = x / size + 100, v = z / size + 100;
      int iu = (int)Math.floor(u), iv = (int)Math.floor(v);
      double fu = u - iu, fv = v - iv;
      fu = fu * fu * (3 - 2 * fu);
      fv = fv * fv * (3 - 2 * fv);
      double a = Sculpt.hash(iu, seed, iv) * (1 - fu) + Sculpt.hash(iu + 1, seed, iv) * fu, b = Sculpt.hash(iu, seed, iv + 1) * (1 - fu) + Sculpt.hash(iu + 1, seed, iv + 1) * fu;
      return (a * (1 - fv) + b * fv) * 2 - 1;
   }

   private static double smooth(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   static double half(double h) {
      return Math.round(h * 2) / 2.0;
   }

   static boolean court(double x, double z) {
      return Math.hypot(x, z - COURT_Z) <= COURT;
   }

   static boolean steps(double x, double z) {
      return Math.abs(x) <= 13 && z >= 4 && z < 22;
   }

   private static boolean terraces(int x, int z) {
      return Math.abs(x) <= 34 && z >= -68 && z <= -41;
   }

   /** The two chutes across the terraces. */
   static boolean chute(double x, double z) {
      return Math.abs(Math.abs(x) - 17) <= 3 && z > -63 && z < -44;
   }

   /** How far a place is from the line between two others, and in {@code along} how far along it, 0 to 1. */
   private static double line(double x, double z, double ax, double az, double bx, double bz, double[] along) {
      double dx = bx - ax, dz = bz - az, t = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
      along[0] = t;
      return Math.hypot(x - ax - dx * t, z - az - dz * t);
   }

   /** Where feet stand in the lower bulb as it is laid, in half blocks. */
   static double ground(int x, int z, int arrangement) {
      double r = Math.hypot(x, z);
      double[] at = new double[1];
      if (steps(x, z)) {
         return z >= 10 ? 22 - z : 12;
      }
      // the stair from the Sill
      int side = arrangement == 0 ? -1 : 1;
      if (line(x, z, side * 11, 67, side * 22, 60, at) <= 2.6 && (at[0] > 0 || side * x >= 11)) {
         return half(6 - 6 * at[0]);
      }
      if (court(x, z)) {
         return 0;
      }
      if (terraces(x, z)) {
         if (chute(x, z)) {
            return half(6 * Math.clamp((-46.0 - z) / 16.0, 0.0, 1.0));
         }
         double h = z > -50 ? 0 : z > -58 ? 3 : 6;
         if (Math.abs(x) <= 2 || Math.abs(Math.abs(x) - 30) <= 2) {
            h = Math.max(h, z > -50 ? Math.max(0, (-45 - z) * .6) : z > -58 ? 3 + Math.max(0, (-53 - z) * .6) : 6);
         }
         return half(h);
      }
      double h = .5 + .75 * noise(x, z, 9, 4);
      h = Math.clamp(h, 0.0, 1.0);
      if (r < DIAL + 2) {
         // no stone of the Great Dial shows before its time
         h = Math.max(h, .5);
      }
      if (r > 58) {
         double a = Math.atan2(z, x) * 7;
         h += Math.pow((r - 58) / 13, 1.35) * (6.5 + 2.6 * noise(a * 1.4, 0, 1, 11)) * smooth((Math.abs(z - 70) + Math.abs(x) * .9 - 14) / 8);
      }
      if (r < HILL + 3) {
         h = Math.max(h, Math.min(23, 23 - (r - 3) * .72) + (r > 5 ? .8 * noise(x, z, 8, 9) * smooth((r - 5) / 6) : 0));
         h = Math.min(h, 23);
         // a worn stair from the landing to the crown
         if (line(x, z, -13, 6, -2, 1, at) <= 1.7) {
            h = 12 + 11 * at[0];
         }
      }
      if (arrangement == 1) {
         // the Colonnade has been dug bare
         double e = Math.hypot((x + 54) / 10.0, (z - 8) / 21.0), deep = smooth((1.45 - e) / .5) * smooth((r - 45) / 6);
         h = h * (1 - deep) - 3 * deep;
         // and the back of the clock buried to its middle
         h = Math.max(h, 9.5 - Math.hypot(x - 43, z + 8) * .82);
      } else {
         h += 2.5 * smooth((-47.0 - x) / 14) * smooth((20 - Math.abs(z - 8)) / 10);
      }
      return half(h);
   }

   /** Where feet stand on the Bowl while its crater is so wide; NaN over the hole. */
   static double bowl(int x, int z, double edge) {
      double r = Math.hypot(x, z);
      if (r < NECK) {
         return Double.NaN;
      }
      double h = r < edge ? BOWL - (edge - r) / 2 : BOWL;
      if (r > 44) {
         h += (r - 44) * (.34 + .16 * noise(x, z, 9, 21));
      }
      return half(h);
   }

   // ---------------------------------------------------------------- paving

   /** The Great Dial's floor: a clock face 88 across. */
   static Block dial(int x, int z) {
      double r = Math.hypot(x, z), hour = (Math.toDegrees(Math.atan2(x, -z)) + 360) % 30, off = Math.min(hour, 30 - hour);
      if (r <= 8) {
         return Blocks.WAXED_COPPER_GRATE;
      }
      if (r <= 9.6 || r > 43) {
         return Blocks.WAXED_CUT_COPPER;
      }
      if (Math.abs(r - 41) < .9 && off * Math.PI / 180 * r < 1) {
         return Blocks.RAW_GOLD_BLOCK;
      }
      if (r > 38.6) {
         return off % 6 < .9 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.POLISHED_GRANITE;
      }
      if (Math.abs(r - 23) < .8 || Math.abs(r - 38) < .6) {
         return Blocks.WAXED_EXPOSED_CUT_COPPER;
      }
      if (off * Math.PI / 180 * r < .55 && r < 27) {
         return Blocks.POLISHED_GRANITE;
      }
      boolean dark = r < 22.5 && (int)((Math.toDegrees(Math.atan2(x, -z)) + 375) % 360 / 30) % 2 == 0;
      return Sculpt.hash(x, 5, z) < .05 ? Blocks.SANDSTONE : dark ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE;
   }

   /** The court's floor: a small dial of its own, twelve gold studs. */
   static Block paving(int x, int z) {
      double dz = z - COURT_Z, d = Math.hypot(x, dz);
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * i / 6;
         if (Math.round(Math.sin(a) * 18) == x && Math.round(Math.cos(a) * 18) == dz) {
            return Blocks.RAW_GOLD_BLOCK;
         }
      }
      if (Math.abs(d - 20.4) < .8 || Math.abs(d - 9) < .6) {
         return Blocks.POLISHED_GRANITE;
      }
      return d < 2.2 ? Blocks.WAXED_CUT_COPPER : Sculpt.hash(x, 2, z) < .14 ? Blocks.SANDSTONE : (int)(d / 3) % 2 == 0 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE;
   }

   /** What lies on top at a place of the lower floor's first layer (y -1) before the hill is swept away. */
   static Block floor(int x, int z) {
      return court(x, z) && z >= 22 ? paving(x, z) : dial(x, z);
   }

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static Block dune(int x, int y, int z) {
      double k = Sculpt.hash(x / 2, y, z / 2);
      return k < .05 ? Blocks.SMOOTH_SANDSTONE : sand.get();
   }

   /** Ground of sand: feet stand at {@code h}; laid down to {@code low}. */
   private static void column(FloorCanvas c, int x, int z, double h, int low, Block face, Block slab) {
      int top = (int)Math.floor(h);
      if (h - top >= .5) {
         c.set(x, top, z, slab(slab, false));
      }
      for (int y = low; y < top; y++) {
         c.set(x, y, z, face != null ? face : dune(x, y, z));
      }
   }

   // ---------------------------------------------------------------- all of it

   static void build(FloorCanvas c, int arrangement) {
      lower(c, arrangement);
      courtWall(c);
      movement(c, arrangement);
      clock(c);
      colonnade(c, arrangement);
      terraceWork(c);
      if (arrangement == 1) {
         hand(c);
      }
      sill(c, arrangement);
      upper(c);
      glass(c);
      lights(c, arrangement);
   }

   private static void lower(FloorCanvas c, int arrangement) {
      for (int x = -72; x <= 72; x++) {
         for (int z = -72; z <= 72; z++) {
            double r = Math.hypot(x, z);
            if (r > 71.4) {
               continue;
            }
            double h = ground(x, z, arrangement);
            int top = (int)Math.floor(h), low = top - 2;
            double least = h;
            for (Direction side : Direction.Plane.HORIZONTAL) {
               int nx = x + side.getStepX(), nz = z + side.getStepZ();
               if (Math.hypot(nx, nz) <= 71.4) {
                  least = Math.min(least, ground(nx, nz, arrangement));
               }
            }
            low = Math.min(low, (int)Math.floor(least) - 1);
            boolean paved = steps(x, z) || terraces(x, z) && !chute(x, z);
            Block face = paved || h - least > 1.6 ? Sculpt.hash(x, 3, z) < .25 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE : null;
            if (r <= DIAL) {
               c.set(x, -1, z, floor(x, z));
               if (r > 8.4) {
                  c.set(x, -2, z, Blocks.SMOOTH_SANDSTONE);
               }
               low = Math.max(low, 0);
            } else if (court(x, z)) {
               c.set(x, -1, z, floor(x, z));
               c.set(x, -2, z, Blocks.SMOOTH_SANDSTONE);
               continue;
            }
            if (h <= 0 && r <= DIAL) {
               continue;
            }
            if (steps(x, z) && z >= 10) {
               // a broad stair, worn here and there
               low = Math.max(0, top - 3);
               column(c, x, z, top - 1, low, Blocks.CUT_SANDSTONE, Blocks.CUT_SANDSTONE_SLAB);
               boolean worn = Sculpt.hash(x, 8, z) < .07 && Math.abs(x) > 3;
               c.set(x, top - 1, z, worn ? slab(Blocks.SANDSTONE_SLAB, false) : Math.abs(x) == 13 ? Blocks.CUT_SANDSTONE.defaultBlockState()
                  : Blocks.SANDSTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
               continue;
            }
            column(c, x, z, h, low, face, paved ? Blocks.CUT_SANDSTONE_SLAB : sandSlab.get());
            if (terraces(x, z) && !chute(x, z) && (z == -50 || z == -58) && top > 0) {
               c.set(x, top - 1, z, Blocks.CHISELED_SANDSTONE);
            }
            // ripples: a rare harder crest
            if (!paved && h == top && r > 46 && Sculpt.hash(x / 5, 6, z) < .035) {
               c.set(x, top, z, slab(Blocks.SMOOTH_SANDSTONE_SLAB, false));
            }
         }
      }
   }

   /** The broken ring round Noon Court, open to the west, to the east and to the Steps. */
   static int wall(int x, int z) {
      double dz = z - COURT_Z, d = Math.hypot(x, dz);
      if (d <= COURT || d > 24.2 || Math.abs(z - 45) <= 5 || steps(x, z) || Math.abs(x) <= 14 && z < 24) {
         return 0;
      }
      double a = Math.toDegrees(Math.atan2(x, dz)) + 360;
      return (int)Math.round(3.8 + 2.4 * noise(a, 0, 17, 31));
   }

   private static void courtWall(FloorCanvas c) {
      for (int x = -25; x <= 25; x++) {
         for (int z = 15; z <= 65; z++) {
            int high = wall(x, z);
            for (int y = 0; y < high; y++) {
               c.set(x, y, z, y == 2 ? Blocks.CHISELED_SANDSTONE : Sculpt.hash(x, y, z) < .2 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE);
            }
            if (high > 0 && Sculpt.hash(x, 9, z) < .4) {
               c.set(x, high, z, slab(Blocks.CUT_SANDSTONE_SLAB, false));
            }
         }
      }
      // posts of bronze at the two openings
      for (int side = -1; side <= 1; side += 2) {
         for (int z : new int[]{39, 51}) {
            int x = (int)Math.round(side * Math.sqrt(23.3 * 23.3 - (z - 40.0) * (z - 40.0)));
            for (int y = 0; y < 7; y++) {
               c.set(x, y, z, y == 6 ? Blocks.GOLD_BLOCK : y == 0 || y == 5 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_CUT_COPPER);
            }
         }
      }
   }

   /** Where one stands on a stair of the Movement at a place, or NaN beside it. */
   private static double stair(int x, int z) {
      double[] at = new double[1];
      if (Math.abs(z - 2) <= 1 && x >= -36 && x <= -15) {
         return half(Math.clamp(-14.0 * (x + 35) / 17.0, -14.0, 0.0));
      }
      double r = Math.hypot(OUT_X, OUT_Z), k = 15 / r;
      if (line(x, z, OUT_X * k, OUT_Z * k, OUT_X * 1.04, OUT_Z * 1.04, at) <= 1.5) {
         double far = 15 + at[0] * (r * 1.04 - 15);
         return half(Math.clamp(-14.0 * (r - 1 - far) / (r - 19.5), -14.0, 0.0));
      }
      return Double.NaN;
   }

   /** The openings of the Movement's stairs in the Great Dial: closed when the hill is swept away. */
   static boolean hatch(int x, int z) {
      double y = stair(x, z);
      return !Double.isNaN(y) && y > -5.5 && y < 0;
   }

   private static void movement(FloorCanvas c, int arrangement) {
      for (int x = -19; x <= 19; x++) {
         for (int z = -19; z <= 19; z++) {
            double r = Math.hypot(x, z);
            if (r > 18.4) {
               continue;
            }
            c.set(x, -15, z, r > 16.4 ? Blocks.WAXED_WEATHERED_CUT_COPPER : (int)(r / 4) % 2 == 0 ? Blocks.POLISHED_GRANITE : Blocks.SMOOTH_BASALT);
            if (r > 17.2) {
               double a = Math.toDegrees(Math.atan2(z, x)) + 360;
               boolean rib = a % 30 < 5;
               for (int y = -14; y <= -5; y++) {
                  c.set(x, y, z, rib ? Blocks.WAXED_CUT_COPPER : y == -14 || y == -6 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Sculpt.hash(x, y, z) < .3 ? Blocks.SMOOTH_BASALT : Blocks.WAXED_WEATHERED_CUT_COPPER);
               }
            } else if (r > 8.4) {
               c.set(x, -5, z, Blocks.SMOOTH_BASALT);
               if (r < 9.6) {
                  for (int y = -4; y <= -2; y++) {
                     c.set(x, y, z, Blocks.WAXED_EXPOSED_CUT_COPPER);
                  }
               }
            }
         }
      }
      // four stout posts under the shaft's rim
      for (int k = 0; k < 4; k++) {
         int x = k % 2 == 0 ? -7 : 7, z = k < 2 ? -7 : 7;
         c.fill(x, -14, z, x, -2, z, Blocks.WAXED_CUT_COPPER);
      }
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * (k + .5) / 4;
         c.put((int)Math.round(Math.cos(a) * 15), -8, (int)Math.round(Math.sin(a) * 15), Blocks.WAXED_COPPER_BULB);
         c.set((int)Math.round(Math.cos(a) * 11), -9, (int)Math.round(Math.sin(a) * 11), Sculpt.UNSEEN);
      }
      if (arrangement == 1) {
         return; // both stairs are choked with sand
      }
      for (int pass = 0; pass < 2; pass++) {
         for (int x = -40; x <= 42; x++) {
            for (int z = -20; z <= 6; z++) {
               double y = stair(x, z), r = Math.hypot(x, z);
               if (Double.isNaN(y)) {
                  continue;
               }
               int top = (int)Math.floor(y);
               if (pass == 0) {
                  // its walls and its roof, below the dial
                  for (int dx = -1; dx <= 1; dx++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = -1; dy <= 4; dy++) {
                           if (top + dy < -2 && Math.hypot(x + dx, z + dz) > 17.2) {
                              c.put(x + dx, top + dy, z + dz, Sculpt.hash(x + dx, top + dy, z + dz) < .3 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE);
                           }
                        }
                     }
                  }
               } else {
                  for (int dy = 0; dy <= 3; dy++) {
                     c.air(x, top + dy, z);
                  }
                  if (r > 17) {
                     c.set(x, top - 1, z, Blocks.CUT_SANDSTONE);
                     if (y - top >= .5) {
                        c.set(x, top, z, slab(Blocks.CUT_SANDSTONE_SLAB, false));
                     }
                  }
               }
            }
         }
      }
      // the doors, of bronze, in the hill's foot
      door(c, -36, 2);
      door(c, 37, -14);
      for (int[] at : new int[][]{{-30, -2, 2}, {-24, -7, 2}, {-19, -11, 2}, {21, -10, -8}, {26, -6, -10}, {32, -1, -12}}) {
         if (c.empty(at[0], at[1], at[2])) {
            c.set(at[0], at[1], at[2], Sculpt.UNSEEN);
         }
      }
   }

   private static void door(FloorCanvas c, int x, int z) {
      for (int side = -1; side <= 1; side += 2) {
         for (int y = 0; y <= 4; y++) {
            c.set(x, y, z + side * 3, y == 3 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_EXPOSED_CUT_COPPER);
         }
         c.set(x, 5, z + side * 3, Blocks.GOLD_BLOCK);
      }
      for (int k = -2; k <= 2; k++) {
         c.set(x, 4, z + k, Blocks.WAXED_CUT_COPPER);
         for (int y = 0; y <= 3; y++) {
            c.air(x, y, z + k);
         }
      }
   }

   /** What cannot be walked through where the great clock is drawn: a disc 3 thick, half sunk. */
   static boolean dialBody(double x, double y, double z) {
      double nx = -.587, ny = .284, nz = .758, dx = x - 34, dy = y + .5 - 12, dz = z - 2, along = dx * nx + dy * ny + dz * nz;
      return Math.abs(along) <= 1.3 && dx * dx + dy * dy + dz * dz - along * along <= 16.6 * 16.6;
   }

   private static void clock(FloorCanvas c) {
      for (int x = 14; x <= 54; x++) {
         for (int z = -14; z <= 18; z++) {
            for (int y = 0; y <= 30; y++) {
               if (dialBody(x, y, z) && c.empty(x, y, z)) {
                  c.set(x, y, z, Sculpt.WALL);
               }
            }
         }
      }
      // the struts it leans on, behind: drawn, with something to run into at the foot
      for (int[] strut : STRUTS) {
         for (int y = 0; y < 4; y++) {
            c.put(strut[0], y, strut[1], Blocks.WAXED_EXPOSED_CUT_COPPER);
         }
         c.put(strut[0], 4, strut[1], Blocks.WAXED_CUT_COPPER);
      }
   }

   /** Feet of the clock's struts. */
   static final int[][] STRUTS = {{42, -10}, {45, -7}, {49, -2}, {53, 5}};

   /** One pillar of stone with a cap of bronze, leaning a little. */
   private static void pillar(FloorCanvas c, int x, int foot, int z, int high, double lx, double lz, boolean capped) {
      for (int k = 0; k < high; k++) {
         int px = x + (int)Math.round(lx * k), pz = z + (int)Math.round(lz * k), y = foot + k;
         boolean cap = capped && k == high - 1;
         for (int dx = cap ? -1 : 0; dx <= (cap ? 2 : 1); dx++) {
            for (int dz = cap ? -1 : 0; dz <= (cap ? 2 : 1); dz++) {
               c.set(px + dx, y, pz + dz, cap ? dx < 0 || dz < 0 || dx > 1 || dz > 1 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_CUT_COPPER
                  : k % 5 == 3 ? Blocks.CHISELED_SANDSTONE : Sculpt.hash(px + dx, y, pz + dz) < .18 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE);
            }
         }
         if (!capped && k == high - 1) {
            c.air(px, y, pz);
            c.set(px + 1, y, pz, slab(Blocks.CUT_SANDSTONE_SLAB, false));
         }
      }
   }

   /** The Colonnade's pillars: x, z. */
   static final int[][] PILLARS = {{-46, -10}, {-55, -12}, {-61, -4}, {-49, 0}, {-57, 4}, {-64, 10}, {-46, 11}, {-54, 15}, {-61, 21}, {-47, 23}, {-54, 29}};

   private static void colonnade(FloorCanvas c, int arrangement) {
      for (int i = 0; i < PILLARS.length; i++) {
         int x = PILLARS[i][0], z = PILLARS[i][1];
         int foot = (int)Math.floor(ground(x, z, arrangement)) - 1;
         double a = Sculpt.hash(i, 3, 1) - .5, b = Sculpt.hash(i, 4, 1) - .5;
         int high = arrangement == 1 ? 11 + (int)(5 * Sculpt.hash(i, 2, 1)) : 7 + (int)(4 * Sculpt.hash(i, 2, 1));
         pillar(c, x, foot, z, high, a * .42, b * .42, i % 4 != 2);
         // its foot is paving, wide enough that nothing comes up there
         for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
               double h = ground(x + dx, z + dz, arrangement);
               int top = (int)Math.floor(h);
               if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                  continue;
               }
               if (h > top) {
                  c.set(x + dx, top, z + dz, slab(Blocks.CUT_SANDSTONE_SLAB, false));
               } else {
                  c.set(x + dx, top - 1, z + dz, Blocks.CUT_SANDSTONE);
               }
            }
         }
      }
      // fallen drums
      for (int[] at : new int[][]{{-51, 19}, {-59, -8}, {-50, -6}}) {
         int y = (int)Math.floor(ground(at[0], at[1], arrangement));
         for (int k = 0; k < 4; k++) {
            c.set(at[0] + k, y, at[1], Blocks.CUT_SANDSTONE);
            c.set(at[0] + k, y, at[1] + 1, k == 3 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
         }
      }
      if (arrangement == 1) {
         // roofs of three small shrines, dug out to the eaves
         for (int[] at : new int[][]{{-52, -5}, {-58, 14}, {-50, 17}}) {
            int y = (int)Math.floor(ground(at[0], at[1], 1));
            for (int k = 0; k < 3; k++) {
               for (int dx = -3 + k; dx <= 3 - k; dx++) {
                  for (int dz = -3 + k; dz <= 3 - k; dz++) {
                     boolean rim = Math.abs(dx) == 3 - k || Math.abs(dz) == 3 - k;
                     c.put(at[0] + dx, y + k, at[1] + dz, k == 0 && rim ? Blocks.WAXED_EXPOSED_CUT_COPPER : k == 2 ? Blocks.CHISELED_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
                  }
               }
            }
            c.put(at[0], y + 3, at[1], Blocks.GOLD_BLOCK);
         }
      }
   }

   /** Cheeks beside the terraces' chutes and stairs, broken posts along their edges. */
   private static void terraceWork(FloorCanvas c) {
      for (int z = -62; z <= -46; z++) {
         for (int x : new int[]{-21, -13, 13, 21}) {
            int y = (int)Math.floor(ground(x, z, 0));
            c.set(x, y, z, Sculpt.hash(x, 4, z) < .3 ? slab(Blocks.CUT_SANDSTONE_SLAB, false) : Blocks.CUT_SANDSTONE.defaultBlockState());
         }
      }
      for (int[] at : new int[][]{{-25, -51}, {-8, -51}, {8, -51}, {25, -51}, {-25, -59}, {-7, -59}, {7, -59}, {25, -59}}) {
         int y = at[1] == -51 ? 3 : 6, high = 2 + (int)(4 * Sculpt.hash(at[0], 1, at[1]));
         for (int k = 0; k < high; k++) {
            c.set(at[0], y + k, at[1], k == high - 1 && high > 3 ? Blocks.WAXED_CUT_COPPER : Blocks.CUT_SANDSTONE);
         }
      }
      // a doorway in the back wall of the topmost, walled up with sand
      for (int x = -4; x <= 4; x++) {
         for (int y = 6; y <= 13; y++) {
            boolean frame = Math.abs(x) >= 3 || y >= 11;
            c.set(x, y, -68, frame ? y == 12 && Math.abs(x) < 2 ? Blocks.GOLD_BLOCK : Blocks.CUT_SANDSTONE : dune(x, y, 68));
         }
      }
   }

   /** The clock's lost hand, lying from the ring way up on the crown of the hill. */
   static double handHigh(int x, int z) {
      double[] at = new double[1];
      double off = line(x, z, 49, -33, 2, -1, at), wide = at[0] < .12 ? 1 + at[0] * 12 : at[0] > .8 ? 2.1 : 2.4;
      return off > wide ? Double.NaN : half(1 + 22.4 * at[0]);
   }

   private static void hand(FloorCanvas c) {
      double[] at = new double[1];
      for (int x = -2; x <= 52; x++) {
         for (int z = -37; z <= 3; z++) {
            double h = handHigh(x, z);
            if (Double.isNaN(h)) {
               continue;
            }
            boolean rim = Double.isNaN(handHigh(x + 1, z)) || Double.isNaN(handHigh(x - 1, z)) || Double.isNaN(handHigh(x, z + 1)) || Double.isNaN(handHigh(x, z - 1));
            Block whole = rim ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_CUT_COPPER, thin = rim ? Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB : Blocks.WAXED_CUT_COPPER_SLAB;
            int top = (int)Math.floor(h);
            if (top >= 1 || h > top) {
               if (h > top) {
                  c.set(x, top, z, slab(thin, false));
               } else {
                  c.air(x, top, z);
               }
               if (top >= 1) {
                  c.set(x, top - 1, z, whole);
               }
               for (int y = top + 1; y <= top + 3; y++) {
                  c.air(x, y, z);
               }
            }
         }
      }
      // down the west side: worn steps
      for (int x = -47; x <= -3; x++) {
         for (int z = -10; z <= 1; z++) {
            if (line(x, z, -3, -1, -46, -8, at) <= 1.6) {
               double h = ground(x, z, 1);
               int top = (int)Math.floor(h);
               if (h > top) {
                  c.set(x, top, z, slab(Blocks.SANDSTONE_SLAB, false));
               } else if (top >= 1) {
                  c.set(x, top - 1, z, Blocks.SANDSTONE);
               }
            }
         }
      }
   }

   private static void sill(FloorCanvas c, int arrangement) {
      // the bronze foot the glass stands in
      for (int x = -80; x <= 80; x++) {
         for (int z = -80; z <= 80; z++) {
            double r = Math.hypot(x, z);
            if (r > 80 || r < 72.6) {
               continue;
            }
            if (r < 76) {
               c.put(x, -1, z, Blocks.WAXED_EXPOSED_CUT_COPPER);
               continue;
            }
            boolean edge = r > 79 || r < 77;
            for (int y = -2; y <= 3; y++) {
               if (edge || y == 3) {
                  c.set(x, y, z, y == 3 && r > 77 && r < 79 ? Blocks.WAXED_CUT_COPPER : y == 1 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_EXPOSED_CUT_COPPER);
               }
            }
         }
      }
      for (int x = -13; x <= 13; x++) {
         for (int z = 66; z <= 89; z++) {
            boolean rim = Math.abs(x) >= 12 || z == 66 || z >= 88;
            if (Math.abs(x) == 13 || z == 89) {
               for (int y = 6; y <= 16; y++) {
                  if (z > 72) {
                     c.put(x, y, z, Blocks.BARRIER);
                  }
               }
               continue;
            }
            for (int y = -2; y <= 5; y++) {
               if (y >= 4 || rim) {
                  c.set(x, y, z, y == 5 ? Math.abs(x) <= 3 ? Blocks.SMOOTH_SANDSTONE : rim ? Blocks.WAXED_CUT_COPPER : Sculpt.hash(x, y, z) < .2 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE
                     : y == 2 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
               }
            }
            for (int y = 6; y <= 15; y++) {
               c.air(x, y, z);
            }
         }
      }
      int side = arrangement == 0 ? -1 : 1;
      for (int x = -12; x <= 12; x++) {
         // a broken parapet to the north, and rails along the sides
         double k = Sculpt.hash(x, 12, 3);
         if (Math.abs(x) > 1) {
            if (k < .45) {
               c.set(x, 6, 66, Blocks.CUT_SANDSTONE);
               if (k < .1) {
                  c.set(x, 7, 66, slab(Blocks.CUT_SANDSTONE_SLAB, false));
               }
            } else if (k < .75) {
               c.set(x, 6, 66, slab(Blocks.CUT_SANDSTONE_SLAB, false));
            }
         }
         c.set(x, 6, 88, Math.abs(x) % 4 == 0 ? Blocks.CUT_SANDSTONE.defaultBlockState() : slab(Blocks.CUT_SANDSTONE_SLAB, false));
      }
      for (int z = 66; z <= 88; z++) {
         for (int s = -1; s <= 1; s += 2) {
            if (s != side || z > 70) {
               c.set(s * 12, 6, z, z % 4 == 0 ? Blocks.CUT_SANDSTONE.defaultBlockState() : slab(Blocks.CUT_SANDSTONE_SLAB, false));
            }
         }
      }
      // sand blown in over the threshold
      for (int x = -9; x <= 9; x++) {
         for (int z = 69; z <= 74; z++) {
            if (Math.abs(x) + Math.abs(z - 71) * 2.2 < 5 + 4 * Sculpt.hash(x / 2, 7, z)) {
               c.set(x, 5, z, sand.get());
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int y = 6; y <= 11; y++) {
            c.set(s * 9, y, 73, y == 11 ? Blocks.GOLD_BLOCK : y == 6 || y == 10 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_CUT_COPPER);
         }
      }
   }

   // ---------------------------------------------------------------- the upper bulb

   /** The five pillars that stand on the Bowl, outside its widest crater. */
   static final int[][] STANDING = new int[5][];

   static {
      for (int k = 0; k < 5; k++) {
         double a = Math.toRadians(18 + 72 * k);
         STANDING[k] = new int[]{(int)Math.round(Math.cos(a) * 40), (int)Math.round(Math.sin(a) * 40)};
      }
   }

   private static void upper(FloorCanvas c) {
      for (int x = -56; x <= 56; x++) {
         for (int z = -56; z <= 56; z++) {
            double h = bowl(x, z, EDGES[0]);
            if (!Double.isNaN(h) && Math.hypot(x, z) <= bulb(h) - .4) {
               column(c, x, z, h, (int)Math.floor(h) - 2, null, sandSlab.get());
            }
         }
      }
      for (int k = 0; k < 5; k++) {
         pillar(c, STANDING[k][0], BOWL - 1, STANDING[k][1], 6 + (int)(5 * Sculpt.hash(k, 7, 7)), (Sculpt.hash(k, 8, 7) - .5) * .4, (Sculpt.hash(k, 9, 7) - .5) * .4, k % 2 == 0);
      }
      // what the hunters walked over, over their heads
      for (int x = -60; x <= 60; x++) {
         for (int z = -60; z <= 60; z++) {
            double r = Math.hypot(x, z);
            if (r > 60.4) {
               continue;
            }
            Block what = court(x, z) ? paving(x, z) : terraces(x, z) ? Blocks.CUT_SANDSTONE : r < 34 ? dial(x, z) : Sculpt.hash(x / 3, 1, z / 3) < .35 ? Blocks.SMOOTH_SANDSTONE : sand.get();
            c.set(x, CEILING, z, what == Blocks.WAXED_COPPER_GRATE ? Blocks.WAXED_EXPOSED_CUT_COPPER : what);
            int wall = Math.min(5, wall(x, z));
            for (int k = 1; k <= wall; k++) {
               c.set(x, CEILING - k, z, Sculpt.hash(x, k, z) < .2 ? Blocks.SANDSTONE : Blocks.CUT_SANDSTONE);
            }
         }
      }
      for (int[] at : HANGING) {
         for (int k = 1; k <= at[2]; k++) {
            boolean cap = k == at[2];
            for (int dx = cap ? -1 : 0; dx <= (cap ? 2 : 1); dx++) {
               for (int dz = cap ? -1 : 0; dz <= (cap ? 2 : 1); dz++) {
                  c.set(at[0] + dx, CEILING - k, at[1] + dz, cap ? Blocks.WAXED_CUT_COPPER : k % 5 == 3 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the glass and the light

   private static void glass(FloorCanvas c) {
      for (int y = 0; y <= 24; y++) {
         ringWall(c, y, bulb(y));
      }
      for (int y = 118; y <= 140; y++) {
         ringWall(c, y, bulb(y));
      }
      // the neck: bronze outside, gold laid in
      for (int x = -10; x <= 10; x++) {
         for (int z = -10; z <= 10; z++) {
            double r = Math.hypot(x, z);
            for (int y = 88; y <= 96; y++) {
               if (r > 5.6 && r <= (y == 88 || y == 96 ? 7.6 : y == 92 ? 9.6 : 8.9)) {
                  c.set(x, y, z, y == 92 && r > 8.9 ? Blocks.GOLD_BLOCK : y % 2 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_EXPOSED_CUT_COPPER);
               }
            }
         }
      }
   }

   private static void ringWall(FloorCanvas c, int y, double at) {
      int reach = (int)at + 2;
      for (int x = -reach; x <= reach; x++) {
         for (int z = -reach; z <= reach; z++) {
            double r = Math.hypot(x, z);
            if (r > at - .55 && r <= at + .75 && !(z > 0 && Math.abs(x) <= 7 && y >= 6 && y < 20) && c.empty(x, y, z)) {
               c.set(x, y, z, Sculpt.WALL);
            }
         }
      }
   }

   private static void light(FloorCanvas c, int x, int y, int z) {
      for (int k = 0; k < 4; k++) {
         if (c.empty(x, y + k, z)) {
            c.set(x, y + k, z, Sculpt.UNSEEN);
            return;
         }
      }
   }

   private static void lights(FloorCanvas c, int arrangement) {
      for (int x = -70; x <= 70; x += 7) {
         for (int z = -70; z <= 70; z += 7) {
            double r = Math.hypot(x, z);
            if (r <= 70) {
               light(c, x, (int)Math.ceil(ground(x, z, arrangement)) + 3, z);
            }
            if (r < 48 && r > 7) {
               light(c, x, (int)Math.ceil(bowl(x, z, EDGES[0])) + 3, z);
            }
            if (r < 60) {
               light(c, x, CEILING - 6, z);
            }
         }
      }
      for (int z = 70; z <= 86; z += 8) {
         for (int x = -8; x <= 8; x += 8) {
            light(c, x, 10, z);
         }
      }
      // round the neck, so that the sand above it is seen
      for (int k = 0; k < 8; k++) {
         double a = Math.PI * k / 4;
         light(c, (int)Math.round(Math.cos(a) * 12), 90, (int)Math.round(Math.sin(a) * 12));
         light(c, (int)Math.round(Math.cos(a) * 4), 98, (int)Math.round(Math.sin(a) * 4));
      }
      // where the Great Dial will lie open, over the hollow of the hill: seen only when the hill is gone
      for (int x = -28; x <= 28; x += 7) {
         for (int z = -28; z <= 28; z += 7) {
            if (Math.hypot(x, z) < 26 && c.empty(x, 3, z)) {
               c.set(x, 3, z, Sculpt.UNSEEN);
            }
         }
      }
   }
}
