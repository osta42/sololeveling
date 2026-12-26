package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * The small worlds of gate s5 (docs/gates/s5-orrery.md, section 4), block by block. Each is a globe cut flat: its land lies on
 * the cut, its crust hangs below. A world slides along its orbit and never turns, so its blocks stay square to the grid: what
 * is written here once is drawn ({@code client.GateS5Sail}), stood on ({@link GateS5Path}) and walked by its creatures.
 *
 * <p>Places are counted from a world's middle; y 0 is where feet stand, so its ground is at y -1. Blocks are kept as names, and
 * nothing here knows the game: the concept picture (tools/GateConceptS5.java) is made from this same file.
 */
public final class GateS5Worlds {
   public static final int REEF = 0, ORCHARD = 1, EMBER = 2, RIME = 3, COMET = 4;
   /** The highest layer with a body: what stands higher is seen and not felt. */
   public static final int BODY = 4;
   private static final Set<String> AIRY = Set.of("wheat", "lantern", "poppy", "cornflower", "oxeye_daisy", "short_grass", "fern", "tube_coral_fan", "fire_coral", "horn_coral", "bubble_coral_fan", "amethyst_cluster", "torch", "soul_lantern", "red_mushroom");
   private static final World[] ALL = {new World(10), new World(12), new World(10), new World(8), new World(4)};

   static {
      reef(ALL[REEF]);
      orchard(ALL[ORCHARD]);
      ember(ALL[EMBER]);
      rime(ALL[RIME]);
      comet(ALL[COMET]);
   }

   private GateS5Worlds() {
   }

   public static World of(int world) {
      return ALL[world];
   }

   public static int count() {
      return ALL.length;
   }

   /** One world's blocks. */
   public static final class World {
      /** Its half width in blocks: its land is {@code 2 r + 1} across. */
      public final int r;
      private final Map<Integer, String> blocks = new HashMap<>();
      private final byte[] bodies;
      private final int wide;

      private World(int r) {
         this.r = r;
         this.wide = 2 * r + 1;
         this.bodies = new byte[this.wide * this.wide * (BODY + 2)];
      }

      private static int key(int x, int y, int z) {
         return x + 64 << 16 | y + 64 << 8 | z + 64;
      }

      void set(int x, int y, int z, String block) {
         if (block == null) {
            this.blocks.remove(key(x, y, z));
         } else {
            this.blocks.put(key(x, y, z), block);
         }
         if (Math.abs(x) <= this.r && Math.abs(z) <= this.r && y >= -1 && y <= BODY) {
            String bare = block == null ? null : block.contains("[") ? block.substring(0, block.indexOf('[')) : block;
            this.bodies[this.at(x, y, z)] = (byte)(bare == null || AIRY.contains(bare) ? 0 : bare.endsWith("_slab") && !block.contains("type=top") ? 1 : 2);
         }
      }

      private void put(int x, int y, int z, String block) {
         if (this.get(x, y, z) == null) {
            this.set(x, y, z, block);
         }
      }

      private int at(int x, int y, int z) {
         return ((y + 1) * this.wide + z + this.r) * this.wide + x + this.r;
      }

      /** The block's name here without {@code minecraft:}, or null. */
      public String get(int x, int y, int z) {
         return this.blocks.get(key(x, y, z));
      }

      /** Its body: 0 none, 1 the lower half, 2 whole. */
      public int body(int x, int y, int z) {
         return Math.abs(x) > this.r || Math.abs(z) > this.r || y < -1 || y > BODY ? 0 : this.bodies[this.at(x, y, z)];
      }

      /** Where feet stand on this column, coming from above; -9 past the edge. */
      public double top(int x, int z) {
         for (int y = BODY; y >= -1; y--) {
            int body = this.body(x, y, z);
            if (body > 0) {
               return y + body * 0.5;
            }
         }
         return -9.0;
      }

      public interface Each {
         void at(int x, int y, int z, String block);
      }

      /** Every block, always in the same order. */
      public void each(Each each) {
         this.blocks.keySet().stream().sorted().forEach(k -> each.at((k >> 16) - 64, (k >> 8 & 255) - 64, (k & 255) - 64, this.blocks.get(k)));
      }

      public int size() {
         return this.blocks.size();
      }
   }

   // ---------------------------------------------------------------- what they are made of

   private interface Stuff {
      String at(int x, int y, int z, double noise);
   }

   static double hash(int x, int y, int z) {
      int h = x * 374761393 + y * 668265263 + z * 1274126177;
      h = (h ^ h >>> 13) * 1274126177;
      return ((h ^ h >>> 16) & 0xFFFFFF) / (double)0x1000000;
   }

