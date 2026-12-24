package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Where everything stands on floor 11 (docs/floors/11-cold-store.md): one list of racks, sleepers' blocks and clear
 * walls. The blocks, the carved figures, the fight and the way creatures find round the racks all read it.
 */
public final class Floor11Aisles {
   /** A standing run of ice blocks, 3 deep, 8 high: x is its middle column; its figures look along {@code face} (1 east, -1 west). */
   public record Run(int x, int z0, int z1, boolean clear, int face) {
      /** The middles of its blocks along z. What three does not divide into is a steel cheek at its end. */
      public int[] blocks() {
         int length = this.z1 - this.z0 + 1, from = this.z0 + (length % 3 == 0 ? 0 : 1);
         int[] all = new int[length / 3];
         for (int i = 0; i < all.length; i++) {
            all[i] = from + 1 + i * 3;
         }
         return all;
      }

      boolean cheek(int z) {
         int rest = (this.z1 - this.z0 + 1) % 3;
         return z == this.z0 && rest > 0 || z == this.z1 && rest == 2;
      }
   }

   /** A block with a sleeper in it: its middle, the way it looks, and its group. */
   public record Cell(int group, int x, int z, int fx, int fz, boolean alone) {
      float yaw() {
         return this.fx > 0 ? -90.0F : this.fx < 0 ? 90.0F : this.fz > 0 ? 0.0F : 180.0F;
      }
   }

   public static final List<Run> RUNS = new ArrayList<>();
   public static final Cell[] CELLS = {new Cell(1, -15, 43, 1, 0, false), new Cell(1, -15, 49, 1, 0, false), new Cell(2, -25, 31, 1, 0, false), new Cell(3, -12, 6, 0, 1, true),
      new Cell(4, 15, -15, 1, 0, false), new Cell(5, 5, -22, 1, 0, false), new Cell(7, -23, -42, 1, 0, true), new Cell(7, 23, -42, -1, 0, true)};
   /** Clear walls: x from, x to, z, height. The last one shuts the House. */
   static final int[][] WALLS = {{-3, 3, 44, 6}, {-13, -7, 53, 6}, {7, 13, 53, 6}, {-13, -7, 36, 6}, {7, 13, 36, 6}, {-23, -17, 45, 6}, {17, 23, 45, 6}, {17, 23, 32, 6}, {-3, 3, -20, 6}, {7, 13, -17, 6}};
   /** Rolling racks: their middle column at rest, z from and to, and where the wheel is. */
   public static final int[][] ROLLING = {{-25, -17, -5, -18}, {-25, -33, -23, -22}, {25, -17, -5, -18}, {25, -33, -23, -22}};
   /** Warm grates: their middles; each reaches 2 to every side. */
   static final int[][] GRATES = {{-24, 13}, {24, 13}, {-30, -20}, {30, -20}};
   /** The House's rows: the height each one's floor is at; the last is the cap. */
   public static final int[] ROW = {2, 4, 7, 9, 12, 14, 17, 19, 22, 24, 27, 29, 32};
   /** Where fan-winged ones hang. */
   public static final int[][] HOOKS = {{-17, 30}, {-17, 33}, {-17, 36}, {17, -5}, {17, -7}, {17, -13}};

   static {
      for (int s = -1; s <= 1; s += 2) {
         run(s * 5, 27, 45, true, -s);
         run(s * 5, 50, 53, true, -s);
         run(s * 15, 27, 37, true, -s);
         run(s * 15, 42, 53, true, -s);
         run(s * 35, 27, 53, true, -s);
         run(s * 5, -33, -31, true, 1);
         run(s * 5, -26, -15, true, 1);
         run(s * 5, -10, -5, true, 1);
         run(s * 15, -17, -13, false, 1);
         run(s * 15, -8, -5, false, 1);
         run(s * 15, -33, -23, false, 1);
         run(s * 35, -17, -5, false, -s);
         run(s * 35, -33, -23, false, -s);
      }
      run(-25, 27, 53, true, 1);
      run(25, 27, 33, true, -1);
      run(25, 38, 53, true, -1);
   }

   private Floor11Aisles() {
   }

   private static void run(int x, int z0, int z1, boolean clear, int face) {
      RUNS.add(new Run(x, z0, z1, clear, face));
   }

   /** Blocks carried off: only wet squares are left on the upper shelf. */
   public static boolean missing(int x, int z, int storey) {
      return storey == 1 && (Math.abs(x) == 5 || x == 15) && (z == 29 || z == 32);
   }

   /** A rimed block with a wiped pane. */
   public static boolean pane(int x, int z, int storey) {
      return cell(x, z) < 0 && Sculpt.hash(x, storey * 5 + 1, z) < 0.42;
   }

   /** The sleeper's block here, or -1. */
   public static int cell(int x, int z) {
      for (int i = 0; i < CELLS.length; i++) {
         if (CELLS[i].x == x && CELLS[i].z == z) {
            return i;
         }
      }
      return -1;
   }

   static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   static BlockState ice() {
      return FloorBlocks.CLEAR_ICE.get().defaultBlockState();
   }

