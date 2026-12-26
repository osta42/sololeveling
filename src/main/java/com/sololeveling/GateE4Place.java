package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The Wishing Well, block by block (docs/gates/e4-wishing-well.md, section 3): the coins, the bell of the well, its shaft, what has fallen in, and the meadow at the top. */
final class GateE4Place {
   static final int SIDE = 35, TOP = GateE4Well.TOP;
   /** Rings of old carved stone in the shaft. */
   static final int[] RINGS = {GateE4Well.NECK, 44, 58};
   private final FloorCanvas c;
   private final int arr;

   private GateE4Place(FloorCanvas c, int arr) {
      this.c = c;
      this.arr = arr;
   }

   static void build(FloorCanvas c, int arrangement) {
      GateE4Place p = new GateE4Place(c, arrangement);
      p.walls();
      p.coins();
      p.arches();
      p.drain();
      p.shaft();
      p.meadow();
      p.rim();
      if (arrangement == 0) {
         p.winch();
      } else {
         p.roof();
      }
      p.lights();
   }

   private static double hash(int x, int y, int z) {
      return Sculpt.hash(x, y, z);
   }

   /** Degrees round the well, 0 south, 90 east. */
   private static double angle(double x, double z) {
      return Math.toDegrees(Math.atan2(x, z));
   }

   /** Blocks along the wall from the nearest rib. There are eight. */
   private static double rib(double x, double z) {
      double a = ((angle(x, z) + 360.0) % 45.0) - 22.5;
      return Math.toRadians(Math.abs(a)) * Math.hypot(x, z);
   }

   // ---------------------------------------------------------------- the well

   private static Block wall(int x, int y, int z) {
      double h = hash(x, y, z), damp = Sculpt.blob((int)(angle(x, z) * 0.35) + 60, y, 5);
      if (y == 4 || y == 5 && h > 0.6) {
         // here the water once stood
         return h > 0.75 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : h > 0.3 ? Blocks.DARK_PRISMARINE : Blocks.MOSSY_STONE_BRICKS;
      }
      if (y < 4) {
         return h > 0.8 ? Blocks.MOSSY_COBBLESTONE : h > 0.35 ? Blocks.MOSSY_STONE_BRICKS : h > 0.12 ? Blocks.STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
      }
      if (damp > 0.62) {
         return h > 0.5 ? Blocks.MOSSY_STONE_BRICKS : h > 0.2 ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSS_BLOCK;
      }
      // courses: every fifth is a paler one
      if (Math.floorMod(y, 5) == 2) {
         return h > 0.15 ? Blocks.POLISHED_TUFF : Blocks.TUFF;
      }
      return h > 0.86 ? Blocks.CRACKED_STONE_BRICKS : h > 0.52 ? Blocks.STONE_BRICKS : h > 0.05 ? Blocks.TUFF_BRICKS : Blocks.TUFF;
   }

   private static Block ribs(int x, int y, int z) {
      double h = hash(x, y + 300, z);
      return Math.floorMod(y, 6) == 0 ? Blocks.POLISHED_DEEPSLATE : h > 0.85 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS;
   }

