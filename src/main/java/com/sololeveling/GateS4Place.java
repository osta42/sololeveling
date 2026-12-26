package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the backs of gate s4 are laid of ({@link GateS4Backs} has their shape): scales, plates, wings, and what has grown on them. */
final class GateS4Place {
   /** One block of a part that comes or goes during the fight. */
   record Cell(int x, int y, int z, BlockState state) {
   }

   interface Sink {
      void put(int x, int y, int z, BlockState state);
   }

   private static final BlockState[][] SKIN = {
      full(Blocks.END_STONE_BRICKS, Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.GRASS_BLOCK, Blocks.OCHRE_FROGLIGHT, Blocks.WHITE_TERRACOTTA),
      full(Blocks.DEEPSLATE_TILES, Blocks.DARK_PRISMARINE, Blocks.POLISHED_DEEPSLATE, Blocks.WARPED_NYLIUM, Blocks.PEARLESCENT_FROGLIGHT, Blocks.CYAN_TERRACOTTA),
      full(Blocks.POLISHED_BLACKSTONE, Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.OBSIDIAN, Blocks.OCHRE_FROGLIGHT, Blocks.GILDED_BLACKSTONE)};
   private static final BlockState[][] HALF = {
      full(Blocks.END_STONE_BRICK_SLAB, Blocks.CUT_SANDSTONE_SLAB, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.END_STONE_BRICK_SLAB, Blocks.END_STONE_BRICK_SLAB, Blocks.BIRCH_SLAB),
      full(Blocks.DEEPSLATE_TILE_SLAB, Blocks.DARK_PRISMARINE_SLAB, Blocks.POLISHED_DEEPSLATE_SLAB, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_SLAB, Blocks.POLISHED_DEEPSLATE_SLAB),
      full(Blocks.POLISHED_BLACKSTONE_SLAB, Blocks.BLACKSTONE_SLAB, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.BLACKSTONE_SLAB, Blocks.BLACKSTONE_SLAB, Blocks.BLACKSTONE_SLAB)};
   private static final BlockState[] BELLY = full(Blocks.SMOOTH_SANDSTONE, Blocks.POLISHED_DEEPSLATE, Blocks.BLACKSTONE), LINE = full(Blocks.CALCITE, Blocks.DARK_PRISMARINE, Blocks.POLISHED_BLACKSTONE_BRICKS);
   private static final BlockState[][] MEMBRANE = {full(Blocks.SMOOTH_RED_SANDSTONE, Blocks.CUT_RED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.SMOOTH_QUARTZ), full(Blocks.WARPED_PLANKS, Blocks.STRIPPED_WARPED_HYPHAE, Blocks.DARK_PRISMARINE, Blocks.POLISHED_ANDESITE)},
      THIN = {full(Blocks.SMOOTH_RED_SANDSTONE_SLAB, Blocks.CUT_RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE_SLAB, Blocks.SMOOTH_QUARTZ_SLAB), full(Blocks.WARPED_SLAB, Blocks.WARPED_SLAB, Blocks.DARK_PRISMARINE_SLAB, Blocks.POLISHED_ANDESITE_SLAB)};
   /** Broken plates on the Lord's ground, to stand behind. */
   static final int[][] STUMPS = {{27, -7}, {45, -7}, {28, -37}, {44, -37}};
   /** Fins on Umbral's back, by z and side. */
   private static final int[] FINS = {24, 12, 0, -12, -24, -36};

   private GateS4Place() {
   }

   private static BlockState[] full(Block... blocks) {
      BlockState[] all = new BlockState[blocks.length];
      for (int i = 0; i < blocks.length; i++) {
         all[i] = blocks[i].defaultBlockState();
      }
      return all;
   }

   private static double round(double h) {
      return Math.floor(h * 2 + .5) / 2;
   }

   static void build(FloorCanvas c, int arrangement) {
      Sink sink = c::set;
      body(GateS4Backs.PALE, arrangement, sink);
      body(GateS4Backs.DARK, arrangement, sink);
      wing(0, arrangement, sink);
      wing(2, arrangement, sink);
      wing(3, arrangement, sink);
      plates(arrangement, sink);
      horns(arrangement, sink);
      growth(c, arrangement);
      for (Cell cell : over(arrangement)) {
         c.set(cell.x, cell.y, cell.z, cell.state);
      }
   }

   // ---------------------------------------------------------------- backs