   static double soft(double x, double z, double size, int seed) {
      x /= size;
      z /= size;
      int i = (int)Math.floor(x), j = (int)Math.floor(z);
      double u = x - i, w = z - j;
      u = u * u * (3 - 2 * u);
      w = w * w * (3 - 2 * w);
      return (hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u) * (1 - w) + (hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u) * w;
   }

   /** The half globe under a world's land, and the land's own lowest layer. */
   private static void globe(World w, int seed, Stuff ground, Stuff crust) {
      double r = w.r + 0.35;
      for (int x = -w.r; x <= w.r; x++) {
         for (int z = -w.r; z <= w.r; z++) {
            double d = Math.hypot(x, z);
            if (d > r) {
               continue;
            }
            w.set(x, -1, z, ground.at(x, -1, z, soft(x, z, 3.5, seed)));
            int deep = (int)Math.round(Math.sqrt(r * r - d * d) * 0.92 + 0.8 * (soft(x, z, 2.5, seed + 1) - 0.5));
            for (int y = -2; y >= -deep; y--) {
               w.set(x, y, z, crust.at(x, y, z, soft(x + y * 0.7, z - y * 0.7, 3.0, seed + 2)));
            }
         }
      }
   }

   private static void reef(World w) {
      globe(w, 11, (x, y, z, n) -> n > 0.66 ? "prismarine" : n < 0.24 ? "dead_brain_coral_block" : "solo_leveling:still_sand",
         (x, y, z, n) -> y > -3 ? "sandstone" : y == -5 ? "dark_prismarine" : n > 0.72 ? "sea_lantern" : n > 0.45 ? "prismarine_bricks" : "prismarine");
      // a hill of coral one can run up, blue at its foot and pink on top
      for (int x = -8; x <= 0; x++) {
         for (int z = -8; z <= 0; z++) {
            double d = Math.hypot(x + 4, (z + 4) * 1.1), h = 3.7 - d * 0.95 + 0.5 * soft(x, z, 1.6, 5);
            for (int y = 0; y < h && y < 4; y++) {
               if (w.get(x, -1, z) != null) {
                  w.set(x, y, z, y == 0 ? "tube_coral_block" : hash(x, y, z) > 0.45 ? "brain_coral_block" : "bubble_coral_block");
               }
            }
         }
      }
      // an arch of red coral over the south, a stand of yellow in the east
      int[][] arch = {{1, 0, 6}, {1, 1, 6}, {1, 2, 6}, {2, 3, 6}, {3, 4, 6}, {4, 4, 6}, {5, 4, 5}, {6, 3, 5}, {7, 2, 4}, {7, 1, 4}, {7, 0, 4}, {1, 0, 7}, {7, 0, 5}, {2, 2, 6}, {6, 2, 5}};
      for (int[] a : arch) {
         w.set(a[0], a[1], a[2], "fire_coral_block");
      }
      int[][] horns = {{5, -4, 4}, {6, -4, 3}, {5, -5, 2}, {7, -2, 2}, {4, -4, 1}, {6, -3, 1}, {-6, 5, 3}, {-7, 4, 2}, {-6, 6, 1}, {-5, 5, 1}};
      for (int[] h : horns) {
         for (int y = 0; y < h[2]; y++) {
            w.set(h[0], y, h[1], "horn_coral_block");
         }
      }
      w.set(5, 4, -4, "sea_lantern");
      w.set(-6, 3, 5, "sea_lantern");
      for (int x = -w.r; x <= w.r; x++) {
         for (int z = -w.r; z <= w.r; z++) {
            double h = hash(x, 77, z);
            double top = w.top(x, z);
            if (h > 0.86 && top >= 0 && top < 4 && top == Math.rint(top)) {
               w.put(x, (int)top, z, h > 0.96 ? "fire_coral[waterlogged=false]" : h > 0.92 ? "tube_coral_fan[waterlogged=false]" : h > 0.89 ? "horn_coral[waterlogged=false]" : "bubble_coral_fan[waterlogged=false]");
            }
         }
      }
   }

