package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Pieces of all the lost gates, adrift, in blocks: seven to walk over, the round floor with its eight wedges, and the five
 * that hang behind the great doors. (docs/gates/s8-where-gates-go.md, section 2)
 */
final class GateS8Place {
   /** Where feet stand: the landing and the field, the second pieces, the third and the crossing. */
   static final int LOW = -12, MID = -8, HIGH = -4;
   /** The middle of the Lord's ground is (0, 0, CZ); its reach; what stays of it to the last; how far out its doors stand. */
   static final int CZ = -34;
   static final double WIDE = 28.4, STAYS = 14, DOORS = 26;
   /** The eight doors, from the south to the east, north and west. */
   static final int LAMP = 0, FIELD = 1, WIND = 2, BLOSSOM = 3, RIDE = 4, SEA = 5, ANVIL = 6, SWORDS = 7;
   /** The pieces behind five of the doors: door, x, y, z, reach. */
   static final int[][] BEHIND = {{FIELD, 53, 3, -26, 8}, {WIND, 55, 1, -58, 10}, {BLOSSOM, 23, -2, -87, 12}, {RIDE, -23, 2, -86, 11}, {SEA, -56, -2, -58, 12}};
   /** The door frames on the ways and on the crossing: x, y, z, turn. */
   static final double[][] FRAMES = {{0, LOW, 75, 0}, {-29, -10, 54, -60}, {29, -10, 54, 60}, {-54, -6, 21, -20}, {54, -6, 21, 20}, {-29, HIGH, 12, 62}, {29, HIGH, 12, -62}};