   static void body(int of, int arrangement, Sink sink) {
      for (int z = -60; z <= 118; z++) {
         double w = GateS4Backs.half(of, z, arrangement);
         if (w <= 0) {
            continue;
         }
         int mid = (int)Math.round(GateS4Backs.axis(of, z)), far = (int)Math.ceil(w) + 1;
         for (int x = mid - far; x <= mid + far; x++) {
            double raw = GateS4Backs.back(of, x, z, arrangement);
            if (raw < -90) {
               continue;
            }
            double top = round(raw);
            int low = (int)Math.round(GateS4Backs.belly(of, x, z, arrangement)), high = (int)Math.floor(top);
            // hollow: what can be seen, and one more behind it
            double least = top, most = low;
            for (int k = 0; k < 4; k++) {
               int nx = x + (k == 0 ? 1 : k == 1 ? -1 : 0), nz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
               double t = GateS4Backs.back(of, nx, nz, arrangement);
               least = Math.min(least, t < -90 ? -90 : t);
               most = Math.max(most, t < -90 ? 90 : GateS4Backs.belly(of, nx, nz, arrangement));
            }
            char skin = GateS4Backs.skin(of, x, z, arrangement);
            int s = "abcgls".indexOf(skin);
            if (top > high) {
               sink.put(x, high, z, HALF[of][s]);
            }
            for (int y = low; y < high; y++) {
               if (y >= high - 2 || y <= low + 1 || y >= least - 1 || y <= most) {
                  BlockState b;
                  if (y == high - 1) {
                     b = top > high ? SKIN[of][s == 3 || s == 4 ? 0 : s] : SKIN[of][s];
                  } else if (y <= low + 2) {
                     b = Math.floorMod(z, 4) == 0 ? LINE[of] : BELLY[of];
                  } else {
                     b = SKIN[of][GateS4Backs.rim(y * 1.4, z) ? 1 : GateS4Backs.hash(x, y, z) > .8 ? 2 : 0];
                  }
                  sink.put(x, y, z, b);
               }
            }
         }
      }
   }

   private static void wing(int index, int arrangement, Sink sink) {
      GateS4Backs.Wing w = GateS4Backs.WINGS[index];
      int d = w.of == GateS4Backs.PALE ? 0 : 1;
      for (int x = -106; x <= 84; x++) {
         for (int z = -52; z <= 54; z++) {
            double top = GateS4Backs.wingTop(index, x, z);
            if (top < -90) {
               continue;
            }
            double under = GateS4Backs.NONE;
            for (int of = 0; of < 2; of++) {
               double b = GateS4Backs.back(of, x, z, arrangement);
               under = b < -90 ? under : Math.max(under, round(b));
            }
            if (top <= under) {
               continue;
            }
            int high = (int)Math.floor(top), s = "mnof".indexOf(GateS4Backs.skin(w, x, z));
            if (top > high) {
               sink.put(x, high, z, THIN[d][s]);
            } else {
               sink.put(x, high - 1, z, MEMBRANE[d][s]);
            }
            if (s == 3 && under < -90 && w.front(x, z) < .8) {
               // the bone at the front stands up: a rail
               sink.put(x, top > high ? high + 1 : high, z, top > high ? THIN[d][3] : MEMBRANE[d][3]);
               if (top > high) {
                  sink.put(x, high, z, MEMBRANE[d][3]);
               }
            }
         }
      }
   }

   /** The way from one dragon to the other, which is not there at first in a purge: her wing, or his tail. */
   static List<Cell> over(int arrangement) {
      List<Cell> all = new ArrayList<>();
      if (arrangement == 0) {
         wing(1, 0, (x, y, z, state) -> all.add(new Cell(x, y, z, state)));
         return all;
      }
      for (int x = -32; x <= 46; x++) {
         for (int z = 46; z <= 90; z++) {
            double[] t = GateS4Backs.tail(x, z);
            double top = GateS4Backs.tailTop(x, z);
            if (top < -90) {
               continue;
            }
            double under = GateS4Backs.NONE;
            for (int of = 0; of < 2; of++) {
               double b = GateS4Backs.back(of, x, z, 1);
               under = b < -90 ? under : Math.max(under, round(b));
            }
            if (top <= under) {
               continue;
            }
            int high = (int)Math.floor(top), low = (int)Math.round(t[2] - 3.5 - t[1] * .5 * Math.sqrt(Math.max(0, 1 - t[0] * t[0] / t[1] / t[1])));
            int s = GateS4Backs.rim(z, x) ? 1 : GateS4Backs.hash(x, 7, z) > .8 ? 2 : 0;
            if (top > high) {
               all.add(new Cell(x, high, z, HALF[1][s]));
            }
            for (int y = Math.max(low, under > -90 ? (int)Math.ceil(under) : low); y < high; y++) {
               all.add(new Cell(x, y, z, y == high - 1 ? SKIN[1][s] : y <= low + 1 ? BELLY[1] : SKIN[1][0]));
            }
         }
      }
      return all;
   }