   private static void orchard(World w) {
      globe(w, 23, (x, y, z, n) -> Math.abs(z - 2 - Math.round(1.4 * Math.sin(x * 0.4))) < 1 && x < 9 ? "dirt_path" : n > 0.75 ? "moss_block" : "grass_block",
         (x, y, z, n) -> y > -4 ? n > 0.6 ? "rooted_dirt" : "dirt" : y > -6 ? n > 0.5 ? "coarse_dirt" : "stone" : n > 0.7 ? "mossy_cobblestone" : n < 0.2 ? "copper_ore" : "stone");
      // the cottage: open to the south and the east
      for (int x = -9; x <= -4; x++) {
         for (int z = -8; z <= -3; z++) {
            boolean corner = (x == -9 || x == -4) && (z == -8 || z == -3), wall = x == -9 || x == -4 || z == -8 || z == -3;
            if (w.get(x, -1, z) == null) {
               continue;
            }
            w.set(x, -1, z, "oak_planks");
            boolean door = z == -3 && (x == -7 || x == -6) || x == -4 && (z == -6 || z == -5);
            for (int y = 0; y <= 2 && wall; y++) {
               if (!door || y == 2) {
                  w.set(x, y, z, corner ? "stripped_oak_log" : y == 0 ? "cobblestone" : y == 2 ? "stripped_oak_log[axis=" + (z == -8 || z == -3 ? "x" : "z") + "]" : "white_terracotta");
               }
            }
         }
      }
      for (int k = 0; k < 4; k++) {
         for (int x = -10; x <= -3; x++) {
            w.set(x, 3 + k, -9 + k, "dark_oak_stairs[facing=south]");
            w.set(x, 3 + k, -2 - k, "dark_oak_stairs[facing=north]");
            if (k > 0 && (x == -9 || x == -4)) {
               for (int z = -9 + k; z <= -2 - k; z++) {
                  w.put(x, 2 + k, z, "white_terracotta");
               }
            }
         }
      }
      w.set(-7, 2, -6, "lantern[hanging=true]");
      // the old apple tree
      for (int y = 0; y < 6; y++) {
         w.set(5, y, -6, "oak_log");
      }
      w.set(6, 0, -6, "oak_wood");
      w.set(5, 0, -5, "oak_wood");
      w.set(4, 3, -6, "oak_log[axis=x]");
      w.set(3, 4, -6, "oak_log[axis=x]");
      w.set(5, 4, -4, "oak_log[axis=z]");
      for (int x = 0; x <= 10; x++) {
         for (int y = 4; y <= 7; y++) {
            for (int z = -11; z <= -1; z++) {
               double d = Math.pow((x - 5) / 4.4, 2) + Math.pow((y - 5.0) / 2.6, 2) + Math.pow((z + 6) / 4.2, 2);
               if (d < 0.78 + 0.35 * hash(x, y, z)) {
                  w.put(x, y, z, hash(x, y + 9, z) > 0.8 ? "flowering_azalea_leaves[persistent=true]" : "azalea_leaves[persistent=true]");
               }
            }
         }
      }
      // corn behind a wall, hay, pumpkins
      for (int x = 3; x <= 9; x++) {
         for (int z = 4; z <= 9; z++) {
            if (w.get(x, -1, z) != null && Math.hypot(x, z) < 11.4) {
               w.set(x, -1, z, "farmland[moisture=7]");
               w.set(x, 0, z, "wheat[age=" + (hash(x, 3, z) > 0.3 ? 7 : 6) + "]");
            }
         }
      }
      for (int[] h : new int[][]{{-5, 0, 7}, {-4, 0, 7}, {-5, 0, 8}, {-4, 0, 8}, {-6, 0, 7}, {-5, 1, 7}, {-5, 1, 8}}) {
         w.set(h[0], h[1], h[2], "hay_block[axis=" + (h[0] % 2 == 0 ? "x" : "z") + "]");
      }
      for (int a = 0; a < 46; a++) {
         double t = Math.PI * 2 * a / 60 + 2.0;
         int x = (int)Math.round(Math.cos(t) * 11), z = (int)Math.round(Math.sin(t) * 11);
         if (w.get(x, -1, z) != null && a % 13 > 2) {
            w.put(x, 0, z, a % 5 == 0 ? "mossy_cobblestone" : "cobblestone");
         }
      }
      w.set(-1, 0, 6, "pumpkin");
      w.set(1, 0, -9, "jack_o_lantern[facing=south]");
      w.set(-8, 0, 2, "pumpkin");
      for (int x = -w.r; x <= w.r; x++) {
         for (int z = -w.r; z <= w.r; z++) {
            double h = hash(x, 91, z);
            String on = w.get(x, -1, z);
            if (h > 0.8 && on != null && (on.startsWith("grass") || on.startsWith("moss"))) {
               w.put(x, 0, z, h > 0.97 ? "poppy" : h > 0.94 ? "oxeye_daisy" : h > 0.92 ? "cornflower" : "short_grass");
            }
         }
      }
   }

