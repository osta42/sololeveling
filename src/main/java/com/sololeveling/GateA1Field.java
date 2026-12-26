package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gate a1, The Last Charge: its ground, block by block. One valley of mud under a hill; banks and earthworks cut it into the
 * places of the fight. {@link #height} is asked by the carved things too, so that a spear stands in the ground and not over it.
 */
public final class GateA1Field {
   static final int WEST = -80, EAST = 80, NORTH = -96, SOUTH = 80;
   /** What a place is: open ground, flat mud, the road, the ditch, a bank. */
   private static final byte WILD = 0, FLAT = 1, ROAD = 2, TRENCH = 3, BANK = 4;
   private static final byte[][] HIGH = new byte[EAST - WEST + 1][SOUTH - NORTH + 1], KIND = new byte[EAST - WEST + 1][SOUTH - NORTH + 1];
   /** The ditch: a zigzag west of the Camp, and a blind sap off its second bend. */
   private static final double[][] DITCH = {{-48, 46}, {-68, 40}, {-50, 32}, {-69, 25}, {-60, 18}};
   /** The Lord's round in a hunt, eight wide and level. */
   static final double[][] ROUND = {{0, -22}, {-30, -22}, {-46, -12}, {-44, 6}, {-28, 20}, {-14, 26}, {0, 30}, {0, 46}, {0, 30}, {14, 26}, {28, 20}, {44, 6}, {46, -12}, {30, -22}};

   static {
      for (int x = WEST; x <= EAST; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            form(x, z);
         }
      }
   }

   private GateA1Field() {
   }

   /** Where feet stand, in the gate's own places. */
   public static int height(double x, double z) {
      return HIGH[Math.clamp((int)Math.floor(x + 0.5), WEST, EAST) - WEST][Math.clamp((int)Math.floor(z + 0.5), NORTH, SOUTH) - NORTH];
   }

   /** The same without steps: for what gallops over it. */
   public static double smooth(double x, double z) {
      double sum = 0;
      for (int i = -2; i <= 2; i++) {
         for (int k = -2; k <= 2; k++) {
            sum += height(x + i, z + k);
         }
      }
      return sum / 25;
   }

   private static int kind(int x, int z) {
      return x < WEST || x > EAST || z < NORTH || z > SOUTH ? WILD : KIND[x - WEST][z - NORTH];
   }

   /** Whether someone walks or fights here: no spear stands in it. */
   static boolean walked(double x, double z) {
      int k = kind((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5));
      return k == FLAT || k == ROAD || k == TRENCH;
   }

   static double along(double[][] way, double x, double z) {
      double best = 1e9;
      for (int i = 0; i + 1 < way.length; i++) {
         best = Math.min(best, segment(x, z, way[i][0], way[i][1], way[i + 1][0], way[i + 1][1]));
      }
      return best;
   }

   static double segment(double x, double z, double ax, double az, double bx, double bz) {
      double dx = bx - ax, dz = bz - az, t = Math.clamp(((x - ax) * dx + (z - az) * dz) / Math.max(1e-9, dx * dx + dz * dz), 0.0, 1.0);
      return Math.hypot(x - ax - dx * t, z - az - dz * t);
   }

   private static double rect(double x, double z, double x0, double z0, double x1, double z1) {
      return Math.hypot(Math.max(0, Math.max(x0 - x, x - x1)), Math.max(0, Math.max(z0 - z, z - z1)));
   }

   // ---------------------------------------------------------------- the shape of the ground

   private static void form(int x, int z) {
      int a = Math.abs(x);
      double field = Math.hypot(x, z + 22), fort = Math.hypot(a - 60, z - 2), round = along(ROUND, x, z);
      double flat = Math.min(Math.min(rect(a, z, 0, 31, 37, 58), rect(a, z, 0, 9, 31, 33)), Math.min(Math.max(0, field - 36), Math.max(0, fort - 14)));
      flat = Math.min(flat, Math.min(rect(a, z, 35, 13, 74, 58), Math.max(0, round - 5)));
      double rough = (Sculpt.blob(x, z, 41) - 0.5) * 3.4 + (Sculpt.blob(x * 3, z * 3, 43) - 0.5) * 1.2;
      double h = Math.max(-1, rough * Math.min(1, flat / 4));
      byte kind = flat <= 0 ? FLAT : WILD;
      h += 22 * Math.exp(-(Math.pow(x + 6, 2) / 3000 + Math.pow(z + 88, 2) / 700)) * Math.clamp((-46.0 - z) / 12, 0.0, 1.0);
      if (a > 72) {
         h = Math.max(h, (a - 72) * 1.5 + rough * 0.6);
         kind = WILD;
      }
      if (z > 58) {
         h = Math.max(h, Math.min(12, (z - 58) * 1.5) + rough * 0.6);
         kind = WILD;
      }
      for (int s = -1; s <= 1; s += 2) {
         double d = Math.hypot(x - (s < 0 ? -56 : 52), z + (s < 0 ? 66 : 58));
         if (d < 16) {
            double foot = s < 0 ? 6 : 5, k = Math.clamp((16 - d) / 6, 0.0, 1.0);
            h = h * (1 - k) + foot * k;
         }
      }
      // banks: never lower than the ground they stand on
      int bank = 0;
      if (field > 30 && field <= 36) {
         boolean gap = a <= 5 && z > 0 || Math.abs(z + 22) <= 4;
         bank = gap ? 0 : field > 31.2 && field < 34.6 ? 4 : 3;
      }
      if (field > 36) {
         boolean camp = z >= 31 && z <= 33 && a <= 37 || a >= 35 && a <= 37 && z >= 31 && z <= 58;
         if (camp && !(z <= 33 && a <= 5) && !(a >= 35 && Math.abs(z - 46) <= 4)) {
            bank = 3;
         }
         boolean crossing = a >= 29 && a <= 31 && z >= 9 && z <= 33 && Math.abs(z - 20) > 4 || z >= 9 && z <= 11 && a <= 31 && a > 5;
         if (crossing) {
            bank = 3;
         }
         if (fort > 11 && fort <= 14) {
            boolean door = Math.abs(a - 60) <= 3 && z > 2 || Math.abs(z - 2) <= 3 && a < 60;
            bank = door ? 0 : fort > 12 && fort < 13.4 ? 4 : 3;
         } else if (fort > 14) {
            boolean south = (z == 13 || z == 14) && a >= 43 && a <= 74 && Math.abs(a - 60) > 3;
            boolean side = (a == 43 || a == 44) && z >= 13 && z <= 58 && Math.abs(z - 46) > 4;
            boolean way = (z == 40 || z == 41 || z == 51 || z == 52) && a >= 37 && a <= 44;
            if (south || side || way) {
               bank = 3;
            }
         }
      }
      if (bank > 0) {
         h = Math.max(h, Math.round(h * 0.5) + bank);
         kind = BANK;
      }
      // the ditch, and the ground beside it a step higher
      if (x <= -40 && z >= 12 && z <= 58) {
         double way = along(DITCH, x, z), sap = segment(x, z, -68, 40, -73, 40);
         boolean first = x >= -48 && Math.abs(z - 46) <= 2.5, last = z <= 18 && Math.abs(x + 60) <= 2.5;
         if (first && x < -40) {
            h = -4 * Math.clamp((-40.0 - x) / 8, 0.0, 1.0);
            kind = TRENCH;
         } else if (last) {
            h = -4 + 4 * (18.0 - z) / 6;
            kind = TRENCH;
         } else if (way <= 2.6 || sap <= 1.6) {
            h = -4;
            kind = TRENCH;
         } else if (bank == 0 && x <= -45 && z >= 15 && x >= -72) {
            h = 1;
            kind = FLAT;
            int[][] steps = {{-58, 1}, {-50, -1}, {-66, 1}, {-53, -1}};
            double[] from = {43, 45.4, 26.1, 30.9};
            for (int i = 0; i < 4; i++) {
               if (x == steps[i][0] || x == steps[i][0] + 1) {
                  // steps cut into its side, one block each
                  double k = 0;
                  for (int q = (int)Math.round(from[i]); q != z && Math.abs(q - from[i]) < 12; q += steps[i][1]) {
                     k += along(DITCH, x, q + steps[i][1]) > 2.6 ? 1 : 0;
                  }
                  if ((z - from[i]) * steps[i][1] > 0 && k >= 1 && k < 5) {
                     h = -4 + k;
                     kind = TRENCH;
                  }
               }
            }
         }
      }
      // the road and its ramp, in a cutting
      if (z >= 57 && a <= 9) {
         double road = Math.min(5, (z - 57) * 5 / 8.0);
         if (a <= (z >= 65 ? 7 : 5)) {
            h = road;
            kind = ROAD;
         } else if (z > 58) {
            h = Math.max(h, road + 2.6);
            kind = BANK;
         }
      }
      HIGH[x - WEST][z - NORTH] = (byte)Math.clamp(Math.round(h), -4, 24);
      KIND[x - WEST][z - NORTH] = kind;
   }

   // ---------------------------------------------------------------- blocks

   private static Block mud(int x, int y, int z) {
      double p = Sculpt.blob(x * 2, z * 2, 7 + y) * 0.75 + Sculpt.hash(x, y, z) * 0.25;
      return p < 0.36 ? Blocks.COARSE_DIRT : p < 0.62 ? Blocks.PACKED_MUD : p < 0.72 ? Blocks.ROOTED_DIRT : Blocks.BROWN_TERRACOTTA;
   }

   private static BlockState lying(boolean alongX) {
      return Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static int at(int x, int z) {
      return HIGH[Math.clamp(x, WEST, EAST) - WEST][Math.clamp(z, NORTH, SOUTH) - NORTH];
   }

   static void build(FloorCanvas c, int arrangement) {
      for (int x = WEST; x <= EAST; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            column(c, x, z);
         }
      }
      road(c);
      walls(c);
      engine(c);
      tower(c, -56, -66, 11);
      tower(c, 52, -58, 12);
      shelters(c, arrangement);
      lights(c, arrangement);
   }

   private static void column(FloorCanvas c, int x, int z) {
      int h = at(x, z), kind = kind(x, z), e = at(x + 1, z), w = at(x - 1, z), s = at(x, z + 1), n = at(x, z - 1), low = Math.min(h, Math.min(Math.min(e, w), Math.min(s, n)));
      boolean trench = kind != TRENCH && (kind(x + 1, z) == TRENCH || kind(x - 1, z) == TRENCH || kind(x, z + 1) == TRENCH || kind(x, z - 1) == TRENCH);
      for (int y = low - 2; y < h; y++) {
         boolean top = y == h - 1, bare = y >= low;
         if (kind == ROAD) {
            int edge = z >= 65 ? 7 : 5;
            boolean kerb = Math.abs(x) == edge;
            double p = Sculpt.hash(x, y, z);
            c.set(x, y, z, kerb ? p < 0.3 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS : Sculpt.blob(x * 2, z * 2, 5) > 0.58 ? p < 0.5 ? Blocks.COARSE_DIRT : Blocks.GRAVEL : p < 0.7 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL);
         } else if (trench && y >= low && low < 0) {
            // lined with boards between posts, the earth showing where one is gone
            c.set(x, y, z, Math.floorMod(x + z, 5) == 0 ? Blocks.DARK_OAK_LOG.defaultBlockState() : Sculpt.hash(x, y, z) < 0.16 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
         } else if (kind == BANK && bare && h - low >= 2) {
            boolean alongX = Math.min(s, n) <= Math.min(e, w);
            int run = Math.floorDiv(alongX ? x : z, 5);
            c.set(x, y, z, top ? Blocks.COARSE_DIRT.defaultBlockState() : Sculpt.hash(run, y, alongX ? z : x) < 0.27 ? (Sculpt.hash(x, y, z) < 0.5 ? Blocks.PACKED_MUD : Blocks.MUD_BRICKS).defaultBlockState() : lying(alongX));
         } else if (kind == TRENCH && top) {
            c.set(x, y, z, Sculpt.blob(x * 2, z * 2, 3) > 0.62 ? Blocks.GRAVEL : Blocks.PACKED_MUD);
         } else {
            c.set(x, y, z, kind == BANK && top ? Sculpt.hash(x, 3, z) < 0.7 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD : mud(x, y, z));
         }
      }
      double field = Math.hypot(x, z + 22);
      if (kind == FLAT && h == low && at(x + 1, z + 1) == h && at(x - 1, z - 1) == h && h == Math.max(Math.max(e, w), Math.max(s, n))
         && Sculpt.blob(x * 2 + 400, z * 2 + 60, 77) > (field < 29 ? 0.7 : 0.79)) {
         c.set(x, h - 1, z, FloorBlocks.BLACK_ICE.get());
         c.set(x, h - 2, z, Blocks.PACKED_MUD);
      }
      // duckboards down the middle of the ditch
      if (kind == TRENCH && h == -4 && along(DITCH, x, z) <= 1.1 && Sculpt.hash(x, 9, z) > 0.12) {
         c.set(x, h, z, Blocks.SPRUCE_SLAB);
      }
   }

   private static void road(FloorCanvas c) {
      // a trodden strip through the Camp's gates and the Crossing
      for (int z = 34; z <= 56; z++) {
         for (int x = -3; x <= 3; x++) {
            if (Sculpt.hash(x, 21, z) < 0.34 - Math.abs(x) * 0.05) {
               c.set(x, -1, z, Blocks.GRAVEL);
            }
         }
      }
      // hoof prints: a line of spots two apart, from each side gate to where the courier sits
      double[][] east = {{36, 49}, {48, 53}, {56, 57}, {68, 56}, {70, 52}}, west = {{-36, 46}, {-40, 46}};
      for (double[][] way : new double[][][] {east, west}) {
         double left = 0;
         for (int i = 0; i + 1 < way.length; i++) {
            double l = Math.hypot(way[i + 1][0] - way[i][0], way[i + 1][1] - way[i][1]);
            for (; left < l; left += 2.4) {
               int x = (int)Math.round(way[i][0] + (way[i + 1][0] - way[i][0]) * left / l), z = (int)Math.round(way[i][1] + (way[i + 1][1] - way[i][1]) * left / l);
               if (at(x, z) == 0) {
                  c.set(x, -1, z, Blocks.GRAVEL);
               }
            }
            left -= l;
         }
      }
   }

   /** Unseen: round the whole field, and on every bank that must not be climbed. */
   private static void walls(FloorCanvas c) {
      for (int x = WEST + 1; x < EAST; x++) {
         for (int z = -58; z <= SOUTH; z++) {
            int a = Math.abs(x);
            double field = Math.hypot(x, z + 22);
            boolean gapN = a <= 5 && z >= 30 && z <= 34, gate = Math.abs(z - 46) <= 4;
            boolean ring = field > 32.4 && field <= 33.5 && !(a <= 5 && z > 0) && Math.abs(z + 22) > 4;
            boolean outer = a == 75 && z >= -50 && z <= 61 || z == -50 && field > 33 && a <= 75 || z == 61 && a >= 7 && a <= 75 || a == 8 && z >= 58 || z == SOUTH && a <= 8 || a == 6 && z >= 58 && z <= 65
               || z == 65 && a >= 6 && a <= 8;
            boolean camp = a == 36 && z >= 32 && z <= 60 && !gate || z == 32 && a <= 36 && !gapN;
            boolean zone = a == 43 && z >= 13 && z <= 60 && !gate || z == 14 && a >= 43 && a <= 75 && Math.abs(a - 60) > 3 || (z == 41 || z == 51) && a >= 36 && a <= 43;
            if (ring || outer || camp || zone) {
               for (int y = at(x, z); y <= (ring || outer ? 14 : 10); y++) {
                  if (c.empty(x, y, z)) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
               }
            }
         }
      }
   }

   /** A siege tower on its side: its storeys are rooms one behind the other, its skin is the roof. */
   private static void engine(FloorCanvas c) {
      BlockState beamZ = lying(false), beamX = lying(true), post = Blocks.DARK_OAK_LOG.defaultBlockState();
      for (int z = 14; z <= 54; z++) {
         boolean frame = (z - 14) % 8 == 0;
         for (int x = 54; x <= 66; x++) {
            for (int y = -1; y <= 9; y++) {
               boolean side = x == 54 || x == 66, roof = y == 9, floor = y == -1;
               if (!side && !roof && !floor) {
                  if (!frame) {
                     c.air(x, y, z);
                  }
                  continue;
               }
               double p = Sculpt.hash(x, y, z);
               if (floor) {
                  c.set(x, y, z, p < 0.16 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
               } else if (side && roof || side && y == 4) {
                  c.set(x, y, z, beamZ);
               } else if (frame || (z - 14) % 8 == 4 && side) {
                  c.set(x, y, z, roof ? beamX : post);
               } else if (p > 0.13 || z < 17) {
                  // boards run along it, each a little different
                  c.set(x, y, z, Sculpt.hash(roof ? x : y, 5, z / 7) < 0.45 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
               } else {
                  c.air(x, y, z);
               }
            }
         }
      }
      // what were its floors: walls now, with a hatch to the left, the right, the left, the right
      for (int k = 0; k < 4; k++) {
         int z = 46 - k * 8, from = k % 2 == 0 ? 55 : 62;
         for (int x = 55; x <= 65; x++) {
            for (int y = 0; y <= 8; y++) {
               boolean hatch = x >= from && x < from + 4 && y <= 4;
               if (hatch) {
                  c.air(x, y, z);
               } else {
                  boolean rim = x >= from - 1 && x <= from + 4 && y <= 5;
                  c.set(x, y, z, rim ? y == 5 ? beamX : post : Sculpt.hash(x, 8, k) < 0.4 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
               }
            }
         }
      }
      // its top end is open to the Yard, its foot stands on edge; the way in is a break in its side
      for (int x = 54; x <= 66; x++) {
         for (int y = 0; y <= 9; y++) {
            boolean open = x >= 57 && x <= 63 && y <= 5;
            if (open) {
               c.air(x, y, 14);
            } else {
               c.set(x, y, 14, y == 9 || y == 6 && x >= 56 && x <= 64 ? beamX : x % 6 == 0 ? post : Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
            c.set(x, y, 54, y % 4 == 1 || x % 4 == 2 ? y % 4 == 1 ? beamX : post : Blocks.DARK_OAK_PLANKS.defaultBlockState());
         }
      }
      for (int z = 47; z <= 51; z++) {
         for (int y = 0; y <= 4 - (z == 47 || z == 51 ? 1 : 0); y++) {
            c.air(54, y, z);
         }
      }
      for (int k = 0; k < 5; k++) {
         int z = 18 + k * 8;
         // an old shutter in the roof, barred
         for (int x = 59; x <= 61; x++) {
            c.set(x, 9, z, Blocks.IRON_BARS);
            c.set(x, 9, z + 1, Blocks.IRON_BARS);
         }
         c.set(60, 6, z, light(8));
         c.set(k % 2 == 0 ? 56 : 64, 3, z, light(7));
      }
   }

   /** A war tower: four leaning legs, six floors, a skin torn open by years; its braces, cloth and fire are carved. */
   private static void tower(FloorCanvas c, int cx, int cz, int seed) {
      int foot = at(cx, cz);
      BlockState post = Blocks.DARK_OAK_LOG.defaultBlockState();
      for (int y = -2; y <= 46; y++) {
         double w = 7 - Math.max(0, y) * 2 / 46.0;
         int q = (int)Math.round(w);
         for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
               c.set(cx + a * q, foot + y, cz + b * q, post);
               c.set(cx + a * (q - 1), foot + y, cz + b * q, post);
               c.set(cx + a * q, foot + y, cz + b * (q - 1), post);
            }
         }
         int storey = Math.floorDiv(y - 3, 8), in = Math.floorMod(y - 3, 8);
         if (y < 3 || storey > 5) {
            continue;
         }
         if (in == 0) {
            for (int i = -q; i <= q; i++) {
               c.set(cx + i, foot + y, cz - q, lying(true));
               c.set(cx + i, foot + y, cz + q, lying(true));
               c.set(cx - q, foot + y, cz + i, lying(false));
               c.set(cx + q, foot + y, cz + i, lying(false));
               for (int k = -q + 1; k < q; k++) {
                  if (Math.abs(i) < q && Sculpt.hash(cx + i, y, cz + k) > 0.22) {
                     c.set(cx + i, foot + y, cz + k, Blocks.DARK_OAK_PLANKS);
                  }
               }
            }
         } else if (storey < 5) {
            for (int side = 0; side < 4; side++) {
               if (Sculpt.hash(side, storey, seed) < 0.36 || side == 3 && storey == 3) {
                  continue;
               }
               for (int i = -q + 1; i < q; i++) {
                  // each board torn off at its own height
                  if (in <= 7 * Sculpt.hash(i + side * 20, storey, seed + 3) * 1.6) {
                     int x = side < 2 ? cx + i : cx + (side == 2 ? -q : q), z = side == 0 ? cz - q : side == 1 ? cz + q : cz + i;
                     if (c.empty(x, foot + y, z)) {
                        c.set(x, foot + y, z, Sculpt.hash(i, side, storey) < 0.5 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
                     }
                  }
               }
            }
         }
      }
      // the crown: a broken row of boards, and the pole of its flag
      for (int i = -5; i <= 5; i++) {
         for (int y = 44; y <= 44 + (int)(3 * Sculpt.hash(i, seed, 1)); y++) {
            c.set(cx + i, foot + y, cz + 5, Blocks.SPRUCE_PLANKS);
            c.set(cx - 5, foot + y, cz + i, Blocks.DARK_OAK_PLANKS);
         }
      }
      for (int y = 43; y <= 45; y++) {
         c.set(cx, foot + y, cz, post);
      }
      // a pan of fire on the fourth floor, seen from the whole field
      int y = foot + 28;
      for (int i = -2; i <= 2; i++) {
         c.set(cx + i, y, cz + 3, Blocks.MAGMA_BLOCK);
         c.set(cx + i, y, cz + 4, Blocks.IRON_BARS);
         c.set(cx + i, y, cz + 2, Blocks.IRON_BARS);
      }
      c.set(cx, y + 2, cz + 3, light(15));
      c.set(cx, y + 2, cz + 7, light(15));
      c.set(cx, y - 7, cz + 8, light(13));
   }

   /** Where the tents stand: x, z, and how they are turned. The carved tents ask here too. */
   static final int[][] TENTS = {{-30, 37, 0}, {-14, 37, 0}, {12, 37, 0}, {20, 37, 0}, {29, 37, 0}, {-29, 55, 180}, {-20, 55, 180}, {-11, 55, 180}, {13, 55, 180}, {30, 55, 180}};
   /** Fires that burn in both arrangements. */
   static final int[][] FIRES = {{4, 47}, {-9, 39}, {8, 40}, {24, 41}, {-24, 53}, {-16, 53}, {18, 52}, {-60, 2}, {60, 2}};

   /** What is carved and stands in the way: something to stop at inside it. */
   private static void shelters(FloorCanvas c, int arrangement) {
      for (int[] t : TENTS) {
         for (int x = -2; x <= 2; x++) {
            for (int z = -1; z <= 1; z++) {
               for (int y = 0; y <= 2 - Math.abs(x) / 2; y++) {
                  c.set(t[0] + x, y, t[1] + z, Sculpt.WALL);
               }
            }
         }
      }
      // two wagons on the side of the way through
      int s = arrangement == 0 ? -1 : 1;
      for (int[] w : new int[][] {{s * 26, 42}, {s * 30, 50}}) {
         c.fill(w[0] - 2, 0, w[1] - 1, w[0] + 2, 1, w[1] + 1, Sculpt.WALL);
      }
      // the Press
      c.fill(-8, 0, 20, 8, 2, 22, Sculpt.WALL);
      // the engine's wheels
      c.fill(67, 0, 51, 68, 5, 54, Sculpt.WALL);
      c.fill(52, 0, 53, 53, 5, 56, Sculpt.WALL);
   }

   private static void lights(FloorCanvas c, int arrangement) {
      for (int x = -73; x <= 73; x += 7) {
         for (int z = -52; z <= 78; z += 7) {
            double field = Math.hypot(x, z + 22);
            int h = at(x, z);
            if (Math.abs(x) <= 7 && z >= 5 && z <= 16 || Math.abs(x) <= 7 && z >= 30 && z <= 36 || Math.abs(z + 22) <= 5 && Math.abs(x) > 27 && Math.abs(x) < 38) {
               continue;
            }
            if (c.empty(x, h + 5, z)) {
               c.set(x, h + 5, z, light(field < 31 ? 11 : 9));
            }
         }
      }
      for (double[] p : DITCH) {
         c.put((int)p[0], -1, (int)p[1], Blocks.LIGHT);
         c.set((int)p[0], -1, (int)p[1], light(8));
      }
      for (int[] f : FIRES) {
         c.set(f[0], 2, f[1], light(14));
      }
      int s = arrangement == 0 ? 1 : -1;
      c.set(s * 27, 3, 46, light(15));
      c.set(s * 15, 3, 44, light(14));
      // the hill, dim, so that its ranks are more than a black edge
      for (int x = -48; x <= 36; x += 12) {
         for (int z = -88; z <= -58; z += 10) {
            int y = at(x, z) + 6;
            if (c.empty(x, y, z)) {
               c.set(x, y, z, light(7));
            }
         }
      }
   }
}
