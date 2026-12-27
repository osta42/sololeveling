package com.sololeveling;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The Chained Falls, block by block (docs/gates/d2-chained-falls.md, section 3): a gorge without its river, its three steps, and what the river left. */
final class GateD2Place {
   static final int SIDE = 46, LOW = -7, HIGH = 66, NORTH = -56, SOUTH = 58;
   /** The culvert's row; the wheel's middle, x without its side. */
   static final int CULVERT = 24;
   static final double[] WHEEL = {24.4, 5.2, 19.5};
   private static final int WX = SIDE * 2 + 1, WY = HIGH - LOW + 1, WZ = SOUTH - NORTH + 1;
   private final FloorCanvas c;
   private final int arr, side;
   private final boolean[] rock = new boolean[WX * WY * WZ];

   private GateD2Place(FloorCanvas c, int arr) {
      this.c = c;
      this.arr = arr;
      this.side = GateD2Falls.side(arr);
   }

   static void build(FloorCanvas c, int arrangement) {
      GateD2Place p = new GateD2Place(c, arrangement);
      p.rocks();
      p.stairs();
      p.masonry();
      p.culvert();
      p.scatter();
      p.green();
      if (arrangement == 0) {
         p.barge();
      } else {
         p.mill();
      }
      p.bollards();
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   private static double noise(int a, int b, int seed) {
      return Sculpt.blob(a + 400, b + 400, seed);
   }

   // ---------------------------------------------------------------- the gorge

   /** How high the land lies above the gorge. */
   private double land(int x, int z) {
      double n = 5.0 * (noise(x / 2, z / 2, 11) - 0.5);
      if (z < GateD2Falls.CLIFF) {
         double bank = Math.abs(x) - GateD2Falls.HALF;
         return bank < 0 ? GateD2Falls.LIP - 2 : GateD2Falls.LIP + Math.min(6.0, 1.0 + bank * 0.6) + n * 0.4;
      }
      double h = 52.0 - 24.0 * GateD2Falls.smooth((z + 20) / 62.0);
      return z > GateD2Falls.GATES ? Math.max(5.0, h - (z - GateD2Falls.GATES) * 1.1) + n : h + n;
   }

   private boolean stone(int x, int y, int z) {
      if (y >= this.land(x, z)) {
         return false;
      }
      double way = Math.abs(x);
      if (z > GateD2Falls.GATES) {
         // the river's bed goes on
         return way > 9.6 + (z - GateD2Falls.GATES) * 0.55 + Math.max(0, y) * 0.5 || y < -1;
      }
      if (y < GateD2Falls.ground(this.arr, x, z)) {
         return true;
      }
      double foot = y < 13 ? 0.0 : 1.0, shelf = Math.floorMod(y + (int)(3 * noise(z, x > 0 ? 40 : 0, 2)), 11) < 2 && y > 14 ? -1.6 : 0.0;
      double wall = GateD2Falls.wide(z) + Math.max(0, y) * 0.085 + 5.0 * (noise(z + (x > 0 ? 90 : 0), y, 3) - 0.5) * (0.35 + 0.65 * foot) + shelf;
      if (z > 30) {
         wall = Math.max(wall, 9.6 + (y > 15 ? (y - 15) * 0.4 : 0.0));
      }
      if (way > wall) {
         return true;
      }
      double back = GateD2Falls.CLIFF + (way < 14 ? 0.8 * (noise(x, y / 2, 7) - 0.5) : (way - 14) * 0.35 + 3.0 * (noise(x, y, 7) - 0.5));
      return z < back;
   }

   private boolean is(int x, int y, int z) {
      if (x < -SIDE || x > SIDE || y < LOW || z < NORTH || z > SOUTH) {
         return true;
      }
      return y <= HIGH && this.rock[((x + SIDE) * WY + y - LOW) * WZ + z - NORTH];
   }

   private void rocks() {
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int y = LOW; y <= HIGH; y++) {
            for (int z = NORTH; z <= SOUTH; z++) {
               this.rock[((x + SIDE) * WY + y - LOW) * WZ + z - NORTH] = this.stone(x, y, z);
            }
         }
      }
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int y = LOW; y <= HIGH; y++) {
            for (int z = NORTH; z <= SOUTH; z++) {
               if (!this.is(x, y, z)) {
                  continue;
               }
               boolean top = !this.is(x, y + 1, z);
               if (top || !this.is(x, y - 1, z) || !this.is(x + 1, y, z) || !this.is(x - 1, y, z) || !this.is(x, y, z + 1) || !this.is(x, y, z - 1)) {
                  this.c.set(x, y, z, this.look(x, y, z, top));
               }
               if (top && this.floor(x, y, z) && y - 1 >= LOW) {
                  this.c.put(x, y - 1, z, Blocks.TUFF);
               }
            }
         }
      }
   }

   private boolean floor(int x, int y, int z) {
      return z <= GateD2Falls.GATES && z > GateD2Falls.CLIFF && y == GateD2Falls.ground(this.arr, x, z) - 1 && Math.abs(x) < GateD2Falls.wide(z) + 3;
   }

   private Block look(int x, int y, int z, boolean top) {
      double h = hash(x, y, z);
      if (this.floor(x, y, z)) {
         return this.bed(x, y, z, h);
      }
      if (top && (y > 16 || z > GateD2Falls.GATES)) {
         if (z < GateD2Falls.CLIFF && Math.abs(x) < GateD2Falls.HALF) {
            return h > 0.5 ? Blocks.TUFF : Blocks.COBBLESTONE;
         }
         return z > GateD2Falls.GATES && y < 1 ? h > 0.6 ? Blocks.MOSS_BLOCK : h > 0.3 ? Blocks.PACKED_MUD : Blocks.STONE : y > this.land(x, z) - 2 ? Blocks.GRASS_BLOCK : h > 0.35 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_COBBLESTONE;
      }
      if (z <= GateD2Falls.CLIFF + 2 && Math.abs(x) < 15.5) {
         // where the river ran down: worn, dark and streaked
         double streak = noise(x * 2, y / 6, 13);
         return streak > 0.68 ? Blocks.MOSS_BLOCK : streak > 0.56 ? Blocks.MOSSY_COBBLESTONE : streak > 0.44 ? Blocks.DARK_PRISMARINE : streak > 0.34 ? Blocks.CALCITE : h > 0.4 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE;
      }
      // rust has run down the walls from where the chains go in
      for (double[] chain : GateD2Falls.CHAINS) {
         double under = chain[1] + 5 - y;
         if (under > -1 && under < 13 && Math.abs(z - chain[0]) < 2.4 - under * 0.13 && h > under * 0.05) {
            return h > 0.7 ? Blocks.WAXED_EXPOSED_CUT_COPPER : h > 0.3 ? Blocks.GRANITE : Blocks.PACKED_MUD;
         }
      }
      double damp = noise(z + (x > 0 ? 200 : 0), y, 5), line = y + 2.0 * noise(z, x > 0 ? 9 : 90, 17);
      if (y < 1) {
         return h > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF;
      }
      if (line > 11.0 && line < 13.0) {
         // here the river stood for a very long time
         return h > 0.4 ? Blocks.CALCITE : Blocks.DIORITE;
      }
      if (line < 11.0) {
         return damp > 0.6 ? Blocks.MOSSY_COBBLESTONE : h > 0.6 ? Blocks.DEEPSLATE : h > 0.15 ? Blocks.COBBLED_DEEPSLATE : Blocks.DARK_PRISMARINE;
      }
      if (damp > 0.66) {
         return h > 0.4 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_COBBLESTONE;
      }
      return switch (Math.floorMod((int)Math.floor(line * 0.45), 5)) {
         case 0 -> h > 0.2 ? Blocks.STONE : Blocks.ANDESITE;
         case 1 -> h > 0.25 ? Blocks.TUFF : Blocks.STONE;
         case 2 -> h > 0.3 ? Blocks.ANDESITE : Blocks.TUFF;
         case 3 -> h > 0.25 ? Blocks.STONE : Blocks.COBBLESTONE;
         default -> h > 0.2 ? Blocks.DEEPSLATE : Blocks.TUFF;
      };
   }

   /** What the river ran over: pebbles and mud, then old paving, then stone worn smooth. */
   private Block bed(int x, int y, int z, double h) {
      int tier = GateD2Falls.tier(this.arr, x, z);
      double n = noise(x, z, 21);
      if (tier == 0) {
         double run = Math.abs(x + 5.0 * Math.sin(z * 0.16 + this.arr * 2)) + 2.5 * (n - 0.5);
         if (run < 3.6) {
            return h > 0.75 ? Blocks.MUD_BRICKS : h > 0.2 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT;
         }
         if (run < 5.2) {
            return h > 0.5 ? Blocks.COBBLESTONE : h > 0.2 ? Blocks.TUFF : Blocks.PACKED_MUD;
         }
         return n > 0.66 ? h > 0.4 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_COBBLESTONE : h > 0.72 ? Blocks.ANDESITE : h > 0.44 ? Blocks.STONE : h > 0.2 ? Blocks.COBBLESTONE : Blocks.TUFF;
      }
      if (tier == 1) {
         return n > 0.68 ? h > 0.5 ? Blocks.MOSS_BLOCK : Blocks.MOSSY_STONE_BRICKS : h > 0.8 ? Blocks.CRACKED_STONE_BRICKS : h > 0.66 ? Blocks.MOSSY_STONE_BRICKS : h > 0.2 ? Blocks.STONE_BRICKS : Blocks.TUFF_BRICKS;
      }
      return n > 0.64 ? h > 0.4 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK : n < 0.36 ? h > 0.4 ? Blocks.DARK_PRISMARINE : Blocks.POLISHED_TUFF : h > 0.7 ? Blocks.SMOOTH_STONE : h > 0.25 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_TUFF;
   }

   // ---------------------------------------------------------------- what was built here

   private void stairs() {
      for (int from = 0; from < 2; from++) {
         int edge = from == 0 ? GateD2Falls.EDGE1 : GateD2Falls.EDGE2;
         for (double[] s : GateD2Falls.stairs(this.arr, from)) {
            int x0 = (int)s[0], half = (int)s[1];
            for (int down = 1; down <= 6; down++) {
               int y = GateD2Falls.TIER[from + 1] - down, z = edge + down;
               for (int x = x0 - half - 1; x <= x0 + half + 1; x++) {
                  boolean cheek = Math.abs(x - x0) > half;
                  for (int below = GateD2Falls.TIER[from] - 1; below < y; below++) {
                     this.c.set(x, below, z, hash(x, below, z) > 0.4 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS);
                  }
                  if (cheek) {
                     this.c.set(x, y, z, Blocks.POLISHED_DEEPSLATE);
                  } else {
                     this.c.set(x, y, z, (hash(x, y, z) > 0.35 ? Blocks.STONE_BRICK_STAIRS : Blocks.MOSSY_STONE_BRICK_STAIRS).defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
                  }
               }
            }
         }
      }
   }

   /** The two weirs: dressed stone with a dark sill, and slots where boards once stood. The piers of the lock. */
   private void masonry() {
      for (int from = 0; from < 2; from++) {
         int low = GateD2Falls.TIER[from], high = GateD2Falls.TIER[from + 1];
         for (int x = -30; x <= 30; x++) {
            int edge = GateD2Falls.edge(this.arr, from, x);
            if (Math.abs(x) > GateD2Falls.wide(edge) + 2) {
               continue;
            }
            int next = Math.min(GateD2Falls.edge(this.arr, from, x - 1), GateD2Falls.edge(this.arr, from, x + 1));
            for (int z = Math.min(edge, next + 1); z <= edge; z++) {
               for (int y = low; y < high; y++) {
                  boolean slot = Math.floorMod(x, 6) == 0;
                  this.c.set(x, y, z, y == high - 1 ? Blocks.POLISHED_DEEPSLATE : slot ? Blocks.DEEPSLATE_TILES : y == low + 2 ? hash(x, y, 1) > 0.4 ? Blocks.CALCITE : Blocks.POLISHED_TUFF
                     : hash(x, y, z) > 0.66 ? Blocks.MOSSY_STONE_BRICKS : hash(x, y, z) > 0.58 ? Blocks.CRACKED_STONE_BRICKS : hash(x, y, z) > 0.2 ? Blocks.STONE_BRICKS : Blocks.TUFF_BRICKS);
               }
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 10; i <= 13; i++) {
            for (int z = 38; z <= 42; z++) {
               for (int y = -1; y <= 15; y++) {
                  if (y == 15 && (i == 10 || z == 38 || z == 42)) {
                     this.c.set(s * i, y, z, Blocks.STONE_BRICK_SLAB);
                     continue;
                  }
                  this.c.set(s * i, y, z, y == 14 || y == 0 ? Blocks.POLISHED_DEEPSLATE : i == 10 && z == 40 ? Blocks.DEEPSLATE_TILES : hash(i * s, y, z) > 0.7 ? Blocks.MOSSY_STONE_BRICKS : hash(i * s, y, z) > 0.1 ? Blocks.STONE_BRICKS : Blocks.TUFF_BRICKS);
               }
            }
         }
      }
      // the gates are carved; nobody gets through or over them
      for (int x = -9; x <= 9; x++) {
         this.c.set(x, -1, 40, Blocks.POLISHED_DEEPSLATE);
         for (int y = 0; y <= 34; y++) {
            this.c.put(x, y, 41, Blocks.BARRIER);
         }
      }
   }

   private void culvert() {
      int s = -this.side;
      for (int i = 23; i <= 34; i++) {
         for (int z = CULVERT - 2; z <= CULVERT + 2; z++) {
            for (int y = -1; y <= 4; y++) {
               int d = Math.abs(z - CULVERT);
               boolean open = i < 33 && (d <= 1 && y >= 0 && y <= 2 || d == 0 && y == 3);
               if (open) {
                  this.c.air(s * i, y, z);
               } else if (i >= 25 && (y >= 0 || d <= 1)) {
                  double h = hash(i, y, z);
                  this.c.set(s * i, y, z, y < 0 ? h > 0.5 ? Blocks.PACKED_MUD : Blocks.MOSSY_COBBLESTONE : i < 27 ? Blocks.POLISHED_TUFF : h > 0.6 ? Blocks.MOSSY_STONE_BRICKS : h > 0.2 ? Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS);
               }
            }
         }
      }
      // a grating with daylight behind it
      for (int z = CULVERT - 1; z <= CULVERT + 1; z++) {
         for (int y = 1; y <= 2; y++) {
            this.c.set(s * 33, y, z, Blocks.IRON_BARS);
            this.c.set(s * 34, y, z, Blocks.SEA_LANTERN);
         }
      }
      this.c.put(s * 29, 0, CULVERT + 1, Blocks.MOSS_CARPET);
      this.c.put(s * 27, 0, CULVERT - 1, Blocks.MOSS_CARPET);
   }

   private boolean free(int x, int z, double by) {
      double most = GateD2Falls.wide(z);
      if (Math.abs(x) > most - 1.5 || Math.hypot(x, z - 34) < 7 || Math.abs(z - CULVERT) < 4 && x * -this.side > 14 || Math.hypot(x, z - 14) < 6) {
         return false;
      }
      for (int from = 0; from < 2; from++) {
         int edge = from == 0 ? GateD2Falls.EDGE1 : GateD2Falls.EDGE2;
         for (double[] s : GateD2Falls.stairs(this.arr, from)) {
            if (Math.abs(x - s[0]) < s[1] + 3 && z > edge - 4 && z < edge + 11) {
               return false;
            }
         }
      }
      for (double[][] tier : GateD2Falls.POSTS[this.arr]) {
         for (double[] post : tier) {
            if (Math.hypot(x - post[0], z - post[1]) < by) {
               return false;
            }
         }
      }
      return true;
   }

   /** What a river leaves: stones along the walls, a tree or two, weed. */
   private void scatter() {
      for (int z = -30; z <= 36; z++) {
         for (int x = -28; x <= 28; x++) {
            double h = hash(x, 70, z), wall = GateD2Falls.wide(z) - Math.abs(x);
            int y = (int)GateD2Falls.ground(this.arr, x, z);
            if (!this.free(x, z, 5) || !this.c.empty(x, y, z)) {
               continue;
            }
            if (wall < 5 && h > 0.93) {
               for (int[] d : new int[][]{{0, 0, 0}, {1, 0, 0}, {0, 0, 1}, {0, 1, 0}}) {
                  if (hash(x + d[0], 71 + d[1], z + d[2]) > (d[1] > 0 ? 0.5 : 0.25)) {
                     this.c.put(x + d[0], y + d[1], z + d[2], hash(x, 72, z) > 0.5 ? Blocks.ANDESITE : hash(x, 73, z) > 0.5 ? Blocks.MOSSY_COBBLESTONE : Blocks.TUFF);
                  }
               }
            } else if (h < 0.05) {
               this.c.set(x, y, z, h < 0.02 ? Blocks.MOSS_CARPET : h < 0.035 ? Blocks.COBBLESTONE_SLAB : Blocks.ANDESITE_SLAB);
            } else if (wall < 7 && h < 0.13 && (this.on(x, y - 1, z, Blocks.MOSS_BLOCK))) {
               this.c.set(x, y, z, h < 0.09 ? Blocks.FERN : Blocks.SHORT_GRASS);
            }
         }
      }
      // two drifted trees
      int s = this.side;
      for (int i = 0; i < 7; i++) {
         this.c.put(-s * 20 + s * i / 3, 0, 30 - i, Blocks.STRIPPED_OAK_LOG.defaultBlockState().getBlock());
         this.c.put(-s * (19 - i), 12, -28 - i / 4, Blocks.STRIPPED_OAK_WOOD);
      }
      this.c.put(-s * 20, 1, 30, Blocks.STRIPPED_OAK_LOG);
   }

   private boolean on(int x, int y, int z, Block block) {
      BlockState state = this.c.exact(x, y, z);
      return state != null && state.is(block);
   }

   // ---------------------------------------------------------------- what grows

   private void green() {
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int z = NORTH; z <= SOUTH; z++) {
            for (int y = 13; y < HIGH; y++) {
               if (!this.is(x, y, z) || this.is(x, y + 1, z)) {
                  continue;
               }
               double h = hash(x, y + 90, z);
               boolean river = z < GateD2Falls.CLIFF && Math.abs(x) < GateD2Falls.HALF;
               if (!river && h > 0.5 && z != 41 && this.c.empty(x, y + 1, z) && (this.on(x, y, z, Blocks.GRASS_BLOCK) || this.on(x, y, z, Blocks.MOSS_BLOCK))) {
                  this.c.set(x, y + 1, z, h > 0.95 ? Blocks.OXEYE_DAISY : h > 0.8 ? Blocks.FERN : Blocks.SHORT_GRASS);
               }
            }
         }
      }
      for (int s = -1; s <= 1; s += 2) {
         for (int z = -36; z <= 36; z++) {
            for (int y = 16; y < 50; y++) {
               // vines from the shelves down
               if (hash(s * 7, y, z) > 0.975) {
                  int x = (int)(s * 18);
                  while (Math.abs(x) < SIDE && !this.is(x, y, z)) {
                     x += s;
                  }
                  for (int d = 0; d < 3 + (int)(hash(z, y, 5) * 9) && y - d > 13; d++) {
                     if (!this.is(x, y - d, z) || !this.c.empty(x - s, y - d, z)) {
                        break;
                     }
                     this.c.set(x - s, y - d, z, Blocks.VINE.defaultBlockState().setValue(s > 0 ? VineBlock.EAST : VineBlock.WEST, true));
                  }
               }
            }
            if (Math.floorMod(z, 9) == 4 + s * 2 || hash(s, z, 33) > 0.9) {
               this.tree((int)(s * (33 + 9 * hash(s, z, 34))), z);
            }
         }
      }
      for (int x = -30; x <= 30; x += 7) {
         if (Math.abs(x) > 17) {
            this.tree(x, -43 - (int)(9 * hash(x, 1, 35)));
         }
      }
   }

   private void tree(int x, int z) {
      if (Math.abs(x) > SIDE - 3) {
         return;
      }
      int foot = HIGH - 14;
      while (foot > 20 && !this.is(x, foot - 1, z)) {
         foot--;
      }
      if (!this.is(x, foot - 1, z) || !this.on(x, foot - 1, z, Blocks.GRASS_BLOCK)) {
         return;
      }
      int high = 8 + (int)(hash(x, 6, z) * 5);
      BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int y = 0; y < high - 1; y++) {
         this.c.set(x, foot + y, z, Blocks.SPRUCE_LOG);
      }
      for (int y = 2; y <= high; y++) {
         double r = y == high ? 0.4 : (high - y) * 0.32 + (y % 2 == 0 ? 0.9 : 0.1);
         for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
               if (Math.hypot(dx, dz) <= r && foot + y <= HIGH && this.c.empty(x + dx, foot + y, z + dz)) {
                  this.c.set(x + dx, foot + y, z + dz, leaves);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- what the river left

   /** A river barge aground, its hold open to the west. */
   private void barge() {
      for (int z = -7; z <= 7; z++) {
         double half = z > 5 ? 1.2 : z < -5 ? 1.2 : z > 3 || z < -3 ? 2.2 : 3.2;
         for (int x = -3; x <= 3; x++) {
            if (Math.abs(x) > half) {
               continue;
            }
            int wx = 21 + x, wz = 21 + z;
            boolean rim = Math.abs(x) + 1 > half || Math.abs(z) == 7;
            this.c.set(wx, 0, wz, hash(wx, 1, wz) > 0.75 ? Blocks.MOSSY_COBBLESTONE : Blocks.DARK_OAK_PLANKS);
            if (rim) {
               boolean broken = x < 0 && z > -3 && z < 2;
               if (!broken) {
                  this.c.set(wx, 1, wz, Math.floorMod(z, 3) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
                  this.c.set(wx, 2, wz, Math.abs(z) > 5 ? Blocks.SPRUCE_PLANKS : Blocks.SPRUCE_SLAB);
               }
            }
         }
      }
      // a cabin aft, a stump of a mast, and freight nobody missed
      for (int x = -1; x <= 1; x++) {
         for (int z = 3; z <= 5; z++) {
            this.c.set(21 + x, 1, 21 + z, Blocks.SPRUCE_PLANKS);
            this.c.set(21 + x, 2, 21 + z, z == 3 && x == 0 ? Blocks.BLUE_STAINED_GLASS : Blocks.SPRUCE_PLANKS);
            this.c.set(21 + x, 3, 21 + z, Blocks.DARK_OAK_SLAB);
         }
      }
      for (int y = 1; y <= 5; y++) {
         this.c.set(21, y, 18, Blocks.STRIPPED_SPRUCE_LOG);
      }
      BlockState boom = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int z = 19; z <= 22; z++) {
         this.c.set(21, 4, z, boom);
      }
      this.c.set(22, 1, 16, Blocks.BARREL);
      this.c.set(20, 1, 16, Blocks.BARREL);
      this.c.set(22, 1, 20, Blocks.HAY_BLOCK);
      this.c.set(22, 1, 21, Blocks.BARREL);
   }

   /** The wall the mill wheel turns in: a trough above it, a bearing each side. */
   private void mill() {
      int cz = (int)WHEEL[2];
      for (int x = 22; x <= 28; x++) {
         for (int z = cz - 6; z <= cz + 6; z++) {
            int d = Math.abs(z - cz);
            for (int y = 0; y <= 11; y++) {
               if (x >= 26) {
                  this.c.set(-x, y, z, d == 6 || y == 11 ? Blocks.POLISHED_DEEPSLATE : hash(x, y, z) > 0.6 ? Blocks.MOSSY_STONE_BRICKS : hash(x, y, z) > 0.15 ? Blocks.STONE_BRICKS : Blocks.TUFF_BRICKS);
               } else if (!this.is(-x, y, z)) {
                  this.c.air(-x, y, z);
               }
            }
         }
      }
      for (int x = 23; x <= 27; x++) {
         this.c.set(-x, 11, cz - 1, Blocks.SPRUCE_SLAB);
         this.c.set(-x, 11, cz, Blocks.SPRUCE_SLAB);
         this.c.set(-x, 11, cz + 1, Blocks.SPRUCE_SLAB);
      }
      for (int y = 0; y <= 5; y++) {
         this.c.set(-22, y, cz, y == 5 ? Blocks.POLISHED_DEEPSLATE : Blocks.STRIPPED_SPRUCE_LOG);
      }
      // it cannot be walked through
      for (int z = cz - 4; z <= cz + 4; z++) {
         for (int y = 0; y <= 9; y++) {
            for (int x = 23; x <= 25; x++) {
               if (Math.hypot(y + 0.5 - WHEEL[1], z - WHEEL[2]) < 4.6 && this.c.empty(-x, y, z)) {
                  this.c.set(-x, y, z, Blocks.BARRIER);
               }
            }
         }
      }
   }

   /** The winch is carved; one does not walk through it. */
   private void winch() {
      for (int x = -1; x <= 1; x++) {
         this.c.set(x, 6, 4, Blocks.BARRIER);
         this.c.set(x, 7, 4, Blocks.BARRIER);
      }
   }

   /** Under each bollard a plinth; in it something to stand against. */
   private void bollards() {
      for (int tier = 0; tier < 3; tier++) {
         for (double[] post : GateD2Falls.POSTS[this.arr][tier]) {
            int px = (int)post[0], pz = (int)post[1], y = GateD2Falls.TIER[tier];
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  if (Math.hypot(dx, dz) < 2.4) {
                     this.c.air(px + dx, y, pz + dz);
                     this.c.set(px + dx, y - 1, pz + dz, Math.hypot(dx, dz) < 1.5 ? Blocks.POLISHED_DEEPSLATE : hash(px + dx, 3, pz + dz) > 0.4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.GRANITE);
                  }
               }
            }
            this.c.set(px, y, pz, Blocks.BARRIER);
            this.c.set(px, y + 1, pz, Blocks.BARRIER);
         }
         for (int x = -16; x <= 16; x += 16) {
            int y = GateD2Falls.TIER[tier] + 7;
            if (this.c.empty(x, y, tier == 0 ? 20 : tier == 1 ? -3 : -22)) {
               this.c.set(x, y, tier == 0 ? 20 : tier == 1 ? -3 : -22, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 11));
            }
         }
      }
   }
}
