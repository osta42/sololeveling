package com.sololeveling;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The fairground of gate d6 in blocks (docs/gates/d6-iron-carousel.md, sections 2 and 5), in both its arrangements. What turns, hangs or shines is drawn over it ({@link GateD6Shapes}). */
final class GateD6Fair {
   /** A stall: which side of the avenue, the middle of it, and what it has for prizes. */
   record Stall(int side, int z, int kind) {
   }

   /** Where strings of bulbs hang over the avenue; the third and fourth only while the Slip stands. */
   static final int[] STRINGS = {36, 30, 25, 19, 13};
   /** The cars in the Dodgem Hall: x, z, the way they stand. */
   static final int[][] CARS = {{-33, 18, 20}, {-27, 17, 100}, {-23, 21, 45}, {-34, 25, 150}, {-26, 26, -60}, {-31, 31, 80}, {-23, 31, 10}};
   static final int TENT_X = 25, TENT_Z = 23, SLIP_X = -14, SLIP_Z = 22;

   private GateD6Fair() {
   }

   static List<Stall> stalls(int arrangement) {
      return arrangement == 0 ? List.of(new Stall(-1, 31, 0), new Stall(1, 31, 1), new Stall(1, 15, 2)) : List.of(new Stall(-1, 31, 0));
   }