   private void walls() {
      for (int y = -4; y < TOP - 1; y++) {
         double in = GateE4Well.wide(y), out = Math.max(GateE4Well.wide(y - 1), in) + 1.55;
         boolean ring = false;
         for (int one : RINGS) {
            ring |= y == one || y == one + 1;
         }
         int far = (int)out + 1;
         for (int x = -far; x <= far; x++) {
            for (int z = -far; z <= far; z++) {
               double r = Math.hypot(x, z);
               if (r > out) {
                  continue;
               }
               double by = rib(x, z), foot = y < 4 ? 0.7 : 0.0, juts = by < 1.25 + foot ? (y >= GateE4Well.NECK ? 0.9 : 1.6) + foot : 0.0;
               if (r >= in) {
                  this.c.set(x, y, z, juts > 0.0 ? ribs(x, y, z) : wall(x, y, z));
               } else if (juts > 0.0 && r >= in - juts) {
                  this.c.set(x, y, z, ribs(x, y, z));
               } else if (ring && r >= in - 1.0) {
                  this.c.set(x, y, z, hash(x, y, z) > 0.35 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the coins

   /** What the coins are, seen from above. */
   static BlockState coin(int x, int y, int z, boolean half) {
      double h = hash(x, y, z), vein = Sculpt.blob(x + 40, z + 40, 9);
      if (half) {
         return (vein > 0.6 ? Blocks.WAXED_WEATHERED_CUT_COPPER_SLAB : h > 0.6 ? Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB : Blocks.WAXED_CUT_COPPER_SLAB).defaultBlockState();
      }
      if (vein > 0.66) {
         return (h > 0.6 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : h > 0.3 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.RAW_GOLD_BLOCK).defaultBlockState();
      }
      if (vein > 0.52) {
         return (h > 0.5 ? Blocks.WAXED_CUT_COPPER : h > 0.25 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.RAW_GOLD_BLOCK).defaultBlockState();
      }
      return (h > 0.93 ? Blocks.GOLD_BLOCK : h > 0.86 ? Blocks.WAXED_CUT_COPPER : Blocks.RAW_GOLD_BLOCK).defaultBlockState();
   }

   private void coins() {
      for (int x = -28; x <= 28; x++) {
         for (int z = -28; z <= 28; z++) {
            if (Math.hypot(x, z) > GateE4Well.WIDE + 0.6) {
               continue;
            }
            double top = GateE4Well.ground(this.arr, x, z), heap = GateE4Well.heap(x, z);
            boolean pier = GateE4Well.landing(x, z);
            this.lay(x, z, -4, Math.max(top, heap), pier);
         }
      }
   }

   private void lay(int x, int z, int from, double top, boolean pier) {
      int whole = (int)Math.floor(top);
      for (int y = from; y < whole; y++) {
         if (this.c.empty(x, y, z)) {
            this.c.set(x, y, z, y == from ? Blocks.TUFF.defaultBlockState() : pier && y >= 0 ? pave(x, y, z) : coin(x, y, z, false));
         }
      }
      if (top - whole > 0.25 && this.c.empty(x, whole, z)) {
         this.c.set(x, whole, z, pier ? (hash(x, 1, z) > 0.4 ? Blocks.STONE_BRICK_SLAB : Blocks.MOSSY_STONE_BRICK_SLAB).defaultBlockState() : coin(x, whole, z, true));
      }
   }

   private static BlockState pave(int x, int y, int z) {
      double h = hash(x, y, z);
      return (h > 0.7 ? Blocks.MOSSY_STONE_BRICKS : h > 0.55 ? Blocks.CRACKED_STONE_BRICKS : h > 0.45 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
   }

   /** The blocks of the heap alone: they go when it rises. */
   static List<int[]> heap(int arrangement) {
      List<int[]> all = new ArrayList<>();
      for (int x = -6; x <= 6; x++) {
         for (int z = -15; z <= 0; z++) {
            double top = GateE4Well.heap(x, z);
            for (int y = 0; y < top; y++) {
               all.add(new int[]{x, y, z});
            }
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- arches and drain

   /** Eight blind arches between the ribs, two deep. Candles stand in them. */
   private void arches() {
      int drain = GateE4Well.side(this.arr) > 0 ? 2 : 6;
      for (int x = -30; x <= 30; x++) {
         for (int z = -30; z <= 30; z++) {
            double r = Math.hypot(x, z);
            if (r < GateE4Well.WIDE - 0.2 || r > GateE4Well.WIDE + 3.4) {
               continue;
            }
            int k = Math.floorMod((int)Math.round(angle(x, z) / 45.0), 8);
            double a = angle(x, z) - k * 45.0, along = Math.toRadians(a > 180 ? a - 360 : a < -180 ? a + 360 : a) * r;
            if (k == drain || Math.abs(along) > 4.6) {
               continue;
            }
            double foot = GateE4Well.ground(this.arr, x * 25.0 / r, z * 25.0 / r);
            for (int y = (int)foot; y <= foot + 9; y++) {
               double up = y - foot - 3.4;
               boolean open = Math.abs(along) < 3.4 && (up <= 0 || up * up + along * along < 3.4 * 3.4);
               if (open && r < GateE4Well.WIDE + 1.9) {
                  this.c.air(x, y, z);
               } else if (r < GateE4Well.WIDE + 0.75 && Math.abs(along) < 4.6 && (up <= 0 || up * up + along * along < 4.6 * 4.6)) {
                  this.c.set(x, y, z, hash(x, y, z) > 0.5 ? Blocks.POLISHED_TUFF : Blocks.TUFF_BRICKS);
               } else if (r >= GateE4Well.WIDE + 1.9 || r >= GateE4Well.wide(y) && this.c.empty(x, y, z)) {
                  this.c.set(x, y, z, hash(x, y, z) > 0.8 ? Blocks.CRACKED_DEEPSLATE_TILES : hash(x, y, z) > 0.12 ? Blocks.DEEPSLATE_TILES : Blocks.MOSSY_COBBLESTONE);
               }
            }
            if (Math.abs(along) < 3.4 && r < GateE4Well.WIDE + 1.9) {
               for (int y = -1; y < (int)foot; y++) {
                  this.c.set(x, y, z, k == 0 ? pave(x, y, z) : coin(x, y, z, false));
               }
               if (foot - (int)foot > 0.25) {
                  this.c.set(x, (int)foot, z, k == 0 ? Blocks.STONE_BRICK_SLAB.defaultBlockState() : coin(x, (int)foot, z, true));
               }
            }
         }
      }
      for (int[] at : candles(this.arr)) {
         if (at[1] < 20) {
            this.c.set(at[0], at[1], at[2], candle(at));
         }
      }
   }

   private static BlockState candle(int[] at) {
      return (at[3] == 0 ? Blocks.CANDLE : at[3] == 1 ? Blocks.WHITE_CANDLE : Blocks.YELLOW_CANDLE).defaultBlockState().setValue(CandleBlock.CANDLES, 1 + (int)(hash(at[0], at[1], at[2]) * 3.99)).setValue(CandleBlock.LIT, true);
   }

   /** Every candle: x, y, z and which kind. The water puts them out one after the other. */
   static List<int[]> candles(int arrangement) {
      List<int[]> all = new ArrayList<>();
      int drain = GateE4Well.side(arrangement) > 0 ? 2 : 6;
      for (int k = 0; k < 8; k++) {
         for (int i = -1; i <= 1; i++) {
            if (k == drain || i == 0 && k % 2 == 0) {
               continue;
            }
            double a = Math.toRadians(k * 45.0 + i * 4.8), r = GateE4Well.WIDE + 1.0;
            int x = (int)Math.round(Math.sin(a) * r), z = (int)Math.round(Math.cos(a) * r);
            double far = Math.hypot(x, z), foot = GateE4Well.ground(arrangement, x * 25.0 / far, z * 25.0 / far);
            if (foot - Math.floor(foot) < 0.25) {
               all.add(new int[]{x, (int)foot, z, Math.floorMod(k + i, 3)});
            }
         }
      }
      for (int i = 0; i < 6; i++) {
         int[] n = niche(i);
         all.add(new int[]{n[0], n[1], n[2], i % 3});
      }
      return all;
   }

   /** Six niches wind up the shaft. */
   private static int[] niche(int i) {
      double a = Math.toRadians(i * 90.0 + (i % 2 == 0 ? 0.0 : 0.0)), y = 34 + i * 6.0, r = GateE4Well.wide(y) + 0.6;
      return new int[]{(int)Math.round(Math.sin(a) * r), (int)y, (int)Math.round(Math.cos(a) * r)};
   }

   private void drain() {
      int s = GateE4Well.side(this.arr), z0 = GateE4Well.DRAIN;
      for (int i = 24; i <= 34; i++) {
         for (int z = z0 - 3; z <= z0 + 3; z++) {
            for (int y = -2; y <= 4; y++) {
               int d = Math.abs(z - z0);
               boolean open = d <= 1 && y >= 0 && y <= 2 || d == 0 && y == 3 && i < 33;
               if (open && i < 34) {
                  this.c.air(s * i, y, z);
               } else if (i >= 26 || y < 0) {
                  if (d <= 2 && y <= 3 || i < 28 && y <= 4 || y == 4 && d <= 1) {
                     this.c.set(s * i, y, z, y == -1 && d <= 1 ? (hash(i, 7, z) > 0.4 ? Blocks.MOSSY_STONE_BRICKS : Blocks.DARK_PRISMARINE) : wall(s * i, y + 40, z));
                  }
               }
            }
         }
      }
      // a grating, and behind it a little of the light of somewhere else
      for (int z = z0 - 1; z <= z0 + 1; z++) {
         this.c.set(s * 33, 0, z, Blocks.POLISHED_TUFF);
         for (int y = 1; y <= 2; y++) {
            this.c.set(s * 33, y, z, Blocks.IRON_BARS);
            this.c.set(s * 34, y, z, Blocks.PRISMARINE_BRICKS);
         }
         this.c.set(s * 34, 0, z, Blocks.DEEPSLATE_TILES);
         this.c.set(s * 34, 3, z, Blocks.DEEPSLATE_TILES);
      }
      this.c.set(s * 34, 1, z0, Blocks.SEA_LANTERN);
      this.c.set(s * 32, 0, z0, Blocks.CHISELED_TUFF);
      this.c.set(s * 30, 0, z0 - 1, Blocks.MOSS_CARPET);
      this.c.set(s * 28, 0, z0 + 1, Blocks.MOSS_CARPET);
      this.c.set(s * 27, 0, z0 - 1, Blocks.MOSS_CARPET);
   }

   // ---------------------------------------------------------------- the shaft

   private void shaft() {
      for (int i = 0; i < 6; i++) {
         int[] n = niche(i);
         int dx = Integer.signum(n[0]), dz = Integer.signum(n[2]);
         for (int w = -1; w <= 1; w++) {
            for (int up = -1; up <= 2; up++) {
               for (int d = -1; d <= 2; d++) {
                  int x = n[0] + dx * d + (dx == 0 ? w : 0), z = n[2] + dz * d + (dz == 0 ? w : 0);
                  boolean open = w == 0 && up >= 0 && up <= 1 && d <= 0;
                  if (open) {
                     this.c.air(x, n[1] + up, z);
                  } else if (d >= 0) {
                     this.c.set(x, n[1] + up, z, up == -1 || up == 2 ? Blocks.CHISELED_TUFF : Blocks.TUFF_BRICKS);
                  }
               }
            }
         }
         this.c.set(n[0], n[1], n[2], candle(new int[]{n[0], n[1], n[2], i % 3}));
      }
      for (int y = 12; y < TOP - 2; y++) {
         double in = GateE4Well.wide(y);
         int far = (int)in + 1;
         for (int x = -far; x <= far; x++) {
            for (int z = -far; z <= far; z++) {
               if (!this.c.empty(x, y, z) || Math.hypot(x, z) > in + 0.5) {
                  continue;
               }
               double h = hash(x, y, z);
               boolean over = !this.c.empty(x, y - 1, z), under = !this.c.empty(x, y + 1, z);
               if (over && y > GateE4Well.NECK && h > 0.45) {
                  // on every ledge something grows
                  this.c.set(x, y, z, h > 0.8 ? Blocks.FERN : h > 0.62 ? Blocks.MOSS_CARPET : Blocks.SHORT_GRASS);
                  this.c.set(x, y - 1, z, Blocks.MOSS_BLOCK);
               } else if (under && h > 0.86) {
                  this.c.set(x, y, z, Blocks.HANGING_ROOTS);
               }
            }
         }
      }
      // vines hang down from the rings
      for (int i = 0; i < 26; i++) {
         double a = i * 2.39996;
         int top = i < 14 ? TOP - 3 - i % 5 * 2 : RINGS[1 + i % 2] - 1, dx = Math.abs(Math.sin(a)) > 0.7 ? Integer.signum((int)(Math.sin(a) * 9)) : 0, dz = dx == 0 ? Integer.signum((int)(Math.cos(a) * 9)) : 0;
         int across = (int)Math.round((dx == 0 ? Math.sin(a) : Math.cos(a)) * 6);
         for (int y = top; y > top - 3 - (int)(hash(i, 4, 4) * 9); y--) {
            // from the middle outwards to the first wall
            for (int r = 3; r < 12; r++) {
               int x = dx == 0 ? across : dx * r, z = dx == 0 ? dz * r : across;
               if (!this.c.empty(x + dx, y, z + dz)) {
                  if (this.c.empty(x, y, z)) {
                     this.c.set(x, y, z, Blocks.VINE.defaultBlockState().setValue(dx > 0 ? VineBlock.EAST : dx < 0 ? VineBlock.WEST : dz > 0 ? VineBlock.SOUTH : VineBlock.NORTH, true));
                  }
                  break;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- up there

   private void meadow() {
      for (int x = -SIDE; x <= SIDE; x++) {
         for (int z = -SIDE; z <= SIDE; z++) {
            double r = Math.hypot(x, z);
            if (r > SIDE - 0.4 || r < GateE4Well.MOUTH + 0.9) {
               continue;
            }
            int top = (int)GateE4Well.grass(x, z);
            for (int y = top - (r > SIDE - 2 ? 7 : 3); y < top - 1; y++) {
               this.c.put(x, y, z, Blocks.DIRT);
            }
            double h = hash(x, 3, z);
            boolean worn = r < 11.2 + 2.2 * Sculpt.blob(x + 50, z + 20, 4) || Math.abs(x + 1.5 * Math.sin(z * 0.3)) < 1.3 && z < -8 && z > -22 && h > 0.25;
            this.c.set(x, top - 1, z, worn ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK);
            if (worn || r < 10.5 || Math.abs(x) < 3 && z > -17 && z < -11) {
               continue;
            }
            double g = hash(x, 9, z), beds = Sculpt.blob(x + 90, z + 70, 3);
            Block grows = g > 0.60 ? Blocks.SHORT_GRASS : g > 0.55 ? Blocks.FERN : beds > 0.55 && g > 0.36 ? (g > 0.5 ? Blocks.OXEYE_DAISY : g > 0.45 ? Blocks.CORNFLOWER : g > 0.40 ? Blocks.POPPY : Blocks.AZURE_BLUET) : null;
            if (grows != null) {
               this.c.set(x, top, z, grows);
            }
         }
      }
      for (double[] t : new double[][]{{-22, -17}, {24, -12}, {-25, 8}, {19, 21}, {-14, 25}, {27, 6}, {9, -27}}) {
         this.birch((int)t[0], (int)t[1]);
      }
   }

   private void birch(int x, int z) {
      int foot = (int)GateE4Well.grass(x, z), high = 5 + (int)(hash(x, 5, z) * 3);
      for (int y = 0; y < high; y++) {
         this.c.set(x, foot + y, z, Blocks.BIRCH_LOG);
      }
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            for (int y = high - 3; y <= high + 1; y++) {
               double r = Math.hypot(dx, dz), w = y >= high ? 1.3 : 2.4;
               if (r <= w - (y == high + 1 ? 0.2 : 0) && !(r > 2 && hash(x + dx, y, z + dz) > 0.6)) {
                  this.c.put(x + dx, foot + y, z + dz, Blocks.BIRCH_LEAVES);
                  if (this.c.exact(x + dx, foot + y, z + dz).is(Blocks.BIRCH_LEAVES)) {
                     this.c.set(x + dx, foot + y, z + dz, Blocks.BIRCH_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
                  }
               }
            }
         }
      }
   }

   private void rim() {
      for (int x = -10; x <= 10; x++) {
         for (int z = -10; z <= 10; z++) {
            double r = Math.hypot(x, z);
            if (r < GateE4Well.MOUTH || r > GateE4Well.MOUTH + 1.7) {
               continue;
            }
            this.c.set(x, TOP - 1, z, hash(x, 2, z) > 0.4 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS);
            // a low kerb, open on four sides
            if (Math.min(Math.abs(x), Math.abs(z)) > 2) {
               this.c.set(x, TOP, z, hash(x, 4, z) > 0.4 ? Blocks.MOSSY_STONE_BRICK_SLAB : Blocks.STONE_BRICK_SLAB);
            } else {
               this.c.air(x, TOP, z);
            }
         }
      }
      // two posts and a beam. In arrangement 1 the winch still turns on it
      for (int s = -1; s <= 1; s += 2) {
         for (int y = TOP; y <= TOP + 5; y++) {
            this.c.set(s * 9, y, 0, y == TOP ? Blocks.POLISHED_DEEPSLATE : Blocks.STRIPPED_SPRUCE_LOG);
         }
      }
      BlockState beam = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
      for (int x = -10; x <= 10; x++) {
         this.c.set(x, TOP + 6, 0, beam);
      }
      if (this.arr == 1) {
         for (int x = -3; x <= 3; x++) {
            for (int[] d : new int[][]{{0, -1}, {0, 1}, {1, 0}, {-1, 0}}) {
               this.c.set(x, TOP + 6 + d[0], d[1], Math.abs(x) == 3 ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : beam);
            }
         }
      }
   }

   // ---------------------------------------------------------------- what has fallen in

   /** The old winch: a drum on its side, half sunk in the coins. */
   private void winch() {
      int cx = (int)GateE4Well.WRECK[0][0], cz = (int)GateE4Well.WRECK[0][1];
      BlockState log = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X), rope = Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
      for (int x = -4; x <= 4; x++) {
         for (int y = -1; y <= 3; y++) {
            for (int z = -3; z <= 3; z++) {
               double r = Math.hypot(y - 0.6, z);
               boolean end = Math.abs(x) == 4, hoop = Math.abs(x) == 2;
               if (r > (end ? 2.9 : 2.0) || this.c.exact(cx + x, y, cz + z) != null && y < 0) {
                  continue;
               }
               if (end && hash(x, y, z) > 0.88) {
                  continue;
               }
               this.c.set(cx + x, y, cz + z, end ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : hoop ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : x > -2 && x < 2 ? rope : log);
            }
         }
      }
   }

   /** The little roof of the well house. It came down whole; since then somebody has gone through it. */
   private void roof() {
      int cx = (int)GateE4Well.WRECK[1][0], cz = (int)GateE4Well.WRECK[1][1];
      for (int z = -5; z <= 5; z++) {
         for (int x = -4; x <= 4; x++) {
            int up = 4 - Math.abs(x);
            boolean hole = z > 1 && z < 5 && x > 0 && x < 4;
            if (!hole) {
               BlockState tile = x == 0 ? Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM)
                  : (hash(x, 3, z) > 0.8 ? Blocks.SPRUCE_STAIRS : Blocks.DARK_OAK_STAIRS).defaultBlockState().setValue(StairBlock.FACING, x > 0 ? Direction.WEST : Direction.EAST);
               this.c.set(cx + x, up, cz + z, tile);
            }
            // gables with a beam under them
            if ((z == -4 || z == 4) && up > 0) {
               for (int y = 0; y < up; y++) {
                  this.c.put(cx + x, y, cz + z, y == 0 || x == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_PLANKS);
               }
            } else if (x == 0 && up > 0 && z > -4 && z < 4) {
               this.c.set(cx, up - 1, cz + z, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
            }
            if (!hole && up == 0 && z != -4 && z != 4) {
               continue;
            }
            if (!hole && z > -4 && z < 4 && up > 1) {
               // coins have run in under it
               this.c.put(cx + x, 0, cz + z, Blocks.RAW_GOLD_BLOCK);
            }
         }
      }
   }

   // ---------------------------------------------------------------- light nobody sees the source of

   private void lights() {
      for (int x = -24; x <= 24; x += 8) {
         for (int z = -24; z <= 24; z += 8) {
            if (Math.hypot(x, z) < 25) {
               this.glow(x, 5, z, x == 0 && z == -8 ? 15 : 9);
            }
         }
      }
      this.glow(0, 9, -7, 15);
      for (int y = 12; y < TOP; y += 6) {
         this.glow(0, y, 1, Math.min(15, 5 + y / 6));
      }
   }

   private void glow(int x, int y, int z, int level) {
      if (this.c.empty(x, y, z)) {
         this.c.set(x, y, z, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level));
      }
   }
}