   private static void ember(World w) {
      globe(w, 37, (x, y, z, n) -> Math.abs(n - 0.5) < 0.045 ? "magma_block" : n > 0.62 ? "smooth_basalt" : n < 0.3 ? "gilded_blackstone" : "blackstone",
         (x, y, z, n) -> y == -4 || n > 0.8 ? "magma_block" : n < 0.12 ? "shroomlight" : y > -4 ? "blackstone" : n > 0.5 ? "smooth_basalt" : "netherrack");
      for (int x = -w.r; x <= w.r; x++) {
         for (int z = -w.r; z <= w.r; z++) {
            String on = w.get(x, -1, z);
            if ("gilded_blackstone".equals(on) && hash(x, 4, z) > 0.12) {
               w.set(x, -1, z, "blackstone");
            }
         }
      }
      // the mountain: its slope can be run up, its mouth is lit
      for (int x = -9; x <= 3; x++) {
         for (int z = -9; z <= 3; z++) {
            double d = Math.hypot(x + 3, z + 3), h = 6.4 - d * 1.0 + 0.4 * (soft(x, z, 1.7, 8) - 0.5);
            if (w.get(x, -1, z) == null || h <= 0) {
               continue;
            }
            for (int y = 0; y < Math.min(5, h); y++) {
               w.set(x, y, z, hash(x, y, z) > 0.93 ? "magma_block" : y > 2 ? "smooth_basalt" : hash(x, y + 3, z) > 0.5 ? "blackstone" : "basalt");
            }
            if (d < 1.5) {
               w.set(x, 4, z, null);
               w.set(x, 3, z, "shroomlight");
            }
         }
      }
      int[][] columns = {{6, 1, 4}, {7, 1, 3}, {6, 2, 2}, {7, 2, 1}, {6, 0, 1}, {3, 6, 3}, {4, 6, 4}, {4, 7, 2}, {3, 7, 1}, {5, 6, 1}, {-6, 6, 2}, {-6, 7, 1}, {-5, 6, 1}, {7, -5, 2}, {6, -6, 1}};
      for (int[] c : columns) {
         for (int y = 0; y < c[2]; y++) {
            w.set(c[0], y, c[1], "polished_basalt");
         }
      }
   }

   private static void rime(World w) {
      globe(w, 53, (x, y, z, n) -> Math.hypot(x, z) < 3.1 ? "blue_ice" : n > 0.7 ? "packed_ice" : n < 0.2 ? "calcite" : "snow_block",
         (x, y, z, n) -> y > -3 ? "calcite" : n > 0.66 ? "blue_ice" : n > 0.4 ? "packed_ice" : "diorite");
      // five stones of a ring that had seven
      int[][] stones = {{0, -6, 4}, {5, -4, 3}, {6, 1, 4}, {-5, -3, 4}, {-6, 2, 2}};
      for (int[] s : stones) {
         for (int y = 0; y < s[2]; y++) {
            w.set(s[0], y, s[1], y == s[2] - 1 ? "snow_block" : y == 1 ? "chiseled_quartz_block" : "calcite");
            if (y < s[2] - 1) {
               w.set(s[0] + (s[1] < -3 ? 1 : 0), y, s[1] + (s[1] < -3 ? 0 : 1), "calcite");
            }
         }
      }
      w.set(-2, 0, 6, "calcite");
      w.set(-1, 0, 6, "calcite");
      w.set(0, 0, 6, "snow_block");
      for (int x = -w.r; x <= w.r; x++) {
         for (int z = -w.r; z <= w.r; z++) {
            if (w.get(x, -1, z) != null && Math.hypot(x, z) > 6.6 && hash(x, 8, z) > 0.55) {
               w.put(x, 0, z, "snow[layers=" + (1 + (int)(hash(x, 9, z) * 2)) + "]");
            }
         }
      }
      w.each((x, y, z, block) -> {
         if (block.startsWith("snow[") && y == 0) {
            w.bodies[w.at(x, y, z)] = 0;
         }
      });
   }

   private static void comet(World w) {
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            double d = Math.hypot(x, z);
            if (d > 4.3) {
               continue;
            }
            int deep = (int)Math.round(1.4 + 1.6 * Math.sqrt(Math.max(0, 1 - d * d / 19)) + soft(x, z, 1.5, 3));
            for (int y = -1; y >= -deep; y--) {
               w.set(x, y, z, hash(x, y, z) > 0.75 ? "blue_ice" : y < -2 && hash(z, y, x) > 0.7 ? "sea_lantern" : "packed_ice");
            }
         }
      }
      w.set(-3, 0, -2, "packed_ice");
      w.set(-3, 1, -2, "blue_ice");
      w.set(3, 0, -2, "blue_ice");
      w.set(-2, 0, 3, "packed_ice");
      w.set(3, 0, 2, "amethyst_cluster");
   }
}