   private static BlockState log(Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static void build(FloorCanvas c, int arr) {
      ground(c);
      hoarding(c);
      avenue(c, arr);
      dodgems(c, arr);
      slip(c, arr);
      tent(c, arr);
      queue(c, arr);
      carousel(c);
      engine(c);
      winter(c);
      lights(c, arr);
   }

   // ---------------------------------------------------------------- ground and edges

   private static void ground(FloorCanvas c) {
      for (int x = -40; x <= 40; x++) {
         for (int z = -40; z <= 40; z++) {
            double q = Sculpt.blob(x + 200, z + 200, 61), wet = Sculpt.blob(z + 300, x + 100, 62), h = Sculpt.hash(x, 5, z);
            if (wet > 0.72 && Math.abs(x) < 38 && Math.abs(z) < 38) {
               c.set(x, -1, z, FloorBlocks.BLACK_ICE.get());
               c.set(x, -2, z, Blocks.BLACK_CONCRETE);
            } else {
               c.set(x, -1, z, q > 0.68 ? Blocks.MOSS_BLOCK : q > 0.5 ? h > 0.3 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT : q > 0.33 ? h > 0.35 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT : h > 0.25 ? Blocks.PACKED_MUD : Blocks.MUD);
            }
         }
      }
      // tufts where nobody walks
      for (int x = -38; x <= 38; x++) {
         for (int z = -38; z <= 38; z++) {
            double h = Sculpt.hash(x, 9, z);
            if (c.empty(x, 0, z) && h > 0.94 && Math.abs(x) > 9 && Math.hypot(x, z + 14) > 26 && !c.empty(x, -1, z) && c.exact(x, -1, z) != null && c.exact(x, -1, z).is(Blocks.MOSS_BLOCK)) {
               c.set(x, 0, z, h > 0.975 ? Blocks.FERN : Blocks.SHORT_GRASS);
            }
         }
      }
   }

   private static void hoarding(FloorCanvas c) {
      for (int side = 0; side < 4; side++) {
         for (int i = -39; i <= 39; i++) {
            int x = side < 2 ? i : side == 2 ? -39 : 39, z = side == 0 ? -39 : side == 1 ? 39 : i;
            boolean post = Math.floorMod(i, 6) == 3;
            int panel = Math.floorDiv(i + 3, 6) + side * 3;
            Block skin = switch (Math.floorMod(panel, 4)) {
               case 0 -> Blocks.CYAN_TERRACOTTA;
               case 2 -> Blocks.WHITE_TERRACOTTA;
               default -> Blocks.DARK_OAK_PLANKS;
            };
            for (int y = 0; y < 5; y++) {
               double h = Sculpt.hash(i, y, side + 40);
               c.set(x, y, z, post ? Blocks.STRIPPED_DARK_OAK_LOG : y == 0 || h > 0.86 ? Blocks.SPRUCE_PLANKS : y == 2 && panel % 2 == 0 ? Blocks.RED_TERRACOTTA : skin);
            }
            c.set(x, 5, z, post ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.RED_TERRACOTTA);
            if (post) {
               c.set(x, 6, z, slab(Blocks.DARK_OAK_SLAB, false));
            }
            for (int y = post ? 7 : 6; y < 12; y++) {
               c.set(x, y, z, Sculpt.WALL);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the avenue

   private static void avenue(FloorCanvas c, int arr) {
      for (int x = -7; x <= 7; x++) {
         for (int z = 12; z <= 38; z++) {
            // the boards have sunk and been mended
            if (Math.abs(x) < 7 || Sculpt.hash(x, 3, z / 2) > 0.4) {
               c.set(x, -1, z, Math.floorMod(z, 6) == 0 ? log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : Sculpt.hash(x / 3, 8, z) > 0.85 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
            }
         }
      }
      // the turnstiles and the arch behind whoever comes in
      for (int s = -1; s <= 1; s += 2) {
         c.fill(s * 7, 0, 38, s * 7, 8, 38, Blocks.STRIPPED_DARK_OAK_LOG);
         c.fill(s * 6, 0, 38, s * 6, 7, 38, Blocks.RED_TERRACOTTA);
         c.set(s * 6, 0, 37, Blocks.POLISHED_DEEPSLATE);
         c.set(s * 6, 1, 37, slab(Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB, false));
         for (int x = 1; x <= 5; x++) {
            c.set(s * x, 0, 38, x % 2 == 1 ? Blocks.IRON_BARS : Blocks.POLISHED_DEEPSLATE);
            c.set(s * x, 1, 38, Blocks.IRON_BARS);
         }
      }
      c.fill(0, 0, 38, 0, 1, 38, Blocks.IRON_BARS);
      c.fill(-7, 8, 38, 7, 8, 38, log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      c.fill(-6, 9, 38, 6, 10, 38, Blocks.CYAN_TERRACOTTA);
      for (int k = 0; k < STRINGS.length; k++) {
         if (arr == 0 || k != 2 && k != 3) {
            for (int s = -1; s <= 1; s += 2) {
               c.fill(s * 8, 0, STRINGS[k], s * 8, 8, STRINGS[k], Blocks.STRIPPED_DARK_OAK_LOG);
               c.set(s * 8, 9, STRINGS[k], slab(Blocks.DARK_OAK_SLAB, false));
            }
         }
      }
      for (Stall stall : stalls(arr)) {
         stall(c, stall);
      }
      if (arr == 0) {
         roundabout(c, 0, 22);
         // what the stalls came in
         crates(c, 11, 24, 3);
         crates(c, -11, 27, 5);
      } else {
         crates(c, -11, 16, 7);
         crates(c, 9, 37, 9);
      }
   }

   private static void crates(FloorCanvas c, int x, int z, int seed) {
      c.set(x, 0, z, Blocks.BARREL);
      c.set(x + 1, 0, z, Blocks.SPRUCE_PLANKS);
      c.set(x, 1, z, seed % 4 == 1 ? Blocks.BARREL : Blocks.HAY_BLOCK);
      c.set(x, 0, z - 1, Blocks.COMPOSTER);
   }

   /** The bearing floor of the little one: flush with the ground, its post in the middle. */
   private static void roundabout(FloorCanvas c, int cx, int cz) {
      for (int x = -8; x <= 8; x++) {
         for (int z = -8; z <= 8; z++) {
            double d = Math.hypot(x, z);
            if (d < 6.7) {
               c.set(cx + x, -1, cz + z, (x + z & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            } else if (d < 7.6) {
               c.set(cx + x, -1, cz + z, Blocks.WAXED_WEATHERED_CUT_COPPER);
            }
         }
      }
      c.fill(cx, 0, cz, cx, 4, cz, Blocks.STRIPPED_SPRUCE_LOG);
   }

   private static void stall(FloorCanvas c, Stall t) {
      int s = t.side(), z = t.z(), x0 = s * 9;
      Block cloth = t.kind() % 2 == 0 ? Blocks.CYAN_WOOL : Blocks.RED_WOOL;
      for (int q = -3; q <= 3; q++) {
         boolean end = Math.abs(q) == 3;
         c.set(x0, 0, z + q, end ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
         if (!end) {
            c.set(x0, 1, z + q, slab(Blocks.SPRUCE_SLAB, false));
         }
         for (int d = 0; d <= 4; d++) {
            c.set(x0 + s * d, -1, z + q, Blocks.SPRUCE_PLANKS);
            for (int y = 0; y < 5; y++) {
               if (d == 4) {
                  c.set(x0 + s * d, y, z + q, end ? Blocks.STRIPPED_DARK_OAK_LOG : y == 4 || y == 0 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
               } else if (end && (d == 0 || y < 3)) {
                  c.set(x0 + s * d, y, z + q, d == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
               }
            }
            c.set(x0 + s * d, 5, z + q, Math.floorMod(q, 2) == 0 ? Blocks.WHITE_WOOL : cloth);
         }
         if (!end) {
            // shelves for what can be won
            c.set(x0 + s * 3, 0, z + q, Blocks.BARREL);
            c.set(x0 + s * 3, 1, z + q, slab(Blocks.DARK_OAK_SLAB, false));
         }
      }
   }

   // ---------------------------------------------------------------- the Dodgem Hall, west

   private static void dodgems(FloorCanvas c, int arr) {
      for (int x = -37; x <= -20; x++) {
         for (int z = 14; z <= 34; z++) {
            boolean edge = x == -37 || x == -20 || z == 14 || z == 34;
            c.set(x, -1, z, edge ? Blocks.WAXED_WEATHERED_CUT_COPPER : (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
            c.set(x, 6, z, edge ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_COPPER_GRATE);
            c.set(x, 7, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            if (x >= -34 && x <= -23) {
               c.set(x, 8, z, x == -34 || x == -23 ? slab(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, false) : Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState());
            }
            if (x >= -30 && x <= -27) {
               c.set(x, 9, z, slab(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB, false));
            }
            boolean post = (x == -37 || x == -20) && (z - 14) % 5 == 0 || (z == 14 || z == 34) && (x == -31 || x == -26);
            if (post) {
               c.fill(x, 0, z, x, 5, z, Blocks.WAXED_WEATHERED_COPPER);
            } else if (edge && arr == 1) {
               for (int y = 0; y < 6; y++) {
                  // boarded up for the winter
                  c.set(x, y, z, Sculpt.hash(x + z, y, 71) > 0.82 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
               }
            }
         }
      }
      if (arr == 0) {
         for (int[] car : CARS) {
            boolean along = Math.abs(Math.sin(Math.toRadians(car[2]))) < 0.7;
            for (int k = 0; k < 2; k++) {
               c.set(car[0] + (along ? 0 : k), 0, car[1] + (along ? k : 0), Sculpt.WALL);
            }
         }
      } else {
         // no way round behind it, and none between it and the fallen tower
         for (int y = 0; y < 6; y++) {
            c.set(-38, y, 24, Blocks.SPRUCE_PLANKS);
            c.set(-19, y, 24, y == 3 ? Blocks.RED_TERRACOTTA : Blocks.SPRUCE_PLANKS);
            c.set(-18, y, 24, y == 3 ? Blocks.RED_TERRACOTTA : Blocks.SPRUCE_PLANKS);
         }
      }
   }

   // ---------------------------------------------------------------- the Slip

   private static Block stripe(double angle, double along) {
      return Math.floorMod((int)Math.floor((angle / (Math.PI * 2) + along / 9.0) * 4.0), 2) == 0 ? Blocks.WHITE_TERRACOTTA : Blocks.RED_TERRACOTTA;
   }

   private static void slip(FloorCanvas c, int arr) {
      for (int a = -5; a <= 5; a++) {
         for (int b = -5; b <= 5; b++) {
            double d = Math.hypot(a, b), angle = Math.atan2(b, a) + Math.PI;
            if (arr == 0) {
               for (int y = 0; y < 17 && d <= 4.2; y++) {
                  if (d > 3.1) {
                     boolean door = a >= 3 && Math.abs(b) <= 1 && y < 3;
                     c.set(SLIP_X + a, y, SLIP_Z + b, door ? Blocks.BLACK_CONCRETE : stripe(angle, y));
                  }
               }
               // its gallery and its pointed hat
               if (d <= 5.3) {
                  c.set(SLIP_X + a, 17, SLIP_Z + b, d > 4.4 ? slab(Blocks.DARK_OAK_SLAB, true) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
               }
               if (d > 3.1 && d <= 4.2 && (Math.abs(a) == Math.abs(b) || a == 0 || b == 0)) {
                  c.fill(SLIP_X + a, 18, SLIP_Z + b, SLIP_X + a, 19, SLIP_Z + b, Blocks.STRIPPED_DARK_OAK_LOG);
               }
               for (int y = 0; y < 6; y++) {
                  if (d <= 4.8 - y * 0.85 && d > 3.4 - y * 0.95) {
                     c.set(SLIP_X + a, 20 + y, SLIP_Z + b, y % 2 == 0 ? Blocks.CYAN_TERRACOTTA : Blocks.WHITE_TERRACOTTA);
                  }
               }
            } else {
               // the stump, torn off slantwise
               for (int y = 0; y < 9 && d <= 4.2; y++) {
                  if (d > 3.1 && y < 5 - a * 0.7 + Sculpt.hash(a, 4, b) * 1.6) {
                     c.set(SLIP_X + a, y, SLIP_Z + b, stripe(angle, y));
                  }
               }
            }
         }
      }
      if (arr == 0) {
         // the slide, twice and a half round
         for (int i = 0; i <= 260; i++) {
            double t = i / 260.0, angle = 0.4 + t * Math.PI * 5.0, y = 16.5 * (1.0 - t);
            for (double r : new double[] {4.7, 5.3}) {
               int x = SLIP_X + (int)Math.round(Math.cos(angle) * r), z = SLIP_Z + (int)Math.round(Math.sin(angle) * r), at = (int)Math.floor(y);
               if (c.empty(x, at, z)) {
                  c.set(x, at, z, slab(Blocks.SMOOTH_QUARTZ_SLAB, y - at >= 0.5));
               }
            }
         }
         return;
      }
      // the rest of it lies right across the avenue, from the stump to the tent
      for (int x = -10; x <= 14; x++) {
         double sink = 0.8, r = 4.2;
         for (int z = -5; z <= 5; z++) {
            for (int y = 0; y <= 8; y++) {
               double dy = y + sink - 4.0, d = Math.hypot(dy, z);
               boolean hole = x == 2 && z > 1 && Sculpt.hash(y, z, 12) > 0.5;
               if (d <= r && d > 3.0 && !hole) {
                  c.set(x, y, SLIP_Z + z, stripe(Math.atan2(dy, z) + Math.PI, x + 14));
               } else if (d <= 3.0 && (x == -10 || x == 14)) {
                  c.set(x, y, SLIP_Z + z, Blocks.BLACK_CONCRETE);
               }
            }
         }
      }
      // its own slide still winds round it
      for (int i = 0; i <= 420; i++) {
         double t = i / 420.0, angle = 0.4 + t * Math.PI * 7.0, along = -9.0 + 22.0 * t;
         for (double out : new double[] {4.7, 5.2}) {
            double y = 3.2 + Math.cos(angle) * out;
            int x = (int)Math.round(along), at = (int)Math.floor(y), z = SLIP_Z + (int)Math.round(Math.sin(angle) * out);
            if (at >= 0 && c.empty(x, at, z)) {
               c.set(x, at, z, Blocks.SMOOTH_QUARTZ);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Big Top, east

   private static boolean door(int x, int z, int up) {
      // toward the south-west and the north-west
      double along = -x * 0.7071 + Math.abs(z) * 0.7071, across = Math.abs(x * 0.7071 + Math.abs(z) * 0.7071);
      return along > 0 && across <= 2.2 && up < 5;
   }

   private static void tent(FloorCanvas c, int arr) {
      for (int x = -13; x <= 13; x++) {
         for (int z = -12; z <= 12; z++) {
            double d = Math.hypot(x, z);
            int wx = TENT_X + x, wz = TENT_Z + z, gore = (int)Math.floor((Math.atan2(z, x) + Math.PI) / (Math.PI * 2) * 16.0);
            Block cloth = gore % 2 == 0 ? Blocks.WHITE_WOOL : Blocks.CYAN_TERRACOTTA;
            if (d <= 11.0) {
               c.set(wx, -1, wz, Sculpt.hash(x, 6, z) > 0.7 ? Blocks.COARSE_DIRT : Blocks.PACKED_MUD);
            }
            if (d > 10.4 && d <= 11.5) {
               for (int y = 0; y < 6; y++) {
                  if (arr == 0 || !door(x, z, y)) {
                     c.set(wx, y, wz, y == 5 ? Blocks.RED_WOOL : cloth);
                  }
               }
            }
            if (d <= 12.3) {
               // a steep roof with a waist in it
               double t = 1.0 - d / 12.3;
               double low = 5.6 + 5.0 * t + 6.0 * t * t * t;
               for (int y = (int)low; y <= Math.max((int)low, (int)(5.6 + 5.0 * (1.0 - Math.max(0.0, d - 1.0) / 12.3) + 6.0 * Math.pow(1.0 - Math.max(0.0, d - 1.0) / 12.3, 3)) - 1); y++) {
                  if (d > 1.3) {
                     c.set(wx, y, wz, cloth);
                  }
               }
            }
            if (arr == 1 && d > 8.6 && d <= 9.7 && !door(x, z, 0) && Math.abs(x * 0.7071 + Math.abs(z) * 0.7071) > 3.4) {
               c.set(wx, 0, wz, Blocks.HAY_BLOCK);
            }
         }
      }
      if (arr == 1) {
         roundabout(c, TENT_X, TENT_Z);
         // guards of rope and board where the tent does not reach the hoarding
         for (int y = 0; y < 6; y++) {
            c.set(37, y, TENT_Z, y == 3 ? Blocks.RED_TERRACOTTA : Blocks.SPRUCE_PLANKS);
            c.set(38, y, TENT_Z, y == 3 ? Blocks.RED_TERRACOTTA : Blocks.SPRUCE_PLANKS);
         }
      }
      c.fill(TENT_X, 0, TENT_Z, TENT_X, 17, TENT_Z, Blocks.STRIPPED_SPRUCE_LOG);
   }

   // ---------------------------------------------------------------- the queue's fence

   private static void queue(FloorCanvas c, int arr) {
      for (int x = -38; x <= 38; x++) {
         if (Math.abs(x) <= 3) {
            c.set(x, -1, 11, Blocks.POLISHED_DEEPSLATE);
            continue;
         }
         boolean post = Math.abs(x) == 4 || x % 6 == 0;
         c.set(x, 0, 11, post ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.RED_TERRACOTTA);
         for (int y = 1; y < 3; y++) {
            c.set(x, y, 11, post ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.IRON_BARS);
         }
         c.set(x, 3, 11, post ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : slab(Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB, false));
         for (int y = 4; y < 10; y++) {
            if (Math.abs(x) != 4 || y > 5) {
               c.set(x, y, 11, Sculpt.WALL);
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         c.fill(s * 4, 4, 11, s * 4, 5, 11, Blocks.STRIPPED_DARK_OAK_LOG);
         // rails that nobody queues between
         for (int z = 13; z <= 15; z++) {
            c.set(s * 5, 0, z, z == 15 ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.IRON_BARS);
         }
      }
   }

   // ---------------------------------------------------------------- the Iron Carousel: only what stands still

   private static void carousel(FloorCanvas c) {
      for (int x = -25; x <= 25; x++) {
         for (int z = -25; z <= 25; z++) {
            double d = Math.hypot(x, z), a = Math.atan2(z, x);
            int wz = GateD6Deck.CZ + z;
            if (d < 20.4) {
               int spoke = (int)Math.floor((a + Math.PI) / (Math.PI * 2) * 24.0);
               c.set(x, 0, wz, Math.abs(d - 12.0) < 0.6 ? Blocks.WAXED_WEATHERED_CUT_COPPER : spoke % 2 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            } else if (d < 23.5) {
               c.set(x, 0, wz, d < 21.3 || d > 22.6 ? Blocks.WAXED_WEATHERED_CUT_COPPER : (x + z & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
            } else if (d < 24.7) {
               c.set(x, 0, wz, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            }
            // the drum, hollow: a lamp inside it lights what turns
            if (d < 4.75 && d > 3.4) {
               for (int y = 1; y < 13; y++) {
                  c.set(x, y, wz, y == 1 || y == 12 ? Blocks.POLISHED_BLACKSTONE_BRICKS : y == 5 || y == 9 ? Blocks.GOLD_BLOCK : y % 4 == 3 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DARK_PRISMARINE);
               }
            }
            if (d < 3.5) {
               c.set(x, 13, wz, Blocks.POLISHED_BLACKSTONE_BRICKS);
            }
            // eight short rails to rest behind
            double turn = Math.toDegrees(a) - 22.5, off = Math.abs(turn - Math.round(turn / 45.0) * 45.0) * Math.PI / 180.0 * d;
            if (d > 21.9 && d < 22.8 && off < 1.6) {
               c.set(x, 1, wz, Blocks.POLISHED_DEEPSLATE_WALL);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the engine that drives it, west

   private static void engine(FloorCanvas c) {
      for (int x = -37; x <= -27; x++) {
         for (int z = -19; z <= -9; z++) {
            c.set(x, -1, z, Sculpt.hash(x, 2, z) > 0.8 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
         }
      }
      // a boiler on its cradle
      for (int x = -36; x <= -30; x++) {
         for (int y = 0; y <= 4; y++) {
            for (int z = -2; z <= 2; z++) {
               double d = Math.hypot(y - 2.2, z);
               if (d <= 2.05) {
                  c.set(x, y + 1, -14 + z, x == -36 || x == -33 || x == -30 ? Blocks.WAXED_COPPER_BLOCK : Blocks.IRON_BLOCK);
               }
            }
         }
         if (x == -35 || x == -31) {
            c.fill(x, 0, -16, x, 0, -12, Blocks.BRICKS);
         }
      }
      c.fill(-37, 0, -15, -37, 3, -13, Blocks.BRICKS);
      c.set(-37, 1, -14, Blocks.BLACKSTONE);
      for (int y = 6; y < 15; y++) {
         c.set(-35, y, -14, y == 14 || y == 9 ? Blocks.WAXED_COPPER_BLOCK : Blocks.BRICKS);
      }
      c.fill(-37, 0, -11, -36, 0, -10, Blocks.COAL_BLOCK);
      c.set(-37, 1, -10, Blocks.COAL_BLOCK);
      c.set(-31, 0, -18, Blocks.CAULDRON);
      c.set(-33, 0, -18, Blocks.BARREL);
      // the block its fly-wheel runs in
      c.fill(-28, 0, -16, -28, 1, -16, Blocks.POLISHED_DEEPSLATE);
      c.fill(-28, 0, -12, -28, 1, -12, Blocks.POLISHED_DEEPSLATE);
   }

   // ---------------------------------------------------------------- the winter lot, east

   private static void wagon(FloorCanvas c, int x, int z, int seed) {
      for (int a = 0; a < 4; a++) {
         for (int b = 0; b < 8; b++) {
            c.set(x + a, 1, z + b, Blocks.DARK_OAK_PLANKS);
            for (int y = 2; y < 5; y++) {
               boolean corner = (a == 0 || a == 3) && (b == 0 || b == 7), wall = a == 0 || a == 3 || b == 0 || b == 7, window = y == 3 && a == 0 && (b == 2 || b == 5);
               if (wall) {
                  c.set(x + a, y, z + b, corner ? Blocks.STRIPPED_DARK_OAK_LOG : window ? Blocks.BLACK_STAINED_GLASS : y == 2 ? Blocks.CYAN_TERRACOTTA : seed == 0 ? Blocks.WHITE_TERRACOTTA : Blocks.RED_TERRACOTTA);
               }
            }
            c.set(x + a, 5, z + b, a == 0 || a == 3 ? slab(Blocks.DARK_OAK_SLAB, false) : Blocks.DARK_OAK_PLANKS.defaultBlockState());
         }
      }
      for (int b : new int[] {1, 6}) {
         c.set(x, 0, z + b, Sculpt.WALL);
         c.set(x + 3, 0, z + b, Sculpt.WALL);
      }
      for (int b = 0; b < 3; b++) {
         c.set(x - 1, 0, z + 3 + b, b == 1 ? Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST) : slab(Blocks.SPRUCE_SLAB, false));
      }
   }

   private static void winter(FloorCanvas c) {
      wagon(c, 33, -30, 0);
      wagon(c, 33, -12, 1);
      for (int[] at : new int[][] {{30, 2, 1}, {31, 2, 2}, {31, 3, 1}, {34, 3, 3}, {35, 3, 1}, {35, 2, 1}, {36, -19, 2}, {37, -19, 1}, {30, -34, 1}, {31, -34, 2}, {36, -36, 2}}) {
         for (int y = 0; y < at[2]; y++) {
            c.set(at[0], y, at[1], Sculpt.hash(at[0], y, at[1]) > 0.5 ? Blocks.BARREL : Blocks.SPRUCE_PLANKS);
         }
      }
   }

   // ---------------------------------------------------------------- lamps nobody sees

   private static void lights(FloorCanvas c, int arr) {
      for (int[] at : new int[][] {{0, 9, 38 - 3}, {-5, 7, 30}, {5, 7, 30}, {-6, 7, 14}, {6, 7, 14}, {0, 8, 19}, {0, 8, 25}, {-28, 5, 18}, {-28, 5, 25}, {-28, 5, 31}, {-23, 4, 22}, {-34, 4, 22}, {-14, 27, 22}, {0, 7, 9}, {-32, 7, -10}, {-28, 5, -14},
         {30, 6, -8}, {30, 6, -26}, {-20, 6, 8}, {20, 6, 8}, {25, 19, 23}, {0, 5, -14}, {0, 15, -14}, {0, 21, -14}, {0, 27, -14}, {0, 33, -14}}) {
         if (c.empty(at[0], at[1], at[2])) {
            c.set(at[0], at[1], at[2], Sculpt.UNSEEN);
         }
      }
      for (Stall stall : stalls(arr)) {
         c.set(stall.side() * 11, 3, stall.z(), Sculpt.UNSEEN);
      }
      if (arr == 1) {
         // one light from the top, and the rest is dusk
         c.set(TENT_X + 1, 12, TENT_Z, Sculpt.UNSEEN);
         c.set(TENT_X - 1, 5, TENT_Z, Sculpt.UNSEEN);
      }
      for (int k = 0; k < 12; k++) {
         double a = Math.PI * 2 * k / 12;
         c.set((int)Math.round(Math.cos(a) * 15.0), 9, GateD6Deck.CZ + (int)Math.round(Math.sin(a) * 15.0), Sculpt.UNSEEN);
         if (k % 2 == 0) {
            c.set((int)Math.round(Math.cos(a) * 8.0), 8, GateD6Deck.CZ + (int)Math.round(Math.sin(a) * 8.0), Sculpt.UNSEEN);
         } else {
            c.set((int)Math.round(Math.cos(a) * 22.0), 11, GateD6Deck.CZ + (int)Math.round(Math.sin(a) * 22.0), Sculpt.UNSEEN);
         }
      }
   }
}