   private static final BlockState DEEP = Blocks.DEEPSLATE.defaultBlockState(), COBBLED = Blocks.COBBLED_DEEPSLATE.defaultBlockState(), TUFF = Blocks.TUFF.defaultBlockState(), TILES = Blocks.DEEPSLATE_TILES.defaultBlockState(),
      BRICKS = Blocks.DEEPSLATE_BRICKS.defaultBlockState(), POLISHED = Blocks.POLISHED_DEEPSLATE.defaultBlockState(), AMETHYST = Blocks.AMETHYST_BLOCK.defaultBlockState(), DARK = Blocks.DARK_OAK_PLANKS.defaultBlockState(),
      POST = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), QUARTZ = Blocks.SMOOTH_QUARTZ.defaultBlockState(), CALCITE = Blocks.CALCITE.defaultBlockState(), LIT = Blocks.OCHRE_FROGLIGHT.defaultBlockState(), WAX = Blocks.BONE_BLOCK.defaultBlockState();
   static final BlockState BARRIER = Blocks.BARRIER.defaultBlockState(), AIR = Blocks.AIR.defaultBlockState();

   private GateS8Place() {
   }

   private interface Skin {
      BlockState at(int x, int z, double inwards);
   }

   static double chance(int x, int y, int z) {
      return Sculpt.hash(x * 7 + 3, y * 5 + 1, z * 11 + 5);
   }

   /** Slow chance, for shores and heaps: 0 to 1. */
   static double soft(double x, double z, double wide, int seed) {
      x /= wide;
      z /= wide;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      double a = Sculpt.hash(i, seed, j), b = Sculpt.hash(i + 1, seed, j), c = Sculpt.hash(i, seed, j + 1), d = Sculpt.hash(i + 1, seed, j + 1);
      return (a * (1 - u) + b * u) * (1 - w) + (c * (1 - u) + d * u) * w;
   }

   static void build(FloorCanvas c, int arr) {
      ground(c);
      landing(c);
      field(c);
      street(c);
      blossom(c);
      wave(c);
      hour(c);
      crossing(c);
      behind(c);
      way(c, 0, LOW, 79.5, 0, LOW, 71.5);
      for (int s = -1; s <= 1; s += 2) {
         way(c, s * 19.5, LOW, 59.5, s * 36.5, MID, 49.5);
         way(c, s * 52, MID, 26.5, s * 56, HIGH, 15.5);
         way(c, s * 43, HIGH, 5.5, s * 14, HIGH, 20);
      }
      for (int[] at : bridge()) {
         c.set(at[0], at[1], at[2], bridge(at));
      }
      lights(c);
   }

   // ---------------------------------------------------------------- how a piece is cut

   private static double inwards(double x, double z, double rx, double rz, int seed) {
      // 1 in the middle, 0 at the ragged edge
      return 1 - Math.hypot(x / rx, z / rz) - 0.07 * (soft(x + 90, z + 90, 4, seed) - 0.3);
   }

   private static int depth(double in, double x, double z, double deep, int seed) {
      return in <= 0 ? -1 : 2 + (int)(deep * Math.pow(in, 0.7) * (0.45 + 0.8 * soft(x + 200, z + 200, 5, seed + 1)));
   }

   /** A piece with its flat top: feet stand at y. Under it hangs what came along, hollow. */
   private static void piece(FloorCanvas c, int cx, int y, int cz, double rx, double rz, double deep, int seed, Skin top) {
      int rX = (int)Math.ceil(rx), rZ = (int)Math.ceil(rz);
      for (int x = -rX; x <= rX; x++) {
         for (int z = -rZ; z <= rZ; z++) {
            double in = inwards(x, z, rx, rz, seed);
            int low = depth(in, x, z, deep, seed);
            if (low < 0) {
               continue;
            }
            int least = low;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               int a = x + d.getStepX(), b = z + d.getStepZ();
               least = Math.min(least, depth(inwards(a, b, rx, rz, seed), a, b, deep, seed));
            }
            BlockState skin = top.at(cx + x, cz + z, in);
            boolean edge = in < 0.075;
            c.set(cx + x, y - 1, cz + z, skin != null ? skin : edge ? chance(x, seed, z) > 0.82 ? AMETHYST : BRICKS : TILES);
            for (int k = 1; k <= low; k++) {
               if (k <= 1 || k >= least || k == low) {
                  double h = chance(cx + x, k, cz + z);
                  c.set(cx + x, y - 1 - k, cz + z, k == 1 && edge ? BRICKS : k > low - 2 && h > 0.9 ? AMETHYST : h > 0.66 ? COBBLED : h > 0.4 ? TUFF : DEEP);
               }
            }
         }
      }
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   private static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState lantern(boolean hangs) {
      return Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hangs);
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
   }

   /** A way from one piece to the next, five wide, climbing by half blocks; bits of it have gone at the sides. */
   private static void way(FloorCanvas c, double x0, double y0, double z0, double x1, double y1, double z1) {
      double dx = x1 - x0, dz = z1 - z0, long2 = dx * dx + dz * dz, far = Math.sqrt(long2);
      for (int x = (int)Math.floor(Math.min(x0, x1)) - 3; x <= Math.max(x0, x1) + 3; x++) {
         for (int z = (int)Math.floor(Math.min(z0, z1)) - 3; z <= Math.max(z0, z1) + 3; z++) {
            double t = ((x - x0) * dx + (z - z0) * dz) / long2, off = Math.abs((x - x0) * dz - (z - z0) * dx) / far;
            if (t < 0 || t > 1 || off > 2.75 || off > 2.1 && chance(x, 3, z) > 0.72) {
               continue;
            }
            double high = Math.round((y0 + (y1 - y0) * t) * 2) / 2.0;
            int full = (int)Math.floor(high);
            BlockState stone = off > 1.9 ? BRICKS : chance(x, 4, z) > 0.75 ? POLISHED : TILES;
            if (c.empty(x, full - 1, z)) {
               c.set(x, full - 1, z, stone);
            }
            if (high > full && c.empty(x, full, z)) {
               c.set(x, full, z, slab(off > 1.9 ? Blocks.DEEPSLATE_BRICK_SLAB : Blocks.DEEPSLATE_TILE_SLAB));
            }
            if (chance(x, 6, z) > 0.45 && c.empty(x, full - 2, z)) {
               c.set(x, full - 2, z, chance(x, 7, z) > 0.88 ? AMETHYST : COBBLED);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the bridge of doors

   private static List<int[]> bridge;

   /** Every block of the bridge: x, y, z, 1 for a half block, and how far from the south, 0 to 1 in thousandths. */
   static synchronized List<int[]> bridge() {
      if (bridge == null) {
         bridge = new ArrayList<>();
         for (int z = 14; z >= -7; z--) {
            double t = Math.clamp((12.0 - z) / 17.0, 0, 1), high = Math.round((HIGH + (0 - HIGH) * t) * 2) / 2.0;
            int full = (int)Math.floor(high);
            for (int x = -2; x <= 2; x++) {
               if (z > 12 && inwards(x, z - 24, 17, 11, 7) > 0 || Math.hypot(x, z - CZ) <= WIDE) {
                  continue;
               }
               bridge.add(new int[] {x, full - 1, z, 0});
               if (high > full) {
                  bridge.add(new int[] {x, full, z, 1});
               }
            }
         }
      }
      return bridge;
   }

   /** Two rows make a door that lies across: each of another wood. */
   static BlockState bridge(int[] at) {
      Block[] full = {Blocks.OAK_PLANKS, Blocks.MANGROVE_PLANKS, Blocks.WARPED_PLANKS, Blocks.CHERRY_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.BIRCH_PLANKS}, half = {Blocks.OAK_SLAB, Blocks.MANGROVE_SLAB, Blocks.WARPED_SLAB, Blocks.CHERRY_SLAB, Blocks.DARK_OAK_SLAB,
         Blocks.BIRCH_SLAB};
      int k = Math.floorMod(Math.floorDiv(at[2], 2) * 5, full.length);
      return at[3] == 1 ? slab(half[k]) : full[k].defaultBlockState();
   }

   // ---------------------------------------------------------------- the Lord's ground

   /** Which of the eight wedges this lies in, counted as the doors are. */
   static int wedge(double x, double z) {
      return (int)Math.floor((Math.toDegrees(Math.atan2(x, z - CZ)) + 360) % 360 / 45);
   }

   /** The middle of a door on the rim, from the middle block's middle. */
   static double[] door(int i) {
      double a = Math.toRadians(22.5 + 45 * i);
      return new double[] {DOORS * Math.sin(a), DOORS * Math.cos(a) + CZ};
   }

   /** What fills a door while it is shut, and its two posts: unseen, since the door itself is carved. */
   static List<int[]> doorway(int i, boolean posts) {
      List<int[]> all = new ArrayList<>();
      double[] at = door(i);
      double a = Math.toRadians(22.5 + 45 * i), c = Math.cos(a), s = Math.sin(a);
      for (int x = -7; x <= 7; x++) {
         for (int z = -7; z <= 7; z++) {
            int bx = (int)Math.round(at[0]) + x, bz = (int)Math.round(at[1]) + z;
            double dx = bx - at[0], dz = bz - at[1], along = Math.abs(dx * c - dz * s), across = Math.abs(dx * s + dz * c);
            if (across < 0.8 && (posts ? along >= 3.7 && along < 6 : along < 3.7)) {
               for (int y = 0; y < (posts ? 10 : 9); y++) {
                  all.add(new int[] {bx, y, bz});
               }
            }
         }
      }
      return all;
   }

   private static BlockState floor(int x, int z, int wedge) {
      double h = chance(x, 9, z);
      double[] at = door(wedge);
      double a = Math.toRadians(22.5 + 45 * wedge);
      // rows run across the way to the door
      int row = (int)Math.floor(x * Math.sin(a) + (z - CZ) * Math.cos(a)), along = (int)Math.floor(x * Math.cos(a) - (z - CZ) * Math.sin(a));
      return switch (wedge) {
         case LAMP -> (row & 1) == 0 ? h > 0.85 ? Blocks.DIORITE.defaultBlockState() : CALCITE : h > 0.75 ? CALCITE : Blocks.POLISHED_DIORITE.defaultBlockState();
         case FIELD -> Math.floorMod(along, 3) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : h > 0.72 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.PACKED_MUD.defaultBlockState();
         case WIND -> h > 0.93 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState();
         case BLOSSOM -> (row & 3) == 0 ? log(Blocks.STRIPPED_CHERRY_LOG, Direction.Axis.X) : Blocks.CHERRY_PLANKS.defaultBlockState();
         case RIDE -> Math.abs(Math.hypot(at[0] - x, at[1] - z) % 5) < 1 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Blocks.MANGROVE_PLANKS.defaultBlockState();
         case SEA -> h > 0.8 ? Blocks.DARK_PRISMARINE.defaultBlockState() : h > 0.35 ? Blocks.PRISMARINE_BRICKS.defaultBlockState() : Blocks.PRISMARINE.defaultBlockState();
         case ANVIL -> h > 0.96 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : h > 0.6 ? Blocks.SMOOTH_BASALT.defaultBlockState() : h > 0.3 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE.defaultBlockState();
         default -> soft(x, z, 4, 5) > 0.62 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : FloorBlocks.STILL_SAND.get().defaultBlockState();
      };
   }

   static boolean seam(double x, double z) {
      double r = Math.hypot(x, z - CZ), a = (Math.toDegrees(Math.atan2(x, z - CZ)) + 360) % 45;
      return Math.min(a, 45 - a) * Math.PI / 180 * r < 0.75;
   }

   private static double under(double r, int x, int z) {
      return r > WIDE ? -1 : 2 + (WIDE - r) * 0.62 * (0.4 + 0.9 * soft(x + 60, z + 160, 5, 7));
   }

   private static void ground(FloorCanvas c) {
      for (int x = -29; x <= 29; x++) {
         for (int z = CZ - 29; z <= CZ + 29; z++) {
            double r = Math.hypot(x, z - CZ);
            if (r > WIDE) {
               continue;
            }
            BlockState top = r < 7.2 ? (x + z & 1) == 0 ? TILES : POLISHED : r < 8.3 ? AMETHYST : r > 27.3 ? chance(x, 2, z) > 0.85 ? AMETHYST : BRICKS : seam(x, z) ? BRICKS : floor(x, z, wedge(x, z));
            c.set(x, -1, z, top);
            int low = (int)under(r, x, z), least = low;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               int a = x + d.getStepX(), b = z + d.getStepZ();
               least = Math.min(least, (int)under(Math.hypot(a, b - CZ), a, b));
            }
            for (int k = 1; k <= low; k++) {
               // what stays to the last has a side of its own
               if (k == 1 || k >= least || k == low || r > STAYS - 1.5 && r <= STAYS && k < 9) {
                  double h = chance(x, k + 40, z);
                  c.set(x, -1 - k, z, r > 27.3 && k < 3 ? BRICKS : h > 0.93 ? AMETHYST : h > 0.66 ? COBBLED : h > 0.4 ? TUFF : DEEP);
               }
            }
         }
      }
      // a few petals, a little wheat: each wedge has brought something with it
      for (int x = -25; x <= 25; x++) {
         for (int z = CZ - 25; z <= CZ + 25; z++) {
            double r = Math.hypot(x, z - CZ);
            if (r < 10 || r > 27 || seam(x, z)) {
               continue;
            }
            int w = wedge(x, z);
            if (w == BLOSSOM && soft(x, z, 3, 21) > 0.62) {
               c.set(x, 0, z, Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 1 + (int)(chance(x, 1, z) * 3.9)));
            } else if (w == WIND && r > 14 && chance(x, 12, z) > 0.82) {
               c.set(x, 0, z, Blocks.SHORT_GRASS);
            } else if (w == FIELD && r > 20 && soft(x, z, 3, 22) > 0.5) {
               c.set(x, 0, z, wheat());
            }
         }
      }
      for (int i = 0; i < 8; i++) {
         for (boolean posts : new boolean[] {true, false}) {
            for (int[] at : doorway(i, posts)) {
               c.set(at[0], at[1], at[2], BARRIER);
            }
         }
      }
   }

   private static BlockState wheat() {
      return Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
   }

   // ---------------------------------------------------------------- the pieces hunters walk over

   private static void landing(FloorCanvas c) {
      piece(c, 0, LOW, 86, 8.6, 8.6, 9, 1, (x, z, in) -> in < 0.12 ? null : Math.abs(Math.hypot(x, z - 86) - 5.5) < 0.5 ? AMETHYST : chance(x, 1, z) > 0.7 ? POLISHED : TILES);
   }

   /** Off the trodden way through the field: from the landing to the middle, and from there to both sides. */
   private static double offPath(int x, int z) {
      double south = z >= 59 ? Math.abs(x - 1.4 * Math.sin((z - 59) * 0.45)) : 99, sides = Math.abs(z - 59.5 - 1.2 * Math.sin(x * 0.25));
      return Math.min(south, sides);
   }

   private static void field(FloorCanvas c) {
      piece(c, 0, LOW, 60, 23, 13.6, 13, 2, (x, z, in) -> in < 0.06 ? null : offPath(x, z) < 2.4 ? chance(x, 2, z) > 0.75 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.PACKED_MUD.defaultBlockState()
         : chance(x, 2, z) > 0.8 ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
      for (int x = -22; x <= 22; x++) {
         for (int z = 47; z <= 73; z++) {
            if (inwards(x, z - 60, 23, 13.6, 2) > 0.09 && offPath(x, z) > 2.6 && Math.hypot(x - 13, z - 51.5) > 6) {
               c.set(x, LOW, z, chance(x, 5, z) > 0.985 ? Blocks.HAY_BLOCK.defaultBlockState() : wheat());
            }
         }
      }
      for (int[] at : new int[][] {{-15, 66}, {-14, 66}, {-15, 67}, {16, 65}, {17, 65}}) {
         c.set(at[0], LOW, at[1], log(Blocks.HAY_BLOCK, chance(at[0], 1, at[1]) > 0.5 ? Direction.Axis.X : Direction.Axis.Z));
      }
      c.set(-15, LOW + 1, 66, log(Blocks.HAY_BLOCK, Direction.Axis.X));
      lighthouse(c, 13, LOW, 51);
   }

   /** The head of a lighthouse that stands in the wheat as if it had been dropped there: it leans, and it is lit. */
   private static void lighthouse(FloorCanvas c, int cx, int y0, int cz) {
      for (int y = -2; y < 21; y++) {
         int lean = Math.floorDiv(Math.max(0, y), 6);
         double r = y < 12 ? 4.6 - y * 0.05 : y == 12 ? 5.6 : y < 17 ? 3.2 : 4.9 - (y - 17) * 1.35;
         for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
               double d = Math.hypot(x, z);
               if (d > r + 0.1) {
                  continue;
               }
               int bx = cx + x + lean, by = y0 + y, bz = cz + z;
               if (y < 12) {
                  if (d > r - 1.2) {
                     boolean window = y % 6 == 3 && (Math.abs(x) <= 0 || Math.abs(z) <= 0);
                     c.set(bx, by, bz, window ? LIT : Math.floorDiv(y + 1, 4) % 2 == 0 ? Blocks.WHITE_TERRACOTTA.defaultBlockState() : Blocks.RED_TERRACOTTA.defaultBlockState());
                  }
               } else if (y == 12) {
                  c.set(bx, by, bz, Blocks.DARK_OAK_PLANKS.defaultBlockState());
               } else if (y < 17) {
                  if (d < 1.6) {
                     c.set(bx, by, bz, LIT);
                  } else if (d > 2.6 && (Math.abs(x) == Math.abs(z) || Math.abs(x) == 3 && z == 0 || Math.abs(z) == 3 && x == 0)) {
                     c.set(bx, by, bz, Blocks.WAXED_CUT_COPPER.defaultBlockState());
                  }
               } else {
                  c.set(bx, by, bz, y == 20 ? Blocks.WAXED_COPPER_BLOCK.defaultBlockState() : Blocks.RED_TERRACOTTA.defaultBlockState());
               }
            }
         }
         if (y == 13) {
            for (int a = 0; a < 24; a++) {
               int x = (int)Math.round(5.3 * Math.cos(a * Math.PI / 12)), z = (int)Math.round(5.3 * Math.sin(a * Math.PI / 12));
               c.set(cx + x + lean, y0 + y, cz + z, Blocks.DARK_OAK_FENCE);
            }
         }
      }
   }

   /** Nearness to the way that crosses the second piece on this side: from the field to the third. */
   private static double offSecond(int s, int x, int z) {
      double x0 = s * 36, z0 = 50, x1 = s * 52, z1 = 26, dx = x1 - x0, dz = z1 - z0, t = Math.clamp(((x - x0) * dx + (z - z0) * dz) / (dx * dx + dz * dz), 0, 1);
      return Math.hypot(x - x0 - dx * t, z - z0 - dz * t);
   }

   private static void street(FloorCanvas c) {
      piece(c, -50, MID, 42, 17.6, 17.6, 13, 3, (x, z, in) -> {
         if (in < 0.05) {
            return null;
         }
         double h = chance(x, 3, z);
         return offSecond(-1, x, z) < 3 ? (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : COBBLED : h > 0.6 ? Blocks.ANDESITE.defaultBlockState() : h > 0.3 ? Blocks.STONE_BRICKS.defaultBlockState() : COBBLED;
      });
      front(c, -63, 31, 8, 11, Direction.SOUTH, 1);
      front(c, -64, 38, 9, 13, Direction.EAST, 2);
      front(c, -57, 55, 9, 10, Direction.NORTH, 3);
      cup(c, -39, MID, 34);
      candle(c, -61, MID, 50, 9);
      candle(c, -42, MID, 53, 5);
      // lanterns on a line over the street
      for (int k = 0; k <= 16; k++) {
         int x = -57 + k, z = 47 - k, y = MID + 7 - (int)Math.round(2 * Math.sin(Math.PI * k / 16));
         c.put(x, y, z, Blocks.CHAIN);
         if (k % 4 == 2) {
            c.set(x, y - 1, z, lantern(true));
         }
      }
      for (int[] at : new int[][] {{-58, 48}, {-40, 30}}) {
         for (int y = 0; y < 8; y++) {
            c.set(at[0], MID + y, at[1], POST);
         }
      }
   }

   /** The front of a house with nothing behind it. It looks to the side given and begins at (x, z), growing east or south. */
   private static void front(FloorCanvas c, int x0, int z0, int wide, int high, Direction look, int seed) {
      boolean flat = look.getAxis() == Direction.Axis.Z;
      for (int k = 0; k < wide; k++) {
         for (int y = 0; y < high; y++) {
            int x = flat ? x0 + k : x0, z = flat ? z0 : z0 + k;
            boolean post = k == 0 || k == wide - 1 || k == wide / 2, beam = y % 5 == 4, door = y < 3 && Math.abs(k - wide / 4) < 1, window = !post && y % 5 > 0 && y % 5 < 4 && (k % 2 == 1 || wide > 8 && k % 4 == 2);
            if (y > high - 3 && chance(k, seed, y) > 0.7) {
               continue;
            }
            c.set(x, MID + y, z, post ? POST : beam ? Blocks.MANGROVE_PLANKS.defaultBlockState() : door ? DARK : window ? chance(k, seed + 5, y / 5) > 0.45 ? LIT : Blocks.WHITE_TERRACOTTA.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
            if (window && !door) {
               c.set(x + look.getStepX(), MID + y, z + look.getStepZ(), Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, look).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true));
            }
            if (beam && y > 2) {
               // eaves, with a lantern now and then
               for (int out = 1; out <= 2; out++) {
                  c.set(x + look.getStepX() * out, MID + y + (out == 1 ? 1 : 0), z + look.getStepZ() * out, slab(Blocks.DARK_PRISMARINE_SLAB));
               }
               if (k % 4 == 1) {
                  c.set(x + look.getStepX() * 2, MID + y - 1, z + look.getStepZ() * 2, lantern(true));
               }
            }
         }
      }
   }

   private static void cup(FloorCanvas c, int cx, int y0, int cz) {
      for (int y = 0; y < 6; y++) {
         double r = y == 0 ? 2.4 : 3.1 + y * 0.18;
         for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
               double d = Math.hypot(x, z);
               if (d > r + 0.2) {
                  continue;
               }
               if (y < 1 || d > r - 0.95) {
                  c.set(cx + x, y0 + y, cz + z, y == 4 ? Blocks.BLUE_TERRACOTTA.defaultBlockState() : y == 5 && chance(x, 2, z) > 0.8 ? AIR : QUARTZ);
               } else if (y == 4) {
                  c.set(cx + x, y0 + y, cz + z, Blocks.BROWN_TERRACOTTA);
               }
            }
         }
      }
      for (int[] at : new int[][] {{5, 1}, {5, 4}, {6, 2}, {6, 3}, {4, 1}, {4, 4}}) {
         c.set(cx + at[0], y0 + at[1], cz, QUARTZ);
      }
   }

   private static void candle(FloorCanvas c, int cx, int y0, int cz, int high) {
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            int h = high - (int)(2.6 * chance(x + cx, 1, z + cz));
            for (int y = 0; y < (x == 0 && z == 0 ? high : h); y++) {
               c.set(cx + x, y0 + y, cz + z, WAX);
            }
         }
      }
      c.set(cx, y0 + high, cz, Blocks.BLACK_TERRACOTTA);
      c.set(cx, y0 + high + 1, cz, Blocks.SHROOMLIGHT);
      c.set(cx, y0 + high + 2, cz, LIT);
   }

   private static void blossom(FloorCanvas c) {
      piece(c, 50, MID, 42, 17.6, 17.6, 13, 4, (x, z, in) -> in < 0.05 ? null : offSecond(1, x, z) < 2.6 ? chance(x, 3, z) > 0.6 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
      for (int x = 32; x <= 68; x++) {
         for (int z = 24; z <= 60; z++) {
            double in = inwards(x - 50, z - 42, 17.6, 17.6, 4);
            if (in > 0.07 && offSecond(1, x, z) > 2.8 && soft(x, z, 3, 12) > 0.5) {
               c.set(x, MID, z, chance(x, 8, z) > 0.8 ? Blocks.SHORT_GRASS.defaultBlockState() : Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 1 + (int)(chance(x, 1, z) * 3.9)));
            }
         }
      }
      tree(c, 59, MID, 48, 11, 7.5, 6);
      ride(c, 39, MID, 33, 5);
   }

   /** An old cherry: a bent trunk, five boughs, clouds of blossom that hang down at their rims. */
   static void tree(FloorCanvas c, int cx, int y0, int cz, int high, double wide, int seed) {
      BlockState wood = Blocks.CHERRY_WOOD.defaultBlockState();
      for (int y = 0; y < high; y++) {
         int bx = cx + (int)Math.round(1.6 * Math.sin(y * 2.4 / high)), r = y < 2 ? 2 : 1;
         for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
               if (Math.abs(x) + Math.abs(z) <= (y < 2 ? 2 : y < high * 0.7 ? 1 : 0) + (y == 0 ? 1 : 0)) {
                  c.set(bx + x, y0 + y, cz + z, wood);
               }
            }
         }
      }
      for (int k = 0; k < 7; k++) {
         double a = k * 0.9 + seed, far = k == 6 ? 0 : wide * (0.5 + 0.25 * Sculpt.hash(k, seed, 1)), px = cx + 1 + Math.cos(a) * far, pz = cz + Math.sin(a) * far, py = y0 + high + (k == 6 ? 2 : 1.6 * Sculpt.hash(k, seed, 2) - 0.6);
         for (int t = 0; t <= 8; t++) {
            c.set((int)Math.round(cx + 1 + (px - cx - 1) * t / 8), (int)Math.round(y0 + high * 0.6 + (py - y0 - high * 0.6) * t / 8), (int)Math.round(cz + (pz - cz) * t / 8), wood);
         }
         double r = wide * (k == 6 ? 0.55 : 0.44 + 0.12 * Sculpt.hash(k, seed, 3));
         int n = (int)Math.ceil(r);
         for (int x = -n; x <= n; x++) {
            for (int z = -n; z <= n; z++) {
               for (int y = -2; y <= n; y++) {
                  double d = Math.sqrt(x * x + z * z + y * y * 2.6);
                  int bx = (int)Math.round(px) + x, by = (int)Math.round(py) + y, bz = (int)Math.round(pz) + z;
                  if (d < r && d > r - 2.4 && chance(bx, by, bz) > 0.12 && c.empty(bx, by, bz)) {
                     c.set(bx, by, bz, leaves(Blocks.CHERRY_LEAVES));
                  }
               }
               double d = Math.hypot(x, z);
               if (d > r - 1.6 && d < r && chance(x, k + 30, z) > 0.62) {
                  for (int y = 1; y <= 2 + (int)(2.9 * chance(x, k + 31, z)); y++) {
                     int bx = (int)Math.round(px) + x, by = (int)Math.round(py) - y, bz = (int)Math.round(pz) + z;
                     if (c.empty(bx, by, bz)) {
                        c.set(bx, by, bz, leaves(Blocks.CHERRY_LEAVES));
                     }
                  }
               }
            }
         }
      }
   }

   /** A merry-go-round, or what is left of one. Its horses are carved. */
   private static void ride(FloorCanvas c, int cx, int y0, int cz, int r) {
      for (int x = -r - 1; x <= r + 1; x++) {
         for (int z = -r - 1; z <= r + 1; z++) {
            double d = Math.hypot(x, z);
            int part = (int)Math.floor((Math.toDegrees(Math.atan2(x, z)) + 360) / 30) % 2;
            if (d <= r + 0.3) {
               c.set(cx + x, y0, cz + z, slab(d > r - 0.8 ? Blocks.MANGROVE_SLAB : Blocks.BIRCH_SLAB));
            }
            if (d < 1.2) {
               for (int y = 0; y < 8; y++) {
                  c.set(cx + x, y0 + y, cz + z, y % 3 == 1 ? LIT : Blocks.GOLD_BLOCK.defaultBlockState());
               }
            }
            if (d <= r + 1.2) {
               int up = 8 + (int)((r + 1.2 - d) * 0.6);
               c.set(cx + x, y0 + up, cz + z, d < 1 ? Blocks.GOLD_BLOCK.defaultBlockState() : part == 0 ? Blocks.RED_WOOL.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState());
               if (d > r + 0.2) {
                  c.set(cx + x, y0 + 7, cz + z, part == 0 ? Blocks.RED_WOOL.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState());
               }
            }
         }
      }
      c.set(cx, y0 + 9 + (int)(r * 0.6), cz, Blocks.LIGHTNING_ROD);
   }

   /** Nearness to the way over the third piece on this side: from the second to the crossing. */
   private static double offThird(int s, int x, int z) {
      double t = Math.clamp((z - 5.0) / 11, 0, 1);
      double a = Math.abs(x - s * (50 + 6 * t)), b = Math.hypot(x - s * 48, z - 6);
      return z >= 6 ? Math.min(a, b) : b;
   }

   private static void wave(FloorCanvas c) {
      piece(c, -58, HIGH, 0, 17.6, 17.6, 14, 5, (x, z, in) -> in < 0.05 ? null : soft(x, z, 4, 9) > 0.58 ? Blocks.PRISMARINE.defaultBlockState() : soft(x, z, 5, 10) > 0.6 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : FloorBlocks.STILL_SAND.get().defaultBlockState());
      curl(c, -58, HIGH, -6, 11, 13);
      // the bow of a ship that came through it
      for (int k = 0; k < 13; k++) {
         int z = -9 + k, half = Math.max(0, (int)Math.round((12 - k) * 0.36));
         for (int y = 0; y < 6; y++) {
            int w = Math.min(half, (int)Math.round(half * (0.35 + y * 0.16)));
            for (int x = -w; x <= w; x++) {
               if (Math.abs(x) == w || y == 4) {
                  c.set(-64 + x, HIGH + y + k / 4, z, y == 5 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : y == 2 ? Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
               }
            }
         }
      }
      for (int k = 0; k < 6; k++) {
         c.set(-64, HIGH + 8 + k / 2, 3 + k, log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z));
      }
      c.set(-64, HIGH + 9, 8, lantern(true));
      for (int[] at : new int[][] {{-66, 9, 2}, {-61, 12, 1}, {-70, 4, 2}, {-47, -8, 2}}) {
         rock(c, at[0], HIGH, at[1], at[2], Blocks.DARK_PRISMARINE.defaultBlockState());
      }
   }

   private static void rock(FloorCanvas c, int cx, int y0, int cz, int r, BlockState of) {
      for (int x = -r; x <= r; x++) {
         for (int z = -r; z <= r; z++) {
            for (int y = 0; y <= r; y++) {
               if (Math.sqrt(x * x + z * z + y * y) < r + 0.4 * chance(cx + x, y, cz + z)) {
                  c.set(cx + x, y0 + y, cz + z, of);
               }
            }
         }
      }
   }

   /** A wave that stands: it rises from the west to the east, and its crest leans over to the south. */
   private static void curl(FloorCanvas c, int cx, int y0, int cz, int half, int high) {
      BlockState deep = Blocks.DARK_PRISMARINE.defaultBlockState(), mid = Blocks.WARPED_PLANKS.defaultBlockState(), light = Blocks.PRISMARINE.defaultBlockState(), ice = Blocks.PACKED_ICE.defaultBlockState(), foam = Blocks.SNOW_BLOCK.defaultBlockState();
      for (int x = -half; x <= half; x++) {
         double k = Math.pow(Math.cos(x * Math.PI / 2 / (half + 1.5)), 0.7), top = high * k * (0.86 + 0.2 * soft(x + 40, cz, 3, 14));
         for (int y = 0; y <= top; y++) {
            double t = y / Math.max(1, top), lean = 5.5 * k * t * t * t, thick = 2.6 - 1.7 * t;
            for (int z = -3; z <= 9; z++) {
               if (z >= lean - thick && z <= lean + 0.6) {
                  double h = chance(cx + x, y, cz + z);
                  c.set(cx + x, y0 + y, cz + z, t > 0.9 && h > 0.3 || t > 0.75 && h > 0.85 ? foam : t > 0.62 ? h > 0.5 ? ice : light : t > 0.3 ? h > 0.55 ? light : Blocks.PRISMARINE_BRICKS.defaultBlockState() : h > 0.6 ? mid : deep);
               }
            }
         }
         // the lip, with foam that hangs from it
         int z = cz + (int)Math.round(5.5 * k), y = y0 + (int)top;
         for (int d = 0; d < 2 + (int)(2.6 * chance(cx + x, 77, cz)); d++) {
            c.set(cx + x, y - d, z + 1, foam);
         }
      }
   }

   private static void hour(FloorCanvas c) {
      piece(c, 58, HIGH, 0, 17.6, 17.6, 14, 6, (x, z, in) -> in < 0.05 ? null : offThird(1, x, z) < 2.6 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : soft(x, z, 4, 9) > 0.7 ? Blocks.SANDSTONE.defaultBlockState() : FloorBlocks.STILL_SAND.get().defaultBlockState());
      // the lower half of the glass: four posts, a lid of copper, sand that has not finished falling
      int cx = 60, cz = -3;
      for (int x = -6; x <= 6; x++) {
         for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z);
            if (d <= 6.3) {
               c.set(cx + x, HIGH, cz + z, slab(Blocks.WAXED_CUT_COPPER_SLAB));
               if (d < 5) {
                  int heap = (int)(4.6 - d * 0.95 + 0.6 * chance(x, 4, z));
                  for (int y = 0; y <= heap; y++) {
                     c.set(cx + x, HIGH + y, cz + z, FloorBlocks.STILL_SAND.get().defaultBlockState());
                  }
               }
               if (d > 1.2) {
                  c.set(cx + x, HIGH + 13, cz + z, d > 5.2 ? Blocks.WAXED_CUT_COPPER.defaultBlockState() : d > 3 ? Blocks.CUT_SANDSTONE.defaultBlockState() : Blocks.WAXED_COPPER_BLOCK.defaultBlockState());
               }
            }
         }
      }
      for (int y = 4; y < 16; y++) {
         c.set(cx, HIGH + y, cz, y > 13 ? Blocks.GOLD_BLOCK.defaultBlockState() : FloorBlocks.STILL_SAND.get().defaultBlockState());
      }
      for (int k = 0; k < 4; k++) {
         int x = cx + (k < 2 ? -4 : 4), z = cz + (k % 2 == 0 ? -4 : 4);
         for (int y = 1; y < 13; y++) {
            c.set(x, HIGH + y, z, y % 6 == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.WAXED_COPPER_BLOCK.defaultBlockState());
         }
      }
      // honeycomb that has grown on and drips
      for (int x = 62; x <= 74; x++) {
         for (int z = 5; z <= 14; z++) {
            double in = inwards(x - 58, z, 17.6, 17.6, 6);
            int cell = (x / 2 + z / 2) % 3;
            int h = in < 0.03 ? 0 : (int)(9 * soft(x, z, 3, 15) * Math.clamp((x + z - 71) / 6.0, 0, 1));
            for (int y = 0; y < h; y++) {
               c.set(x, HIGH + y, z, (y + cell) % 4 == 0 ? LIT : chance(x, y, z) > 0.8 ? Blocks.ORANGE_TERRACOTTA.defaultBlockState() : Blocks.HONEYCOMB_BLOCK.defaultBlockState());
            }
         }
      }
      for (int[] at : new int[][] {{47, -9, 2}, {71, 0, 1}, {52, 12, 1}}) {
         rock(c, at[0], HIGH, at[1], at[2], Blocks.CUT_SANDSTONE.defaultBlockState());
      }
   }

   private static void crossing(FloorCanvas c) {
      piece(c, 0, HIGH, 24, 17, 11, 12, 7, (x, z, in) -> {
         if (in < 0.07) {
            return null;
         }
         double a = Math.abs(z - 22 + Math.abs(x) * 0.12);
         return a < 0.6 && Math.abs(x) > 3 || x == 0 && z < 21 ? AMETHYST : Math.abs(Math.hypot(x, (z - 22) * 1.2) - 4) < 0.5 ? AMETHYST : chance(x, 7, z) > 0.8 ? POLISHED : (x + z) % 5 == 0 ? BRICKS : TILES;
      });
      // two planets that have come to rest, and one that has not
      globe(c, -11, HIGH + 1, 30, 3, Blocks.OXIDIZED_CUT_COPPER.defaultBlockState(), Blocks.WAXED_CUT_COPPER.defaultBlockState());
      globe(c, 12, HIGH, 29, 2, Blocks.TERRACOTTA.defaultBlockState(), Blocks.ORANGE_TERRACOTTA.defaultBlockState());
      globe(c, 6, HIGH + 13, 33, 2, Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.BLUE_TERRACOTTA.defaultBlockState());
      for (int y = 0; y < 11; y++) {
         c.set(6, HIGH + y, 33, y % 4 == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
      }
      // the horn of an anvil
      for (int x = 0; x < 6; x++) {
         int w = x < 3 ? 1 : 0;
         for (int z = -w; z <= w; z++) {
            for (int y = 0; y < 3 - (x > 4 ? 2 : 0); y++) {
               c.set(-13 - 0 + x - 1, HIGH + y + (x > 3 ? 1 : 0), 17 + z, y == 2 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState());
            }
         }
      }
   }

   private static void globe(FloorCanvas c, int cx, int cy, int cz, int r, BlockState a, BlockState b) {
      for (int x = -r; x <= r; x++) {
         for (int y = -r; y <= r; y++) {
            for (int z = -r; z <= r; z++) {
               double d = Math.sqrt(x * x + y * y + z * z);
               if (d < r + 0.45 && d > r - 1.1 && cy + y + r >= HIGH) {
                  c.set(cx + x, cy + y + r, cz + z, y == 0 ? Blocks.GOLD_BLOCK.defaultBlockState() : soft(x + 30 + y, z + 30, 2, r) > 0.5 ? a : b);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what hangs behind the doors

   private static void behind(FloorCanvas c) {
      for (int[] at : BEHIND) {
         int x0 = at[1], y0 = at[2], z0 = at[3], r = at[4];
         switch (at[0]) {
            case FIELD -> {
               piece(c, x0, y0, z0, r, r, 9, 31, (x, z, in) -> in < 0.08 ? null : Blocks.COARSE_DIRT.defaultBlockState());
               for (int x = -r; x <= r; x++) {
                  for (int z = -r; z <= r; z++) {
                     if (inwards(x, z, r, r, 31) > 0.08) {
                        c.set(x0 + x, y0, z0 + z, wheat());
                     }
                  }
               }
            }
            case WIND -> {
               piece(c, x0, y0, z0, r, r, 10, 32, (x, z, in) -> in < 0.06 ? null : Blocks.MOSS_BLOCK.defaultBlockState());
               for (int k = 0; k < 3; k++) {
                  for (int x = -5 + k; x <= 5 - k; x++) {
                     for (int z = -4 + k; z <= 4 - k; z++) {
                        if (Math.hypot(x, z) < 5.4 - k * 1.2) {
                           c.set(x0 + x + 1, y0 + k, z0 + z, Blocks.MOSS_BLOCK);
                        }
                     }
                  }
               }
            }
            case BLOSSOM -> {
               piece(c, x0, y0, z0, r, r, 12, 33, (x, z, in) -> in < 0.06 ? null : Blocks.MOSS_BLOCK.defaultBlockState());
               tree(c, x0, y0, z0, 15, 12, 3);
            }
            case RIDE -> {
               piece(c, x0, y0, z0, r, r, 10, 34, (x, z, in) -> in < 0.06 ? null : chance(x, 1, z) > 0.5 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
               ride(c, x0, y0, z0, 7);
            }
            default -> {
               piece(c, x0, y0, z0, r, r, 12, 35, (x, z, in) -> in < 0.06 ? null : Blocks.PRISMARINE.defaultBlockState());
               curl(c, x0, y0, z0 - 3, 9, 16);
            }
         }
      }
   }

   // ---------------------------------------------------------------- light nobody sees the source of

   private static void light(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }

   private static void lights(FloorCanvas c) {
      for (double r = 0; r < 30; r += 8.5) {
         int n = r == 0 ? 1 : (int)(r * 0.9);
         for (int k = 0; k < n; k++) {
            double a = Math.PI * 2 * k / n;
            light(c, (int)Math.round(r * Math.sin(a)), 4, CZ + (int)Math.round(r * Math.cos(a)), r == 0 ? 12 : 10);
         }
      }
      int[][] pieces = {{0, LOW, 86, 8, 8}, {0, LOW, 60, 22, 13}, {-50, MID, 42, 16, 16}, {50, MID, 42, 16, 16}, {-58, HIGH, 0, 16, 16}, {58, HIGH, 0, 16, 16}, {0, HIGH, 24, 16, 10}};
      for (int[] at : pieces) {
         for (int x = -at[3]; x <= at[3]; x += 7) {
            for (int z = -at[4]; z <= at[4]; z += 7) {
               if (Math.hypot(x / (double)at[3], z / (double)at[4]) <= 1.05) {
                  light(c, at[0] + x, at[1] + 4, at[2] + z, 9);
               }
            }
         }
      }
      for (double[] at : FRAMES) {
         light(c, (int)Math.round(at[0]), (int)Math.floor(at[1]) + 4, (int)Math.round(at[2]), 12);
      }
      for (int[] at : BEHIND) {
         for (int k = 0; k < 4; k++) {
            double a = k * Math.PI / 2;
            light(c, at[1] + (int)Math.round(6 * Math.cos(a)), at[2] + 5, at[3] + (int)Math.round(6 * Math.sin(a)), 12);
         }
      }
   }

   /** What a gate's stone of this place is built of. */
   static List<Block> stone() {
      return List.of(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.AMETHYST_BLOCK);
   }
}
