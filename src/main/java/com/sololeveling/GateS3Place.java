package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The Parted Sea's blocks: the beach, the bed in its steps, the wreck, the reef, the Lamp Floor and the drowned gate. */
final class GateS3Place {
   /** Where the small helmet lies, by arrangement; the guest of a red gate waits near it. */
   static final int[][] SMALL = {{-31, 39, 31}, {-36, 26, 7}}, GUEST = {{-27, 26, 4}, {-33, 26, 4}};
   static final int[][] STONES = {{-8, -70}, {8, -70}, {-8, -90}, {8, -90}};

   private GateS3Place() {
   }

   private static double hash(int a, int b, int c) {
      return Sculpt.hash(a, b, c);
   }

   /** A reef head, a kelp stem: x, z, size, which. */
   static List<double[]> corals(int arrangement) {
      List<double[]> all = new ArrayList<>();
      int t = arrangement == 0 ? 3 : 1;
      int[] at = GateS3Sea.TERRACES[t];
      for (int i = 0; i < 34; i++) {
         double z = at[0] + 2 + (at[1] - at[0] - 4) * hash(i, 1, 70), side = i % 2 == 0 ? 1 : -1, x = GateS3Sea.middle(arrangement, z) + side * (8.5 + 12 * hash(i, 2, 70));
         // three heads one can walk between, and room at the mouths of the side ways
         if (x < -10 && (arrangement == 0 ? z > -29 : z < 40)) {
            x = GateS3Sea.middle(arrangement, z) + 9 + 12 * hash(i, 5, 70);
         }
         all.add(new double[]{x, z, 1.6 + 3.6 * hash(i, 3, 70), i});
      }
      // a few along the edge of the Lamp Floor, and one or two on every other terrace
      for (int i = 0; i < 18; i++) {
         double a = (i % 2 == 0 ? -1 : 1) * (0.5 + 2.1 * hash(i, 4, 71)), r = 27.4;
         double x = Math.sin(a) * r, z = -78 + Math.cos(a) * r;
         if (z < -57 && z > -101) {
            all.add(new double[]{x, z, 1.4 + 2.6 * hash(i, 5, 71), 40 + i});
         }
      }
      return all;
   }

   static List<double[]> kelp(int arrangement) {
      List<double[]> all = new ArrayList<>();
      int[] at = GateS3Sea.TERRACES[arrangement == 0 ? 1 : 2];
      for (int i = 0; i < 26; i++) {
         double z = at[0] + 1.5 + (at[1] - at[0] - 3) * hash(i, 1, 21), side = i % 2 == 0 ? 1 : -1, x = GateS3Sea.middle(arrangement, z) + side * (7 + 13 * hash(i, 2, 21));
         if (x < -11 && (arrangement == 1 || z < 38)) {
            x = GateS3Sea.middle(arrangement, z) + 8 + 13 * hash(i, 3, 21);
         }
         all.add(new double[]{x, z, 9 + 5 * hash(i, 4, 21), i});
      }
      return all;
   }

   /** What stands so high that the Mantle runs into it: x, z, how thick. */
   static List<double[]> tall(int arrangement) {
      List<double[]> all = new ArrayList<>();
      for (double[] c : corals(arrangement)) {
         if (c[2] > 3.2) {
            all.add(new double[]{c[0], c[1], 1.6});
         }
      }
      if (arrangement == 0) {
         for (int i = 0; i < 3; i++) {
            all.add(new double[]{-20, 20 - i * 14, 2.0});
         }
      } else {
         all.add(new double[]{23, -30, 7});
      }
      for (int[] s : STONES) {
         all.add(new double[]{s[0], s[1], 1.8});
      }
      return all;
   }

   /** Rows of a stair: every one but the first, which is the ground above. */
   private static boolean step(int z) {
      for (int[] s : GateS3Sea.STAIRS) {
         if (z >= s[1] && z < s[0]) {
            return true;
         }
      }
      return false;
   }

   private static double skin(int arrangement, int side, double z) {
      return GateS3Sea.edge(arrangement, side, z, GateS3Sea.OPEN);
   }