   /** How far a place in the House is from the middle of its round: straight out in the south, round in the north. */
   static double round(int x, int z) {
      return z < -45 ? Math.hypot(x, z + 46) : Math.abs(x);
   }

   static int dome(double d) {
      return 32 + (int)Math.round(6 * Math.sqrt(Math.max(0, 1 - d * d / (34.6 * 34.6))));
   }

   static final int ROWLIGHT = 13;

   /** Here in a row stands one of its lights. */
   static boolean lit(int x, int z) {
      return Math.floorMod(x * 5 + z * 3, 6) == 0;
   }

   /** The stairs that part the rows into four wedges. */
   static boolean stair(int x, int z) {
      double d = Math.hypot(x, z + 46), a = Math.toDegrees(Math.atan2(-(z + 46), x));
      return Math.min(Math.abs(a - 45), Math.min(Math.abs(a - 90), Math.abs(a - 135))) * d * Math.PI / 180 < 1.3;
   }

   // ---------------------------------------------------------------- the blocks

   static void build(FloorCanvas c) {
      ground(c);
      shell(c);
      south(c);
      house(c);
      for (Run run : RUNS) {
         lay(c, run);
      }
      for (Cell cell : CELLS) {
         if (cell.alone) {
            alone(c, cell);
         }
      }
      for (int[] w : WALLS) {
         c.fill(w[0], 0, w[2], w[1], w[3] - 1, w[2], ice());
      }
      for (int[] r : ROLLING) {
         c.fill(r[0] - 1, 0, r[1], r[0] + 1, 7, r[2], Sculpt.WALL);
      }
      crossing(c);
      lamps(c);
   }