   /** Umbral's back, as it lies beside the dark one in the third phase; what the wing over its edge covers is left out. */
   static List<Cell> him() {
      List<Cell> all = new ArrayList<>();
      body(GateS4Backs.WYRM, 0, (x, y, z, state) -> {
         double wing = GateS4Backs.wingTop(3, x, z);
         if (wing < -90 || y < Math.ceil(wing) - 1) {
            all.add(new Cell(x, y, z, state));
         }
      });
      for (int z : FINS) {
         for (int side = -1; side <= 1; side += 2) {
            int x = (int)Math.round(GateS4Backs.axis(GateS4Backs.WYRM, z) + side * 6.5), y = (int)Math.floor(round(GateS4Backs.back(GateS4Backs.WYRM, x, z, 0)));
            if (GateS4Backs.wingTop(3, x, z) > -90) {
               continue;
            }
            for (int k = -1; k <= 1; k++) {
               for (int h = 0; h < 3 - Math.abs(k); h++) {
                  all.add(new Cell(x, y + h, z + k + h / 2, h == 2 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState()));
               }
            }
         }
      }
      return all;
   }

   /** What a block of him becomes when it is day: cloud. */
   static BlockState cloud(BlockState was, int x, int y, int z) {
      if (was.getBlock() instanceof SlabBlock) {
         return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, was.getValue(SlabBlock.TYPE));
      }
      double h = GateS4Backs.hash(x, y, z);
      return (h > .6 ? Blocks.WHITE_WOOL : h > .2 ? Blocks.SNOW_BLOCK : Blocks.WHITE_CONCRETE).defaultBlockState();
   }

   // ---------------------------------------------------------------- plates and horns

   private static void plates(int arrangement, Sink sink) {
      for (int k = 0; GateS4Backs.plate(k) != null; k++) {
         double[] p = GateS4Backs.plate(k);
         for (int side = -1; side <= 1; side += 2) {
            double x = GateS4Backs.axis(0, p[0]) + side * 5.5;
            if (arrangement == 1 && side == 1 && Math.abs(p[0] - 62) < 5) {
               continue; // his tail lies here
            }
            int foot = (int)Math.floor(GateS4Backs.back(0, x, p[0], arrangement)) - 1, tall = (int)Math.round(p[2]) + 1;
            for (int h = 0; h <= tall; h++) {
               double t = h / (double)tall, half = p[1] * (1 - t * .8), mid = p[0] + h * .42;
               int px = (int)Math.round(x + side * h * .22);
               for (int z = (int)Math.round(mid - half); z <= Math.round(mid + half); z++) {
                  boolean edge = z == (int)Math.round(mid - half) || z == Math.round(mid + half);
                  sink.put(px, foot + h, z, (h == tall ? Blocks.CALCITE : edge ? Blocks.SMOOTH_QUARTZ : h > tall / 2 ? Blocks.BONE_BLOCK : Blocks.CUT_SANDSTONE).defaultBlockState());
               }
            }
         }
      }
   }

   private static void horns(int arrangement, Sink sink) {
      for (int z = 48; z > -58; z -= 6) {
         if (z < -6 && z > -49 || arrangement == 0 && z > 8 && z < 34) {
            continue;
         }
         for (int side = -1; side <= 1; side += 2) {
            double x = GateS4Backs.axis(1, z) + side * GateS4Backs.half(1, z, arrangement) * .84;
            crystal(sink, x, GateS4Backs.back(1, x, z, arrangement), z, side, 4 + Math.floorMod(z / 6, 3));
         }
      }
      if (arrangement == 0) {
         for (int z = 14; z <= 32; z += 6) {
            double x = GateS4Backs.axis(1, z) + GateS4Backs.half(1, z, 0) * .84;
            crystal(sink, x, GateS4Backs.back(1, x, z, 0), z, 1, 5);
         }
      }
      for (int[] s : STUMPS) {
         int side = s[0] < 36 ? -1 : 1, foot = (int)Math.floor(round(GateS4Backs.back(1, s[0], s[1], arrangement)));
         for (int h = -1; h < 4; h++) {
            for (int z = -1; z <= 1; z++) {
               for (int x = 0; x <= (h < 2 ? 1 : 0); x++) {
                  if (h < 3 || z == 1) {
                     sink.put(s[0] + side * x, foot + h, s[1] + z + (h > 1 ? 1 : 0), (h >= 2 ? Blocks.AMETHYST_BLOCK : GateS4Backs.hash(x, h, z) > .5 ? Blocks.CALCITE : Blocks.POLISHED_DEEPSLATE).defaultBlockState());
                  }
               }
            }
         }
      }
   }

   private static void crystal(Sink sink, double x, double y, int z, int side, int tall) {
      int foot = (int)Math.floor(y) - 1;
      for (int h = 0; h <= tall; h++) {
         int px = (int)Math.round(x + side * h * .4), pz = z + (int)Math.round(h * .4);
         sink.put(px, foot + h, pz, (h < 2 ? Blocks.CALCITE : Blocks.AMETHYST_BLOCK).defaultBlockState());
         if (h > 0 && h < tall - 1) {
            sink.put(px, foot + h, pz + 1, Blocks.AMETHYST_BLOCK.defaultBlockState());
         }
         if (h == tall) {
            sink.put(px, foot + h + 1, pz, Blocks.AMETHYST_CLUSTER.defaultBlockState());
         }
      }
   }

   // ---------------------------------------------------------------- what has grown

   private static void growth(FloorCanvas c, int arrangement) {
      for (int of = 0; of < 2; of++) {
         for (int z = -56; z < 92; z++) {
            double w = GateS4Backs.half(of, z, arrangement);
            int mid = (int)Math.round(GateS4Backs.axis(of, z));
            for (int x = (int)(mid - w); x <= mid + w; x++) {
               double raw = GateS4Backs.back(of, x, z, arrangement);
               if (w <= 0 || raw < -90 || !GateS4Backs.meadow(of, x, z, arrangement)) {
                  continue;
               }
               double top = round(raw);
               int y = (int)Math.floor(top);
               double h = GateS4Backs.hash(x, of + 3, z);
               if (top > y || !c.empty(x, y, z) || c.empty(x, y - 1, z)) {
                  continue;
               }
               Block what = of == 0 ? h < .42 ? Blocks.SHORT_GRASS : h < .5 ? Blocks.DANDELION : h < .56 ? Blocks.OXEYE_DAISY : h < .6 ? Blocks.CORNFLOWER : null
                  : h < .2 ? Blocks.WARPED_ROOTS : h < .42 ? Blocks.NETHER_SPROUTS : null;
               if (of == 1 && h > .8) {
                  c.set(x, y - 1, z, Blocks.SCULK);
               } else if (what != null) {
                  c.set(x, y, z, what);
               }
            }
         }
      }
      birch(c, -47, 67, arrangement, 6);
      birch(c, -26, 53, arrangement, 5);
   }

   /** Bent by a wind that has blown from the north for years. */
   private static void birch(FloorCanvas c, int x, int z, int arrangement, int tall) {
      int foot = (int)Math.floor(GateS4Backs.back(0, x, z, arrangement)) - 1;
      double tx = x, tz = z;
      for (int h = 0; h <= tall; h++) {
         tz = z + h * h * .09;
         c.set((int)Math.round(tx), foot + h, (int)Math.round(tz), Blocks.BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Y));
      }
      BlockState leaf = Blocks.BIRCH_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
      for (int dx = -3; dx <= 3; dx++) {
         for (int dy = -1; dy <= 2; dy++) {
            for (int dz = -2; dz <= 6; dz++) {
               double q = dx * dx / 6.5 + dy * dy / 2.6 + (dz - 1.8) * (dz - 1.8) / 13.0;
               int lx = (int)Math.round(tx) + dx, ly = foot + tall + dy, lz = (int)Math.round(tz) + dz;
               if (q < .75 + .4 * GateS4Backs.hash(lx, ly, lz) && c.empty(lx, ly, lz)) {
                  c.set(lx, ly, lz, leaf);
               }
            }
         }
      }
   }

   /** The veil across the dark one's back, where nobody may pass before it is time. */
   static List<Cell> veil(int arrangement) {
      List<Cell> all = new ArrayList<>();
      for (int x = 15; x <= 57; x++) {
         double h = GateS4Backs.back(1, x, 4, arrangement);
         int foot = h < -90 ? -9 : (int)Math.ceil(round(h));
         for (int y = foot; y <= 12; y++) {
            all.add(new Cell(x, y, 4, Blocks.BARRIER.defaultBlockState()));
         }
      }
      return all;
   }
}