   /** Banks at the feet of the walls: how much higher than the bed. */
   private static int bank(int arrangement, int x, int z) {
      if (z >= 98 || step(z) || step(z + 1) || step(z - 1)) {
         return 0;
      }
      double west = x - skin(arrangement, -1, z), east = skin(arrangement, 1, z) - x, d = Math.min(west, east);
      if (west < east && z < 46 && z > -36 || d > 4.5 || z < -104) {
         return 0;
      }
      return (int)Math.floor((1 - Math.max(0, d) / 4.5) * 2.7 * GateS3Sea.noise(x + 200, z + 200, 5, 3) + 0.25);
   }

   /** The first free block over the ground here. */
   static int ground(int arrangement, int x, int z) {
      int bed = (int)Math.round(GateS3Sea.bed(z));
      return bed + bank(arrangement, x, z) + (step(z) ? 1 : 0);
   }

   private static BlockState stair(Block block) {
      return block.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH);
   }

   private static Block sand(int x, int y, int z) {
      double n = GateS3Sea.noise(x + 300, z + 300, 7, 12), p = hash(x, y, z);
      return n > 0.72 ? (p < 0.7 ? Blocks.PACKED_MUD : Blocks.DRIPSTONE_BLOCK) : p < 0.72 ? Blocks.SANDSTONE : p < 0.9 ? Blocks.SMOOTH_SANDSTONE : p < 0.97 ? Blocks.DRIPSTONE_BLOCK : Blocks.TUFF;
   }

   private static Block rock(int x, int y, int z) {
      double p = hash(x, y, z), n = GateS3Sea.noise(x + y * 2 + 300, z + y + 300, 6, 19);
      return n > 0.68 ? (p < 0.7 ? Blocks.CALCITE : Blocks.DEAD_BRAIN_CORAL_BLOCK) : p < 0.45 ? Blocks.DRIPSTONE_BLOCK : p < 0.8 ? Blocks.TUFF : p < 0.92 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : Blocks.CALCITE;
   }

   static void build(FloorCanvas c, int arrangement) {
      bed(c, arrangement);
      beach(c, arrangement);
      lampFloor(c, arrangement);
      if (arrangement == 0) {
         wreck(c);
      } else {
         reef(c);
         standing(c);
      }
      gate(c);
      for (double[] k : corals(arrangement)) {
         int x = (int)Math.round(k[0]), z = (int)Math.round(k[1]), y = ground(arrangement, x, z);
         if (k[2] > 2.6 && c.empty(x, y, z)) {
            head(c, arrangement, x, z, k[2], (int)k[3]);
         }
      }
      for (int[] p : stakes(arrangement)) {
         for (int y = 0; y < p[2]; y++) {
            c.put(p[0], 52 + y, p[1], y == p[2] - 1 && p[2] > 2 ? Blocks.DARK_OAK_FENCE : hash(p[0], y, p[1]) < 0.3 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG);
         }
      }
      growth(c, arrangement);
      backstop(c, arrangement);
      lights(c, arrangement);
   }

   private static void bed(FloorCanvas c, int a) {
      for (int z = 97; z >= -118; z--) {
         int west = (int)Math.floor(skin(a, -1, z)) - 5, east = (int)Math.ceil(skin(a, 1, z)) + 5, bed = (int)Math.round(GateS3Sea.bed(z));
         double m = GateS3Sea.middle(a, z);
         boolean step = step(z);
         for (int x = west; x <= east; x++) {
            double d = Math.abs(x - m);
            boolean wet = d < 6.5 && d < 3.2 + 4.6 * GateS3Sea.noise(x + 200, z + 200, 6, 7) && GateS3Sea.noise(x + 200, z + 200, 4, 9) > 0.18;
            int top = bed - 1 + bank(a, x, z);
            for (int y = bed - 4; y <= top; y++) {
               Block block = y >= bed ? (hash(x, y, z) < 0.6 ? Blocks.DRIPSTONE_BLOCK : hash(z, y, x) < 0.5 ? Blocks.TUFF : Blocks.CALCITE)
                  : y < bed - 2 ? Blocks.TUFF : wet && y == bed - 1 ? (hash(x, y, z) < 0.25 ? Blocks.PRISMARINE_BRICKS : Blocks.DARK_PRISMARINE) : sand(x, y, z);
               c.set(x, y, z, block);
            }
            if (step) {
               c.set(x, bed, z, stair(wet ? Blocks.DARK_PRISMARINE_STAIRS : Blocks.SMOOTH_SANDSTONE_STAIRS));
            }
         }
      }
   }

   private static void beach(FloorCanvas c, int a) {
      for (int x = -46; x <= 46; x++) {
         for (int z = 98; z <= 118; z++) {
            for (int y = 62; y <= 65; y++) {
               c.set(x, y, z, y < 64 ? Blocks.SANDSTONE : sand(x, y, z));
            }
            // a cliff behind, higher towards the ends
            double back = z - 114 - 1.6 * GateS3Sea.noise(x + 200, z + 200, 5, 31) + Math.max(0, Math.abs(x) - 24) * 0.42 - (Math.abs(x) < 7 ? 2 : 0);
            int high = (int)Math.floor(Math.min(20, back * 2.6 + 5 * GateS3Sea.noise(x + 200, z + 200, 6, 33) * Math.min(1, Math.max(0, back))));
            for (int y = 66; y < 66 + high; y++) {
               c.set(x, y, z, hash(x, y, z) < 0.62 ? Blocks.TUFF : hash(z, y, x) < 0.6 ? Blocks.STONE : Blocks.ANDESITE);
            }
         }
         // sand going down into the water, left and right of the stair
         double m = GateS3Sea.middle(a, 95);
         if (x < Math.floor(skin(a, -1, 95)) - 1 || x > Math.ceil(skin(a, 1, 95)) + 1) {
            for (int z = 97; z >= 92; z--) {
               int y = 65 - (98 - z) / 2;
               c.fill(x, 61, z, x, y, z, z % 2 == 0 ? Blocks.SANDSTONE : Blocks.SMOOTH_SANDSTONE);
            }
            c.fill(x, 66, 97, x, 74, 97, Sculpt.WALL);
         }
         c.fill(x, 86, 118, x, 86, 118, Sculpt.WALL);
      }
      // black stones half in the sand
      for (int i = 0; i < 11; i++) {
         int x = (int)(-36 + 72 * hash(i, 7, 3)), z = (int)(100 + 9 * hash(i, 8, 3));
         if (Math.abs(x) > 14) {
            c.set(x, 66, z, Blocks.BLACKSTONE);
            if (i % 2 == 0) {
               c.set(x + 1, 66, z, Blocks.BLACKSTONE_SLAB);
               c.set(x, 66, z + 1, Blocks.COBBLED_DEEPSLATE);
            }
         }
      }
   }

   private static void lampFloor(FloorCanvas c, int a) {
      for (int x = -30; x <= 30; x++) {
         for (int z = -106; z <= -52; z++) {
            double r = Math.hypot(x, z + 78);
            if (r > 26.4) {
               continue;
            }
            int ring = (int)Math.round(r) % 6;
            double angle = Math.atan2(x, z + 78) * 12 / Math.PI;
            Block block = ring == 0 && r > 3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : ((int)Math.floor(angle) + (int)(r / 6)) % 2 == 0 ? Blocks.DARK_PRISMARINE : Blocks.POLISHED_TUFF;
            if (hash(x, 2, z) < 0.05 || r > 23 && hash(x, 3, z) < (r - 23) * 0.3) {
               block = sand(x, -1, z);
            }
            c.set(x, -1, z, r < 2.4 ? Blocks.CHISELED_TUFF_BRICKS : block);
         }
      }
      for (int[] s : STONES) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               for (int y = 0; y < 3; y++) {
                  c.set(s[0] + x, y, s[1] + z, y == 0 ? Blocks.TUFF_BRICKS : hash(s[0] + x, y, s[1] + z) < 0.3 ? Blocks.PRISMARINE : Blocks.PRISMARINE_BRICKS);
               }
            }
         }
      }
      c.fill(-1, 0, -67, 1, 1, -65, Sculpt.WALL);
   }

   private static void gate(FloorCanvas c) {
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 9; x <= 17; x++) {
            for (int z = -112; z <= -106; z++) {
               for (int y = 0; y < 34; y++) {
                  boolean corner = (x == 9 || x == 17) && (z == -112 || z == -106), shell = x == 9 || x == 17 || z == -112 || z == -106;
                  if (shell) {
                     c.set(side * x, y, z, corner || y < 2 || y % 11 == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : hash(x * side, y, z) < 0.24 ? Blocks.TUFF_BRICKS : hash(z, y, x * side) < 0.18 ? Blocks.PRISMARINE : Blocks.PRISMARINE_BRICKS);
                  }
               }
            }
         }
      }
      for (int x = -19; x <= 19; x++) {
         for (int z = -113; z <= -105; z++) {
            for (int y = 34; y < 42; y++) {
               boolean shell = Math.abs(x) == 19 || z == -113 || z == -105 || y == 34 || y == 41;
               if (shell && !(Math.abs(x) == 19 && y == 41)) {
                  c.set(x, y, z, y == 34 || y == 41 ? Blocks.POLISHED_BLACKSTONE_BRICKS : hash(x, y, z) < 0.28 ? Blocks.TUFF_BRICKS : Blocks.PRISMARINE_BRICKS);
               }
            }
         }
      }
      c.fill(-8, 0, -109, 8, 33, -109, Sculpt.WALL);
   }

   // ---------------------------------------------------------------- arrangement 0: the ship down the slope

   static final double SHIP = -27.5;

   /** Half the hull's width inside. */
   static double beam(int z) {
      return z > -6 ? 6.0 : 6.0 - 2.4 * Math.pow((-6 - z) / 17.0, 1.6);
   }

   /** Her deck, straight from stern to bow. */
   static int deck(int z) {
      return (int)Math.round(52 - (33 - z) * 27 / 56.0);
   }

   private static void wreck(FloorCanvas c) {
      for (int z = 33; z >= -23; z--) {
         int bed = (int)Math.round(GateS3Sea.bed(z)), top = deck(z), half = (int)Math.round(beam(z));
         int west = (int)Math.floor(SHIP) - half, east = (int)Math.ceil(SHIP) + half;
         boolean rib = Math.floorMod(z, 5) == 0;
         for (int x = west + 1; x < east; x++) {
            c.set(x, bed - 1, z, Blocks.SPRUCE_PLANKS);
            if (step(z)) {
               c.set(x, bed, z, stair(Blocks.SPRUCE_STAIRS));
            }
            // the deck over them, broken here and there
            if (GateS3Sea.noise(x + 200, z + 200, 3.4, 41) < 0.74) {
               c.set(x, top, z, rib ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
            }
         }
         for (int side = 0; side < 2; side++) {
            int x = side == 0 ? west : east;
            for (int y = bed - 1; y <= top + 1; y++) {
               boolean port = Math.floorMod(z, 6) == 2 && (y == bed + 2 || y == bed + 3), hole = GateS3Sea.noise(z + 200, y + 200, 3.2, 43 + side) > 0.86 && y > bed + 2;
               boolean way = side == 1 && z >= 30 && z <= 32 && y >= bed && y <= bed + 3;
               if (port || hole || way) {
                  continue;
               }
               c.set(x, y, z, rib ? Blocks.STRIPPED_DARK_OAK_LOG : hash(x, y, z) < 0.05 ? Blocks.WAXED_WEATHERED_COPPER : (y - bed & 3) == 3 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS);
            }
         }
         // her stern
         if (z == 33) {
            for (int x = west; x <= east; x++) {
               for (int y = bed - 1; y <= top + 3; y++) {
                  boolean window = y > bed + 5 && y < bed + 9 && Math.floorMod(x, 3) != 0;
                  if (!window) {
                     c.set(x, y, z, y == bed + 5 || y == bed + 9 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS);
                  }
               }
            }
         }
      }
      // the stern cabin and a fallen locker, casks in the hold
      c.fill(-29, 39, 28, -29, 42, 32, Blocks.DARK_OAK_PLANKS);
      c.clear(-29, 39, 29, -29, 40, 29);
      c.set(-30, 39, 31, Blocks.BARREL);
      c.set(-32, 39, 29, Blocks.BARREL);
      for (int i = 0; i < 9; i++) {
         int x = (int)(-32 + 9 * hash(i, 5, 9)), z = (int)(14 - 18 * hash(i, 6, 9));
         if (Math.hypot(x + 27, z - 4) > 3.4) {
            c.put(x, 26, z, i % 3 == 0 ? Blocks.SPRUCE_SLAB : Blocks.BARREL);
         }
      }
   }

   // ---------------------------------------------------------------- arrangement 1: the reef and what the eels made in it

   private static void reef(FloorCanvas c) {
      for (int z = 33; z >= -23; z--) {
         double g = GateS3Sea.gallery(z), base = GateS3Sea.middle(1, z) - GateS3Sea.half(z);
         int bed = (int)Math.round(GateS3Sea.bed(z)), west = (int)Math.floor(skin(1, -1, z)) - 1, east = (int)Math.ceil(Math.max(base + 1.5 * GateS3Sea.noise(z + 200, 7, 4, 51), g + 4.6));
         boolean hall = z >= -1 && z <= 9;
         for (int x = west; x <= east; x++) {
            double edge = Math.min(1, (east - x + 1) / 3.5), n = GateS3Sea.noise(x + 200, z + 200, 5, 53);
            int high = (int)Math.round((hall && x < g - 1 ? 11 : 8) + 4 * n - 3 * (1 - edge));
            for (int y = bed; y < bed + high; y++) {
               boolean way = Math.abs(x - g) <= 2.9 && y < bed + (Math.abs(x - g) > 1.9 ? 4 : 5) || hall && x >= -38 && x <= -28 && y < bed + (x == -38 || x == -28 || z == -1 || z == 9 ? 6 : 8);
               boolean window = x < g && Math.floorMod(z, 8) < 2 && y >= bed + 1 + (step(z) ? 1 : 0) && y <= bed + 3;
               if (!way && !window) {
                  c.set(x, y, z, rock(x, y, z));
               } else if (step(z) && y == bed && Math.abs(x - g) <= 2.9) {
                  c.set(x, y, z, stair(Blocks.TUFF_STAIRS));
               } else {
                  c.air(x, y, z);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what is not seen

   /** A coral head in blocks: a knoll with a stem. Its arms are carved, and come out of it. Dead coral and clay, for living coral dies without water. */
   private static void head(FloorCanvas c, int a, int x, int z, double size, int i) {
      Block own = i % 3 == 0 ? Blocks.ORANGE_TERRACOTTA : i % 3 == 1 ? Blocks.PINK_TERRACOTTA : Blocks.WAXED_OXIDIZED_COPPER, dead = i % 3 == 0 ? Blocks.DEAD_FIRE_CORAL_BLOCK : i % 3 == 1 ? Blocks.DEAD_BUBBLE_CORAL_BLOCK : Blocks.DEAD_TUBE_CORAL_BLOCK;
      double wide = 0.7 + size * 0.24;
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            double d = Math.hypot(dx, dz) + 0.5 * hash(x + dx, i, z + dz) - 0.25;
            int high = dx == 0 && dz == 0 ? (int)Math.round(size * 0.8) : (int)Math.floor((1 - d / wide) * size * 0.75 + 0.8);
            if (d > wide || step(z + dz)) {
               continue;
            }
            int y = ground(a, x + dx, z + dz);
            for (int h = 0; h < high; h++) {
               c.put(x + dx, y + h, z + dz, hash(x + dx, y + h, z + dz) < (h == 0 ? 0.25 : 0.62) ? own : dead);
            }
         }
      }
   }

   /** The mooring posts of the first terrace: x, z, how high. */
   static List<int[]> stakes(int arrangement) {
      List<int[]> all = new ArrayList<>();
      for (int i = 0; i < 14; i++) {
         double z = 66 + 16 * hash(i, 1, 41), x = GateS3Sea.middle(arrangement, z) + (i % 2 == 0 ? 1 : -1) * (8 + 12 * hash(i, 2, 41));
         all.add(new int[]{(int)Math.round(x), (int)Math.round(z), 2 + (int)Math.round(3.4 * hash(i, 3, 41))});
      }
      return all;
   }

   /** Small dead coral on the bed, more of it where the reef is. */
   private static void growth(FloorCanvas c, int a) {
      Block[] kinds = {Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.DEAD_FIRE_CORAL, Blocks.DEAD_TUBE_CORAL, Blocks.DEAD_HORN_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL, Blocks.DEAD_FIRE_CORAL_FAN};
      for (int z = 83; z >= -103; z--) {
         if (step(z)) {
            continue;
         }
         int zone = GateS3Sea.terrace(z), bed = (int)Math.round(GateS3Sea.bed(z));
         double much = zone == (a == 0 ? 3 : 1) ? 0.09 : zone == 0 ? 0.015 : 0.035;
         for (int x = (int)Math.ceil(skin(a, -1, z)) + 1; x < skin(a, 1, z) - 1; x++) {
            double d = zone < 0 ? Math.hypot(x, z + 78) - 20 : Math.abs(x - GateS3Sea.middle(a, z)) - 7;
            int y = ground(a, x, z);
            if (d > 0 && hash(x, 77, z) < much && c.empty(x, y, z) && !c.empty(x, y - 1, z) && (y > bed || zone >= 0 || z < -52)) {
               c.set(x, y, z, kinds[(int)(hash(z, 78, x) * 5.99)].defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
            }
         }
      }
   }

   // ---------------------------------------------------------------- arrangement 1: the same ship, standing on her bow

   /** Where she stands, how she is turned, rolled and pitched (degrees), how large. Her masts are carved with the same numbers. */
   static final double[] SHE = {24, 21, -29.5, 24, 7, -82, 1.18};

   /** A place as she knows it: across, up from her waterline, toward her bow. */
   private static double[] aboard(double x, double y, double z) {
      double a = Math.toRadians(SHE[4]), b = Math.toRadians(SHE[5]), c = Math.toRadians(SHE[3]), dx = (x - SHE[0]) / SHE[6], dy = (y - SHE[1]) / SHE[6], dz = (z - SHE[2]) / SHE[6];
      double flat = dx * Math.cos(c) - dz * Math.sin(c), far = dx * Math.sin(c) + dz * Math.cos(c), up = dy * Math.cos(b) + far * Math.sin(b);
      return new double[]{flat * Math.cos(a) + up * Math.sin(a), -flat * Math.sin(a) + up * Math.cos(a), -dy * Math.sin(b) + far * Math.cos(b)};
   }

   /** Half her width at this height and length, or less than nothing outside of her. */
   private static double width(double y, double z) {
      double t = z / 21;
      if (Math.abs(t) > 1.04) {
         return -1;
      }
      double k = 6.6 * Math.sqrt(Math.max(.02, 1 - Math.pow(Math.max(0, t), 2.6))) * (t < -.8 ? .92 : 1), sheer = 2.4 * t * t, top = 4.6 + sheer + (t < -.5 ? 4 : 0);
      double[][] p = {{-7 + 1.6 * t * t, 0}, {-4 + sheer * .6, k * .8}, {2 + sheer, k}, {top, k * .94}};
      for (int i = 0; i < 3; i++) {
         if (y >= p[i][0] && y <= p[i + 1][0]) {
            return p[i][1] + (p[i + 1][1] - p[i][1]) * (y - p[i][0]) / (p[i + 1][0] - p[i][0]);
         }
      }
      return -1;
   }

   private static boolean hull(double x, double y, double z) {
      double[] p = aboard(x, y, z);
      return Math.abs(p[0]) <= width(p[1], p[2]);
   }

   private static final double[] FRONT = new double[24];

   static {
      for (int i = 0; i < FRONT.length; i++) {
         FRONT[i] = 999;
         for (int x = 10; x < 34 && FRONT[i] > 100; x++) {
            if (hull(x, 14.5, -42 + i)) {
               FRONT[i] = x - 0.5;
            }
         }
      }
   }

   /** Where her planks begin as one comes from the road, or 999 where she is not. */
   static double front(int arrangement, double z) {
      int i = (int)Math.round(z) + 42;
      return arrangement == 0 || i < 0 || i >= FRONT.length ? 999 : FRONT[i];
   }

   private static void standing(FloorCanvas c) {
      for (int y = 13; y <= 48; y++) {
         for (int x = 12; x <= 34; x++) {
            for (int z = -44; z <= -20; z++) {
               if (y < GateS3Sea.bed(z) || !hull(x, y, z)) {
                  continue;
               }
               boolean skin = !hull(x + 1, y, z) || !hull(x - 1, y, z) || !hull(x, y + 1, z) || !hull(x, y - 1, z) || !hull(x, y, z + 1) || !hull(x, y, z - 1);
               if (!skin) {
                  // nobody can get into her
                  if (y < 24) {
                     c.set(x, y, z, Sculpt.WALL);
                  }
                  continue;
               }
               double[] p = aboard(x, y, z);
               double sheer = 2.4 * p[2] * p[2] / 441;
               boolean deck = p[1] > 3.6 + sheer, rib = Math.floorMod((int)Math.round(p[2] * SHE[6]), 5) == 0, port = !deck && p[1] > 0.4 && p[1] < 1.7 && Math.floorMod((int)Math.round(p[2] * SHE[6]), 6) == 2 && y > 15;
               boolean hole = p[0] > 0 && p[1] < -3.6 && Math.abs(p[2]) < 3.6 + 1.6 * hash(x, y, z) || GateS3Sea.noise(x + y + 200, z + y + 200, 3.2, 47) > 0.87 && y > 17;
               Block plank = hash(x, y, z) < 0.06 ? Blocks.WAXED_WEATHERED_COPPER : deck ? Blocks.SPRUCE_PLANKS : Math.abs(p[1] - 2.4) < 0.5 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.DARK_OAK_PLANKS;
               if (port || hole && !rib) {
                  // dark within
                  c.set(x, y, z, Blocks.BLACK_CONCRETE);
               } else {
                  c.set(x, y, z, rib ? Blocks.STRIPPED_DARK_OAK_LOG : plank);
               }
            }
         }
      }
   }

   private static void backstop(FloorCanvas c, int a) {
      for (int side = -1; side <= 1; side += 2) {
         int last = Integer.MIN_VALUE;
         for (int z = 96; z >= -118; z--) {
            double e = skin(a, side, z) + side * 3.6;
            int x = (int)Math.round(e), bed = (int)Math.round(GateS3Sea.bed(z));
            int from = last == Integer.MIN_VALUE ? x : last;
            for (int q = Math.min(x, from); q <= Math.max(x, from); q++) {
               for (int y = bed; y < bed + 11; y++) {
                  if (c.empty(q, y, z)) {
                     c.set(q, y, z, Sculpt.WALL);
                  }
               }
            }
            last = x;
         }
      }
   }

   private static void lights(FloorCanvas c, int a) {
      for (int z = 96; z >= -114; z -= 6) {
         int bed = (int)Math.round(GateS3Sea.bed(z));
         double m = GateS3Sea.middle(a, z);
         int west = (int)Math.ceil(skin(a, -1, z)) + 1, east = (int)Math.floor(skin(a, 1, z)) - 1;
         for (int x = (int)Math.round(m) - 36; x <= m + 36; x += 6) {
            if (x > west && x < east) {
               light(c, x, bed + 4, z);
               if (z < -54) {
                  light(c, x, bed + 10, z);
               }
            }
         }
         if (z <= 33 && z >= -23) {
            light(c, a == 0 ? -28 : (int)Math.round(GateS3Sea.gallery(z)), bed + 3, z);
         }
      }
      for (int x = -42; x <= 42; x += 6) {
         for (int z = 100; z <= 112; z += 6) {
            light(c, x, 70, z);
         }
      }
      for (int p = 0; p < GateS3Sea.PARTS; p++) {
         light(c, 0, GateS3Sea.UP[p] + 1, GateS3Sea.AT[p]);
      }
      light(c, 0, 1, -66 - 2);
      light(c, GUEST[a][0], GUEST[a][1] + 3, GUEST[a][2]);
   }

   private static void light(FloorCanvas c, int x, int y, int z) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, Sculpt.UNSEEN);
      }
   }

   /** Blocks nobody may take away: the lee of the mooring stones, the Shot's foot, the drowned gate. */
   static boolean kept(BlockPos p) {
      if (p.getY() < 0 && p.getY() >= -1 && p.getZ() <= -52 && p.getZ() >= -106) {
         return true;
      }
      for (int[] s : STONES) {
         if (Math.abs(p.getX() - s[0]) <= 1 && Math.abs(p.getZ() - s[1]) <= 1 && p.getY() < 3) {
            return true;
         }
      }
      return p.getZ() <= -105 || Math.abs(p.getX()) <= 1 && Math.abs(p.getZ() + 66) <= 1 && p.getY() < 3;
   }
}