   private static void ground(FloorCanvas c) {
      for (int x = -45; x <= 49; x++) {
         for (int z = -38; z <= 61; z++) {
            boolean joint = Math.floorMod(x, 4) == 2 || Math.floorMod(z, 4) == 0;
            int ax = Math.abs(x);
            boolean racks = z >= 27 && z <= 53 || z >= -33 && z <= -5;
            boolean foot = racks && ax <= 37 && (ax == 7 || ax == 13 || ax == 17 || ax == 23 || ax == 27 && z > 0 || ax == 33 || ax == 37 || ax == 3);
            if (foot) {
               c.set(x, -1, z, Blocks.WAXED_OXIDIZED_COPPER_GRATE);
               c.set(x, -2, z, Blocks.POLISHED_BLACKSTONE);
            } else {
               c.set(x, -1, z, joint ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF);
            }
         }
      }
      // the rolling racks' tracks, flush
      for (int[] r : ROLLING) {
         for (int z : new int[] {r[1] + 1, r[2] - 1}) {
            c.fill(r[0] - 5, -1, z, r[0] + 5, -1, z, Blocks.POLISHED_BLACKSTONE);
         }
      }
      for (int[] g : GRATES) {
         for (int x = g[0] - 3; x <= g[0] + 3; x++) {
            for (int z = g[1] - 3; z <= g[1] + 3; z++) {
               boolean rim = Math.max(Math.abs(x - g[0]), Math.abs(z - g[1])) == 3;
               if (rim) {
                  if (z >= -22 && z <= -18 || z > 0) {
                     c.set(x, -1, z, Blocks.POLISHED_BLACKSTONE);
                  }
               } else {
                  c.set(x, -1, z, Blocks.WAXED_EXPOSED_COPPER_GRATE);
                  c.set(x, -2, z, Blocks.MAGMA_BLOCK);
               }
            }
         }
      }
      // where the ice is dragged: from the cork door north, and across to the saw
      for (int z = 5; z <= 22; z++) {
         c.set(-2, -1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         c.set(2, -1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
      }
   }

   /** Cork boards between ribs over a foot of lead, white where the frost has got to. */
   static Block cork(int u, int y, int seed) {
      if (y < 2) {
         return y == 1 && Math.floorMod(u, 8) == 4 ? Blocks.CHISELED_DEEPSLATE : Blocks.SMOOTH_BASALT;
      }
      double frost = Sculpt.hash(u, y, seed), high = y > 10 ? 0.07 : 0.02;
      if (frost < high) {
         return frost < high * 0.6 ? Blocks.SNOW_BLOCK : Blocks.PACKED_ICE;
      }
      if (y % 5 == 1) {
         return Blocks.STRIPPED_SPRUCE_WOOD;
      }
      return Sculpt.hash(Math.floorDiv(u, 4), y / 5, seed + 3) < 0.55 ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.STRIPPED_SPRUCE_WOOD;
   }

   private static void shell(FloorCanvas c) {
      for (int z = -38; z <= 60; z++) {
         boolean high = z >= 4 && z <= 22, rib = Math.floorMod(z, 8) == 3;
         int top = high ? 26 : 16;
         for (int y = 0; y < top; y++) {
            c.set(-45, y, z, cork(z, y, 1));
            if (y > 6) {
               c.set(45, y, z, cork(z, y, 2));
            }
         }
         if (rib) {
            for (int y = 0; y < top; y++) {
               c.set(-44, y, z, y == 0 || y == top - 1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
            }
            c.set(-43, top - 1, z, Blocks.POLISHED_BLACKSTONE);
            c.set(-44, 7, z + 1, Blocks.SNOW);
         }
         for (int x = -44; x <= 44; x++) {
            int ax = Math.abs(x);
            boolean nave = high || ax <= 13;
            int roof = nave ? 26 : 16;
            c.set(x, roof, z, Math.floorMod(x, 6) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            if (rib) {
               c.set(x, roof - 1, z, Blocks.POLISHED_BLACKSTONE);
               if (!high && ax >= 11 && ax <= 13) {
                  for (int y = 25 - (ax - 10); y < 25; y++) {
                     c.set(x, y, z, Blocks.POLISHED_BLACKSTONE);
                  }
               }
            }
            if (!high && ax == 14) {
               for (int y = 16; y < 26; y++) {
                  c.set(x, y, z, y == 16 ? Blocks.POLISHED_BLACKSTONE : cork(z, y, 3));
               }
            }
            if ((z == 23 || z == 3) && ax >= 14) {
               for (int y = 16; y < 26; y++) {
                  c.set(x, y, z, y == 16 ? Blocks.POLISHED_BLACKSTONE : cork(x, y, 4));
               }
            }
         }
      }
      // the south wall with the cork door's opening, and the north one with the arch
      for (int x = -45; x <= 45; x++) {
         int ax = Math.abs(x), top = ax <= 14 ? 26 : 16;
         double arch = 18 + 7 * Math.sqrt(Math.max(0, 1 - x * x / 156.0));
         for (int y = 0; y < top; y++) {
            boolean rib = Math.floorMod(x, 8) == 4;
            if (ax > 3 || y > 6) {
               c.set(x, y, 60, ax == 4 && y < 8 || y == 7 && ax <= 4 ? Blocks.POLISHED_BLACKSTONE : rib ? Blocks.POLISHED_BLACKSTONE : cork(x, y, 5));
            }
            if (ax <= 12 && y < arch) {
               continue;
            }
            c.set(x, y, -38, ax == 13 || ax <= 12 && y < arch + 1.3 ? Blocks.POLISHED_BLACKSTONE : rib ? Blocks.POLISHED_BLACKSTONE : cork(x, y, 6));
         }
      }
      // the ice across the arch. The doorway is in it from the start, and shut again by the fight: it is cut in the moment
      for (int x = -12; x <= 12; x++) {
         for (int y = 0; y < 8; y++) {
            if (Math.abs(x) > 2 || y > 4) {
               c.set(x, y, -38, ice());
            }
         }
      }
      // the coil walk, behind the pipes: they are drawn, and cannot be walked through
      for (int z = -39; z <= 77; z++) {
         boolean recess = z >= 14 && z <= 22;
         for (int y = 0; y < 7; y++) {
            boolean end = z == -39 || z == 77;
            if (end) {
               c.fill(46, y, z, 48, y, z, Blocks.SMOOTH_BASALT);
            }
            if (recess && y < 5) {
               c.set(50, y, z, y == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
               c.set(49, y, z, Sculpt.WALL);
            } else {
               c.set(49, y, z, Math.floorMod(z, 8) == 3 ? Blocks.POLISHED_BLACKSTONE : cork(z, y, 7));
            }
            if (z >= -38 && z < 60) {
               boolean door = y < 4 && (z >= 12 && z <= 14 || z >= -21 && z <= -19 || z >= -37 && z <= -35);
               if (!door) {
                  c.set(45, y, z, Sculpt.WALL);
               }
            } else if (z >= 60 && !(z >= 69 && z <= 71 && y < 4)) {
               c.set(45, y, z, Blocks.SMOOTH_BASALT);
            }
         }
         if (recess) {
            c.set(49, -1, z, Blocks.POLISHED_DEEPSLATE);
         }
         for (int x = 45; x <= 48; x++) {
            c.set(x, -1, z, x == 45 ? Blocks.POLISHED_BLACKSTONE : Math.floorMod(z, 4) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF);
            if (x > 45 || z >= 60) {
               c.set(x, 7, z, Math.floorMod(z, 8) == 3 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
            }
         }
      }
      // steel round the three doors of the walk
      for (int z : new int[] {13, -20, -36}) {
         for (int y = 0; y <= 4; y++) {
            for (int e = -2; e <= 2; e++) {
               if ((Math.abs(e) == 2 || y == 4) && z + e > -38) {
                  c.set(45, y, z + e, Blocks.POLISHED_BLACKSTONE);
               }
            }
         }
      }
   }

   private static void south(FloorCanvas c) {
      // landing, office, thawing room
      room(c, -16, 16, 62, 79, 9, 0);
      room(c, -44, -20, 62, 78, 7, 1);
      room(c, 20, 44, 62, 78, 9, 2);
      // the ways between them
      for (int s = -1; s <= 1; s += 2) {
         for (int x = 17; x <= 19; x++) {
            for (int z = 68; z <= 72; z++) {
               for (int y = -1; y <= 4; y++) {
                  boolean shut = y < 0 || y == 4 || z == 68 || z == 72;
                  if (shut) {
                     c.set(s * x, y, z, y < 0 ? Blocks.DARK_OAK_PLANKS : Blocks.POLISHED_BLACKSTONE);
                  } else {
                     c.air(s * x, y, z);
                  }
               }
            }
         }
      }
      c.clear(45, 0, 69, 45, 3, 71);
      // the cork door's way through
      c.clear(-3, 0, 60, 3, 6, 61);
      for (int y = 0; y < 8; y++) {
         c.set(-4, y, 61, Blocks.POLISHED_BLACKSTONE);
         c.set(4, y, 61, Blocks.POLISHED_BLACKSTONE);
      }
      c.fill(-3, -1, 60, 3, -1, 61, Blocks.WAXED_OXIDIZED_CUT_COPPER);
      // the leaf stands open in the landing, the hoist beside it
      c.fill(-5, 0, 62, -4, 6, 68, Sculpt.WALL);
      c.fill(8, -1, 63, 12, -1, 67, Blocks.POLISHED_DEEPSLATE);
      for (int[] p : new int[][] {{8, 63}, {12, 63}, {8, 67}, {12, 67}}) {
         c.fill(p[0], 0, p[1], p[0], 8, p[1], Sculpt.WALL);
      }
      c.fill(9, 9, 64, 11, 9, 66, Blocks.BLACK_CONCRETE);
      // crates and trolleys, where they are drawn
      for (int[] p : new int[][] {{-13, 64}, {-14, 66}, {-13, 76}, {-12, 78}, {13, 76}, {14, 78}, {13, 71 + 2}}) {
         c.fill(p[0], 0, p[1], p[0] + 1, 1, p[1] + 1, Sculpt.WALL);
      }
      c.fill(-10, 0, 63, -8, 0, 66, Sculpt.WALL);
      c.fill(6, 0, 76, 9, 0, 78, Sculpt.WALL);
      // the office: a desk, the glove rack
      c.fill(-35, 0, 69, -31, 0, 70, Sculpt.WALL);
      c.fill(-43, 0, 76, -39, 1, 77, Sculpt.WALL);
      // the thawing room: a wet channel to the drain, warm bricks, the stove
      for (int z = 63; z <= 77; z++) {
         c.set(32, -1, z, Blocks.WAXED_COPPER_GRATE);
         c.set(32, -2, z, Blocks.POLISHED_BLACKSTONE);
      }
      for (int x = 21; x <= 43; x++) {
         if (Math.abs(x - 32) > 1) {
            c.set(x, -1, 70, Blocks.WAXED_COPPER_GRATE);
            c.set(x, -2, 70, Blocks.POLISHED_BLACKSTONE);
         }
      }
      c.fill(31, -1, 69, 33, -1, 71, Blocks.WAXED_COPPER_GRATE);
      c.fill(31, -4, 69, 33, -2, 71, Blocks.BLACK_CONCRETE);
      c.fill(36, 0, 63, 39, 3, 64, Sculpt.WALL);
      c.fill(35, 0, 62, 40, 7, 62, Blocks.BRICKS);
      c.fill(23, 0, 64, 27, 0, 66, Sculpt.WALL);
      for (int x = 22; x <= 42; x += 5) {
         c.set(x, 5, 65, light(12));
         c.set(x, 3, 75, light(12));
      }
      for (int x = -12; x <= 12; x += 8) {
         c.set(x, 5, 65, c.empty(x, 5, 65) ? light(9) : Blocks.BARRIER.defaultBlockState());
         c.set(x, 5, 76, light(9));
      }
      for (int x = -41; x <= -22; x += 6) {
         c.set(x, 4, 66, light(10));
         c.set(x, 4, 74, light(10));
      }
   }

   private static void room(FloorCanvas c, int x0, int x1, int z0, int z1, int high, int kind) {
      for (int x = x0 - 1; x <= x1 + 1; x++) {
         for (int z = z0 - 1; z <= z1 + 1; z++) {
            boolean wx = x < x0 || x > x1, wz = z < z0 || z > z1, edge = x == x0 || x == x1 || z == z0 || z == z1;
            boolean rib = wx ? Math.floorMod(z, 5) == 0 : Math.floorMod(x, 6) == 2;
            for (int y = 0; y < high; y++) {
               if (wx || wz) {
                  Block b = kind == 2 ? y < 3 ? Blocks.POLISHED_ANDESITE : Sculpt.hash(x, y, z) < 0.3 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS
                     : y == 0 ? Blocks.POLISHED_DEEPSLATE : y == 3 && kind == 0 ? Blocks.POLISHED_BASALT : kind == 1 && y < 4 ? Blocks.DARK_OAK_PLANKS : Sculpt.hash(x / 2, y / 2, z / 2) < 0.6 ? Blocks.SMOOTH_BASALT : Blocks.DEEPSLATE_TILES;
                  c.set(x, y, z, rib ? kind == 1 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.POLISHED_BLACKSTONE : b);
               }
            }
            if (!wx && !wz) {
               c.set(x, -1, z, kind == 2 ? Math.floorMod(x + z, 2) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS : edge ? Blocks.DEEPSLATE_TILES : Blocks.DARK_OAK_PLANKS);
               boolean beam = Math.floorMod(x, 6) == 2;
               if (beam) {
                  c.set(x, high - 1, z, kind == 2 ? Blocks.POLISHED_BLACKSTONE : Blocks.STRIPPED_DARK_OAK_WOOD);
               }
            }
            c.set(x, high, z, Blocks.DEEPSLATE_TILES);
         }
      }
   }

   private static void house(FloorCanvas c) {
      for (int x = -35; x <= 35; x++) {
         int ax = Math.abs(x);
         for (int z = -80; z <= -39; z++) {
            double d = round(x, z);
            boolean north = z < -45;
            if (north && d >= 34.5 || !north && ax > 35) {
               continue;
            }
            int hi = dome(Math.min(d, 34.4)), lo = Math.min(hi, dome(Math.min(34.4, d + 1.2)));
            double a = north ? Math.toDegrees(Math.atan2(-(z + 46), x)) : 0;
            boolean rib = north ? Math.abs(Math.IEEEremainder(a, 20)) * d * Math.PI / 180 < 0.8 : z == -42;
            for (int y = lo; y <= hi; y++) {
               c.set(x, y, z, rib || d < 4 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : d > 15 && d < 16.2 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES);
            }
            if (rib && d > 4) {
               c.set(x, lo - 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
            if (z == -39) {
               double arch = 18 + 7 * Math.sqrt(Math.max(0, 1 - x * x / 156.0));
               for (int y = 0; y < hi; y++) {
                  if (ax > 12 || y >= arch) {
                     boolean trim = ax == 13 && y < 20 || ax <= 13 && y < arch + 1.6 && y >= 18;
                     c.set(x, y, z, trim ? Blocks.WAXED_OXIDIZED_CUT_COPPER : ax % 6 == 1 || y == 12 || y == 24 ? Blocks.POLISHED_BLACKSTONE : Sculpt.hash(x, y, 9) < 0.12 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES);
                  }
               }
               c.set(x, -1, z, ax <= 12 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE);
               continue;
            }
            if (!north) {
               if (ax == 35) {
                  for (int y = 0; y < 34; y++) {
                     c.set(x, y, z, y % 8 == 7 || z == -42 ? Blocks.POLISHED_BLACKSTONE : cork(z, y, 11));
                  }
               }
               c.set(x, -1, z, ax <= 18 ? Blocks.SPRUCE_PLANKS : ax == 19 ? Blocks.DARK_OAK_PLANKS : (x + z & 3) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_TUFF);
               if (z == -45 && ax >= 20) {
                  // the cheek that shuts the rows' ends
                  int top = ax - 20 >= 12 ? 33 : ROW[ax - 19] - 1;
                  for (int y = 0; y <= top; y++) {
                     c.set(x, y, z, y == top && ax < 32 ? Blocks.POLISHED_BLACKSTONE : (y & 3) == 3 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
                  }
               }
               continue;
            }
            if (d < 20) {
               c.set(x, -1, z, d < 18.5 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               continue;
            }
            int j = (int)(d - 20);
            boolean stair = stair(x, z);
            if (stair) {
               int low = j == 0 ? 0 : j <= 12 ? ROW[j - 1] : ROW[11], top = j <= 11 ? ROW[j] - 1 : 33;
               for (int y = low; y <= top; y++) {
                  c.set(x, y, z, j > 11 ? Blocks.POLISHED_BLACKSTONE : Blocks.DARK_OAK_PLANKS);
               }
               continue;
            }
            if (j == 0) {
               c.fill(x, 0, z, x, 1, z, Blocks.POLISHED_DEEPSLATE);
            }
            if (j <= 11) {
               // the front of this row
               for (int y = ROW[j]; y < ROW[j + 1]; y++) {
                  c.set(x, y, z, ice());
               }
            }
            if (j >= 1 && j <= 12) {
               // the floor under those of the row before it
               c.set(x, ROW[j - 1] - 1, z, Blocks.POLISHED_DEEPSLATE);
               if (lit(x, z)) {
                  c.set(x, ROW[j - 1] + 1, z, light(ROWLIGHT));
               }
            }
            if (j >= 2 && j <= 13) {
               for (int y = ROW[j - 2]; y < ROW[j - 1] - (j <= 12 ? 1 : 0); y++) {
                  c.set(x, y, z, Sculpt.hash(x, y, z) < 0.07 ? Blocks.SNOW_BLOCK : Blocks.PACKED_ICE);
               }
            }
            if (j >= 12) {
               c.fill(x, 32, z, x, 33, z, Blocks.POLISHED_BLACKSTONE);
            }
         }
      }
      // the light over the boards, and of the nine footlights
      for (int x = -16; x <= 16; x += 4) {
         c.set(x, 1, -41, light(10));
      }
      for (int[] p : new int[][] {{0, -48}, {-9, -50}, {9, -50}, {0, -58}, {-26, -42}, {26, -42}, {0, -44}, {-14, -45}, {14, -45}}) {
         c.set(p[0], 6, p[1], light(13));
      }
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * (i + 0.5) / 9;
         for (int k = 0; k < 3; k++) {
            int r = 18 + k * 4, x = (int)Math.round(Math.cos(a) * r), z = -46 - (int)Math.round(Math.sin(a) * r);
            if (c.empty(x, 11 + k * 10, z)) {
               c.set(x, 11 + k * 10, z, light(9));
            }
         }
      }
      // the violet main, sleeved in brass, down the east wall
      c.fill(33, 0, -41, 33, 3, -41, Sculpt.WALL);
   }

   private static BlockState shelf() {
      return Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   }

   private static void lay(FloorCanvas c, Run run) {
      for (int z = run.z0; z <= run.z1; z++) {
         for (int x = run.x - 1; x <= run.x + 1; x++) {
            c.set(x, 3, z, shelf());
            c.set(x, 7, z, shelf());
            if (run.cheek(z)) {
               c.fill(x, 0, z, x, 7, z, Blocks.POLISHED_DEEPSLATE);
            }
         }
      }
      int[] blocks = run.blocks();
      for (int i = 0; i < blocks.length; i++) {
         int zc = blocks[i];
         for (int storey = 0; storey < 2; storey++) {
            int y0 = storey * 4;
            boolean sleeper = storey == 0 && cell(run.x, zc) >= 0;
            if (missing(run.x, zc, storey)) {
               continue;
            }
            boolean pane = !run.clear && pane(run.x, zc, storey);
            for (int z = zc - 1; z <= zc + 1; z++) {
               for (int y = y0; y < y0 + 3; y++) {
                  for (int side = -1; side <= 1; side += 2) {
                     int x = run.x + side;
                     double h = Sculpt.hash(x, y, z);
                     if (run.clear || sleeper && side == run.face) {
                        boolean milky = !sleeper && z != zc && h < 0.05;
                        c.set(x, y, z, milky ? FloorBlocks.PALE_ICE.get().defaultBlockState() : ice());
                     } else if (pane && side == run.face && z == zc && y < y0 + 2) {
                        c.set(x, y, z, FloorBlocks.PALE_ICE.get());
                     } else {
                        c.set(x, y, z, h < 0.84 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK);
                     }
                  }
                  boolean outer = z < zc && (i == 0 || missing(run.x, zc - 3, storey)) || z > zc && (i == blocks.length - 1 || missing(run.x, zc + 3, storey));
                  if (outer && !sleeper && !run.cheek(z < zc ? z - 1 : z + 1)) {
                     // the open end of a run
                     c.set(run.x, y, z, run.clear ? ice() : Blocks.PACKED_ICE.defaultBlockState());
                  } else if (pane && z != zc) {
                     c.set(run.x, y, z, Blocks.PACKED_ICE);
                  }
               }
            }
            if (sleeper) {
               // shut off from its neighbours, so nobody can walk along inside the rack
               for (int z = zc - 2; z <= zc + 2; z += 4) {
                  if (z >= run.z0 && z <= run.z1 && !run.cheek(z)) {
                     c.fill(run.x, 0, z, run.x, 2, z, ice());
                  }
               }
               c.set(run.x, 2, zc + 1, light(14));
            } else if (run.clear && (i + storey) % 2 == 0 || pane) {
               c.set(run.x, y0 + 2, zc, light(14));
            }
         }
      }
   }

   /** A block that stands by itself, a sleeper in it. */
   private static void alone(FloorCanvas c, Cell cell) {
      for (int x = cell.x - 1; x <= cell.x + 1; x++) {
         for (int z = cell.z - 1; z <= cell.z + 1; z++) {
            for (int y = 0; y < 3; y++) {
               if (x != cell.x || z != cell.z) {
                  c.set(x, y, z, ice());
               }
            }
            c.set(x, 3, z, Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB);
         }
      }
      c.set(cell.x, 2, cell.z, light(14));
   }

   private static void crossing(FloorCanvas c) {
      // the trolley and its block; the hollow in it is two high
      c.fill(-1, 0, 11, 1, 0, 15, Sculpt.WALL);
      for (int x = -1; x <= 1; x++) {
         for (int z = 12; z <= 14; z++) {
            for (int y = 1; y < 4; y++) {
               if (x != 0 || z != 13 || y == 3) {
                  c.set(x, y, z, ice());
               }
            }
         }
      }
      // the saw's bench, with a block half cut and nobody in it
      c.fill(29, 0, 10, 35, 0, 12, Sculpt.WALL);
      c.fill(31, 1, 10, 33, 2, 12, ice());
      c.fill(29, 1, 11, 29, 3, 11, Sculpt.WALL);
      c.fill(35, 1, 11, 35, 3, 11, Sculpt.WALL);
      // blocks waiting to be put away
      c.fill(-40, 0, 7, -38, 2, 9, ice());
      c.fill(-40, 0, 16, -38, 1, 18, Blocks.PACKED_ICE);
      c.fill(38, 0, 17, 40, 2, 19, ice());
      for (int[] p : TROLLEY_LAMP) {
         c.set(p[0], p[1], p[2], light(10));
      }
   }

   static final int[][] TROLLEY_LAMP = {{-2, 4, 13}, {2, 4, 13}, {0, 5, 13}};

   private static void lamps(FloorCanvas c) {
      int[] aisles = {0, -10, 10, -18, 18, -32, 32, -41, 41};
      for (int x : aisles) {
         for (int z = -34; z <= 57; z += 9) {
            for (int y : new int[] {1, 5}) {
               if (c.empty(x, y, z)) {
                  c.set(x, y, z, light(12));
               }
            }
         }
         for (int z : new int[] {-20, 2, 13, 25, 56}) {
            if (c.empty(x, 6, z)) {
               c.set(x, 6, z, light(11));
            }
         }
      }
      for (int z = -36; z <= 74; z += 5) {
         if (c.empty(47, 4, z)) {
            c.set(47, 4, z, light(11));
         }
      }
      // high up, so that the roofs are seen
      for (int z = -32; z <= 56; z += 11) {
         for (int x : new int[] {0, -30, 30, -20, 20}) {
            int y = Math.abs(x) < 14 || z > 3 && z < 23 ? 20 : 12;
            if (c.empty(x, y, z)) {
               c.set(x, y, z, light(10));
            }
         }
      }
      for (int[] g : GRATES) {
         if (c.empty(g[0], 0, g[1])) {
            c.set(g[0], 0, g[1], light(9));
         }
      }
   }

   // ---------------------------------------------------------------- the way round

   /**
    * Which places can be stood on, and the way from any of them to a hunter. The aisles are a maze that the game's own
    * search gives up in, so each hunter has a field of steps, worked out anew when they or the ice have moved.
    */
   static final class Grid {
      static final int WEST = -50, NORTH = -80, W = 101, H = 161;
      private static final int FAR = 100_000;
      private final ServerLevel level;
      private final BlockPos middle;
      private final boolean[] free = new boolean[W * H];
      private final Map<UUID, Field[]> fields = new HashMap<>();
      private int version;

      private static final class Field {
         int[] steps;
         int from, version;
         long made;
      }

      Grid(ServerLevel level, BlockPos middle) {
         this.level = level;
         this.middle = middle;
         for (int z = 0; z < H; z++) {
            for (int x = 0; x < W; x++) {
               this.free[z * W + x] = this.look(x + WEST, z + NORTH);
            }
         }
      }

      static int at(int x, int z) {
         return x < WEST || z < NORTH || x >= WEST + W || z >= NORTH + H ? -1 : (z - NORTH) * W + x - WEST;
      }

      private VoxelShape body(int x, int y, int z) {
         BlockPos pos = this.middle.offset(x, y, z);
         return this.level.getBlockState(pos).getCollisionShape(this.level, pos);
      }

      private boolean look(int x, int z) {
         if (this.body(x, -1, z).isEmpty() || !this.body(x, 1, z).isEmpty()) {
            return false;
         }
         VoxelShape foot = this.body(x, 0, z);
         return foot.isEmpty() || foot.max(Direction.Axis.Y) < 0.6;
      }

      /** A block here has changed. */
      void changed(int x, int z) {
         int i = at(x, z);
         if (i >= 0) {
            this.free[i] = this.look(x, z);
            this.version++;
         }
      }

      boolean free(int x, int z) {
         int i = at(x, z);
         return i >= 0 && this.free[i];
      }

      private boolean fits(int x, int z, boolean wide) {
         if (!wide) {
            return this.free(x, z);
         }
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (!this.free(x + dx, z + dz)) {
                  return false;
               }
            }
         }
         return true;
      }

      /** An aisle beside a rolled rack that is only three wide now. */
      boolean narrow(int x, int z) {
         int ax = Math.abs(x);
         if (ax < 17 || ax > 33 || !(z >= -17 && z <= -5 || z >= -33 && z <= -23)) {
            return false;
         }
         int wide = 1;
         for (int i = 1; i < 6 && this.free(x + i, z); i++) {
            wide++;
         }
         for (int i = 1; i < 6 && this.free(x - i, z); i++) {
            wide++;
         }
         return wide <= 3;
      }

      /** Nothing stands between two places, for a body this wide. In the floor's own places. */
      boolean clear(double x0, double z0, double x1, double z1, double half) {
         double long_ = Math.hypot(x1 - x0, z1 - z0);
         int n = Math.max(1, (int)Math.ceil(long_ * 2.5));
         for (int i = 0; i <= n; i++) {
            double x = x0 + (x1 - x0) * i / n, z = z0 + (z1 - z0) * i / n;
            for (int c = 0; c < 4; c++) {
               if (!this.free((int)Math.round(x + ((c & 1) == 0 ? half : -half)), (int)Math.round(z + (c < 2 ? half : -half)))) {
                  return false;
               }
            }
         }
         return true;
      }

      private Field field(ServerPlayer hunter, double hx, double hz, int kind) {
         Field[] both = this.fields.computeIfAbsent(hunter.getUUID(), k -> new Field[3]);
         Field f = both[kind];
         int cx = (int)Math.round(hx), cz = (int)Math.round(hz), from = at(cx, cz);
         long now = this.level.getGameTime();
         if (f != null && (f.from == from && f.version == this.version || now - f.made < 5)) {
            return f;
         }
         f = new Field();
         f.from = from;
         f.version = this.version;
         f.made = now;
         f.steps = this.flood(cx, cz, kind > 0, kind < 2);
         both[kind] = f;
         return f;
      }

      /** Steps from everywhere to this place. A wide body never turns into a narrow aisle, but may come out of one. */
      private int[] flood(int cx, int cz, boolean wide, boolean strict) {
         int[] steps = new int[W * H];
         Arrays.fill(steps, FAR);
         ArrayDeque<int[]> next = new ArrayDeque<>();
         // a hunter against a wall, on a crate or in a corner: from the nearest places that will do
         for (int r = 0; r <= 4 && next.isEmpty(); r++) {
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == r && this.fits(cx + dx, cz + dz, wide) && (r < 2 || this.seen(cx, cz, cx + dx, cz + dz))) {
                     steps[at(cx + dx, cz + dz)] = Math.abs(dx) + Math.abs(dz);
                     next.add(new int[] {cx + dx, cz + dz});
                  }
               }
            }
         }
         while (!next.isEmpty()) {
            int[] p = next.poll();
            int d = steps[at(p[0], p[1])];
            boolean tight = wide && strict && this.narrow(p[0], p[1]);
            for (Direction side : Direction.Plane.HORIZONTAL) {
               int x = p[0] + side.getStepX(), z = p[1] + side.getStepZ(), i = at(x, z);
               if (i >= 0 && steps[i] > d + 1 && this.fits(x, z, wide) && !(tight && !this.narrow(x, z))) {
                  steps[i] = d + 1;
                  next.add(new int[] {x, z});
               }
            }
         }
         return steps;
      }

      /** Rough sight between two near places: no whole wall between. */
      private boolean seen(int x0, int z0, int x1, int z1) {
         for (int i = 1; i < 6; i++) {
            if (!this.free((int)Math.round(x0 + (x1 - x0) * i / 6.0), (int)Math.round(z0 + (z1 - z0) * i / 6.0)) && i > 2) {
               return false;
            }
         }
         return true;
      }

      /** Where to walk next to come to this hunter, in the floor's own places, or null if there is no way for this body. */
      Vec3 step(double x, double z, ServerPlayer hunter, double hx, double hz, boolean wide) {
         Vec3 to = this.step(x, z, this.field(hunter, hx, hz, wide ? 1 : 0), wide, false);
         // they stand in an aisle too narrow for it: as near as it can come
         return to == null && wide ? this.step(x, z, this.field(hunter, hx, hz, 2), true, true) : to;
      }

      private Vec3 step(double x, double z, Field f, boolean wide, boolean halt) {
         int cx = (int)Math.round(x), cz = (int)Math.round(z), at = at(cx, cz);
         if (at < 0 || f.steps[at] >= FAR) {
            // beside the net: back onto it first
            int[] near = this.nearest(cx, cz, wide, f.steps);
            if (near == null || Math.max(Math.abs(near[0] - cx), Math.abs(near[1] - cz)) > (this.fits(cx, cz, wide) ? 0 : 3)) {
               return null;
            }
            return new Vec3(near[0], 0, near[1]);
         }
         int px = cx, pz = cz;
         Vec3 to = new Vec3(cx, 0, cz);
         double half = wide ? 1.2 : 0.42;
         for (int i = 0; i < 9; i++) {
            int best = f.steps[at(px, pz)], bx = px, bz = pz;
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  int n = at(px + dx, pz + dz);
                  if (n < 0 || f.steps[n] >= best || dx != 0 && dz != 0 && (!this.fits(px + dx, pz, wide) || !this.fits(px, pz + dz, wide))) {
                     continue;
                  }
                  best = f.steps[n];
                  bx = px + dx;
                  bz = pz + dz;
               }
            }
            if (bx == px && bz == pz) {
               break;
            }
            if (halt && this.narrow(bx, bz) && !this.narrow(cx, cz)) {
               return i == 0 ? null : to;
            }
            px = bx;
            pz = bz;
            if (i == 0 || this.clear(x, z, px, pz, half)) {
               to = new Vec3(px, 0, pz);
            } else {
               break;
            }
         }
         return to;
      }

      /** No way leads from here to this hunter: in the ice, or shut in a rack. */
      boolean cut(int x, int z, ServerPlayer hunter, double hx, double hz) {
         int i = at(x, z);
         return i < 0 || this.field(hunter, hx, hz, 0).steps[i] >= FAR;
      }

      /** The nearest place from which this hunter can be walked to, or null. */
      int[] back(int x, int z, boolean wide, ServerPlayer hunter, double hx, double hz) {
         return this.nearest(x, z, wide, this.field(hunter, hx, hz, wide ? 2 : 0).steps);
      }

      int[] nearest(int cx, int cz, boolean wide, int[] steps) {
         for (int r = 0; r <= 8; r++) {
            int[] best = null;
            int least = 99;
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  int far = Math.abs(dx) + Math.abs(dz);
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == r && far < least && this.fits(cx + dx, cz + dz, wide) && (steps == null || steps[at(cx + dx, cz + dz)] < FAR)) {
                     best = new int[] {cx + dx, cz + dz};
                     least = far;
                  }
               }
            }
            if (best != null) {
               return best;
            }
         }
         return null;
      }
   }
}
